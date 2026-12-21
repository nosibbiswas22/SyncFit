"use client";

import Image from "next/image";
import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { Suspense, useState } from "react";
import { apiRequest } from "@/lib/web-api";
import SyncFitLoader from "@/components/SyncFitLoader";

function LoginForm() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const [creating, setCreating] = useState(searchParams.get("mode") === "signup");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");

  async function submit(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    const form = new FormData(event.currentTarget);
    const fullName = String(form.get("fullName") || "").trim();
    const email = String(form.get("email") || "").trim();
    const password = String(form.get("password") || "");
    if (creating && password !== form.get("confirmPassword")) {
      setError("Your passwords do not match.");
      setBusy(false);
      return;
    }
    try {
      await apiRequest(creating ? "/auth/signup" : "/auth/login", {
        method: "POST",
        body: JSON.stringify(creating ? { fullName, email, password } : { email, password }),
      });
      const returnTo = searchParams.get("returnTo");
      router.replace(returnTo?.startsWith("/") && !returnTo.startsWith("//") ? returnTo : "/dashboard");
    } catch (requestError) {
      setError(requestError.message);
      setBusy(false);
    }
  }

  return (
    <main className="auth-page">
      <section className="auth-story">
        <Link href="/" className="auth-brand"><Image src="/syncfit-full-logo.png" alt="SyncFit" width={175} height={56} priority /></Link>
        <div className="auth-story-copy">
          <span className="story-label"><span className="story-dot" /> YOUR CAREER, IN MOTION</span>
          <h1>Work that fits<br />your <em>life.</em></h1>
          <p>Find flexible opportunities, build your profile, and keep every next step in one place.</p>
          <div className="story-points">
            <div><span>01</span><p>Discover roles that match your skills and schedule.</p></div>
            <div><span>02</span><p>Track applications from submitted to decision.</p></div>
            <div><span>03</span><p>Post opportunities and meet your next teammate.</p></div>
          </div>
        </div>
        <small className="auth-copyright">© 2026 SyncFit · Skills meet opportunity</small>
      </section>
      <section className="auth-panel">
        <div className="auth-panel-top"><Link href="/" className="text-link">← Back to home</Link><span>Secure account access</span></div>
        <div className="auth-card">
          <span className="eyebrow">{creating ? "GET STARTED" : "WELCOME BACK"}</span>
          <h2>{creating ? "Create your account" : "Sign in to SyncFit"}</h2>
          <p className="auth-subtitle">{creating ? "One account for finding work and building a team." : "Pick up where your next opportunity begins."}</p>
          <form onSubmit={submit} className="form-stack">
            {creating && <label className="field"><span>Full name</span><input name="fullName" autoComplete="name" required maxLength={120} placeholder="Your full name" /></label>}
            <label className="field"><span>Email address</span><input type="email" name="email" autoComplete="email" required maxLength={254} placeholder="you@example.com" /></label>
            <label className="field"><span>Password</span><input type="password" name="password" autoComplete={creating ? "new-password" : "current-password"} minLength={8} maxLength={128} required placeholder={creating ? "At least 8 characters" : "Enter your password"} /></label>
            {creating && <label className="field"><span>Confirm password</span><input type="password" name="confirmPassword" autoComplete="new-password" minLength={8} maxLength={128} required placeholder="Enter your password again" /></label>}
            {error && <p className="form-error" role="alert">{error}</p>}
            <button className="button button-primary button-wide" type="submit" disabled={busy}>
              {busy ? "Please wait…" : creating ? "Create account" : "Sign in"} <span aria-hidden="true">↗</span>
            </button>
          </form>
          <p className="auth-switch">
            {creating ? "Already have an account?" : "New to SyncFit?"}{" "}
            <button type="button" onClick={() => { setCreating(!creating); setError(""); }}>
              {creating ? "Sign in" : "Create an account"}
            </button>
          </p>
          <p className="auth-privacy">By continuing, you agree to use SyncFit responsibly. Your account data is protected.</p>
        </div>
      </section>
    </main>
  );
}

export default function LoginPage() {
  return <Suspense fallback={<main className="screen-state"><SyncFitLoader label="Preparing sign in…" /></main>}><LoginForm /></Suspense>;
}
