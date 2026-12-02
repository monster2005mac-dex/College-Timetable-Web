"use client";

import { useEffect, useMemo, useState } from "react";
import Link from "next/link";
import { onAuthStateChanged, User } from "firebase/auth";
import {
  ArrowUpRight,
  CalendarDays,
  CheckSquare,
  Fingerprint,
  GraduationCap,
  Share2,
  ShieldCheck,
  Sparkles,
  Timer,
} from "lucide-react";
import { auth } from "@/lib/firebase";
import {
  AttendanceRecord,
  ClassEntry,
  ExamEntry,
  NoteEntry,
  subscribeAttendance,
  subscribeEntries,
  subscribeExams,
  subscribeNotes,
} from "@/lib/firestore";
import { formatMinutes, useCurrentTime } from "@/lib/useCurrentTime";
import { isDeviceBiometricEnabled } from "@/lib/webauthn";

function toDateIso(date: Date) {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, "0");
  const d = String(date.getDate()).padStart(2, "0");
  return `${y}-${m}-${d}`;
}

function getEntriesForDate(entries: ClassEntry[], date: Date) {
  const key = toDateIso(date);
  const weekday = ((date.getDay() + 6) % 7) + 1;
  const datedEntries = entries.filter((entry) => entry.dateIso === key);
  const hiddenRecurringIds = new Set(
    datedEntries.map((entry) => entry.overrideOfId).filter(Boolean)
  );
  return [
    ...entries.filter(
      (entry) =>
        (entry.dateIso === undefined || entry.dateIso === null) &&
        entry.day === weekday &&
        !hiddenRecurringIds.has(entry.id)
    ),
    ...datedEntries,
  ]
    .filter((entry) => !entry.isCancelled)
    .sort((a, b) => a.startMin - b.startMin);
}

export default function LandingLivePreview() {
  const now = useCurrentTime();
  const [user, setUser] = useState<User | null>(null);
  const [entries, setEntries] = useState<ClassEntry[]>([]);
  const [attendance, setAttendance] = useState<Record<string, AttendanceRecord>>({});
  const [exams, setExams] = useState<ExamEntry[]>([]);
  const [notes, setNotes] = useState<NoteEntry[]>([]);
  const [biometricActive, setBiometricActive] = useState(false);

  useEffect(() => onAuthStateChanged(auth, setUser), []);

  useEffect(() => {
    if (!user) {
      setEntries([]);
      setAttendance({});
      setExams([]);
      setNotes([]);
      setBiometricActive(false);
      return;
    }

    const unsubEntries = subscribeEntries(user.uid, setEntries);
    const unsubAttendance = subscribeAttendance(user.uid, setAttendance);
    const unsubExams = subscribeExams(user.uid, setExams);
    const unsubNotes = subscribeNotes(user.uid, setNotes);
    isDeviceBiometricEnabled(user.uid).then(setBiometricActive).catch(() => setBiometricActive(false));

    return () => {
      unsubEntries();
      unsubAttendance();
      unsubExams();
      unsubNotes();
    };
  }, [user]);

  const nowMin = now.getHours() * 60 + now.getMinutes();
  const todayEntries = useMemo(() => getEntriesForDate(entries, now), [entries, now]);

  const ongoing = useMemo(
    () => todayEntries.find((e) => nowMin >= e.startMin && nowMin < e.endMin) ?? null,
    [todayEntries, nowMin]
  );
  const nextClass = useMemo(
    () => todayEntries.find((e) => e.startMin > nowMin) ?? null,
    [todayEntries, nowMin]
  );

  const activeEntry = ongoing ?? nextClass;
  const completedCount = useMemo(
    () => todayEntries.filter((e) => nowMin >= e.endMin).length,
    [todayEntries, nowMin]
  );

  const progressPct = useMemo(() => {
    if (ongoing) {
      const span = Math.max(1, ongoing.endMin - ongoing.startMin);
      return Math.min(100, Math.max(0, Math.round(((nowMin - ongoing.startMin) / span) * 100)));
    }
    if (todayEntries.length > 0 && !nextClass) return 100;
    if (todayEntries.length > 0) return Math.round((completedCount / todayEntries.length) * 100);
    return 0;
  }, [ongoing, nextClass, todayEntries.length, completedCount, nowMin]);

  // Real Attendance Telemetry
  const attendanceStats = useMemo(() => {
    const records = Object.values(attendance);
    const attended = records.reduce((sum, r) => sum + (r.attended || 0), 0);
    const conducted = records.reduce((sum, r) => sum + (r.totalConducted || 0), 0);
    if (conducted === 0) {
      return {
        hasData: false,
        pctLabel: "100%",
        badge: "READY",
        isSafe: true,
        subtitle: user ? "No classes logged yet — tap Simulator to start" : "Sign in to track your 75% safe-to-bunk margin",
      };
    }
    const pct = (attended / conducted) * 100;
    const isSafe = pct >= 75;
    if (isSafe) {
      const safeSkips = Math.max(0, Math.floor((attended - 0.75 * conducted) / 0.75));
      return {
        hasData: true,
        pctLabel: `${pct.toFixed(1)}%`,
        badge: "75% SAFE",
        isSafe: true,
        subtitle:
          safeSkips > 0
            ? `Safe to skip ${safeSkips} upcoming ${safeSkips === 1 ? "lecture" : "lectures"}`
            : "Right on the 75% threshold — attend next class",
      };
    }
    const needed = Math.max(1, Math.ceil((0.75 * conducted - attended) / 0.25));
    return {
      hasData: true,
      pctLabel: `${pct.toFixed(1)}%`,
      badge: "BELOW 75%",
      isSafe: false,
      subtitle: `Attend next ${needed} ${needed === 1 ? "class" : "classes"} to reach 75%`,
    };
  }, [attendance, user]);

  const openNotesCount = useMemo(() => notes.filter((n) => !n.isDone).length, [notes]);

  const features = [
    {
      href: "/dashboard",
      icon: CalendarDays,
      title: "Date-Wise Agenda",
      badge: user ? `${todayEntries.length} today` : "Live sync",
      description: "Schedule one-off classes on a specific date or repeat weekly, with live progress and per-date overrides.",
    },
    {
      href: "/attendance",
      icon: GraduationCap,
      title: "Safe-to-Bunk Simulator",
      badge: attendanceStats.hasData ? attendanceStats.pctLabel : "75% target",
      description: "See exact safe skips or classes needed to hit 75%, plus 1-tap Present and Bunked tracking.",
    },
    {
      href: "/dashboard",
      icon: Timer,
      title: "Built-in Focus Timer",
      badge: "25m / 15m / 5m",
      description: "Run 25m, 15m, or 5m study sprints right beside your daily schedule without switching apps.",
    },
    {
      href: "/notes",
      icon: CheckSquare,
      title: "Subject Notes & Tasks",
      badge: user ? `${openNotesCount} open` : "Synced",
      description: "Keep homework, lab links, and exam prep checklists synced in real time across devices.",
    },
    {
      href: "/settings",
      icon: Share2,
      title: "Share Codes & .ICS",
      badge: user ? `${exams.length} exams` : "Export",
      description: "Share your timetable with classmates via compact codes or export directly to any calendar.",
    },
    {
      href: "/settings",
      icon: Fingerprint,
      title: "Biometric App Lock",
      badge: biometricActive ? "Active" : "Passkey",
      description: "Protect your workspace with WebAuthn passkeys on Web and Fingerprint or PIN lock on Android.",
    },
  ];

  const scheduleBadge = activeEntry
    ? activeEntry.dateIso
      ? "DATE-ONLY OVERRIDE"
      : "WEEKLY CLASS"
    : user
      ? "TODAY"
      : "LIVE SYNC";

  const scheduleStatusPill = ongoing
    ? "IN SESSION"
    : nextClass
      ? "UP NEXT"
      : todayEntries.length > 0
        ? "COMPLETE"
        : user
          ? "CLEAR"
          : "SIGN IN";

  const scheduleProgressLabel = ongoing
    ? `${ongoing.endMin - nowMin}m left`
    : nextClass
      ? `Starts in ${nextClass.startMin - nowMin}m`
      : todayEntries.length > 0
        ? `${completedCount}/${todayEntries.length} done`
        : user
          ? "0 classes today"
          : "Open Workspace";

  return (
    <>
      {/* Live Asymmetric Command Preview */}
      <section className="landing-preview-grid" aria-label="Live studio telemetry">
        <article className="glass-panel landing-preview-card">
          <div className="flex items-center justify-between gap-3 flex-wrap">
            <div className="eyebrow">
              <Sparkles size={13} aria-hidden="true" /> DATE-WISE SCHEDULING
            </div>
            <span className="occurrence-badge is-oneoff">{scheduleBadge}</span>
          </div>

          <Link href={user ? "/dashboard" : "/login"} className="landing-mock-row">
            <div className="min-w-0">
              <div className="landing-mock-time">
                {activeEntry
                  ? `${formatMinutes(activeEntry.startMin)} – ${formatMinutes(activeEntry.endMin)}${
                      activeEntry.room ? ` · ${activeEntry.room}` : ""
                    }`
                  : user
                    ? `${todayEntries.length} ${todayEntries.length === 1 ? "class" : "classes"} scheduled today`
                    : "SOLARIS STUDIO · REAL-TIME SYNC"}
              </div>
              <h3>
                {activeEntry
                  ? activeEntry.subject
                  : todayEntries.length > 0
                    ? "All classes wrapped for today"
                    : user
                      ? "Clear schedule today"
                      : "Sign in to view your live class schedule"}
              </h3>
            </div>
            <span className="landing-mock-pill">{scheduleStatusPill}</span>
          </Link>

          <div className={`event-progress ${ongoing ? "is-live" : ""}`}>
            <div className="event-progress-track">
              <span className="event-progress-fill" style={{ width: `${progressPct}%` }} />
            </div>
            <span className="event-progress-status">{scheduleProgressLabel}</span>
          </div>
        </article>

        <article className="glass-panel landing-preview-card">
          <div className="flex items-center justify-between gap-3 flex-wrap">
            <div className="eyebrow">
              <ShieldCheck size={13} aria-hidden="true" /> ATTENDANCE &amp; SECURITY
            </div>
            <span className={`occurrence-badge ${attendanceStats.isSafe ? "" : "is-edited"}`}>
              {attendanceStats.badge}
            </span>
          </div>
          <div className="landing-stat-row">
            <div className="min-w-0">
              <div className="landing-stat-value">{attendanceStats.pctLabel}</div>
              <p className="landing-stat-sub">{attendanceStats.subtitle}</p>
            </div>
            <Link href={user ? "/attendance" : "/login"} className="landing-secondary">
              {user ? "Simulator" : "Sign In"} <ArrowUpRight size={14} aria-hidden="true" />
            </Link>
          </div>
        </article>
      </section>

      {/* 6-Card Interactive Feature Matrix */}
      <section className="feature-grid" aria-label="Solaris features">
        {features.map(({ href, icon: Icon, title, badge, description }) => (
          <Link href={href} className="glass-panel feature-card block" key={title}>
            <div className="flex items-center justify-between gap-2 mb-3">
              <div className="feature-icon !mb-0">
                <Icon size={17} strokeWidth={1.8} aria-hidden="true" />
              </div>
              <span className="px-2.5 py-1 rounded-full border border-white/10 bg-[#1B212C] text-[10px] font-mono font-bold text-[#8E98A8]">
                {badge}
              </span>
            </div>
            <h2>{title}</h2>
            <p>{description}</p>
          </Link>
        ))}
      </section>
    </>
  );
}
