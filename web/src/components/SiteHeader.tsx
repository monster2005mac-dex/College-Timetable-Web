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
  Menu,
  SlidersHorizontal,
  X,
} from "lucide-react";
import { usePathname, useRouter } from "next/navigation";
import { auth } from "@/lib/firebase";
import { subscribeUserProfile } from "@/lib/firestore";

const navigation = [
  { href: "/dashboard", label: "Workspace", icon: LayoutDashboard },
  { href: "/week", label: "Week Grid", icon: CalendarRange },
  { href: "/calendar", label: "Month", icon: CalendarDays },
  { href: "/attendance", label: "Attendance", icon: GraduationCap },
  { href: "/exams", label: "Exams", icon: CircleHelp },
  { href: "/notes", label: "Notes", icon: CheckSquare },
  { href: "/settings", label: "Settings", icon: SlidersHorizontal },
];

const ACCENT_HEX: Record<string, string> = {
  lime: "#5B8DEF",
  terracotta: "#5B8DEF",
  blue: "#34D399",
  peach: "#F59E0B",
  violet: "#A78BFA",
};

export default function SiteHeader() {
  const pathname = usePathname();
  const router = useRouter();
  const [drawerOpen, setDrawerOpen] = useState(false);

  const navigateWithDate = (event: React.MouseEvent<HTMLAnchorElement>, href: string) => {
    setDrawerOpen(false);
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
      document.documentElement.style.setProperty("--accent", hex ?? "#5B8DEF");
    });
  }, [user]);

  const avatarImageUrl = profileImageUrl && failedImageUrl !== profileImageUrl
    ? profileImageUrl
    : user?.photoURL && failedImageUrl !== user.photoURL
      ? user.photoURL
      : "";
  const displayName = profileDisplayName || user?.displayName || user?.email?.split("@")[0] || "Student";
  const avatarInitial = displayName.trim().charAt(0).toUpperCase() || "S";

  const BrandBlock = (
    <Link href="/" onClick={() => setDrawerOpen(false)} className="brand" aria-label="Solaris home">
      <span className="brand-mark" aria-hidden="true">
        <svg width="18" height="18" viewBox="0 0 32 32" fill="none" aria-hidden="true">
          <path d="M5.5 21.5H26.5" stroke="#F4F5F7" strokeWidth="2.1" strokeLinecap="round" />
          <path d="M9.5 21.5C9.5 17.9 12.4 15 16 15C19.6 15 22.5 17.9 22.5 21.5" fill="currentColor" fillOpacity="0.24" stroke="currentColor" strokeWidth="2.1" strokeLinecap="round" />
          <path d="M16 7.5V11.2M9.6 10.6L11.8 12.8M22.4 10.6L20.2 12.8" stroke="#34D399" strokeWidth="2" strokeLinecap="round" />
        </svg>
      </span>
      <span className="brand-name">SOLARIS</span>
      <span className="brand-platform">STUDIO</span>
    </Link>
  );

  if (pathname === "/") {
    return (
      <header className="landing-topbar">
        {BrandBlock}
        <div className="landing-topbar-links">
          <Link href="/dashboard" className="nav-link">Workspace</Link>
          <Link href="/attendance" className="nav-link">Attendance</Link>
          <Link href="/notes" className="nav-link">Notes</Link>
          {user ? (
            <Link href="/dashboard" className="nav-cta">
              Enter Studio ↗
            </Link>
          ) : (
            <Link href="/login" className="nav-cta">
              Student sign in ↗
            </Link>
          )}
        </div>
      </header>
    );
  }

  return (
    <>
      {/* Mobile / Tablet Sticky Bar */}
      <div className="studio-mobile-bar">
        {BrandBlock}
        <button
          type="button"
          onClick={() => setDrawerOpen((v) => !v)}
          aria-label={drawerOpen ? "Close navigation" : "Open navigation"}
          className="p-2 rounded-lg border border-white/10 bg-[#141820] text-[#F4F5F7]"
        >
          {drawerOpen ? <X size={18} /> : <Menu size={18} />}
        </button>
      </div>

      {/* Mobile Backdrop */}
      {drawerOpen && (
        <div
          className="fixed inset-0 z-10 bg-black/60 backdrop-blur-sm lg:hidden"
          onClick={() => setDrawerOpen(false)}
          aria-hidden="true"
        />
      )}

      {/* Left Sidebar Rail */}
      <aside className={`studio-sidebar ${drawerOpen ? "is-open" : ""}`} aria-label="Primary sidebar">
        <div className="studio-sidebar-top">
          {BrandBlock}
          <nav className="studio-nav" aria-label="Main navigation">
            <div className="studio-nav-label">WORKSPACE</div>
            {navigation.map(({ href, label, icon: Icon }) => {
              const isActive = pathname === href || (href !== "/dashboard" && pathname.startsWith(`${href}/`));
              if (pathname === "/") {
    return (
      <header className="landing-topbar">
        {BrandBlock}
        <div className="landing-topbar-links">
          <Link href="/dashboard" className="nav-link">Workspace</Link>
          <Link href="/attendance" className="nav-link">Attendance</Link>
          <Link href="/notes" className="nav-link">Notes</Link>
          {user ? (
            <Link href="/dashboard" className="nav-cta">
              Enter Studio ↗
            </Link>
          ) : (
            <Link href="/login" className="nav-cta">
              Student sign in ↗
            </Link>
          )}
        </div>
      </header>
    );
  }

  return (
                <Link
                  key={href}
                  href={href}
                  onClick={(event) => navigateWithDate(event, href)}
                  className="nav-link"
                  aria-current={isActive ? "page" : undefined}
                >
                  <Icon size={16} strokeWidth={1.9} aria-hidden="true" />
                  <span>{label}</span>
                </Link>
              );
            })}
          </nav>
        </div>

        <div className="studio-sidebar-footer">
          {user ? (
            <Link
              href="/profile"
              onClick={(event) => navigateWithDate(event, "/profile")}
              className="profile-nav-link"
              aria-label={`Open ${displayName} profile`}
            >
              <span className="profile-nav-avatar" aria-hidden="true">
                {avatarImageUrl ? (
                  <img src={avatarImageUrl} alt="" referrerPolicy="no-referrer" onError={() => setFailedImageUrl(avatarImageUrl)} />
                ) : (
                  <span>{avatarInitial}</span>
                )}
              </span>
              <div className="min-w-0 flex-1">
                <div className="truncate text-xs font-bold text-[#F4F5F7]">{displayName}</div>
                <div className="truncate text-[10px] text-[#8E98A8]">{user.email}</div>
              </div>
            </Link>
          ) : (
            <Link href="/login" onClick={(event) => navigateWithDate(event, "/login")} className="nav-cta w-full">
              Student sign in ↗
            </Link>
          )}
        </div>
      </aside>
    </>
  );
}
