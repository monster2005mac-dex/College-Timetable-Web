import Link from "next/link";
import ThreeCanvas from "@/components/ThreeCanvas";

export default function HomePage() {
  return (
    <div className="space-y-12 py-4">
      {/* Asymmetric HUD Hero */}
      <section className="grid grid-cols-1 lg:grid-cols-12 gap-8 items-center">
        <div className="lg:col-span-6 space-y-6">
          <div className="inline-flex items-center gap-2 px-3 py-1 rounded-md bg-[#00F5D4]/10 border border-[#00F5D4]/40 font-mono-tech text-[11px] font-bold text-[#00F5D4] tracking-wider">
            <span className="w-2 h-2 rounded-full bg-[#A3FF12] animate-pulse" />
            SYS.TIMETABLE // FUSION TELEMETRY
          </div>

          <h1 className="text-4xl sm:text-5xl lg:text-6xl font-bold tracking-tight text-white leading-[1.05]">
            COMMAND YOUR <br />
            <span className="text-[#00F5D4]">ACADEMIC GRID.</span>
          </h1>

          <p className="text-sm sm:text-base text-white/70 max-w-xl leading-relaxed">
            Real-time 1-second lecture telemetry, precision bunk-budget math, priority exam countdowns, and instant Firestore sync between Web &amp; Android.
          </p>

          <div className="flex flex-wrap items-center gap-3 pt-2">
            <Link
              href="/dashboard"
              className="px-6 py-3 hud-btn-primary font-mono-tech text-xs tracking-wider"
            >
              LAUNCH COMMAND DECK &rarr;
            </Link>
            <Link
              href="/login"
              className="px-6 py-3 hud-btn-ghost font-mono-tech text-xs tracking-wider"
            >
              SYNC ACCOUNT
            </Link>
          </div>

          {/* Quick Telemetry Strip */}
          <div className="grid grid-cols-3 gap-3 pt-4">
            <div className="hud-panel p-3.5">
              <div className="font-mono-tech text-[10px] text-white/50">SYNC LATENCY</div>
              <div className="font-mono-tech text-lg font-bold text-[#00F5D4]">REALTIME</div>
            </div>
            <div className="hud-panel p-3.5">
              <div className="font-mono-tech text-[10px] text-white/50">BUNK ENGINE</div>
              <div className="font-mono-tech text-lg font-bold text-[#A3FF12]">EXACT</div>
            </div>
            <div className="hud-panel p-3.5">
              <div className="font-mono-tech text-[10px] text-white/50">PLATFORMS</div>
              <div className="font-mono-tech text-lg font-bold text-[#5B6CFF]">WEB + APK</div>
            </div>
          </div>
        </div>

        {/* 3D Orbital Core Viewport */}
        <div className="lg:col-span-6 hud-panel-active p-2 relative overflow-hidden">
          <div className="flex items-center justify-between px-3 py-2 border-b border-white/10 font-mono-tech text-[10px] text-white/60">
            <span>VIEWPORT // 3D ORBITAL CORE</span>
            <span className="text-[#00F5D4]">WEBGL.ACTIVE</span>
          </div>
          <ThreeCanvas />
          <div className="flex items-center justify-between px-3 py-2 border-t border-white/10 font-mono-tech text-[10px] text-white/50">
            <span>PARALLAX: MOUSE TRACKED</span>
            <span className="text-[#A3FF12]">60 FPS LOCKED</span>
          </div>
        </div>
      </section>

      {/* Bento Capabilities Grid */}
      <section className="grid grid-cols-1 md:grid-cols-3 gap-5">
        <div className="hud-panel p-6 space-y-3 border-l-2 border-l-[#00F5D4]">
          <div className="flex items-center justify-between font-mono-tech text-[11px] text-[#00F5D4]">
            <span>01 // LIVE TICKER</span>
            <span>1000ms</span>
          </div>
          <h3 className="text-lg font-bold text-white">Active Session Telemetry</h3>
          <p className="text-xs text-white/65 leading-relaxed">
            Live progress bars, remaining class minutes, and next-slot countdowns updated every second.
          </p>
        </div>

        <div className="hud-panel p-6 space-y-3 border-l-2 border-l-[#A3FF12]">
          <div className="flex items-center justify-between font-mono-tech text-[11px] text-[#A3FF12]">
            <span>02 // BUNK MATH</span>
            <span>75%–85%</span>
          </div>
          <h3 className="text-lg font-bold text-white">Smart Bunk Margin</h3>
          <p className="text-xs text-white/65 leading-relaxed">
            Calculates exact classes you can safely skip or must attend to stay above your target threshold.
          </p>
        </div>

        <div className="hud-panel p-6 space-y-3 border-l-2 border-l-[#FF2A5F]">
          <div className="flex items-center justify-between font-mono-tech text-[11px] text-[#FF2A5F]">
            <span>03 // DEADLINES</span>
            <span>ICS + PUSH</span>
          </div>
          <h3 className="text-lg font-bold text-white">Exam &amp; Task Radar</h3>
          <p className="text-xs text-white/65 leading-relaxed">
            Priority-ranked midterm and assignment countdowns with one-click .ics calendar export.
          </p>
        </div>
      </section>
    </div>
  );
}
