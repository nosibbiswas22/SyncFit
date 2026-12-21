"use client";

import Link from "next/link";
import { useEffect, useState } from "react";
import { apiRequest, formatDate } from "@/lib/web-api";
import { useWorkspaceUser, WorkspaceIcon } from "@/components/WorkspaceShell";
import SyncFitLoader from "@/components/SyncFitLoader";

export default function DashboardPage() {
  const { user } = useWorkspaceUser();
  const [data, setData] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    if (!user) return undefined;
    let active = true;
    Promise.all([
      apiRequest("/jobs"),
      apiRequest("/users/me/applications"),
      apiRequest("/users/me/saved-jobs"),
      apiRequest("/users/me/jobs"),
    ]).then(([jobs, applications, savedJobs, myJobs]) => {
      if (active) setData({ jobs, applications, savedJobs, myJobs });
    }).catch((requestError) => {
      if (active) setError(requestError.message);
    });
    return () => { active = false; };
  }, [user]);

  const firstName = user?.fullName?.split(/\s+/)[0] || "there";
  const appliedIds = new Set((data?.applications || []).map((application) => application.jobId));
  const skills = (user?.skills || []).map((skill) => skill.toLowerCase());
  const recommendations = (data?.jobs || [])
    .filter((job) => job.ownerId !== user?.id && !appliedIds.has(job.id))
    .sort((a, b) => overlap(b, skills) - overlap(a, skills))
    .slice(0, 3);

  return (
    <>
      <section className="dashboard-welcome">
        <div><span className="eyebrow">YOUR SYNCFIT WORKSPACE</span><h1>Welcome back, {firstName}.</h1><p>Make progress on the opportunities that matter to you.</p></div>
        <Link href="/jobs" className="button button-light">Explore jobs <span aria-hidden="true">↗</span></Link>
        <div className="welcome-orbit" aria-hidden="true"><span>SF</span></div>
      </section>
      {error && <p className="notice-error" role="alert">{error}</p>}
      <section className="stats-grid" aria-label="Workspace stats">
        <Stat label="Applications sent" value={data ? data.applications.length : "—"} icon="applications" tone="green" />
        <Stat label="Saved opportunities" value={data ? data.savedJobs.length : "—"} icon="saved" tone="lavender" />
        <Stat label="Your job listings" value={data ? data.myJobs.length : "—"} icon="briefcase" tone="amber" />
      </section>
      <div className="dashboard-grid">
        <section className="surface-panel">
          <div className="section-heading"><div><span className="eyebrow">KEEP MOVING</span><h2>Recent applications</h2></div><Link href="/applications" className="text-link">View all <span aria-hidden="true">→</span></Link></div>
          {!data ? <LoadingLine /> : data.applications.length ? (
            <div className="activity-list">{data.applications.slice(0, 4).map((application) => (
              <article className="activity-row" key={application.id}>
                <span className="company-mark company-mark-small" aria-hidden="true">{companyInitials(application.job?.company)}</span>
                <div className="activity-copy"><strong>{application.job?.title || "Opportunity"}</strong><span>{application.job?.company || "Company"} · Applied {formatDate(application.appliedAt)}</span></div>
                <Status status={application.status} />
              </article>
            ))}</div>
          ) : <EmptyInline title="Your next move starts here" text="Find a role that fits and your applications will show up here." href="/jobs" link="Browse jobs" />}
        </section>
        <aside className="quick-panel">
          <span className="eyebrow">QUICK ACTIONS</span><h2>What would you like to do?</h2>
          <Link href="/jobs" className="quick-action"><span className="quick-action-icon"><WorkspaceIcon name="search" /></span><span><strong>Find a job</strong><small>Explore open opportunities</small></span><b>→</b></Link>
          <Link href="/saved-jobs" className="quick-action"><span className="quick-action-icon"><WorkspaceIcon name="saved" /></span><span><strong>Review saved jobs</strong><small>Return to your shortlist</small></span><b>→</b></Link>
          <Link href="/my-jobs" className="quick-action"><span className="quick-action-icon"><WorkspaceIcon name="briefcase" /></span><span><strong>Post an opportunity</strong><small>Connect with candidates</small></span><b>→</b></Link>
        </aside>
      </div>
      <section className="surface-panel recommendation-panel">
        <div className="section-heading"><div><span className="eyebrow">A GOOD PLACE TO START</span><h2>Opportunities to explore</h2></div><Link href="/jobs" className="text-link">Browse all jobs <span aria-hidden="true">→</span></Link></div>
        {!data ? <LoadingLine /> : recommendations.length ? <div className="recommendation-grid">{recommendations.map((job) => (
          <article className="recommendation-card" key={job.id}>
            <span className="company-mark" aria-hidden="true">{companyInitials(job.company)}</span><span className="skill-tag">{job.mode}</span>
            <h3>{job.title}</h3><p>{job.company} · {job.type}</p>
            <div className="recommendation-foot"><span>Apply by {formatDate(job.deadline)}</span><Link href="/jobs">View role <span aria-hidden="true">↗</span></Link></div>
          </article>
        ))}</div> : <EmptyInline title="All caught up" text="New open roles will appear here as they become available." href="/jobs" link="Explore jobs" />}
      </section>
    </>
  );
}

function Stat({ label, value, icon, tone }) {
  return <article className="stat-card"><span className={`stat-icon ${tone}`}><WorkspaceIcon name={icon} /></span><div><span>{label}</span><strong>{value}</strong></div></article>;
}

function Status({ status }) {
  const value = (status || "PENDING").toLowerCase();
  return <span className={`status-pill status-${value}`}>{value[0].toUpperCase() + value.slice(1)}</span>;
}

function LoadingLine() {
  return <div className="loading-panel compact"><SyncFitLoader compact label="Loading your activity…" /></div>;
}

function EmptyInline({ title, text, href, link }) {
  return <div className="empty-inline"><strong>{title}</strong><p>{text}</p><Link href={href} className="text-link">{link} <span aria-hidden="true">→</span></Link></div>;
}

function overlap(job, skills) {
  return (job.skills || []).reduce((total, skill) => total + Number(skills.includes(skill.toLowerCase())), 0);
}

function companyInitials(company = "") {
  const letters = company.trim().split(/\s+/).filter(Boolean).slice(0, 2).map((part) => part[0].toUpperCase());
  return letters.join("") || "S";
}
