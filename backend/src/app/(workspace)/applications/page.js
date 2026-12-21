"use client";

import Link from "next/link";
import { useEffect, useState } from "react";
import { apiRequest, formatDate } from "@/lib/web-api";
import { useWorkspaceUser } from "@/components/WorkspaceShell";
import SyncFitLoader from "@/components/SyncFitLoader";

export default function ApplicationsPage() {
  const { user } = useWorkspaceUser();
  const [applications, setApplications] = useState([]);
  const [statusFilter, setStatusFilter] = useState("ALL");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    if (!user) return undefined;
    let active = true;
    apiRequest("/users/me/applications")
      .then((items) => { if (active) setApplications(items); })
      .catch((requestError) => { if (active) setError(requestError.message); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [user]);

  const visibleApplications = applications.filter((application) => (
    statusFilter === "ALL" || application.status === statusFilter
  ));
  const filters = [
    { value: "ALL", label: "All applications", count: applications.length },
    { value: "PENDING", label: "In review", count: applications.filter((item) => item.status === "PENDING").length },
    { value: "ACCEPTED", label: "Accepted", count: applications.filter((item) => item.status === "ACCEPTED").length },
    { value: "REJECTED", label: "Closed", count: applications.filter((item) => item.status === "REJECTED").length },
  ];

  return (
    <>
      <div className="page-heading"><div><span className="eyebrow">YOUR JOB SEARCH</span><h1>My applications</h1><p>Keep track of where you&apos;ve applied and what comes next.</p></div><Link href="/jobs" className="button button-primary">Find opportunities <span aria-hidden="true">↗</span></Link></div>
      <section className="summary-strip"><span><strong>{applications.length}</strong> applications submitted</span><span><strong>{applications.filter((item) => item.status === "PENDING").length}</strong> awaiting a decision</span><span><strong>{applications.filter((item) => item.status === "ACCEPTED").length}</strong> accepted</span></section>
      <nav className="application-filters" aria-label="Filter applications">
        {filters.map((filter) => (
          <button key={filter.value} type="button" className={statusFilter === filter.value ? "application-filter active" : "application-filter"} aria-pressed={statusFilter === filter.value} onClick={() => setStatusFilter(filter.value)}>
            {filter.label}<span>{filter.count}</span>
          </button>
        ))}
      </nav>
      {error && <p className="notice-error" role="alert">{error}</p>}
      {loading ? <div className="loading-panel"><SyncFitLoader compact label="Loading your applications…" /></div> : visibleApplications.length ? (
        <div className="application-list">{visibleApplications.map((application) => {
          const job = application.job;
          const status = (application.status || "PENDING").toLowerCase();
          return (
            <article className="application-card" key={application.id}>
              <div className="company-mark" aria-hidden="true">{companyInitials(job?.company)}</div>
              <div className="application-main"><div className="job-title-row"><div><h2>{job?.title || "Role no longer available"}</h2><p>{job?.company || "Opportunity"}{job?.mode && <> <span>·</span> {job.mode}</>}</p></div><span className={`status-pill status-${status}`}>{status[0].toUpperCase() + status.slice(1)}</span></div>
                <div className="application-meta"><span>Submitted {formatDate(application.appliedAt)}</span>{job && <><span>Deadline {formatDate(job.deadline)}</span><span>{job.type}</span></>}</div>
                <details className="application-details">
                  <summary>Application details</summary>
                  <p>{application.coverLetter || "No application note was included."}</p>
                  {application.resumeUrl && <a className="text-link" href={application.resumeUrl} target="_blank" rel="noreferrer">Open resume or portfolio <span aria-hidden="true">↗</span></a>}
                </details>
              </div>
            </article>
          );
        })}</div>
      ) : applications.length ? <div className="empty-panel"><span className="empty-icon">▤</span><h2>No {statusFilter.toLowerCase()} applications</h2><p>Choose another status to see more of your application history.</p><button type="button" className="button button-quiet" onClick={() => setStatusFilter("ALL")}>Show all applications</button></div> : <div className="empty-panel"><span className="empty-icon">↗</span><h2>Your next opportunity is out there</h2><p>When you apply, you&apos;ll be able to follow its status here.</p><Link href="/jobs" className="button button-primary">Browse open roles</Link></div>}
    </>
  );
}

function companyInitials(company = "") {
  const letters = company.trim().split(/\s+/).filter(Boolean).slice(0, 2).map((part) => part[0].toUpperCase());
  return letters.join("") || "S";
}
