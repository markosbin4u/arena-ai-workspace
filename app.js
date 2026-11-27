const STORAGE_KEY = "darb-study-planner-v1";
const FOCUS_SECONDS = 25 * 60;
const ARABIC_NUMBER = new Intl.NumberFormat("ar-DZ");
const SUBJECT_PALETTE = {
  math: "#88a977",
  science: "#8999bd",
  languages: "#bf9973",
  other: "#a58bb4",
};

const SUBJECT_CARDS = [
  { key: "math", title: "الرياضيات", icon: "∑", color: "#668652", background: "#edf4e8" },
  { key: "science", title: "العلوم", icon: "◈", color: "#7183a8", background: "#eef1f8" },
  { key: "languages", title: "اللغات", icon: "Aa", color: "#a77e5c", background: "#f8f0e9" },
];

function localDateISO(date = new Date()) {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
}

function createStarterTasks() {
  const today = localDateISO();
  return [
    { id: "starter-physics", title: "مراجعة قوانين نيوتن", subject: "الفيزياء", time: "09:00", duration: 40, done: false, date: today },
    { id: "starter-math-1", title: "حل تمارين المعادلات", subject: "الرياضيات", time: "10:30", duration: 50, done: true, date: today },
    { id: "starter-english", title: "تلخيص قواعد الدرس الثالث", subject: "الإنجليزية", time: "13:00", duration: 30, done: false, date: today },
    { id: "starter-math-2", title: "مراجعة الوحدة الأولى", subject: "الرياضيات", time: "16:00", duration: 25, done: false, date: today },
  ];
}

function normalizeTask(task) {
  if (!task || typeof task !== "object" || typeof task.title !== "string" || !task.title.trim()) return null;
  const validDate = typeof task.date === "string" && /^\d{4}-\d{2}-\d{2}$/.test(task.date);
  const validTime = typeof task.time === "string" && /^\d{2}:\d{2}$/.test(task.time);
  return {
    id: String(task.id || makeId()),
    title: task.title.trim().slice(0, 90),
    subject: String(task.subject || "أخرى").slice(0, 40),
    time: validTime ? task.time : "17:00",
    duration: Math.min(240, Math.max(5, Number(task.duration) || 25)),
    done: Boolean(task.done),
    date: validDate ? task.date : localDateISO(),
  };
}

function loadState() {
  try {
    const saved = JSON.parse(window.localStorage.getItem(STORAGE_KEY) || "null");
    if (saved && Array.isArray(saved.tasks)) {
      return {
        tasks: saved.tasks.map(normalizeTask).filter(Boolean),
        focusMinutes: Math.max(0, Math.floor(Number(saved.focusMinutes) || 0)),
      };
    }
  } catch (error) {
    console.warn("Could not load the saved study plan.", error);
  }
  return { tasks: createStarterTasks(), focusMinutes: 0 };
}

const state = loadState();
let currentFilter = "all";
let remainingSeconds = FOCUS_SECONDS;
let timerRunning = false;
let timerDeadline = null;
let timerInterval = null;
let toastTimeout = null;

const elements = {
  todayDate: document.getElementById("todayDate"),
  statTotal: document.getElementById("statTotal"),
  statDone: document.getElementById("statDone"),
  statDoneCaption: document.getElementById("statDoneCaption"),
  statFocus: document.getElementById("statFocus"),
  navTaskCount: document.getElementById("navTaskCount"),
  heroProgressValue: document.getElementById("heroProgressValue"),
  heroProgressText: document.getElementById("heroProgressText"),
  heroProgressBar: document.getElementById("heroProgressBar"),
  heroTaskCount: document.getElementById("heroTaskCount"),
  tasksHeadingCount: document.getElementById("tasksHeadingCount"),
  tasksList: document.getElementById("tasksList"),
  emptyState: document.getElementById("emptyState"),
  emptyTitle: document.getElementById("emptyTitle"),
  emptyText: document.getElementById("emptyText"),
  emptyAddTask: document.getElementById("emptyAddTask"),
  tasksFooterText: document.getElementById("tasksFooterText"),
  weekChart: document.getElementById("weekChart"),
  weekTotal: document.getElementById("weekTotal"),
  weekFooterText: document.getElementById("weekFooterText"),
  subjectsGrid: document.getElementById("subjectsGrid"),
  taskDialog: document.getElementById("taskDialog"),
  taskForm: document.getElementById("taskForm"),
  taskTitle: document.getElementById("taskTitle"),
  taskSubject: document.getElementById("taskSubject"),
  taskTime: document.getElementById("taskTime"),
  taskDuration: document.getElementById("taskDuration"),
  toast: document.getElementById("toast"),
  timerRing: document.getElementById("timerRing"),
  timerDisplay: document.getElementById("timerDisplay"),
  timerLabel: document.getElementById("timerLabel"),
  timerSubtitle: document.getElementById("timerSubtitle"),
  timerStart: document.getElementById("timerStart"),
};

function makeId() {
  if (window.crypto && typeof window.crypto.randomUUID === "function") return window.crypto.randomUUID();
  return `${Date.now().toString(36)}-${Math.random().toString(36).slice(2, 9)}`;
}

function saveState() {
  try {
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch (error) {
    console.warn("Could not save the study plan.", error);
    showToast("تعذّر الحفظ على هذا الجهاز.");
  }
}

function escapeHTML(value) {
  return String(value)
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#39;");
}

function numberText(value) {
  return ARABIC_NUMBER.format(Math.max(0, Number(value) || 0));
}

function taskCountText(count) {
  if (count === 0) return "٠ مهام";
  if (count === 1) return "مهمة واحدة";
  if (count === 2) return "مهمتان";
  if (count >= 3 && count <= 10) return `${numberText(count)} مهام`;
  return `${numberText(count)} مهمة`;
}

function minutesText(minutes) {
  const value = Math.max(0, Math.floor(Number(minutes) || 0));
  if (value >= 60) {
    const hours = Math.floor(value / 60);
    const remainder = value % 60;
    return remainder ? `${numberText(hours)} س ${numberText(remainder)} د` : `${numberText(hours)} س`;
  }
  return `${numberText(value)} د`;
}

function subjectGroup(subject) {
  const value = String(subject || "");
  if (value === "الرياضيات") return "math";
  if (["الفيزياء", "العلوم"].includes(value)) return "science";
  if (["اللغة العربية", "الإنجليزية", "الفرنسية", "اللغات"].includes(value)) return "languages";
  return "other";
}

function todayTasks() {
  const today = localDateISO();
  return state.tasks.filter((task) => task.date === today);
}

function initializeDate() {
  const now = new Date();
  const formatted = new Intl.DateTimeFormat("ar-DZ", {
    weekday: "long",
    day: "numeric",
    month: "long",
  }).format(now);
  elements.todayDate.textContent = formatted;
}

function taskRowHTML(task, index) {
  const id = escapeHTML(task.id);
  const title = escapeHTML(task.title);
  const subject = escapeHTML(task.subject);
  const group = subjectGroup(task.subject);
  const color = SUBJECT_PALETTE[group] || SUBJECT_PALETTE.other;
  const toggleLabel = task.done ? `إعادة فتح المهمة: ${title}` : `تحديد المهمة كمكتملة: ${title}`;
  const durationText = task.duration === 60 ? "ساعة" : `${numberText(task.duration)} د`;
  return `
    <article class="task-row${task.done ? " is-done" : ""}" style="animation-delay:${Math.min(index, 5) * 35}ms">
      <button class="complete-button" type="button" data-action="toggle" data-id="${id}" aria-label="${toggleLabel}" aria-pressed="${task.done}">
        <svg viewBox="0 0 16 16" aria-hidden="true"><path d="m3.5 8.2 2.8 2.8 6.2-6.3"/></svg>
      </button>
      <div class="task-main">
        <span class="task-title">${title}</span>
        <span class="task-subject"><i class="subject-dot" style="--task-color:${color}"></i>${subject}</span>
      </div>
      <div class="task-meta">
        <span class="task-time"><svg viewBox="0 0 16 16" aria-hidden="true"><circle cx="8" cy="8" r="5.8"/><path d="M8 4.5v3.8l2.3 1.4"/></svg>${escapeHTML(task.time)}</span>
        <span class="task-duration"><svg viewBox="0 0 16 16" aria-hidden="true"><circle cx="8" cy="8" r="5.8"/><path d="M8 4.8v3.5l2 1.2"/></svg>${durationText}</span>
      </div>
      <button class="delete-task" type="button" data-action="delete" data-id="${id}" aria-label="حذف المهمة: ${title}" title="حذف المهمة">
        <svg viewBox="0 0 20 20" aria-hidden="true"><path d="M4.5 6h11M8 6V4.5h4V6m2.5 0-.7 9.5H6.2L5.5 6m3 3v4m3-4v4"/></svg>
      </button>
    </article>`;
}

function renderTasks() {
  const allToday = todayTasks();
  const visible = allToday.filter((task) => {
    if (currentFilter === "pending") return !task.done;
    if (currentFilter === "done") return task.done;
    return true;
  });

  elements.tasksList.innerHTML = visible.map(taskRowHTML).join("");
  elements.emptyState.hidden = visible.length > 0;
  elements.emptyAddTask.hidden = allToday.length > 0;

  if (allToday.length === 0) {
    elements.emptyTitle.textContent = "ما في مهام لليوم بعد";
    elements.emptyText.textContent = "أضف أول مهمة وخلي خطتك تبدأ بخطوة بسيطة.";
  } else if (currentFilter === "done" && visible.length === 0) {
    elements.emptyTitle.textContent = "لسّه ما اكتملت أي مهمة";
    elements.emptyText.textContent = "كل بداية صغيرة تُحسب. اختر مهمة وابدأ فيها.";
  } else if (currentFilter === "pending" && visible.length === 0) {
    elements.emptyTitle.textContent = "أنجزت كل مهام اليوم!";
    elements.emptyText.textContent = "أحسنت، خذ استراحة تستحقها.";
  }

  const completed = allToday.filter((task) => task.done).length;
  const pending = allToday.length - completed;
  if (allToday.length === 0) {
    elements.tasksFooterText.textContent = "أضف مهمة واحدة، وابدأ يومك.";
  } else if (pending === 0) {
    elements.tasksFooterText.textContent = "أحسنت، خلصت خطة اليوم! خذ استراحة.";
  } else {
    elements.tasksFooterText.textContent = `بقي ${taskCountText(pending)} — خذها واحدة واحدة.`;
  }
}

function renderStats() {
  const allToday = todayTasks();
  const completed = allToday.filter((task) => task.done).length;
  const total = allToday.length;
  const progress = total ? Math.round((completed / total) * 100) : 0;

  elements.statTotal.textContent = numberText(total);
  elements.statDone.textContent = numberText(completed);
  elements.statFocus.textContent = minutesText(state.focusMinutes);
  elements.navTaskCount.textContent = numberText(total);
  elements.tasksHeadingCount.textContent = numberText(total);
  elements.statDoneCaption.textContent = total ? `${numberText(completed)} من ${numberText(total)} اليوم` : "بداية موفقة";
  elements.heroProgressValue.textContent = `${numberText(progress)}٪`;
  elements.heroProgressBar.style.width = `${progress}%`;
  elements.heroTaskCount.textContent = taskCountText(total);

  if (total === 0) {
    elements.heroProgressText.textContent = "ابدأ بأول مهمة";
  } else if (completed === total) {
    elements.heroProgressText.textContent = "أحسنت! أتممت الخطة";
  } else {
    elements.heroProgressText.textContent = `${numberText(completed)} من ${numberText(total)} مهام`;
  }
}

function renderSubjects() {
  const allToday = todayTasks();
  elements.subjectsGrid.innerHTML = SUBJECT_CARDS.map((subject) => {
    const grouped = allToday.filter((task) => subjectGroup(task.subject) === subject.key);
    const completed = grouped.filter((task) => task.done).length;
    const progress = grouped.length ? Math.round((completed / grouped.length) * 100) : 0;
    const taskText = grouped.length ? taskCountText(grouped.length) : "لا توجد مهام مخططة";
    const completedText = grouped.length ? `${numberText(completed)} من ${numberText(grouped.length)} مكتملة` : "أضف مهمة لهذه المادة";
    return `
      <article class="subject-card">
        <div class="subject-card-top">
          <span class="subject-icon" style="color:${subject.color};background:${subject.background}">${subject.icon}</span>
          <div class="subject-info"><strong>${subject.title}</strong><span>${taskText}</span></div>
          <span class="subject-percent">${numberText(progress)}٪</span>
        </div>
        <div class="subject-progress"><span style="width:${progress}%;background:${subject.color}"></span></div>
        <div class="subject-footer"><span>${completedText}</span><span>${grouped.length ? "خطة اليوم" : "جاهزة للتخطيط"}</span></div>
      </article>`;
  }).join("");
}

function getWeekDates() {
  const today = new Date();
  today.setHours(12, 0, 0, 0);
  const daysFromSaturday = (today.getDay() + 1) % 7;
  const saturday = new Date(today);
  saturday.setDate(today.getDate() - daysFromSaturday);
  return Array.from({ length: 7 }, (_, index) => {
    const date = new Date(saturday);
    date.setDate(saturday.getDate() + index);
    return date;
  });
}

function renderWeek() {
  const dates = getWeekDates();
  const today = localDateISO();
  const abbreviatedDays = ["س", "ح", "ن", "ث", "ر", "خ", "ج"];
  const data = dates.map((date, index) => {
    const iso = localDateISO(date);
    const completed = state.tasks.filter((task) => task.date === iso && task.done).length;
    return { iso, date, label: abbreviatedDays[index], completed, isToday: iso === today };
  });
  const maxCompleted = Math.max(1, ...data.map((day) => day.completed));
  const weeklyTotal = data.reduce((sum, day) => sum + day.completed, 0);
  elements.weekTotal.textContent = taskCountText(weeklyTotal);
  elements.weekChart.innerHTML = data.map((day) => {
    const barHeight = day.completed ? Math.max(14, (day.completed / maxCompleted) * 58) : 4;
    const weekday = new Intl.DateTimeFormat("ar-DZ", { weekday: "long", day: "numeric", month: "long" }).format(day.date);
    return `
      <div class="chart-day${day.isToday ? " is-today" : ""}" aria-label="${escapeHTML(weekday)}: ${numberText(day.completed)} مهام مكتملة">
        <span class="chart-value">${numberText(day.completed)}</span>
        <div class="chart-bar-wrap"><span class="chart-bar" style="height:${barHeight}px"></span></div>
        <span class="chart-label">${day.label}</span>
      </div>`;
  }).join("");
  elements.weekFooterText.textContent = weeklyTotal === 0 ? "خطط لأول إنجاز هذا الأسبوع" : weeklyTotal === 1 ? "إنجاز واحد في طريقك" : "هذه إنجازاتك حتى الآن";
}

function renderAll() {
  initializeDate();
  renderTasks();
  renderStats();
  renderSubjects();
  renderWeek();
}

function showToast(message) {
  elements.toast.textContent = message;
  elements.toast.classList.add("is-visible");
  window.clearTimeout(toastTimeout);
  toastTimeout = window.setTimeout(() => elements.toast.classList.remove("is-visible"), 2500);
}

function openTaskDialog() {
  if (typeof elements.taskDialog.showModal === "function") {
    elements.taskDialog.showModal();
    window.setTimeout(() => elements.taskTitle.focus(), 40);
  }
}

function closeTaskDialog() {
  if (elements.taskDialog.open) elements.taskDialog.close();
}

function resetTaskForm() {
  elements.taskForm.reset();
  elements.taskTime.value = "17:00";
  elements.taskDuration.value = "25";
}

function setFilter(filter) {
  currentFilter = filter;
  document.querySelectorAll(".filter-button").forEach((button) => {
    const selected = button.dataset.filter === filter;
    button.classList.toggle("is-selected", selected);
    button.setAttribute("aria-pressed", String(selected));
  });
  renderTasks();
}

function handleTaskAction(event) {
  const button = event.target.closest("button[data-action]");
  if (!button) return;
  const { action, id } = button.dataset;
  const task = state.tasks.find((item) => item.id === id);
  if (!task) return;

  if (action === "toggle") {
    task.done = !task.done;
    saveState();
    renderAll();
    if (task.done) showToast("أحسنت! أضفت إنجازًا جديدًا اليوم ✨");
  } else if (action === "delete") {
    state.tasks = state.tasks.filter((item) => item.id !== id);
    saveState();
    renderAll();
    showToast("تم حذف المهمة من خطتك.");
  }
}

function formatClock(seconds) {
  const minutes = Math.floor(seconds / 60);
  const remainder = seconds % 60;
  return `${String(minutes).padStart(2, "0")}:${String(remainder).padStart(2, "0")}`;
}

function updateTimerDisplay() {
  elements.timerDisplay.textContent = formatClock(remainingSeconds);
  const elapsedRatio = (FOCUS_SECONDS - remainingSeconds) / FOCUS_SECONDS;
  elements.timerRing.style.setProperty("--timer-angle", `${Math.max(0, Math.min(1, elapsedRatio)) * 360}deg`);
  elements.timerStart.textContent = timerRunning ? "إيقاف مؤقت" : remainingSeconds < FOCUS_SECONDS ? "تابع الجلسة" : "ابدأ الجلسة";
  elements.timerLabel.textContent = timerRunning ? "جلسة جارية" : remainingSeconds === 0 ? "اكتملت الجلسة" : "وقت التركيز";
  if (remainingSeconds === FOCUS_SECONDS) {
    elements.timerSubtitle.textContent = "جلسة واحدة كافية لتبدأ";
  } else if (remainingSeconds === 0) {
    elements.timerSubtitle.textContent = "أحسنت! خذ استراحة قصيرة";
    elements.timerStart.textContent = "ابدأ جلسة جديدة";
  } else {
    elements.timerSubtitle.textContent = timerRunning ? "أنت ماشي بشكل ممتاز" : "وقفت مؤقتًا — وقتك محفوظ";
  }
}

function finishTimer() {
  timerRunning = false;
  timerDeadline = null;
  window.clearInterval(timerInterval);
  timerInterval = null;
  remainingSeconds = 0;
  state.focusMinutes += FOCUS_SECONDS / 60;
  saveState();
  updateTimerDisplay();
  renderStats();
  showToast("اكتملت جلسة التركيز! أحسنت 🌿");
}

function tickTimer() {
  if (!timerRunning || !timerDeadline) return;
  remainingSeconds = Math.max(0, Math.ceil((timerDeadline - Date.now()) / 1000));
  if (remainingSeconds === 0) {
    finishTimer();
    return;
  }
  updateTimerDisplay();
}

function startTimer() {
  if (timerRunning) return;
  if (remainingSeconds === 0) remainingSeconds = FOCUS_SECONDS;
  timerRunning = true;
  timerDeadline = Date.now() + remainingSeconds * 1000;
  timerInterval = window.setInterval(tickTimer, 250);
  updateTimerDisplay();
}

function pauseTimer() {
  if (!timerRunning) return;
  remainingSeconds = Math.max(0, Math.ceil((timerDeadline - Date.now()) / 1000));
  timerRunning = false;
  timerDeadline = null;
  window.clearInterval(timerInterval);
  timerInterval = null;
  updateTimerDisplay();
  showToast("تم إيقاف الجلسة مؤقتًا، وقتك محفوظ.");
}

function resetTimer() {
  timerRunning = false;
  timerDeadline = null;
  window.clearInterval(timerInterval);
  timerInterval = null;
  remainingSeconds = FOCUS_SECONDS;
  updateTimerDisplay();
  showToast("تمت إعادة ضبط المؤقت.");
}

function attachNavigation() {
  const navLinks = Array.from(document.querySelectorAll(".nav-link"));
  navLinks.forEach((link) => {
    link.addEventListener("click", () => {
      navLinks.forEach((item) => item.classList.toggle("is-active", item === link));
    });
  });

  if ("IntersectionObserver" in window) {
    const sections = ["overview", "tasks", "subjects", "focus"]
      .map((id) => document.getElementById(id))
      .filter(Boolean);
    const observer = new IntersectionObserver((entries) => {
      const visible = entries.filter((entry) => entry.isIntersecting).sort((a, b) => b.intersectionRatio - a.intersectionRatio)[0];
      if (!visible) return;
      const activeId = visible.target.id;
      navLinks.forEach((link) => link.classList.toggle("is-active", link.dataset.nav === activeId));
    }, { rootMargin: "-18% 0px -65% 0px", threshold: [0, .15, .35] });
    sections.forEach((section) => observer.observe(section));
  }
}

function attachEvents() {
  document.getElementById("openTaskDialog").addEventListener("click", openTaskDialog);
  document.getElementById("panelAddTask").addEventListener("click", openTaskDialog);
  document.getElementById("emptyAddTask").addEventListener("click", openTaskDialog);
  document.getElementById("closeTaskDialog").addEventListener("click", closeTaskDialog);
  document.getElementById("cancelTask").addEventListener("click", closeTaskDialog);

  elements.taskDialog.addEventListener("click", (event) => {
    if (event.target === elements.taskDialog) closeTaskDialog();
  });
  elements.taskDialog.addEventListener("close", resetTaskForm);
  elements.taskForm.addEventListener("submit", (event) => {
    event.preventDefault();
    const title = elements.taskTitle.value.trim();
    if (!title) {
      elements.taskTitle.focus();
      return;
    }
    state.tasks.push({
      id: makeId(),
      title,
      subject: elements.taskSubject.value,
      time: elements.taskTime.value || "17:00",
      duration: Number(elements.taskDuration.value) || 25,
      done: false,
      date: localDateISO(),
    });
    saveState();
    setFilter("all");
    renderAll();
    closeTaskDialog();
    showToast("أُضيفت المهمة إلى خطة اليوم.");
  });

  elements.tasksList.addEventListener("click", handleTaskAction);
  document.querySelectorAll(".filter-button").forEach((button) => {
    button.addEventListener("click", () => setFilter(button.dataset.filter));
  });
  elements.timerStart.addEventListener("click", () => timerRunning ? pauseTimer() : startTimer());
  document.getElementById("timerReset").addEventListener("click", resetTimer);
  document.getElementById("heroFocusButton").addEventListener("click", () => {
    document.getElementById("focus").scrollIntoView({ behavior: "smooth", block: "center" });
    if (!timerRunning) startTimer();
  });
  attachNavigation();
}

renderAll();
updateTimerDisplay();
attachEvents();
