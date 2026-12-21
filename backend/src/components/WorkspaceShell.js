"use client";

import Link from "next/link";
import Image from "next/image";
import { createContext, useContext, useEffect, useRef, useState } from "react";
import { usePathname, useRouter } from "next/navigation";
import { apiRequest, initials } from "@/lib/web-api";
import SyncFitLoader from "@/components/SyncFitLoader";

const UserContext = createContext(null);

const navigation = [
  { href: "/dashboard", label: "Overview", icon: "overview" },
  { href: "/jobs", label: "Find jobs", icon: "search" },
  { href: "/saved-jobs", label: "Saved jobs", icon: "saved" },
  { href: "/applications", label: "My applications", icon: "applications" },
  { href: "/my-jobs", label: "Manage jobs", icon: "briefcase" },
  { href: "/profile", label: "My profile", icon: "profile" },
];

export function WorkspaceIcon({ name }) {
  const icons = {
    overview: <><rect x="3" y="3" width="8" height="8" rx="1.5" /><rect x="13" y="3" width="8" height="5" rx="1.5" /><rect x="13" y="10" width="8" height="11" rx="1.5" /><rect x="3" y="13" width="8" height="8" rx="1.5" /></>,
    search: <><circle cx="10.8" cy="10.8" r="6.8" /><path d="m16 16 4.2 4.2" /></>,
    saved: <path d="M6 4.5A1.5 1.5 0 0 1 7.5 3h9A1.5 1.5 0 0 1 18 4.5V21l-6-3.8L6 21V4.5Z" />,
    applications: <><path d="M7 3h7l5 5v13H7a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2Z" /><path d="M14 3v5h5M9 13h6m-6 4h6" /></>,
    briefcase: <><rect x="3" y="7" width="18" height="14" rx="2" /><path d="M8 7V5a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2M3 12h18m-11 0v2h4v-2" /></>,
    profile: <><circle cx="12" cy="8" r="3.5" /><path d="M4.5 21a7.5 7.5 0 0 1 15 0" /></>,
    check: <path d="m5 12 4 4L19 6" />,
    logout: <><path d="M10 17l5-5-5-5m5 5H3" /><path d="M12 3h6a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-6" /></>,
    workspace: <><path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20" /><path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2Z" /><path d="m9 9 2 2 4-4" /></>,
  };
  return (
    <svg aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round">
      {icons[name]}
    </svg>
  );
}

export function useWorkspaceUser() {
  return useContext(UserContext);
}

export default function WorkspaceShell({ children }) {
  const pathname = usePathname();
  const router = useRouter();
  const mainRef = useRef(null);
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState("");
  const [loggingOut, setLoggingOut] = useState(false);

  useEffect(() => {
    mainRef.current?.scrollTo(0, 0);
    if (window.matchMedia("(max-width: 820px)").matches) window.scrollTo(0, 0);
  }, [pathname]);

  useEffect(() => {
    let active = true;
    apiRequest("/users/me")
      .then((profile) => {
        if (active) {
          setUser(profile);
          setLoadError("");
        }
      })
      .catch((error) => {
        if (!active) return;
        if (error.status === 401) {
          setUser(null);
          router.replace(`/login?returnTo=${encodeURIComponent(pathname || "/dashboard")}`);
        } else {
          setLoadError(error.message);
        }
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => { active = false; };
  }, [pathname, router]);

  async function signOut() {
    setLoggingOut(true);
    setLoadError("");
    try {
      await apiRequest("/auth/logout", { method: "POST" });
      router.replace("/");
    } catch (error) {
      setLoadError(error.message);
      setLoggingOut(false);
    }
  }

  return (
    <UserContext.Provider value={{ user, setUser }}>
      <div className="workspace">
        <aside className="sidebar">
          <Link href="/dashboard" className="brand-lockup" aria-label="SyncFit dashboard">
            <Image src="/syncfit-full-logo.png" alt="SyncFit" width={174} height={55} priority />
          </Link>
          <p className="nav-caption">WORKSPACE</p>
          <nav className="side-nav" aria-label="Workspace navigation">
            {navigation.map((item) => (
              <Link
                key={item.href}
                href={item.href}
                className={`nav-item${pathname === item.href ? " nav-item-active" : ""}`}
                aria-current={pathname === item.href ? "page" : undefined}
              >
                <span className="nav-icon"><WorkspaceIcon name={item.icon} /></span>
                {item.label}
              </Link>
            ))}
          </nav>
          <div className="sidebar-bottom">
            <div className="account-summary">
              <span className="avatar">{initials(user?.fullName || "SyncFit")}</span>
              <span className="account-copy">
                <strong>{user?.fullName || "SyncFit member"}</strong>
                <small>{user?.professionalTitle || "Your workspace"}</small>
              </span>
            </div>
            {loadError && <p className="inline-error" role="alert">{loadError}</p>}
            {user && <button type="button" className="signout-button" onClick={signOut} disabled={loggingOut}>
              <WorkspaceIcon name="logout" />{loggingOut ? "Signing out…" : "Sign out"}
            </button>}
          </div>
        </aside>
        <div className="workspace-main" ref={mainRef}>
          <header className="topbar">
            <div className="topbar-context">
              {/* <span className="topbar-context-icon"><WorkspaceIcon name="workspace" /></span> */}
              <div className="topbar-context-copy"><span className="topbar-kicker">YOUR CAREER, IN SYNC</span><p>Your search, applications, and progress—in one place.</p></div>
            </div>
            <div className="topbar-actions">
              <Link href="/jobs" className="button button-primary topbar-action">Browse jobs <span aria-hidden="true">↗</span></Link>
            </div>
          </header>
          <main className={`page-content${user ? "" : " workspace-content-hidden"}`} aria-hidden={!user}>
            {children}
          </main>
          <footer className="workspace-footer">SyncFit · Skills meet opportunity</footer>
        </div>
      </div>
      {(!user || loading) && (
        <div className="workspace-gate" role="status" aria-live="polite">
          {loading
            ? <div className="workspace-gate-card"><SyncFitLoader compact label="Preparing your SyncFit workspace…" /></div>
            : <div className="state-card"><p className="eyebrow">WORKSPACE UNAVAILABLE</p><h1>We couldn&apos;t load your account.</h1><p>{loadError || "Sign in to continue to SyncFit."}</p><Link className="button button-primary" href="/login">Go to sign in</Link></div>}
        </div>
      )}
    </UserContext.Provider>
  );
}
