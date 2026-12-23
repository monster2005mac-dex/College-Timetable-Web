"use client";

import { useEffect, useState } from "react";
import { auth } from "@/lib/firebase";
import { onAuthStateChanged, signOut, User } from "firebase/auth";
import { useRouter } from "next/navigation";
import { exportTimetableIcs } from "@/lib/exportIcs";
import { subscribeEntries, ClassEntry } from "@/lib/firestore";

export default function SettingsPage() {
  const router = useRouter();
  const [user, setUser] = useState<User | null>(null);
  const [entries, setEntries] = useState<ClassEntry[]>([]);
  const [is24Hour, setIs24Hour] = useState(false);

  useEffect(() => {
    const saved = localStorage.getItem("chrono_24h");
    if (saved === "true") setIs24Hour(true);
  }, []);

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

  const toggle24Hour = (checked: boolean) => {
    setIs24Hour(checked);
    localStorage.setItem("chrono_24h", String(checked));
  };

  return (
    <div className="space-y-6 max-w-3xl mx-auto">
      <div className="hud-panel-active p-6 space-y-1">
        <div className="font-mono-tech text-[11px] text-[#00F5D4] tracking-wider">
          SYS.CONFIG // PREFERENCES &amp; EXPORT
        </div>
        <h1 className="text-2xl font-bold text-white">System Configuration</h1>
      </div>

      {/* Cloud Account */}
      <div className="hud-panel p-6 space-y-4">
        <div className="font-mono-tech text-xs text-white/60">CLOUD IDENTITY</div>
        <div className="p-4 rounded-lg bg-black/40 border border-white/10 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div>
            <span className="font-mono-tech text-[10px] text-[#A3FF12] font-bold block">
              CONNECTED OPERATOR
            </span>
            <span className="font-mono-tech text-sm font-bold text-white">
              {user?.email || "Student"}
            </span>
          </div>
          <button
            onClick={() => signOut(auth)}
            className="px-4 py-2 hud-btn-ghost font-mono-tech text-xs"
          >
            DISCONNECT
          </button>
        </div>
      </div>

      {/* Calendar Export */}
      <div className="hud-panel p-6 space-y-4">
        <div className="font-mono-tech text-xs text-white/60">DATA PORTABILITY</div>
        <p className="text-xs text-white/70">
          Export your active schedule ({entries.length} slots) as an RFC 5545{" "}
          <code className="font-mono-tech text-[#00F5D4]">.ics</code> file for Google
          Calendar or Apple Calendar.
        </p>
        <button
          onClick={() => exportTimetableIcs(entries)}
          className="px-5 py-2.5 hud-btn-primary font-mono-tech text-xs tracking-wider"
        >
          EXPORT .ICS CALENDAR
        </button>
      </div>

      {/* Time Format */}
      <div className="hud-panel p-6 flex items-center justify-between gap-4">
        <div>
          <h3 className="text-base font-bold text-white">24-Hour Military Clock</h3>
          <p className="font-mono-tech text-xs text-white/60">
            Render timestamps as 14:30 instead of 2:30 PM
          </p>
        </div>
        <input
          type="checkbox"
          checked={is24Hour}
          onChange={(e) => toggle24Hour(e.target.checked)}
          className="w-5 h-5 accent-[#00F5D4] cursor-pointer"
        />
      </div>
    </div>
  );
}
