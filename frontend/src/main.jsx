import React, { useEffect, useMemo, useState } from "react";
import { createRoot } from "react-dom/client";
import {
  LayoutDashboard,
  Package,
  Truck,
  Warehouse,
  Boxes,
  ClipboardList,
  Activity,
  LogOut,
  Search,
  Plus,
  RefreshCw,
  Trash2,
  Menu,
  ThermometerSnowflake,
  AlertTriangle,
  ChevronRight,
  ShieldCheck,
} from "lucide-react";
import "./style.css";
const API = (import.meta.env.VITE_API_BASE_URL || "").replace(/\/$/, "");
const modules = {
  dashboard: { label: "Overview", icon: LayoutDashboard },
  products: { label: "Products", icon: Package, endpoint: "/api/products" },
  suppliers: { label: "Suppliers", icon: Truck, endpoint: "/api/suppliers" },
  warehouses: {
    label: "Warehouses",
    icon: Warehouse,
    endpoint: "/api/warehouses",
  },
  batches: { label: "Batches", icon: Boxes, endpoint: "/api/batches" },
  inventory: {
    label: "Inventory",
    icon: ClipboardList,
    endpoint: "/api/inventory",
  },
  orders: { label: "Orders", icon: ClipboardList, endpoint: "/api/orders" },
  temperatures: {
    label: "Temperature logs",
    icon: ThermometerSnowflake,
    endpoint: "/api/operations/temperatures",
  },
  movements: {
    label: "Stock movements",
    icon: Activity,
    endpoint: "/api/operations/movements",
  },
};
const fields = {
  products: [
    ["sku", "SKU"],
    ["productName", "Product name"],
    ["category", "Category"],
    ["unit", "Unit"],
    ["minStorageTemp", "Min temp (°C)"],
    ["maxStorageTemp", "Max temp (°C)"],
    ["supplier.id", "Supplier ID"],
  ],
  suppliers: [
    ["supplierName", "Supplier name"],
    ["contactPerson", "Contact person"],
    ["email", "Email"],
    ["phone", "Phone"],
    ["address", "Address"],
  ],
  warehouses: [
    ["warehouseName", "Warehouse name"],
    ["location", "Location"],
    ["warehouseCode", "Warehouse code"],
    ["storageCapacity", "Capacity"],
    ["capacityUnit", "Capacity unit"],
  ],
  batches: [
    ["batchNumber", "Batch number"],
    ["manufacturingDate", "Manufacturing date"],
    ["expiryDate", "Expiry date"],
    ["quantityReceived", "Quantity received"],
    ["status", "Status"],
    ["product.id", "Product ID"],
  ],
  inventory: [
    ["availableQuantity", "Available qty"],
    ["reservedQuantity", "Reserved qty"],
    ["reorderLevel", "Reorder level"],
    ["warehouse.id", "Warehouse ID"],
    ["batch.id", "Batch ID"],
  ],
  orders: [
    ["orderNumber", "Order number"],
    ["customerName", "Customer name"],
    ["batchId", "Batch ID"],
    ["warehouseId", "Warehouse ID"],
    ["quantity", "Quantity"],
  ],
  temperatures: [
    ["warehouseId", "Warehouse ID"],
    ["temperatureCelsius", "Temperature (°C)"],
    ["sensorCode", "Sensor code"],
    ["notes", "Notes"],
  ],
};
async function request(path, token, opts = {}) {
  const r = await fetch(API + path, {
    ...opts,
    headers: {
      "Content-Type": "application/json",
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...(opts.headers || {}),
    },
  });
  const text = await r.text();
  let data;
  try {
    data = text ? JSON.parse(text) : null;
  } catch {
    data = text;
  }
  if (!r.ok)
    throw new Error(
      data?.message || data?.error || `Request failed (${r.status})`,
    );
  return data;
}
function App() {
  const [token, setToken] = useState(localStorage.getItem("cc_token") || "");
  const [user, setUser] = useState(localStorage.getItem("cc_user") || "");
  const [page, setPage] = useState("dashboard");
  const [data, setData] = useState({});
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [query, setQuery] = useState("");
  const [showForm, setShowForm] = useState(false);
  const [mobile, setMobile] = useState(false);
  const logout = () => {
    localStorage.removeItem("cc_token");
    localStorage.removeItem("cc_user");
    setToken("");
    setUser("");
  };
  async function load() {
    if (!token) return;
    setBusy(true);
    setError("");
    try {
      const keys = Object.keys(modules).filter((k) => modules[k].endpoint);
      const pairs = await Promise.all(
        keys.map(async (k) => [k, await request(modules[k].endpoint, token)]),
      );
      setData(Object.fromEntries(pairs));
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }
  useEffect(() => {
    if (token) load();
  }, [token]);
  const list = data[page] || [];
  const filtered = useMemo(
    () =>
      list.filter((x) =>
        JSON.stringify(x).toLowerCase().includes(query.toLowerCase()),
      ),
    [list, query, page],
  );
  async function save(form) {
    const body = {};
    for (const [k, v] of Object.entries(form)) {
      if (["batchId", "warehouseId", "destinationWarehouseId"].includes(k)) {
        body[k] = Number(v);
      } else if (k.endsWith(".id")) {
        const [a, b] = k.split(".");
        body[a] = { [b]: Number(v) };
      } else if (v !== "" && v !== null) {
        body[k] = [
          "minStorageTemp",
          "maxStorageTemp",
          "storageCapacity",
          "quantityReceived",
          "availableQuantity",
          "reservedQuantity",
          "reorderLevel",
        ].includes(k)
          ? Number(v)
          : v;
      }
    }
    try {
      await request(modules[page].endpoint, token, {
        method: "POST",
        body: JSON.stringify(body),
      });
      setShowForm(false);
      load();
    } catch (e) {
      setError(e.message);
    }
  }
  async function orderAction(id, action) {
    try {
      await request(`/api/orders/${id}/${action}`, token, { method: "POST" });
      load();
    } catch (e) {
      setError(e.message);
    }
  }
  async function stockAction(row, action) {
    const qty = window.prompt(`Quantity to ${action.toLowerCase()}:`);
    if (!qty || !(Number(qty) > 0)) return;
    const payload = {
      batchId: row.batch?.id,
      warehouseId: row.warehouse?.id,
      quantity: Number(qty),
      notes: `UI ${action.toLowerCase()}`,
    };
    if (action === "transfer") {
      const dest = window.prompt("Destination warehouse ID:");
      if (!dest) return;
      payload.destinationWarehouseId = Number(dest);
    }
    try {
      await request(`/api/operations/${action.toLowerCase()}`, token, {
        method: "POST",
        body: JSON.stringify(payload),
      });
      load();
    } catch (e) {
      setError(e.message);
    }
  }
  async function remove(id) {
    if (
      !confirm(
        "Delete this record? This may be blocked if other records reference it.",
      )
    )
      return;
    try {
      await request(`${modules[page].endpoint}/${id}`, token, {
        method: "DELETE",
      });
      load();
    } catch (e) {
      setError(e.message);
    }
  }
  if (!token)
    return (
      <Login
        onLogin={(t, u) => {
          localStorage.setItem("cc_token", t);
          localStorage.setItem("cc_user", u);
          setToken(t);
          setUser(u);
        }}
      />
    );
  const Icon = modules[page]?.icon || LayoutDashboard;
  const products = data.products || [],
    batches = data.batches || [],
    inventory = data.inventory || [],
    warehouses = data.warehouses || [],
    suppliers = data.suppliers || [];
  return (
    <div className="shell">
      <aside className={`sidebar ${mobile ? "open" : ""}`}>
        <div className="brand">
          <div className="brandmark">
            <ThermometerSnowflake />
          </div>
          <div>
            <b>
              ColdChain <span>360</span>
            </b>
            <small>SUPPLY CHAIN CONTROL</small>
          </div>
        </div>
        <div className="navlabel">WORKSPACE</div>
        {Object.entries(modules).map(([k, m]) => (
          <button
            key={k}
            className={`navitem ${page === k ? "active" : ""}`}
            onClick={() => {
              setPage(k);
              setQuery("");
              setMobile(false);
            }}
          >
            <m.icon size={18} />
            <span>{m.label}</span>
            {page === k && <ChevronRight size={15} />}
          </button>
        ))}
        <div className="sidebottom">
          <div className="secure">
            <ShieldCheck size={16} />
            <span>
              Secure session
              <br />
              <small>JWT authenticated</small>
            </span>
          </div>
          <button className="navitem" onClick={logout}>
            <LogOut size={18} />
            Sign out
          </button>
        </div>
      </aside>
      <main className="main">
        <header className="topbar">
          <button className="mobilemenu" onClick={() => setMobile(!mobile)}>
            <Menu />
          </button>
          <div className="crumb">
            Workspace <ChevronRight size={14} /> <b>{modules[page].label}</b>
          </div>
          <div className="topright">
            <span className="live">
              <i /> API session
            </span>
            <div className="avatar">
              {(user || "U").slice(0, 1).toUpperCase()}
            </div>
            <span className="username">{user}</span>
          </div>
        </header>
        <section className="content">
          <div className="pagehead">
            <div>
              <div className="eyebrow">
                COLDCHAIN OPERATIONS / {page.toUpperCase()}
              </div>
              <h1>
                {page === "dashboard"
                  ? "Operational overview"
                  : modules[page].label}
              </h1>
              <p>
                {page === "dashboard"
                  ? "Live view of your connected cold-chain operations."
                  : "Manage records stored in your ColdChain 360 database."}
              </p>
            </div>
            <button className="btn ghost" onClick={load}>
              <RefreshCw size={16} /> Refresh
            </button>
          </div>
          {error && (
            <div className="alert">
              <AlertTriangle size={17} />
              {error}
              <button onClick={() => setError("")}>×</button>
            </div>
          )}
          {page === "dashboard" ? (
            <>
              <div className="stats">
                <Stat icon={Package} label="Products" value={products.length} />
                <Stat
                  icon={Warehouse}
                  label="Warehouses"
                  value={warehouses.length}
                />
                <Stat icon={Truck} label="Suppliers" value={suppliers.length} />
                <Stat icon={Boxes} label="Batches" value={batches.length} />
              </div>
              <div className="dashgrid">
                <div className="panel">
                  <div className="panelhead">
                    <div>
                      <h3>Inventory snapshot</h3>
                      <p>Current records by warehouse and batch</p>
                    </div>
                    <button
                      className="textbtn"
                      onClick={() => setPage("inventory")}
                    >
                      View inventory →
                    </button>
                  </div>
                  <div className="metricrow">
                    <div>
                      <small>Inventory records</small>
                      <strong>{inventory.length}</strong>
                    </div>
                    <div>
                      <small>Available quantity</small>
                      <strong>
                        {inventory
                          .reduce(
                            (s, x) => s + Number(x.availableQuantity || 0),
                            0,
                          )
                          .toLocaleString()}
                      </strong>
                    </div>
                    <div>
                      <small>Reserved quantity</small>
                      <strong>
                        {inventory
                          .reduce(
                            (s, x) => s + Number(x.reservedQuantity || 0),
                            0,
                          )
                          .toLocaleString()}
                      </strong>
                    </div>
                  </div>
                  {inventory.length === 0 ? (
                    <Empty text="No inventory records yet. Create products, batches and warehouses, then add inventory." />
                  ) : (
                    <div className="tablewrap">
                      <table>
                        <thead>
                          <tr>
                            <th>Batch</th>
                            <th>Warehouse</th>
                            <th>Available</th>
                            <th>Reserved</th>
                          </tr>
                        </thead>
                        <tbody>
                          {inventory.slice(0, 6).map((x) => (
                            <tr key={x.id}>
                              <td>
                                {x.batch?.batchNumber ||
                                  `Batch #${x.batch?.id || "—"}`}
                              </td>
                              <td>
                                {x.warehouse?.warehouseName ||
                                  `Warehouse #${x.warehouse?.id || "—"}`}
                              </td>
                              <td>{x.availableQuantity}</td>
                              <td>{x.reservedQuantity}</td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                </div>
                <div className="panel">
                  <div className="panelhead">
                    <div>
                      <h3>Expiry watch</h3>
                      <p>Batches approaching expiry</p>
                    </div>
                    <span className="pill warning">Monitor</span>
                  </div>
                  {batches.length ? (
                    batches.slice(0, 7).map((b) => (
                      <div className="batchline" key={b.id}>
                        <div className="batchicon">
                          <Boxes size={16} />
                        </div>
                        <div className="batchinfo">
                          <b>{b.batchNumber}</b>
                          <small>
                            {b.product?.productName || "Product"} · Expires{" "}
                            {b.expiryDate || "—"}
                          </small>
                        </div>
                        <span className="pill">{b.status || "AVAILABLE"}</span>
                      </div>
                    ))
                  ) : (
                    <Empty text="No batches recorded yet." />
                  )}
                </div>
              </div>
              <div className="notice">
                <Activity size={18} />
                <div>
                  <b>Operational readiness</b>
                  <p>
                    Temperature telemetry, order fulfilment, stock transfer
                    audit and automated alerts require their dedicated workflows
                    and integrations before production operations.
                  </p>
                </div>
              </div>
            </>
          ) : (
            <div className="panel">
              <div className="toolbar">
                <div className="searchbox">
                  <Search size={17} />
                  <input
                    value={query}
                    onChange={(e) => setQuery(e.target.value)}
                    placeholder={`Search ${modules[page].label.toLowerCase()}...`}
                  />
                </div>
                <div className="toolbarright">
                  <span>{filtered.length} records</span>
                  {fields[page] && (
                    <button
                      className="btn primary"
                      onClick={() => setShowForm(true)}
                    >
                      <Plus size={16} /> Add {page.slice(0, -1)}
                    </button>
                  )}
                </div>
              </div>
              {busy ? (
                <div className="loading">Loading records…</div>
              ) : filtered.length === 0 ? (
                <Empty
                  text={`No ${page} found. Add your first record to get started.`}
                />
              ) : (
                <div className="tablewrap">
                  <table>
                    <thead>
                      <tr>
                        {columnsFor(page).map((c) => (
                          <th key={c}>{c}</th>
                        ))}
                        <th>Actions</th>
                      </tr>
                    </thead>
                    <tbody>
                      {filtered.map((row) => (
                        <tr key={row.id}>
                          {columnsFor(page).map((c) => (
                            <td key={c}>{formatCell(row, c)}</td>
                          ))}
                          <td>
                            {page === "inventory" ? (
                              <div className="rowactions">
                                {[
                                  "receive",
                                  "reserve",
                                  "release",
                                  "dispatch",
                                  "transfer",
                                ].map((a) => (
                                  <button
                                    key={a}
                                    className="smallaction"
                                    onClick={() => stockAction(row, a)}
                                  >
                                    {a}
                                  </button>
                                ))}
                              </div>
                            ) : page === "orders" &&
                              row.status === "RESERVED" ? (
                              <>
                                <button
                                  className="smallaction"
                                  onClick={() =>
                                    orderAction(row.id, "dispatch")
                                  }
                                >
                                  Dispatch
                                </button>{" "}
                                <button
                                  className="smallaction muted"
                                  onClick={() => orderAction(row.id, "cancel")}
                                >
                                  Cancel
                                </button>
                              </>
                            ) : page === "movements" ||
                              page === "temperatures" ? (
                              <span className="pill">Read only</span>
                            ) : (
                              <button
                                className="iconbtn danger"
                                title="Delete"
                                onClick={() => remove(row.id)}
                              >
                                <Trash2 size={15} />
                              </button>
                            )}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          )}
          {showForm && (
            <RecordModal
              title={`Add ${page.slice(0, -1)}`}
              fields={fields[page]}
              onClose={() => setShowForm(false)}
              onSave={save}
            />
          )}
        </section>
      </main>
    </div>
  );
}
function columnsFor(p) {
  return (
    {
      products: [
        "id",
        "sku",
        "productName",
        "category",
        "unit",
        "minStorageTemp",
        "maxStorageTemp",
      ],
      suppliers: [
        "id",
        "supplierName",
        "contactPerson",
        "email",
        "phone",
        "active",
      ],
      warehouses: [
        "id",
        "warehouseName",
        "location",
        "warehouseCode",
        "storageCapacity",
        "capacityUnit",
      ],
      batches: [
        "id",
        "batchNumber",
        "product",
        "manufacturingDate",
        "expiryDate",
        "quantityReceived",
        "status",
      ],
      inventory: [
        "id",
        "warehouse",
        "batch",
        "availableQuantity",
        "reservedQuantity",
        "reorderLevel",
        "lastUpdated",
      ],
      orders: [
        "id",
        "orderNumber",
        "customerName",
        "batch",
        "warehouse",
        "quantity",
        "status",
        "createdAt",
      ],
      temperatures: [
        "id",
        "warehouse",
        "temperatureCelsius",
        "withinRange",
        "sensorCode",
        "recordedAt",
        "notes",
      ],
      movements: [
        "id",
        "movementType",
        "batch",
        "sourceWarehouse",
        "destinationWarehouse",
        "quantity",
        "createdAt",
        "notes",
      ],
    }[p] || []
  );
}
function formatCell(o, k) {
  let v = o[k];
  if (k === "withinRange") return v ? "IN RANGE" : "ALERT";
  if (v && typeof v === "object")
    return (
      v.productName || v.warehouseName || v.batchNumber || `#${v.id ?? ""}`
    );
  if (typeof v === "boolean") return v ? "Yes" : "No";
  return v ?? "—";
}
function Stat({ icon: Icon, label, value }) {
  return (
    <div className="stat">
      <div className="staticon">
        <Icon size={19} />
      </div>
      <div>
        <small>{label}</small>
        <strong>{value}</strong>
      </div>
      <span className="statfoot">DATABASE</span>
    </div>
  );
}
function Empty({ text }) {
  return (
    <div className="empty">
      <div className="emptyicon">
        <ClipboardList />
      </div>
      <p>{text}</p>
    </div>
  );
}
function RecordModal({ title, fields, onClose, onSave }) {
  const [form, setForm] = useState({});
  return (
    <div className="overlay">
      <form
        className="modal"
        onSubmit={(e) => {
          e.preventDefault();
          onSave(form);
        }}
      >
        <div className="modalhead">
          <div>
            <small>NEW RECORD</small>
            <h2>{title}</h2>
          </div>
          <button type="button" className="close" onClick={onClose}>
            ×
          </button>
        </div>
        <div className="formgrid">
          {fields.map(([k, label]) => (
            <label key={k}>
              {label}
              <input
                required={
                  ![
                    "contactPerson",
                    "email",
                    "phone",
                    "address",
                    "category",
                    "unit",
                    "minStorageTemp",
                    "maxStorageTemp",
                    "storageCapacity",
                    "capacityUnit",
                    "reservedQuantity",
                    "reorderLevel",
                  ].includes(k)
                }
                type={
                  k.toLowerCase().includes("date")
                    ? "date"
                    : k.toLowerCase().includes("email")
                      ? "email"
                      : [
                            "minStorageTemp",
                            "maxStorageTemp",
                            "storageCapacity",
                            "quantityReceived",
                            "availableQuantity",
                            "reservedQuantity",
                            "reorderLevel",
                          ].includes(k) || k.endsWith(".id")
                        ? "number"
                        : "text"
                }
                step="any"
                value={form[k] || ""}
                onChange={(e) => setForm({ ...form, [k]: e.target.value })}
              />
            </label>
          ))}
        </div>
        <div className="modalactions">
          <button type="button" className="btn ghost" onClick={onClose}>
            Cancel
          </button>
          <button className="btn primary">Save record</button>
        </div>
      </form>
    </div>
  );
}
function Login({ onLogin }) {
  const [mode, setMode] = useState("register");
  const [username, setUsername] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  async function submit(e) {
    e.preventDefault();
    setBusy(true);
    setError("");
    setMessage("");
    try {
      if (mode === "register") {
        if (password !== confirmPassword)
          throw new Error("Passwords do not match");
        if (password.length < 12)
          throw new Error("Password must contain at least 12 characters");
        const d = await request("/api/auth/register", null, {
          method: "POST",
          body: JSON.stringify({ username, email, password }),
        });
        setMessage(d.message || "Account created. Signing you in…");
        onLogin(d.token, d.username || username);
      } else {
        const d = await request("/api/auth/login", null, {
          method: "POST",
          body: JSON.stringify({ username, password }),
        });
        onLogin(d.token, d.username || username);
      }
    } catch (e) {
      setError(e.message || "Unable to continue");
    } finally {
      setBusy(false);
    }
  }
  return (
    <div className="loginpage">
      <div className="loginvisual">
        <div className="brand">
          <div className="brandmark">
            <ThermometerSnowflake />
          </div>
          <div>
            <b>
              ColdChain <span>360</span>
            </b>
            <small>SUPPLY CHAIN CONTROL</small>
          </div>
        </div>
        <div className="hero">
          <div className="eyebrow">INTELLIGENT COLD-CHAIN OPERATIONS</div>
          <h1>
            Every degree.
            <br />
            <em>Every movement.</em>
            <br />
            Under control.
          </h1>
          <p>
            One connected workspace for inventory, batches, suppliers and
            warehouse operations.
          </p>
          <div className="herofoot">
            <span>
              <i />
              <span>SYSTEM WORKSPACE</span>
            </span>
            <span>SECURE ACCESS</span>
          </div>
        </div>
      </div>
      <div className="loginformside">
        <form className="loginform" onSubmit={submit}>
          <div className="lockicon">
            <ShieldCheck />
          </div>
          <small className="eyebrow">
            {mode === "register" ? "GET STARTED" : "WELCOME BACK"}
          </small>
          <h2>
            {mode === "register"
              ? "Create your workspace account"
              : "Sign in to your workspace"}
          </h2>
          <p>
            {mode === "register"
              ? "Register to access ColdChain 360 operations."
              : "Use your ColdChain 360 account credentials."}
          </p>
          {error && <div className="alert">{error}</div>}
          {message && <div className="successmessage">{message}</div>}
          <label>
            Username
            <input
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              autoComplete="username"
              minLength={3}
              maxLength={50}
              required
              placeholder="Choose a username"
            />
          </label>
          {mode === "register" && (
            <label>
              Email address
              <input
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                autoComplete="email"
                required
                placeholder="Enter your email"
              />
            </label>
          )}
          <label>
            Password
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              autoComplete={
                mode === "register" ? "new-password" : "current-password"
              }
              minLength={mode === "register" ? 12 : 1}
              required
              placeholder={
                mode === "register"
                  ? "At least 12 characters"
                  : "Enter password"
              }
            />
          </label>
          {mode === "register" && (
            <label>
              Confirm password
              <input
                type="password"
                value={confirmPassword}
                onChange={(e) => setConfirmPassword(e.target.value)}
                autoComplete="new-password"
                minLength={12}
                required
                placeholder="Re-enter your password"
              />
            </label>
          )}
          <button className="btn primary full" disabled={busy}>
            {busy
              ? mode === "register"
                ? "Creating account…"
                : "Signing in…"
              : mode === "register"
                ? "Create account"
                : "Sign in securely"}
          </button>
          <div className="authswitch">
            {mode === "register"
              ? "Already have an account?"
              : "New to ColdChain 360?"}{" "}
            <button
              type="button"
              onClick={() => {
                setMode(mode === "register" ? "login" : "register");
                setError("");
                setMessage("");
                setPassword("");
                setConfirmPassword("");
              }}
            >
              {mode === "register" ? "Sign in" : "Create an account"}
            </button>
          </div>
          {mode === "register" && (
            <div className="loginhint">
              The first account registered in a fresh database becomes the
              administrator. Later registrations receive standard user access.
            </div>
          )}
        </form>
      </div>
    </div>
  );
}

createRoot(document.getElementById("root")).render(<App />);
