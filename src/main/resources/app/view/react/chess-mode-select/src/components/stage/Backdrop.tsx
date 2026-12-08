import { motion } from "motion/react";

export type StagePhase = "idle" | "picked" | "exiting" | "gone";

type BackdropProps = {
  phase: StagePhase;
  origin: { x: number; y: number };
};

export const WAVE_SPEED = 1100;

const RINGS = [0, 0.12, 0.24, 0.36, 0.5];

export function Backdrop({ phase, origin }: BackdropProps) {
  if (phase === "gone") return null;

  const exiting = phase === "exiting";
  if (!exiting) return null;

  return (
    <div aria-hidden className="pointer-events-none absolute inset-0">
      <motion.div
        className="absolute -translate-x-1/2 -translate-y-1/2 rounded-full"
        style={{
          left: origin.x,
          top: origin.y,
          background:
            "radial-gradient(circle, rgba(237,108,0,0.45) 0%, rgba(237,108,0,0.18) 38%, transparent 70%)",
        }}
        initial={{ width: 0, height: 0, opacity: 0.95 }}
        animate={{ width: 520, height: 520, opacity: 0 }}
        transition={{ duration: 0.7, ease: [0.16, 1, 0.3, 1] }}
      />
      {RINGS.map((delay, i) => (
        <motion.div
          key={i}
          className="absolute -translate-x-1/2 -translate-y-1/2 rounded-full"
          style={{
            left: origin.x,
            top: origin.y,
            border: "1px solid rgba(237,108,0,0.55)",
            boxShadow:
              "0 0 0 1px rgba(237,108,0,0.16), 0 0 40px 2px rgba(237,108,0,0.24), inset 0 0 40px 2px rgba(237,108,0,0.10)",
          }}
          initial={{ width: 0, height: 0, opacity: 0.95 }}
          animate={{ width: 3200, height: 3200, opacity: 0 }}
          transition={{ duration: 1.9, delay, ease: [0.16, 0.7, 0.3, 1] }}
        />
      ))}
    </div>
  );
}
