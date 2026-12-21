"use client";

import { useEffect, useState } from "react";
import { apiRequest, formatDate } from "@/lib/web-api";
import { useWorkspaceUser } from "@/components/WorkspaceShell";
import SyncFitLoader from "@/components/SyncFitLoader";

const initialForm = () => ({
  title: "", company: "", mode: "Remote", type: "Part-time", hours: "",
  pay: "", shift: "", deadline: new Date(Date.now() + 30 * 86400000).toISOString().slice(0, 10), skills: "",
});
const emptyForm = {
  title: "", company: "", mode: "Remote", type: "Part-time", hours: "",
  pay: "", shift: "", deadline: "", skills: "",
};

export default function MyJobsPage() {
  const { user } = useWorkspaceUser();
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [creating, setCreating] = useState(false);
  const [form, setForm] = useState(emptyForm);
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    if (!user) return undefined;
    let active = true;
    apiRequest("/users/me/jobs")
      .then((items) => { if (active) setJobs(items); })
      .catch((requestError) => { if (active) setError(requestError.message); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [user]);

  function updateField(event) {
    setForm((current) => ({ ...current, [event.target.name]: event.target.value }));
  }

  function toggleCreateForm() {
    if (!creating) setForm(initialForm());
    setCreating(!creating);
    setError("");
  }

  async function createJob(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      const created = await apiRequest("/jobs", {
        method: "POST",
        body: JSON.stringify({
          ...form,
          skills: form.skills.split(",").map((skill) => skill.trim()).filter(Boolean),
        }),
      });
      setJobs((items) => [created, ...items]);
      setForm(initialForm());
      setCreating(false);
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <>
      <div className="page-heading"><div><span className="eyebrow">EMPLOYER WORKSPACE</span><h1>Manage your jobs</h1><p>Publish opportunities and review the people who apply.</p></div><button type="button" className="button button-primary" onClick={toggleCreateForm}>{creating ? "Cancel" : "＋ Post a job"}</button></div>
      {error && <p className="notice-error" role="alert">{error}</p>}
      {creating && (
        <section className="surface-panel create-job-panel">
          <div className="section-heading"><div><span className="eyebrow">NEW OPPORTUNITY</span><h2>Create a job listing</h2></div></div>
          <form onSubmit={createJob} className="job-form">
            <label className="field field-span-two"><span>Job title</span><input name="title" value={form.title} onChange={updateField} required maxLength={160} placeholder="e.g. Frontend Developer Intern" /></label>
            <label className="field"><span>Company or organization</span><input name="company" value={form.company} onChange={updateField} required maxLength={160} placeholder="Your organization" /></label>
            <label className="field"><span>Application deadline</span><input name="deadline" type="date" min={new Date().toISOString().slice(0, 10)} value={form.deadline} onChange={updateField} required /></label>
            <label className="field"><span>Work type</span><select name="type" value={form.type} onChange={updateField}><option>Part-time</option><option>Internship</option><option>Full-time</option></select></label>
            <label className="field"><span>Work mode</span><select name="mode" value={form.mode} onChange={updateField}><option>Remote</option><option>Hybrid</option><option>On-site</option></select></label>
            <label className="field"><span>Hours per day</span><input name="hours" value={form.hours} onChange={updateField} maxLength={80} placeholder="e.g. 4 hours" /></label>
            <label className="field"><span>Monthly compensation</span><input name="pay" value={form.pay} onChange={updateField} maxLength={80} placeholder="e.g. ৳ 12,000" /></label>
            <label className="field field-span-two"><span>Shift</span><input name="shift" value={form.shift} onChange={updateField} maxLength={80} placeholder="e.g. 4:00 PM – 8:00 PM" /></label>
            <label className="field field-span-two"><span>Skills <small>Separate with commas</small></span><input name="skills" value={form.skills} onChange={updateField} placeholder="JavaScript, React, Communication" /></label>
            <div className="form-actions field-span-two"><button type="button" className="button button-quiet" onClick={() => setCreating(false)} disabled={busy}>Cancel</button><button type="submit" className="button button-primary" disabled={busy}>{busy ? "Publishing…" : "Publish opportunity"} <span aria-hidden="true">↗</span></button></div>
          </form>
        </section>
      )}
      <div className="results-bar"><span>{loading ? "Loading your listings…" : `${jobs.length} ${jobs.length === 1 ? "listing" : "listings"}`}</span><span>Select a listing to review applicants</span></div>
      {loading ? <div className="loading-panel"><SyncFitLoader compact label="Loading job listings…" /></div> : jobs.length ? (
        <div className="managed-job-list">{jobs.map((job) => <ManagedJob key={job.id} job={job} />)}</div>
      ) : <div className="empty-panel"><span className="empty-icon">＋</span><h2>Your employer workspace is ready</h2><p>Publish your first role to start receiving applications.</p><button className="button button-primary" type="button" onClick={() => setCreating(true)}>Create your first job</button></div>}
    </>
  );
}

function ManagedJob({ job }) {
  const [expanded, setExpanded] = useState(false);
  const [applicants, setApplicants] = useState(null);
  const [error, setError] = useState("");
  const [busyId, setBusyId] = useState("");
  const expired = job.deadline < new Date().toISOString().slice(0, 10);

  async function showApplicants() {
    const opening = !expanded;
    setExpanded(opening);
    if (!opening || applicants) return;
    setError("");
    try {
      setApplicants(await apiRequest(`/jobs/${job.id}/applications`));
    } catch (requestError) {
      setError(requestError.message);
    }
  }

  async function updateStatus(applicationId, status) {
    setBusyId(applicationId);
    setError("");
    try {
      const updated = await apiRequest(`/applications/${applicationId}/status`, {
        method: "PATCH",
        body: JSON.stringify({ status }),
      });
      setApplicants((items) => items.map((item) => item.id === updated.id ? updated : item));
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setBusyId("");
    }
  }

  return (
    <article className="managed-job-card">
      <button type="button" className="managed-job-summary" onClick={showApplicants} aria-expanded={expanded}>
        <span className="company-mark">{(job.company || "S").slice(0, 1)}</span>
        <span className="managed-job-copy"><strong>{job.title}</strong><small>{job.company} · {job.type} · {job.mode}</small><small>Apply by {formatDate(job.deadline)} · {job.pay || "Compensation discussed"}</small></span>
        <span className="managed-count">{applicants ? applicants.length : "Review"}<small>{applicants ? "applicants" : "candidates"}</small></span>
        <span className={`status-pill ${expired ? "status-rejected" : "status-accepted"}`}>{expired ? "Closed" : "Active"}</span>
        <span className="expand-icon" aria-hidden="true">{expanded ? "−" : "+"}</span>
      </button>
      {expanded && <div className="applicant-panel">
        <div className="section-heading"><div><span className="eyebrow">CANDIDATE REVIEW</span><h3>Applicants for {job.title}</h3></div></div>
        {error && <p className="notice-error" role="alert">{error}</p>}
        {!applicants && !error && <div className="loading-panel compact"><SyncFitLoader compact label="Loading candidates…" /></div>}
        {applicants?.length === 0 && <p className="empty-copy">No applications yet. New candidates will appear here.</p>}
        {applicants?.map((applicant) => {
          const status = (applicant.status || "PENDING").toLowerCase();
          return (
            <article className="candidate-row" key={applicant.id}>
              <span className="avatar">{(applicant.candidate?.name || "C").slice(0, 1).toUpperCase()}</span>
              <div className="candidate-copy"><strong>{applicant.candidate?.name || "Candidate"}</strong><span>{applicant.candidate?.headline || applicant.candidate?.email}</span><p>{applicant.coverLetter}</p>{applicant.resumeUrl && <a className="text-link" href={applicant.resumeUrl} target="_blank" rel="noreferrer">View resume or portfolio ↗</a>}</div>
              <div className="candidate-actions"><span className={`status-pill status-${status}`}>{status[0].toUpperCase() + status.slice(1)}</span><button type="button" className="button button-small button-quiet" disabled={busyId === applicant.id || status === "accepted"} onClick={() => updateStatus(applicant.id, "ACCEPTED")}>Accept</button><button type="button" className="button button-small button-quiet danger-button" disabled={busyId === applicant.id || status === "rejected"} onClick={() => updateStatus(applicant.id, "REJECTED")}>Decline</button></div>
            </article>
          );
        })}
      </div>}
    </article>
  );
}
