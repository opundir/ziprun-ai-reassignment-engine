import { Activity, Database, Play, RefreshCw, Server } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';

const jsonHeaders = { 'Content-Type': 'application/json' };

function App() {
  const [health, setHealth] = useState({ state: 'idle', detail: 'Not checked yet' });
  const [accounts, setAccounts] = useState([]);
  const [events, setEvents] = useState([]);
  const [busy, setBusy] = useState(false);

  const transferReady = accounts.length >= 2;

  const balanceTotal = useMemo(
    () => accounts.reduce((total, account) => total + Number(account.balance || 0), 0),
    [accounts]
  );

  useEffect(() => {
    checkHealth();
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
    setEvents((current) => [{ id: crypto.randomUUID(), stamp, message, kind }, ...current].slice(0, 6));
  }

  async function checkHealth() {
    setHealth({ state: 'pending', detail: 'Checking backend...' });

    try {
      const result = await request('/actuator/health');
      setHealth({ state: 'up', detail: result.status || 'UP' });
      log('Backend health returned UP.', 'success');
    } catch (error) {
      setHealth({ state: 'down', detail: error.message });
      log('Backend health check failed.', 'error');
    }
  }

  async function seedAccounts() {
    setBusy(true);

    try {
      const first = await request('/api/accounts', {
        method: 'POST',
        headers: jsonHeaders,
        body: JSON.stringify({ ownerName: 'Asha', initialBalance: 1000 })
      });
      const second = await request('/api/accounts', {
        method: 'POST',
        headers: jsonHeaders,
        body: JSON.stringify({ ownerName: 'Dev', initialBalance: 250 })
      });

      setAccounts([first, second]);
      log(`Created accounts #${first.id} and #${second.id}.`, 'success');
    } catch (error) {
      log(`Account seed failed: ${error.message}`, 'error');
    } finally {
      setBusy(false);
    }
  }

  async function transferFunds() {
    if (!transferReady) {
      return;
    }

    setBusy(true);

    try {
      const result = await request('/api/accounts/transfer', {
        method: 'POST',
        headers: jsonHeaders,
        body: JSON.stringify({
          fromAccountId: accounts[0].id,
          toAccountId: accounts[1].id,
          amount: 125
        })
      });

      setAccounts([result.fromAccount, result.toAccount]);
      log('Transferred 125 between starter accounts.', 'success');
    } catch (error) {
      log(`Transfer failed: ${error.message}`, 'error');
    } finally {
      setBusy(false);
    }
  }

  return (
    <main className="shell">
      <section className="status-band">
        <div>
          <p className="eyebrow">Spring Boot + React starter</p>
          <h1>Hackathon workbench</h1>
        </div>
        <div className={`health-pill ${health.state}`}>
          <Activity size={18} aria-hidden="true" />
          <span>{health.state === 'up' ? 'Backend online' : health.state === 'pending' ? 'Checking' : 'Backend offline'}</span>
        </div>
      </section>

      <section className="workspace-grid">
        <div className="panel primary-panel">
          <div className="panel-heading">
            <Server size={20} aria-hidden="true" />
            <div>
              <h2>API smoke test</h2>
              <p>{health.detail}</p>
            </div>
          </div>

          <div className="actions">
            <button type="button" onClick={checkHealth}>
              <RefreshCw size={16} aria-hidden="true" />
              Check health
            </button>
            <button type="button" onClick={seedAccounts} disabled={busy}>
              <Database size={16} aria-hidden="true" />
              Seed accounts
            </button>
            <button type="button" onClick={transferFunds} disabled={busy || !transferReady}>
              <Play size={16} aria-hidden="true" />
              Transfer 125
            </button>
          </div>

          <div className="account-grid">
            {accounts.length === 0 ? (
              <div className="empty-state">No sample accounts yet.</div>
            ) : (
              accounts.map((account) => (
                <article className="account-card" key={account.id}>
                  <span>#{account.id}</span>
                  <strong>{account.ownerName}</strong>
                  <em>{Number(account.balance).toFixed(2)}</em>
                </article>
              ))
            )}
          </div>
        </div>

        <aside className="panel side-panel">
          <div className="metric">
            <span>Total balance</span>
            <strong>{balanceTotal.toFixed(2)}</strong>
          </div>
          <div className="endpoint-list">
            <span>Ready endpoints</span>
            <code>GET /actuator/health</code>
            <code>POST /api/accounts</code>
            <code>POST /api/accounts/transfer</code>
          </div>
        </aside>
      </section>

      <section className="event-log" aria-label="Recent activity">
        {events.length === 0 ? (
          <p>No activity yet.</p>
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

export default App;
