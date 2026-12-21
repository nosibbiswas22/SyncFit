"use client";

import { useState } from "react";
import { apiRequest, initials } from "@/lib/web-api";
import { useWorkspaceUser } from "@/components/WorkspaceShell";
import SyncFitLoader from "@/components/SyncFitLoader";

export default function ProfilePage() {
  const { user, setUser } = useWorkspaceUser();
  if (!user) return <div className="loading-panel"><SyncFitLoader compact label="Loading your profile…" /></div>;
  return <ProfileEditor user={user} onUserUpdate={setUser} />;
}

function ProfileEditor({ user, onUserUpdate }) {
  const [form, setForm] = useState(() => profileFormFromUser(user));
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const completionFields = [
    user.fullName,
    user.professionalTitle,
    user.university,
    user.department,
    user.skills?.length ? user.skills.join("") : "",
    user.bio,
  ];
  const completedFields = completionFields.filter((value) => String(value || "").trim()).length;
  const completion = Math.round((completedFields / completionFields.length) * 100);
  const baseForm = profileFormFromUser(user);
  const isDirty = Object.keys(form).some((field) => form[field] !== baseForm[field]);

  function updateField(event) {
    setForm((current) => ({ ...current, [event.target.name]: event.target.value }));
  }

  async function saveProfile(event) {
    event.preventDefault();
    setBusy(true);
    setMessage("");
    setError("");
    try {
      const updated = await apiRequest("/users/me", {
        method: "PATCH",
        body: JSON.stringify({
          ...form,
          skills: form.skills.split(",").map((skill) => skill.trim()).filter(Boolean),
        }),
      });
      setForm(profileFormFromUser(updated));
      onUserUpdate(updated);
      setMessage("Your profile has been saved.");
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <>
      <div className="page-heading"><div><span className="eyebrow">YOUR PROFESSIONAL STORY</span><h1>My profile</h1><p>Help employers understand your background, strengths, and goals.</p></div></div>
      <div className="profile-layout">
        <div className="profile-main-column">
          <section className="profile-identity surface-panel">
            <span className="avatar avatar-large">{initials(user.fullName)}</span>
            <div className="profile-identity-copy">
              <span className="eyebrow">CANDIDATE PROFILE</span>
              <h2>{user.fullName}</h2>
              <p>{user.email}</p>
              <span className="profile-title-line">{user.professionalTitle || "Add a professional title to introduce yourself."}</span>
              {(user.university || user.department) && <span className="profile-education">{[user.department, user.university].filter(Boolean).join(" · ")}</span>}
            </div>
            <span className="profile-badge">CANDIDATE + EMPLOYER</span>
            {(user.skills || []).length > 0 && <div className="profile-skill-list">{user.skills.map((skill) => <span className="skill-tag" key={skill}>{skill}</span>)}</div>}
            {user.bio && <p className="profile-bio">{user.bio}</p>}
          </section>
          <section className="surface-panel profile-edit-panel">
            <div className="section-heading"><div><span className="eyebrow">PROFILE DETAILS</span><h2>Make your profile yours</h2><p className="muted-copy">Your profile details are shared with an employer when you apply.</p></div></div>
        <form onSubmit={saveProfile} className="job-form">
          <div className="profile-form-section field-span-two"><span className="profile-section-number">01</span><div><h3>About you</h3><p>Start with the details people use to understand who you are.</p></div></div>
          <label className="field"><span>Full name</span><input name="fullName" value={form.fullName} onChange={updateField} required maxLength={120} /></label>
          <label className="field field-span-two"><span>Professional title</span><input name="professionalTitle" value={form.professionalTitle} onChange={updateField} maxLength={120} placeholder="e.g. Computer Science student" /><small>Use a short headline to describe what you do or want to do.</small></label>
          <div className="profile-form-section field-span-two"><span className="profile-section-number">02</span><div><h3>Education &amp; skills</h3><p>Show employers the areas you know and the experience you are building.</p></div></div>
          <label className="field"><span>University</span><input name="university" value={form.university} onChange={updateField} maxLength={160} placeholder="Your university" /></label>
          <label className="field"><span>Department</span><input name="department" value={form.department} onChange={updateField} maxLength={160} placeholder="Your department" /></label>
          <label className="field field-span-two"><span>Skills <small>Separate with commas</small></span><input name="skills" value={form.skills} onChange={updateField} placeholder="Research, teamwork, JavaScript…" /><small>Add the skills you would like employers to notice.</small></label>
          <div className="profile-form-section field-span-two"><span className="profile-section-number">03</span><div><h3>Your introduction</h3><p>Give people a little context about your interests and goals.</p></div></div>
          <label className="field field-span-two"><span>About you</span><textarea name="bio" value={form.bio} onChange={updateField} maxLength={2000} rows={5} placeholder="Share a short introduction, your interests, or the kind of work you’re looking for." /><small>{form.bio.length}/2000 characters</small></label>
          <div className="form-actions field-span-two">{message && <span className="success-message" role="status">{message}</span>}{error && <span className="form-error" role="alert">{error}</span>}<button type="button" className="button button-quiet" onClick={() => { setForm(baseForm); setMessage(""); setError(""); }} disabled={busy || !isDirty}>Discard changes</button><button type="submit" className="button button-primary" disabled={busy || !isDirty}>{busy ? "Saving…" : "Save profile"} <span aria-hidden="true">↗</span></button></div>
        </form>
          </section>
        </div>
        <aside className="profile-progress surface-panel">
          <span className="eyebrow">PROFILE CHECKLIST</span>
          <div className="profile-progress-heading"><h2>Profile completion</h2><strong>{completion}%</strong></div>
          <div className="profile-progress-track" role="progressbar" aria-label="Profile completion" aria-valuemin="0" aria-valuemax="100" aria-valuenow={completion}><span style={{ width: `${completion}%` }} /></div>
          <p>{completedFields === completionFields.length ? "Your profile is looking complete." : "A little more detail can help employers get to know you."}</p>
          <ul className="profile-checklist">
            {[
              ["Full name", Boolean(user.fullName)],
              ["Professional title", Boolean(user.professionalTitle)],
              ["University", Boolean(user.university)],
              ["Department", Boolean(user.department)],
              ["At least one skill", Boolean(user.skills?.length)],
              ["Short introduction", Boolean(user.bio)],
            ].map(([label, complete]) => <li key={label} className={complete ? "is-complete" : ""}><span aria-hidden="true">{complete ? "✓" : "○"}</span>{label}</li>)}
          </ul>
          <span className="profile-privacy-note">Your email stays private until you apply.</span>
        </aside>
      </div>
    </>
  );
}

function profileFormFromUser(user) {
  return {
    fullName: user.fullName || "",
    professionalTitle: user.professionalTitle || "",
    university: user.university || "",
    department: user.department || "",
    skills: (user.skills || []).join(", "),
    bio: user.bio || "",
  };
}
