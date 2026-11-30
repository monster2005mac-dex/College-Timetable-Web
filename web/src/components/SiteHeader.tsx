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
  lime: "#b7f479",
  blue: "#90dbff",
  peach: "#ffbd88",
  violet: "#c7b8ff",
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
      document.documentElement.style.setProperty("--lime", hex ?? "#b7f479");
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
      <Link href="/" className="brand" aria-label="Grimoire home">
        <span className="brand-mark brand-logo-mark" aria-hidden="true">
          <span className="brand-orbit"><i /></span>
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" aria-hidden="true">
            <path d="M4.5 8.2C4.5 7.5 5.1 7 5.8 7C8.2 7 10.4 7.8 12 9.2C13.6 7.8 15.8 7 18.2 7C18.9 7 19.5 7.5 19.5 8.2V17.4C19.5 18 19 18.5 18.4 18.5C16 18.5 13.8 19.1 12 20.4C10.2 19.1 8 18.5 5.6 18.5C5 18.5 4.5 18 4.5 17.4V8.2Z" stroke="currentColor" strokeWidth="1.5" strokeLinejoin="round" />
            <path d="M12 9.2V20.4" stroke="#EDF1E9" strokeWidth="1.3" strokeLinecap="round" />
            <path d="M12 2.6L12.9 4.9L15.2 5.8L12.9 6.7L12 9L11.1 6.7L8.8 5.8L11.1 4.9L12 2.6Z" fill="currentColor" />
          </svg>
        </span>
        <span className="brand-name">GRIMOIRE</span>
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
