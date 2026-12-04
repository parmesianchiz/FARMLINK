/* info.js - Settings (Account / About / Help & Links), the "i" How to Use guide, and the guided tutorial (English + Tagalog). */
(function () {

/* ======================================================================== Settings ======================================================================== */
const APP_VERSION = "FarmLink v1.0";

const NOTE_WEBSITE =
  "FarmLink is an online agricultural marketplace that connects local farmers directly with buyers.\n\n" +
  "For Farmers:\n" +
  "  - Publish your products and manage your inventory.\n" +
  "  - Chat with buyers who are interested in your harvest.\n\n" +
  "For Buyers:\n" +
  "  - Browse fresh products from registered farmers.\n" +
  "  - Search, filter by category or price, and add items to your cart.\n\n" +
  "Our goal is to make fresh, locally grown produce easier to find and sell.";

const NOTE_FAQ =
  "Q: How do I become a Farmer or a Buyer?\n" +
  "A: Sign up with an @farmer.com email to be a Farmer, or an @consumer.com email to be a Buyer.\n\n" +
  "Q: I forgot my password. What should I do?\n" +
  "A: Click \"Forgot Password?\" on the login page, enter your email, and choose a new password.\n\n" +
  "Q: Why can't buyers see my product?\n" +
  "A: Make sure it is set to Active. Products saved as Draft stay hidden from the marketplace.\n\n" +
  "Q: How do I talk to a farmer or a buyer?\n" +
  "A: Click Open Messages on the right panel, pick a name from the list, and press Send.\n\n" +
  "Q: Can I place an order?\n" +
  "A: Open the cart icon, review your items and total, then select CHECK OUT to place your order.";

const NOTE_CONTACT =
  "Contact:\n\n" +
  "Alaisa Mae Carandang\nCellphone: 0917 555 0142\nEmail: alaisa.carandang@example.com\n\n" +
  "Eden Rose Valdez\nCellphone: 0918 555 0173\nEmail: eden.valdez@example.com\n\n" +
  "McHero Pelaez\nCellphone: 0927 555 0189\nEmail: mchero.pelaez@example.com\n\n" +
  "Timothy John Magboo\nCellphone: 0995 555 0126\nEmail: timothy.magboo@example.com";

const NOTE_PRIVACY =
  "Your privacy matters to us.\n\n" +
  "What we keep:\n" +
  "  - Your full name, email address and account type.\n" +
  "  - Your password, stored in a scrambled (hashed) form and never as plain text.\n" +
  "  - The messages you send to other FarmLink users.\n\n" +
  "How we use it:\n" +
  "  - To let you log in and use your account.\n" +
  "  - To show your name to people you chat with.\n" +
  "  - To show your name as the producer of products you publish.\n\n" +
  "We do not sell your information to anyone.";

const NOTE_TERMS =
  "By using FarmLink, you agree to the following:\n\n" +
  "1. Use your own account and keep your password safe.\n" +
  "2. Farmers must post accurate product names, prices and stock.\n" +
  "3. Be respectful when messaging other users.\n" +
  "4. Do not post false, harmful or illegal listings.\n" +
  "5. FarmLink may remove listings or accounts that break these rules.\n\n" +
  "These terms may be updated as FarmLink grows.";

FL.settings = function (me, tab = 0) {
  const e = FL.esc;
  const m = FL.modal("SETTINGS", `<p class="muted" style="margin:-4px 0 12px">Manage your account, get help and view information about FarmLink.</p>
    <div class="set"><nav class="set-nav"><b>MENU</b>
      <div data-p="0"><i>01</i>Account</div><div data-p="1"><i>02</i>About</div><div data-p="2"><i>03</i>Help &amp; Links</div><div data-p="3"><i>04</i>Data &amp; Backup</div></nav>
      <div class="set-pg"></div></div>
    <p class="muted center" style="margin:12px 0 0;font-size:10px">FarmLink &nbsp;|&nbsp; Connecting Farmers and Buyers</p>`, true);
  const pg = $(".set-pg", m.el), navs = m.el.querySelectorAll(".set-nav [data-p]");

  const acc = (t, v) => `<div class="sub"><small>${t}</small><b>${e(v || "Not available")}</b></div>`;
  const feat = (t, d) => `<div class="sub" style="padding:9px 12px;margin-bottom:8px"><b style="font-size:12px">${t}</b><br><span style="font-size:10px">${d}</span></div>`;
  const link = (t, d, key, extra) => `<div class="sub lr"><div><b>${t}</b><span>${d}</span></div><button class="btn ${extra || ""}" data-k="${key}" style="font-size:11px;padding:6px 18px">${key === "tour" ? "Start" : "Open"}</button></div>`;

  const pages = [
    () => {
      const profile = me.role === "Buyer" ? FL.get("fl_buyer_profile_" + me.email, {}) : {};
      const field = (id, label, value, placeholder) => `<label class="cap" for="${id}">${label}</label><input class="fld white" id="${id}" value="${e(value||"")}" placeholder="${placeholder}">`;
      return `<div class="pn"><h3>Account Information</h3><small>Your registered FarmLink account details.</small>
      <div class="sub av-set" id="av-set"><span id="av-prev">${FL.avatarHTML(me.email, 72)}</span>
        <div class="btns2"><b>PROFILE PICTURE</b><small class="muted">Shown to others when you chat.</small>
          <input type="file" id="av-file" accept="image/*" style="display:none">
          <button class="btn sage" id="av-up" type="button" style="font-size:11px;padding:6px 14px">Upload Photo</button>
          <button class="btn" id="av-rm" type="button" style="font-size:11px;padding:6px 14px">Remove Photo</button><small id="av-msg" class="muted"></small></div></div>
      ${acc("FULL NAME", me.name)}${acc("EMAIL ADDRESS", me.email)}${acc("ACCOUNT TYPE", me.role)}
      ${me.role === "Buyer" ? `<div class="sec">SAVED DELIVERY INFORMATION</div><p class="muted" style="font-size:11px;margin:0 0 10px">These details can be filled in automatically during checkout. Update them here whenever needed.</p>
        <div class="sub" style="display:grid;gap:7px">
          ${field("profile-name","RECEIVER NAME",profile.name||me.name,"Full name")}
          ${field("profile-phone","MOBILE NUMBER",FL.fmtPhone(profile.phone),"09## ### ####")}
          ${field("profile-street","STREET / HOUSE NO.",profile.street,"House no., street, building")}
          ${field("profile-barangay","BARANGAY",profile.barangay,"Barangay")}
          ${field("profile-city","CITY / MUNICIPALITY",profile.city,"City / Municipality")}
          ${field("profile-province","PROVINCE",profile.province,"Province")}
          ${field("profile-postal","POSTAL CODE",profile.postal,"4-digit postal code")}
          <button class="btn sage" id="profile-save" type="button">SAVE DELIVERY INFORMATION</button><small id="profile-save-msg" class="muted"></small>
        </div>` : ""}
      <div class="sub" style="font-size:11px;margin-top:14px">Your account type is based on your registered email address.<br>Farmer accounts use @farmer.com, while Buyer accounts use @consumer.com.</div></div>`;
    },
    () => `<div class="pn"><h3>About FarmLink</h3><small>A simple platform that brings farmers and buyers together.</small>
      <div class="sub" style="font-size:12px">FarmLink connects farmers and buyers through an online agricultural marketplace. Farmers can showcase available products, while buyers can discover and review products that meet their needs.</div>
      <div class="sec">MAIN FEATURES</div>
      ${feat("Product Listings", "Farmers can publish products and manage inventory.")}
      ${feat("Marketplace", "Buyers can browse, search, and filter available products.")}
      ${feat("Shopping Cart", "Buyers can collect products and review their total price.")}
      ${feat("Messaging", "Farmers and buyers can communicate through messages.")}
      <div class="muted" style="font-size:10px;margin-top:10px">FarmLink &nbsp;|&nbsp; Application Information</div></div>`,
    () => `<div class="pn"><h3>Help &amp; Links</h3><small>Get support and learn more on the FarmLink website.</small>
      <div class="sec" style="margin-top:0">HELP</div>
      ${link("About FarmLink", "What FarmLink is all about.", "web")}
      ${link("Help Center / FAQ", "Answers to common questions.", "faq")}
      ${link("Contact Support", "Reach the FarmLink team.", "contact")}
      <div class="sec">LEGAL</div>
      ${link("Privacy Policy", "How your data is handled.", "privacy")}
      ${link("Terms of Service", "Rules for using FarmLink.", "terms")}
      <div class="sec">TUTORIAL</div>
      <div class="sub lr"><div><b>Replay Tutorial</b><span>Walk through the buttons again, step by step.</span></div><button class="btn gold" data-k="tour" style="font-size:11px;padding:6px 18px">Start</button></div>
      <div class="muted" style="font-size:10px;margin-top:10px">${APP_VERSION}</div></div>`,
    () => `<div class="pn"><h3>Data &amp; Backup</h3><small>Keep a copy of your FarmLink data when updating or moving the project.</small>
      <div class="sub" style="font-size:12px;line-height:1.6;margin:12px 0">Export your accounts, products, orders, messages, and carts as a private backup file. On another laptop, open FarmLink and restore that file here.</div>
      <div class="sub" style="display:grid;gap:9px"><b>BACK UP YOUR DATA</b><span style="font-size:11px">Download a JSON backup of the data stored in this browser.</span><button class="btn" id="fl-export-data">Download Backup</button></div>
      <div class="sub" style="display:grid;gap:9px;margin-top:10px"><b>RESTORE A BACKUP</b><span style="font-size:11px">Restore a previously exported FarmLink JSON file. This replaces the current local FarmLink data on this browser.</span><input type="file" id="fl-import-file" accept=".json,application/json"><button class="btn sage" id="fl-import-data">Restore Backup</button><div class="err" id="fl-backup-error"></div></div>
      <p class="muted" style="font-size:10px;margin-top:12px">Backups may contain personal account details, orders, and messages. Keep the file private. This is a manual transfer tool, not automatic cloud synchronization.</p></div>`
  ];
  const NOTES = { web: ["About FarmLink", NOTE_WEBSITE], faq: ["Help Center / FAQ", NOTE_FAQ], contact: ["Contact Support", NOTE_CONTACT], privacy: ["Privacy Policy", NOTE_PRIVACY], terms: ["Terms of Service", NOTE_TERMS] };

  const bindAvatar = () => {
    const up = $("#av-up", pg); if (!up) return;
    const file = $("#av-file", pg), msg = $("#av-msg", pg), prev = $("#av-prev", pg);
    up.onclick = () => file.click();
    file.onchange = () => {
      const f = file.files[0]; if (!f) return;
      if (!/^image\//.test(f.type)) { msg.textContent = "Please choose an image file."; return; }
      FL.imgToAvatar(f, data => {
        if (!data) { msg.textContent = "That image could not be read."; return; }
        msg.textContent = FL.setAvatar(me.email, data) ? "Profile picture updated." : "Could not save the picture.";
        prev.innerHTML = FL.avatarHTML(me.email, 72); file.value = "";
      });
    };
    $("#av-rm", pg).onclick = () => { FL.setAvatar(me.email, null); prev.innerHTML = FL.avatarHTML(me.email, 72); msg.textContent = "Profile picture removed."; };
  };
  const bindAccountProfile = () => {
    bindAvatar();
    const save = $("#profile-save", pg); if (!save) return;
    const ph = $("#profile-phone", pg); ph.oninput = () => ph.value = FL.fmtPhone(ph.value);
    save.onclick = () => {
      const value = id => $("#"+id, pg).value.trim();
      const msgEl = $("#profile-save-msg", pg), phone = value("profile-phone"), postal = value("profile-postal");
      const addrErr = FL.checkAddress({ name:value("profile-name"), phone, street:value("profile-street"),
        barangay:value("profile-barangay"), city:value("profile-city"), province:value("profile-province"), postal }, true);
      if (addrErr) { msgEl.style.color = "var(--err)"; msgEl.textContent = addrErr; return; }
      msgEl.style.color = "";
      FL.set("fl_buyer_profile_" + me.email, {
        name:value("profile-name"), phone, street:value("profile-street"),
        barangay:value("profile-barangay"), city:value("profile-city"),
        province:value("profile-province"), postal
      });
      $("#profile-save-msg", pg).textContent = "Delivery information saved on this device.";
    };
  };
  const show = i => {
    navs.forEach((n, k) => n.classList.toggle("on", k === i));
    pg.innerHTML = pages[i]();
    pg.scrollTop = 0;
    if (i === 0) bindAccountProfile();
  };
  navs.forEach((n, k) => n.onclick = () => show(k));

  pg.onclick = ev => {
    const b = ev.target.closest("[data-k]"); if (!b) return;
    const k = b.dataset.k;
    if (k === "tour") {
      FL.tour.ask(tl => { if (tl === null) return; m.close(); setTimeout(() => FL.startTour(me.role, tl), 50); });
      return;
    }
    const [title, note] = NOTES[k];
    pg.innerHTML = `<div class="pn"><div class="lr" style="margin-bottom:10px"><button class="btn" data-back style="font-size:12px">← Back</button><h3 style="flex:1;text-align:center">${e(title)}</h3><span style="width:70px"></span></div>
      <p class="note">${e(note)}</p></div>`;
    $("[data-back]", pg).onclick = () => show(2);
  };
  show(Math.max(0, Math.min(tab, 3)));
  // Data export/import is intentionally local and user-controlled.
  const bindBackup = () => {
    if (tab !== 3) return;
    const exportBtn = $("#fl-export-data", pg), importBtn = $("#fl-import-data", pg), file = $("#fl-import-file", pg), err = $("#fl-backup-error", pg);
    exportBtn.onclick = () => {
      const data = {};
      Object.keys(localStorage).filter(k => k.startsWith("fl_")).forEach(k => { try { data[k] = JSON.parse(localStorage.getItem(k)); } catch (_) {} });
      const blob = new Blob([JSON.stringify({ app:"FarmLink", version:1, exportedAt:new Date().toISOString(), data }, null, 2)], {type:"application/json"});
      const url = URL.createObjectURL(blob), a = document.createElement("a"); a.href=url; a.download="FarmLink-backup-"+new Date().toISOString().slice(0,10)+".json"; a.click(); URL.revokeObjectURL(url);
      err.textContent = "Backup downloaded.";
    };
    importBtn.onclick = () => {
      err.textContent = ""; const f = file.files && file.files[0];
      if (!f) { err.textContent = "Choose a FarmLink backup file first."; return; }
      const reader = new FileReader();
      reader.onload = () => {
        try {
          const parsed = JSON.parse(reader.result), data = parsed && parsed.data;
          if (!data || parsed.app !== "FarmLink" || typeof data !== "object") throw new Error("This is not a valid FarmLink backup.");
          if (!confirm("Restore this backup? Current FarmLink data in this browser will be replaced.")) return;
          Object.keys(localStorage).filter(k => k.startsWith("fl_")).forEach(k => localStorage.removeItem(k));
          Object.entries(data).forEach(([k,v]) => { if (k.startsWith("fl_")) localStorage.setItem(k, JSON.stringify(v)); });
          alert("FarmLink backup restored. The page will reload; please log in again."); location.reload();
        } catch (e) { err.textContent = e.message || "Could not read this backup file."; }
      };
      reader.onerror = () => err.textContent = "Could not read the selected file.";
      reader.readAsText(f);
    };
  };
  const originalShow = show;
  // Rebind the backup controls whenever the Data & Backup tab is opened.
  navs.forEach((n,k) => { if (k===3) n.addEventListener("click", () => { tab=3; setTimeout(bindBackup,0); }); });
  if (tab===3) bindBackup();
  return m;
};

/* ======================================================================== How to Use ======================================================================== */
const FARMER_EN = [
  ["Open Your Dashboard", "After you log in, your dashboard opens. At the top you see Total sales, Active listing and Pending orders. Below them is your product inventory."],
  ["Add a Product", "Click the orange + Add Product button on the main dashboard. Fill in the product name, category, description, price, unit, stock quantity and date. To add a photo, click the upload box or drag an image into it. A live preview appears on the right."],
  ["Publish or Save as Draft", "Choose PUBLISH LISTING to show the product in the marketplace, or SAVE AS DRAFT to keep it hidden for now."],
  ["Manage Your Inventory", "Use the search bar and the Status and Category filters to find a product. Select a product in the table and click Edit to change any detail (name, category, description, photo, price, stock), switch it between Active and Draft, or delete it. Use the arrows at the bottom to change pages."],
  ["Statistics and Stocks", "Use the statistics icon on the left to view sales trends, best-selling products, business insights and inventory health. Use the cart icon on the left to review remaining stock and recent purchasers. The dashboard icon returns you to the main farmer dashboard."],
  ["Talk to Buyers", "Click Open Messages in the right panel. Buyers who write to you appear in the list. Select one to read the conversation and reply."],
  ["Check Active Orders", "The Active Orders panel shows your current order list. Every order is listed with the buyer's name. Click Mark as Ready on an order when it is prepared."],
  ["Account and Notifications", "At the top of the right panel, the person icon shows your name and the Log out option, the bell shows notifications, and the gear opens Settings."]
];
const FARMER_TL = [
  ["Buksan ang Dashboard", "Pagkatapos mong mag-log in, bubukas ang iyong dashboard. Nasa itaas ang Total sales, Active listing, at Pending orders. Nasa ibaba naman ang listahan ng iyong mga produkto."],
  ["Magdagdag ng Produkto", "I-click ang orange na + Add Product button sa main dashboard. Ilagay ang pangalan ng produkto, kategorya, paglalarawan, presyo, unit, dami ng stock, at petsa. Para maglagay ng larawan, i-click ang upload box o i-drag ang larawan dito. Makikita mo ang preview sa kanan."],
  ["I-publish o I-save bilang Draft", "Piliin ang PUBLISH LISTING para lumabas ang produkto sa marketplace, o SAVE AS DRAFT para itago muna ito."],
  ["Pamahalaan ang Inventory", "Gamitin ang search bar at ang mga filter na Status at Category para mahanap ang produkto. Pumili ng produkto sa table at i-click ang Edit para baguhin ang anumang detalye (pangalan, kategorya, paglalarawan, larawan, presyo, stock), gawin itong Active o Draft, o burahin ito. Gamitin ang mga arrow sa ibaba para lumipat ng pahina."],
  ["Statistics at Stocks", "I-click ang statistics icon sa kaliwa para makita ang sales trends, best-selling products, business insights, at inventory health. I-click ang cart icon sa kaliwa para makita ang natitirang stock at mga recent purchaser. Ang dashboard icon ay magbabalik sa main farmer dashboard."],
  ["Makipag-usap sa mga Buyer", "I-click ang Open Messages sa kanang panel. Lalabas sa listahan ang mga buyer na nag-message sa iyo. Pumili ng isa para basahin ang usapan at sumagot."],
  ["Tingnan ang Active Orders", "Ipinapakita ng Active Orders panel ang kasalukuyang listahan ng iyong mga order. Nakalista ang lahat ng order kasama ang pangalan ng buyer. I-click ang Mark as Ready sa order na handa na."],
  ["Account at Notifications", "Sa itaas ng kanang panel, ang icon ng tao ay nagpapakita ng iyong pangalan at ng Log out, ang kampana ay para sa mga notification, at ang gear ay para sa Settings."]
];
const BUYER_EN = [
  ["Explore the Marketplace", "After you log in, the Marketplace shows the products posted by registered farmers."],
  ["Search for Products", "Use the search bar to find a product by name. Suggestions appear as you type. Click one to choose it."],
  ["Use the Filters", "Use Category and Price Range to narrow down the products you see."],
  ["Add Products to Your Cart", "Open a product to view its details. Choose the quantity using the plus and minus controls, then select ADD TO CART or CHECK OUT NOW."],
  ["Review Your Cart", "Click the cart icon at the top of the right panel. Use + and - to change the quantity, select only the products you want to buy, and press CHECK OUT. After placing an order, you can choose to save your delivery details for next time in Settings → Account Information."],
  ["Message the Farmers", "Click Open Messages, choose a farmer from the list, type your message and press Send."],
  ["Orders and Account", "The MY ORDERS panel lists your orders. The person icon shows your name and the Log out option, the bell shows notifications, and the gear opens Settings."]
];
const BUYER_TL = [
  ["Tingnan ang Marketplace", "Pagkatapos mong mag-log in, makikita sa Marketplace ang mga produktong inilagay ng mga rehistradong magsasaka."],
  ["Maghanap ng Produkto", "Gamitin ang search bar para hanapin ang produkto ayon sa pangalan. Lalabas ang mga suhestiyon habang nagta-type ka. I-click ang isa para piliin ito."],
  ["Gumamit ng mga Filter", "Gamitin ang Category at Price Range para paliitin ang mga produktong ipinapakita."],
  ["Idagdag sa Cart", "I-click ang ADD TO CART sa produktong gusto mo. Madaragdag ito sa iyong shopping cart."],
  ["Tingnan ang Iyong Cart", "I-click ang icon ng cart sa itaas ng kanang panel. Gamitin ang + at - para baguhin ang dami, piliin lamang ang mga produktong bibilhin, at pindutin ang CHECK OUT. Pagkatapos mag-order, maaari mong piliing i-save ang delivery details para sa susunod sa Settings → Account Information."],
  ["Makipag-usap sa mga Magsasaka", "I-click ang Open Messages, pumili ng magsasaka sa listahan, i-type ang iyong mensahe, at pindutin ang Send."],
  ["Mga Order at Account", "Ipinapakita ng MY ORDERS panel ang iyong mga order. Ang icon ng tao ay nagpapakita ng iyong pangalan at ng Log out, ang kampana ay para sa mga notification, at ang gear ay para sa Settings."]
];

FL.help = function (role) {
  const farmer = role === "Farmer";
  let tl = false;
  const m = FL.modal("HOW TO USE", `<p class="muted hs" style="margin:-4px 0 12px"></p>
    <div class="pn" style="padding:16px 18px">
      <div class="lr" style="justify-content:flex-start;gap:8px;margin-bottom:12px"><b class="hl" style="font-size:12px"></b>
        <button class="btn" data-l="en" style="font-size:12px;padding:5px 18px">English</button><button class="btn" data-l="tl" style="font-size:12px;padding:5px 18px">Tagalog</button></div>
      <div class="hsteps"></div>
      <div class="center" style="margin-top:6px"><button class="btn gold" id="ht" style="padding:9px 30px"></button></div>
    </div>
    <p class="muted center" style="margin:12px 0 0;font-size:10px">FarmLink &nbsp;|&nbsp; Connecting Farmers and Buyers</p>`, true);
  const render = () => {
    const steps = farmer ? (tl ? FARMER_TL : FARMER_EN) : (tl ? BUYER_TL : BUYER_EN);
    m.h.textContent = tl ? "PAANO GAMITIN" : "HOW TO USE";
    $(".hs", m.el).textContent = farmer
      ? (tl ? "Gabay para sa Farmer Page: pamahalaan ang iyong mga produkto at makipag-usap sa mga buyer." : "Farmer's guide: manage your products and talk to buyers.")
      : (tl ? "Gabay para sa Buyer Page: maghanap ng produkto at makipag-usap sa mga magsasaka." : "Buyer's guide: find products and talk to farmers.");
    $(".hl", m.el).textContent = tl ? "Wika:" : "Language:";
    $("#ht", m.el).textContent = tl ? "Simulan ang Tutorial" : "Start Tutorial";
    m.el.querySelectorAll("[data-l]").forEach(b => { const on = (b.dataset.l === "tl") === tl; b.style.background = on ? "var(--dark)" : "var(--card)"; b.style.color = on ? "#fff" : "var(--dark)"; });
    $(".hsteps", m.el).innerHTML = steps.map((s, i) => `<div class="sub hstep"><i>${String(i + 1).padStart(2, "0")}</i><div><b>${FL.esc(s[0])}</b><br><span>${FL.esc(s[1])}</span></div></div>`).join("");
  };
  m.el.querySelectorAll("[data-l]").forEach(b => b.onclick = () => { tl = b.dataset.l === "tl"; render(); });
  $("#ht", m.el).onclick = () => FL.tour.ask(l => { if (l === null) return; m.close(); setTimeout(() => FL.startTour(role, l), 50); });
  render();
  return m;
};

/* ======================================================================== Guided tutorial ======================================================================== */
const q = (...sels) => () => sels.flatMap(s => [...document.querySelectorAll(s)]);
const toDash = () => { if (FL.farmerDash) FL.farmerDash(); };

const FARMER_TOUR = [
  { b: toDash, t: q("#v-farmer .banner"),
    en: ["Your Dashboard", "This is your quick analytics. Total sales, Active listing and Pending orders update as you work."],
    tl: ["Ang Iyong Dashboard", "Dito makikita ang mabilis na buod: Total sales, Active listing, at Pending orders. Nag-a-update ang mga ito habang ginagamit mo ang app."] },
  { b: toDash, t: q("#v-farmer .strip button"),
    en: ["Menu Icons", "These icons take you around. The squares go back to the dashboard, the box opens the Add Product page, and the cart is for orders (coming soon)."],
    tl: ["Mga Icon sa Menu", "Ang mga icon na ito ang magdadala sa iyo sa iba't ibang pahina. Ang mga parisukat ay pabalik sa dashboard, ang kahon ay para sa Add Product, at ang cart ay para sa mga order (malapit na)."] },
  { b: toDash, t: q("#fm-add"),
    en: ["Add Product", "Click this button to list a new product. You will fill in its details, then publish it or save it as a draft."],
    tl: ["Magdagdag ng Produkto", "I-click ito para maglista ng bagong produkto. Ilalagay mo ang mga detalye nito, tapos i-publish o i-save bilang draft."] },
  { b: toDash, t: q("#v-farmer .filters"),
    en: ["Search and Filters", "Type a product name to search. Use the Status filter (Active or Draft) and the Category filter to narrow the list."],
    tl: ["Search at mga Filter", "I-type ang pangalan ng produkto para maghanap. Gamitin ang Status (Active o Draft) at Category para paliitin ang listahan."] },
  { b: toDash, t: q("#v-farmer .box-tbl table"),
    en: ["Your Products", "All your listings appear here with their photo, category, price, stock and status. Use the arrows under the table to change pages."],
    tl: ["Ang Iyong mga Produkto", "Lahat ng iyong listing ay lalabas dito kasama ang larawan, kategorya, presyo, stock, at status. Gamitin ang mga arrow sa ilalim ng table para lumipat ng pahina."] },
  { b: toDash, t: q("#fm-edit"),
    en: ["Edit a Product", "Click Edit and a Change and Remove button appears beside each product. Change lets you update any detail or switch it between Active and Draft; Remove deletes it. Click Done when finished."],
    tl: ["I-edit ang Produkto", "I-click ang Edit at lalabas ang Change at Remove na button sa tabi ng bawat produkto. Ang Change ay para baguhin ang detalye o gawing Active o Draft; ang Remove ay para burahin ito. I-click ang Done kapag tapos na."] },
  { b: toDash, t: q("#fm-ordcard"),
    en: ["Active Orders", "Your current orders are listed here. Click Mark as Ready on an order when it is prepared. Scroll the list to see every order."],
    tl: ["Active Orders", "Nakalista dito ang iyong mga kasalukuyang order. I-click ang Mark as Ready sa order na handa na. I-scroll ang listahan para makita ang lahat ng order."] },
  { b: toDash, t: q("#fm-msgcard"),
    en: ["Messages", "Click Open Messages to chat with buyers. Buyers who write to you appear in the list. Select one to read and reply."],
    tl: ["Mga Mensahe", "I-click ang Open Messages para makipag-chat sa mga buyer. Lalabas sa listahan ang mga buyer na nag-message sa iyo. Pumili ng isa para magbasa at sumagot."] },
  { b: toDash, t: q("#fm-iu"),
    en: ["Your Account Menu", "Click the person icon to see your name and to Log out."],
    tl: ["Menu ng Account", "I-click ang icon ng tao para makita ang iyong pangalan at para mag-Log out."] },
  { b: toDash, t: q("#fm-ib"),
    en: ["Notifications", "The bell shows your notifications. When there is nothing new, it tells you that you are all caught up."],
    tl: ["Mga Notification", "Ipinapakita ng kampana ang iyong mga notification. Kapag walang bago, makikita mong napapanahon ka na."] },
  { b: toDash, t: q("#fm-ii"),
    en: ["How to Use", "The i button opens the guide with step-by-step instructions in English or Tagalog. You can start this tutorial again from there."],
    tl: ["Paano Gamitin", "Ang button na i ay nagbubukas ng gabay na may mga hakbang sa English o Tagalog. Dito mo rin maaaring simulan ulit ang tutorial na ito."] },
  { b: toDash, t: q("#fm-ig"),
    en: ["Settings", "The gear opens Settings, where you can see your account details, find help links, and learn about FarmLink."],
    tl: ["Settings", "Ang gear ay nagbubukas ng Settings kung saan makikita mo ang detalye ng iyong account, mga link ng tulong, at impormasyon tungkol sa FarmLink."] }
];

const BUYER_TOUR = [
  { t: q("#cs-q"),
    en: ["Search Products", "Type a product name here. Suggestions appear as you type. Click one to choose it."],
    tl: ["Maghanap ng Produkto", "I-type dito ang pangalan ng produkto. Lalabas ang mga suhestiyon habang nagta-type ka. I-click ang isa para piliin ito."] },
  { t: q("#cs-ct"),
    en: ["Category Filter", "Click Category to show only one kind of product, such as Fruits, Vegetables or Dairy."],
    tl: ["Filter ng Kategorya", "I-click ang Category para ipakita lang ang isang uri ng produkto, tulad ng Fruits, Vegetables, o Dairy."] },
  { t: q("#cs-prbtn"),
    en: ["Price Range", "Click Price Range and move the Min and Max sliders to set how much you want to spend."],
    tl: ["Saklaw ng Presyo", "I-click ang Price Range at galawin ang Min at Max na slider para itakda ang gusto mong halaga."] },
  { t: q("#cs-grid"),
    en: ["Product Cards", "Products posted by farmers appear here. Click ADD TO CART on a card to put it in your cart."],
    tl: ["Mga Product Card", "Dito lalabas ang mga produktong inilagay ng mga magsasaka. I-click ang ADD TO CART sa card para ilagay ito sa iyong cart."] },
  { t: q("#cs-ic"),
    en: ["Your Cart", "Click the cart icon to see your products. Change the quantity, remove items, then check out with your address and payment method."],
    tl: ["Ang Iyong Cart", "I-click ang icon ng cart para makita ang iyong mga produkto. Baguhin ang dami, mag-alis ng item, tapos mag-check out gamit ang address at paraan ng pagbabayad."] },
  { t: q("#cs-ordcard"),
    en: ["My Orders", "Your orders will be listed here with their progress. Click View All to see them all."],
    tl: ["Aking mga Order", "Dito ililista ang iyong mga order kasama ang progress nito. I-click ang View All para makita ang lahat."] },
  { t: q("#cs-msgcard"),
    en: ["Message Farmers", "Click Open Messages, choose a farmer from the list, type your message and press Send."],
    tl: ["Mag-message sa mga Magsasaka", "I-click ang Open Messages, pumili ng magsasaka sa listahan, i-type ang mensahe, at pindutin ang Send."] },
  { t: q("#cs-iu"),
    en: ["Your Account Menu", "Click the person icon to see your name and to Log out."],
    tl: ["Menu ng Account", "I-click ang icon ng tao para makita ang iyong pangalan at para mag-Log out."] },
  { t: q("#cs-ib"),
    en: ["Notifications", "The bell shows your notifications. When there is nothing new, it tells you that you are all caught up."],
    tl: ["Mga Notification", "Ipinapakita ng kampana ang iyong mga notification. Kapag walang bago, makikita mong napapanahon ka na."] },
  { t: q("#cs-ii"),
    en: ["How to Use", "The i button opens the guide with step-by-step instructions in English or Tagalog. You can start this tutorial again from there."],
    tl: ["Paano Gamitin", "Ang button na i ay nagbubukas ng gabay na may mga hakbang sa English o Tagalog. Dito mo rin maaaring simulan ulit ang tutorial na ito."] },
  { t: q("#cs-ig"),
    en: ["Settings", "The gear opens Settings, where you can see your account details, find help links, and learn about FarmLink."],
    tl: ["Settings", "Ang gear ay nagbubukas ng Settings kung saan makikita mo ang detalye ng iyong account, mga link ng tulong, at impormasyon tungkol sa FarmLink."] }
];

FL.tour = {
  /* language popup: cb(true) = Tagalog, cb(false) = English, cb(null) = skipped / closed */
  ask(cb) {
    let done = false;
    const m = FL.modal("TUTORIAL", `<p class="muted" style="margin:0 0 14px">Choose your language / Piliin ang wika</p>
      <div class="row2"><button class="btn" data-l="en" style="padding:14px;font-size:14px">English</button><button class="btn gold" data-l="tl" style="padding:14px;font-size:14px">Tagalog</button></div>
      <p class="center" style="margin:16px 0 0"><a class="lnk" data-l="" style="color:#6b7f68;font-size:11px">Skip for now / Laktawan muna</a></p>`);
    m.el.onclick = e => {
      const b = e.target.closest("[data-l]"); if (!b) return;
      done = true; const l = b.dataset.l; m.close();
      cb(l === "" ? null : l === "tl");
    };
    m.onclose = () => { if (!done) { done = true; cb(null); } };
  },

  /* dims the page, cuts a glowing hole around the target(s) and shows a card with Back / Next */
  start(steps, tagalog, onFinish) {
    let i = 0, tl = tagalog, hole = null;
    const ov = document.createElement("div");
    ov.className = "tour";
    ov.innerHTML = `<div class="tour-hole"></div><div class="tour-card">
      <div class="tc-top"><span class="tc-count"></span><span class="tc-lang"><button class="btn" data-l="en">English</button><button class="btn" data-l="tl">Tagalog</button></span></div>
      <h3 class="tc-title"></h3><p class="tc-text"></p>
      <div class="tc-bot"><a class="lnk tc-skip"></a><span><button class="btn tc-back"></button><button class="btn tc-next"></button></span></div></div>`;
    document.body.appendChild(ov);
    const holeEl = $(".tour-hole", ov), card = $(".tour-card", ov);
    ["wheel", "touchmove"].forEach(ev => ov.addEventListener(ev, e => e.preventDefault(), { passive: false }));

    const visible = el => el.getClientRects().length > 0;
    const targets = () => steps[i].t().filter(visible);

    const layout = () => {
      const w = innerWidth, h = innerHeight;
      let r = null;
      targets().forEach(el => {
        const b = el.getBoundingClientRect();
        r = r ? { l: Math.min(r.l, b.left), t: Math.min(r.t, b.top), r: Math.max(r.r, b.right), b: Math.max(r.b, b.bottom) } : { l: b.left, t: b.top, r: b.right, b: b.bottom };
      });
      hole = null;
      if (r) {
        const l = Math.max(0, r.l - 6), t = Math.max(0, r.t - 6), rr = Math.min(w, r.r + 6), bb = Math.min(h, r.b + 6);
        if (rr > l && bb > t) hole = { x: l, y: t, w: rr - l, h: bb - t };
      }
      ov.classList.toggle("nohole", !hole);
      if (hole) Object.assign(holeEl.style, { left: hole.x + "px", top: hole.y + "px", width: hole.w + "px", height: hole.h + "px" });
      const cw = card.offsetWidth, ch = card.offsetHeight, gap = 14, clamp = (v, lo, hi) => Math.max(lo, Math.min(hi, v));
      let pos;
      if (!hole) pos = { x: (w - cw) / 2, y: (h - ch) / 2 };
      else {
        const cx = clamp(hole.x + hole.w / 2 - cw / 2, 12, Math.max(12, w - cw - 12));
        const cy = clamp(hole.y + hole.h / 2 - ch / 2, 12, Math.max(12, h - ch - 12));
        const tries = [{ x: cx, y: hole.y + hole.h + gap }, { x: cx, y: hole.y - ch - gap }, { x: hole.x - cw - gap, y: cy }, { x: hole.x + hole.w + gap, y: cy }];   // below, above, left, right
        pos = tries.find(p => p.x >= 8 && p.y >= 8 && p.x + cw <= w - 8 && p.y + ch <= h - 8) || { x: cx, y: h - ch - 16 };
      }
      card.style.left = pos.x + "px"; card.style.top = pos.y + "px";
    };

    const render = () => {
      const st = steps[i], [t, d] = tl ? st.tl : st.en, last = i === steps.length - 1;
      $(".tc-count", ov).textContent = (tl ? "Hakbang " : "Step ") + (i + 1) + (tl ? " ng " : " of ") + steps.length;
      $(".tc-title", ov).textContent = t;
      $(".tc-text", ov).textContent = d;
      $(".tc-next", ov).textContent = last ? (tl ? "Tapos na" : "Finish") : (tl ? "Susunod" : "Next");
      const back = $(".tc-back", ov); back.textContent = tl ? "Bumalik" : "Back"; back.style.visibility = i > 0 ? "visible" : "hidden";
      $(".tc-skip", ov).textContent = tl ? "Laktawan ang tutorial" : "Skip tutorial";
      ov.querySelectorAll(".tc-lang .btn").forEach(b => b.classList.toggle("on", (b.dataset.l === "tl") === tl));
    };

    const showStep = () => {
      const st = steps[i];
      if (st.b) st.b();
      render();
      const first = targets()[0];
      if (first) { const b = first.getBoundingClientRect(); if (b.top < 0 || b.bottom > innerHeight) first.scrollIntoView({ block: "center" }); }
      layout();
      requestAnimationFrame(layout);
    };

    const finish = () => {
      removeEventListener("resize", layout);
      removeEventListener("scroll", layout, true);
      ov.remove();
      if (onFinish) onFinish();
    };
    addEventListener("resize", layout);
    addEventListener("scroll", layout, true);

    ov.querySelectorAll(".tc-lang .btn").forEach(b => b.onclick = () => { tl = b.dataset.l === "tl"; render(); layout(); });
    $(".tc-skip", ov).onclick = finish;
    $(".tc-back", ov).onclick = () => { if (i > 0) { i--; showStep(); } };
    $(".tc-next", ov).onclick = () => { if (i < steps.length - 1) { i++; showStep(); } else finish(); };
    showStep();
  }
};

FL.startTour = (role, tagalog) => FL.tour.start(role === "Farmer" ? FARMER_TOUR : BUYER_TOUR, tagalog);

/* offered 1.5 seconds after a login (the language popup has a Skip button) */
FL.offerTour = () => setTimeout(() => {
  const s = FL.session(); if (!s) return;
  FL.tour.ask(tl => { if (tl !== null) FL.startTour(s.role, tl); });
}, 1500);

})();