"use client";

import { useEffect, useState } from "react";
import { auth } from "@/lib/firebase";
import { onAuthStateChanged, User } from "firebase/auth";
import { useRouter } from "next/navigation";
import { ClassEntry, subscribeEntries } from "@/lib/firestore";
import { formatMinutes } from "@/lib/useCurrentTime";

const dayNames = ["MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"];
const slotColors = ["#00F5D4", "#5B6CFF", "#A3FF12", "#FFB800", "#FF2A5F", "#38BDF8"];

export default function WeekGridPage() {
  const router = useRouter();
  const [user, setUser] = useState<User | null>(null);
  const [entries, setEntries] = useState<ClassEntry[]>([]);

  const todayDayVal = ((new Date().getDay() + 6) % 7) + 1;

  useEffect(() => {
    const unsubscribe = onAuthStateChanged(auth, (currentUser) => {
      setUser(currentUser);
      if (!currentUser) router.push("/login");
    });
    return () => unsubscribe();
  }, [router]);

  useEffect(() => {
    if (!user) return;
    return subscribeEntries(user.uid, setEntries);
  }, [user]);

  return (
    <div className="space-y-6">
      <div className="hud-panel p-6 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div>
          <div className="font-mono-tech text-[11px] text-[#00F5D4] tracking-wider">
            MATRIX.VIEW // 7-DAY TIMETABLE
          </div>
          <h1 className="text-2xl font-bold text-white">Weekly Schedule Grid</h1>
        </div>
        <div className="font-mono-tech text-xs text-white/60">
          TOTAL SLOTS: <span className="text-[#00F5D4] font-bold">{entries.length}</span>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-7 gap-3 overflow-x-auto">
        {dayNames.map((name, idx) => {
          const dayVal = idx + 1;
          const isToday = dayVal === todayDayVal;
          const dayEntries = entries
            .filter((e) => e.day === dayVal)
            .sort((a, b) => a.startMin - b.startMin);

          return (
            <div
              key={name}
              className={`${isToday ? "hud-panel-active" : "hud-panel"} p-3.5 space-y-3 min-w-[155px]`}
            >
              <div className="flex items-center justify-between pb-2 border-b border-white/10">
                <h3
                  className={`font-mono-tech font-bold text-xs ${
                    isToday ? "text-[#00F5D4]" : "text-white"
                  }`}
                >
                  {name}
                </h3>
                <span className="font-mono-tech text-[10px] text-white/50">
                  {dayEntries.length}
                </span>
              </div>

              {dayEntries.length === 0 ? (
                <div className="text-center font-mono-tech text-[11px] text-white/30 py-8">
                  EMPTY
                </div>
              ) : (
                dayEntries.map((e) => {
                  const accent = slotColors[e.colorIndex % slotColors.length];
                  return (
                    <div
                      key={e.id}
                      className="p-2.5 rounded-lg bg-black/40 border border-white/10 border-l-2 space-y-1"
                      style={{ borderLeftColor: accent }}
                    >
                      <span
                        className="font-mono-tech text-[10px] font-bold block"
                        style={{ color: accent }}
                      >
                        {formatMinutes(e.startMin)} &ndash; {formatMinutes(e.endMin)}
                      </span>
                      <h4 className="font-bold text-xs text-white truncate">
                        {e.subject}
                      </h4>
                      {e.room && (
                        <p className="font-mono-tech text-[10px] text-white/55">
                          RM {e.room}
                        </p>
                      )}
                    </div>
                  );
                })
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
}
