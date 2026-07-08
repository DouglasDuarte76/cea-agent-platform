import "./ConfidenceBar.css";

interface Props {
  passRate: number;   // 0..1
  threshold?: number; // 0..1, default 0.85 — meta de qualidade para ir a produção
}

export function ConfidenceBar({ passRate, threshold = 0.85 }: Props) {
  const pct = Math.round(passRate * 100);
  const color =
    passRate >= threshold ? "var(--accent-pass)" : passRate >= 0.5 ? "var(--accent-pending)" : "var(--accent-fail)";

  return (
    <div className="confidence-bar">
      <div className="confidence-bar__track">
        <div className="confidence-bar__fill" style={{ width: `${pct}%`, background: color }} />
        <div className="confidence-bar__threshold" style={{ left: `${threshold * 100}%` }} />
      </div>
      <span className="confidence-bar__label" style={{ color }}>
        {pct}%
      </span>
    </div>
  );
}
