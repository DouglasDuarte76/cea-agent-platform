export interface ChatResponse {
  reply: string;
  toolCalled: string | null;
  guardrailFlags: string[];
  latencyMs: number;
}

export interface EvalCaseResult {
  caseId: string;
  category: string;
  input: string;
  expectedToolCall: string | null;
  actualToolCall: string | null;
  actualReply: string | null;
  passed: boolean;
  score: number;
  rationale: string;
}

export interface EvalRunResult {
  id: string;
  promptVersion: string;
  startedAt: string;
  totalCases: number;
  passedCases: number;
  passRate: number;
  results: EvalCaseResult[];
}

export interface CostSummary {
  date: string;
  modelName: string;
  promptTokens: number;
  completionTokens: number;
  conversationTurns: number;
  guardrailFlagCount: number;
  estimatedCostUsd: number;
}
