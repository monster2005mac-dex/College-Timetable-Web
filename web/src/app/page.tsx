import Link from "next/link";
import {
  ArrowDownRight,
  ArrowUpRight,
  CalendarDays,
  CheckSquare,
  Fingerprint,
  GraduationCap,
  Share2,
  Sparkles,
  Timer,
} from "lucide-react";
import ThreeCanvas from "@/components/ThreeCanvas";

const features = [
  {
    icon: CalendarDays,
    title: "Split Bento Agenda",
    description: "Navigate day, week, and month views with live class progress and one-off date overrides.",
  },
  {
    icon: GraduationCap,
    title: "Safe-to-Bunk Simulator",
    description: "See exact safe skips or classes needed to hit 75%, plus 1-tap Present / Bunked buttons.",
  },
  {
    icon: Timer,
    title: "Built-in Focus Timer",
    description: "Run 25m, 15m, or 5m study sprints right beside your daily schedule.",
  },
  {
    icon: CheckSquare,
    title: "Subject Notes & Tasks",
    description: "Keep homework, lab links, and exam prep checklists synced in real time.",
  },
  {
    icon: Share2,
    title: "Share Codes & .ICS",
    description: "Share your timetable with classmates via GRIMOIRE1 codes or export to any calendar.",
  },
  {
    icon: Fingerprint,
    title: "Biometric App Lock",
    description: "Protect your workspace with WebAuthn passkeys on Web and Fingerprint/PIN lock on Android.",
  },
];

export default function HomePage() {
  return (
    <div className="landing-shell space-y-8">
      <section className="landing-hero" aria-labelledby="landing-title">
        <div className="landing-copy">
          <div className="eyebrow"><span className="live-dot" /> NEXT-GEN ACADEMIC WORKSPACE</div>
          <h1 id="landing-title">Your week,<br /><span>engineered.</span></h1>
          <p>
            Solaris Studio brings your timetable, live focus timer, attendance simulator, and study notes into one calm, synchronized command center across Web and Android.
          </p>
          <div className="landing-actions">
            <Link href="/dashboard" className="button-primary">Enter Studio <ArrowUpRight size={16} /></Link>
            <a href="https://chronos-monarch.cv/" className="landing-secondary">Solaris for Android <ArrowDownRight size={15} /></a>
          </div>
          <div className="landing-proof">
            <span><i /> Real-time Firestore Sync</span>
            <span>Web + Android Studio App</span>
          </div>
        </div>

        <div className="landing-art" role="img" aria-label="Interactive 3D Solaris orbital core">
          <div className="landing-art-frame">
            <ThreeCanvas />
            <div className="canvas-caption"><span>01 / SOLARIS CORE</span><span>DRAG OR HOVER ↗</span></div>
          </div>
          <div className="art-side-note">Live Telemetry<br />Zero Clutter</div>
          <div className="landing-index">SL—02</div>
        </div>
        <div className="landing-bottom">
          <span>OBSIDIAN STUDIO · EDITION 02</span>
          <span>SCROLL TO EXPLORE <i>↓</i></span>
        </div>
      </section>

      {/* Next-Gen Live Architecture Strip */}
      <section className="glass-panel p-6 flex flex-wrap items-center justify-between gap-4" aria-label="Platform highlights">
        <div className="flex items-center gap-3">
          <div className="feature-icon !mb-0"><Sparkles size={17} /></div>
          <div>
            <div className="eyebrow">CROSS-PLATFORM SYNC</div>
            <p className="text-sm font-bold text-[#F4F5F7] mt-0.5">Instant sync between Web Studio and Android</p>
          </div>
        </div>
        <div className="flex flex-wrap gap-2">
          {["Day / Week / Month", "Focus Timer", "Bunk Simulator", "Notes", "Passkey Lock"].map((tag) => (
            <span key={tag} className="px-3 py-1.5 rounded-lg border border-white/10 bg-[#1B212C] text-xs font-semibold text-[#8E98A8]">
              {tag}
            </span>
          ))}
        </div>
      </section>

      {/* 6-Card Bento Feature Matrix */}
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
