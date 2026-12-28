import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { NavLink, Route, Routes, useLocation } from "react-router-dom";
import {
  Activity,
  ArrowRight,
  BarChart3,
  BookOpen,
  Check,
  ChevronRight,
  CircleHelp,
  Clipboard,
  Code2,
  ExternalLink,
  FileCode,
  Layers3,
  Link2,
  LoaderCircle,
  Menu,
  Network,
  Plus,
  Radio,
  Server,
  ShieldCheck,
  X,
} from "lucide-react";
import {
  apiBaseUrl,
  createShortUrl,
  getAnalytics,
  getApiError,
  getRecentUrls,
  getRedirectUrl,
} from "./api";
import type { Analytics, ShortUrl } from "./types";

const shortenerUrlQueryKey = ["short-urls"];
const pageTitles: Record<string, string> = {
  "/": "URL Shortener",
  "/architecture": "Architecture",
  "/api": "API reference",
  "/guide": "Implementation guide",
};

function App() {
  const [menuOpen, setMenuOpen] = useState(false);
  const location = useLocation();
  const title = pageTitles[location.pathname] ?? "URL Shortener";

  const links = [
    { to: "/", label: "Playground", icon: Activity },
    { to: "/architecture", label: "Architecture", icon: Network },
    { to: "/api", label: "API reference", icon: Code2 },
    { to: "/guide", label: "Implementation guide", icon: BookOpen },
  ];

  return (
    <div className="app-shell">
      <aside className={`sidebar ${menuOpen ? "sidebar-open" : ""}`}>
        <div className="brand">
          <div className="brand-mark">
            <Link2 size={19} />
          </div>
          <div>
            <strong>LinkLab</strong>
            <span>BACKEND PLAYGROUND</span>
          </div>
          <button
            className="icon-button mobile-close"
            onClick={() => setMenuOpen(false)}
            aria-label="Close menu"
          >
            <X size={18} />
          </button>
        </div>
        <div className="workspace-label">JAVA ENGINEERING TOOLKIT</div>
        <div className="project-switcher">
          <div className="project-icon">U</div>
          <div>
            <strong>URL Shortener</strong>
            <span>Spring Boot · Java 21</span>
          </div>
          <ChevronRight size={16} className="switcher-arrow" />
        </div>
        <div className="nav-label">LEARN & EXPLORE</div>
        <nav className="side-nav" aria-label="Main navigation">
          {links.map(({ to, label, icon: Icon }) => (
            <NavLink
              key={to}
              to={to}
              end={to === "/"}
              onClick={() => setMenuOpen(false)}
              className={({ isActive }) =>
                `nav-link ${isActive ? "active" : ""}`
              }
            >
              <Icon size={17} />
              <span>{label}</span>
              {label === "Playground" && <span className="live-dot" />}
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-spacer" />
        <div className="sidebar-callout">
          <div className="callout-icon">
            <CircleHelp size={17} />
          </div>
          <strong>Learning a concept?</strong>
          <p>
            Explore the architecture and trace each request through the stack.
          </p>
          <NavLink to="/guide">
            Open the guide <ArrowRight size={14} />
          </NavLink>
        </div>
        <div className="sidebar-footer">
          <div className="avatar">TM</div>
          <div>
            <strong>Topmate Toolkit</strong>
            <span>Interactive project demo</span>
          </div>
          <Menu size={16} />
        </div>
      </aside>

      {menuOpen && (
        <button
          className="mobile-scrim"
          aria-label="Close navigation"
          onClick={() => setMenuOpen(false)}
        />
      )}
      <main className="main-area">
        <header className="topbar">
          <div className="topbar-left">
            <button
              className="icon-button mobile-menu"
              onClick={() => setMenuOpen(true)}
              aria-label="Open menu"
            >
              <Menu size={19} />
            </button>
            <span>Toolkit</span>
            <ChevronRight size={14} />
            <span className="breadcrumb-current">{title}</span>
          </div>
          <div className="topbar-right">
            <span className="status-pill">
              <span /> Interactive demo
            </span>
            <span className="source-label">
              <FileCode size={15} /> Source included
            </span>
          </div>
        </header>
        <div className="page-wrap">
          <div className="page-heading">
            <div>
              <div className="eyebrow">
                <span className="eyebrow-dot" /> SYSTEM DESIGN PROJECT{" "}
                <span className="eyebrow-divider">/</span> 01
              </div>
              <h1>{title}</h1>
              <p className="page-subtitle">
                Build intuition for a production-minded link shortener, one
                request at a time.
              </p>
            </div>
            <div className="heading-tags">
              <span className="tech-tag java-tag">Java 21</span>
              <span className="tech-tag">Spring Boot 3</span>
              <span className="tech-tag">PostgreSQL</span>
            </div>
          </div>
          <Routes>
            <Route path="/" element={<Playground />} />
            <Route path="/architecture" element={<ArchitecturePage />} />
            <Route path="/api" element={<ApiPage />} />
            <Route path="/guide" element={<GuidePage />} />
            <Route path="*" element={<Playground />} />
          </Routes>
          <footer className="page-footer">
            <span>URL Shortener · Java Backend Engineering Toolkit</span>
            <span>
              API target <code>{apiBaseUrl}</code>
            </span>
          </footer>
        </div>
      </main>
    </div>
  );
}

function Playground() {
  const queryClient = useQueryClient();
  const [longUrl, setLongUrl] = useState("");
  const [result, setResult] = useState<ShortUrl | null>(null);
  const [response, setResponse] = useState<unknown>(null);
  const [copyDone, setCopyDone] = useState(false);
  const createMutation = useMutation({
    mutationFn: createShortUrl,
    onSuccess: (data) => {
      setResult(data);
      setResponse({ status: 201, statusText: "Created", data });
      void queryClient.invalidateQueries({ queryKey: shortenerUrlQueryKey });
    },
    onError: (error) =>
      setResponse({
        status:
          (error as { response?: { status?: number } }).response?.status ??
          "NETWORK_ERROR",
        error: getApiError(error),
      }),
  });

  async function copyShortUrl() {
    if (!result) return;
    await navigator.clipboard.writeText(result.shortUrl);
    setCopyDone(true);
    window.setTimeout(() => setCopyDone(false), 1800);
  }

  function submit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setResponse(null);
    createMutation.mutate(longUrl.trim());
  }

  return (
    <>
      <div className="status-banner">
        <div className="banner-check">
          <ShieldCheck size={17} />
        </div>
        <div>
          <strong>Real backend integration</strong>
          <span>
            Actions call the configured Spring Boot API. If it is unavailable,
            the demo reports the actual connection error.
          </span>
        </div>
        <span className="banner-env">API TARGET</span>
      </div>
      <div className="dashboard-grid">
        <section className="card create-card">
          <div className="card-heading">
            <div className="card-icon purple">
              <Link2 size={18} />
            </div>
            <div>
              <h2>Create a short link</h2>
              <p>POST a long URL to the Spring Boot API.</p>
            </div>
            <span className="method-badge">POST</span>
          </div>
          <form onSubmit={submit} className="url-form">
            <label htmlFor="long-url">Destination URL</label>
            <div className="input-wrap">
              <Link2 size={16} />
              <input
                id="long-url"
                type="url"
                required
                maxLength={2048}
                placeholder="https://example.com/a-very-long-link"
                value={longUrl}
                onChange={(event) => setLongUrl(event.target.value)}
              />
              <button
                className="clear-input"
                type="button"
                aria-label="Clear URL"
                onClick={() => setLongUrl("")}
                disabled={!longUrl}
              >
                <X size={15} />
              </button>
            </div>
            <div className="input-hint">
              Must be a valid HTTP or HTTPS address · max 2,048 characters
            </div>
            <button
              className="primary-button"
              type="submit"
              disabled={createMutation.isPending || !longUrl.trim()}
            >
              {createMutation.isPending ? (
                <>
                  <LoaderCircle className="spin" size={16} /> Creating link…
                </>
              ) : (
                <>
                  <Plus size={17} /> Generate short URL <ArrowRight size={16} />
                </>
              )}
            </button>
          </form>
          {createMutation.isError && (
            <div className="error-box">
              <CircleHelp size={16} />
              <div>
                <strong>Request failed</strong>
                <span>{getApiError(createMutation.error)}</span>
              </div>
            </div>
          )}
          {result && (
            <div className="result-panel">
              <div className="result-label">
                <Check size={15} /> SHORT LINK CREATED
              </div>
              <div className="result-link-row">
                <a
                  href={getRedirectUrl(result.code)}
                  target="_blank"
                  rel="noreferrer"
                >
                  {result.shortUrl}
                </a>
                <button
                  className="copy-button"
                  onClick={copyShortUrl}
                  title="Copy short link"
                >
                  {copyDone ? <Check size={15} /> : <Clipboard size={15} />}
                  {copyDone ? "Copied" : "Copy"}
                </button>
                <a
                  className="icon-button result-open"
                  href={getRedirectUrl(result.code)}
                  target="_blank"
                  rel="noreferrer"
                  aria-label="Test redirect"
                >
                  <ExternalLink size={16} />
                </a>
              </div>
              <div className="result-meta">
                <span>
                  Code <code>{result.code}</code>
                </span>
                <span>
                  Clicks <strong>{result.clicks}</strong>
                </span>
              </div>
            </div>
          )}
        </section>

        <section className="card response-card">
          <div className="card-heading">
            <div className="card-icon dark">
              <Code2 size={18} />
            </div>
            <div>
              <h2>API response</h2>
              <p>Raw response from the configured backend.</p>
            </div>
            <span className="response-indicator">
              <span /> API
            </span>
          </div>
          <div className="response-content">
            {response !== null ? (
              <>
                <div className="response-status">
                  <span
                    className={
                      typeof (response as { status: unknown }).status ===
                        "number" &&
                      (response as { status: number }).status < 400
                        ? "status-success"
                        : "status-error"
                    }
                  >
                    <span /> HTTP{" "}
                    {String((response as { status: unknown }).status)}
                  </span>
                  <button
                    onClick={() => setResponse(null)}
                    aria-label="Clear response"
                  >
                    <X size={14} />
                  </button>
                </div>
                <pre className="json-viewer">
                  <code>{JSON.stringify(response, null, 2)}</code>
                </pre>
              </>
            ) : (
              <div className="response-empty">
                <div className="empty-code-icon">{"{ }"}</div>
                <strong>Waiting for a request</strong>
                <span>
                  Make a request to inspect its real response payload.
                </span>
                <code>POST /api/urls</code>
              </div>
            )}
          </div>
          <div className="response-foot">
            <span className="response-method">SPRING BOOT API</span>
            <span>JSON · UTF-8</span>
          </div>
        </section>

        <RecentLinks onResponse={setResponse} />
      </div>
      <div className="concept-strip">
        <div className="concept-icon">
          <Layers3 size={17} />
        </div>
        <div>
          <strong>What happens behind the scenes?</strong>
          <span>
            PostgreSQL persists links and click counts. Redis caches popular
            redirects to keep lookups fast.
          </span>
        </div>
        <NavLink to="/architecture">
          Explore architecture <ArrowRight size={14} />
        </NavLink>
      </div>
    </>
  );
}

function RecentLinks({
  onResponse,
}: Readonly<{ onResponse: (response: unknown) => void }>) {
  const queryClient = useQueryClient();
  const [selectedAnalytics, setSelectedAnalytics] = useState<Analytics | null>(
    null,
  );
  const historyQuery = useQuery({
    queryKey: shortenerUrlQueryKey,
    queryFn: getRecentUrls,
    refetchInterval: 30000,
  });
  const analyticsMutation = useMutation({
    mutationFn: getAnalytics,
    onSuccess: (data) => {
      setSelectedAnalytics(data);
      onResponse({ status: 200, statusText: "OK", data });
    },
    onError: (error) =>
      onResponse({
        status:
          (error as { response?: { status?: number } }).response?.status ??
          "NETWORK_ERROR",
        error: getApiError(error),
      }),
  });

  function historyStatus() {
    if (historyQuery.isError) return "Backend unavailable";
    if (historyQuery.isPending) return "Checking backend";
    return "Backend API reachable";
  }

  function renderHistory() {
    if (historyQuery.isPending) {
      return (
        <div className="history-state">
          <LoaderCircle className="spin" size={18} /> Loading links from
          backend…
        </div>
      );
    }
    if (historyQuery.isError) {
      return (
        <div className="history-state history-error">
          <CircleHelp size={18} />
          <span>{getApiError(historyQuery.error)}</span>
          <button onClick={() => void historyQuery.refetch()}>Retry</button>
        </div>
      );
    }
    if (historyQuery.data.length === 0) {
      return (
        <div className="history-state">
          <div className="history-empty-icon">
            <Link2 size={17} />
          </div>
          <span>No links yet. Generate one to see it here.</span>
        </div>
      );
    }

    return (
      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>SHORT CODE</th>
              <th>DESTINATION</th>
              <th>CLICKS</th>
              <th>CREATED</th>
              <th />
            </tr>
          </thead>
          <tbody>
            {historyQuery.data.map((item) => (
              <tr key={item.code}>
                <td>
                  <button
                    className="code-cell"
                    onClick={() => analyticsMutation.mutate(item.code)}
                  >
                    {item.code}
                  </button>
                </td>
                <td>
                  <a
                    className="destination"
                    href={item.longUrl}
                    target="_blank"
                    rel="noreferrer"
                    title={item.longUrl}
                  >
                    {item.longUrl}
                  </a>
                </td>
                <td>
                  <span className="click-count">
                    <BarChart3 size={13} />
                    {item.clicks}
                  </span>
                </td>
                <td className="date-cell">
                  {new Date(item.createdAt).toLocaleDateString()}
                </td>
                <td>
                  <button
                    className="row-action"
                    onClick={() => analyticsMutation.mutate(item.code)}
                    title="View analytics"
                    aria-label={`View analytics for ${item.code}`}
                  >
                    <ArrowRight size={15} />
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    );
  }

  return (
    <section className="card history-card">
      <div className="card-heading">
        <div className="card-icon blue">
          <BarChart3 size={18} />
        </div>
        <div>
          <h2>Recent links</h2>
          <p>Latest URLs stored in PostgreSQL.</p>
        </div>
        <button
          className="refresh-button"
          onClick={() =>
            void queryClient.invalidateQueries({
              queryKey: shortenerUrlQueryKey,
            })
          }
          title="Refresh history"
        >
          <Activity size={15} />
        </button>
      </div>
      {renderHistory()}
      {selectedAnalytics && (
        <div className="analytics-note">
          <BarChart3 size={15} />
          <span>
            <strong>{selectedAnalytics.clicks} redirect clicks</strong> recorded
            for <code>{selectedAnalytics.code}</code> · fetched from the API.
          </span>
          <button
            onClick={() => setSelectedAnalytics(null)}
            aria-label="Close analytics"
          >
            <X size={14} />
          </button>
        </div>
      )}
      <div className="history-footer">
        <span>
          <span
            className={`green-dot ${historyQuery.isError ? "offline-dot" : ""}`}
          />
          {historyStatus()}
        </span>
        <button onClick={() => void historyQuery.refetch()}>
          Refresh <ArrowRight size={13} />
        </button>
      </div>
    </section>
  );
}

function ArchitecturePage() {
  return (
    <div className="content-page">
      <section className="card architecture-card">
        <div className="section-title">
          <div>
            <span className="section-kicker">REQUEST LIFECYCLE</span>
            <h2>From input to redirect</h2>
            <p>
              Follow how a link is created, cached, and resolved across the
              system.
            </p>
          </div>
          <span className="tech-tag">High-level design</span>
        </div>
        <div className="architecture-flow">
          <div className="arch-node frontend-node">
            <div className="arch-node-icon">
              <Code2 size={19} />
            </div>
            <strong>React Demo</strong>
            <span>Vite · TypeScript</span>
            <small>Interactive client</small>
          </div>
          <div className="arch-connector">
            <span>REST / JSON</span>
            <i />
          </div>
          <div className="arch-node backend-node">
            <div className="arch-node-icon">
              <Server size={19} />
            </div>
            <strong>Spring Boot API</strong>
            <span>Java 21 · REST</span>
            <small>Validation · Services</small>
          </div>
          <div className="arch-split">
            <div className="split-line" />
            <div className="split-branch" />
          </div>
          <div className="arch-data-nodes">
            <div className="arch-node db-node">
              <div className="arch-node-icon">
                <Layers3 size={19} />
              </div>
              <strong>PostgreSQL</strong>
              <span>Durable source of truth</span>
              <small>URLs · click analytics</small>
            </div>
            <div className="arch-node cache-node">
              <div className="arch-node-icon">
                <Radio size={19} />
              </div>
              <strong>Redis</strong>
              <span>Redirect cache</span>
              <small>short-url:{"{code}"} → target</small>
            </div>
          </div>
        </div>
        <div className="arch-legend">
          <span>
            <i className="legend-solid" /> Synchronous API call
          </span>
          <span>
            <i className="legend-dashed" /> Cache-aside read
          </span>
        </div>
      </section>
      <div className="architecture-details">
        <article className="card detail-card">
          <div className="detail-number">01</div>
          <h3>Create a link</h3>
          <p>
            The controller validates the request DTO. The service accepts only
            absolute HTTP(S) destinations, generates a random 7-character code,
            then stores it in PostgreSQL.
          </p>
          <code className="inline-code">POST /api/urls</code>
        </article>
        <article className="card detail-card">
          <div className="detail-number">02</div>
          <h3>Resolve a redirect</h3>
          <p>
            Redis is checked first for <code>short-url:{"{code}"}</code>. A
            cache miss loads the target from PostgreSQL and warms Redis. The API
            increments the durable click counter and returns HTTP 302.
          </p>
          <code className="inline-code">GET /{"{code}"}</code>
        </article>
        <article className="card detail-card">
          <div className="detail-number">03</div>
          <h3>Inspect analytics</h3>
          <p>
            Click totals are atomically incremented in Postgres for every
            redirect. Recent links and analytics are served from the durable
            database state.
          </p>
          <code className="inline-code">
            GET /api/urls/{"{code}"}/analytics
          </code>
        </article>
      </div>
      <div className="note-card">
        <ShieldCheck size={17} />
        <p>
          <strong>Production consideration:</strong> Add abuse prevention
          (per-IP throttling, CAPTCHA or authentication), link safety checks,
          domain allow/block lists, Redis TTL/invalidation policy, and
          privacy-aware analytics before exposing a public write endpoint.
        </p>
      </div>
    </div>
  );
}

function ApiPage() {
  const [copied, setCopied] = useState("");
  const endpoints = [
    {
      method: "POST",
      path: "/api/urls",
      description: "Validate and shorten an HTTP(S) URL.",
      body: '{ "longUrl": "https://example.com/articles/backend-design" }',
      response: "201 Created · { code, longUrl, shortUrl, createdAt, clicks }",
    },
    {
      method: "GET",
      path: "/api/urls",
      description: "Return the 20 most recently created links.",
      body: "",
      response: "200 OK · array of URL response objects",
    },
    {
      method: "GET",
      path: "/api/urls/{code}/analytics",
      description: "Read persisted click analytics for a short code.",
      body: "",
      response: "200 OK · { code, longUrl, clicks, createdAt }",
    },
    {
      method: "GET",
      path: "/{code}",
      description:
        "Resolve a code, record a click, and redirect to its destination.",
      body: "",
      response: "302 Found · Location: destination URL",
    },
  ];
  async function copy(value: string, key: string) {
    await navigator.clipboard.writeText(`${apiBaseUrl}${value}`);
    setCopied(key);
    window.setTimeout(() => setCopied(""), 1500);
  }
  return (
    <div className="content-page api-page">
      <div className="card api-intro">
        <div className="api-intro-icon">
          <Code2 size={19} />
        </div>
        <div>
          <span className="section-kicker">OPENAPI + REST</span>
          <h2>Explore the API surface</h2>
          <p>
            Requests from this page target the configured Spring Boot service.
            Open the generated Swagger UI for a try-it-out console.
          </p>
        </div>
        <a
          href={`${apiBaseUrl}/swagger-ui.html`}
          target="_blank"
          rel="noreferrer"
          className="secondary-button"
        >
          Open Swagger UI <ExternalLink size={15} />
        </a>
      </div>
      {endpoints.map((endpoint) => (
        <article className="card endpoint-card" key={endpoint.path}>
          <div className="endpoint-top">
            <span
              className={`method-badge method-${endpoint.method.toLowerCase()}`}
            >
              {endpoint.method}
            </span>
            <code>{endpoint.path}</code>
            <button
              className="copy-endpoint"
              onClick={() => void copy(endpoint.path, endpoint.path)}
              title="Copy full endpoint"
            >
              {copied === endpoint.path ? (
                <Check size={15} />
              ) : (
                <Clipboard size={15} />
              )}
            </button>
          </div>
          <p>{endpoint.description}</p>
          {endpoint.body && (
            <div className="endpoint-block">
              <span>REQUEST BODY</span>
              <pre>{endpoint.body}</pre>
            </div>
          )}
          <div className="endpoint-response">
            <span>RESPONSE</span>
            <code>{endpoint.response}</code>
          </div>
          <div className="endpoint-url">
            Full URL{" "}
            <code>
              {apiBaseUrl}
              {endpoint.path}
            </code>
          </div>
        </article>
      ))}
      <div className="note-card">
        <CircleHelp size={17} />
        <p>
          <strong>Error contract:</strong> Invalid payloads return HTTP 400 with
          a JSON error; unknown codes return HTTP 404. See the backend’s{" "}
          <code>ApiExceptionHandler</code> for the shared exception mapping.
        </p>
      </div>
    </div>
  );
}

function GuidePage() {
  return (
    <div className="content-page guide-page">
      <section className="card guide-hero">
        <span className="section-kicker">IMPLEMENTATION WALKTHROUGH</span>
        <h2>Learn the backend, not just the endpoint.</h2>
        <p>
          A guided map of the Java implementation and the trade-offs worth
          discussing in an interview.
        </p>
        <div className="guide-stats">
          <span>
            <strong>7</strong> source layers
          </span>
          <span>
            <strong>4</strong> REST endpoints
          </span>
          <span>
            <strong>2</strong> storage systems
          </span>
        </div>
      </section>
      <div className="guide-columns">
        <section className="card guide-card">
          <div className="guide-card-title">
            <div className="card-icon purple">
              <Layers3 size={17} />
            </div>
            <div>
              <h3>Code tour</h3>
              <p>Follow the path through the backend.</p>
            </div>
          </div>
          <ol className="code-tour">
            <li>
              <span>01</span>
              <div>
                <strong>API contract</strong>
                <code>url/UrlDtos.java</code>
                <p>
                  Records define validated request input and response shapes.
                </p>
              </div>
            </li>
            <li>
              <span>02</span>
              <div>
                <strong>HTTP layer</strong>
                <code>url/ShortUrlController.java</code>
                <p>Maps REST routes to the use-case service.</p>
              </div>
            </li>
            <li>
              <span>03</span>
              <div>
                <strong>Business logic</strong>
                <code>url/ShortUrlService.java</code>
                <p>
                  Validates destinations, generates IDs, caches and resolves
                  redirects.
                </p>
              </div>
            </li>
            <li>
              <span>04</span>
              <div>
                <strong>Persistence</strong>
                <code>url/ShortUrlRepository.java</code>
                <p>Spring Data JPA and an atomic database click counter.</p>
              </div>
            </li>
            <li>
              <span>05</span>
              <div>
                <strong>Schema lifecycle</strong>
                <code>db/migration/V1__create_short_urls.sql</code>
                <p>
                  Flyway owns the production schema; Hibernate validates it.
                </p>
              </div>
            </li>
            <li>
              <span>06</span>
              <div>
                <strong>Cross-cutting</strong>
                <code>config/SecurityConfig.java</code>
                <p>
                  CORS allowlist, health/docs access and centralized error
                  mapping.
                </p>
              </div>
            </li>
          </ol>
        </section>
        <section className="card guide-card">
          <div className="guide-card-title">
            <div className="card-icon blue">
              <BookOpen size={17} />
            </div>
            <div>
              <h3>Design decisions</h3>
              <p>Trade-offs to understand and explain.</p>
            </div>
          </div>
          <div className="decision-list">
            <article>
              <strong>Why a 7-character random code?</strong>
              <p>
                It provides a large base-62 namespace while keeping URLs short.
                A unique database key detects collisions; generation retries on
                a collision. At larger scale, use a collision-aware allocation
                strategy and monitor retry rates.
              </p>
            </article>
            <article>
              <strong>Why cache-aside?</strong>
              <p>
                Postgres is the source of truth. Redirect reads hit Redis first
                and warm it on a miss. The current demo intentionally persists
                every click synchronously, trading write throughput for
                immediately consistent counts.
              </p>
            </article>
            <article>
              <strong>How to scale click tracking?</strong>
              <p>
                Buffer counts in Redis and flush in batches or publish click
                events to Kafka. Add reconciliation and idempotency so a cache
                loss or consumer retry does not silently lose or double-count
                analytics.
              </p>
            </article>
            <article>
              <strong>What is intentionally not production-hardened?</strong>
              <p>
                Public endpoint abuse limits, link reputation checks,
                authentication, rate limiting, Redis TTL policy, custom aliases,
                expiry and privacy controls are left as exercises and documented
                for learners.
              </p>
            </article>
          </div>
        </section>
      </div>
      <section className="card interview-card">
        <div>
          <span className="section-kicker">INTERVIEW PRACTICE</span>
          <h3>Questions to take into your system design round</h3>
        </div>
        <div className="interview-grid">
          <p>
            <strong>
              How would you make code generation collision-free at high write
              volume?
            </strong>
            <span>
              Discuss database constraints, retry budgets, preallocated ranges
              or a distributed ID scheme with encoding.
            </span>
          </p>
          <p>
            <strong>
              How do you make click analytics scalable without losing data?
            </strong>
            <span>
              Discuss asynchronous event ingestion, idempotency keys, durable
              queues and aggregate reconciliation.
            </span>
          </p>
          <p>
            <strong>What happens if Redis is unavailable?</strong>
            <span>
              Describe fail-open cache behavior with a database fallback,
              circuit breaking and load-shed protection.
            </span>
          </p>
          <p>
            <strong>How would you prevent malicious destination links?</strong>
            <span>
              Consider reputation feeds, URL normalization, abuse reporting,
              domain controls and safe redirect warnings.
            </span>
          </p>
        </div>
      </section>
    </div>
  );
}

export default App;
