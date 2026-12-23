"use client";

import { FormEvent, useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { onAuthStateChanged, User } from "firebase/auth";
import {
  ArrowLeft,
  CheckCircle2,
  Download,
  ImagePlus,
  Link2,
  UserRound,
} from "lucide-react";
import { auth } from "@/lib/firebase";
import {
  getUserDataExport,
  saveUserProfile,
  subscribeUserProfile,
} from "@/lib/firestore";
import { parseDriveImageLink } from "@/lib/profileImage";

export default function ProfilePage() {
  const router = useRouter();
  const [user, setUser] = useState<User | null>(null);
  const [authReady, setAuthReady] = useState(false);
  const [driveUrl, setDriveUrl] = useState("");
  const [profileName, setProfileName] = useState("");
  const [savedImageUrl, setSavedImageUrl] = useState("");
  const [failedImageUrl, setFailedImageUrl] = useState("");
  const [isSaving, setIsSaving] = useState(false);
  const [isSavingName, setIsSavingName] = useState(false);
  const [isExporting, setIsExporting] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    const unsubscribe = onAuthStateChanged(auth, (currentUser) => {
      setUser(currentUser);
      setProfileName(
        currentUser?.displayName || currentUser?.email?.split("@")[0] || "Student"
      );
      setAuthReady(true);
      if (!currentUser) router.replace("/login");
    });
    return () => unsubscribe();
  }, [router]);

  useEffect(() => {
    if (!user) {
      setDriveUrl("");
      setSavedImageUrl("");
      return;
    }

    return subscribeUserProfile(user.uid, (profile) => {
      setDriveUrl(profile.profileDriveUrl ?? "");
      setProfileName(
        profile.displayName || user.displayName || user.email?.split("@")[0] || "Student"
      );
      setSavedImageUrl(profile.profileImageUrl ?? "");
      setFailedImageUrl("");
    });
  }, [user]);

  const displayName =
    profileName || user?.displayName || user?.email?.split("@")[0] || "Student";
  const avatarInitial = displayName.trim().charAt(0).toUpperCase() || "S";
  const imageUrl =
    savedImageUrl && failedImageUrl !== savedImageUrl
      ? savedImageUrl
      : user?.photoURL && failedImageUrl !== user.photoURL
        ? user.photoURL
        : "";

  const saveProfileName = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    if (!user || isSavingName) return;
    const trimmedName = profileName.trim();
    if (!trimmedName) {
      setError("Enter a name to show on your profile.");
      setMessage("");
      return;
    }

    setIsSavingName(true);
    setError("");
    setMessage("");
    try {
      await saveUserProfile(user.uid, { displayName: trimmedName });
      setProfileName(trimmedName);
      setMessage("Display name saved.");
    } catch {
      setError("We couldn't save your display name. Please try again.");
    } finally {
      setIsSavingName(false);
    }
  };

  const downloadAllData = async () => {
    if (!user || isExporting) return;
    setIsExporting(true);
    setError("");
    setMessage("");
    try {
      const exportData = await getUserDataExport(user.uid);
      const fileData = {
        ...exportData,
        account: { email: user.email, displayName },
      };
      const blob = new Blob([JSON.stringify(fileData, null, 2)], {
        type: "application/json",
      });
      const downloadUrl = URL.createObjectURL(blob);
      const link = document.createElement("a");
      link.href = downloadUrl;
      link.download = `chrono-grid-data-${new Date().toISOString().slice(0, 10)}.json`;
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.setTimeout(() => URL.revokeObjectURL(downloadUrl), 1000);
      setMessage("Your data export is ready.");
    } catch {
      setError("We couldn't export your data. Please try again.");
    } finally {
      setIsExporting(false);
    }
  };

  const saveProfileImage = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    if (!user || isSaving) return;
    setError("");
    setMessage("");

    const trimmedUrl = driveUrl.trim();
    const driveImage = trimmedUrl ? parseDriveImageLink(trimmedUrl) : null;
    if (trimmedUrl && !driveImage) {
      setError("Paste a valid https://drive.google.com file link.");
      return;
    }

    setIsSaving(true);
    try {
      await saveUserProfile(user.uid, {
        profileDriveUrl: driveImage?.shareUrl ?? "",
        profileImageUrl: driveImage?.imageUrl ?? "",
      });
      setMessage(driveImage ? "Profile photo saved." : "Profile photo removed.");
    } catch {
      setError("We couldn't save your profile photo. Please try again.");
    } finally {
      setIsSaving(false);
    }
  };

  if (!authReady || !user) {
    return (
      <div className="flex items-center justify-center min-h-[60vh]">
        <div className="hud-panel-active px-6 py-4 font-mono-tech text-sm text-[#00F5D4] animate-pulse">
          LOADING OPERATOR PROFILE...
        </div>
      </div>
    );
  }

  return (
    <div className="space-y-6 max-w-5xl mx-auto">
      <div className="flex items-center justify-between">
        <Link
          href="/dashboard"
          className="inline-flex items-center gap-1.5 font-mono-tech text-xs text-[#00F5D4] hover:underline"
        >
          <ArrowLeft size={14} /> BACK TO COMMAND DECK
        </Link>
      </div>

      <div className="hud-panel-active p-6 space-y-1">
        <div className="inline-flex items-center gap-1.5 font-mono-tech text-[11px] text-[#00F5D4] tracking-wider">
          <UserRound size={13} /> OPERATOR.PROFILE // IDENTITY
        </div>
        <h1 className="text-2xl sm:text-3xl font-bold text-white">
          Operator Identity &amp; Vault
        </h1>
        <p className="text-xs text-white/60">
          Customize your synced profile and export a full JSON backup of your data.
        </p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        {/* Preview Card */}
        <section className="lg:col-span-5 hud-panel-active p-6 flex flex-col items-center justify-between text-center space-y-5">
          <div className="w-full flex items-center justify-between font-mono-tech text-[10px] text-white/50">
            <span className="inline-flex items-center gap-1.5 text-[#A3FF12]">
              <span className="w-1.5 h-1.5 rounded-full bg-[#A3FF12] animate-pulse" />
              ACCOUNT ACTIVE
            </span>
            <span>ID // 01</span>
          </div>

          <div className="w-28 h-28 rounded-2xl border-2 border-[#00F5D4] bg-[#00F5D4]/10 overflow-hidden flex items-center justify-center shadow-[0_0_24px_rgba(0,245,212,0.25)]">
            {imageUrl ? (
              <img
                src={imageUrl}
                alt={`${displayName}'s profile`}
                referrerPolicy="no-referrer"
                onError={() => setFailedImageUrl(imageUrl)}
                className="w-full h-full object-cover"
              />
            ) : (
              <span className="font-mono-tech text-3xl font-extrabold text-[#00F5D4]">
                {avatarInitial}
              </span>
            )}
          </div>

          <div className="space-y-1">
            <div className="font-mono-tech text-[10px] text-[#00F5D4]">
              CHRONO//GRID OPERATOR
            </div>
            <h2 className="text-xl font-bold text-white">{displayName}</h2>
            <p className="font-mono-tech text-xs text-white/55">{user.email}</p>
          </div>
        </section>

        {/* Forms Card */}
        <section className="lg:col-span-7 hud-panel p-6 space-y-6">
          {message && (
            <div className="p-3 rounded-lg bg-[#A3FF12]/15 border border-[#A3FF12]/40 font-mono-tech text-xs text-[#A3FF12] flex items-center gap-2">
              <CheckCircle2 size={15} /> {message}
            </div>
          )}
          {error && (
            <div className="p-3 rounded-lg bg-[#FF2A5F]/15 border border-[#FF2A5F]/50 font-mono-tech text-xs text-[#FF8BA7]">
              ERR // {error}
            </div>
          )}

          <form onSubmit={saveProfileName} className="space-y-3">
            <label
              htmlFor="profile-display-name"
              className="block font-mono-tech text-[11px] text-white/75"
            >
              DISPLAY NAME
            </label>
            <div className="flex flex-col sm:flex-row gap-3">
              <input
                id="profile-display-name"
                type="text"
                autoComplete="name"
                maxLength={60}
                value={profileName}
                onChange={(event) => {
                  setProfileName(event.target.value);
                  setMessage("");
                  setError("");
                }}
                className="flex-1 px-3.5 py-2.5 rounded-lg bg-black/50 border border-white/15 text-white text-sm focus:outline-none focus:border-[#00F5D4]"
              />
              <button
                type="submit"
                disabled={isSavingName || !profileName.trim()}
                className="px-5 py-2.5 hud-btn-primary font-mono-tech text-xs disabled:opacity-40"
              >
                {isSavingName ? "SAVING..." : "SAVE NAME"}
              </button>
            </div>
          </form>

          <hr className="border-white/10" />

          <form onSubmit={saveProfileImage} className="space-y-3">
            <div className="flex items-center gap-2 font-mono-tech text-[11px] text-[#00F5D4]">
              <ImagePlus size={14} /> PROFILE PHOTO (GOOGLE DRIVE LINK)
            </div>
            <input
              id="drive-photo-url"
              type="url"
              inputMode="url"
              autoComplete="url"
              maxLength={2048}
              placeholder="https://drive.google.com/file/d/..."
              value={driveUrl}
              onChange={(event) => {
                setDriveUrl(event.target.value);
                setMessage("");
                setError("");
              }}
              className="w-full px-3.5 py-2.5 rounded-lg bg-black/50 border border-white/15 text-white text-sm placeholder-white/30 focus:outline-none focus:border-[#00F5D4]"
            />
            <p className="text-[11px] text-white/50 flex items-start gap-1.5">
              <Link2 size={12} className="shrink-0 mt-0.5 text-[#00F5D4]" />
              Set Google Drive access to &quot;Anyone with the link&quot; and paste the file URL.
            </p>
            <button
              type="submit"
              disabled={isSaving}
              className="px-5 py-2.5 hud-btn-ghost font-mono-tech text-xs disabled:opacity-40"
            >
              {isSaving
                ? "SAVING..."
                : driveUrl.trim()
                  ? "SAVE PROFILE PHOTO"
                  : "REMOVE PROFILE PHOTO"}
            </button>
          </form>
        </section>
      </div>

      {/* Data Export Card */}
      <section className="hud-panel p-6 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <div className="font-mono-tech text-[10px] text-[#00F5D4]">
            VAULT.EXPORT // JSON BACKUP
          </div>
          <h2 className="text-lg font-bold text-white">Download All Operator Data</h2>
          <p className="text-xs text-white/60">
            Export your profile, timetable, attendance, and exam deadlines as JSON.
          </p>
        </div>
        <button
          type="button"
          onClick={downloadAllData}
          disabled={isExporting}
          className="px-5 py-2.5 hud-btn-primary font-mono-tech text-xs inline-flex items-center gap-2 shrink-0 disabled:opacity-40"
        >
          <Download size={14} />
          {isExporting ? "EXPORTING..." : "DOWNLOAD JSON"}
        </button>
      </section>
    </div>
  );
}
