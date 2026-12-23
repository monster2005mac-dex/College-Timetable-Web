"use client";

import { useEffect, useState } from "react";
import { auth } from "@/lib/firebase";
import { onAuthStateChanged, User } from "firebase/auth";
import { useRouter } from "next/navigation";
import {
  ClassEntry,
  ExamEntry,
  subscribeEntries,
  subscribeExams,
} from "@/lib/firestore";
import { formatMinutes } from "@/lib/useCurrentTime";

const dayNames = ["MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"];

export default function CalendarPage() {
  const router = useRouter();
  const [user, setUser] = useState<User | null>(null);
  const [entries, setEntries] = useState<ClassEntry[]>([]);
  const [exams, setExams] = useState<ExamEntry[]>([]);

  const now = new Date();
  const year = now.getFullYear();
  const month = now.getMonth();
  const [selectedDate, setSelectedDate] = useState<number>(now.getDate());

  useEffect(() => {
    const unsubscribe = onAuthStateChanged(auth, (currentUser) => {
      setUser(currentUser);
      if (!currentUser) router.push("/login");
    });
    return () => unsubscribe();
  }, [router]);

  useEffect(() => {
    if (!user) return;
    const unSub1 = subscribeEntries(user.uid, setEntries);
    const unSub2 = subscribeExams(user.uid, setExams);
    return () => {
      unSub1();
      unSub2();
    };
  }, [user]);

  const daysInMonth = new Date(year, month + 1, 0).getDate();
  const firstDayOffset = (new Date(year, month, 1).getDay() + 6) % 7; // Monday = 0
  const monthLabel = now.toLocaleString("en-US", { month: "long", year: "numeric" });

  const selectedDateObj = new Date(year, month, selectedDate);
  const selectedIso = `${year}-${String(month + 1).padStart(2, "0")}-${String(
    selectedDate
  ).padStart(2, "0")}`;
  const selectedDayOfWeek = ((selectedDateObj.getDay() + 6) % 7) + 1;

  const selectedDayEntries = entries
    .filter((e) => e.day === selectedDayOfWeek)
    .sort((a, b) => a.startMin - b.startMin);
  const selectedDayExams = exams.filter((ex) => ex.dateIso === selectedIso);

  return (
    <div className="space-y-6">
      <div className="hud-panel p-6 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div>
          <div className="font-mono-tech text-[11px] text-[#00F5D4] tracking-wider">
            CHRONO.CALENDAR // MONTHLY MATRIX
          </div>
          <h1 className="text-2xl font-bold text-white">{monthLabel}</h1>
        </div>
        <div className="font-mono-tech text-xs text-white/60">
          SELECTED: <span className="text-[#00F5D4] font-bold">{selectedIso}</span>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        <div className="lg:col-span-8 hud-panel p-4 sm:p-5 space-y-3">
          <div className="grid grid-cols-7 gap-2 text-center font-mono-tech text-[11px] font-bold text-[#00F5D4]">
            {dayNames.map((d) => (
              <div key={d} className="py-1">
                {d}
              </div>
            ))}
          </div>

          <div className="grid grid-cols-7 gap-2">
            {Array.from({ length: firstDayOffset }).map((_, i) => (
              <div key={`empty-${i}`} className="p-3 rounded-lg bg-white/[0.01]" />
            ))}

            {Array.from({ length: daysInMonth }).map((_, idx) => {
              const dateNum = idx + 1;
              const iso = `${year}-${String(month + 1).padStart(2, "0")}-${String(
                dateNum
              ).padStart(2, "0")}`;
              const dow = ((new Date(year, month, dateNum).getDay() + 6) % 7) + 1;
              const hasClasses = entries.some((e) => e.day === dow);
              const hasExams = exams.some((ex) => ex.dateIso === iso);
              const isSelected = selectedDate === dateNum;
              const isToday = dateNum === now.getDate();

              return (
                <button
                  key={dateNum}
                  onClick={() => setSelectedDate(dateNum)}
                  className={`p-2.5 sm:p-3 rounded-lg text-left space-y-2 transition-all border ${
                    isSelected
                      ? "bg-[#00F5D4]/15 border-[#00F5D4] shadow-[0_0_16px_rgba(0,245,212,0.2)]"
                      : isToday
                        ? "bg-[#5B6CFF]/15 border-[#5B6CFF]/60"
                        : "bg-black/30 border-white/10 hover:border-white/25"
                  }`}
                >
                  <span
                    className={`font-mono-tech font-bold text-xs ${
                      isSelected ? "text-[#00F5D4]" : "text-white"
                    }`}
                  >
                    {dateNum}
                  </span>
                  <div className="flex gap-1 min-h-[6px]">
                    {hasClasses && (
                      <span className="w-1.5 h-1.5 rounded-full bg-[#00F5D4]" />
                    )}
                    {hasExams && (
                      <span className="w-1.5 h-1.5 rounded-full bg-[#FF2A5F]" />
                    )}
                  </div>
                </button>
              );
            })}
          </div>
        </div>

        {/* Selected Day Inspector */}
        <div className="lg:col-span-4 hud-panel p-5 space-y-4">
          <div className="border-b border-white/10 pb-3">
            <div className="font-mono-tech text-[10px] text-[#00F5D4]">
              DAY INSPECTOR // {dayNames[selectedDayOfWeek - 1]}
            </div>
            <h2 className="text-lg font-bold text-white">{selectedIso}</h2>
          </div>

          {selectedDayExams.length > 0 && (
            <div className="space-y-2">
              <div className="font-mono-tech text-[10px] text-[#FF2A5F]">
                DEADLINES ({selectedDayExams.length})
              </div>
              {selectedDayExams.map((ex) => (
                <div
                  key={ex.id}
                  className="p-3 rounded-lg bg-[#FF2A5F]/10 border border-[#FF2A5F]/40"
                >
                  <div className="font-bold text-xs text-white">{ex.title}</div>
                  <div className="font-mono-tech text-[10px] text-white/70">
                    {ex.subject} &bull; {ex.priority}
                  </div>
                </div>
              ))}
            </div>
          )}

          <div className="space-y-2">
            <div className="font-mono-tech text-[10px] text-white/50">
              CLASSES ({selectedDayEntries.length})
            </div>
            {selectedDayEntries.length === 0 ? (
              <p className="font-mono-tech text-xs text-white/40 py-4">
                No classes scheduled.
              </p>
            ) : (
              selectedDayEntries.map((entry) => (
                <div
                  key={entry.id}
                  className="p-3 rounded-lg bg-black/40 border border-white/10 border-l-2 border-l-[#00F5D4]"
                >
                  <div className="font-mono-tech text-[10px] text-[#00F5D4]">
                    {formatMinutes(entry.startMin)} &ndash;{" "}
                    {formatMinutes(entry.endMin)}
                  </div>
                  <div className="font-bold text-xs text-white mt-0.5">
                    {entry.subject}
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
