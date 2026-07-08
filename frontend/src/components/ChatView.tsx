import { useState } from "react";
import { agentApi } from "../api/client";
import "./ChatView.css";

interface Turn {
  role: "user" | "agent";
  text: string;
  toolCalled?: string | null;
  guardrailFlags?: string[];
  latencyMs?: number;
}

function newSessionId() {
  return "sess-" + Math.random().toString(36).slice(2, 10);
}

export function ChatView() {
  const [sessionId, setSessionId] = useState(newSessionId());
  const [customerDocument, setCustomerDocument] = useState("12345678900");
  const [turns, setTurns] = useState<Turn[]>([]);
  const [message, setMessage] = useState("");
  const [sending, setSending] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function handleSend() {
    if (!message.trim()) return;
    const userTurn: Turn = { role: "user", text: message };
    setTurns((t) => [...t, userTurn]);
    setMessage("");
    setSending(true);
    setError(null);

    try {
      const response = await agentApi.chat(sessionId, customerDocument, userTurn.text);
      setTurns((t) => [
        ...t,
        {
          role: "agent",
          text: response.reply,
          toolCalled: response.toolCalled,
          guardrailFlags: response.guardrailFlags,
          latencyMs: response.latencyMs
        }
      ]);
    } catch (e) {
      setError(e instanceof Error ? e.message : "Falha ao falar com o agente");
    } finally {
      setSending(false);
    }
  }

  return (
    <div className="chat-view">
      <aside className="session-panel">
        <h3>Sessão</h3>
        <label>
          ID da sessão
          <input value={sessionId} readOnly />
        </label>
        <label>
          Documento do cliente
          <input value={customerDocument} onChange={(e) => setCustomerDocument(e.target.value)} />
        </label>
        <button
          className="new-session-btn"
          onClick={() => {
            setSessionId(newSessionId());
            setTurns([]);
          }}
        >
          nova sessão
        </button>
      </aside>

      <section className="chat-panel">
        <div className="chat-log">
          {turns.length === 0 && (
            <p style={{ color: "var(--ink-soft)", fontSize: 12.5 }}>
              experimente: "onde está meu pedido CEA-000124?" ou "quero trocar o CEA-000123"
            </p>
          )}
          {turns.map((t, i) => (
            <div key={i} className={`chat-turn chat-turn--${t.role}`}>
              <div className="chat-turn__bubble">{t.text}</div>
              {t.role === "agent" && (
                <div className="chat-turn__meta">
                  {t.toolCalled && <span className="trace-tag">tool: {t.toolCalled}</span>}
                  {t.guardrailFlags?.map((f) => (
                    <span key={f} className="guardrail-tag">
                      {f}
                    </span>
                  ))}
                  {t.latencyMs !== undefined && <span>{t.latencyMs}ms</span>}
                </div>
              )}
            </div>
          ))}
          {error && <p style={{ color: "var(--accent-fail)", fontSize: 12 }}>{error}</p>}
        </div>
        <div className="chat-input-row">
          <input
            value={message}
            onChange={(e) => setMessage(e.target.value)}
            onKeyDown={(e) => e.key === "Enter" && handleSend()}
            placeholder="Escreva uma mensagem para o agente..."
          />
          <button className="chat-send-btn" disabled={sending} onClick={handleSend}>
            {sending ? "..." : "enviar"}
          </button>
        </div>
      </section>
    </div>
  );
}
