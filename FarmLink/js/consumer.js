/* consumer.js - buyer marketplace, cart, checkout, orders, messages */
function initConsumer(me) {
const $ = (s, r = document.getElementById("v-consumer")) => r.querySelector(s);
const cartKey = "fl_cart_" + me.email;
const getCart = () => FL.get(cartKey, {});          // { productId: qty }
const setCart = c => FL.set(cartKey, c);
const selectionKey = "fl_cart_selected_" + me.email;
const getSelected = () => FL.get(selectionKey, {});
const setSelected = s => FL.set(selectionKey, s);
const isBuiltInCategory = c => FL.CATS.some(x => x.toLowerCase() === String(c || "").toLowerCase());
const money = FL.peso;

$("#cs-iu").onclick = e => FL.userMenu(e.currentTarget, me);
$("#cs-ib").onclick = e => FL.bell(e.currentTarget);
$("#cs-ii").onclick = () => FL.help("Buyer");
$("#cs-ig").onclick = () => FL.settings(me);
$("#cs-ic").onclick = openCart;
FL.messagesCard($("#cs-msgcard"), me);

/* marketplace grid */
function render() {
  const ct = $("#cs-ct"), keep = ct.value;
  ct.innerHTML = "<option value=''>All Categories</option>" + FL.CATS.map(c => `<option value="${FL.esc(c)}">${FL.esc(c)}</option>`).join("") + "<option value='__other'>Other</option>";
  ct.value = [...FL.CATS, "__other"].includes(keep) ? keep : "";
  const q = $("#cs-q").value.trim().toLowerCase();
  const lo = +$("#cs-mn").value, hi = +$("#cs-mx").value, mn = Math.min(lo, hi), top = Math.max(lo, hi);
  const mx = top >= 300 ? Infinity : top;          // slider at its far end = no upper limit
  $("#cs-prl").textContent = `₱${mn} - ₱${top}${top >= 300 ? "+" : ""}`;
  const all = FL.products().filter(p => p.active);
  const list = all.filter(p => (!q || p.name.toLowerCase().includes(q)) &&
    (!ct.value || (ct.value === "__other" ? !isBuiltInCategory(p.category) : p.category === ct.value)) && p.price >= mn && p.price <= mx);
  $("#cs-grid").innerHTML = list.map(p => `<div class="pc" data-open="${p.id}" tabindex="0" role="group" aria-label="Product card: ${FL.esc(p.name)}. Activate to view details.">
    <div class="pc-photo ${p.stock <= 0 ? "soldout" : ""}">${FL.photo(p)}${p.stock <= 0 ? `<span class="oos-badge">OUT OF STOCK</span>` : ""}</div><b>${FL.esc(p.name)}</b>
    <span style="font-weight:700;font-size:13px">₱${(+p.price).toFixed(2)} / ${FL.esc(p.unit)}</span>
    <span class="muted">by ${FL.esc(FL.nameOf(p.owner))}</span>
    <button class="btn gold" data-add="${p.id}" ${p.stock <= 0 ? "disabled" : ""}>${p.stock <= 0 ? "OUT OF STOCK" : "ADD TO CART"}</button>
    <span class="muted">${p.stock <= 0 ? "Sold out · Click to view details" : p.stock + " available · Click to view details"}</span></div>`).join("")
    || `<div>${all.length ? "No products found." : "No products available yet."}</div>`;
  orders();
}
["ct", "mn", "mx"].forEach(i => $("#cs-" + i).addEventListener("input", render));

/* search with suggestions: up to 4 matching products, with photo and price */
function showSug() {
  const q = $("#cs-q").value.trim().toLowerCase(), box = $("#cs-sug");
  const hits = q ? FL.products().filter(p => p.active && p.name.toLowerCase().includes(q)).slice(0, 4) : [];
  box.innerHTML = hits.map(p => `<div data-id="${p.id}">${FL.photo(p)}<span><b style="color:var(--dark)">${FL.esc(p.name)}</b><br>₱${(+p.price).toFixed(2)} / ${p.unit}</span></div>`).join("");
  box.classList.toggle("hidden", !hits.length);
}
$("#cs-q").addEventListener("input", () => { render(); showSug(); });
$("#cs-sug").onclick = e => {
  const d = e.target.closest("[data-id]"); if (!d) return;
  const p = FL.products().find(x => x.id === +d.dataset.id); if (!p) return;
  $("#cs-q").value = p.name; $("#cs-sug").classList.add("hidden"); render();
};
/* Price Range button opens a small panel with Min and Max sliders */
$("#cs-prbtn").onclick = () => $("#cs-pop").classList.toggle("hidden");
document.addEventListener("click", e => {
  if (!e.target.closest(".sbox")) $("#cs-sug").classList.add("hidden");
  if (!e.target.closest(".prw")) $("#cs-pop").classList.add("hidden");
});
function addProductToCart(p, button, quantity = 1) {
  if (!p || !p.active) return;
  quantity = Math.max(1, Math.floor(Number(quantity) || 1));
  const c = getCart(), current = Number(c[p.id] || 0);
  if (current + quantity > Number(p.stock || 0)) {
    if (button) {
      const old = button.textContent;
      button.textContent = p.stock <= 0 ? "OUT OF STOCK" : "MAX IN CART";
      setTimeout(() => { if (button.isConnected) button.textContent = old; }, 1200);
    }
    return;
  }
  c[p.id] = current + quantity;
  setCart(c);
  const selected = getSelected(); selected[p.id] = true; setSelected(selected);
  if (button) {
    const old = button.textContent;
    button.textContent = "ADDED TO CART";
    setTimeout(() => { if (button.isConnected) button.textContent = old; }, 1200);
  }
}

const productImgs = p => (p.imgs && p.imgs.length ? p.imgs : (p.img ? [p.img] : []));
function galleryHTML(p) {
  const imgs = productImgs(p), many = imgs.length > 1;
  return `<div class="gallery"><div class="gallery-main ${Number(p.stock) <= 0 ? "soldout" : ""}">${FL.photo({ ...p, img: imgs[0] || null }, "g-photo")}
    ${Number(p.stock) <= 0 ? `<span class="oos-badge">OUT OF STOCK</span>` : ""}
    ${many ? `<button type="button" class="g-nav g-prev" aria-label="Previous photo">‹</button><button type="button" class="g-nav g-next" aria-label="Next photo">›</button><span class="g-count">1 / ${imgs.length}</span>` : ""}</div>
    ${many ? `<div class="g-thumbs">${imgs.map((src, i) => `<button type="button" class="g-th ${i === 0 ? "on" : ""}" data-g="${i}" style="background-image:url(${src})" aria-label="Photo ${i + 1}"></button>`).join("")}</div>` : ""}</div>`;
}
function wireGallery(root, p) {
  const imgs = productImgs(p); if (imgs.length < 2) return;
  let i = 0; const photo = $(".g-photo", root), count = $(".g-count", root);
  const show = n => {
    i = (n + imgs.length) % imgs.length;
    photo.style.backgroundImage = `url(${imgs[i]})`; count.textContent = `${i + 1} / ${imgs.length}`;
    root.querySelectorAll(".g-th").forEach((t, k) => t.classList.toggle("on", k === i));
  };
  $(".g-prev", root).onclick = () => show(i - 1);
  $(".g-next", root).onclick = () => show(i + 1);
  root.querySelectorAll(".g-th").forEach(t => t.onclick = () => show(+t.dataset.g));
  let x0 = null;                                    // swipe on touch screens
  photo.addEventListener("touchstart", e => { x0 = e.touches[0].clientX; }, { passive: true });
  photo.addEventListener("touchend", e => { if (x0 === null) return; const dx = e.changedTouches[0].clientX - x0; if (Math.abs(dx) > 40) show(i + (dx < 0 ? 1 : -1)); x0 = null; });
  const key = e => { if (!root.isConnected) return document.removeEventListener("keydown", key); if (e.key === "ArrowLeft") show(i - 1); else if (e.key === "ArrowRight") show(i + 1); };
  document.addEventListener("keydown", key);
}
function openProductDetails(p) {
  if (!p) return;
  const m = FL.modal("PRODUCT DETAILS", "", true);
  const description = (p.description || "").trim();
  m.el.innerHTML = `<div class="product-detail">
    <div class="product-detail-photo">${galleryHTML(p)}</div>
    <div class="product-detail-info">
      <span class="pill cat">${FL.esc(p.category || "Other")}</span>
      <h2>${FL.esc(p.name)}</h2>
      <div class="product-detail-price">${FL.peso(p.price)} <small>/ ${FL.esc(p.unit)}</small></div>
      <p class="muted">Sold by <b>${FL.esc(FL.nameOf(p.owner))}</b></p>
      <p class="product-detail-description">${FL.esc(description || "The farmer has not provided a product description yet.")}</p>
      <p class="product-stock">${Number(p.stock) > 0 ? `${Number(p.stock)} available` : "OUT OF STOCK"}</p>
      <div class="pd-quantity"><b>Quantity</b><div class="qty"><button type="button" id="pd-minus" ${Number(p.stock)<=1?"disabled":""}>−</button><b id="pd-qty">1</b><button type="button" id="pd-plus" ${Number(p.stock)<=1?"disabled":""}>+</button></div><strong id="pd-subtotal">${FL.peso(p.price)}</strong></div>
      <div class="pd-actions">
        <button class="btn sage" id="pd-add" ${Number(p.stock) <= 0 ? "disabled" : ""}>ADD TO CART</button>
        <button class="btn" id="pd-buy" ${Number(p.stock) <= 0 ? "disabled" : ""}>CHECK OUT NOW</button>
      </div>
      <p class="muted pd-hint">Choose how many you need before adding the product or checking out.</p>
    </div>
  </div>`;
  wireGallery(m.el, p);
  let quantity = 1;
  const qtyLabel = $("#pd-qty", m.el), subtotalLabel = $("#pd-subtotal", m.el);
  const updateQty = () => {
    qtyLabel.textContent = quantity;
    subtotalLabel.textContent = FL.peso(Number(p.price) * quantity);
    $("#pd-minus", m.el).disabled = quantity <= 1;
    $("#pd-plus", m.el).disabled = quantity >= Number(p.stock || 0);
  };
  $("#pd-minus", m.el).onclick = () => { quantity = Math.max(1, quantity - 1); updateQty(); };
  $("#pd-plus", m.el).onclick = () => { quantity = Math.min(Number(p.stock || 0), quantity + 1); updateQty(); };
  $("#pd-add", m.el).onclick = e => {
    const cart = getCart(), current = Number(cart[p.id] || 0);
    if (current + quantity > Number(p.stock || 0)) return FL.info("Stock limit", `You already have ${current} in your cart. Only ${p.stock} total units are available.`);
    addProductToCart(p, null, quantity);
    e.currentTarget.textContent = "ADDED TO CART";
  };
  $("#pd-buy", m.el).onclick = () => checkout(m, [{ p, qty: quantity }], true);
}
$("#cs-grid").onclick = e => {
  const add = e.target.closest("button[data-add]");
  if (add) {
    addProductToCart(FL.products().find(x => x.id === +add.dataset.add), add);
    return;
  }
  const card = e.target.closest("[data-open]");
  if (card) openProductDetails(FL.products().find(x => x.id === +card.dataset.open));
};
$("#cs-grid").onkeydown = e => {
  if ((e.key === "Enter" || e.key === " ") && e.target.matches("[data-open]")) {
    e.preventDefault();
    openProductDetails(FL.products().find(x => x.id === +e.target.dataset.open));
  }
};

/* my orders */
const myOrders = () => FL.orders().filter(o => o.buyer === me.email);
function status(o) {
  const s = FL.orderStage(o);
  return s === -2 ? ["Return / Refund", 0.75] : s < 0 ? ["Declined", 0] : [FL.STAGES[s], (s + 1) / 4];
}
function orders() {
  const mo = myOrders().slice().reverse().slice(0, 3);
  $("#cs-orders").innerHTML = mo.map(o => { const [s, f] = status(o);
    return `<div class="bar" style="padding:7px 8px"><b style="font-size:10px">${o.id} - ${s}</b>
      <div style="height:5px;border-radius:5px;background:#b8c2b5;margin-top:5px"><div style="height:5px;border-radius:5px;background:var(--dark);width:${f * 100}%"></div></div></div>`; }).join("")
    || `<div style="font-size:12px">No orders yet.</div>`;
}
function openReturnModal(orderIdx, onDone) {
  const all = FL.orders(), o = all[orderIdx]; if (!o) return;
  const m = FL.modal("RETURN / REFUND REQUEST", `<p class="muted" style="margin:0 0 10px">Order <b>${FL.esc(o.id)}</b> is currently Out for Delivery. Tell us why you are requesting a return or refund.</p>
    <label class="cap">Reason for Return / Refund</label>
    <select class="fld white" id="rt-type">
      <option value="Damaged / Spoiled Produce">Damaged / Spoiled Produce</option>
      <option value="Wrong Item or Missing Quantity">Wrong Item or Missing Quantity</option>
      <option value="Delivery Delay / Rider Issue">Delivery Delay / Rider Issue</option>
      <option value="Other">Other</option>
    </select>
    <label class="cap">Additional Details</label>
    <textarea class="fld white" id="rt-note" placeholder="Describe the issue with your order..."></textarea>
    <div class="err" id="rt-em"></div>
    <div class="btns"><button class="btn sage" id="rt-cn">Cancel</button><button class="btn danger" id="rt-sub">Submit Request</button></div>`);
  $("#rt-cn", m.el).onclick = m.close;
  $("#rt-sub", m.el).onclick = () => {
    const type = $("#rt-type", m.el).value, note = $("#rt-note", m.el).value.trim();
    if (!note) { $("#rt-em", m.el).textContent = "Please enter a brief explanation for your return/refund request."; return; }
    const fresh = FL.orders(), target = fresh[orderIdx];
    target.stage = target.stage || {};
    [...new Set((target.items || []).map(i => i.owner))].forEach(owner => { target.stage[owner] = -2; });
    target.returnReq = { reason: type + " — " + note, time: Date.now() };
    FL.set("fl_orders", fresh);
    m.close();
    orders();
    if (onDone) onDone();
    FL.info("Return / Refund Requested", "Your return/refund request has been submitted to the farmer.");
  };
}

function openRateModal(orderIdx, onDone) {
  const all = FL.orders(), o = all[orderIdx]; if (!o) return;
  let stars = o.review ? o.review.stars : 5;
  const m = FL.modal("RATE YOUR PURCHASE", `<p class="muted" style="margin:0 0 8px">How was your experience with <b>${FL.esc(o.id)}</b>?</p>
    <label class="cap">Star Rating</label>
    <div class="rate-stars" id="rt-stars" aria-label="Star rating">
      ${[1,2,3,4,5].map(n => `<span data-v="${n}" class="${n <= stars ? "on" : ""}">★</span>`).join("")}
    </div>
    <small class="muted" id="rt-lbl">${stars} out of 5 star${stars === 1 ? "" : "s"}</small>
    <label class="cap">Feedback Message</label>
    <textarea class="fld white" id="fb-msg" placeholder="Share your thoughts about the product freshness, farmer, or delivery...">${FL.esc(o.review ? o.review.comment : "")}</textarea>
    <div class="err" id="fb-em"></div>
    <div class="btns"><button class="btn sage" id="fb-cn">Cancel</button><button class="btn" id="fb-sv">Submit Rating</button></div>`);
  const paintStars = () => {
    m.el.querySelectorAll("#rt-stars span").forEach(sp => sp.classList.toggle("on", +sp.dataset.v <= stars));
    $("#rt-lbl", m.el).textContent = `${stars} out of 5 star${stars === 1 ? "" : "s"}`;
  };
  $("#rt-stars", m.el).onclick = e => {
    const sp = e.target.closest("[data-v]"); if (!sp) return;
    stars = +sp.dataset.v; paintStars();
  };
  $("#fb-cn", m.el).onclick = m.close;
  $("#fb-sv", m.el).onclick = () => {
    const comment = $("#fb-msg", m.el).value.trim();
    const fresh = FL.orders();
    fresh[orderIdx].review = { stars, comment, time: Date.now() };
    FL.set("fl_orders", fresh);
    m.close();
    if (onDone) onDone();
    FL.info("Thank You!", "Your rating and feedback have been saved.");
  };
}

$("#cs-all").onclick = () => {
  const list = () => {
    const all = FL.orders();
    const mo = all.map((o, idx) => ({ o, idx })).filter(({ o }) => o.buyer === me.email).reverse();
    return mo.length ? mo.map(({ o, idx }) => {
      const s = FL.orderStage(o);
      const lbl = s === -2 ? "Return / Refund Requested" : s < 0 ? "Declined" : FL.STAGES[s];
      const canReturn = s === 2;
      const canRate = s === 3;
      const revHtml = o.review ? `<div class="rev-box"><span class="rev-stars">${"★".repeat(o.review.stars)}${"☆".repeat(5 - o.review.stars)}</span> <b>${o.review.stars}/5</b>${o.review.comment ? ` — <i>"${FL.esc(o.review.comment)}"</i>` : ""}</div>` : "";
      return `<div class="myo"><div class="myo-top"><b>${FL.esc(o.id)}</b><span>${lbl}</span></div>
        <div class="myo-sub">${o.items.map(x => `${FL.esc(x.name)} ×${x.qty}`).join(", ")} · Total: ${money(o.total)}</div>
        ${FL.stepper(s)}
        ${revHtml}
        <div class="myo-actions">
          ${canReturn ? `<button class="btn danger" data-ret="${idx}">Return / Refund</button>` : ""}
          ${canRate ? `<button class="btn gold" data-rate="${idx}">${o.review ? "Edit Rating & Feedback" : "★ Rate & Leave Feedback"}</button>` : ""}
        </div></div>`;
    }).join("") : `<p style="font-size:14px">You have no orders yet.</p>`;
  };
  const m = FL.modal("My Orders", `<div class="myo-list">${list()}</div><div class="btns"><button class="btn">Close</button></div>`, true);
  const redraw = () => { const box = $(".myo-list", m.el); if (box) { const h = list(); if (box._h !== h) { box._h = h; box.innerHTML = h; } } };
  m.el.onclick = e => {
    const ret = e.target.closest("[data-ret]"); if (ret) return openReturnModal(+ret.dataset.ret, redraw);
    const rate = e.target.closest("[data-rate]"); if (rate) return openRateModal(+rate.dataset.rate, redraw);
  };
  $(".btns .btn", m.el).onclick = m.close;
  m.t = setInterval(redraw, 2000);
};

/* cart */
function cartLines() {
  const c = getCart(), prods = FL.products(), lines = [];
  Object.keys(c).forEach(id => {
    const p = prods.find(x => x.id === +id && x.active);
    const qty = Math.max(0, Math.min(Number(p ? p.stock : 0), Math.floor(Number(c[id]) || 0)));
    if (p && qty > 0) lines.push({ p, qty });
  });
  const clean = {}; lines.forEach(l => clean[l.p.id] = l.qty); setCart(clean);   // remove unavailable items and enforce current stock
  return lines;
}
function openCart() {
  const m = FL.modal("YOUR SHOPPING CART", "", true);
  const view = () => {
    const lines = cartLines(), selected = getSelected();
    lines.forEach(l => { if (selected[l.p.id] === undefined) selected[l.p.id] = true; });
    setSelected(selected);
    const chosen = lines.filter(l => selected[l.p.id]);
    const total = chosen.reduce((s, l) => s + l.p.price * l.qty, 0);
    const count = chosen.reduce((s, l) => s + l.qty, 0);
    m.h.textContent = "YOUR SHOPPING CART";
    m.el.innerHTML = `<p class="muted" style="margin:-4px 0 12px">${lines.length === 0 ? "No items yet" : `${lines.length} product${lines.length === 1 ? "" : "s"} in your cart. Select only the items you want to purchase.`}</p>` + (lines.map(({ p, qty }) => `<div class="item cart-item ${selected[p.id] ? "cart-item-selected" : ""}">
      <label class="cart-select" title="Select this item"><input type="checkbox" data-select="${p.id}" ${selected[p.id] ? "checked" : ""}><span></span></label>
      ${FL.photo(p)}
      <div class="inf"><b>${FL.esc(p.name)}</b>₱${(+p.price).toFixed(2)} / ${FL.esc(p.unit)}<br>
        <span class="muted">${p.stock} in stock</span></div>
      <div class="qty"><button data-a="-" data-id="${p.id}" ${qty <= 1 ? "disabled" : ""}>−</button><b style="min-width:26px;text-align:center">${qty}</b><button data-a="+" data-id="${p.id}" ${qty >= p.stock ? "disabled" : ""}>+</button></div>
      <b class="cart-line-total">${money(p.price * qty)}</b>
      <button class="btn danger" data-a="x" data-id="${p.id}" style="font-size:11px;padding:6px 10px">Remove</button></div>`).join("")
      || `<div class="card center" style="padding:40px"><h3 style="font-size:18px">Your cart is empty</h3>Browse the marketplace and tap ADD TO CART.</div>`) +
      `<div class="card cart-summary" style="margin-top:10px">
        <div><span class="muted">${chosen.length} selected product${chosen.length === 1 ? "" : "s"} · Shipping added at checkout</span><br><b style="font-size:22px;color:var(--dark)">${money(total)}</b></div>
        <div class="cart-summary-actions"><button class="btn sage" id="keep">Continue Shopping</button> <button class="btn" id="co" ${chosen.length ? "" : "disabled"}>CHECK OUT SELECTED</button></div></div>`;
    $("#keep", m.el).onclick = m.close;
    $("#co", m.el).onclick = () => checkout(m, chosen, false);
  };
  m.el.onchange = e => {
    const check = e.target.closest("[data-select]"); if (!check) return;
    const selected = getSelected(); selected[check.dataset.select] = check.checked; setSelected(selected); view();
  };
  m.el.onclick = e => {
    const b = e.target.closest("[data-a]"); if (!b) return;
    const c = getCart(), id = b.dataset.id;
    const product = FL.products().find(p => p.id === +id && p.active);
    if (b.dataset.a === "+") {
      if (product && Number(c[id] || 0) < Number(product.stock || 0)) c[id] = Number(c[id] || 0) + 1;
    } else if (b.dataset.a === "-") {
      c[id] = Math.max(0, Number(c[id] || 0) - 1);
      if (!c[id]) delete c[id];
    } else { delete c[id]; const selected = getSelected(); delete selected[id]; setSelected(selected); }
    setCart(c); view();
  };
  view();
}

function checkout(m, lines, direct = false) {
  for (const l of lines) if (l.p.stock < l.qty) { alert(`Not enough stock for ${l.p.name}. Only ${l.p.stock} left.`); return; }
  m.h.textContent = "CHECKOUT";
  const SHIP = 50, sub = lines.reduce((s, l) => s + l.p.price * l.qty, 0), total = sub + SHIP;
  const profileKey = "fl_buyer_profile_" + me.email;
  const savedProfile = FL.get(profileKey, {});
  const f = (id, cap, ph, val = "") => `<div><label class="cap" style="margin-top:6px">${cap}</label><input class="fld white" id="${id}" placeholder="${ph}" value="${FL.esc(val)}"></div>`;
  m.el.innerHTML = `<div class="card"><h3>Delivery Address</h3>
      <div class="row2">${f("nm", "Full Name", "Receiver's full name", savedProfile.name || me.name)}${f("ph", "Mobile Number", "09## ### ####", FL.fmtPhone(savedProfile.phone))}</div>${f("st", "Street / House No.", "House no., street, building", savedProfile.street || "")}
      <div class="row2">${f("br", "Barangay", "Barangay", savedProfile.barangay || "")}${f("ci", "City / Municipality", "City / Municipality", savedProfile.city || "")}</div>
      <div class="row2">${f("pv", "Province", "Province", savedProfile.province || "")}${f("pc", "Postal Code", "e.g. 4024", savedProfile.postal || "")}</div>
      ${savedProfile.name ? '<p class="muted" style="margin:8px 0 0">Your saved delivery information has been filled in. You can edit it before placing this order.</p>' : ""}</div>
    <div class="card" style="margin-top:12px"><h3>Payment Method</h3>
      <div class="pay on" data-m="cod"><b>●</b><div><b>Cash on Delivery</b><br><span class="muted">Pay in cash when your order arrives.</span></div></div>
      <div class="pay" data-m="card"><b>○</b><div><b>Credit / Debit Card</b><br><span class="muted">Enter your card details to pay now.</span></div></div>
      <div id="cd" class="hidden">${f("cn", "Name on Card", "Name on card")}${f("cu", "Card Number", "1234 5678 9012 3456")}
        <div class="row2">${f("ce", "Expiry Date (MM/YY)", "MM/YY")}${f("cv", "CVV", "CVV")}</div>
        <p class="muted" style="font-size:10px;margin:8px 0 0">Your card details are only used to place this order and are not saved.</p></div></div>
    <div class="card" style="margin-top:12px"><h3>Order Summary</h3>
      ${lines.map(l => `<div class="line"><span>${FL.esc(l.p.name)} × ${l.qty}</span><span>${money(l.p.price * l.qty)}</span></div>`).join("")}
      <div class="line"><span>Merchandise subtotal</span><span>${money(sub)}</span></div><div class="line"><span>Delivery rider fee <span class="ship-proto">(Prototype sample rate)</span></span><span>${money(SHIP)}</span></div>
      <div class="line t"><span>Total</span><span>${money(total)}</span></div></div>
    <div class="err" id="em" style="margin-top:8px"></div>
    <div class="card" style="display:flex;justify-content:space-between;align-items:center;margin-top:12px">
      <div><span class="muted">Total payment</span><br><b style="font-size:22px;color:var(--dark)">${money(total)}</b></div>
      <div><button class="btn sage" id="bk">← Back to Cart</button> <button class="btn" id="pl">PLACE ORDER</button></div></div>`;
  const g = i => $(i, m.el);
  let method = "cod";
  m.el.querySelectorAll(".pay").forEach(d => d.onclick = () => {
    method = d.dataset.m;
    m.el.querySelectorAll(".pay").forEach(x => { x.classList.toggle("on", x === d); x.firstChild.textContent = x === d ? "●" : "○"; });
    g("#cd").classList.toggle("hidden", method !== "card");
  });
  /* input rules like the desktop app */
  const digits = (el, max) => el.oninput = () => el.value = el.value.replace(/\D/g, "").slice(0, max);
  digits(g("#pc"), 4); digits(g("#cv"), 4);
  g("#ph").oninput = e => e.target.value = FL.fmtPhone(e.target.value);      // 09## ### ####
  g("#ph").setAttribute("inputmode", "numeric");
  g("#cn").oninput = e => e.target.value = e.target.value.replace(/[^A-Za-z .'\-]/g, "").toUpperCase().slice(0, 26);
  g("#cu").oninput = e => e.target.value = e.target.value.replace(/\D/g, "").slice(0, 16).replace(/(.{4})/g, "$1 ").trim();
  g("#ce").oninput = e => { const d = e.target.value.replace(/\D/g, "").slice(0, 4); e.target.value = d.length > 2 ? d.slice(0, 2) + "/" + d.slice(2) : d; };
  g("#bk").onclick = openCartAgain;
  function openCartAgain() { m.close(); openCart(); }

  g("#pl").onclick = () => {
    const E = t => g("#em").textContent = t, v = id => g(id).value.trim();
    const addrErr = FL.checkAddress({ name:v("#nm"), phone:v("#ph"), street:v("#st"), barangay:v("#br"), city:v("#ci"), province:v("#pv"), postal:v("#pc") });
    if (addrErr) return E(addrErr);
    let pay = "Cash on Delivery";
    if (method === "card") {
      if (!v("#cn")) return E("Please enter the name on your card.");
      const d = v("#cu").replace(/\D/g, ""); if (d.length < 15) return E("Please enter a valid card number.");
      const ex = v("#ce"); if (!/^\d{2}\/\d{2}$/.test(ex)) return E("Enter the expiry date as MM/YY.");
      const mo = +ex.slice(0, 2), yr = 2000 + +ex.slice(3);
      if (mo < 1 || mo > 12) return E("The expiry month must be 01 to 12.");
      const now = new Date(); if (yr < now.getFullYear() || (yr === now.getFullYear() && mo < now.getMonth() + 1)) return E("This card has expired.");
      if (!/^\d{3,4}$/.test(v("#cv"))) return E("Please enter the 3 or 4 digit CVV.");
      pay = "Card ending in " + d.slice(-4);   // card details are never saved
    }
    // take stock + save order
    const prods = FL.products();
    for (const l of lines) { const p = prods.find(x => x.id === l.p.id); if (!p || p.stock < l.qty) return E("Not enough stock for " + l.p.name + "."); }
    lines.forEach(l => prods.find(x => x.id === l.p.id).stock -= l.qty);
    FL.saveProducts(prods);
    const all = FL.orders(), id = "Order #" + String(all.filter(o => o.buyer === me.email).length + 1).padStart(2, "0");
    all.push({ id: id + " (" + me.name + ")", buyer: me.email, total, shippingFee: SHIP, pay, time: Date.now(), ready: [],
      ship: { name:v("#nm"), phone:v("#ph"), street:v("#st"), barangay:v("#br"), city:v("#ci"), province:v("#pv"), postal:v("#pc") },
      items: lines.map(l => ({ id: l.p.id, name: l.p.name, qty: l.qty, price: l.p.price, owner: l.p.owner })) });
    all[all.length - 1].id = id;
    FL.set("fl_orders", all);
    if (!direct) {
      const cart = getCart(), selected = getSelected();
      lines.forEach(l => { delete cart[l.p.id]; delete selected[l.p.id]; });
      setCart(cart); setSelected(selected);
    }
    render();
    const profileData = { name:v("#nm"), phone:v("#ph"), street:v("#st"), barangay:v("#br"), city:v("#ci"), province:v("#pv"), postal:v("#pc") };
    const addr = `${profileData.street}, Brgy. ${profileData.barangay}, ${profileData.city}, ${profileData.province} ${profileData.postal}`;
    m.h.textContent = "ORDER PLACED";
    m.ov.classList.add("ov-placed"); m.el.closest(".md").classList.add("md-placed");
    m.onclose = () => { m.ov.classList.remove("ov-placed"); };
    m.el.innerHTML = `<div class="card center placed-card" style="padding:28px"><div class="pc-deco">🌾 🥕 🍅 🌽 🥬</div><div class="pc-tick">✓</div>
      <h2 style="margin:6px 0;color:var(--dark)">${id} placed!</h2>Thank you for your order!<br><br>
      <b>Payment:</b> ${FL.esc(pay)}<br><b>Deliver to:</b> ${FL.esc(v("#nm"))} (${FL.esc(v("#ph"))})<br>${FL.esc(addr)}<br><br><b>Total:</b> ${money(total)}<br><br>
      <button class="btn" id="dn">Continue Shopping</button>
      <div class="save-profile-prompt" id="save-profile-prompt"><b>Save your delivery information?</b><p class="muted">Use these details automatically the next time you check out. You can edit them in Settings → Account Information.</p><div><button class="btn sage" id="save-profile-yes">SAVE MY INFORMATION</button><button class="btn" id="save-profile-no">NOT NOW</button></div></div></div>`;
    $("#save-profile-yes", m.el).onclick = () => {
      FL.set(profileKey, profileData);
      $("#save-profile-prompt", m.el).innerHTML = '<b>✓ Delivery information saved</b><p class="muted">You can review or update it in Settings → Account Information.</p>';
    };
    $("#save-profile-no", m.el).onclick = () => $("#save-profile-prompt", m.el).remove();
    $("#dn", m.el).onclick = m.close;
  };
}

render();
window.addEventListener("storage", render);
setInterval(orders, 2000);
}
