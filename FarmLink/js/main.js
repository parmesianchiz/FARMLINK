/* main.js - FarmLink shared logic (storage, session, modal, chat) + switching between the pages. Data is kept in the browser (localStorage). */
const $ = (s, r = document) => r.querySelector(s);
const FL = {
  CATS: ["Fruits", "Vegetables", "Dairy", "Pantry", "Meat", "Fish"],
  UNITS: [["kg", "Per kg"], ["unit", "Per unit"], ["dozen", "Per dozen"], ["pack", "Per pack"]],
  COLORS: { Fruits: "#f28c28", Vegetables: "#5fa34a", Dairy: "#c9a27a", Pantry: "#e0a21a", Meat: "#b5433a", Fish: "#4f87b5" },
  get(k, d) { try { const v = JSON.parse(localStorage.getItem(k)); return v == null ? d : v; } catch (e) { return d; } },
  set(k, v) { try { localStorage.setItem(k, JSON.stringify(v)); return true; } catch (e) { return false; } },
  esc: s => String(s).replace(/[&<>"]/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;" }[c])),
  /* order stages per farmer: 0 Processing, 1 Packing, 2 Out for Delivery, 3 Delivered, -1 Declined, -2 Return/Refund Requested */
  STAGES: ["Processing", "Packing", "Out for Delivery", "Delivered"],
  stageOf(o, email) { const s = (o.stage || {})[email]; if (typeof s === "number") return s; return (o.ready || []).includes(email) ? 3 : 0; },
  orderStage(o) {
    const owners = [...new Set((o.items || []).map(i => i.owner))];
    const stages = owners.map(e => this.stageOf(o, e));
    if (stages.includes(-2)) return -2;
    const live = stages.filter(s => s >= 0);
    return live.length ? Math.min(...live) : -1;
  },
  stepper(stage) {
    if (stage === -2) return `<div class="stp-no" style="background:#f3e8ff;color:#6b21a8">Return / Refund requested by buyer.</div>`;
    if (stage < 0) return `<div class="stp-no">This order was declined by the farmer.</div>`;
    return `<div class="stp">${this.STAGES.map((n, k) => `<div class="s${k <= stage ? " on" : ""}${k + 1 <= stage ? " nx" : ""}${k === stage ? " cur" : ""}"><span>${n}</span><i></i></div>`).join("")}</div>`;
  },
  peso: v => "₱" + Number(v).toLocaleString("en-PH", { minimumFractionDigits: 2, maximumFractionDigits: 2 }),
  /* shortens long text like the desktop app: "abcdefghij..." */
  trunc(s, n) { if (!s) return " "; s = String(s).replace(/\n/g, " "); return s.length > n ? s.slice(0, n - 3) + "..." : s; },
  roleOf(e) {
    e = e.toLowerCase();
    if (!/^[a-z0-9._%+-]+@(farmer|consumer)\.com$/.test(e)) return null;
    return e.endsWith("@farmer.com") ? "Farmer" : "Buyer";
  },
  async hash(salt, pw) {
    const b = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(salt + pw));
    return [...new Uint8Array(b)].map(x => x.toString(16).padStart(2, "0")).join("");
  },
  users() { return this.get("fl_users", {}); },
  usersWithRole(role) {
    const u = this.users();
    return Object.keys(u).filter(k => u[k].role === role).map(k => ({ email: k, name: u[k].name }))
      .sort((a, b) => a.name.localeCompare(b.name));
  },
  nameOf(email) { const u = this.users()[email.toLowerCase()]; return u ? u.name : email; },
  /* profile pictures: saved on the user's account record (resized to a small square) */
  avatarOf(email) { const u = this.users()[String(email || "").toLowerCase()]; return u && u.avatar ? u.avatar : null; },
  setAvatar(email, data) {
    const all = this.users(), k = String(email).toLowerCase(); if (!all[k]) return false;
    if (data) all[k].avatar = data; else delete all[k].avatar;
    return this.set("fl_users", all);
  },
  avatarHTML(email, size = 32) {
    const k = String(email || "").toLowerCase(), u = this.users()[k] || {}, name = u.name || k || "?";
    const px = `width:${size}px;height:${size}px;font-size:${Math.round(size * .42)}px`;
    if (u.avatar) return `<span class="av" style="${px};background-image:url('${u.avatar}')"></span>`;
    let h = 0; for (const ch of k) h = (h * 31 + ch.charCodeAt(0)) % 360;
    return `<span class="av" style="${px};background:hsl(${h},35%,38%)">${this.esc(name.trim()[0] ? name.trim()[0].toUpperCase() : "?")}</span>`;
  },
  imgToAvatar(file, cb) {            // centre-crop to a 160x160 square
    const r = new FileReader();
    r.onload = () => {
      const im = new Image();
      im.onload = () => {
        const s = Math.min(im.width, im.height), c = document.createElement("canvas");
        c.width = c.height = 160;
        c.getContext("2d").drawImage(im, (im.width - s) / 2, (im.height - s) / 2, s, s, 0, 0, 160, 160);
        cb(c.toDataURL("image/jpeg", .85));
      };
      im.onerror = () => cb(null);
      im.src = r.result;
    };
    r.onerror = () => cb(null);
    r.readAsDataURL(file);
  },
  /* Philippine mobile format: 09## ### #### */
  fmtPhone(v) {
    const d = String(v || "").replace(/\D/g, "").replace(/^63(?=9)/, "0").slice(0, 11);
    return [d.slice(0, 4), d.slice(4, 7), d.slice(7, 11)].filter(Boolean).join(" ");
  },
  validPhone(v) { return /^09\d{9}$/.test(String(v || "").replace(/\D/g, "")); },
  /* ---- basic input checks: each returns a message saying what went wrong, or "" when OK ---- */
  validEmail(v) { return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(String(v || "")); },
  checkEmail(v) {
    v = String(v || "").trim();
    if (!v) return "Please enter your email address.";
    if (/\s/.test(v)) return "Email address cannot contain spaces.";
    if (!v.includes("@")) return "Email address is missing the \"@\" symbol (example: name@farmer.com).";
    if (!FL.validEmail(v)) return "That is not a valid email address (example: name@farmer.com).";
    if (!FL.roleOf(v.toLowerCase())) return "Email must end with @farmer.com (Farmer) or @consumer.com (Buyer).";
    return "";
  },
  checkPassword(pw, label = "Password") {
    if (!pw) return "Please enter your " + label.toLowerCase() + ".";
    if (/\s/.test(pw)) return label + " cannot contain spaces.";
    if (pw.length < 6) return label + " must be at least 6 characters (you entered " + pw.length + ").";
    return "";
  },
  /* text that should look like a real word/name. opts.digits allows numbers (house no., barangay no.) */
  checkText(v, label, opts = {}) {
    v = String(v || "").trim();
    if (!v) return "Please enter your " + label + ".";
    const letters = (v.match(/[A-Za-zÀ-ÿ]/g) || []).length;
    if (!letters) return "The " + label + " must contain letters, not just numbers or symbols.";
    if (!opts.digits && /\d/.test(v)) return "The " + label + " cannot contain numbers.";
    if (!/^[A-Za-zÀ-ÿ0-9 .,'#\-\/]+$/.test(v)) return "The " + label + " contains invalid characters. Use letters" + (opts.digits ? ", numbers" : "") + " and basic punctuation only.";
    if (letters < 2 || v.length < (opts.min || 2)) return "The " + label + " is too short.";
    if (/(.)\1{3,}/i.test(v)) return "The " + label + " does not look valid. Please check for typing mistakes.";
    return "";
  },
  checkName(v, label = "full name") {
    v = String(v || "").trim();
    if (!v) return "Please enter your " + label + ".";
    if (/\d/.test(v)) return "The " + label + " cannot contain numbers.";
    if (!/^[A-Za-zÀ-ÿ .'\-]+$/.test(v)) return "The " + label + " can only contain letters, spaces, periods, hyphens and apostrophes.";
    if ((v.match(/[A-Za-zÀ-ÿ]/g) || []).length < 2) return "The " + label + " is too short.";
    if (/(.)\1{3,}/i.test(v)) return "The " + label + " does not look valid. Please check for typing mistakes.";
    return "";
  },
  checkPhone(v) {
    const d = String(v || "").replace(/\D/g, "");
    if (!d) return "Please enter your mobile number.";
    if (!d.startsWith("09")) return "Mobile number must start with 09 (format: 09## ### ####).";
    if (d.length < 11) return "Mobile number is too short: it needs 11 digits, you entered " + d.length + " (format: 09## ### ####).";
    if (d.length > 11) return "Mobile number is too long: it needs 11 digits (format: 09## ### ####).";
    return "";
  },
  checkPostal(v) {
    v = String(v || "").trim();
    if (!v) return "Please enter your postal code.";
    if (/\D/.test(v)) return "Postal code can only contain numbers.";
    if (v.length !== 4) return "Postal code must be exactly 4 digits (you entered " + v.length + ").";
    return "";
  },
  /* a = {name, phone, street, barangay, city, province, postal}. optional = true skips fields left empty */
  checkAddress(a, optional = false) {
    const rules = [
      ["name",     x => FL.checkName(x, "receiver's name")],
      ["phone",    x => FL.checkPhone(x)],
      ["street",   x => FL.checkText(x, "street / house number", { digits: true, min: 3 })],
      ["barangay", x => FL.checkText(x, "barangay", { digits: true })],
      ["city",     x => FL.checkText(x, "city / municipality")],
      ["province", x => FL.checkText(x, "province")],
      ["postal",   x => FL.checkPostal(x)]
    ];
    for (const [k, fn] of rules) {
      if (optional && !String(a[k] || "").trim()) continue;
      const m = fn(a[k]); if (m) return m;
    }
    return "";
  },
  session() { return JSON.parse(sessionStorage.getItem("fl_session") || "null"); },
  logout() { sessionStorage.removeItem("fl_session"); location.reload(); },

  /* products */
  products() { return this.get("fl_products", []); },
  saveProducts(p) { return this.set("fl_products", p); },
  /* the built-in categories plus any custom ("Others") category a farmer typed; with activeOnly, drafts are ignored */
  allCats(activeOnly) {
    const out = [...this.CATS], extra = [];
    this.products().forEach(p => {
      if (activeOnly && !p.active) return;
      const known = c => c.toLowerCase() === p.category.toLowerCase();
      if (!out.some(known) && !extra.some(known)) extra.push(p.category);
    });
    extra.sort((a, b) => a.toLowerCase().localeCompare(b.toLowerCase()));
    return out.concat(extra);
  },
  /* cleans up a typed category; null when empty or just "Others" */
  normCat(raw) {
    const s = String(raw || "").trim().replace(/\s+/g, " ");
    if (!s || s.toLowerCase() === "others") return null;
    return this.allCats().find(c => c.toLowerCase() === s.toLowerCase()) || s[0].toUpperCase() + s.slice(1);
  },
  photo(p, cls = "") {
    const bg = p.img ? `background-image:url(${p.img})` : `background:linear-gradient(135deg,${p.color || this.COLORS[p.category] || "#8da58a"},#00000055)`;
    return `<div class="ph ${cls}" style="${bg}">${p.img ? "" : this.esc((p.name || "?")[0].toUpperCase())}</div>`;
  },
  imgToData(file, cb) {
    const r = new FileReader();
    r.onload = () => {
      const im = new Image();
      im.onload = () => {
        const s = Math.min(1, 480 / Math.max(im.width, im.height)), c = document.createElement("canvas");
        c.width = im.width * s; c.height = im.height * s;
        c.getContext("2d").drawImage(im, 0, 0, c.width, c.height);
        cb(c.toDataURL("image/jpeg", .8));
      };
      im.onerror = () => cb(null);
      im.src = r.result;
    };
    r.readAsDataURL(file);
  },
  orders() { return this.get("fl_orders", []); },

  /* modal: returns { el (body), ov, h (title element), close() } */
  modal(title, body, wide) {
    const ov = document.createElement("div");
    ov.className = "ov";
    ov.innerHTML = `<div class="md ${wide ? "wide" : ""}"><header><h2></h2><button aria-label="Close">×</button></header><div class="mb"></div></div>`;
    document.body.appendChild(ov);
    const m = {
      ov, el: $(".mb", ov), h: $("h2", ov),
      close() { if (!ov.isConnected) return; clearInterval(m.t); ov.remove(); if (m.onclose) m.onclose(); }
    };
    m.h.innerHTML = title;
    m.el.innerHTML = body || "";
    $("button", ov).onclick = m.close;
    ov.addEventListener("mousedown", e => { if (e.target === ov) m.close(); });
    return m;
  },
  info(title, text) {
    const m = this.modal(title, `<p style="white-space:pre-wrap;font-size:14px">${this.esc(text)}</p><div class="btns"><button class="btn">Close</button></div>`);
    $(".btns .btn", m.el).onclick = m.close;
    return m;
  },
  /* themed confirmation box (used after a password reset) */
  notice(title, message, detail, btn = "Continue to Login") {
    const m = this.modal("✓ " + title, `<p class="muted" style="margin:0 0 10px">Welcome to FarmLink.</p>
      <div class="card"><b style="color:var(--dark);font-size:14px">${this.esc(message)}</b><p style="margin:8px 0 0;font-size:12px">${this.esc(detail)}</p></div>
      <div class="btns"><button class="btn">${this.esc(btn)}</button></div>`);
    $(".btns .btn", m.el).onclick = m.close;
    return m;
  },

  /* messaging with unread red dot notification (for both Farmer and Consumer) */
  msgs() { return this.get("fl_msgs", []); },
  unreadCount(meEmail, fromEmail = null) {
    const me = String(meEmail || "").toLowerCase();
    return this.msgs().filter(m => m.to === me && m.read === false && (!fromEmail || m.from === fromEmail.toLowerCase())).length;
  },
  markRead(meEmail, fromEmail) {
    const me = String(meEmail || "").toLowerCase(), other = String(fromEmail || "").toLowerCase();
    const all = this.msgs(); let changed = false;
    all.forEach(m => { if (m.to === me && m.from === other && m.read === false) { m.read = true; changed = true; } });
    if (changed) this.set("fl_msgs", all);
  },
  send(from, to, text) {
    const a = this.msgs();
    a.push({ from: from.toLowerCase(), to: to.toLowerCase(), text, time: Date.now(), read: false });
    this.set("fl_msgs", a);
  },
  conv(a, b) { return this.msgs().filter(m => (m.from === a && m.to === b) || (m.from === b && m.to === a)); },
  last(me) { const a = this.msgs().filter(m => m.from === me || m.to === me); return a[a.length - 1] || null; },
  partners(me) {
    const out = [];
    this.msgs().slice().reverse().forEach(m => { const o = m.from === me ? m.to : m.to === me ? m.from : null; if (o && !out.includes(o)) out.push(o); });
    return out;
  },
  /* Messages card (right sidebar) with red notification dot */
  messagesCard(el, me) {
    el.innerHTML = `<div class="msg-card-hd"><h3>MESSAGES</h3><span class="red-dot hidden" id="msg-dot-hd" title="Unread messages"></span></div>
      <div class="bubble"><div class="bw"><span class="bav"></span><div><b></b><div class="bpv"></div></div></div></div>
      <div class="center"><button class="btn msg-badge-wrap">Open Messages <span class="red-dot hidden" id="msg-dot-btn" style="margin-left:6px"></span></button></div>`;
    const who = $("b", el), pv = $(".bpv", el), bav = $(".bav", el), dotHd = $("#msg-dot-hd", el), dotBtn = $("#msg-dot-btn", el);
    const refresh = () => {
      const unread = this.unreadCount(me.email);
      dotHd.classList.toggle("hidden", unread === 0);
      dotBtn.classList.toggle("hidden", unread === 0);
      const l = this.last(me.email);
      bav.innerHTML = l ? this.avatarHTML(l.from === me.email ? l.to : l.from, 30) : "";
      if (!l) { who.textContent = me.role === "Farmer" ? "No messages yet" : "Message a farmer"; pv.textContent = me.role === "Farmer" ? "Buyers will appear here" : "Tap to start chatting"; return; }
      const mine = l.from === me.email;
      who.textContent = this.trunc(this.nameOf(mine ? l.to : l.from), 28);
      pv.textContent = this.trunc((mine ? "You: " : "") + l.text, 28);
    };
    refresh();
    const open = () => this.chat(me, refresh);
    $(".btn", el).onclick = open; $(".bubble", el).onclick = open;
    setInterval(refresh, 1500);
    window.addEventListener("storage", refresh);
  },
  chat(me, onUpdate) {
    if (this._chat && this._chat.ov.isConnected) return;
    const farmer = me.role === "Farmer";
    const m = this.modal(`Messages (${this.esc(me.name)})`, `<div class="chat"><div class="ct"><b style="color:var(--dark)">${farmer ? "BUYERS" : "FARMERS"}</b>
      <input class="fld white" placeholder="Search" style="margin:6px 0"><div class="list"></div><div class="muted emp"></div></div>
      <div class="th"><b class="hd" style="color:var(--dark);margin-bottom:6px">Select a conversation</b><div class="msgs"></div>
      <div class="send"><input class="fld white" placeholder="Type a message..." disabled><button class="btn" disabled>Send</button></div></div></div>`, true);
    this._chat = m;
    let cur = null, curName = "", seen = "";
    const list = $(".list", m.el), msgs = $(".msgs", m.el), inp = $(".send input", m.el), btn = $(".send .btn", m.el), q = $(".ct input", m.el), emp = $(".emp", m.el);
    const render = () => {
      if (cur) this.markRead(me.email, cur);
      let pool = this.usersWithRole(farmer ? "Buyer" : "Farmer");
      if (farmer) pool = this.partners(me.email).map(e => pool.find(u => u.email === e) || { email: e, name: e });
      const t = q.value.trim().toLowerCase();
      pool = pool.filter(u => !t || u.name.toLowerCase().includes(t) || u.email.includes(t));
      list.innerHTML = pool.map(u => {
        const c = this.conv(me.email, u.email), l = c[c.length - 1], uUnread = this.unreadCount(me.email, u.email);
        return `<div class="c ${u.email === cur ? "on" : ""}" data-e="${u.email}" data-n="${this.esc(u.name)}">${this.avatarHTML(u.email, 34)}<div class="ci"><div style="display:flex;align-items:center;justify-content:space-between;gap:4px"><b>${this.esc(this.trunc(u.name, 22))}</b>${uUnread ? `<span class="red-dot"></span>` : ""}</div>${l ? this.esc(this.trunc((l.from === me.email ? "You: " : "") + l.text, 28)) : "&nbsp;"}</div></div>`;
      }).join("");
      emp.textContent = pool.length ? "" : (farmer ? "No messages yet. Buyers who write to you will show up here." : "No farmers have signed up yet.");
      $(".hd", m.el).innerHTML = cur ? this.avatarHTML(cur, 30) + "<span>" + this.esc(curName) + "</span>" : "Select a conversation";
      msgs.innerHTML = cur ? (this.conv(me.email, cur).map(x => `<div class="mr ${x.from === me.email ? "me" : ""}">${this.avatarHTML(x.from, 26)}<div class="m ${x.from === me.email ? "me" : ""}">${this.esc(x.text)}<small>${new Date(x.time).toLocaleString("en-US", { month: "short", day: "numeric", hour: "numeric", minute: "2-digit" })}</small></div></div>`).join("") || `<div class="muted">No messages yet - say hello to ${this.esc(curName)}!</div>`) : "";
      msgs.scrollTop = msgs.scrollHeight;
      inp.disabled = btn.disabled = !cur;
      seen = JSON.stringify(this.msgs());
      if (onUpdate) onUpdate();
    };
    list.onclick = e => { const c = e.target.closest(".c"); if (!c) return; cur = c.dataset.e; curName = c.dataset.n; this.markRead(me.email, cur); render(); inp.focus(); };
    const go = () => { const t = inp.value.trim(); if (!t || !cur) return; this.send(me.email, cur, t); inp.value = ""; render(); };
    btn.onclick = go; inp.onkeydown = e => { if (e.key === "Enter") go(); }; q.oninput = render;
    m.t = setInterval(() => { if (JSON.stringify(this.msgs()) !== seen) render(); }, 1500);
    m.onclose = () => { if (onUpdate) onUpdate(); };
    render();
  },

  /* shared sidebar bits */
  bell(anchor) {
    this.menu(anchor, `<div><b>NOTIFICATIONS</b></div><div>You're all caught up<br><span class="muted">No new notifications right now.</span></div>`);
  },
  menu(anchor, html) {
    const old = $(".menu"); if (old) old.remove();
    const d = document.createElement("div"); d.className = "menu"; d.innerHTML = html;
    anchor.parentElement.appendChild(d);
    setTimeout(() => document.addEventListener("click", () => d.remove(), { once: true }), 0);
    return d;
  }
  /* userMenu() is below; settings(), help() and the tutorial live in info.js */
};
FL.userMenu = function (anchor, me) {
  const d = this.menu(anchor, `<div class="who">${this.avatarHTML(me.email, 30)}<span>${this.esc(me.name)} (${me.role})</span></div><div class="clk">Log out</div>`);
  $(".clk", d).onclick = () => this.logout();
};

/* ---- page switching: splash -> login -> farmer / consumer ---- */
FL.show = v => ["splash", "login", "farmer", "consumer"].forEach(x => $("#v-" + x).classList.toggle("hidden", x !== v));
FL.splash = cb => { FL.show("splash"); setTimeout(cb, 4000); };   // logo animation (~4s)
FL.enter = () => {
  const s = FL.session();
  if (!s) return FL.show("login");
  FL.show(s.role === "Farmer" ? "farmer" : "consumer");
  if (s.role === "Farmer") initFarmer(s); else initConsumer(s);
};
document.addEventListener("DOMContentLoaded", () => { FL.session() ? FL.enter() : FL.splash(() => FL.show("login")); });

/* ---- pictures: looks for background.* and logo.* (png, jpg, jpeg, webp) in the images folder ---- */
/* If your pictures have different names, type the exact file names here, e.g. background: "my-farm.jpg" */
FL.FILES = { background: "", logo: "" };
FL.findImage = (base, cb) => {
  const names = FL.FILES[base] ? [FL.FILES[base]]
    : ["png", "jpg", "jpeg", "webp", "PNG", "JPG", "JPEG", "png.jpg", "png.png", "jpg.png", "jpg.jpg", "png.jpeg"].map(e => "images/" + base + "." + e);
  let i = 0;
  const next = () => {
    if (i >= names.length) { console.warn("FarmLink: could not load " + base + ". Tried: " + names.join(", ")); return cb(null); }
    const im = new Image(), u = names[i++];
    im.onload = () => cb(u); im.onerror = next; im.src = u;
  };
  next();
};
document.addEventListener("DOMContentLoaded", () => {
  FL.findImage("background", u => { if (u) document.documentElement.style.setProperty("--bg-img", 'url("' + u + '")'); });
  FL.findImage("logo", u => document.querySelectorAll(".logo-img").forEach(img => {
    if (u) img.src = u;
    else img.outerHTML = '<div class="logo">FARM<span>LINK</span></div>';   // no logo file: show text logo
  }));
});