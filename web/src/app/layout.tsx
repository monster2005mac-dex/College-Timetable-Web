import type { Metadata, Viewport } from "next";
import SiteHeader from "@/components/SiteHeader";
import BiometricGate from "@/components/BiometricGate";
import "./globals.css";

export const metadata: Metadata = {
  title: "Solaris Studio — Your week, engineered",
  description: "Synchronized academic command center for classes, date-wise overrides, attendance, exams, and study focus.",
  openGraph: {
    title: "Solaris Studio — Your week, engineered",
    description: "Classes, safe-to-bunk telemetry, focus sprints, and study notes across Web and Android.",
    type: "website",
  },
};

export const viewport: Viewport = {
  width: "device-width",
  initialScale: 1,
  viewportFit: "cover",
  themeColor: "#0B0D11",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en">
      <body className="min-h-screen antialiased">
        <BiometricGate>
          <div className="studio-shell">
            <SiteHeader />
            <div className="studio-content">
              <main className="site-main">{children}</main>
              <footer className="site-footer">
                <p>© {new Date().getFullYear()} SOLARIS STUDIO · OBSIDIAN WORKSPACE</p>
                <div>
                  <a href="/privacy">Privacy</a>
                  <a href="/terms">Terms</a>
                </div>
              </footer>
            </div>
          </div>
        </BiometricGate>
      </body>
    </html>
  );
}
