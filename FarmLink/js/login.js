/* login.js - log in, sign up and forgot password */
(function () {
const views = ["login", "signup", "forgot", "created"];
  function show(v) {
    views.forEach(x => $("#" + x).classList.toggle("hidden", x !== v));
    document.querySelectorAll(".err").forEach(e => e.textContent = "");
    if (v === "login") { $("#le").value = $("#lp").value = ""; }
  }
  document.querySelectorAll("[data-go]").forEach(a => a.onclick = () => show(a.dataset.go));
  const EYE_ON = '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>';
  const EYE_OFF = '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94"/><path d="M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19"/><path d="M14.12 14.12a3 3 0 1 1-4.24-4.24"/><line x1="1" y1="1" x2="23" y2="23"/></svg>';
  /* password hidden -> eye with a slash; password shown -> plain eye (slash gone) */
  document.querySelectorAll(".eye").forEach(b => {
    b.innerHTML = EYE_OFF; b.setAttribute("aria-label", "Show password");
    b.onclick = () => {
      const i = b.previousElementSibling, show = i.type === "password";
      i.type = show ? "text" : "password";
      b.innerHTML = show ? EYE_ON : EYE_OFF;
      b.setAttribute("aria-label", show ? "Hide password" : "Show password");
    };
  });
  const err = (id, m) => $(id).textContent = m;
  const salt = () => Math.random().toString(16).slice(2) + Date.now().toString(16);

  $("#lb").onclick = async () => {
    const email = $("#le").value.trim().toLowerCase(), pw = $("#lp").value;
    if (!email && !pw) return err("#lm", "Please enter your email and password.");
    const em = FL.checkEmail(email); if (em) return err("#lm", em);
    if (!pw) return err("#lm", "Please enter your password.");
    const u = FL.users()[email];
    if (!u) return err("#lm", "No account found with that email. Check for typos or sign up first.");
    if (await FL.hash(u.salt, pw) !== u.hash) return err("#lm", "Incorrect password. Try again or use Forgot Password.");
    sessionStorage.setItem("fl_session", JSON.stringify({ name: u.name, email, role: u.role }));
    FL.splash(() => { FL.enter(); FL.offerTour(); });   // page opens, then the tutorial is offered
  };

  $("#sb").onclick = async () => {
    const name = $("#sn").value.trim(), email = $("#se").value.trim().toLowerCase(), pw = $("#sp").value, cf = $("#sc").value;
    const nm = FL.checkName(name); if (nm) return err("#sm", nm);
    const em = FL.checkEmail(email); if (em) return err("#sm", em);
    const pm = FL.checkPassword(pw); if (pm) return err("#sm", pm);
    if (!cf) return err("#sm", "Please confirm your password.");
    if (pw !== cf) return err("#sm", "Passwords do not match. Re-type your confirm password.");
    const role = FL.roleOf(email);
    const users = FL.users();
    if (users[email]) return err("#sm", "That email is already registered. Try logging in instead.");
    const s = salt();
    users[email] = { salt: s, hash: await FL.hash(s, pw), role, name };
    FL.set("fl_users", users);
    ["#sn", "#se", "#sp", "#sc"].forEach(i => $(i).value = "");
    $("#crole").textContent = role + " account";
    show("created");
  };

  $("#fb").onclick = async () => {
    const email = $("#fe").value.trim().toLowerCase(), pw = $("#fp").value, cf = $("#fc").value;
    const em = FL.checkEmail(email); if (em) return err("#fm", em);
    const users = FL.users();
    if (!users[email]) return err("#fm", "No account found with that email. Check for typos or sign up first.");
    const pm = FL.checkPassword(pw, "New password"); if (pm) return err("#fm", pm);
    if (!cf) return err("#fm", "Please confirm your new password.");
    if (pw !== cf) return err("#fm", "Passwords do not match. Re-type your confirm password.");
    if (await FL.hash(users[email].salt, pw) === users[email].hash) return err("#fm", "Your new password cannot be the same as your current password. Please choose a different one.");
    const s = salt();
    users[email].salt = s; users[email].hash = await FL.hash(s, pw);
    FL.set("fl_users", users);
    ["#fe", "#fp", "#fc"].forEach(i => $(i).value = "");
    FL.notice("PASSWORD RESET", "Your password has been changed successfully.", "You can now log in using your new password.");
    show("login"); $("#le").value = email;
  };

  document.addEventListener("keydown", e => {
    if (e.key !== "Enter" || $("#v-login").classList.contains("hidden")) return;
    const v = views.find(x => !$("#" + x).classList.contains("hidden"));
    ({ login: "#lb", signup: "#sb", forgot: "#fb" })[v] && $(({ login: "#lb", signup: "#sb", forgot: "#fb" })[v]).click();
  });
})();