import Link from "next/link";
import { ArrowUpRight, CalendarRange } from "lucide-react";
import LandingLivePreview from "@/components/LandingLivePreview";
import ThreeCanvas from "@/components/ThreeCanvas";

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

      <LandingLivePreview />
    </div>
  );
}
