"use client";

import { useEffect, useState } from "react";
import { auth } from "@/lib/firebase";
import { onAuthStateChanged, User } from "firebase/auth";
import { useRouter } from "next/navigation";
import {
  ExamEntry,
  subscribeExams,
  saveExamEntry,
  deleteExamEntry,
} from "@/lib/firestore";

function getDaysRemainingLabel(dateIso: string): { label: string; urgent: boolean } {
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  const target = new Date(`${dateIso}T00:00:00`);
  const diffDays = Math.round((target.getTime() - today.getTime()) / 86400000);
  if (diffDays < 0) return { label: `OVERDUE ${Math.abs(diffDays)}D`, urgent: true };
  if (diffDays === 0) return { label: "TODAY", urgent: true };
  return { label: `D-${diffDays}`, urgent: diffDays <= 3 };
}

export default function ExamsPage() {
  const router = useRouter();
  const [user, setUser] = useState<User | null>(null);
  const [exams, setExams] = useState<ExamEntry[]>([]);
  const [showAddModal, setShowAddModal] = useState(false);

  const [title, setTitle] = useState("");
  const [subject, setSubject] = useState("");
  const [dateIso, setDateIso] = useState(new Date().toISOString().split("T")[0]);
  const [priority, setPriority] = useState("HIGH");

  useEffect(() => {
    const unsubscribe = onAuthStateChanged(auth, (currentUser) => {
      setUser(currentUser);
      if (!currentUser) router.push("/login");
    });
    return () => unsubscribe();
  }, [router]);

  useEffect(() => {
    if (!user) return;
    return subscribeExams(user.uid, setExams);
  }, [user]);

  const handleAddExam = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!user || !title.trim()) return;

    const newExam: ExamEntry = {
      id: crypto.randomUUID(),
      title: title.trim(),
      subject: subject.trim(),
      dateIso,
      priority,
    };

    await saveExamEntry(user.uid, newExam);
    setTitle("");
    setSubject("");
    setShowAddModal(false);
  };

  const handleDeleteExam = async (id: string) => {
    if (!user) return;
    await deleteExamEntry(user.uid, id);
  };

  const sortedExams = [...exams].sort((a, b) => a.dateIso.localeCompare(b.dateIso));

  return (
    <div className="space-y-6">
      <div className="hud-panel-active p-6 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div className="space-y-1">
          <div className="font-mono-tech text-[11px] text-[#00F5D4] tracking-wider">
            RADAR // DEADLINE TELEMETRY
          </div>
          <h1 className="text-2xl sm:text-3xl font-bold text-white">
            Exams &amp; Assignments
          </h1>
        </div>

        <button
          onClick={() => setShowAddModal(true)}
          className="px-5 py-2.5 hud-btn-primary font-mono-tech text-xs tracking-wider"
        >
          + ADD DEADLINE
        </button>
      </div>

      {sortedExams.length === 0 ? (
        <div className="hud-panel p-12 text-center space-y-2">
          <p className="font-mono-tech text-sm text-white/60">NO ACTIVE DEADLINES</p>
          <p className="text-xs text-white/40">
            Click + ADD DEADLINE to track midterms, finals, or project submissions.
          </p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {sortedExams.map((exam) => {
            const countdown = getDaysRemainingLabel(exam.dateIso);
            const isHigh = exam.priority === "HIGH";
            const isMed = exam.priority === "MEDIUM";
            const accent = isHigh ? "#FF2A5F" : isMed ? "#FFB800" : "#00F5D4";

            return (
              <div
                key={exam.id}
                className="hud-panel p-5 space-y-3 relative group border-l-4"
                style={{ borderLeftColor: accent }}
              >
                <div className="flex items-center justify-between gap-2">
                  <div className="flex items-center gap-2">
                    <span
                      className="font-mono-tech text-[10px] px-2 py-0.5 rounded font-bold border"
                      style={{
                        color: accent,
                        borderColor: `${accent}66`,
                        backgroundColor: `${accent}18`,
                      }}
                    >
                      {exam.priority}
                    </span>
                    <span
                      className={`font-mono-tech text-[10px] px-2 py-0.5 rounded font-bold ${
                        countdown.urgent
                          ? "bg-[#FF2A5F]/20 text-[#FF8BA7]"
                          : "bg-white/10 text-white/75"
                      }`}
                    >
                      {countdown.label}
                    </span>
                  </div>

                  <button
                    onClick={() => handleDeleteExam(exam.id)}
                    className="font-mono-tech text-[11px] text-[#FF2A5F] opacity-75 sm:opacity-0 sm:group-hover:opacity-100 hover:underline transition-opacity"
                  >
                    DELETE
                  </button>
                </div>

                <h3 className="text-lg font-bold text-white">{exam.title}</h3>
                <div className="flex items-center justify-between font-mono-tech text-xs text-white/65">
                  <span>{exam.subject}</span>
                  <span className="text-[#00F5D4]">{exam.dateIso}</span>
                </div>
              </div>
            );
          })}
        </div>
      )}

      {showAddModal && (
        <div className="fixed inset-0 bg-black/80 backdrop-blur-md flex items-center justify-center p-4 z-50">
          <div className="hud-panel-active p-6 w-full max-w-md space-y-4">
            <div className="border-b border-white/10 pb-3">
              <div className="font-mono-tech text-[10px] text-[#00F5D4]">
                NEW DEADLINE // RADAR
              </div>
              <h3 className="text-xl font-bold text-white">Add Exam / Task</h3>
            </div>

            <form onSubmit={handleAddExam} className="space-y-3.5">
              <div>
                <label className="block font-mono-tech text-[11px] text-white/75 mb-1">
                  TITLE
                </label>
                <input
                  type="text"
                  value={title}
                  onChange={(e) => setTitle(e.target.value)}
                  required
                  placeholder="Midterm Exam"
                  className="w-full px-3.5 py-2.5 rounded-lg bg-black/50 border border-white/15 text-white text-sm focus:outline-none focus:border-[#00F5D4]"
                />
              </div>

              <div>
                <label className="block font-mono-tech text-[11px] text-white/75 mb-1">
                  SUBJECT
                </label>
                <input
                  type="text"
                  value={subject}
                  onChange={(e) => setSubject(e.target.value)}
                  required
                  placeholder="Computer Networks"
                  className="w-full px-3.5 py-2.5 rounded-lg bg-black/50 border border-white/15 text-white text-sm focus:outline-none focus:border-[#00F5D4]"
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block font-mono-tech text-[11px] text-white/75 mb-1">
                    DUE DATE
                  </label>
                  <input
                    type="date"
                    value={dateIso}
                    onChange={(e) => setDateIso(e.target.value)}
                    required
                    className="w-full px-3 py-2 rounded-lg bg-black/50 border border-white/15 text-white font-mono-tech text-sm focus:outline-none focus:border-[#00F5D4]"
                  />
                </div>
                <div>
                  <label className="block font-mono-tech text-[11px] text-white/75 mb-1">
                    PRIORITY
                  </label>
                  <select
                    value={priority}
                    onChange={(e) => setPriority(e.target.value)}
                    className="w-full px-3 py-2 rounded-lg bg-black/50 border border-white/15 text-white font-mono-tech text-sm focus:outline-none focus:border-[#00F5D4]"
                  >
                    <option value="HIGH">HIGH</option>
                    <option value="MEDIUM">MEDIUM</option>
                    <option value="LOW">LOW</option>
                  </select>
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
                  SAVE DEADLINE
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
