// reports.js - summary numbers and CSS progress bars (maps to ReportManager)
function renderReports() {
  const t = state.tasks, count = s => t.filter(x => x.status === s).length;
  $("report-stats").innerHTML = stat("Total tasks", t.length) + stat("Completed", count("completed")) + stat("Pending", count("pending")) + stat("Delayed", count("delayed"));
  $("priority-bars").innerHTML = ["High", "Medium", "Low"].map(p => bar(p, t.filter(x => x.priority === p).length, t.length)).join("");
  const scheduledMin = state.schedule.slots.reduce((sum, s) => sum + (s.end - s.start), 0);
  $("completion-bars").innerHTML = bar("Tasks completed", count("completed"), t.length) +
    bar("Day filled (minutes)", scheduledMin, toMin(state.settings.end) - toMin(state.settings.start));
}
