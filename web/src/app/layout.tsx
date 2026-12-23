import type { Metadata } from "next";
import { Space_Grotesk, JetBrains_Mono } from "next/font/google";
import Link from "next/link";
import "./globals.css";

const spaceGrotesk = Space_Grotesk({
  subsets: ["latin"],
  variable: "--font-space-grotesk",
  weight: ["400", "500", "600", "700"],
});

const jetbrainsMono = JetBrains_Mono({
  subsets: ["latin"],
  variable: "--font-jetbrains-mono",
  weight: ["400", "500", "700", "800"],
});

export const metadata: Metadata = {
  title: "CHRONO//GRID — Fusion Tech Timetable & Bunk Telemetry",
  description:
    "High-contrast cyber-obsidian college schedule command deck with 3D WebGL orbital core, live 1-second session telemetry, bunk math, and cloud sync.",
  openGraph: {
    title: "CHRONO//GRID — College Timetable Pro",
    description: "Fusion tech schedule command deck for Web & Android.",
    type: "website",
  },
};

const navLinks = [
  { href: "/dashboard", label: "COMMAND" },
  { href: "/week", label: "MATRIX" },
  { href: "/calendar", label: "CALENDAR" },
  { href: "/attendance", label: "BUNKS" },
  { href: "/exams", label: "EXAMS" },
  { href: "/notes", label: "NOTES" },
  { href: "/profile", label: "PROFILE" },
  { href: "/settings", label: "SYS" },
];

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en" className={`${spaceGrotesk.variable} ${jetbrainsMono.variable}`}>
      <body
        className="min-h-screen text-[#F4F7FB] flex flex-col justify-between antialiased"
        style={{ fontFamily: "var(--font-space-grotesk), system-ui, sans-serif" }}
      >
        {/* Top Command Header */}
        <header className="sticky top-0 z-40 border-b border-white/10 bg-[#05070B]/85 backdrop-blur-xl">
          <div className="w-full max-w-7xl mx-auto px-4 sm:px-6 py-3 flex items-center justify-between gap-4">
            <Link href="/" className="flex items-center gap-3 group shrink-0">
              <div className="w-9 h-9 rounded-lg bg-[#00F5D4]/10 border border-[#00F5D4]/60 flex items-center justify-center font-mono-tech font-extrabold text-xs text-[#00F5D4] shadow-[0_0_16px_rgba(0,245,212,0.25)] group-hover:bg-[#00F5D4] group-hover:text-[#05070B] transition-colors">
                CG
              </div>
              <div className="leading-tight">
                <div className="font-bold text-sm sm:text-base tracking-wider text-white flex items-center gap-2">
                  CHRONO<span className="text-[#00F5D4]">//</span>GRID
                </div>
                <div className="hidden sm:flex items-center gap-1.5 text-[10px] font-mono-tech text-white/50">
                  <span className="w-1.5 h-1.5 rounded-full bg-[#A3FF12] animate-pulse" />
                  FUSION.OS v3.0
                </div>
              </div>
            </Link>

            <nav className="flex items-center gap-1 sm:gap-2 overflow-x-auto no-scrollbar">
              {navLinks.map((item) => (
                <Link
                  key={item.href}
                  href={item.href}
                  className="px-2.5 sm:px-3 py-1.5 rounded-md font-mono-tech text-[11px] font-bold tracking-wider text-white/70 hover:text-[#00F5D4] hover:bg-[#00F5D4]/10 border border-transparent hover:border-[#00F5D4]/30 transition-all whitespace-nowrap"
                >
                  {item.label}
                </Link>
              ))}
              <Link
                href="/login"
                className="ml-1 px-3.5 py-1.5 hud-btn-primary font-mono-tech text-[11px] tracking-wider whitespace-nowrap"
              >
                AUTH
              </Link>
            </nav>
          </div>
        </header>

        <main className="flex-1 w-full max-w-7xl mx-auto px-4 sm:px-6 py-6 sm:py-8">
          {children}
        </main>

        <footer className="w-full border-t border-white/10 bg-[#05070B]/80">
          <div className="w-full max-w-7xl mx-auto px-4 sm:px-6 py-5 text-xs text-white/50 flex flex-col sm:flex-row items-center justify-between gap-3 font-mono-tech">
            <p>
              CHRONO//GRID &copy; {new Date().getFullYear()} &bull; WEB + ANDROID LIVE TELEMETRY
            </p>
            <div className="flex items-center gap-6">
              <Link href="/privacy" className="hover:text-[#00F5D4] transition-colors">
                PRIVACY
              </Link>
              <Link href="/terms" className="hover:text-[#00F5D4] transition-colors">
                TERMS
              </Link>
            </div>
          </div>
        </footer>
      </body>
    </html>
  );
}
