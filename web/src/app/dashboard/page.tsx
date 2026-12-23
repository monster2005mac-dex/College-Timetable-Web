"use client";

import { useEffect, useState } from "react";
import { auth } from "@/lib/firebase";
import { onAuthStateChanged, signOut, User } from "firebase/auth";
import { useRouter } from "next/navigation";
import {
  ClassEntry,
  AttendanceRecord,
  ExamEntry,
  subscribeEntries,
  subscribeAttendance,
  subscribeExams,
  saveEntry,
  deleteEntry,
} from "@/lib/firestore";
import { useCurrentTime, formatMinutes } from "@/lib/useCurrentTime";

const dayNames = ["MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"];
const slotColors = [
  "#00F5D4",
  "#5B6CFF",
  "#A3FF12",
  "#FFB800",
  "#FF2A5F",
  "#38BDF8",
];

function timeStrToMinutes(val: string): number {
  const [h, m] = val.split(":").map(Number);
  return (h || 0) * 60 + (m || 0);
}

export default function DashboardPage() {
  const router = useRouter();
  const now = useCurrentTime();
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(true);

  const [entries, setEntries] = useState<ClassEntry[]>([]);
  const [attendance, setAttendance] = useState<Record<string, AttendanceRecord>>({});
  const [exams, setExams] = useState<ExamEntry[]>([]);

  const todayDayNum = ((new Date().getDay() + 6) % 7) + 1;
  const [selectedDay, setSelectedDay] = useState<number>(todayDayNum);
  const [showAddModal, setShowAddModal] = useState(false);

  const [subject, setSubject] = useState("");
  const [room, setRoom] = useState("");
  const [teacher, setTeacher] = useState("");
  const [startTime, setStartTime] = useState("09:00");
  const [endTime, setEndTime] = useState("10:00");

  useEffect(() => {
    const unsubscribe = onAuthStateChanged(auth, (currentUser) => {
      setUser(currentUser);
      setLoading(false);
      if (!currentUser) {
        router.push("/login");
      }
    });
    return () => unsubscribe();
  }, [router]);

  useEffect(() => {
    if (!user) return;
    const unSubEntries = subscribeEntries(user.uid, setEntries);
    const unSubAttendance = subscribeAttendance(user.uid, setAttendance);
    const unSubExams = subscribeExams(user.uid, setExams);
    return () => {
      unSubEntries();
      unSubAttendance();
      unSubExams();
    };
  }, [user]);

  const handleAddSlot = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user || !subject.trim()) return;

    const sMin = timeStrToMinutes(startTime);
    const eMin = Math.max(sMin + 15, timeStrToMinutes(endTime));

    const newEntry: ClassEntry = {
      id: crypto.randomUUID(),
      subject: subject.trim(),
      room: room.trim(),
      teacher: teacher.trim(),
      day: selectedDay,
      startMin: sMin,
      endMin: eMin,
      colorIndex: Math.floor(Math.random() * slotColors.length),
    };

    await saveEntry(user.uid, newEntry);
    setSubject("");
    setRoom("");
    setTeacher("");
    setShowAddModal(false);
  };

  const handleDeleteSlot = async (id: string) => {
    if (!user) return;
    await deleteEntry(user.uid, id);
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-[60vh]">
        <div className="hud-panel-active px-6 py-4 font-mono-tech text-sm text-[#00F5D4] animate-pulse">
          SYNCING TELEMETRY WITH CLOUD...
        </div>
      </div>
    );
  }

  const currentDayNum = ((now.getDay() + 6) % 7) + 1;
  const nowMin = now.getHours() * 60 + now.getMinutes();
  const todayEntries = entries
    .filter((e) => e.day === currentDayNum)
    .sort((a, b) => a.startMin - b.startMin);

  const activeClass = todayEntries.find(
    (e) => nowMin >= e.startMin && nowMin < e.endMin
  );
  const nextClass = todayEntries.find((e) => e.startMin > nowMin);

  const totalAttended = Object.values(attendance).reduce((s, r) => s + r.attended, 0);
  const totalConducted = Object.values(attendance).reduce(
    (s, r) => s + r.totalConducted,
    0
  );
  const overallPct =
    totalConducted === 0 ? 100 : (totalAttended / totalConducted) * 100;

  const dayEntries = entries
    .filter((e) => e.day === selectedDay)
    .sort((a, b) => a.startMin - b.startMin);

  const activeProgress = activeClass
    ? Math.min(
        100,
        Math.max(
          0,
          ((nowMin - activeClass.startMin) /
            Math.max(1, activeClass.endMin - activeClass.startMin)) *
            100
        )
      )
    : 0;

  return (
    <div className="space-y-6">
      {/* Command Header */}
      <div className="hud-panel p-5 sm:p-6 flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div className="space-y-1">
          <div className="font-mono-tech text-[11px] text-[#00F5D4] tracking-wider">
            CMD.DECK // {now.toLocaleTimeString()}
          </div>
          <h1 className="text-2xl sm:text-3xl font-bold text-white">
            Operator:{" "}
            <span className="text-[#00F5D4]">
              {user?.displayName || user?.email?.split("@")[0] || "Student"}
            </span>
          </h1>
        </div>

        <div className="flex flex-wrap items-center gap-2.5">
          <button
            onClick={() => setShowAddModal(true)}
            className="px-4 py-2.5 hud-btn-primary font-mono-tech text-xs tracking-wider"
          >
            + ADD SLOT
          </button>
          <button
            onClick={() => signOut(auth)}
            className="px-4 py-2.5 hud-btn-ghost font-mono-tech text-xs"
          >
            DISCONNECT
          </button>
        </div>
      </div>

      {/* Live Telemetry + KPI Bento */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-4">
        <div className="lg:col-span-7 hud-panel-active p-5 space-y-3">
          <div className="flex items-center justify-between">
            <span className="font-mono-tech text-[11px] font-bold text-[#A3FF12] flex items-center gap-2">
              <span className="w-2 h-2 rounded-full bg-[#A3FF12] animate-pulse" />
              {activeClass
                ? "LIVE SESSION IN PROGRESS"
                : nextClass
                  ? "UPCOMING SESSION"
                  : "DAY STATUS"}
            </span>
            <span className="font-mono-tech text-xs text-white/60">
              {dayNames[currentDayNum - 1]}
            </span>
          </div>

          {activeClass ? (
            <>
              <div className="flex items-baseline justify-between gap-4">
                <h2 className="text-xl sm:text-2xl font-bold text-white truncate">
                  {activeClass.subject}
                </h2>
                <span className="font-mono-tech text-sm font-bold text-[#00F5D4] shrink-0">
                  {activeClass.endMin - nowMin}m LEFT
                </span>
              </div>
              <p className="font-mono-tech text-xs text-white/65">
                {formatMinutes(activeClass.startMin)} &ndash;{" "}
                {formatMinutes(activeClass.endMin)}
                {activeClass.room ? ` • RM ${activeClass.room}` : ""}
              </p>
              <div className="w-full h-1.5 rounded-full bg-white/10 overflow-hidden">
                <div
                  className="h-full bg-[#00F5D4] transition-all duration-500"
                  style={{ width: `${activeProgress}%` }}
                />
              </div>
            </>
          ) : nextClass ? (
            <>
              <div className="flex items-baseline justify-between gap-4">
                <h2 className="text-xl sm:text-2xl font-bold text-white truncate">
                  {nextClass.subject}
                </h2>
                <span className="font-mono-tech text-sm font-bold text-[#FFB800] shrink-0">
                  IN {nextClass.startMin - nowMin}m
                </span>
              </div>
              <p className="font-mono-tech text-xs text-white/65">
                Starts {formatMinutes(nextClass.startMin)}
                {nextClass.room ? ` • RM ${nextClass.room}` : ""}
              </p>
            </>
          ) : (
            <div className="py-1">
              <h2 className="text-xl font-bold text-white">All Clear Today</h2>
              <p className="text-xs text-white/60 mt-1">
                No remaining lectures scheduled for {dayNames[currentDayNum - 1]}.
              </p>
            </div>
          )}
        </div>

        <div className="lg:col-span-5 grid grid-cols-3 gap-3">
          <div className="hud-panel p-4 flex flex-col justify-between">
            <span className="font-mono-tech text-[10px] text-white/50">TODAY</span>
            <span className="font-mono-tech text-2xl font-bold text-[#00F5D4]">
              {todayEntries.length}
            </span>
            <span className="font-mono-tech text-[10px] text-white/50">SLOTS</span>
          </div>
          <div className="hud-panel p-4 flex flex-col justify-between">
            <span className="font-mono-tech text-[10px] text-white/50">ATTEND</span>
            <span
              className={`font-mono-tech text-2xl font-bold ${
                overallPct >= 75 ? "text-[#A3FF12]" : "text-[#FF2A5F]"
              }`}
            >
              {overallPct.toFixed(0)}%
            </span>
            <span className="font-mono-tech text-[10px] text-white/50">OVERALL</span>
          </div>
          <div className="hud-panel p-4 flex flex-col justify-between">
            <span className="font-mono-tech text-[10px] text-white/50">EXAMS</span>
            <span className="font-mono-tech text-2xl font-bold text-[#FFB800]">
              {exams.length}
            </span>
            <span className="font-mono-tech text-[10px] text-white/50">ACTIVE</span>
          </div>
        </div>
      </div>

      {/* Day Selector Matrix */}
      <div className="grid grid-cols-7 gap-2">
        {dayNames.map((name, i) => {
          const dayVal = i + 1;
          const isSelected = selectedDay === dayVal;
          const count = entries.filter((e) => e.day === dayVal).length;
          return (
            <button
              key={name}
              onClick={() => setSelectedDay(dayVal)}
              className={`py-2.5 px-2 rounded-lg font-mono-tech text-center transition-all border ${
                isSelected
                  ? "bg-[#00F5D4]/15 border-[#00F5D4] text-[#00F5D4] shadow-[0_0_16px_rgba(0,245,212,0.2)]"
                  : "bg-white/[0.03] border-white/10 text-white/65 hover:border-white/25 hover:text-white"
              }`}
            >
              <div className="text-xs font-bold">{name}</div>
              <div className="text-[10px] opacity-70">{count}</div>
            </button>
          );
        })}
      </div>

      {/* Timeline Slots */}
      <div className="space-y-3">
        <div className="flex items-center justify-between">
          <h2 className="font-mono-tech text-xs tracking-wider text-white/70">
            TIMELINE // {dayNames[selectedDay - 1]} ({dayEntries.length} SLOTS)
          </h2>
        </div>

        {dayEntries.length === 0 ? (
          <div className="hud-panel p-10 text-center space-y-2">
            <p className="font-mono-tech text-sm text-white/60">
              NO SLOTS SCHEDULED FOR {dayNames[selectedDay - 1]}
            </p>
            <p className="text-xs text-white/40">
              Click + ADD SLOT to insert a class or lab block.
            </p>
          </div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {dayEntries.map((entry) => {
              const accent = slotColors[entry.colorIndex % slotColors.length];
              return (
                <div
                  key={entry.id}
                  className="hud-panel p-5 space-y-2.5 relative group border-l-4"
                  style={{ borderLeftColor: accent }}
                >
                  <div className="flex items-center justify-between gap-2">
                    <span
                      className="font-mono-tech text-xs font-bold"
                      style={{ color: accent }}
                    >
                      {formatMinutes(entry.startMin)} &ndash;{" "}
                      {formatMinutes(entry.endMin)}
                    </span>
                    <button
                      onClick={() => handleDeleteSlot(entry.id)}
                      className="font-mono-tech text-[11px] text-[#FF2A5F] opacity-75 sm:opacity-0 sm:group-hover:opacity-100 hover:underline transition-opacity"
                    >
                      DELETE
                    </button>
                  </div>

                  <h3 className="text-lg font-bold text-white">{entry.subject}</h3>

                  {(entry.room || entry.teacher) && (
                    <div className="flex flex-wrap gap-2 pt-1 font-mono-tech text-[11px] text-white/65">
                      {entry.room && (
                        <span className="px-2 py-0.5 rounded bg-white/5 border border-white/10">
                          RM {entry.room}
                        </span>
                      )}
                      {entry.teacher && (
                        <span className="px-2 py-0.5 rounded bg-white/5 border border-white/10">
                          {entry.teacher}
                        </span>
                      )}
                    </div>
                  )}
                </div>
              );
            })}
          </div>
        )}
      </div>

      {/* Add Modal */}
      {showAddModal && (
        <div className="fixed inset-0 bg-black/80 backdrop-blur-md flex items-center justify-center p-4 z-50">
          <div className="hud-panel-active p-6 w-full max-w-md space-y-4">
            <div className="border-b border-white/10 pb-3">
              <div className="font-mono-tech text-[10px] text-[#00F5D4]">
                NEW SLOT // {dayNames[selectedDay - 1]}
              </div>
              <h3 className="text-xl font-bold text-white">Add Schedule Block</h3>
            </div>

            <form onSubmit={handleAddSlot} className="space-y-3.5">
              <div>
                <label className="block font-mono-tech text-[11px] text-white/75 mb-1">
                  SUBJECT / TITLE
                </label>
                <input
                  type="text"
                  value={subject}
                  onChange={(e) => setSubject(e.target.value)}
                  required
                  placeholder="Data Structures"
                  className="w-full px-3.5 py-2.5 rounded-lg bg-black/50 border border-white/15 text-white text-sm focus:outline-none focus:border-[#00F5D4]"
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block font-mono-tech text-[11px] text-white/75 mb-1">
                    START TIME
                  </label>
                  <input
                    type="time"
                    value={startTime}
                    onChange={(e) => setStartTime(e.target.value)}
                    required
                    className="w-full px-3 py-2 rounded-lg bg-black/50 border border-white/15 text-white font-mono-tech text-sm focus:outline-none focus:border-[#00F5D4]"
                  />
                </div>
                <div>
                  <label className="block font-mono-tech text-[11px] text-white/75 mb-1">
                    END TIME
                  </label>
                  <input
                    type="time"
                    value={endTime}
                    onChange={(e) => setEndTime(e.target.value)}
                    required
                    className="w-full px-3 py-2 rounded-lg bg-black/50 border border-white/15 text-white font-mono-tech text-sm focus:outline-none focus:border-[#00F5D4]"
                  />
                </div>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block font-mono-tech text-[11px] text-white/75 mb-1">
                    ROOM (OPT)
                  </label>
                  <input
                    type="text"
                    value={room}
                    onChange={(e) => setRoom(e.target.value)}
                    placeholder="302"
                    className="w-full px-3.5 py-2 rounded-lg bg-black/50 border border-white/15 text-white text-sm focus:outline-none focus:border-[#00F5D4]"
                  />
                </div>
                <div>
                  <label className="block font-mono-tech text-[11px] text-white/75 mb-1">
                    INSTRUCTOR (OPT)
                  </label>
                  <input
                    type="text"
                    value={teacher}
                    onChange={(e) => setTeacher(e.target.value)}
                    placeholder="Dr. Smith"
                    className="w-full px-3.5 py-2 rounded-lg bg-black/50 border border-white/15 text-white text-sm focus:outline-none focus:border-[#00F5D4]"
                  />
                </div>
              </div>

              <div className="flex gap-3 pt-2">
                <button
                  type="button"
                  onClick={() => setShowAddModal(false)}
                  className="flex-1 py-2.5 hud-btn-ghost font-mono-tech text-xs"
                >
                  CANCEL
                </button>
                <button
                  type="submit"
                  className="flex-1 py-2.5 hud-btn-primary font-mono-tech text-xs"
                >
                  COMMIT SLOT
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
