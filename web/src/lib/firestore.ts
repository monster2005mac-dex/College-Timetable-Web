import {
  collection,
  doc,
  onSnapshot,
  setDoc,
  deleteDoc,
} from "firebase/firestore";
import { db } from "./firebase";

export interface ClassEntry {
  id: string;
  subject: string;
  room: string;
  teacher: string;
  day: number;
  startMin: number;
  endMin: number;
  colorIndex: number;
}

export interface AttendanceRecord {
  subject: string;
  attended: number;
  missed: number;
  totalConducted: number;
  percentage: number;
}

export interface ExamEntry {
  id: string;
  title: string;
  subject: string;
  dateIso: string;
  priority: string;
}

// Real-time Class Entries listener
export function subscribeEntries(
  userId: string,
  onUpdate: (entries: ClassEntry[]) => void
) {
  const colRef = collection(db, "users", userId, "entries");
  return onSnapshot(colRef, (snapshot) => {
    const list: ClassEntry[] = [];
    snapshot.forEach((d) => {
      list.push(d.data() as ClassEntry);
    });
    onUpdate(list);
  });
}

// Save Class Entry
export async function saveEntry(userId: string, entry: ClassEntry) {
  const docRef = doc(db, "users", userId, "entries", entry.id);
  await setDoc(docRef, entry);
}

// Delete Class Entry
export async function deleteEntry(userId: string, entryId: string) {
  const docRef = doc(db, "users", userId, "entries", entryId);
  await deleteDoc(docRef);
}

// Real-time Attendance listener
export function subscribeAttendance(
  userId: string,
  onUpdate: (records: Record<string, AttendanceRecord>) => void
) {
  const colRef = collection(db, "users", userId, "attendance");
  return onSnapshot(colRef, (snapshot) => {
    const map: Record<string, AttendanceRecord> = {};
    snapshot.forEach((d) => {
      const data = d.data() as AttendanceRecord;
      map[data.subject || d.id] = data;
    });
    onUpdate(map);
  });
}

// Save Attendance Record (sanitize '/' so Firestore doc path stays valid)
export async function saveAttendanceRecord(
  userId: string,
  record: AttendanceRecord
) {
  const safeId = record.subject.replace(/\//g, "_");
  const docRef = doc(db, "users", userId, "attendance", safeId);
  await setDoc(docRef, record);
}

// Real-time Exams listener
export function subscribeExams(
  userId: string,
  onUpdate: (exams: ExamEntry[]) => void
) {
  const colRef = collection(db, "users", userId, "exams");
  return onSnapshot(colRef, (snapshot) => {
    const list: ExamEntry[] = [];
    snapshot.forEach((d) => {
      list.push(d.data() as ExamEntry);
    });
    onUpdate(list);
  });
}

// Save Exam Entry
export async function saveExamEntry(userId: string, exam: ExamEntry) {
  const docRef = doc(db, "users", userId, "exams", exam.id);
  await setDoc(docRef, exam);
}

// Delete Exam Entry
export async function deleteExamEntry(userId: string, examId: string) {
  const docRef = doc(db, "users", userId, "exams", examId);
  await deleteDoc(docRef);
}
