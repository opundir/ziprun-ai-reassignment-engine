import {
  AlertTriangle,
  Check,
  CircleDot,
  Clock3,
  RefreshCw,
  Route,
  ShieldCheck,
  Truck,
  X
} from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';

const jsonHeaders = { 'Content-Type': 'application/json' };

function App() {
  const [agents, setAgents] = useState([]);
  const [orders, setOrders] = useState([]);
  const [suggestions, setSuggestions] = useState([]);
  const [health, setHealth] = useState('checking');
  const [busyAction, setBusyAction] = useState('');
  const [events, setEvents] = useState([]);

  const pendingCount = suggestions.length;
  const offlineAgents = useMemo(() => agents.filter((agent) => agent.status === 'OFFLINE'), [agents]);
  const reassignmentOrders = useMemo(
    () => orders.filter((order) => order.status === 'REASSIGNMENT_PENDING'),
    [orders]
  );

  useEffect(() => {
    refreshAll();
    const timer = window.setInterval(refreshAll, 8000);
    return () => window.clearInterval(timer);
  }, []);

  async function request(path, options) {
    const response = await fetch(path, options);
    const contentType = response.headers.get('content-type') || '';
    const payload = contentType.includes('application/json') ? await response.json() : await response.text();

    if (!response.ok) {
      const detail = typeof payload === 'string' ? payload : JSON.stringify(payload);
      throw new Error(detail || `Request failed with ${response.status}`);
    }

    return payload;
  }

  function log(message, kind = 'info') {
    const stamp = new Intl.DateTimeFormat(undefined, {
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit'
    }).format(new Date());
    setEvents((current) => [{ id: crypto.randomUUID(), stamp, message, kind }, ...current].slice(0, 7));
  }

  async function refreshAll() {
    try {
      const healthResult = await request('/actuator/health');
      setHealth(healthResult.status === 'UP' ? 'up' : 'down');
    } catch (error) {
      setHealth('down');
      log(`Health check failed: ${error.message}`, 'error');
      return;
    }

    try {
      const [agentResult, orderResult, suggestionResult] = await Promise.all([
        request('/agents'),
        request('/orders'),
        request('/suggestions?status=PENDING')
      ]);

      setAgents(agentResult);
      setOrders(orderResult);
      setSuggestions(suggestionResult);
    } catch (error) {
      log(`Data refresh failed: ${error.message}`, 'error');
    }
  }

  async function markOffline(agentId) {
    setBusyAction(`offline-${agentId}`);

    try {
      await request(`/agents/${agentId}/status`, {
        method: 'PATCH',
        headers: jsonHeaders,
        body: JSON.stringify({ status: 'OFFLINE' })
      });
      log(`${agentId} marked OFFLINE. Re-planning will run in background.`, 'warning');
      window.setTimeout(refreshAll, 700);
      window.setTimeout(refreshAll, 1700);
    } catch (error) {
      log(`Could not mark ${agentId} offline: ${error.message}`, 'error');
    } finally {
      setBusyAction('');
    }
  }

  async function decideSuggestion(suggestionId, status) {
    setBusyAction(`${status}-${suggestionId}`);

    try {
      const result = await request(`/suggestions/${suggestionId}`, {
        method: 'PATCH',
        headers: jsonHeaders,
        body: JSON.stringify({ status })
      });

      log(
        `${status === 'ACCEPTED' ? 'Accepted' : 'Rejected'} suggestion #${suggestionId} for ${result.order.id}.`,
        status === 'ACCEPTED' ? 'success' : 'info'
      );
      await refreshAll();
    } catch (error) {
      log(`Suggestion update failed: ${error.message}`, 'error');
    } finally {
      setBusyAction('');
    }
  }

  return (
    <main className="shell">
      <header className="topbar">
        <div>
          <p className="eyebrow">ZipRun dispatch ops</p>
          <h1>Reassignment Control</h1>
        </div>
        <div className="topbar-actions">
          <span className={`health-pill ${health}`}>
            <CircleDot size={16} aria-hidden="true" />
            {health === 'up' ? 'Backend online' : health === 'checking' ? 'Checking' : 'Backend offline'}
          </span>
          <button type="button" className="icon-button" onClick={refreshAll} title="Refresh dashboard">
            <RefreshCw size={18} aria-hidden="true" />
          </button>
        </div>
      </header>

      <section className="metric-strip" aria-label="Dispatch summary">
        <Metric icon={Truck} label="Agents" value={agents.length} />
        <Metric icon={AlertTriangle} label="Offline" value={offlineAgents.length} tone="danger" />
        <Metric icon={Clock3} label="Pending" value={pendingCount} tone="warning" />
        <Metric icon={Route} label="Re-plan orders" value={reassignmentOrders.length} />
      </section>

      <section className="workspace">
        <section className="panel agents-panel">
          <div className="section-heading">
            <h2>Agents</h2>
            <span>{agents.length} total</span>
          </div>

          <div className="agent-list">
            {agents.map((agent) => (
              <article className="agent-row" key={agent.id}>
                <div className={`status-dot ${agent.status.toLowerCase()}`} />
                <div className="agent-main">
                  <strong>{agent.name}</strong>
                  <span>
                    {agent.id} · {agent.currentZone || 'No zone'} · {agent.activeOrderCount}/{agent.capacity} active
                  </span>
                </div>
                <span className={`status-chip ${agent.status.toLowerCase()}`}>{agent.status}</span>
                <button
                  type="button"
                  className="small-button danger"
                  disabled={agent.status === 'OFFLINE' || busyAction === `offline-${agent.id}`}
                  onClick={() => markOffline(agent.id)}
                >
                  <AlertTriangle size={15} aria-hidden="true" />
                  Offline
                </button>
              </article>
            ))}
          </div>
        </section>

        <section className="panel suggestions-panel">
          <div className="section-heading">
            <h2>Pending Suggestions</h2>
            <span>{pendingCount} open</span>
          </div>

          <div className="suggestion-list">
            {suggestions.length === 0 ? (
              <div className="empty-state">
                <ShieldCheck size={22} aria-hidden="true" />
                <span>No pending reassignment suggestions.</span>
              </div>
            ) : (
              suggestions.map((suggestion) => (
                <article className="suggestion-card" key={suggestion.id}>
                  <div className="suggestion-title">
                    <div>
                      <span className="muted">Order</span>
                      <strong>{suggestion.order.id}</strong>
                    </div>
                    <span className={`reason-badge ${suggestion.triggerReason.toLowerCase()}`}>
                      {suggestion.triggerReason === 'AGENT_OFFLINE' ? 'AGENT OFFLINE RE-PLAN' : 'INITIAL SUGGESTION'}
                    </span>
                  </div>

                  <div className="route-line">
                    <div>
                      <span>Current</span>
                      <strong>{suggestion.order.assignedAgent.name}</strong>
                    </div>
                    <Route size={18} aria-hidden="true" />
                    <div>
                      <span>Recommended</span>
                      <strong>{suggestion.recommendedAgent.name}</strong>
                    </div>
                  </div>

                  <p className="reasoning">{suggestion.reasoning}</p>

                  <div className="suggestion-footer">
                    <span className="confidence">
                      Confidence {(Number(suggestion.confidenceScore) * 100).toFixed(0)}%
                    </span>
                    <div className="decision-actions">
                      <button
                        type="button"
                        className="icon-button accept"
                        title="Accept suggestion"
                        disabled={busyAction === `ACCEPTED-${suggestion.id}`}
                        onClick={() => decideSuggestion(suggestion.id, 'ACCEPTED')}
                      >
                        <Check size={18} aria-hidden="true" />
                      </button>
                      <button
                        type="button"
                        className="icon-button reject"
                        title="Reject suggestion"
                        disabled={busyAction === `REJECTED-${suggestion.id}`}
                        onClick={() => decideSuggestion(suggestion.id, 'REJECTED')}
                      >
                        <X size={18} aria-hidden="true" />
                      </button>
                    </div>
                  </div>
                </article>
              ))
            )}
          </div>
        </section>
      </section>

      <section className="event-log" aria-label="Recent activity">
        {events.length === 0 ? (
          <p>No manual actions yet. The dashboard refreshes every 8 seconds.</p>
        ) : (
          events.map((event) => (
            <div className={`event ${event.kind}`} key={event.id}>
              <span>{event.stamp}</span>
              <p>{event.message}</p>
            </div>
          ))
        )}
      </section>
    </main>
  );
}

function Metric({ icon: Icon, label, value, tone = 'default' }) {
  return (
    <article className={`metric ${tone}`}>
      <Icon size={20} aria-hidden="true" />
      <span>{label}</span>
      <strong>{value}</strong>
    </article>
  );
}

export default App;
