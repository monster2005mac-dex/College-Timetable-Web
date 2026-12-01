"use client";

import { useEffect, useState } from "react";
import type { FormEvent } from "react";
import { onAuthStateChanged, signOut } from "firebase/auth";
import type { User } from "firebase/auth";
import { usePathname, useRouter } from "next/navigation";
import Link from "next/link";
import { ArrowLeft, ArrowRight, CalendarDays, Check, CheckSquare, Clock3, GraduationCap, LogOut, Pause, Pencil, Play, Plus, RotateCcw, Timer, Trash2, X } from "lucide-react";
import { auth } from "@/lib/firebase";
import { AttendanceRecord, ClassEntry, ExamEntry, NoteEntry, deleteEntry, saveAttendanceRecord, saveEntry, subscribeAttendance, subscribeEntries, subscribeExams, subscribeNotes } from "@/lib/firestore";
import { formatMinutes } from "@/lib/useCurrentTime";
import EventProgressBar from "@/components/EventProgressBar";

function dateKey(date: Date) {
  const localDate = new Date(date.getTime() - date.getTimezoneOffset() * 60_000);
  return localDate.toISOString().slice(0, 10);
}

function parseDate(value: string | null) {
  if (!value || !/^\d{4}-\d{2}-\d{2}$/.test(value)) return null;
  const parsed = new Date(`${value}T12:00:00`);
  return Number.isNaN(parsed.getTime()) || dateKey(parsed) !== value ? null : parsed;
}

function entriesForDate(entries: ClassEntry[], date: Date) {
  const key = dateKey(date);
  const weekday = ((date.getDay() + 6) % 7) + 1;
  const datedEntries = entries.filter((entry) => entry.dateIso === key);
  const hiddenRecurringIds = new Set(datedEntries.map((entry) => entry.overrideOfId).filter(Boolean));
  return [
    ...entries.filter((entry) => (entry.dateIso === undefined || entry.dateIso === null) && entry.day === weekday && !hiddenRecurringIds.has(entry.id)),
    ...datedEntries,
  ].sort((a, b) => a.startMin - b.startMin);
}

function timeValue(minutes: number) {
  return `${String(Math.floor(minutes / 60)).padStart(2, "0")}:${String(minutes % 60).padStart(2, "0")}`;
}

function timeMinutes(value: string) {
  const [hours, minutes] = value.split(":").map(Number);
  return hours * 60 + minutes;
}

export default function DaySchedule() {
  const router = useRouter();
  const pathname = usePathname();
  const [user, setUser] = useState<User | null>(null);
  const [authReady, setAuthReady] = useState(false);
  const [entries, setEntries] = useState<ClassEntry[]>([]);
  const [attendance, setAttendance] = useState<Record<string, AttendanceRecord>>({});
  const [exams, setExams] = useState<ExamEntry[]>([]);
  const [notes, setNotes] = useState<NoteEntry[]>([]);
  const [attendanceToast, setAttendanceToast] = useState("");
  const [focusMins, setFocusMins] = useState(25);
  const [focusSecLeft, setFocusSecLeft] = useState(25 * 60);
  const [focusRunning, setFocusRunning] = useState(false);
  const [selectedDate, setSelectedDate] = useState(() => new Date());
  const [dateReady, setDateReady] = useState(false);
  const [editorOpen, setEditorOpen] = useState(false);
  const [editingEntry, setEditingEntry] = useState<ClassEntry | null>(null);
  const [subject, setSubject] = useState("");
  const [room, setRoom] = useState("");
  const [teacher, setTeacher] = useState("");
  const [startMin, setStartMin] = useState(540);
  const [endMin, setEndMin] = useState(600);
  const [repeatWeekly, setRepeatWeekly] = useState(false);
  const [saving, setSaving] = useState(false);
  const [workingEntryId, setWorkingEntryId] = useState("");
  const [formError, setFormError] = useState("");
  const [actionError, setActionError] = useState("");

  useEffect(() => {
    const unsubscribe = onAuthStateChanged(auth, (currentUser) => {
      setUser(currentUser);
      setAuthReady(true);
      if (!currentUser) router.replace("/login");
    });
    return () => unsubscribe();
  }, [router]);

  useEffect(() => {
    if (!user) return;
    const unsubEntries = subscribeEntries(user.uid, setEntries);
    const unsubAttendance = subscribeAttendance(user.uid, setAttendance);
    const unsubExams = subscribeExams(user.uid, setExams);
    const unsubNotes = subscribeNotes(user.uid, setNotes);
    return () => {
      unsubEntries();
      unsubAttendance();
      unsubExams();
      unsubNotes();
    };
  }, [user]);

  useEffect(() => {
    if (!focusRunning) return;
    const timer = window.setInterval(() => {
      setFocusSecLeft((prev) => {
        if (prev <= 1) {
          setFocusRunning(false);
          return 0;
        }
        return prev - 1;
      });
    }, 1000);
    return () => window.clearInterval(timer);
  }, [focusRunning]);

  const markQuickAttendance = async (subjectName: string, attended: boolean) => {
    if (!user || !subjectName) return;
    const current = attendance[subjectName] || {
      subject: subjectName,
      attended: 0,
      missed: 0,
      totalConducted: 0,
      percentage: 100,
    };
    const newAttended = current.attended + (attended ? 1 : 0);
    const newMissed = current.missed + (attended ? 0 : 1);
    const newTotal = newAttended + newMissed;
    const newPct = newTotal === 0 ? 100 : (newAttended / newTotal) * 100;
    await saveAttendanceRecord(user.uid, {
      subject: subjectName,
      attended: newAttended,
      missed: newMissed,
      totalConducted: newTotal,
      percentage: newPct,
    });
    setAttendanceToast(`${subjectName}: marked ${attended ? "present" : "bunked"} (${newPct.toFixed(1)}%)`);
    window.setTimeout(() => setAttendanceToast(""), 2800);
  };

  useEffect(() => {
    const fromUrl = parseDate(new URLSearchParams(window.location.search).get("date"));
    if (fromUrl) setSelectedDate(fromUrl);
    setDateReady(true);
  }, []);

  const selectedKey = dateKey(selectedDate);
  const selectedEntries = entriesForDate(entries, selectedDate);
  const weekday = ((selectedDate.getDay() + 6) % 7) + 1;
  const weekdayName = selectedDate.toLocaleDateString("en-US", { weekday: "long" });
  const isToday = selectedKey === dateKey(new Date());

  const chooseDate = (date: Date) => {
    setSelectedDate(date);
    window.history.replaceState(null, "", `${pathname}?date=${dateKey(date)}`);
    setActionError("");
  };

  const shiftDate = (amount: number) => {
    const next = new Date(selectedDate);
    next.setDate(next.getDate() + amount);
    chooseDate(next);
  };

  const openEditor = (entry?: ClassEntry) => {
    setEditingEntry(entry ?? null);
    setSubject(entry?.subject ?? "");
    setRoom(entry?.room ?? "");
    setTeacher(entry?.teacher ?? "");
    setStartMin(entry?.startMin ?? 540);
    setEndMin(entry?.endMin ?? 600);
    setRepeatWeekly(false);
    setFormError("");
    setEditorOpen(true);
  };

  const saveClass = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    if (!user || saving) return;
    if (!subject.trim()) {
      setFormError("Enter a name for this class or activity.");
      return;
    }
    if (endMin <= startMin) return;

    setSaving(true);
    setFormError("");
    try {
      if (editingEntry) {
        const originalId = editingEntry.overrideOfId ?? editingEntry.id;
        const isRecurring = !editingEntry.dateIso;
        await saveEntry(user.uid, {
          ...editingEntry,
          id: isRecurring ? `occ_${selectedKey}_${originalId}` : editingEntry.id,
          subject: subject.trim(),
          room: room.trim(),
          teacher: teacher.trim(),
          day: weekday,
          startMin,
          endMin,
          dateIso: selectedKey,
          overrideOfId: isRecurring ? originalId : editingEntry.overrideOfId,
          isCancelled: false,
        });
      } else {
        const entry: ClassEntry = {
          id: crypto.randomUUID(),
          subject: subject.trim(),
          room: room.trim(),
          teacher: teacher.trim(),
          day: weekday,
          startMin,
          endMin,
          colorIndex: Math.floor(Math.random() * 6),
        };
        if (!repeatWeekly) entry.dateIso = selectedKey;
        await saveEntry(user.uid, entry);
      }
      setEditorOpen(false);
    } catch {
      setFormError("We couldn’t save this schedule item. Please try again.");
    } finally {
      setSaving(false);
    }
  };

  const removeOccurrence = async (entry: ClassEntry) => {
    if (!user || workingEntryId) return;
    setWorkingEntryId(entry.id);
    setActionError("");
    try {
      if (entry.dateIso && !entry.overrideOfId) {
        await deleteEntry(user.uid, entry.id);
      } else {
        const originalId = entry.overrideOfId ?? entry.id;
        await saveEntry(user.uid, {
          ...entry,
          id: `occ_${selectedKey}_${originalId}`,
          day: weekday,
          dateIso: selectedKey,
          overrideOfId: originalId,
          isCancelled: true,
        });
      }
    } catch {
      setActionError("Couldn’t update this day. Please try again.");
    } finally {
      setWorkingEntryId("");
    }
  };

  const restoreOccurrence = async (entry: ClassEntry) => {
    if (!user || !entry.overrideOfId || workingEntryId) return;
    setWorkingEntryId(entry.id);
    setActionError("");
    try {
      await deleteEntry(user.uid, entry.id);
    } catch {
      setActionError("Couldn’t restore the weekly class. Please try again.");
    } finally {
      setWorkingEntryId("");
    }
  };

  if (!authReady || !user || !dateReady) {
    return <div className="loading-state" role="status"><span className="loading-orb" />Loading your day…</div>;
  }

  return (
    <div className="dated-week-page flex flex-col gap-6 py-4">
      <section className="glass-panel dated-week-heading">
        <div className="dated-week-title">
          <div className="eyebrow"><CalendarDays size={13} /> YOUR DAY</div>
          <h1>{selectedDate.toLocaleDateString("en-US", { weekday: "long", month: "long", day: "numeric", year: "numeric" })}</h1>
          <p>See weekly classes and add or adjust items for this date.</p>
        </div>
        <div className="dated-week-actions">
          <label className="date-picker-label" htmlFor="day-date">Jump to date</label>
          <input id="day-date" type="date" value={selectedKey} onChange={(event) => {
            const next = parseDate(event.target.value);
            if (next) chooseDate(next);
          }} />
          <button type="button" className="week-step-button" aria-label="Previous day" onClick={() => shiftDate(-1)}><ArrowLeft size={16} /></button>
          <button type="button" className="week-step-button" aria-label="Next day" onClick={() => shiftDate(1)}><ArrowRight size={16} /></button>
          <button type="button" className="week-today-button" onClick={() => chooseDate(new Date())} disabled={isToday}>Today</button>
          <button type="button" className="week-step-button" title="Sign out" aria-label="Sign out" onClick={() => signOut(auth)}><LogOut size={15} /></button>
        </div>
      </section>

      {attendanceToast && (
        <div className="rounded-xl border border-[#34D399]/35 bg-[#34D399]/10 px-4 py-2.5 text-xs font-bold text-[#34D399]" role="status">
          {attendanceToast}
        </div>
      )}

      <div className="bento-workspace">
        <section className="glass-panel dated-day-panel min-w-0" aria-live="polite">
          <div className="dated-day-header">
            <div>
              <div className="eyebrow"><span className="live-dot" /> TODAY&apos;S AGENDA</div>
              <h2>{selectedDate.toLocaleDateString("en-US", { weekday: "long", month: "long", day: "numeric" })}</h2>
              <p>{selectedEntries.length} scheduled {selectedEntries.length === 1 ? "class" : "classes"} · edits apply to this day only</p>
            </div>
            <button type="button" className="week-add-button" onClick={() => openEditor()}><Plus size={15} /> Add slot</button>
          </div>

          {actionError && <p className="week-form-error" role="alert">{actionError}</p>}
          {selectedEntries.length === 0 ? (
            <div className="dated-week-empty"><CalendarDays size={22} /><p>No classes for this date yet.</p><button type="button" onClick={() => openEditor()}>Add a class or activity</button></div>
          ) : (
            <div className="dated-class-list">
              {selectedEntries.map((entry) => {
                const isOverride = Boolean(entry.overrideOfId);
                const isOneOff = Boolean(entry.dateIso && !entry.overrideOfId);
                const isWorking = workingEntryId === entry.id;
                return (
                  <article className={`dated-class-card ${entry.isCancelled ? "is-cancelled" : ""}`} key={entry.id}>
                    <div className="dated-class-time"><Clock3 size={14} /><span>{formatMinutes(entry.startMin)} – {formatMinutes(entry.endMin)}</span></div>
                    <div className="dated-class-info">
                      <h3>{entry.subject}</h3>
                      <p>{entry.isCancelled ? "This weekly class is hidden on this date" : [entry.room && `Room ${entry.room}`, entry.teacher].filter(Boolean).join(" · ") || "Class on your schedule"}</p>
                      {!entry.isCancelled && <EventProgressBar subject={entry.subject} eventDate={selectedKey} startMin={entry.startMin} endMin={entry.endMin} />}
                    </div>
                    <span className={`occurrence-badge ${entry.isCancelled ? "is-cancelled-badge" : isOverride ? "is-edited" : isOneOff ? "is-oneoff" : ""}`}>{entry.isCancelled ? "Removed for date" : isOverride ? "Date edited" : isOneOff ? "One-time" : "Weekly"}</span>
                    <div className="dated-class-actions">
                      {isOverride && (
                        <button type="button" className="icon-action" aria-label={`Restore weekly ${entry.subject}`} title="Restore weekly class" disabled={Boolean(workingEntryId)} onClick={() => restoreOccurrence(entry)}><RotateCcw size={15} /></button>
                      )}
                      {!entry.isCancelled && <>
                        <button type="button" className="icon-action" aria-label={`Mark ${entry.subject} present`} title="Mark Present" onClick={() => markQuickAttendance(entry.subject, true)}><Check size={15} /></button>
                        <button type="button" className="icon-action" aria-label={`Mark ${entry.subject} missed`} title="Mark Bunked" onClick={() => markQuickAttendance(entry.subject, false)}><X size={15} /></button>
                        <button type="button" className="icon-action" aria-label={`Edit ${entry.subject} on ${selectedKey}`} title="Edit this date" onClick={() => openEditor(entry)}><Pencil size={15} /></button>
                        <button type="button" className="icon-action is-danger" aria-label={`Remove ${entry.subject} from ${selectedKey}`} title="Remove from this date" disabled={Boolean(workingEntryId)} onClick={() => removeOccurrence(entry)}><Trash2 size={15} /></button>
                      </>}
                      {isWorking && <span className="sr-only" role="status">Updating {entry.subject}</span>}
                    </div>
                  </article>
                );
              })}
            </div>
          )}
        </section>

        <aside className="bento-rail" aria-label="Workspace telemetry">
          {/* Focus Timer Bento Card */}
          <section className="glass-panel p-5 space-y-4">
            <div className="flex items-center justify-between">
              <span className="eyebrow"><Timer size={13} /> FOCUS TIMER</span>
              <span className="font-mono text-2xl font-extrabold text-[#F4F5F7]">
                {String(Math.floor(focusSecLeft / 60)).padStart(2, "0")}:{String(focusSecLeft % 60).padStart(2, "0")}
              </span>
            </div>
            <div className="flex flex-wrap items-center gap-2">
              {[25, 15, 5].map((m) => (
                <button
                  key={m}
                  type="button"
                  onClick={() => { setFocusRunning(false); setFocusMins(m); setFocusSecLeft(m * 60); }}
                  className={`px-3 py-1 rounded-lg text-xs font-bold ${focusMins === m ? "bg-[var(--accent)] text-white" : "bg-[#1B212C] text-[#8E98A8]"}`}
                >
                  {m}m
                </button>
              ))}
              <button
                type="button"
                onClick={() => setFocusRunning((v) => !v)}
                className="ml-auto inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-lg bg-[var(--accent)] text-xs font-bold text-white"
              >
                {focusRunning ? <><Pause size={13} /> Pause</> : <><Play size={13} /> Start</>}
              </button>
              <button
                type="button"
                aria-label="Reset focus timer"
                onClick={() => { setFocusRunning(false); setFocusSecLeft(focusMins * 60); }}
                className="p-1.5 rounded-lg bg-[#1B212C] text-[#8E98A8] hover:text-white"
              >
                <RotateCcw size={13} />
              </button>
            </div>
          </section>

          {/* Attendance Pulse Bento Card */}
          {(() => {
            const recs = Object.values(attendance);
            const totalAtt = recs.reduce((s, r) => s + r.attended, 0);
            const totalCond = recs.reduce((s, r) => s + r.totalConducted, 0);
            const overall = totalCond === 0 ? 100 : (totalAtt / totalCond) * 100;
            const atRisk = recs.filter((r) => r.totalConducted > 0 && r.percentage < 75).length;
            return (
              <section className="glass-panel p-5 space-y-3">
                <div className="flex items-center justify-between">
                  <span className="eyebrow"><GraduationCap size={13} /> ATTENDANCE PULSE</span>
                  <Link href="/attendance" className="text-xs font-bold text-[var(--accent)] hover:underline">Open →</Link>
                </div>
                <div className="flex items-baseline justify-between">
                  <span className="font-display text-3xl font-bold text-[#F4F5F7]">{overall.toFixed(1)}%</span>
                  <span className="text-xs text-[#8E98A8]">{totalAtt} / {totalCond} classes</span>
                </div>
                <p className="text-xs text-[#8E98A8]">
                  {atRisk > 0 ? `${atRisk} ${atRisk === 1 ? "subject" : "subjects"} below 75%` : "All tracked subjects are on target."}
                </p>
              </section>
            );
          })()}

          {/* Exams & Open Tasks Bento Card */}
          <section className="glass-panel p-5 space-y-3">
            <div className="flex items-center justify-between">
              <span className="eyebrow"><CheckSquare size={13} /> UPCOMING &amp; TASKS</span>
              <Link href="/notes" className="text-xs font-bold text-[var(--accent)] hover:underline">Notes →</Link>
            </div>
            <div className="space-y-2">
              {exams.slice(0, 2).map((ex) => (
                <div key={ex.id} className="flex items-center justify-between rounded-lg bg-[#0B0D11] px-3 py-2 border border-white/5">
                  <div className="min-w-0">
                    <div className="truncate text-xs font-bold text-[#F4F5F7]">{ex.title}</div>
                    <div className="text-[10px] text-[#8E98A8]">{ex.subject}</div>
                  </div>
                  <span className="font-mono text-[10px] text-[#F59E0B]">{ex.dateIso}</span>
                </div>
              ))}
              {notes.filter((n) => !n.isDone).slice(0, 2).map((n) => (
                <div key={n.id} className="flex items-center justify-between rounded-lg bg-[#0B0D11] px-3 py-2 border border-white/5">
                  <span className="truncate text-xs text-[#F4F5F7]">{n.title}</span>
                  <span className="text-[10px] text-[var(--accent)]">{n.subject}</span>
                </div>
              ))}
              {exams.length === 0 && notes.filter((n) => !n.isDone).length === 0 && (
                <p className="text-xs text-[#8E98A8]">No upcoming exams or open tasks.</p>
              )}
            </div>
          </section>
        </aside>
      </div>

      {editorOpen && (
        <div className="week-editor-backdrop" role="presentation" onMouseDown={(event) => {
          if (event.target === event.currentTarget && !saving) setEditorOpen(false);
        }}>
          <section className="week-editor glass-panel" role="dialog" aria-modal="true" aria-labelledby="day-editor-title">
            <div className="week-editor-heading">
              <div><div className="eyebrow"><CalendarDays size={13} /> {selectedKey}</div><h2 id="day-editor-title">{editingEntry ? "Edit this date" : "Add to this day"}</h2></div>
              <button type="button" className="week-close-button" aria-label="Close editor" disabled={saving} onClick={() => setEditorOpen(false)}>×</button>
            </div>
            <p className="week-editor-note">{editingEntry ? "Changes to a weekly class affect this date only." : `Add to ${weekdayName}, ${selectedDate.toLocaleDateString("en-US", { month: "long", day: "numeric" })}.`}</p>
            <form className="week-editor-form" onSubmit={saveClass}>
              <label>Class or activity<input autoFocus required maxLength={100} value={subject} onChange={(event) => setSubject(event.target.value)} placeholder="e.g. Data Structures" /></label>
              <label>Room / location<input maxLength={100} value={room} onChange={(event) => setRoom(event.target.value)} placeholder="Optional" /></label>
              <label>Instructor<input maxLength={100} value={teacher} onChange={(event) => setTeacher(event.target.value)} placeholder="Optional" /></label>
              <div className="week-time-fields">
                <label>Starts<input type="time" required value={timeValue(startMin)} onChange={(event) => setStartMin(timeMinutes(event.target.value))} /></label>
                <label>Ends<input type="time" required value={timeValue(endMin)} onChange={(event) => setEndMin(timeMinutes(event.target.value))} /></label>
              </div>
              {!editingEntry && (
                <div className="week-repeat-option">
                  <input id="day-repeat-weekly" type="checkbox" checked={repeatWeekly} onChange={(event) => setRepeatWeekly(event.target.checked)} />
                  <label htmlFor="day-repeat-weekly">Repeat weekly on {weekdayName}</label>
                </div>
              )}
              {formError && <p className="week-form-error" role="alert">{formError}</p>}
              {endMin <= startMin && <p className="week-form-error" role="alert">End time must be later than the start time.</p>}
              <div className="week-editor-actions"><button type="button" className="week-cancel-button" disabled={saving} onClick={() => setEditorOpen(false)}>Cancel</button><button type="submit" className="week-save-button" disabled={saving || endMin <= startMin}>{saving ? "Saving…" : repeatWeekly && !editingEntry ? "Save weekly class" : editingEntry ? "Save date" : "Save for this day"}</button></div>
            </form>
          </section>
        </div>
      )}
    </div>
  );
}
