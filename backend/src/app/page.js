import Image from "next/image";

const repositoryUrl = "https://github.com/nosibbiswas22/SyncFit-app";
const releasesUrl = `${repositoryUrl}/releases`;
const installerUrl = "/SyncFit-1.1.0.exe";

const features = [
  {
    number: "01",
    title: "Find the right opportunity",
    description: "Explore remote, hybrid, and on-site roles with filters that help you focus.",
  },
  {
    number: "02",
    title: "Keep your search in sync",
    description: "Save interesting jobs and keep track of every application from one place.",
  },
  {
    number: "03",
    title: "Show what you can do",
    description: "Build your profile, share your skills, and connect with opportunities.",
  },
];

function DownloadIcon() {
  return (
    <svg aria-hidden="true" viewBox="0 0 24 24" fill="none" className="h-5 w-5">
      <path d="M12 3v11m0 0 4-4m-4 4-4-4M5 17v3h14v-3" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  );
}

function GithubIcon() {
  return (
    <svg aria-hidden="true" viewBox="0 0 24 24" fill="currentColor" className="h-5 w-5">
      <path d="M12 .9a11.1 11.1 0 0 0-3.51 21.63c.56.1.76-.24.76-.54v-2.08c-3.1.67-3.76-1.32-3.76-1.32-.5-1.28-1.24-1.62-1.24-1.62-1.01-.69.08-.68.08-.68 1.12.08 1.71 1.15 1.71 1.15.99 1.7 2.6 1.21 3.23.93.1-.72.39-1.21.7-1.49-2.48-.28-5.09-1.24-5.09-5.52 0-1.22.44-2.22 1.15-3-.12-.28-.5-1.42.11-2.95 0 0 .94-.3 3.05 1.15a10.6 10.6 0 0 1 5.55 0c2.12-1.45 3.05-1.15 3.05-1.15.61 1.53.23 2.67.11 2.95.72.78 1.15 1.78 1.15 3 0 4.29-2.62 5.23-5.11 5.51.4.35.75 1.02.75 2.06v3.06c0 .3.2.65.77.54A11.1 11.1 0 0 0 12 .9Z" />
    </svg>
  );
}

function ArrowIcon() {
  return (
    <svg aria-hidden="true" viewBox="0 0 24 24" fill="none" className="h-4 w-4">
      <path d="M5 12h14m-6-6 6 6-6 6" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  );
}

export default function Home() {
  return (
    <main className="overflow-hidden bg-[#f7f8f5] text-[#12221b]">
      <div className="bg-[#103b2d] px-4 py-2.5 text-center text-sm font-medium text-white">
        SyncFit Desktop 1.1.0 is ready for Windows
        <a href="#download" className="ml-2 inline-flex items-center gap-1 font-semibold text-[#c8f49b] hover:text-white">
          Get the installer <ArrowIcon />
        </a>
      </div>

      <header className="mx-auto flex max-w-7xl items-center justify-between px-5 py-5 sm:px-8 lg:px-10">
        <a href="#" aria-label="SyncFit home" className="inline-flex items-center">
          <Image
            src="/syncfit-full-logo.png"
            alt="SyncFit - Skills Meet Opportunity"
            width={160}
            height={50}
            priority
            className="h-11 w-auto"
          />
        </a>
        <nav aria-label="Main navigation" className="flex items-center gap-3 sm:gap-7">
          <a href="#features" className="hidden text-sm font-semibold text-slate-600 transition hover:text-[#146142] sm:inline">
            Features
          </a>
          <a href={releasesUrl} target="_blank" rel="noreferrer" className="hidden text-sm font-semibold text-slate-600 transition hover:text-[#146142] sm:inline">
            GitHub
          </a>
          <a href="#download" className="rounded-full bg-[#123e2e] px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-[#1c5a40] sm:px-5">
            Download app
          </a>
        </nav>
      </header>

      <section className="mx-auto grid max-w-7xl items-center gap-14 px-5 pb-20 pt-10 sm:px-8 lg:grid-cols-[1fr_0.95fr] lg:gap-16 lg:px-10 lg:pb-28 lg:pt-16">
        <div className="relative z-10">
          <p className="inline-flex items-center gap-2 rounded-full border border-[#d8e6d7] bg-white px-4 py-2 text-sm font-semibold text-[#35684f] shadow-sm">
            <span className="h-2 w-2 rounded-full bg-[#70ba67]" />
            Skills meet opportunity
          </p>
          <h1 className="mt-7 max-w-2xl text-5xl font-bold leading-[1.04] tracking-[-0.045em] sm:text-6xl lg:text-7xl">
            Your next step
            <br />
            starts with <span className="text-[#26724b]">SyncFit.</span>
          </h1>
          <p className="mt-6 max-w-xl text-lg leading-8 text-slate-600 sm:text-xl">
            Find opportunities, save roles worth pursuing, and manage your
            applications with one focused desktop experience.
          </p>
          <div className="mt-9 flex flex-col gap-3 sm:flex-row">
            <a
              href={installerUrl}
              download="SyncFit-1.1.0.exe"
              className="inline-flex items-center justify-center gap-2.5 rounded-full bg-[#176341] px-6 py-4 font-semibold text-white shadow-lg shadow-[#176341]/20 transition hover:-translate-y-0.5 hover:bg-[#104b30]"
            >
              <DownloadIcon />
              Download for Windows
            </a>
            <a
              href={releasesUrl}
              target="_blank"
              rel="noreferrer"
              className="inline-flex items-center justify-center gap-2 rounded-full border border-slate-300 bg-white px-6 py-4 font-semibold text-slate-800 transition hover:border-[#9bbca3] hover:bg-[#f1f7f0]"
            >
              View GitHub releases <ArrowIcon />
            </a>
          </div>
          <div className="mt-6 flex flex-wrap gap-x-6 gap-y-2 text-sm text-slate-500">
            <span>Windows 10 and 11</span>
            <span>Version 1.0.0</span>
            <span>Java runtime included</span>
          </div>
        </div>

        <div className="relative mx-auto w-full max-w-xl">
          <div className="absolute -right-20 -top-20 h-72 w-72 rounded-full bg-[#dcebd4] blur-3xl" aria-hidden="true" />
          <div className="absolute -bottom-16 -left-16 h-64 w-64 rounded-full bg-[#e7e2c8] blur-3xl" aria-hidden="true" />
          <div className="relative rounded-[2rem] border border-[#e1e7de] bg-white p-3 shadow-[0_30px_90px_-40px_rgba(27,65,43,0.38)] sm:p-5">
            <div className="flex items-center justify-between rounded-t-2xl border-b border-slate-100 px-3 py-3 sm:px-5">
              <div className="flex items-center gap-2">
                <span className="h-2.5 w-2.5 rounded-full bg-[#e6a39c]" />
                <span className="h-2.5 w-2.5 rounded-full bg-[#e6c878]" />
                <span className="h-2.5 w-2.5 rounded-full bg-[#8cc68a]" />
              </div>
              <span className="text-xs font-medium text-slate-400">SyncFit desktop preview</span>
            </div>
            <div className="grid gap-4 p-3 sm:grid-cols-[0.8fr_1.2fr] sm:gap-5 sm:p-5">
              <div className="flex flex-col items-center justify-center rounded-2xl bg-[#f5f8f3] p-5 text-center">
                <Image
                  src="/syncfit-emblem.png"
                  alt="SyncFit emblem: education and career opportunities"
                  width={455}
                  height={340}
                  className="w-40 object-contain sm:w-48"
                />
                <p className="mt-3 text-xs font-semibold uppercase tracking-[0.16em] text-[#62836a]">Built for your journey</p>
              </div>
              <div className="space-y-3">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-xs font-medium text-slate-500">Opportunity board</p>
                    <p className="mt-1 text-lg font-bold">Find your fit</p>
                  </div>
                  <span className="rounded-full bg-[#edf6e9] px-3 py-1 text-xs font-semibold text-[#38724b]">Explore</span>
                </div>
                {[
                  ["Junior Developer", "Remote - Full-time", "Java"],
                  ["Product Design Intern", "Hybrid - Internship", "Design"],
                  ["Data Analyst", "On-site - Part-time", "Analytics"],
                ].map(([title, detail, skill]) => (
                  <article key={title} className="rounded-xl border border-slate-100 bg-white p-3 shadow-sm">
                    <div className="flex items-start justify-between gap-2">
                      <div>
                        <h2 className="text-sm font-bold">{title}</h2>
                        <p className="mt-1 text-xs text-slate-500">{detail}</p>
                      </div>
                      <span className="rounded-full bg-[#f1f5ee] px-2 py-1 text-[10px] font-semibold text-[#55735c]">{skill}</span>
                    </div>
                  </article>
                ))}
                <div className="rounded-xl bg-[#123e2e] px-4 py-3 text-sm font-medium text-white">
                  Save roles. Track applications. Move forward.
                </div>
              </div>
            </div>
          </div>
          <p className="mt-4 text-center text-xs text-slate-400">Illustrative preview of the SyncFit experience</p>
        </div>
      </section>

      <section id="features" className="border-y border-[#e5e9e1] bg-white">
        <div className="mx-auto max-w-7xl px-5 py-20 sm:px-8 lg:px-10 lg:py-24">
          <div className="max-w-2xl">
            <p className="text-sm font-bold uppercase tracking-[0.18em] text-[#26724b]">A simpler job search</p>
            <h2 className="mt-4 text-3xl font-bold tracking-tight sm:text-4xl">Stay focused on what comes next.</h2>
            <p className="mt-4 text-lg leading-8 text-slate-600">
              Everything you need to search and manage opportunities, brought together in one place.
            </p>
          </div>
          <div className="mt-11 grid gap-5 md:grid-cols-3">
            {features.map(({ number, title, description }) => (
              <article key={number} className="rounded-2xl border border-[#e6ebe3] bg-[#fbfcfa] p-6 sm:p-7">
                <span className="inline-flex h-11 w-11 items-center justify-center rounded-xl bg-[#eaf3e6] text-sm font-bold text-[#26724b]">
                  {number}
                </span>
                <h3 className="mt-6 text-lg font-bold">{title}</h3>
                <p className="mt-3 leading-7 text-slate-600">{description}</p>
              </article>
            ))}
          </div>
        </div>
      </section>

      <section id="download" className="mx-auto max-w-7xl px-5 py-20 sm:px-8 lg:px-10 lg:py-24">
        <div className="relative overflow-hidden rounded-[2rem] bg-[#103b2d] px-6 py-10 text-white sm:px-10 sm:py-12 lg:px-14">
          <div className="absolute -right-16 -top-24 h-80 w-80 rounded-full border-[50px] border-white/5" aria-hidden="true" />
          <div className="relative flex flex-col justify-between gap-8 lg:flex-row lg:items-center">
            <div className="max-w-2xl">
              <p className="text-sm font-semibold uppercase tracking-[0.18em] text-[#c8f49b]">Get started today</p>
              <h2 className="mt-4 text-3xl font-bold tracking-tight sm:text-4xl">Ready to find your fit?</h2>
              <p className="mt-4 leading-7 text-white/75">
                Download the SyncFit Windows installer and start exploring opportunities.
                The installer is also available with the project release on GitHub.
              </p>
            </div>
            <div className="flex shrink-0 flex-col gap-3 sm:flex-row">
              <a
                href={installerUrl}
                download="SyncFit-1.1.0.exe"
                className="inline-flex items-center justify-center gap-2 rounded-full bg-[#c8f49b] px-6 py-3.5 font-bold text-[#123e2e] transition hover:bg-white"
              >
                <DownloadIcon />
                Download EXE
              </a>
              <a
                href={releasesUrl}
                target="_blank"
                rel="noreferrer"
                className="inline-flex items-center justify-center gap-2 rounded-full border border-white/30 px-6 py-3.5 font-semibold text-white transition hover:bg-white/10"
              >
                Releases <ArrowIcon />
              </a>
            </div>
          </div>
        </div>
      </section>

      <section className="border-t border-[#e5e9e1] bg-white">
        <div className="mx-auto flex max-w-7xl flex-col gap-8 px-5 py-12 sm:px-8 lg:flex-row lg:items-center lg:justify-between lg:px-10">
          <div className="max-w-xl">
            <p className="text-sm font-bold uppercase tracking-[0.18em] text-[#26724b]">Open source on GitHub</p>
            <h2 className="mt-3 text-2xl font-bold tracking-tight">Follow SyncFit&apos;s progress.</h2>
            <p className="mt-2 text-slate-600">Browse the code, check release notes, or follow the project repository.</p>
            <p className="mt-3 font-mono text-sm text-slate-500">github.com/nosibbiswas22/SyncFit-app</p>
          </div>
          <div className="flex flex-wrap gap-3">
            <a href={repositoryUrl} target="_blank" rel="noreferrer" className="inline-flex items-center gap-2 rounded-full bg-[#13251b] px-5 py-3 font-semibold text-white transition hover:bg-[#28533b]">
              <GithubIcon /> View repository
            </a>
            <a href={releasesUrl} target="_blank" rel="noreferrer" className="inline-flex items-center gap-2 rounded-full border border-slate-300 px-5 py-3 font-semibold text-slate-800 transition hover:border-[#9bbca3] hover:bg-[#f1f7f0]">
              Browse releases <ArrowIcon />
            </a>
          </div>
        </div>
      </section>

      <footer className="mx-auto flex max-w-7xl flex-col gap-4 px-5 py-7 text-sm text-slate-500 sm:flex-row sm:items-center sm:justify-between sm:px-8 lg:px-10">
        <div className="flex items-center gap-3">
          <Image src="/syncfit-emblem.png" alt="" width={455} height={340} className="h-8 w-10 object-contain" />
          <span>SyncFit - Skills Meet Opportunity</span>
        </div>
        <div className="flex flex-wrap gap-x-5 gap-y-2">
          <a href={repositoryUrl} target="_blank" rel="noreferrer" className="transition hover:text-[#26724b]">GitHub</a>
          <a href={releasesUrl} target="_blank" rel="noreferrer" className="transition hover:text-[#26724b]">Releases</a>
          <a href={installerUrl} download="SyncFit-1.1.0.exe" className="transition hover:text-[#26724b]">Windows installer</a>
        </div>
      </footer>
    </main>
  );
}
