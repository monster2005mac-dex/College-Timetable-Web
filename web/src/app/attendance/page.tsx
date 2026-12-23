"use client";

import { useEffect, useState } from "react";
import { auth } from "@/lib/firebase";
import { onAuthStateChanged, User } from "firebase/auth";
import { useRouter } from "next/navigation";
import {
  AttendanceRecord,
  ClassEntry,
  subscribeAttendance,
  subscribeEntries,
  saveAttendanceRecord,
} from "@/lib/firestore";

function computeBunkAdvice(
  attended: number,
  total: number,
  targetPct: number
): { isSafe: boolean; message: string } {
  if (total === 0) {
    return { isSafe: true, message: "NO SESSIONS LOGGED YET" };
  }
  const pct = (attended / total) * 100;
  if (pct >= targetPct) {
    const canBunk = Math.max(
      0,
      Math.floor((100 * attended - targetPct * total) / targetPct)
    );
    return {
      isSafe: true,
      message:
        canBunk > 0
          ? `SAFE // CAN BUNK ${canBunk} ${canBunk === 1 ? "CLASS" : "CLASSES"}`
          : "ON TARGET // DO NOT BUNK NEXT",
    };
  }
  const mustAttend = Math.max(
    1,
    Math.ceil((targetPct * total - 100 * attended) / (100 - targetPct))
  );
  return {
    isSafe: false,
    message: `ALERT // ATTEND NEXT ${mustAttend} ${mustAttend === 1 ? "CLASS" : "CLASSES"}`,
  };
}

export default function AttendancePage() {
  const router = useRouter();
  const [user, setUser] = useState<User | null>(null);
  const [targetPct, setTargetPct] = useState<number>(75);

  const [entries, setEntries] = useState<ClassEntry[]>([]);
  const [attendance, setAttendance] = useState<Record<string, AttendanceRecord>>({});
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const unsubscribe = onAuthStateChanged(auth, (currentUser) => {
      setUser(currentUser);
      if (!currentUser) router.push("/login");
    });
    return () => unsubscribe();
  }, [router]);

  useEffect(() => {
    if (!user) return;
    const unSubEntries = subscribeEntries(user.uid, setEntries);
    const unSubAttendance = subscribeAttendance(user.uid, setAttendance);
    return () => {
      unSubEntries();
      unSubAttendance();
    };
  }, [user]);

  const subjects = Array.from(
    new Set([...entries.map((e) => e.subject), ...Object.keys(attendance)])
  ).filter(Boolean);

  const totalAttended = Object.values(attendance).reduce((s, r) => s + r.attended, 0);
  const totalConducted = Object.values(attendance).reduce(
    (s, r) => s + r.totalConducted,
    0
  );
  const overallPct =
    totalConducted === 0 ? 100 : (totalAttended / totalConducted) * 100;

  const handleUpdate = async (
    subject: string,
    deltaAttended: number,
    deltaMissed: number
  ) => {
    if (!user) return;
    const current = attendance[subject] || {
      subject,
      attended: 0,
      missed: 0,
      totalConducted: 0,
      percentage: 100,
    };

    const newAttended = Math.max(0, current.attended + deltaAttended);
    const newMissed = Math.max(0, current.missed + deltaMissed);
    const newTotal = newAttended + newMissed;
    const newPct = newTotal === 0 ? 100 : (newAttended / newTotal) * 100;

    const updated: AttendanceRecord = {
      subject,
      attended: newAttended,
      missed: newMissed,
      totalConducted: newTotal,
      percentage: newPct,
    };

    try {
      setError(null);
      await saveAttendanceRecord(user.uid, updated);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : "Failed to save attendance");
    }
  };

  return (
    <div className="space-y-6">
      {/* Telemetry Header */}
      <div className="hud-panel-active p-6 flex flex-col md:flex-row md:items-center justify-between gap-5">
        <div className="space-y-1">
          <div className="font-mono-tech text-[11px] text-[#00F5D4] tracking-wider">
            BUNK.ENGINE // ATTENDANCE TELEMETRY
          </div>
          <h1 className="text-2xl sm:text-3xl font-bold text-white">
            Attendance &amp; Bunk Manager
          </h1>
          <p className="font-mono-tech text-xs text-white/65">
            OVERALL: {totalAttended}/{totalConducted} ({overallPct.toFixed(1)}%)
          </p>
        </div>

        <div className="flex items-center gap-2">
          <span className="font-mono-tech text-[11px] text-white/60 mr-1">
            TARGET:
          </span>
          {[75, 80, 85].map((pct) => (
            <button
              key={pct}
              onClick={() => setTargetPct(pct)}
              className={`px-3.5 py-1.5 rounded-md font-mono-tech text-xs font-bold border transition-all ${
                targetPct === pct
                  ? "bg-[#00F5D4] text-[#05070B] border-[#00F5D4]"
                  : "bg-black/40 text-white/75 border-white/15 hover:border-[#00F5D4]/50"
              }`}
            >
              {pct}%
            </button>
          ))}
        </div>
      </div>

      {error && (
        <div className="p-3 rounded-lg bg-[#FF2A5F]/15 border border-[#FF2A5F]/50 font-mono-tech text-xs text-[#FF8BA7]">
          ERR // {error}
        </div>
      )}

      {/* Subject Grid */}
      {subjects.length === 0 ? (
        <div className="hud-panel p-12 text-center space-y-2">
          <p className="font-mono-tech text-sm text-white/60">NO SUBJECTS DETECTED</p>
          <p className="text-xs text-white/40">
            Add class slots on the Command Deck to initialize attendance tracking.
          </p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-5">
          {subjects.map((sub) => {
            const rec = attendance[sub] || {
              subject: sub,
              attended: 0,
              missed: 0,
              totalConducted: 0,
              percentage: 100,
            };
            const advice = computeBunkAdvice(
              rec.attended,
              rec.totalConducted,
              targetPct
            );

            return (
              <div
                key={sub}
                className={`hud-panel p-5 space-y-4 border-l-4 ${
                  advice.isSafe ? "border-l-[#A3FF12]" : "border-l-[#FF2A5F]"
                }`}
              >
                <div className="flex items-start justify-between gap-4">
                  <div className="space-y-1 min-w-0">
                    <h3 className="text-lg font-bold text-white truncate">{sub}</h3>
                    <p className="font-mono-tech text-xs text-white/60">
                      {rec.attended} PRESENT &bull; {rec.missed} BUNKED &bull;{" "}
                      {rec.totalConducted} TOTAL
                    </p>
                  </div>
                  <span
                    className={`font-mono-tech text-2xl font-extrabold shrink-0 ${
                      advice.isSafe ? "text-[#A3FF12]" : "text-[#FF2A5F]"
                    }`}
                  >
                    {rec.percentage.toFixed(1)}%
                  </span>
                </div>

                {/* Progress Bar */}
                <div className="w-full h-2 rounded-full bg-white/10 overflow-hidden">
                  <div
                    className={`h-full transition-all duration-300 ${
                      advice.isSafe ? "bg-[#00F5D4]" : "bg-[#FF2A5F]"
                    }`}
                    style={{ width: `${Math.min(100, rec.percentage)}%` }}
                  />
                </div>

                {/* Advice + Controls */}
                <div className="flex flex-wrap items-center justify-between gap-3 pt-1">
                  <span
                    className={`font-mono-tech text-[10px] px-2.5 py-1 rounded font-bold border ${
                      advice.isSafe
                        ? "bg-[#A3FF12]/10 text-[#A3FF12] border-[#A3FF12]/35"
                        : "bg-[#FF2A5F]/15 text-[#FF8BA7] border-[#FF2A5F]/40"
                    }`}
                  >
                    {advice.message}
                  </span>

                  <div className="flex gap-2">
                    <button
                      onClick={() => handleUpdate(sub, -1, 0)}
                      disabled={rec.attended === 0}
                      title="Undo 1 present"
                      className="px-2 py-1.5 rounded-md bg-white/5 border border-white/15 font-mono-tech text-[11px] font-bold text-white/70 hover:border-white/40 disabled:opacity-30"
                    >
                      -1
                    </button>
                    <button
                      onClick={() => handleUpdate(sub, 1, 0)}
                      className="px-3 py-1.5 rounded-md bg-[#A3FF12]/15 border border-[#A3FF12]/50 font-mono-tech text-[11px] font-bold text-[#A3FF12] hover:bg-[#A3FF12] hover:text-[#05070B] transition-colors"
                    >
                      + PRESENT
                    </button>
                    <button
                      onClick={() => handleUpdate(sub, 0, -1)}
                      disabled={rec.missed === 0}
                      title="Undo 1 bunked"
                      className="px-2 py-1.5 rounded-md bg-white/5 border border-white/15 font-mono-tech text-[11px] font-bold text-white/70 hover:border-white/40 disabled:opacity-30"
                    >
                      -1
                    </button>
                    <button
                      onClick={() => handleUpdate(sub, 0, 1)}
                      className="px-3 py-1.5 rounded-md bg-[#FF2A5F]/15 border border-[#FF2A5F]/50 font-mono-tech text-[11px] font-bold text-[#FF8BA7] hover:bg-[#FF2A5F] hover:text-white transition-colors"
                    >
                      + BUNKED
                    </button>
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
