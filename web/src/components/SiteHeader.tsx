"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { onAuthStateChanged, User } from "firebase/auth";
import {
  CalendarDays,
  CalendarRange,
  CheckSquare,
  CircleHelp,
  GraduationCap,
  LayoutDashboard,
  SlidersHorizontal,
} from "lucide-react";
import { usePathname, useRouter } from "next/navigation";
import { auth } from "@/lib/firebase";
import { subscribeUserProfile } from "@/lib/firestore";

const navigation = [
  { href: "/dashboard", label: "Day", icon: LayoutDashboard },
  { href: "/week", label: "Week", icon: CalendarRange },
  { href: "/calendar", label: "Month", icon: CalendarDays },
  { href: "/attendance", label: "Attendance", icon: GraduationCap },
  { href: "/exams", label: "Exams", icon: CircleHelp },
  { href: "/notes", label: "Notes", icon: CheckSquare },
  { href: "/settings", label: "Settings", icon: SlidersHorizontal },
];

const ACCENT_HEX: Record<string, string> = {
  lime: "#C85A32",
  terracotta: "#C85A32",
  blue: "#2E6F9E",
  peach: "#D9822B",
  violet: "#6B5CA5",
};

export default function SiteHeader() {
  const pathname = usePathname();
  const router = useRouter();

  const navigateWithDate = (event: React.MouseEvent<HTMLAnchorElement>, href: string) => {
    const date = new URLSearchParams(window.location.search).get("date");
    if (!date || !/^\d{4}-\d{2}-\d{2}$/.test(date)) return;
    event.preventDefault();
    router.push(`${href}?date=${date}`);
  };
  const [user, setUser] = useState<User | null>(null);
  const [profileDisplayName, setProfileDisplayName] = useState("");
  const [profileImageUrl, setProfileImageUrl] = useState("");
  const [failedImageUrl, setFailedImageUrl] = useState("");

  useEffect(() => onAuthStateChanged(auth, setUser), []);

  useEffect(() => {
    if (!user) {
      setProfileDisplayName("");
      setProfileImageUrl("");
      setFailedImageUrl("");
      return;
    }
    return subscribeUserProfile(user.uid, (profile) => {
      setProfileDisplayName(profile.displayName ?? "");
      setProfileImageUrl(profile.profileImageUrl ?? "");
      setFailedImageUrl("");
      const hex = profile.accentTheme ? ACCENT_HEX[profile.accentTheme] : undefined;
      document.documentElement.style.setProperty("--accent", hex ?? "#C85A32");
    });
  }, [user]);

  const avatarImageUrl = profileImageUrl && failedImageUrl !== profileImageUrl
    ? profileImageUrl
    : user?.photoURL && failedImageUrl !== user.photoURL
      ? user.photoURL
      : "";
  const displayName = profileDisplayName || user?.displayName || user?.email?.split("@")[0] || "Student";
  const avatarInitial = displayName.trim().charAt(0).toUpperCase() || "S";

  return (
    <header className="site-header">
      <Link href="/" className="brand" aria-label="Solaris home">
        <span className="brand-mark brand-logo-mark" aria-hidden="true">
          <svg width="20" height="20" viewBox="0 0 32 32" fill="none" aria-hidden="true">
            <path d="M5.5 21.5H26.5" stroke="#1B1917" strokeWidth="2.1" strokeLinecap="round" />
            <path d="M9.5 21.5C9.5 17.9 12.4 15 16 15C19.6 15 22.5 17.9 22.5 21.5" fill="currentColor" fillOpacity="0.22" stroke="currentColor" strokeWidth="2.1" strokeLinecap="round" />
            <path d="M16 7.5V11.2M9.6 10.6L11.8 12.8M22.4 10.6L20.2 12.8" stroke="#D9822B" strokeWidth="2" strokeLinecap="round" />
          </svg>
        </span>
        <span className="brand-name">SOLARIS</span>
        <span className="brand-platform">WEB</span>
      </Link>

      <nav className="site-nav" aria-label="Main navigation">
        {navigation.map(({ href, label, icon: Icon }) => {
          const isActive = pathname === href || (href !== "/dashboard" && pathname.startsWith(`${href}/`));
          return (
            <Link key={href} href={href} onClick={(event) => navigateWithDate(event, href)} className="nav-link" aria-current={isActive ? "page" : undefined}>
              <Icon size={14} strokeWidth={1.8} aria-hidden="true" />
              <span>{label}</span>
            </Link>
          );
        })}
      </nav>

      <div className="header-actions">
        {user ? (
          <Link
            href="/profile"
            onClick={(event) => navigateWithDate(event, "/profile")}
            className="profile-nav-link"
            aria-label={`Open ${displayName} profile`}
            title="Profile"
          >
            <span className="profile-nav-avatar" aria-hidden="true">
              {avatarImageUrl ? (
                <img src={avatarImageUrl} alt="" referrerPolicy="no-referrer" onError={() => setFailedImageUrl(avatarImageUrl)} />
              ) : (
                <span>{avatarInitial}</span>
              )}
            </span>
          </Link>
        ) : (
          <Link href="/login" onClick={(event) => navigateWithDate(event, "/login")} className="nav-cta">
            Student sign in <span aria-hidden="true">↗</span>
          </Link>
        )}
      </div>
    </header>
  );
}
