// scheduler.js - priority-based scheduling (maps to Scheduler, ConflictDetector, Rescheduler in Java)
const RANK = { High: 0, Medium: 1, Low: 2 };
function toMin(t) { const p = t.split(":"); return +p[0] * 60 + +p[1]; }
function fmtTime(m) { return pad(Math.floor(m / 60)) + ":" + pad(m % 60); }
function slotDate(minutes) { const d = new Date(); d.setHours(0, minutes, 0, 0); return d; }

// Step 1+2: sort by priority, then earliest deadline. Delayed tasks go to the back of the queue.
function compareTasks(a, b) {
  return ((a.status === "delayed") - (b.status === "delayed")) ||
         (RANK[a.priority] - RANK[b.priority]) ||
         (new Date(a.deadline) - new Date(b.deadline));
}

// Step 3: first free gap that fits the duration
function findFreeStart(busy, dayStart, duration) {
  let cursor = dayStart;
  const sorted = [...busy].sort((a, b) => a.start - b.start);
  for (const b of sorted) {
    if (b.start - cursor >= duration) break;
    cursor = Math.max(cursor, b.end);
  }
  return cursor;
}

// Step 4: any two slots that overlap
function detectConflicts(slots) {
  const found = [], s = [...slots].sort((a, b) => a.start - b.start);
  for (let i = 0; i < s.length; i++)
    for (let j = i + 1; j < s.length; j++)
      if (s[j].start < s[i].end) found.push([s[i], s[j]]);
  return found;
}

function generateSchedule() {
  const dayStart = toMin(state.settings.start), dayEnd = toMin(state.settings.end);
  // Completed tasks keep their old slot so finished work is preserved
  const busy = state.schedule.slots.filter(s => { const t = getTask(s.taskId); return t && t.status === "completed"; });
  const slots = busy.map(s => ({ ...s })), unscheduled = [];
  const queue = state.tasks.filter(t => t.status !== "completed").sort(compareTasks);

  for (const t of queue) {
    const start = findFreeStart(slots, dayStart, t.duration), end = start + t.duration;
    if (end > dayEnd) { unscheduled.push({ taskId: t.id, reason: "No free time left in the available hours." }); continue; }
    if (slotDate(end) > new Date(t.deadline)) { unscheduled.push({ taskId: t.id, reason: "Would finish after its deadline." }); continue; }
    slots.push({ taskId: t.id, start, end });
  }
  state.schedule = { slots, unscheduled };
}

// Dynamic rescheduling: mark delayed, then rebuild the remaining schedule
function delayTask(id) {
  const t = getTask(id);
  if (!t || t.status === "completed") return;
  t.status = "delayed"; regenerate(); toast("Task delayed. Schedule updated.");
}
function regenerate() { generateSchedule(); save(); renderAll(); }

function renderSchedule() {
  document.getElementById("window-label").textContent = "Available hours: " + state.settings.start + " to " + state.settings.end;
  const slots = [...state.schedule.slots].sort((a, b) => a.start - b.start);
  const conflicts = detectConflicts(slots);
  document.getElementById("conflicts").innerHTML = conflicts.length
    ? conflicts.map(c => '<div class="warn">Conflict: ' + esc(getTask(c[0].taskId).title) + " overlaps " + esc(getTask(c[1].taskId).title) + "</div>").join("")
    : '<p class="note">No overlapping time slots detected.</p>';
  document.getElementById("timeline").innerHTML = slots.length
    ? slots.map(s => { const t = getTask(s.taskId);
        return '<div class="slot' + (t.status === "completed" ? " done" : "") + '"><span class="time">' + fmtTime(s.start) + " – " + fmtTime(s.end) + '</span><span class="name">' + esc(t.title) +
          '</span><span class="badge ' + t.priority + '">' + t.priority + "</span>" + (t.status === "delayed" ? '<span class="badge">Delayed</span>' : "") + "</div>"; }).join("")
    : '<p class="empty">Nothing scheduled. Add tasks, then regenerate.</p>';
  const u = state.schedule.unscheduled;
  document.getElementById("unscheduled").innerHTML = u.length
    ? u.map(x => '<div class="item"><span>' + esc(getTask(x.taskId).title) + '</span><span class="muted">' + x.reason + "</span></div>").join("")
    : '<p class="empty">Every pending task fits in your day.</p>';
}
