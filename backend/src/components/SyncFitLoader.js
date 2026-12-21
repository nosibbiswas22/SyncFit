import Image from "next/image";

export default function SyncFitLoader({ label = "Loading SyncFit", compact = false }) {
  return (
    <div className={`syncfit-loader${compact ? " syncfit-loader-compact" : ""}`} role="status" aria-live="polite">
      <span className="syncfit-loader-mark" aria-hidden="true">
        <Image src="/syncfit-emblem.png" alt="" width={48} height={36} className="syncfit-loader-logo" />
        <span className="syncfit-loader-sweep" />
      </span>
      <span className="syncfit-loader-progress" aria-hidden="true"><i /><i /><i /></span>
      <span className="syncfit-loader-label">{label}</span>
    </div>
  );
}
