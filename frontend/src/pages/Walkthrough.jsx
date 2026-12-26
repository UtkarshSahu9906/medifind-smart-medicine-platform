import { useState } from "react";
import { ArrowRight, Check, RotateCcw, Search } from "lucide-react";
import api from "../services/api";
import "./Walkthrough.css";

const steps = ["Find stock", "Place order", "Prepare order", "Assign delivery"];
const statuses = ["PENDING", "CONFIRMED", "PROCESSING", "READY_FOR_PICKUP"];
const sample = {
  medicineId: 12, medicineName: "Paracetamol", genericName: "Paracetamol",
  brand: "Example", strength: "500 mg", dosageForm: "Tablet",
  prescriptionRequired: false, city: "Bengaluru",
};
const stock = [
  { ...sample, pharmacyId: 4, pharmacyName: "Lakeview Pharmacy", address: "12 Lake Road", availableQuantity: 10, price: 18 },
  { ...sample, pharmacyId: 7, pharmacyName: "Green Cross Pharmacy", address: "6 Park Road", availableQuantity: 8, price: 21 },
];
const assignment = {
  assignmentId: 8, orderPharmacyId: 61, orderId: 42, pharmacyId: 4,
  pharmacyName: stock[0].pharmacyName, deliveryAgentId: 5,
  deliveryAgentName: "Asha", status: "ASSIGNED", distanceKm: 1.2,
};

function Trace({ path, body, response, label }) {
  return <aside className="trace">
    <h3>API request</h3>
    <code>{path}</code>
    {body && <pre>{JSON.stringify(body, null, 2)}</pre>}
    <h3>{label}</h3>
    <pre>{JSON.stringify(response, null, 2)}</pre>
  </aside>;
}

function LiveSearch() {
  const [keyword, setKeyword] = useState("paracetamol");
  const [result, setResult] = useState(null);
  const [busy, setBusy] = useState(false);

  async function search(event) {
    event.preventDefault();
    const term = keyword.trim();
    if (!term || busy) return;
    setBusy(true);
    setResult(null);
    try {
      const { data, status } = await api.get("/medicines/search", { params: { keyword: term }, timeout: 15000 });
      if (!Array.isArray(data)) throw new Error("Unexpected response");
      setResult({ term, data, status });
    } catch (error) {
      setResult({ term, status: error.response?.status, error: error.response?.data?.message || "Search unavailable. Check the API connection and retry." });
    } finally {
      setBusy(false);
    }
  }

  return <div className="flow-grid">
    <section>
      <h2>Check pharmacy stock</h2>
      <p>This sends a real request to Spring Boot. The search service checks its cache before querying inventory.</p>
      <form onSubmit={search}>
        <label htmlFor="keyword">Medicine name</label>
        <div className="controls">
          <input id="keyword" value={keyword} onChange={e => setKeyword(e.target.value)} required />
          <button className="primary" disabled={busy || !keyword.trim()}><Search size={17}/>{busy ? "Searching…" : "Search"}</button>
        </div>
      </form>
      <div aria-live="polite">
        {result?.error && <p role="alert">{result.error}</p>}
        {result?.data?.length === 0 && <p>No stock matched “{result.term}”. Select Sample order to explore checkout with example data.</p>}
        {result?.data?.map(item => <p key={item.pharmacyId + "-" + item.medicineId}>
          <strong>{item.medicineName} {item.strength}</strong> · {item.pharmacyName} · ₹{item.price} · {item.availableQuantity} in stock
        </p>)}
      </div>
    </section>
    <Trace path={'GET /api/medicines/search?keyword=' + encodeURIComponent(result?.term ?? keyword.trim())}
      label={result?.status ? 'HTTP ' + result.status : 'Response'}
      response={result ? result.data ?? result.error : "Run a search to see the response."}/>
  </div>;
}

function SampleOrder() {
  const [step, setStep] = useState(0);
  const [quantity, setQuantity] = useState(1);
  const [phase, setPhase] = useState(0);
  const [assigned, setAssigned] = useState(false);
  const total = Math.min(quantity, 10) * stock[0].price + Math.max(0, quantity - 10) * stock[1].price;
  const order = {
    medicines: [{ medicineId: sample.medicineId, quantity }],
    deliveryAddress: "15 Park Road, Bengaluru", deliveryLatitude: 12.9116, deliveryLongitude: 77.6389,
  };
  const traces = [
    { path: "GET /api/medicines/search?keyword=paracetamol", response: stock },
    { path: "POST /api/orders", body: order, response: { orderId: 42, status: "PENDING", totalAmount: total, deliveryAddress: order.deliveryAddress } },
    { path: "PATCH /api/admin/orders/42/status", body: { status: statuses[Math.min(phase + 1, 3)] }, response: statuses[Math.min(phase + 1, 3)] },
    { path: "POST /api/admin/delivery-assignments/61/assign", response: assignment },
  ];

  function reset() {
    setStep(0);
    setQuantity(1);
    setPhase(0);
    setAssigned(false);
  }

  return <>
    <ol className="steps">
      {steps.map((name, i) => <li key={name} aria-current={i === step ? "step" : undefined}>
        <span>{i < step || assigned ? <Check size={16}/> : i + 1}</span>{name}
      </li>)}
    </ol>
    <div className="flow-grid">
      <section>
        <small>{step < 2 ? "Customer" : "Admin"} · Sample data only</small>
        <h2>{["Compare pharmacy stock", "Review your order", "Prepare order #42", "Assign a delivery agent"][step]}</h2>
        {step === 0 && <>
          <p>Paracetamol 500 mg is available at two pharmacies. Try ordering more than ten units to see how stock is split.</p>
          {stock.map(item => <div className="stock" key={item.pharmacyId}><strong>{item.pharmacyName}</strong><span>{item.availableQuantity} available · ₹{item.price} each</span></div>)}
          <button className="primary" onClick={() => setStep(1)}>Choose quantity <ArrowRight size={16}/></button>
        </>}
        {step === 1 && <>
          <p>The customer sends a medicine ID, quantity and destination. The server selects pharmacies. The backend picks the pharmacy that can fill the most units, then repeats for the remainder.</p>
          <label htmlFor="qty">Paracetamol 500 mg · Units</label>
          <select id="qty" value={quantity} onChange={e => setQuantity(Number(e.target.value))}>
            {Array.from({ length: 18 }, (_, i) => <option key={i}>{i+1}</option>)}
          </select>
          <div className="stock">Lakeview Pharmacy <strong>{Math.min(10,quantity)} × ₹18</strong></div>
          {quantity > 10 && <div className="stock">Green Cross Pharmacy <strong>{quantity-10} × ₹21</strong></div>}
          <p>Medicine subtotal <strong>₹{total}</strong></p>
          <button className="primary" onClick={() => setStep(2)}>Create sample order <ArrowRight size={16}/></button>
        </>}
        {step === 2 && <>
          <p>Spring checks each status change. A pending order must pass through confirmation and processing before pickup.</p>
          <ol>{statuses.map((status,i) => <li key={status} className="stock">{status} {i <= phase && <Check size={18}/>}</li>)}</ol>
          <button className="primary" onClick={() => phase < 3 ? setPhase(phase+1) : setStep(3)}>
            {["Confirm order", "Start processing", "Mark ready for pickup", "Continue to delivery"][phase]}
          </button>
        </>}
        {step === 3 && <>
          <p>Order #42 is ready. Each pharmacy gets a separate pickup. For Lakeview, Spring compares available agents who have capacity.</p>
          <div className="stock">Asha · 1.2 km <strong>{assigned ? "Assigned" : "Available"}</strong></div>
          <div className="stock">Ravi · 2.8 km <strong>Available</strong></div>
          {assigned ? <p role="status">Asha was closest. Assignment #8 links her to Lakeview’s pickup{quantity > 10 ? ". Green Cross needs its own assignment" : ""}.</p> :
            <button className="primary" onClick={() => setAssigned(true)}>Assign nearest agent</button>}
        </>}
        <button className="restart" onClick={reset}><RotateCcw size={15}/> Start over</button>
      </section>
      <Trace {...traces[step]} label={step === 2 && phase < 3 || step === 3 && !assigned ? "Expected response" : "Sample response"}/>
    </div>
  </>;
}

export default function Walkthrough() {
  const [live, setLive] = useState(false);
  return <div className="walk">
    <div className="mode">
      <button aria-pressed={!live} onClick={() => setLive(false)}>Sample order</button>
      <button aria-pressed={live} onClick={() => setLive(true)}>Live search</button>
    </div>
    {live ? <LiveSearch/> : <SampleOrder/>}
  </div>;
}
