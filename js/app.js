// app.js - shared state, storage, navigation, dashboard, settings
const KEY = "scheduleOptimizerPrototype";
let state = loadState();

function pad(n) { return String(n).padStart(2, "0"); }
function toLocalInput(d) { return d.getFullYear() + "-" + pad(d.getMonth() + 1) + "-" + pad(d.getDate()) + "T" + pad(d.getHours()) + ":" + pad(d.getMinutes()); }
function esc(s) { const d = document.createElement("div"); d.textContent = s; return d.innerHTML; }
function fmtDeadline(s) { return new Date(s).toLocaleString([], { day: "numeric", month: "short", hour: "2-digit", minute: "2-digit" }); }
function getTask(id) { return state.tasks.find(t => t.id === id); }

function seedData() {
  const at = (h, m, days) => { const d = new Date(); d.setDate(d.getDate() + days); d.setHours(h, m, 0, 0); return toLocalInput(d); };
  const mk = (id, title, desc, duration, deadline, priority, status) => ({ id, title, desc, duration, deadline, priority, status });
  return {
    nextId: 10,
    settings: { start: "09:00", end: "17:00" },
    schedule: { slots: [], unscheduled: [] },
    tasks: [
      mk(1, "Finish DSA assignment", "Linked list problems", 90, at(15, 0, 0), "High", "pending"),
      mk(2, "Revise Java OOP notes", "Inheritance and interfaces", 60, at(18, 0, 0), "High", "pending"),
      mk(3, "Write lab record", "", 45, at(10, 0, 1), "Medium", "pending"),
      mk(4, "Email project mentor", "", 15, at(17, 0, 0), "Low", "pending"),
      mk(5, "Gym session", "", 60, at(20, 0, 0), "Low", "pending"),
      mk(6, "Prepare viva questions", "Scheduler and OOP design", 120, at(12, 0, 2), "Medium", "pending"),
      mk(7, "Buy stationery", "", 30, at(18, 0, 1), "Low", "pending"),
      mk(8, "Physics tutorial", "Chapter 5 problems", 75, at(16, 30, 0), "Medium", "pending"),
      mk(9, "Read chapter 5", "", 30, at(9, 0, 0), "Medium", "completed")
    ]
  };
}
function loadState() {
  try { const s = JSON.parse(localStorage.getItem(KEY)); if (s && s.tasks) return s; } catch (e) {}
  return null;
}
function save() { try { localStorage.setItem(KEY, JSON.stringify(state)); } catch (e) {} }
function toast(msg) { const t = document.getElementById("toast"); t.textContent = msg; t.classList.add("show"); setTimeout(() => t.classList.remove("show"), 2200); }

function showView(name) {
  document.querySelectorAll(".view").forEach(v => v.hidden = v.id !== "view-" + name);
  document.querySelectorAll("#nav button").forEach(b => b.classList.toggle("active", b.dataset.view === name));
  document.getElementById("title").textContent = document.querySelector('#nav button[data-view="' + name + '"]').textContent.slice(2);
}
function stat(label, value) { return '<div class="stat"><b>' + value + "</b><span>" + label + "</span></div>"; }

function renderDashboard() {
  const t = state.tasks, done = t.filter(x => x.status === "completed").length;
  document.getElementById("stats").innerHTML =
    stat("Total tasks", t.length) + stat("Completed", done) + stat("Pending", t.length - done) +
    stat("High priority", t.filter(x => x.priority === "High" && x.status !== "completed").length);
  const slots = [...state.schedule.slots].sort((a, b) => a.start - b.start).slice(0, 4);
  document.getElementById("dash-schedule").innerHTML = slots.length
    ? slots.map(s => '<div class="item"><span>' + esc(getTask(s.taskId).title) + '</span><span class="muted">' + fmtTime(s.start) + "</span></div>").join("")
    : '<p class="empty">No tasks scheduled yet. Add a task to begin.</p>';
  const up = t.filter(x => x.status !== "completed").sort((a, b) => new Date(a.deadline) - new Date(b.deadline)).slice(0, 5);
  document.getElementById("dash-deadlines").innerHTML = up.length
    ? up.map(x => '<div class="item"><span>' + esc(x.title) + '</span><span class="muted">' + fmtDeadline(x.deadline) + "</span></div>").join("")
    : '<p class="empty">No upcoming deadlines.</p>';
  document.getElementById("dash-progress").innerHTML = bar("Completed", done, t.length);
}
function bar(label, value, total) {
  const pct = total ? Math.round(value / total * 100) : 0;
  return '<div class="barlabel"><span>' + label + "</span><span>" + value + "/" + total + " (" + pct + '%)</span></div><div class="bar"><i style="width:' + pct + '%"></i></div>';
}

function renderSettings() {
  document.getElementById("set-start").value = state.settings.start;
  document.getElementById("set-end").value = state.settings.end;
}
function saveSettings() {
  const s = document.getElementById("set-start").value, e = document.getElementById("set-end").value;
  const err = document.getElementById("set-error");
  if (!s || !e || toMin(e) - toMin(s) < 30) { err.textContent = "End time must be at least 30 minutes after start time."; return; }
  err.textContent = "";
  state.settings = { start: s, end: e };
  regenerate(); toast("Settings saved");
}
function resetData() {
  if (!confirm("Replace all tasks with the sample tasks?")) return;
  state = seedData(); generateSchedule(); save(); renderAll(); toast("Sample data restored");
}
function renderAll() { renderDashboard(); renderTasks(); renderSchedule(); renderReports(); renderSettings(); }

function init() {
  if (!state) { state = seedData(); generateSchedule(); save(); }
  document.querySelectorAll("#nav button").forEach(b => b.onclick = () => showView(b.dataset.view));
  initTaskForm();
  renderAll();
}
