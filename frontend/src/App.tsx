import { useState } from "react";
import { ChatView } from "./components/ChatView";
import { ConsoleView } from "./components/ConsoleView";
import "./App.css";

type Tab = "chat" | "console";

export default function App() {
  const [tab, setTab] = useState<Tab>("chat");

  return (
    <div className="app-shell">
      <header className="app-header">
        <h1 className="app-header__title">
          AgentOps <span>· plataforma de agentes de IA — CEA</span>
        </h1>
        <div style={{ display: "flex", alignItems: "center", gap: 16 }}>
          <span className="status-dot">agent-orchestrator ok</span>
          <nav className="app-tabs">
            <button className={tab === "chat" ? "active" : ""} onClick={() => setTab("chat")}>
              chat
            </button>
            <button className={tab === "console" ? "active" : ""} onClick={() => setTab("console")}>
              console
            </button>
          </nav>
        </div>
      </header>

      {tab === "chat" ? <ChatView /> : <ConsoleView />}
    </div>
  );
}
