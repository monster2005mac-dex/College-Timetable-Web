import Link from "next/link";
import {
  ArrowUpRight,
  CalendarDays,
  CalendarRange,
  CheckSquare,
  Fingerprint,
  GraduationCap,
  Share2,
  ShieldCheck,
  Sparkles,
  Timer,
} from "lucide-react";
import ThreeCanvas from "@/components/ThreeCanvas";

const features = [
  {
    icon: CalendarDays,
    title: "Date-Wise Agenda",
    description: "Schedule one-off classes on a specific date or repeat weekly, with live progress and per-date overrides.",
  },
  {
    icon: GraduationCap,
    title: "Safe-to-Bunk Simulator",
    description: "See exact safe skips or classes needed to hit 75%, plus 1-tap Present and Bunked tracking.",
  },
  {
    icon: Timer,
    title: "Built-in Focus Timer",
    description: "Run 25m, 15m, or 5m study sprints right beside your daily schedule without switching apps.",
  },
  {
    icon: CheckSquare,
    title: "Subject Notes & Tasks",
    description: "Keep homework, lab links, and exam prep checklists synced in real time across devices.",
  },
  {
    icon: Share2,
    title: "Share Codes & .ICS",
    description: "Share your timetable with classmates via compact codes or export directly to any calendar.",
  },
  {
    icon: Fingerprint,
    title: "Biometric App Lock",
    description: "Protect your workspace with WebAuthn passkeys on Web and Fingerprint or PIN lock on Android.",
  },
];

export default function HomePage() {
  return (
    <div className="landing-shell space-y-6">
      <section className="landing-hero" aria-labelledby="landing-title">
        <div className="landing-copy">
          <div className="eyebrow"><span className="live-dot" /> NEXT-GEN ACADEMIC WORKSPACE</div>
          <h1 id="landing-title">Your week,<br /><span>engineered.</span></h1>
          <p>
            Solaris Studio brings your date-wise timetable, live focus timer, attendance simulator, and study notes into one synchronized command center across Web and Android.
          </p>
          <div className="landing-actions">
            <Link href="/dashboard" className="button-primary">
              Enter Studio <ArrowUpRight size={16} aria-hidden="true" />
            </Link>
            <Link href="/week" className="landing-secondary">
              <CalendarRange size={15} aria-hidden="true" /> Open Week Grid
            </Link>
          </div>
          <div className="landing-proof">
            <span><i /> Real-time Firestore Sync</span>
            <span>Date-Wise Overrides</span>
            <span>Web + Android App</span>
          </div>
        </div>

        <div className="landing-art" role="img" aria-label="Interactive 3D Solaris orbital core">
          <div className="landing-art-frame">
            <ThreeCanvas />
            <div className="canvas-caption">
              <span>01 / SOLARIS CORE</span>
              <span>DRAG OR HOVER</span>
            </div>
          </div>
        </div>
      </section>

      {/* Next-Gen Asymmetric Preview Bento */}
      <section className="landing-preview-grid" aria-label="Live studio capabilities">
        <article className="glass-panel landing-preview-card">
          <div className="flex items-center justify-between gap-3 flex-wrap">
            <div className="eyebrow"><Sparkles size={13} aria-hidden="true" /> DATE-WISE SCHEDULING</div>
            <span className="occurrence-badge is-oneoff">DATE-ONLY OVERRIDE</span>
          </div>
          <div className="landing-mock-row">
            <div className="min-w-0">
              <div className="landing-mock-time">09:00 – 10:30 · LH-204</div>
              <h3>Algorithms &amp; Data Structures</h3>
            </div>
            <span className="landing-mock-pill">IN SESSION</span>
          </div>
          <div className="event-progress">
            <div className="event-progress-track">
              <span className="event-progress-fill" style={{ width: "68%" }} />
            </div>
            <span className="event-progress-status">29m left</span>
          </div>
        </article>

        <article className="glass-panel landing-preview-card">
          <div className="flex items-center justify-between gap-3 flex-wrap">
            <div className="eyebrow"><ShieldCheck size={13} aria-hidden="true" /> ATTENDANCE &amp; SECURITY</div>
            <span className="occurrence-badge">75% SAFE</span>
          </div>
          <div className="landing-stat-row">
            <div className="min-w-0">
              <div className="landing-stat-value">84.2%</div>
              <p className="landing-stat-sub">Safe to skip 3 upcoming lectures</p>
            </div>
            <Link href="/attendance" className="landing-secondary">
              Simulator <ArrowUpRight size={14} aria-hidden="true" />
            </Link>
          </div>
        </article>
      </section>

      {/* 6-Card Feature Matrix */}
      <section className="feature-grid" aria-label="Solaris features">
        {features.map(({ icon: Icon, title, description }) => (
          <article className="glass-panel feature-card" key={title}>
            <div className="feature-icon"><Icon size={17} strokeWidth={1.8} aria-hidden="true" /></div>
            <h2>{title}</h2>
            <p>{description}</p>
          </article>
        ))}
      </section>
    </div>
  );
}
