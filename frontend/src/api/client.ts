import type { ChatResponse, CostSummary, EvalRunResult } from "../types/domain";

async function handle<T>(res: Response): Promise<T> {
  if (!res.ok) {
    let message = `Erro HTTP ${res.status}`;
    try {
      const body = await res.json();
      if (body?.error) message = body.error;
    } catch {
      /* corpo sem JSON */
    }
    throw new Error(message);
  }
  return res.json() as Promise<T>;
}

export const agentApi = {
  chat(sessionId: string, customerDocument: string, message: string): Promise<ChatResponse> {
    return fetch("/api/v1/agent/chat", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ sessionId, customerDocument, message })
    }).then(handle<ChatResponse>);
  }
};

export const evalApi = {
  login(username: string, password: string): Promise<{ token: string }> {
    return fetch("/api/v1/auth/login", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ username, password })
    }).then(handle<{ token: string }>);
  },

  listRuns(token: string): Promise<EvalRunResult[]> {
    return fetch("/api/v1/eval/runs", {
      headers: { Authorization: `Bearer ${token}` }
    }).then(handle<EvalRunResult[]>);
  },

  triggerRun(token: string, promptVersion: string): Promise<EvalRunResult> {
    return fetch("/api/v1/eval/runs", {
      method: "POST",
      headers: { "Content-Type": "application/json", Authorization: `Bearer ${token}` },
      body: JSON.stringify({ promptVersion })
    }).then(handle<EvalRunResult>);
  },

  costSummary(token: string): Promise<CostSummary[]> {
    return fetch("/api/v1/cost/summary", {
      headers: { Authorization: `Bearer ${token}` }
    }).then(handle<CostSummary[]>);
  }
};
