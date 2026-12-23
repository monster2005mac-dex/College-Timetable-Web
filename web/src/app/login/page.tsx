"use client";

import { useEffect, useState } from "react";
import {
  signInWithPopup,
  signInWithEmailAndPassword,
  createUserWithEmailAndPassword,
} from "firebase/auth";
import { auth, googleProvider } from "@/lib/firebase";
import { useRouter } from "next/navigation";
import {
  checkDeviceBiometricAvailable,
  authenticateWithDeviceBiometrics,
} from "@/lib/webauthn";

export default function LoginPage() {
  const router = useRouter();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [isSignUp, setIsSignUp] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [hasBiometrics, setHasBiometrics] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    checkDeviceBiometricAvailable().then(setHasBiometrics);
  }, []);

  const handleGoogleSignIn = async () => {
    try {
      setError(null);
      setSubmitting(true);
      await signInWithPopup(auth, googleProvider);
      router.push("/dashboard");
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : "Failed to sign in with Google";
      setError(msg);
    } finally {
      setSubmitting(false);
    }
  };

  const handleDeviceBiometricAuth = async () => {
    try {
      setError(null);
      setSubmitting(true);
      const success = await authenticateWithDeviceBiometrics(email);
      if (success) {
        router.push("/dashboard");
      }
    } catch (err: unknown) {
      const msg =
        err instanceof Error ? err.message : "Device biometric authentication failed";
      setError(msg);
    } finally {
      setSubmitting(false);
    }
  };

  const handleEmailAuth = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSubmitting(true);
    try {
      if (isSignUp) {
        await createUserWithEmailAndPassword(auth, email, password);
      } else {
        await signInWithEmailAndPassword(auth, email, password);
      }
      router.push("/dashboard");
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : "Authentication failed";
      setError(msg);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="flex items-center justify-center min-h-[72vh]">
      <div className="hud-panel-active p-6 sm:p-8 w-full max-w-md space-y-6">
        <div className="space-y-2 border-b border-white/10 pb-4">
          <div className="font-mono-tech text-[11px] text-[#00F5D4] tracking-wider">
            AUTH.TERMINAL // CLOUD SYNC
          </div>
          <h2 className="text-2xl font-bold text-white">
            {isSignUp ? "Initialize Account" : "Connect Session"}
          </h2>
          <p className="text-xs text-white/60">
            Authenticate to sync timetable, attendance, and exams across Web &amp; Android.
          </p>
        </div>

        {error && (
          <div className="p-3 bg-[#FF2A5F]/15 border border-[#FF2A5F]/50 rounded-lg font-mono-tech text-xs text-[#FF8BA7]">
            ERR // {error}
          </div>
        )}

        <div className="space-y-2.5">
          <button
            onClick={handleGoogleSignIn}
            disabled={submitting}
            className="w-full py-3 px-4 rounded-lg bg-white text-[#05070B] font-bold text-xs tracking-wide hover:bg-[#00F5D4] transition-colors disabled:opacity-60"
          >
            CONTINUE WITH GOOGLE
          </button>

          {hasBiometrics && (
            <button
              onClick={handleDeviceBiometricAuth}
              disabled={submitting}
              className="w-full py-3 px-4 hud-btn-ghost font-mono-tech text-xs disabled:opacity-60"
            >
              PASSKEY / DEVICE BIOMETRICS
            </button>
          )}
        </div>

        <div className="relative flex items-center justify-center">
          <div className="border-t border-white/10 w-full" />
          <span className="bg-[#080B13] px-3 font-mono-tech text-[10px] text-white/40 absolute">
            OR CREDENTIALS
          </span>
        </div>

        <form onSubmit={handleEmailAuth} className="space-y-4">
          <div>
            <label className="block font-mono-tech text-[11px] text-white/70 mb-1.5">
              EMAIL ADDRESS
            </label>
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
              className="w-full px-3.5 py-2.5 rounded-lg bg-black/40 border border-white/15 text-white placeholder-white/30 text-sm focus:outline-none focus:border-[#00F5D4]"
              placeholder="student@university.edu"
            />
          </div>

          <div>
            <label className="block font-mono-tech text-[11px] text-white/70 mb-1.5">
              PASSWORD
            </label>
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
              className="w-full px-3.5 py-2.5 rounded-lg bg-black/40 border border-white/15 text-white placeholder-white/30 text-sm focus:outline-none focus:border-[#00F5D4]"
              placeholder="••••••••"
            />
          </div>

          <button
            type="submit"
            disabled={submitting}
            className="w-full py-3 hud-btn-primary font-mono-tech text-xs tracking-wider disabled:opacity-60"
          >
            {isSignUp ? "CREATE ACCOUNT" : "AUTHENTICATE"}
          </button>
        </form>

        <div className="text-center pt-1">
          <button
            onClick={() => setIsSignUp(!isSignUp)}
            className="font-mono-tech text-xs text-[#00F5D4] hover:underline"
          >
            {isSignUp
              ? "EXISTING USER? SIGN IN"
              : "NEW USER? INITIALIZE ACCOUNT"}
          </button>
        </div>
      </div>
    </div>
  );
}
