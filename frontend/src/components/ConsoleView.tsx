import { useEffect, useState } from "react";
import { evalApi } from "../api/client";
import type { CostSummary, EvalRunResult } from "../types/domain";
import { ConfidenceBar } from "./ConfidenceBar";
import "./ConsoleView.css";

export function ConsoleView() {
  const [token, setToken] = useState<string | null>(null);
  const [username, setUsername] = useState("ops");
  const [password, setPassword] = useState("");
  const [loginError, setLoginError] = useState<string | null>(null);

  const [runs, setRuns] = useState<EvalRunResult[]>([]);
  const [cost, setCost] = useState<CostSummary[]>([]);
  const [expandedRunId, setExpandedRunId] = useState<string | null>(null);
  const [newPromptVersion, setNewPromptVersion] = useState("v1-baseline");
  const [running, setRunning] = useState(false);

  async function loadData(authToken: string) {
    const [runsData, costData] = await Promise.all([
      evalApi.listRuns(authToken),
      evalApi.costSummary(authToken)
    ]);
    setRuns(runsData);
    setCost(costData);
  }

  useEffect(() => {
    if (token) loadData(token).catch(() => {});
  }, [token]);

  async function handleLogin(e: React.FormEvent) {
    e.preventDefault();
    setLoginError(null);
    try {
      const { token: t } = await evalApi.login(username, password);
      setToken(t);
    } catch (e) {
      setLoginError(e instanceof Error ? e.message : "Falha no login");
    }
  }

  async function handleRunGoldenSet() {
    if (!token) return;
    setRunning(true);
    try {
      await evalApi.triggerRun(token, newPromptVersion);
      await loadData(token);
    } finally {
      setRunning(false);
    }
  }

  if (!token) {
    return (
      <form className="login-box" onSubmit={handleLogin}>
        <h2>Console de operação</h2>
        <p>login restrito ao time responsável pelos agentes</p>
        <label>
          usuário
          <input value={username} onChange={(e) => setUsername(e.target.value)} />
        </label>
        <label>
          senha
          <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} />
        </label>
        {loginError && <p style={{ color: "var(--accent-fail)", fontSize: 11.5 }}>{loginError}</p>}
        <button type="submit">entrar</button>
      </form>
    );
  }

  return (
    <div className="console-grid">
      <section className="panel">
        <div className="panel__header">
          <h3 className="panel__title">Golden set — runs de avaliação</h3>
          <div className="new-run-row">
            <input
              value={newPromptVersion}
              onChange={(e) => setNewPromptVersion(e.target.value)}
              placeholder="versão do prompt"
            />
            <button className="new-session-btn" disabled={running} onClick={handleRunGoldenSet}>
              {running ? "rodando..." : "executar"}
            </button>
          </div>
        </div>

        {runs.length === 0 && <p style={{ color: "var(--ink-soft)", fontSize: 12 }}>nenhum run ainda.</p>}

        {runs.map((run) => (
          <div key={run.id}>
            <div
              className="run-row"
              onClick={() => setExpandedRunId(expandedRunId === run.id ? null : run.id)}
              style={{ cursor: "pointer" }}
            >
              <span className="run-row__version">{run.promptVersion}</span>
              <ConfidenceBar passRate={run.passRate} />
              <span className="run-row__meta">
                {run.passedCases}/{run.totalCases} casos
              </span>
            </div>
            {expandedRunId === run.id &&
              run.results.map((c) => (
                <div className="case-row" key={c.caseId}>
                  <span className={`case-row__tick case-row__tick--${c.passed ? "pass" : "fail"}`}>
                    {c.passed ? "✓" : "✗"}
                  </span>
                  <div>
                    <div>{c.input}</div>
                    <div className="case-row__rationale">{c.rationale}</div>
                  </div>
                  <div className="run-row__meta">tool: {c.actualToolCall ?? "—"}</div>
                </div>
              ))}
          </div>
        ))}
      </section>

      <section className="panel">
        <div className="panel__header">
          <h3 className="panel__title">FinOps — custo de inferência (por modelo/dia)</h3>
        </div>
        {cost.length === 0 ? (
          <p style={{ color: "var(--ink-soft)", fontSize: 12 }}>sem dados de uso ainda.</p>
        ) : (
          <table className="cost-table">
            <thead>
              <tr>
                <th>data</th>
                <th>modelo</th>
                <th>turnos</th>
                <th>tokens prompt</th>
                <th>tokens resposta</th>
                <th>custo estimado (USD)</th>
              </tr>
            </thead>
            <tbody>
              {cost.map((c) => (
                <tr key={c.date + c.modelName}>
                  <td>{c.date}</td>
                  <td>{c.modelName}</td>
                  <td>{c.conversationTurns}</td>
                  <td>{c.promptTokens}</td>
                  <td>{c.completionTokens}</td>
                  <td>${c.estimatedCostUsd.toFixed(4)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>
    </div>
  );
}
