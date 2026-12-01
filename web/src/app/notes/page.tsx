"use client";

import { FormEvent, useEffect, useMemo, useState } from "react";
import { onAuthStateChanged, User } from "firebase/auth";
import { useRouter } from "next/navigation";
import { Check, CheckSquare, Plus, Trash2 } from "lucide-react";
import { auth } from "@/lib/firebase";
import {
  ClassEntry,
  deleteNoteEntry,
  NoteEntry,
  saveNoteEntry,
  subscribeEntries,
  subscribeNotes,
} from "@/lib/firestore";

export default function NotesPage() {
  const router = useRouter();
  const [user, setUser] = useState<User | null>(null);
  const [notes, setNotes] = useState<NoteEntry[]>([]);
  const [entries, setEntries] = useState<ClassEntry[]>([]);
  const [title, setTitle] = useState("");
  const [content, setContent] = useState("");
  const [subject, setSubject] = useState("General");
  const [filterSubject, setFilterSubject] = useState("All");

  useEffect(() => {
    const unsubscribe = onAuthStateChanged(auth, (currentUser) => {
      setUser(currentUser);
      if (!currentUser) router.push("/login");
    });
    return () => unsubscribe();
  }, [router]);

  useEffect(() => {
    if (!user) return;
    const unSubNotes = subscribeNotes(user.uid, setNotes);
    const unSubEntries = subscribeEntries(user.uid, setEntries);
    return () => {
      unSubNotes();
      unSubEntries();
    };
  }, [user]);

  const subjects = useMemo(() => {
    const set = new Set<string>(["General"]);
    entries.forEach((e) => {
      if (e.subject) set.add(e.subject);
    });
    notes.forEach((n) => {
      if (n.subject) set.add(n.subject);
    });
    return Array.from(set);
  }, [entries, notes]);

  const visibleNotes = useMemo(
    () => (filterSubject === "All" ? notes : notes.filter((n) => n.subject === filterSubject)),
    [notes, filterSubject]
  );

  const handleAdd = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    if (!user || !title.trim()) return;
    const id = typeof crypto !== "undefined" && crypto.randomUUID ? crypto.randomUUID() : `${Date.now()}`;
    await saveNoteEntry(user.uid, {
      id,
      subject: subject || "General",
      title: title.trim(),
      content: content.trim(),
      isDone: false,
      updatedAt: Date.now(),
    });
    setTitle("");
    setContent("");
  };

  return (
    <div className="space-y-6 py-4 max-w-4xl mx-auto">
      <section className="glass-panel p-6 flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <div className="eyebrow"><CheckSquare size={13} /> SOLARIS NOTES</div>
          <h1 className="text-2xl font-extrabold text-white mt-1">Tasks &amp; study notes</h1>
          <p className="text-xs text-white/70">Keep homework, lab links, and exam prep synced across Web &amp; Android.</p>
        </div>
        <div className="flex flex-wrap gap-2">
          {["All", ...subjects].map((sub) => (
            <button
              key={sub}
              type="button"
              onClick={() => setFilterSubject(sub)}
              className={`px-3 py-1.5 rounded-full text-xs font-bold transition-colors ${
                filterSubject === sub ? "bg-[var(--accent)] text-[#FFFDF9]" : "glass-panel text-white/75 hover:text-white"
              }`}
            >
              {sub}
            </button>
          ))}
        </div>
      </section>

      <form onSubmit={handleAdd} className="glass-panel p-6 space-y-4">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
          <input
            type="text"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder="Task or note title…"
            className="md:col-span-2 rounded-xl border border-white/15 bg-black/30 px-4 py-2.5 text-sm text-white outline-none focus:border-[var(--accent)]"
          />
          <select
            value={subject}
            onChange={(e) => setSubject(e.target.value)}
            className="rounded-xl border border-white/15 bg-[#101517] px-3 py-2.5 text-sm text-white outline-none focus:border-[var(--accent)]"
          >
            {subjects.map((sub) => (
              <option key={sub} value={sub}>{sub}</option>
            ))}
          </select>
        </div>
        <div className="flex flex-col md:flex-row gap-3">
          <input
            type="text"
            value={content}
            onChange={(e) => setContent(e.target.value)}
            placeholder="Details, chapter, or link (optional)…"
            className="flex-1 rounded-xl border border-white/15 bg-black/30 px-4 py-2.5 text-sm text-white outline-none focus:border-[var(--accent)]"
          />
          <button
            type="submit"
            disabled={!title.trim()}
            className="button-primary px-6 disabled:opacity-50"
          >
            <Plus size={15} /> Add note
          </button>
        </div>
      </form>

      <div className="space-y-3">
        {visibleNotes.length === 0 ? (
          <div className="glass-panel p-10 text-center text-sm text-white/60">
            No notes yet. Add a task or study reminder above.
          </div>
        ) : (
          visibleNotes.map((note) => (
            <div
              key={note.id}
              className="glass-panel p-4 flex items-center justify-between gap-4"
            >
              <div className="flex items-center gap-3 min-w-0">
                <button
                  type="button"
                  aria-label={note.isDone ? `Mark ${note.title} incomplete` : `Mark ${note.title} done`}
                  onClick={() => user && saveNoteEntry(user.uid, { ...note, isDone: !note.isDone, updatedAt: Date.now() })}
                  className={`w-6 h-6 rounded-full border flex items-center justify-center shrink-0 transition-colors ${
                    note.isDone ? "bg-[var(--accent)] border-[var(--accent)] text-[#FFFDF9]" : "border-white/30 text-transparent hover:border-[var(--accent)]"
                  }`}
                >
                  <Check size={14} />
                </button>
                <div className="min-w-0">
                  <p className={`text-sm font-bold truncate ${note.isDone ? "line-through text-white/45" : "text-white"}`}>
                    {note.title}
                  </p>
                  <p className="text-xs text-white/60 truncate">
                    {[note.subject, note.content].filter(Boolean).join(" · ")}
                  </p>
                </div>
              </div>
              <button
                type="button"
                aria-label={`Delete ${note.title}`}
                onClick={() => user && deleteNoteEntry(user.uid, note.id)}
                className="p-2 rounded-full text-[#B43C32]/80 hover:bg-red-500/15 hover:text-[#B43C32]"
              >
                <Trash2 size={15} />
              </button>
            </div>
          ))
        )}
      </div>
    </div>
  );
}
