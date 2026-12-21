"use client";

import Link from "next/link";
import { useEffect, useMemo, useState } from "react";
import { apiRequest, formatDate } from "@/lib/web-api";
import { useWorkspaceUser, WorkspaceIcon } from "@/components/WorkspaceShell";
import SyncFitLoader from "@/components/SyncFitLoader";

function ApplyDialog({ job, alreadyApplied, onClose, onApplied }) {
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const expired = job.deadline < new Date().toISOString().slice(0, 10);

  async function submit(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    const form = new FormData(event.currentTarget);
    try {
      await apiRequest(`/jobs/${job.id}/applications`, {
        method: "POST",
        body: JSON.stringify({
          coverLetter: String(form.get("coverLetter")).trim(),
          resumeUrl: String(form.get("resumeUrl") || "").trim(),
        }),
      });
      onApplied(job.id);
      onClose();
    } catch (requestError) {
      setError(requestError.message);
      setBusy(false);
    }
  }

  return (
    <div className="dialog-backdrop" role="presentation" onMouseDown={(event) => {
      if (event.target === event.currentTarget && !busy) onClose();
    }}>
      <section className="dialog-card" role="dialog" aria-modal="true" aria-labelledby="apply-title">
        <button className="dialog-close" type="button" aria-label="Close dialog" onClick={onClose}>×</button>
        <span className="eyebrow">YOUR NEXT OPPORTUNITY</span>
        <h2 id="apply-title">{alreadyApplied ? "Application submitted" : "Apply to " + job.title}</h2>
        <p className="muted-copy">{job.company} · {job.mode} · Apply by {formatDate(job.deadline)}</p>
        <div className="dialog-job-facts">
          <span><small>Work type</small><strong>{job.type}</strong></span>
          <span><small>Hours</small><strong>{job.hours || "Flexible"}</strong></span>
          <span><small>Compensation</small><strong>{job.pay || "Discussed with employer"}</strong></span>
          {job.shift && <span><small>Shift</small><strong>{job.shift}</strong></span>}
        </div>
        {!!job.skills?.length && <div className="dialog-skills">{job.skills.map((skill) => <span className="skill-tag" key={skill}>{skill}</span>)}</div>}
        {alreadyApplied ? <p className="application-confirmation">Your application is with the employer for review. You can follow its progress from My applications.</p> : (
        <form onSubmit={submit} className="form-stack">
          <label className="field">
            <span>Why are you a good fit?</span>
            <textarea name="coverLetter" minLength={20} maxLength={5000} required rows={6} placeholder="Share a little about your experience and what interests you about this role." />
          </label>
          <label className="field">
            <span>Resume or portfolio link <small>Optional</small></span>
            <input name="resumeUrl" type="url" maxLength={500} placeholder="https://…" />
          </label>
          {error && <p className="form-error" role="alert">{error}</p>}
          <div className="dialog-actions">
            <button type="button" className="button button-quiet" onClick={onClose} disabled={busy}>Cancel</button>
            <button type="submit" className="button button-primary" disabled={busy || expired}>{busy ? "Sending…" : expired ? "Applications closed" : "Submit application"} {!expired && <span aria-hidden="true">↗</span>}</button>
          </div>
        </form>
        )}
      </section>
    </div>
  );
}

export default function JobBrowser({ savedOnly = false }) {
  const { user } = useWorkspaceUser();
  const [jobs, setJobs] = useState([]);
  const [savedIds, setSavedIds] = useState(new Set());
  const [appliedIds, setAppliedIds] = useState(new Set());
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [query, setQuery] = useState("");
  const [type, setType] = useState("");
  const [mode, setMode] = useState("");
  const [sort, setSort] = useState("recommended");
  const [activeJob, setActiveJob] = useState(null);
  const [busyIds, setBusyIds] = useState(new Set());

  useEffect(() => {
    if (!user) return undefined;
    let active = true;
    Promise.all([
      apiRequest(savedOnly ? "/users/me/saved-jobs" : "/jobs"),
      apiRequest("/users/me/applications"),
      savedOnly ? Promise.resolve(null) : apiRequest("/users/me/saved-jobs"),
    ]).then(([opportunities, applications, savedJobs]) => {
      if (!active) return;
      setJobs(opportunities);
      setAppliedIds(new Set(applications.map((application) => application.jobId)));
      setSavedIds(new Set((savedJobs || opportunities).map((job) => job.id)));
    }).catch((requestError) => {
      if (active) setError(requestError.message);
    }).finally(() => {
      if (active) setLoading(false);
    });
    return () => { active = false; };
  }, [savedOnly, user]);

  const visibleJobs = useMemo(() => {
    const needle = query.trim().toLowerCase();
    const results = jobs.filter((job) => job.ownerId !== user?.id && (
      (!needle || `${job.title} ${job.company} ${(job.skills || []).join(" ")}`.toLowerCase().includes(needle))
      && (!type || job.type.toLowerCase() === type.toLowerCase())
      && (!mode || job.mode.toLowerCase() === mode.toLowerCase())
    ));
    if (sort === "pay") results.sort((a, b) => payValue(b.pay) - payValue(a.pay));
    else {
      const skills = (user?.skills || []).map((skill) => skill.toLowerCase());
      results.sort((a, b) => skillOverlap(b, skills) - skillOverlap(a, skills));
    }
    return results;
  }, [jobs, mode, query, sort, type, user?.id, user?.skills]);

  async function toggleSaved(job) {
    setBusyIds((ids) => new Set(ids).add(job.id));
    setError("");
    const wasSaved = savedIds.has(job.id);
    try {
      await apiRequest(`/users/me/saved-jobs/${job.id}`, { method: wasSaved ? "DELETE" : "PUT" });
      setSavedIds((ids) => {
        const next = new Set(ids);
        if (wasSaved) next.delete(job.id);
        else next.add(job.id);
        return next;
      });
      if (savedOnly || wasSaved) setJobs((items) => items.filter((item) => item.id !== job.id));
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setBusyIds((ids) => {
        const next = new Set(ids);
        next.delete(job.id);
        return next;
      });
    }
  }

  function markApplied(jobId) {
    setAppliedIds((ids) => new Set(ids).add(jobId));
  }

  const title = savedOnly ? "Your saved jobs" : "Find your fit";
  const description = savedOnly
    ? "A shortlist of opportunities worth coming back to."
    : "Explore flexible opportunities that match your skills and schedule.";

  return (
    <>
      <div className="page-heading">
        <div><span className="eyebrow">{savedOnly ? "YOUR SHORTLIST" : "OPPORTUNITY BOARD"}</span><h1>{title}</h1><p>{description}</p></div>
        {!savedOnly && <span className="heading-note">Curated for your next move</span>}
      </div>
      <section className="filter-panel">
        <label className="search-field"><span aria-hidden="true">⌕</span><input aria-label="Search jobs" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Search role, company, or skill" /></label>
        <label className="select-field"><span className="sr-only">Job type</span><select value={type} onChange={(event) => setType(event.target.value)}><option value="">All job types</option><option>Part-time</option><option>Internship</option><option>Full-time</option></select></label>
        <label className="select-field"><span className="sr-only">Work mode</span><select value={mode} onChange={(event) => setMode(event.target.value)}><option value="">All work modes</option><option>Remote</option><option>Hybrid</option><option>On-site</option></select></label>
        <label className="select-field"><span className="sr-only">Sort jobs</span><select value={sort} onChange={(event) => setSort(event.target.value)}><option value="recommended">Recommended</option><option value="pay">Pay: high to low</option></select></label>
      </section>
      <div className="results-bar"><span>{loading ? "Finding opportunities…" : `${visibleJobs.length} ${visibleJobs.length === 1 ? "opportunity" : "opportunities"}`}</span><span>Updated just for you</span></div>
      {error && <p className="notice-error" role="alert">{error}</p>}
      {loading ? <div className="loading-panel"><SyncFitLoader compact label="Loading opportunities…" /></div> : (
        <section className="job-list" aria-live="polite">
          {visibleJobs.map((job) => {
            const matches = matchingSkills(job, user?.skills || []);
            return (
            <article className="job-card" key={job.id}>
              <div className="company-mark" aria-hidden="true">{(job.company || "S").slice(0, 1).toUpperCase()}</div>
              <div className="job-main">
                <div className="job-title-row"><div><h2>{job.title}</h2><p>{job.company} <span>·</span> {job.mode}</p></div><button type="button" className={`save-toggle${savedIds.has(job.id) ? " is-saved" : ""}`} onClick={() => toggleSaved(job)} disabled={busyIds.has(job.id)} aria-label={savedIds.has(job.id) ? "Remove from saved jobs" : "Save job"} title={savedIds.has(job.id) ? "Remove saved job" : "Save job"}>{savedIds.has(job.id) ? "♥" : "♡"}</button></div>
                <div className="job-meta"><span>{job.type}</span><span>{job.hours || "Flexible hours"}</span><span>{job.pay || "Compensation discussed"}</span></div>
                <div className="job-bottom"><span className="deadline">Apply by {formatDate(job.deadline)}</span><div className="job-tags"><div className="tag-list">{(job.skills || []).slice(0, 4).map((skill) => <span className="skill-tag" key={skill}>{skill}</span>)}</div>{matches.length > 0 && <span className="skill-match"><WorkspaceIcon name="check" />{matches.length} skill{matches.length === 1 ? "" : "s"} match</span>}</div></div>
                <div className="job-actions">
                  <button type="button" className="text-link" onClick={() => setActiveJob(job)}>View details <span aria-hidden="true">↗</span></button>
                  {appliedIds.has(job.id)
                    ? <span className="status-pill status-accepted">Application sent</span>
                    : <button type="button" className="button button-primary button-small" onClick={() => setActiveJob(job)}>Apply now <span aria-hidden="true">→</span></button>}
                </div>
              </div>
            </article>
            );
          })}
          {!visibleJobs.length && <div className="empty-panel"><span className="empty-icon">{savedOnly ? "♡" : "⌕"}</span><h2>{savedOnly ? "Your shortlist starts here" : "No opportunities found"}</h2><p>{savedOnly ? "Save roles you like and they’ll be waiting for you here." : "Try another search or clear a filter to see more roles."}</p>{savedOnly && <Link href="/jobs" className="button button-primary">Explore opportunities</Link>}</div>}
        </section>
      )}
      {activeJob && <ApplyDialog job={activeJob} alreadyApplied={appliedIds.has(activeJob.id)} onClose={() => setActiveJob(null)} onApplied={markApplied} />}
    </>
  );
}

function payValue(pay = "") {
  const amounts = String(pay).match(/\d[\d,]*(?:\.\d+)?/g);
  return amounts?.length ? Number(amounts[amounts.length - 1].replace(/,/g, "")) : 0;
}

function skillOverlap(job, skills) {
  return matchingSkills(job, skills).length;
}

function matchingSkills(job, skills) {
  const profileSkills = skills.map((skill) => skill.toLowerCase());
  return (job.skills || []).filter((skill) => profileSkills.includes(skill.toLowerCase()));
}
