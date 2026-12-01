import type { Metadata, Viewport } from "next";
import SiteHeader from "@/components/SiteHeader";
import BiometricGate from "@/components/BiometricGate";
import "./globals.css";

export const metadata: Metadata = {
  title: "Solaris — Your week, in daylight",
  description: "A warm, editorial planner for your classes, attendance, exams, and study focus.",
  openGraph: {
    title: "Solaris — Your week, in daylight",
    description: "A calm, tactile home for your classes, attendance, and everything you’re working toward.",
    type: "website",
  },
};

export const viewport: Viewport = {
  width: "device-width",
  initialScale: 1,
  viewportFit: "cover",
  themeColor: "#FAF6EE",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en">
      <body className="min-h-screen flex flex-col antialiased">
        <BiometricGate>
          <SiteHeader />
          <main className="site-main">{children}</main>
          <footer className="site-footer">
            <p>© {new Date().getFullYear()} SOLARIS · EDITORIAL STUDENT PLANNER</p>
            <div>
              <a href="/privacy">Privacy</a>
              <a href="/terms">Terms</a>
            </div>
          </footer>
        </BiometricGate>
      </body>
    </html>
  );
}
