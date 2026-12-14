// tasks.js - add, edit, delete, complete, delay, filter, search, validation
let editingId = null;
const $ = id => document.getElementById(id);

function renderTasks() {
  const q = $("search").value.trim().toLowerCase(), fp = $("f-priority").value, fs = $("f-status").value;
  const list = state.tasks.filter(t =>
    (!q || (t.title + " " + t.desc).toLowerCase().includes(q)) && (!fp || t.priority === fp) && (!fs || t.status === fs));
  $("task-rows").innerHTML = list.length ? list.map(t =>
    "<tr><td class='title'>" + esc(t.title) + (t.desc ? "<small>" + esc(t.desc) + "</small>" : "") + "</td><td>" + t.duration + " min</td><td>" + fmtDeadline(t.deadline) +
    '</td><td><span class="badge ' + t.priority + '">' + t.priority + '</span></td><td><span class="badge ' + t.status + '">' + t.status + "</span></td><td>" +
    '<button class="btn ghost sm" onclick="toggleDone(' + t.id + ')">' + (t.status === "completed" ? "Reopen" : "Done") + "</button> " +
    (t.status === "completed" ? "" : '<button class="btn ghost sm" onclick="delayTask(' + t.id + ')">Delay</button> ') +
    '<button class="btn ghost sm" onclick="openTaskForm(' + t.id + ')">Edit</button> <button class="btn ghost sm" onclick="deleteTask(' + t.id + ')">Delete</button></td></tr>').join("")
    : '<tr><td colspan="6" class="empty">No tasks match. Try clearing the filters or add a new task.</td></tr>';
}

function toggleDone(id) { const t = getTask(id); t.status = t.status === "completed" ? "pending" : "completed"; regenerate(); toast(t.status === "completed" ? "Marked completed" : "Task reopened"); }
function deleteTask(id) { if (!confirm("Delete this task?")) return; state.tasks = state.tasks.filter(t => t.id !== id); regenerate(); toast("Task deleted"); }

function openTaskForm(id) {
  editingId = id || null;
  const t = id ? getTask(id) : { title: "", desc: "", duration: 30, deadline: "", priority: "Medium", status: "pending" };
  $("dialog-title").textContent = id ? "Edit task" : "Add task";
  $("t-title").value = t.title; $("t-desc").value = t.desc; $("t-duration").value = t.duration;
  $("t-deadline").value = t.deadline; $("t-priority").value = t.priority; $("t-status").value = t.status;
  ["e-title", "e-duration", "e-deadline"].forEach(e => $(e).textContent = "");
  $("task-dialog").showModal();
}
function closeTaskForm() { $("task-dialog").close(); }

function initTaskForm() {
  ["search", "f-priority", "f-status"].forEach(id => $(id).addEventListener("input", renderTasks));
  $("task-form").addEventListener("submit", e => {
    e.preventDefault();
    const title = $("t-title").value.trim(), duration = Number($("t-duration").value), deadline = $("t-deadline").value;
    $("e-title").textContent = title ? "" : "Enter a task title.";
    $("e-duration").textContent = Number.isInteger(duration) && duration >= 5 && duration <= 480 ? "" : "Duration must be a whole number from 5 to 480 minutes.";
    $("e-deadline").textContent = deadline ? "" : "Choose a deadline date and time.";
    if (!title || $("e-duration").textContent || !deadline) return;
    const data = { title, desc: $("t-desc").value.trim(), duration, deadline, priority: $("t-priority").value, status: $("t-status").value };
    if (editingId) Object.assign(getTask(editingId), data); else state.tasks.push({ id: state.nextId++, ...data });
    closeTaskForm(); regenerate(); toast(editingId ? "Task updated" : "Task added");
  });
}
