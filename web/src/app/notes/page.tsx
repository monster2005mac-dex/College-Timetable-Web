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
    <div className="space-y-6 max-w-4xl mx-auto">
      <section className="hud-panel-active p-6 flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div className="space-y-1">
          <div className="inline-flex items-center gap-1.5 font-mono-tech text-[11px] text-[#00F5D4] tracking-wider">
            <CheckSquare size={13} />
            NOTES.MODULE // TASK LOG
          </div>
          <h1 className="text-2xl sm:text-3xl font-bold text-white">
            Tasks &amp; Study Notes
          </h1>
          <p className="text-xs text-white/60">
            Synced homework, lab links, and exam prep across Web &amp; Android.
          </p>
        </div>

        <div className="flex flex-wrap gap-1.5">
          {["All", ...subjects].map((sub) => (
            <button
              key={sub}
              type="button"
              onClick={() => setFilterSubject(sub)}
              className={`px-3 py-1.5 rounded-md font-mono-tech text-[11px] font-bold border transition-all ${
                filterSubject === sub
                  ? "bg-[#00F5D4] text-[#05070B] border-[#00F5D4]"
                  : "bg-black/40 text-white/70 border-white/15 hover:border-[#00F5D4]/50"
              }`}
            >
              {sub}
            </button>
          ))}
        </div>
      </section>

      <form onSubmit={handleAdd} className="hud-panel p-5 space-y-3.5">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
          <input
            type="text"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder="Task or note title..."
            className="md:col-span-2 rounded-lg border border-white/15 bg-black/50 px-3.5 py-2.5 text-sm text-white placeholder-white/35 outline-none focus:border-[#00F5D4]"
          />
          <select
            value={subject}
            onChange={(e) => setSubject(e.target.value)}
            className="rounded-lg border border-white/15 bg-black/50 px-3 py-2.5 font-mono-tech text-xs text-white outline-none focus:border-[#00F5D4]"
          >
            {subjects.map((sub) => (
              <option key={sub} value={sub}>
                {sub}
              </option>
            ))}
          </select>
        </div>

        <div className="flex flex-col md:flex-row gap-3">
          <input
            type="text"
            value={content}
            onChange={(e) => setContent(e.target.value)}
            placeholder="Details, chapter, or link (optional)..."
            className="flex-1 rounded-lg border border-white/15 bg-black/50 px-3.5 py-2.5 text-sm text-white placeholder-white/35 outline-none focus:border-[#00F5D4]"
          />
          <button
            type="submit"
            disabled={!title.trim()}
            className="px-5 py-2.5 hud-btn-primary font-mono-tech text-xs tracking-wider inline-flex items-center justify-center gap-1.5 disabled:opacity-40"
          >
            <Plus size={14} /> ADD NOTE
          </button>
        </div>
      </form>

      <div className="space-y-3">
        {visibleNotes.length === 0 ? (
          <div className="hud-panel p-10 text-center font-mono-tech text-xs text-white/50">
            NO NOTES LOGGED IN THIS FILTER.
          </div>
        ) : (
          visibleNotes.map((note) => (
            <div
              key={note.id}
              className={`hud-panel p-4 flex items-center justify-between gap-4 border-l-4 ${
                note.isDone ? "border-l-white/20 opacity-65" : "border-l-[#00F5D4]"
              }`}
            >
              <div className="flex items-center gap-3 min-w-0">
                <button
                  type="button"
                  aria-label={
                    note.isDone ? `Mark ${note.title} incomplete` : `Mark ${note.title} done`
                  }
                  onClick={() =>
                    user &&
                    saveNoteEntry(user.uid, {
                      ...note,
                      isDone: !note.isDone,
                      updatedAt: Date.now(),
                    })
                  }
                  className={`w-6 h-6 rounded-md border flex items-center justify-center shrink-0 transition-colors ${
                    note.isDone
                      ? "bg-[#A3FF12] border-[#A3FF12] text-[#05070B]"
                      : "border-white/30 text-transparent hover:border-[#00F5D4]"
                  }`}
                >
                  <Check size={14} />
                </button>
                <div className="min-w-0">
                  <p
                    className={`text-sm font-bold truncate ${
                      note.isDone ? "line-through text-white/45" : "text-white"
                    }`}
                  >
                    {note.title}
                  </p>
                  <p className="font-mono-tech text-[11px] text-white/55 truncate">
                    {[note.subject, note.content].filter(Boolean).join(" • ")}
                  </p>
                </div>
              </div>

              <button
                type="button"
                aria-label={`Delete ${note.title}`}
                onClick={() => user && deleteNoteEntry(user.uid, note.id)}
                className="p-2 rounded-md text-[#FF2A5F]/80 hover:bg-[#FF2A5F]/15 hover:text-[#FF2A5F] transition-colors"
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
