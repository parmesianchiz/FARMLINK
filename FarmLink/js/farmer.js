/* farmer.js - farmer dashboard, Add Product page, edit product, orders, messages */
function initFarmer(me) {
const root = document.getElementById("v-farmer");
const $ = (s, r = root) => r.querySelector(s);
const PAGE = 5;
let page = 0, selected = null, shown = [];
const mine = () => FL.products().filter(p => p.owner === me.email);

/* ---- two views: the dashboard and the Add Product page ---- */
function showView(v) {
  $("#fm-dash").classList.toggle("hidden", v !== "dash");
  $("#fm-addpage").classList.toggle("hidden", v !== "add");
  $("#fm-statspage").classList.toggle("hidden", v !== "stats");
  $("#fm-stockpage").classList.toggle("hidden", v !== "stock");
  // keep all 3 sidebar icons always visible and never removed
  root.querySelectorAll(".strip button[data-view]").forEach(b => {
    b.classList.remove("hidden");
    b.style.display = "";
    const on = b.dataset.view === v;
    b.classList.toggle("active", on);
    b.setAttribute("aria-current", on ? "page" : "false");
  });
  if (v === "stats" || v === "stock") refresh();
  window.scrollTo(0, 0);
}
FL.farmerDash = () => showView("dash");          // used by the tutorial
root.querySelectorAll(".strip button[data-view]").forEach(b => b.onclick = () => showView(b.dataset.view));
$("#fm-add").onclick = () => showView("add");
for (const prefix of ["fm-stat", "fm-stock"]) {
  $("#"+prefix+"-account").onclick = e => FL.userMenu(e.currentTarget, me);
  $("#"+prefix+"-bell").onclick = e => FL.bell(e.currentTarget);
  $("#"+prefix+"-help").onclick = () => FL.help("Farmer");
  $("#"+prefix+"-settings").onclick = () => FL.settings(me);
}
$("#ap-back").onclick = () => showView("dash");
let editMode = false;
function syncEditMode() {
  $("#fm-rows").closest(".box-tbl").classList.toggle("editing", editMode);
  $("#fm-edit").textContent = editMode ? "Done" : "Edit";
}
$("#fm-edit").onclick = () => { editMode = !editMode; syncEditMode(); };

$("#fm-welcome").textContent = "WELCOME, " + me.name.toUpperCase() + "!";
$("#fm-iu").onclick = e => FL.userMenu(e.currentTarget, me);
$("#fm-ib").onclick = e => FL.bell(e.currentTarget);
$("#fm-ii").onclick = () => FL.help("Farmer");
$("#fm-ig").onclick = () => FL.settings(me);
FL.messagesCard($("#fm-msgcard"), me);

/* orders belonging to this farmer that are not ready yet */
const myOrders = () => FL.orders().filter(o => o.items.some(i => i.owner === me.email) && [0, 1, 2].includes(FL.stageOf(o, me.email)));

/* ---- Active Orders: what a shop owner sees when someone buys from them ---- */
const ORDER_PREVIEW = 1;   // only this many orders show on the dashboard card; the rest open in "View all"
const peso = n => "₱" + Number(n || 0).toLocaleString("en-PH", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
const when = t => t ? new Date(+t).toLocaleString("en-US", { month: "short", day: "numeric", year: "numeric", hour: "numeric", minute: "2-digit" }) : "—";
const myItems = o => (o.items || []).filter(x => x.owner === me.email);
const myTotal = o => myItems(o).reduce((a, x) => a + x.price * x.qty, 0);
const stOf = o => FL.stageOf(o, me.email);
const isReady = o => stOf(o) === 3 || stOf(o) === -1 || stOf(o) === -2;   // finished: delivered, declined, or return/refund (kept in history only)
function shipOf(o) {   // delivery details saved with the order (older orders fall back to the buyer's saved profile)
  const s = o.ship || FL.get("fl_buyer_profile_" + o.buyer, null);
  if (!s || !(s.street || s.city || s.name)) return null;
  return { ...s, address: [s.street, s.barangay ? "Brgy. " + s.barangay : "", s.city, [s.province, s.postal].filter(Boolean).join(" ")].filter(Boolean).join(", ") };
}
function unitOf(x) { const p = FL.products().find(p => p.id === x.id); return p && p.unit ? "/" + p.unit : ""; }

function stLabel(o) { const s = stOf(o); return s === -2 ? ["Return / Refund", "ret"] : s === -1 ? ["Declined", "no"] : s === 0 ? ["New order", "new"] : s === 1 ? ["Packing", "pk"] : s === 2 ? ["Out for delivery", "pk"] : ["Delivered", "rdy"]; }
function actBtns(o, i) {   // new order -> Accept / Decline; then one button to move it to the next stage
  const s = stOf(o);
  if (s === 0) return `<button class="btn yes" data-act="accept" data-oi="${i}">Accept</button><button class="btn no" data-act="decline" data-oi="${i}">Decline</button>`;
  if (s === 1) return `<button class="btn" data-act="next" data-oi="${i}">Out for Delivery</button>`;
  if (s === 2) return `<button class="btn" data-act="next" data-oi="${i}">Mark as Delivered</button>`;
  return "";
}

/* compact card for the dashboard */
function orderCard(o, i) {
  const its = myItems(o), n = its.reduce((a, x) => a + x.qty, 0), s = shipOf(o), [lbl, cls] = stLabel(o);
  if (stOf(o) === 0) return `<div class="ord"><div class="ord-top"><b>${FL.esc(o.id)}</b><span class="ord-st new">New order</span></div>
    <div class="ord-time">${when(o.time)}</div>
    <div class="ord-new">🔔 You have a new order. Accept or decline it?</div>
    <div class="its" style="font-size:11px">${its.map(x => `<div>${FL.esc(x.name)} ×${x.qty}</div>`).join("")}</div>
    <div class="ord-meta"><span>${n} item${n === 1 ? "" : "s"}</span><b>${peso(myTotal(o))}</b></div>
    <div class="ord-btns">${actBtns(o, i)}</div></div>`;   // gist only: buyer details show after you accept
  return `<div class="ord"><div class="ord-top"><b>${FL.esc(o.id)}</b><span class="ord-st ${cls}">${lbl}</span></div>
    <div class="ord-time">${when(o.time)}</div>
    ${stOf(o) === 0 ? `<div class="ord-new">🔔 ${FL.esc(FL.nameOf(o.buyer))} placed a new order. Accept or decline it?</div>` : ""}
    <div class="who">${FL.avatarHTML(o.buyer, 22)}<span>${FL.esc(FL.nameOf(o.buyer))}</span></div>
    <div class="its">${its.slice(0, 2).map(x => `${FL.esc(x.name)} ×${x.qty}`).join(", ")}${its.length > 2 ? ` +${its.length - 2} more` : ""}</div>
    <div class="ord-meta"><span>${n} item${n === 1 ? "" : "s"} · ${FL.esc(o.pay || "—")}</span><b>${peso(myTotal(o))}</b></div>
    ${s && s.city ? `<div class="ord-meta"><span>📍 ${FL.esc(s.city)}${s.province ? ", " + FL.esc(s.province) : ""}</span></div>` : ""}
    <div class="ord-btns"><button class="btn gold" data-view-order="${i}">Details</button>${actBtns(o, i)}</div></div>`;
}

/* full order sheet: buyer, delivery address, payment, itemised list, totals */
function orderDetail(o, i) {
  const its = myItems(o), s = shipOf(o), all = o.items || [], other = all.length - its.length, [lbl, cls] = stLabel(o);
  const rows = its.map(x => `<tr><td>${FL.esc(x.name)}</td><td class="r">${peso(x.price)}${unitOf(x)}</td><td class="r">×${x.qty}</td><td class="r">${peso(x.price * x.qty)}</td></tr>`).join("");
  if (stOf(o) === 0) return `<div class="od" data-order="${i}">
    <div class="od-head"><div><b>${FL.esc(o.id)}</b><small>Placed ${when(o.time)}</small></div><span class="ord-st new">New order</span></div>
    <table class="od-tbl"><thead><tr><th>Item</th><th class="r">Price</th><th class="r">Qty</th><th class="r">Amount</th></tr></thead><tbody>${rows}</tbody>
      <tfoot><tr><td colspan="3" class="r">Your total</td><td class="r"><b>${peso(myTotal(o))}</b></td></tr></tfoot></table>
    <p class="muted" style="font-size:11px;margin:6px 0 0">Accept this order to see the buyer and delivery details.</p>
    <div class="od-act">${actBtns(o, i)}</div></div>`;
  return `<div class="od" data-order="${i}">
    <div class="od-head"><div><b>${FL.esc(o.id)}</b><small>Placed ${when(o.time)}</small></div><span class="ord-st ${cls}">${lbl}</span></div>
    ${FL.stepper(stOf(o))}
    <div class="od-grid">
      <div class="od-box"><h4>BUYER</h4><div class="who">${FL.avatarHTML(o.buyer, 30)}<span><b>${FL.esc(FL.nameOf(o.buyer))}</b><br><small>${FL.esc(o.buyer)}</small></span></div>${s && s.phone ? `<p>📞 ${FL.esc(s.phone)}</p>` : ""}</div>
      <div class="od-box"><h4>DELIVER TO</h4>${s ? `<p><b>${FL.esc(s.name || FL.nameOf(o.buyer))}</b><br>${FL.esc(s.address)}</p>` : `<p class="muted">No delivery address was saved with this order.</p>`}</div>
      <div class="od-box"><h4>PAYMENT</h4><p>${FL.esc(o.pay || "—")}<br><small>${/^Cash/i.test(o.pay || "") ? "Collect " + peso(myTotal(o)) + " on delivery" : "Paid by card"}</small></p></div>
    </div>
    <table class="od-tbl"><thead><tr><th>Item</th><th class="r">Price</th><th class="r">Qty</th><th class="r">Amount</th></tr></thead><tbody>${rows}</tbody>
      <tfoot>
        <tr><td colspan="3" class="r">Delivery Rider Fee <span class="ship-proto">(Prototype Sample)</span></td><td class="r">${peso(o.shippingFee != null ? o.shippingFee : 50)}</td></tr>
        <tr><td colspan="3" class="r">Your total</td><td class="r"><b>${peso(myTotal(o))}</b></td></tr>
      </tfoot></table>
    ${other > 0 ? `<p class="muted" style="font-size:11px;margin:4px 0 0">This order also has ${other} item${other === 1 ? "" : "s"} from other farmers (not shown).</p>` : ""}
    ${o.returnReq ? `<div class="stp-no" style="background:#f3e8ff;color:#6b21a8"><b>Return / Refund Reason:</b> ${FL.esc(o.returnReq.reason)}</div>` : ""}
    ${o.review ? `<div class="rev-box"><b>Buyer Rating:</b> <span class="rev-stars">${"★".repeat(o.review.stars)}${"☆".repeat(5 - o.review.stars)}</span> (${o.review.stars}/5)${o.review.comment ? `<p style="margin:4px 0 0;font-style:italic">"${FL.esc(o.review.comment)}"</p>` : ""}</div>` : ""}
    <div class="od-act">${stOf(o) === 3 ? `<span class="muted">✓ Delivered</span>` : stOf(o) === -2 ? `<span class="muted" style="color:#6b21a8">↩ Return / Refund Requested</span>` : stOf(o) === -1 ? `<span class="muted">✗ Declined</span>` : actBtns(o, i)}</div>
  </div>`;
}

const orderRows = () => FL.orders().map((o, i) => ({ o, i })).filter(({ o }) => myItems(o).length).reverse();   // newest first

/* Active Orders card: newest 1 only, then a "View all" button */
function renderOrders() {
  const box = $("#fm-olist"); if (!box) return;
  const active = orderRows().filter(({ o }) => !isReady(o));
  let html = active.slice(0, ORDER_PREVIEW).map(({ o, i }) => orderCard(o, i)).join("") || `<div class="bar">No active orders yet</div>`;
  if (active.length > ORDER_PREVIEW) html += `<button class="btn ord-more" data-viewall="1">View all ${active.length} orders ▸</button>`;
  else if (orderRows().length) html += `<button class="btn ord-more" data-viewall="1">View order history ▸</button>`;
  if (box._html !== html) { box._html = html; box.innerHTML = html; }
  $("#fm-pending").textContent = String(active.length);
  if (allModal && allModal.ov.isConnected) fillAll();
}

/* "View all" window with tabs: Active / Ready */
let allModal = null, allTab = "active";
function fillAll() {
  const rows = orderRows(), act = rows.filter(({ o }) => !isReady(o)), rdy = rows.filter(({ o }) => isReady(o));
  const list = allTab === "active" ? act : rdy;
  const body = allModal.el, keep = body.querySelector(".ord-all") ? body.querySelector(".ord-all").scrollTop : 0;
  body.innerHTML = `<div class="ord-tabs"><button class="${allTab === "active" ? "on" : ""}" data-tab="active">Active (${act.length})</button><button class="${allTab === "ready" ? "on" : ""}" data-tab="ready">Done (${rdy.length})</button></div>
    <div class="ord-all">${list.map(({ o, i }) => orderDetail(o, i)).join("") || `<p class="muted" style="text-align:center;padding:18px">${allTab === "active" ? "No active orders right now." : "No delivered or declined orders yet."}</p>`}</div>`;
  body.querySelector(".ord-all").scrollTop = keep;
}
function openAll(tab) {
  allTab = tab || "active";
  allModal = FL.modal("ORDERS", "", true);
  allModal.ov.classList.add("ord-modal");
  fillAll();
  allModal.el.onclick = e => { const t = e.target.closest("[data-tab]"); if (t) { allTab = t.dataset.tab; fillAll(); } else orderAction(e); };
}
function openOne(i) {
  const o = FL.orders()[i]; if (!o) return;
  const m = FL.modal("ORDER DETAILS", orderDetail(o, i), true);
  m.ov.classList.add("ord-modal");
  m.el.onclick = e => { orderAction(e); const o2 = FL.orders()[i]; if (o2 && e.target.closest("[data-act]")) m.el.innerHTML = orderDetail(o2, i); };
}
function orderAction(e) {
  const b = e.target.closest("[data-act]");
  if (!b) return;
  const all = FL.orders(), o = all[+b.dataset.oi]; if (!o) return;
  const cur = FL.stageOf(o, me.email), act = b.dataset.act; let n = cur;
  if (act === "accept" && cur === 0) n = 1;
  else if (act === "decline" && cur === 0) {
    if (!confirm("Decline this order? The stock will be returned.")) return;
    n = -1;
    const prods = FL.products();   // give the declined items back to stock
    myItems(o).forEach(x => { const p = prods.find(p => p.id === x.id); if (p) p.stock = Number(p.stock || 0) + x.qty; });
    FL.saveProducts(prods);
  }
  else if (act === "next" && cur >= 1 && cur < 3) n = cur + 1;
  else return;
  o.stage = o.stage || {}; o.stage[me.email] = n;
  o.ready = o.ready || []; if (n === 3 && !o.ready.includes(me.email)) o.ready.push(me.email);
  FL.set("fl_orders", all); refresh();
}
$("#fm-olist").onclick = e => {
  if (e.target.closest("[data-viewall]")) return openAll("active");
  const v = e.target.closest("[data-view-order]"); if (v) return openOne(+v.dataset.viewOrder);
  orderAction(e);
};
setInterval(renderOrders, 2000);   // new orders from buyers show up without reloading
window.addEventListener("storage", renderOrders);

function refresh() {
  // category filter keeps in sync with custom categories
  const ct = $("#fm-ct"), keep = ct.value;
  const customCats = [...new Set(mine().map(p => p.category).filter(c => c && !FL.CATS.some(x => x.toLowerCase() === c.toLowerCase())))].sort((a,b) => a.localeCompare(b));
  ct.innerHTML = "<option value=''>Category</option>" +
    FL.CATS.map(c => `<option value="${FL.esc(c)}">${FL.esc(c)}</option>`).join("") +
    customCats.map(c => `<option value="${FL.esc(c)}">${FL.esc(c)}</option>`).join("") +
    "<option value='__other'>Other…</option>";
  ct.value = [...FL.CATS, ...customCats, "__other"].includes(keep) ? keep : "";
  const customCat = "";
  const q = $("#fm-q").value.trim().toLowerCase(), st = $("#fm-st").value, cat = ct.value;
  const all = mine().filter(p => (!q || p.name.toLowerCase().includes(q)) &&
    (!st || (st === "Active") === p.active) &&
    (!cat || (cat === "__other" ? !FL.CATS.some(c => c.toLowerCase() === p.category.toLowerCase()) : p.category === cat)));
  const pages = Math.max(1, Math.ceil(all.length / PAGE));
  page = Math.max(0, Math.min(page, pages - 1));
  shown = all.slice(page * PAGE, page * PAGE + PAGE);
  $("#fm-rows").innerHTML = shown.map(p => `<tr data-id="${p.id}" class="${p.id === selected ? "sel" : ""}">
    <td>${p.img ? `<img class="thumb" src="${p.img}">` : `<span class="thumb" style="background:${FL.COLORS[p.category] || "#8da58a"}"></span>`}</td>
    <td>${FL.esc(p.name)}</td><td><span class="pill cat">${FL.esc(p.category)}</span></td>
    <td>₱${+p.price}/${p.unit}</td><td class="${Number(p.stock) <= 0 ? "stock-zero" : ""}">${p.stock}</td><td>${Number(p.stock) <= 0 ? `<span class="pill Out">Out of stock</span>` : `<span class="pill ${p.active ? "Active" : "Draft"}">${p.active ? "Active" : "Draft"}</span>`}</td>
    <td class="col-act"><div class="row-act"><button class="btn gold" type="button" data-act="change">Change</button><button class="btn danger" type="button" data-act="remove">Remove</button></div></td></tr>`).join("")
    || `<tr style="cursor:default"><td colspan="${editMode ? 7 : 6}">No products yet. Click “+ Add Product”.</td></tr>`;
  $("#fm-pg").textContent = page + 1;
  $("#fm-prev").disabled = page <= 0; $("#fm-next").disabled = page >= pages - 1;

  const orders = FL.orders();
  const sales = orders.reduce((s, o) => s + o.items.filter(i => i.owner === me.email).reduce((a, i) => a + i.price * i.qty, 0), 0);
  $("#fm-sales").textContent = "P " + sales.toLocaleString("en-PH", { minimumFractionDigits: 2 });
  $("#fm-active").textContent = mine().filter(p => p.active).length;
  const po = myOrders();
  $("#fm-pending").textContent = String(po.length);
  renderOrders();

  // Statistics dashboard: all values are derived from the current farmer's listings and orders.
  const products = mine(), ownedOrders = orders.filter(o => (o.items || []).some(i => i.owner === me.email));
  const soldItems = ownedOrders.flatMap(o => (o.items || []).filter(i => i.owner === me.email));
  const soldUnits = soldItems.reduce((n, i) => n + Number(i.qty || 0), 0);
  const remaining = products.reduce((n, p) => n + Number(p.stock || 0), 0);
  const low = products.filter(p => Number(p.stock || 0) > 0 && Number(p.stock || 0) <= 5).length;
  const stat = (id, value) => { const el = $("#" + id); if (el) el.textContent = value; };
  stat("fm-stat-sales", "₱" + sales.toLocaleString("en-PH", {minimumFractionDigits:2, maximumFractionDigits:2}));
  stat("fm-stat-active", products.filter(p => p.active).length);
  stat("fm-stat-pending", po.length);
  stat("fm-stat-orders", ownedOrders.length);
  stat("fm-stat-sold", soldUnits);
  stat("fm-stat-stock", remaining);
  stat("fm-stat-low", low);
  const soldByProduct = {};
  soldItems.forEach(i => { const k = i.id; soldByProduct[k] = soldByProduct[k] || {name:i.name, qty:0, amount:0}; soldByProduct[k].qty += Number(i.qty||0); soldByProduct[k].amount += Number(i.price||0)*Number(i.qty||0); });
  const top = Object.values(soldByProduct).sort((a,b)=>b.amount-a.amount).slice(0,6);
  const maxSale = Math.max(1, ...top.map(x=>x.amount));

  // Six-month sales trend, calculated from this farmer's order items.
  const now = new Date(), months = [];
  for (let offset = 5; offset >= 0; offset--) {
    const d = new Date(now.getFullYear(), now.getMonth() - offset, 1);
    months.push({ key: d.getFullYear()+"-"+d.getMonth(), label: d.toLocaleDateString("en-PH",{month:"short"}), amount: 0 });
  }
  const monthMap = new Map(months.map(x => [x.key, x]));
  ownedOrders.forEach(o => {
    const d = new Date(Number(o.time || 0));
    if (!Number.isFinite(d.getTime())) return;
    const itemTotal = (o.items || []).filter(i => i.owner === me.email).reduce((n,i)=>n+Number(i.price||0)*Number(i.qty||0),0);
    const bucket = monthMap.get(d.getFullYear()+"-"+d.getMonth());
    if (bucket) bucket.amount += itemTotal;
  });
  const trend = $("#fm-stat-trend"), maxMonth = Math.max(1,...months.map(x=>x.amount));
  if (trend) trend.innerHTML = months.map(x => `<div class="fm-trend-col"><div class="fm-trend-value">${x.amount ? "₱"+Math.round(x.amount).toLocaleString("en-PH") : "—"}</div><div class="fm-trend-track"><div class="fm-trend-bar" style="height:${Math.max(x.amount ? 7 : 2, x.amount/maxMonth*100)}%"></div></div><small>${x.label}</small></div>`).join("");

  const insights = $("#fm-stat-insights");
  if (insights) {
    const best = top[0], readyCount = ownedOrders.filter(o => FL.stageOf(o, me.email) === 3).length;
    const avg = ownedOrders.length ? sales / ownedOrders.length : 0;
    const out = products.filter(p=>Number(p.stock||0)===0).length;
    const messages = [
      {label:"Average order value",value:"₱"+avg.toLocaleString("en-PH",{minimumFractionDigits:2,maximumFractionDigits:2}),tone:""},
      {label:"Orders delivered",value:String(readyCount),tone:""},
      {label:"Best seller",value:best ? best.name : "No sales yet",tone:""},
      {label:"Out of stock",value:String(out),tone:out ? "warn" : ""}
    ];
    insights.innerHTML = messages.map(x=>`<div class="fm-insight-row"><span>${FL.esc(x.label)}</span><b class="${x.tone}">${FL.esc(x.value)}</b></div>`).join("");
  }
  const productBox = $("#fm-stat-products");
  if (productBox) productBox.innerHTML = top.length ? top.map(x=>`<div class="fm-stat-row"><span>${FL.esc(x.name)} · ${x.qty} sold</span><b>₱${x.amount.toLocaleString("en-PH",{minimumFractionDigits:2})}</b><div class="fm-stat-track"><div class="fm-stat-fill" style="width:${Math.max(3,x.amount/maxSale*100)}%"></div></div></div>`).join("") : '<p class="muted">No sales yet. Your sales summary will appear here after buyers place orders.</p>';
  const invBox = $("#fm-stat-inventory");
  if (invBox) invBox.innerHTML = `<div class="fm-stat-row"><span>Active products</span><b>${products.filter(p=>p.active).length}</b></div><div class="fm-stat-row"><span>Draft products</span><b>${products.filter(p=>!p.active).length}</b></div><div class="fm-stat-row"><span>Low stock (1–5)</span><b>${low}</b></div><div class="fm-stat-row"><span>Out of stock</span><b>${products.filter(p=>Number(p.stock||0)===0).length}</b></div>`;

  // Remaining stock and recent purchasers for this farmer.
  stat("fm-stock-count", products.length);
  stat("fm-stock-units", remaining);
  const purchaserOrders = ownedOrders.slice().sort((a,b)=>Number(b.time||0)-Number(a.time||0));
  const purchaserEmails = [...new Set(purchaserOrders.map(o=>o.buyer).filter(Boolean))];
  stat("fm-stock-buyers-count", purchaserEmails.length);
  const stockRows = $("#fm-stock-rows");
  if (stockRows) stockRows.innerHTML = products.length ? products.slice().sort((a,b)=>Number(a.stock||0)-Number(b.stock||0)).map(p=>{
    const n=Number(p.stock||0), level=n===0?"Out of stock":n<=5?"Low stock":"Available", cls=n===0?"out":n<=5?"low":"";
    return `<tr><td>${FL.esc(p.name)}</td><td>${FL.esc(p.category)}</td><td>₱${Number(p.price).toFixed(2)}/${FL.esc(p.unit)}</td><td>${n}</td><td><span class="fm-stock-level ${cls}">${level}</span></td></tr>`;
  }).join("") : '<tr><td colspan="5">No products listed yet.</td></tr>';
  const buyersBox = $("#fm-purchasers");
  if (buyersBox) buyersBox.innerHTML = purchaserOrders.length ? purchaserOrders.slice(0,10).map(o=>{
    const items=(o.items||[]).filter(i=>i.owner===me.email), qty=items.reduce((n,i)=>n+Number(i.qty||0),0), amount=items.reduce((n,i)=>n+Number(i.price||0)*Number(i.qty||0),0);
    const when=o.time?new Date(o.time).toLocaleString("en-PH",{dateStyle:"medium",timeStyle:"short"}):"Date unavailable";
    return `<div class="fm-purchaser"><strong>${FL.esc(FL.nameOf(o.buyer||"Unknown buyer"))}</strong><small>${FL.esc(o.id)} · ${qty} item units · ${when}</small><b>₱${amount.toLocaleString("en-PH",{minimumFractionDigits:2})}</b></div>`;
  }).join("") : '<p class="muted">No purchasers yet. Buyer orders will appear here.</p>';
  syncAddCats();
}
$("#fm-rows").onclick = e => {
  const tr = e.target.closest("tr[data-id]"); if (!tr) return;
  const id = +tr.dataset.id, btn = e.target.closest("button[data-act]");
  if (btn && btn.dataset.act === "change") {          // Change: opens the same edit form as before
    const p = FL.products().find(x => x.id === id); if (p) { selected = id; openEdit(p); }
    return;
  }
  if (btn && btn.dataset.act === "remove") {          // Remove: deletes the product from the list
    const p = FL.products().find(x => x.id === id); if (!p) return;
    if (!confirm(`Remove "${p.name}" from your listings?\nThis cannot be undone.`)) return;
    FL.saveProducts(FL.products().filter(x => x.id !== id));
    if (selected === id) selected = null;
    refresh();
    return;
  }
  selected = id; refresh();
};
["q", "st"].forEach(i => $("#fm-" + i).addEventListener("input", () => { page = 0; refresh(); }));
const otherFilter = $("#fm-other-pop"), otherFilterInput = $("#fm-other-cat");
$("#fm-ct").addEventListener("change", () => {
  if ($("#fm-ct").value === "__other") {
    otherFilter.classList.remove("hidden"); otherFilterInput.value = ""; otherFilterInput.focus();
  } else { otherFilter.classList.add("hidden"); page = 0; refresh(); }
});
otherFilterInput.addEventListener("keydown", e => {
  if (e.key === "Enter") {
    e.preventDefault(); const value = FL.normCat(otherFilterInput.value);
    if (!value) return FL.info("Custom Category", "Please type a category name first.");
    const option = [...$("#fm-ct").options].find(o => o.value.toLowerCase() === value.toLowerCase());
    if (!option) $("#fm-ct").add(new Option(value, value));
    $("#fm-ct").value = value; otherFilter.classList.add("hidden"); page = 0; refresh();
  } else if (e.key === "Escape") { otherFilter.classList.add("hidden"); $("#fm-ct").value = ""; refresh(); }
});
otherFilter.addEventListener("mousedown", e => e.stopPropagation());
document.addEventListener("click", e => { if (!e.target.closest(".fm-filter-category")) otherFilter.classList.add("hidden"); });
$("#fm-prev").onclick = () => { page--; refresh(); };
$("#fm-next").onclick = () => { page++; refresh(); };

const todayStr = () => { const d = new Date(); return String(d.getMonth() + 1).padStart(2, "0") + "/" + String(d.getDate()).padStart(2, "0") + "/" + d.getFullYear(); };
const isoToday = () => { const d = new Date(); return d.getFullYear() + "-" + String(d.getMonth() + 1).padStart(2, "0") + "-" + String(d.getDate()).padStart(2, "0"); };
const isoToUs = v => { const m = /^(\d{4})-(\d{2})-(\d{2})$/.exec(v || ""); return m ? m[2] + "/" + m[3] + "/" + m[1] : todayStr(); };
const unitLabel = u => (FL.UNITS.find(x => x[0] === u) || [u, "Per " + u])[1];

/* ======================================================================== Add Product page ======================================================================== */
const A = i => $("#ap-" + i);
const MAX_IMGS = 12;
const slots = [];     // any number of pictures (data URLs) up to MAX_IMGS; the first one is the main photo
let slotTarget = -1;  // -1 = add a new picture, otherwise replace that index

A("u").innerHTML = FL.UNITS.map(u => `<option value="${u[0]}">${u[1]}</option>`).join("");

/* category list: prompt, every known category, then "Others" (typed in the box that appears) */
function syncAddCats() {
  const sel = A("c"), keep = sel.value, cats = FL.allCats();
  sel.innerHTML = "<option value=''>Select Category...</option>" + cats.map(c => `<option>${FL.esc(c)}</option>`).join("") + "<option value='__o'>Other</option>";
  sel.value = keep === "__o" || cats.includes(keep) ? keep : "";
}
const addCategory = () => {
  const v = A("c").value;
  return v === "__o" ? FL.normCat(A("co").value) : (v || null);
};

function paintSlots() {
  const tiles = slots.map((img, i) => `<div class="slot ${i === 0 ? "big" : ""}" data-i="${i}" style="background-image:url(${img})">
    ${i === 0 ? `<em class="main-tag">Main</em>` : ""}<button class="x" type="button" data-x="${i}" title="Remove">×</button></div>`);
  if (slots.length < MAX_IMGS) tiles.push(slots.length === 0
    ? `<div class="slot big" data-i="-1"><span>📷<br>Drag &amp; Drop or<br>Click to Upload</span></div>`
    : `<div class="slot add" data-i="-1" title="Add more pictures"><span class="plus">+</span></div>`);
  A("slots").innerHTML = tiles.join("");
}
const toData = f => new Promise(res => FL.imgToData(f, res));
async function addFiles(files, replaceAt = -1) {
  const list = [...files].filter(f => f && f.type.startsWith("image/"));
  for (const f of list) {                       // processed in order so pictures keep the order they were picked
    const d = await toData(f); if (!d) continue;
    if (replaceAt >= 0 && replaceAt < slots.length) { slots[replaceAt] = d; replaceAt = -1; }
    else if (slots.length < MAX_IMGS) slots.push(d);
  }
  paintSlots(); updatePreview();
}
A("slots").onclick = e => {
  const x = e.target.closest("[data-x]");
  if (x) { slots.splice(+x.dataset.x, 1); paintSlots(); updatePreview(); return; }
  const s = e.target.closest(".slot"); if (!s) return;
  slotTarget = +s.dataset.i; A("file").value = ""; A("file").click();
};
A("slots").oncontextmenu = e => {                 // right-click removes a picture
  const s = e.target.closest(".slot"); if (!s || +s.dataset.i < 0) return;
  e.preventDefault(); slots.splice(+s.dataset.i, 1); paintSlots(); updatePreview();
};
A("file").onchange = e => addFiles(e.target.files, slotTarget);
A("slots").ondragover = e => { e.preventDefault(); };
A("slots").ondrop = e => { e.preventDefault(); addFiles(e.dataTransfer.files); };   // drop many pictures at once
const realSlots = () => slots.slice();

/* live preview (right side) */
function updatePreview() {
  const imgs = realSlots();
  const name = A("n").value.trim(), cat = (A("c").value === "__o" ? A("co").value.trim() : A("c").value);
  $("#pv-t").textContent = name ? name.toUpperCase() : "PRODUCT NAME";
  const ph = $("#pv-ph");
  if (imgs[0]) { ph.style.background = `url("${imgs[0]}") center/cover`; ph.textContent = ""; }
  else { ph.style.background = `linear-gradient(135deg,${cat ? (FL.COLORS[cat] || "#8da58a") : "#c8c8c8"},#00000055)`; ph.textContent = name ? name[0].toUpperCase() : ""; }
  $("#pv-by").textContent = "Produced by: " + me.name;
  $("#pv-d").textContent = A("d").value.trim() || "[Product Description]";
  const price = parseFloat(A("pr").value) || 0;
  $("#pv-p").textContent = "₱" + price.toFixed(2) + " / " + unitLabel(A("u").value).toLowerCase();
}
["n", "d", "pr", "co"].forEach(i => A(i).addEventListener("input", updatePreview));
["c", "u"].forEach(i => A(i).addEventListener("change", () => { A("co").classList.toggle("hidden", A("c").value !== "__o"); updatePreview(); }));

/* stock quantity - / + buttons */
const stockNum = el => { const n = parseInt(el.value.trim(), 10); return Number.isNaN(n) ? 0 : n; };
A("minus").onclick = () => A("s").value = Math.max(0, stockNum(A("s")) - 1);
A("plus").onclick = () => A("s").value = stockNum(A("s")) + 1;

/* the red message disappears as soon as the farmer edits the form again */
$("#fm-addpage .ap-form").addEventListener("input", () => A("em").textContent = "");
$("#fm-addpage .ap-form").addEventListener("change", () => A("em").textContent = "");
[A("minus"), A("plus")].forEach(b => b.addEventListener("click", () => A("em").textContent = ""));

function resetForm() {
  A("n").value = A("d").value = A("pr").value = A("s").value = A("co").value = "";
  A("co").classList.add("hidden");
  syncAddCats(); A("c").value = "";
  A("u").selectedIndex = 0;
  A("date").value = isoToday();
  slots.length = 0; paintSlots();
  A("em").textContent = "";
  updatePreview();
}

function publish(live) {
  const E = t => A("em").textContent = t;
  E("");
  const name = A("n").value.trim(); if (!name) return E("Please enter a product name.");
  const category = addCategory();
  if (!category) return E(A("c").value === "__o" ? 'Please type the name of your category (not just "Others").' : "Please select a category.");
  const price = parseFloat(A("pr").value.replace("₱", "").replace(/,/g, ""));
  if (!(price > 0)) return E("Please enter a valid price (numbers only).");
  const sv = A("s").value.trim(), stock = Number(sv);
  if (sv === "" || !Number.isInteger(stock) || stock < 0) return E("Please enter a valid stock quantity (whole number).");
  const imgs = realSlots().filter(Boolean);
  const all = FL.products();
  all.unshift({ id: Date.now(), owner: me.email, date: isoToUs(A("date").value), name, category,
    description: A("d").value.trim(), price, unit: A("u").value, stock, active: live, img: imgs[0] || null, imgs });
  if (!FL.saveProducts(all)) return E("The browser storage is full. Try smaller or fewer pictures.");
  FL.info("FarmLink", live ? "Your listing is now live in the marketplace." : "Saved as draft.");
  resetForm(); page = 0; refresh(); showView("dash");
}
A("pub").onclick = () => publish(true);
A("draft").onclick = () => publish(false);

/* ======================================================================== Edit product ======================================================================== */
function openEdit(p) {
  const m = FL.modal("EDIT PRODUCT", `<p class="muted" style="margin:-4px 0 12px">Update the details of this listing, or remove it.</p>
    <div class="formrow">
      <div class="pv"><label class="cap" style="margin-top:0">Main Photo</label><div id="pp"></div>
        <button class="btn" id="chg">Change Main Photo</button>
        <button class="btn" id="addph">Add More Photos</button>
        <button class="btn danger" id="rmv">Remove Photo</button><input type="file" id="file" accept="image/*" class="hidden"><input type="file" id="more" accept="image/*" multiple class="hidden"></div>
      <div style="flex:1">
        <label class="cap" style="margin-top:0">Product Name</label><input class="fld" id="n" placeholder="Product name">
        <label class="cap">Category</label><select class="fld" id="c"></select>
        <input class="fld hidden" id="co" maxlength="16" placeholder="Type category..." style="margin-top:6px">
        <label class="cap">Description</label><textarea class="fld" id="d" placeholder="Farming methods, product history, storage advice..."></textarea>
        <div class="row2"><div><label class="cap">Price (₱)</label><input class="fld" id="pr" placeholder="0.00"></div>
          <div><label class="cap">Unit of Measure</label><select class="fld" id="u"></select></div></div>
        <div class="row2"><div><label class="cap">Stock Quantity</label><div class="qtyrow"><button class="btn" id="mn" type="button" aria-label="Less">−</button><input class="fld" id="s" placeholder="Quantity"><button class="btn" id="pl" type="button" aria-label="More">+</button></div></div>
          <div><label class="cap">Status</label><select class="fld" id="a"><option value="1">Active</option><option value="0">Draft</option></select></div></div>
      </div></div>
    <div class="err" id="em"></div>
    <div class="btns"><button class="btn danger" id="del" style="margin-right:auto">Delete Product</button>
      <button class="btn sage" id="cn">Cancel</button><button class="btn" id="sv">SAVE CHANGES</button></div>`, true);
  const g = i => $(i, m.el);
  let imgs = (p.imgs && p.imgs.length ? p.imgs : (p.img ? [p.img] : [])).slice(), imgChanged = false;
  const paint = () => { g("#pp").innerHTML = FL.photo({ img: imgs[0] || null, name: p.name, category: g("#c").value }) + (imgs.length > 1 ? `<small class="muted">${imgs.length} photos</small>` : ""); };
  g("#c").innerHTML = FL.allCats().map(c => `<option>${FL.esc(c)}</option>`).join("") + "<option value='__o'>Other</option>";
  g("#u").innerHTML = FL.UNITS.map(u => `<option value="${u[0]}">${u[1]}</option>`).join("");
  g("#n").value = p.name; g("#d").value = p.description || ""; g("#pr").value = +p.price;
  g("#s").value = p.stock; g("#u").value = p.unit; g("#a").value = p.active ? "1" : "0";
  g("#c").value = p.category;
  g("#c").onchange = () => { g("#co").classList.toggle("hidden", g("#c").value !== "__o"); paint(); };
  g("#mn").onclick = () => g("#s").value = Math.max(0, stockNum(g("#s")) - 1);
  g("#pl").onclick = () => g("#s").value = stockNum(g("#s")) + 1;
  g("#chg").onclick = () => g("#file").click();
  g("#file").onchange = e => { const f = e.target.files[0]; if (f) FL.imgToData(f, d => { if (d) { imgs[0] = d; imgChanged = true; g("#em").textContent = ""; paint(); } else g("#em").textContent = "That file is not a picture."; }); };
  g("#addph").onclick = () => { g("#more").value = ""; g("#more").click(); };
  g("#more").onchange = async e => { for (const f of [...e.target.files]) { if (imgs.length >= MAX_IMGS) break; const d = await toData(f); if (d) { imgs.push(d); imgChanged = true; } } paint(); };
  g("#rmv").onclick = () => { imgs.shift(); imgChanged = true; paint(); };
  g("#cn").onclick = m.close;
  g("#del").onclick = () => {
    if (!confirm(`Delete "${p.name}" from your listings?\nThis cannot be undone.`)) return;
    FL.saveProducts(FL.products().filter(x => x.id !== p.id)); selected = null; m.close(); refresh();
  };
  g("#sv").onclick = () => {
    const E = t => g("#em").textContent = t;
    const name = g("#n").value.trim(); if (!name) return E("Please enter a product name.");
    const cat = g("#c").value === "__o" ? FL.normCat(g("#co").value) : g("#c").value;
    if (!cat) return E("Please type the name of your category.");
    const price = parseFloat(g("#pr").value.replace("₱", "").replace(/,/g, ""));
    if (!(price > 0)) return E("Please enter a valid price (numbers only).");
    const sv = g("#s").value.trim(), stock = Number(sv);
    if (sv === "" || !Number.isInteger(stock) || stock < 0) return E("Please enter a valid stock quantity (whole number).");
    const data = { name, category: cat, description: g("#d").value.trim(), price, unit: g("#u").value, stock, active: g("#a").value === "1" };
    if (imgChanged) { data.img = imgs[0] || null; data.imgs = imgs; }
    const all = FL.products();
    Object.assign(all.find(x => x.id === p.id), data);
    if (!FL.saveProducts(all)) return E("The browser storage is full. Try a smaller picture.");
    m.close(); refresh();
  };
  paint();
}

resetForm();
refresh();
showView("dash");
window.addEventListener("storage", refresh);
}
