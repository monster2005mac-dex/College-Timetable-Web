"use client";

import { useEffect, useRef, useState } from "react";
import { useRouter } from "next/navigation";
import { Fingerprint, LockKeyhole } from "lucide-react";
import { onAuthStateChanged, signOut, User } from "firebase/auth";
import { auth } from "@/lib/firebase";
import { authenticateWithDeviceBiometrics, isDeviceBiometricEnabled, removeDeviceBiometrics } from "@/lib/webauthn";

type GateState = "loading" | "open" | "locked";

export default function BiometricGate({ children }: { children: React.ReactNode }) {
  const router = useRouter();
  const [gateState, setGateState] = useState<GateState>("loading");
  const [lockedUser, setLockedUser] = useState<User | null>(null);
  const [isUnlocking, setIsUnlocking] = useState(false);
  const [error, setError] = useState("");
  const authCheckId = useRef(0);

  useEffect(() => {
    return onAuthStateChanged(auth, (user) => {
      const checkId = ++authCheckId.current;
      setError("");
      setIsUnlocking(false);
      setGateState("loading");
      setLockedUser(user);

      if (!user) {
        setGateState("open");
        return;
      }

      isDeviceBiometricEnabled(user.uid)
        .then((enabled) => {
          if (authCheckId.current === checkId) setGateState(enabled ? "locked" : "open");
        })
        .catch(() => {
          if (authCheckId.current === checkId) setGateState("open");
        });
    });
  }, []);

  const unlock = async () => {
    if (!lockedUser || isUnlocking) return;
    const checkId = authCheckId.current;
    setIsUnlocking(true);
    setError("");
    try {
      await authenticateWithDeviceBiometrics(lockedUser.uid);
      if (checkId !== authCheckId.current || auth.currentUser?.uid !== lockedUser.uid) return;
      setGateState("open");
    } catch (unlockError) {
      if (checkId !== authCheckId.current || auth.currentUser?.uid !== lockedUser.uid) return;
      setError(
        unlockError instanceof Error && unlockError.name === "NotAllowedError"
          ? "The biometric prompt was canceled or timed out. Try again."
          : unlockError instanceof Error
            ? unlockError.message
            : "Biometric verification failed. Try again.",
      );
    } finally {
      if (checkId === authCheckId.current) setIsUnlocking(false);
    }
  };

  const forgetDeviceAndSignOut = async () => {
    if (!lockedUser || isUnlocking) return;
    const checkId = authCheckId.current;
    setIsUnlocking(true);
    setError("");
    try {
      await removeDeviceBiometrics(lockedUser.uid);
      if (checkId !== authCheckId.current || auth.currentUser?.uid !== lockedUser.uid) return;
      await signOut(auth);
      router.replace("/login");
    } catch {
      if (checkId === authCheckId.current) setError("Could not remove the biometric lock. Please try again.");
    } finally {
      if (checkId === authCheckId.current) setIsUnlocking(false);
    }
  };

  if (gateState === "loading") {
    return (
      <main className="flex min-h-screen items-center justify-center bg-[#090c0e] px-6 text-sm text-white/70" aria-live="polite">
        Checking your session…
      </main>
    );
  }

  if (gateState === "locked") {
    return (
      <main className="flex min-h-screen items-center justify-center bg-[#090c0e] px-5 py-10">
        <section className="glass-panel w-full max-w-md space-y-6 p-8 text-center" aria-labelledby="biometric-lock-title">
          <div className="mx-auto flex h-14 w-14 items-center justify-center rounded-2xl border border-[var(--accent)]/25 bg-[var(--accent)]/10 text-[var(--accent)]">
            <LockKeyhole size={25} aria-hidden="true" />
          </div>
          <div className="space-y-2">
            <h1 id="biometric-lock-title" className="text-2xl font-bold text-white">Welcome back</h1>
            <p className="text-sm text-white/65">Unlock this device&apos;s passkey with your fingerprint, face, or screen lock.</p>
          </div>
          {error && <p className="rounded-xl border border-[#B43C32]/30 bg-[#B43C32]/10 p-3 text-sm text-[#B43C32]" role="alert">{error}</p>}
          <button
            type="button"
            onClick={unlock}
            disabled={isUnlocking}
            className="flex w-full items-center justify-center gap-2 rounded-xl bg-[var(--accent)] px-5 py-3 font-bold text-[#FFFDF9] transition-colors hover:opacity-90 disabled:cursor-wait disabled:opacity-60"
          >
            <Fingerprint size={19} aria-hidden="true" />
            {isUnlocking ? "Verifying…" : "Continue with device passkey"}
          </button>
          <button
            type="button"
            onClick={forgetDeviceAndSignOut}
            disabled={isUnlocking}
            className="text-xs text-white/55 underline decoration-white/25 underline-offset-4 hover:text-white disabled:opacity-50"
          >
            Can&apos;t use the passkey? Turn off this device&apos;s lock and sign out
          </button>
        </section>
      </main>
    );
  }

  return <>{children}</>;
}
