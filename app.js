const STORAGE_KEY = "darb-study-planner-v1";
const PROFILE_STORAGE_KEY = "darb-study-profile-v1";
const FOCUS_SECONDS = 25 * 60;
const ARABIC_NUMBER = new Intl.NumberFormat("ar-DZ");
const SUBJECT_PALETTE = {
  math: "#658b56",
  science: "#7889b0",
  languages: "#b48762",
  other: "#9878a5",
};
const PRIORITY_LABELS = { high: "عالية", normal: "عادية", low: "منخفضة" };
const SUBJECT_CARDS = [
  { key: "math", title: "الرياضيات", icon: "∑", color: "#668652", background: "#edf4e8" },
  { key: "science", title: "العلوم", icon: "◈", color: "#7183a8", background: "#eef1f8" },
  { key: "languages", title: "اللغات", icon: "Aa", color: "#a77e5c", background: "#f8f0e9" },
];

const FEMININE_ORDINALS = ["الأولى", "الثانية", "الثالثة", "الرابعة", "الخامسة", "السادسة", "السابعة", "الثامنة", "التاسعة", "العاشرة", "الحادية عشرة", "الثانية عشرة"];
const MASCULINE_ORDINALS = ["الأول", "الثاني", "الثالث", "الرابع", "الخامس", "السادس", "السابع", "الثامن", "التاسع", "العاشر", "الحادي عشر", "الثاني عشر"];

function makeStudyStage(value, label, start, end, formatYear) {
  return {
    value,
    label,
    years: Array.from({ length: end - start + 1 }, (_, index) => {
      const year = start + index;
      return { value: String(year), label: formatYear(year) };
    }),
  };
}

function feminineOrdinal(year) {
  return FEMININE_ORDINALS[year - 1] || String(year);
}

function masculineOrdinal(year) {
  return MASCULINE_ORDINALS[year - 1] || String(year);
}

const EDUCATION_SYSTEMS = {
  dz: {
    name: "الجزائر",
    stages: [
      makeStudyStage("primary", "ابتدائي", 1, 5, (year) => `السنة ${feminineOrdinal(year)} ابتدائي`),
      makeStudyStage("middle", "متوسط", 1, 4, (year) => `السنة ${feminineOrdinal(year)} متوسط`),
      makeStudyStage("secondary", "ثانوي", 1, 3, (year) => `السنة ${feminineOrdinal(year)} ثانوي`),
      makeStudyStage("university", "جامعة", 1, 6, (year) => `السنة الجامعية ${feminineOrdinal(year)}`),
    ],
  },
  ma: {
    name: "المغرب",
    stages: [
      makeStudyStage("primary", "ابتدائي", 1, 6, (year) => `السنة ${feminineOrdinal(year)} ابتدائي`),
      makeStudyStage("middle", "إعدادي", 1, 3, (year) => `السنة ${feminineOrdinal(year)} إعدادي`),
      makeStudyStage("secondary", "ثانوي تأهيلي", 1, 3, (year) => `السنة ${feminineOrdinal(year)} ثانوي تأهيلي`),
      makeStudyStage("university", "جامعة", 1, 6, (year) => `السنة الجامعية ${feminineOrdinal(year)}`),
    ],
  },
  tn: {
    name: "تونس",
    stages: [
      makeStudyStage("primary", "ابتدائي", 1, 6, (year) => `السنة ${feminineOrdinal(year)} ابتدائي`),
      makeStudyStage("middle", "إعدادي", 1, 3, (year) => `السنة ${feminineOrdinal(year)} إعدادي`),
      makeStudyStage("secondary", "ثانوي", 1, 4, (year) => `السنة ${feminineOrdinal(year)} ثانوي`),
      makeStudyStage("university", "جامعة", 1, 6, (year) => `السنة الجامعية ${feminineOrdinal(year)}`),
    ],
  },
  eg: {
    name: "مصر",
    stages: [
      makeStudyStage("primary", "ابتدائي", 1, 6, (year) => `الصف ${masculineOrdinal(year)} الابتدائي`),
      makeStudyStage("middle", "إعدادي", 1, 3, (year) => `الصف ${masculineOrdinal(year)} الإعدادي`),
      makeStudyStage("secondary", "ثانوي", 1, 3, (year) => `الصف ${masculineOrdinal(year)} الثانوي`),
      makeStudyStage("university", "جامعة", 1, 6, (year) => `السنة الجامعية ${feminineOrdinal(year)}`),
    ],
  },
  sa: {
    name: "السعودية",
    stages: [
      makeStudyStage("primary", "ابتدائي", 1, 6, (year) => `الصف ${masculineOrdinal(year)} الابتدائي`),
      makeStudyStage("middle", "متوسط", 1, 3, (year) => `الصف ${masculineOrdinal(year)} المتوسط`),
      makeStudyStage("secondary", "ثانوي", 1, 3, (year) => `الصف ${masculineOrdinal(year)} الثانوي`),
      makeStudyStage("university", "جامعة", 1, 6, (year) => `السنة الجامعية ${feminineOrdinal(year)}`),
    ],
  },
  ae: {
    name: "الإمارات",
    stages: [
      makeStudyStage("cycle1", "الحلقة الأولى", 1, 4, (year) => `الصف ${masculineOrdinal(year)}`),
      makeStudyStage("cycle2", "الحلقة الثانية", 5, 8, (year) => `الصف ${masculineOrdinal(year)}`),
      makeStudyStage("cycle3", "الحلقة الثالثة", 9, 12, (year) => `الصف ${masculineOrdinal(year)}`),
      makeStudyStage("university", "جامعة", 1, 6, (year) => `السنة الجامعية ${feminineOrdinal(year)}`),
    ],
  },
  jo: {
    name: "الأردن",
    stages: [
      makeStudyStage("basic", "التعليم الأساسي", 1, 10, (year) => `الصف ${masculineOrdinal(year)} الأساسي`),
      makeStudyStage("secondary", "الثانوي", 11, 12, (year) => `الصف ${masculineOrdinal(year)} الثانوي`),
      makeStudyStage("university", "جامعة", 1, 6, (year) => `السنة الجامعية ${feminineOrdinal(year)}`),
    ],
  },
  other: {
    name: "بلد آخر",
    stages: [
      makeStudyStage("primary", "ابتدائي", 1, 6, (year) => `السنة ${feminineOrdinal(year)} ابتدائي`),
      makeStudyStage("middle", "متوسط أو إعدادي", 1, 3, (year) => `السنة ${feminineOrdinal(year)}`),
      makeStudyStage("secondary", "ثانوي", 1, 3, (year) => `السنة ${feminineOrdinal(year)} ثانوي`),
      makeStudyStage("university", "جامعة", 1, 6, (year) => `السنة الجامعية ${feminineOrdinal(year)}`),
    ],
  },
};

function localDateISO(date = new Date()) {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
}

function parseLocalDate(iso) {
  return new Date(`${iso}T12:00:00`);
}

function shiftDate(iso, amount) {
  const date = parseLocalDate(iso);
  date.setDate(date.getDate() + amount);
  return localDateISO(date);
}

function createStarterTasks() {
  const today = localDateISO();
  return [
    { id: "starter-physics", title: "مراجعة قوانين نيوتن", subject: "الفيزياء", time: "09:00", duration: 40, priority: "high", done: false, date: today },
    { id: "starter-math-1", title: "حل تمارين المعادلات", subject: "الرياضيات", time: "10:30", duration: 50, priority: "normal", done: true, date: today },
    { id: "starter-english", title: "تلخيص قواعد الدرس الثالث", subject: "الإنجليزية", time: "13:00", duration: 30, priority: "low", done: false, date: today },
    { id: "starter-math-2", title: "مراجعة الوحدة الأولى", subject: "الرياضيات", time: "16:00", duration: 25, priority: "normal", done: false, date: today },
  ];
}

function makeId() {
  if (window.crypto && typeof window.crypto.randomUUID === "function") return window.crypto.randomUUID();
  return `${Date.now().toString(36)}-${Math.random().toString(36).slice(2, 9)}`;
}

function normalizeTask(task) {
  if (!task || typeof task !== "object" || typeof task.title !== "string" || !task.title.trim()) return null;
  const validDate = typeof task.date === "string" && /^\d{4}-\d{2}-\d{2}$/.test(task.date);
  const validTime = typeof task.time === "string" && /^\d{2}:\d{2}$/.test(task.time);
  const priorities = ["high", "normal", "low"];
  return {
    id: String(task.id || makeId()),
    title: task.title.trim().slice(0, 90),
    subject: String(task.subject || "أخرى").slice(0, 40),
    time: validTime ? task.time : "17:00",
    duration: Math.min(240, Math.max(5, Math.floor(Number(task.duration) || 25))),
    priority: priorities.includes(task.priority) ? task.priority : "normal",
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

function loadProfile() {
  try {
    const saved = JSON.parse(window.localStorage.getItem(PROFILE_STORAGE_KEY) || "null");
    if (!saved || typeof saved.name !== "string" || !saved.name.trim()) return null;
    const system = EDUCATION_SYSTEMS[saved.country];
    const stage = system?.stages.find((item) => item.value === saved.stage);
    const year = stage?.years.find((item) => item.value === String(saved.year));
    if (!system || !stage || !year) return null;
    return {
      name: saved.name.trim().slice(0, 40),
      country: saved.country,
      countryName: system.name,
      stage: stage.value,
      stageLabel: stage.label,
      year: year.value,
      yearLabel: year.label,
    };
  } catch (error) {
    console.warn("Could not load the local study profile.", error);
    return null;
  }
}

function createOption(value, label) {
  const option = document.createElement("option");
  option.value = value;
  option.textContent = label;
  return option;
}

function populateYearOptions(country, stageValue, selectedYear = "") {
  const system = EDUCATION_SYSTEMS[country] || EDUCATION_SYSTEMS.other;
  const stage = system.stages.find((item) => item.value === stageValue);
  elements.profileYear.replaceChildren(createOption("", "اختر السنة"));
  elements.profileYear.disabled = !stage;
  if (!stage) return;
  stage.years.forEach((year) => elements.profileYear.append(createOption(year.value, year.label)));
  elements.profileYear.value = stage.years.some((year) => year.value === String(selectedYear)) ? String(selectedYear) : "";
}

function populateStageOptions(country, selectedStage = "", selectedYear = "") {
  const system = EDUCATION_SYSTEMS[country] || EDUCATION_SYSTEMS.other;
  elements.profileStage.replaceChildren(createOption("", "اختر المرحلة"));
  system.stages.forEach((stage) => elements.profileStage.append(createOption(stage.value, stage.label)));
  elements.profileStage.disabled = false;
  const stageExists = system.stages.some((stage) => stage.value === selectedStage);
  elements.profileStage.value = stageExists ? selectedStage : "";
  populateYearOptions(country, stageExists ? selectedStage : "", selectedYear);
}

const state = loadState();
const APP_VIEW_LABELS = Object.freeze({
  overview: "الرئيسية",
  tasks: "مهامي",
  subjects: "موادي",
  focus: "جلسة تركيز",
});
let activeProfile = null;
let activeView = "overview";
let selectedDate = localDateISO();
let currentFilter = "all";
let editingTaskId = null;
let remainingSeconds = FOCUS_SECONDS;
let timerRunning = false;
let timerDeadline = null;
let timerInterval = null;
let toastTimeout = null;

const elements = {
  onboarding: document.getElementById("onboarding"),
  appShell: document.getElementById("appShell"),
  currentPageName: document.getElementById("currentPageName"),
  homePlanDate: document.getElementById("homePlanDate"),
  homeTaskPreview: document.getElementById("homeTaskPreview"),
  subjectsPlanDate: document.getElementById("subjectsPlanDate"),
  focusTotalTime: document.getElementById("focusTotalTime"),
  profileForm: document.getElementById("profileForm"),
  profileName: document.getElementById("profileName"),
  profileCountry: document.getElementById("profileCountry"),
  profileStage: document.getElementById("profileStage"),
  profileYear: document.getElementById("profileYear"),
  profileTitle: document.getElementById("profileTitle"),
  profileDescription: document.getElementById("profileDescription"),
  profileSubmitLabel: document.getElementById("profileSubmitLabel"),
  profileError: document.getElementById("profileError"),
  profileInitial: document.getElementById("profileInitial"),
  profileDisplayName: document.getElementById("profileDisplayName"),
  profileEducation: document.getElementById("profileEducation"),
  editProfileButton: document.getElementById("editProfileButton"),
  mobileProfileEditButton: document.getElementById("mobileProfileEditButton"),
  welcomeTitle: document.getElementById("welcomeTitle"),
  todayDate: document.getElementById("todayDate"),
  statTotal: document.getElementById("statTotal"),
  statDayLabel: document.getElementById("statDayLabel"),
  heroTasksLabel: document.getElementById("heroTasksLabel"),
  tasksDateKicker: document.getElementById("tasksDateKicker"),
  statDone: document.getElementById("statDone"),
  statDoneCaption: document.getElementById("statDoneCaption"),
  statFocus: document.getElementById("statFocus"),
  navTaskCount: document.getElementById("navTaskCount"),
  heroProgressValue: document.getElementById("heroProgressValue"),
  heroProgressText: document.getElementById("heroProgressText"),
  heroProgressBar: document.getElementById("heroProgressBar"),
  heroTaskCount: document.getElementById("heroTaskCount"),
  tasksTitleText: document.getElementById("tasksTitleText"),
  tasksHeadingCount: document.getElementById("tasksHeadingCount"),
  tasksList: document.getElementById("tasksList"),
  emptyState: document.getElementById("emptyState"),
  emptyTitle: document.getElementById("emptyTitle"),
  emptyText: document.getElementById("emptyText"),
  emptyAddTask: document.getElementById("emptyAddTask"),
  tasksFooterText: document.getElementById("tasksFooterText"),
  selectedDate: document.getElementById("selectedDate"),
  selectedDateLabel: document.getElementById("selectedDateLabel"),
  weekChart: document.getElementById("weekChart"),
  weekTitle: document.getElementById("weekTitle"),
  weekTotal: document.getElementById("weekTotal"),
  weekFooterText: document.getElementById("weekFooterText"),
  subjectsGrid: document.getElementById("subjectsGrid"),
  taskDialog: document.getElementById("taskDialog"),
  taskForm: document.getElementById("taskForm"),
  taskId: document.getElementById("taskId"),
  taskTitle: document.getElementById("taskTitle"),
  taskSubject: document.getElementById("taskSubject"),
  taskPriority: document.getElementById("taskPriority"),
  taskDate: document.getElementById("taskDate"),
  taskTime: document.getElementById("taskTime"),
  taskDuration: document.getElementById("taskDuration"),
  dialogTitle: document.getElementById("dialogTitle"),
  saveTaskLabel: document.getElementById("saveTaskLabel"),
  toast: document.getElementById("toast"),
  timerRing: document.getElementById("timerRing"),
  timerDisplay: document.getElementById("timerDisplay"),
  timerLabel: document.getElementById("timerLabel"),
  timerSubtitle: document.getElementById("timerSubtitle"),
  timerStart: document.getElementById("timerStart"),
};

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

function selectedDayTasks() {
  return state.tasks.filter((task) => task.date === selectedDate);
}

function dateLabel(iso) {
  return new Intl.DateTimeFormat("ar-DZ", {
    weekday: "long",
    day: "numeric",
    month: "long",
  }).format(parseLocalDate(iso));
}

function updateDateNavigator() {
  const today = localDateISO();
  const tomorrow = shiftDate(today, 1);
  const yesterday = shiftDate(today, -1);
  const formatted = dateLabel(selectedDate);
  let relative = "";
  if (selectedDate === today) relative = "اليوم";
  else if (selectedDate === tomorrow) relative = "غدًا";
  else if (selectedDate === yesterday) relative = "أمس";

  elements.tasksTitleText.textContent = relative ? `مهام ${relative}` : `مهام ${new Intl.DateTimeFormat("ar-DZ", { weekday: "long" }).format(parseLocalDate(selectedDate))}`;
  elements.tasksDateKicker.textContent = selectedDate === today ? "خطة اليوم" : "الخطة المحددة";
  elements.selectedDateLabel.textContent = relative ? `${relative} · ${formatted}` : formatted;
  elements.selectedDate.value = selectedDate;
  elements.taskDate.value = selectedDate;
}

function initializeDate() {
  elements.todayDate.textContent = dateLabel(localDateISO());
  updateDateNavigator();
}

function taskRowHTML(task, index) {
  const id = escapeHTML(task.id);
  const title = escapeHTML(task.title);
  const subject = escapeHTML(task.subject);
  const group = subjectGroup(task.subject);
  const color = SUBJECT_PALETTE[group] || SUBJECT_PALETTE.other;
  const priority = ["high", "normal", "low"].includes(task.priority) ? task.priority : "normal";
  const priorityText = PRIORITY_LABELS[priority];
  const toggleLabel = task.done ? `إعادة فتح المهمة: ${title}` : `تحديد المهمة كمكتملة: ${title}`;
  const durationText = task.duration === 60 ? "ساعة" : `${numberText(task.duration)} د`;
  return `
    <article class="task-row${task.done ? " is-done" : ""}" style="animation-delay:${Math.min(index, 5) * 35}ms">
      <button class="complete-button" type="button" data-action="toggle" data-id="${id}" aria-label="${toggleLabel}" aria-pressed="${task.done}">
        <svg viewBox="0 0 16 16" aria-hidden="true"><path d="m3.5 8.2 2.8 2.8 6.2-6.3"/></svg>
      </button>
      <div class="task-main">
        <span class="task-title">${title}</span>
        <span class="task-detail-line">
          <span class="task-subject"><i class="subject-dot" style="--task-color:${color}"></i>${subject}</span>
          <span class="priority-chip priority-${priority}"><i></i>أولوية ${priorityText}</span>
        </span>
      </div>
      <div class="task-meta">
        <span class="task-time"><svg viewBox="0 0 16 16" aria-hidden="true"><circle cx="8" cy="8" r="5.8"/><path d="M8 4.5v3.8l2.3 1.4"/></svg>${escapeHTML(task.time)}</span>
        <span class="task-duration"><svg viewBox="0 0 16 16" aria-hidden="true"><circle cx="8" cy="8" r="5.8"/><path d="M8 4.8v3.5l2 1.2"/></svg>${durationText}</span>
      </div>
      <div class="task-actions">
        <button class="edit-task" type="button" data-action="edit" data-id="${id}" aria-label="تعديل المهمة: ${title}" title="تعديل المهمة">
          <svg viewBox="0 0 20 20" aria-hidden="true"><path d="m12.9 4.1 3 3M4 16l3.4-.7L16.5 6.2a2.1 2.1 0 0 0-3-3L4.4 12.3z"/><path d="M11.8 4.9 15 8.1"/></svg>
        </button>
        <button class="delete-task" type="button" data-action="delete" data-id="${id}" aria-label="حذف المهمة: ${title}" title="حذف المهمة">
          <svg viewBox="0 0 20 20" aria-hidden="true"><path d="M4.5 6h11M8 6V4.5h4V6m2.5 0-.7 9.5H6.2L5.5 6m3 3v4m3-4v4"/></svg>
        </button>
      </div>
    </article>`;
}

function renderTasks() {
  const allForDay = selectedDayTasks();
  const visible = allForDay
    .filter((task) => {
      if (currentFilter === "pending") return !task.done;
      if (currentFilter === "done") return task.done;
      return true;
    })
    .sort((a, b) => Number(a.done) - Number(b.done) || a.time.localeCompare(b.time));

  elements.tasksList.innerHTML = visible.map(taskRowHTML).join("");
  elements.emptyState.hidden = visible.length > 0;
  elements.emptyAddTask.hidden = allForDay.length > 0;

  if (allForDay.length === 0) {
    elements.emptyTitle.textContent = selectedDate === localDateISO() ? "ما في مهام لليوم بعد" : `ما في مهام بتاريخ ${dateLabel(selectedDate)} بعد`;
    elements.emptyText.textContent = "أضف مهمة وحدد لها وقتًا وأولوية؛ خطتك صارت أوضح.";
  } else if (currentFilter === "done" && visible.length === 0) {
    elements.emptyTitle.textContent = "لسّه ما اكتملت أي مهمة";
    elements.emptyText.textContent = "ابدأ بمهمة واحدة، وستظهر إنجازاتك هنا.";
  } else if (currentFilter === "pending" && visible.length === 0) {
    elements.emptyTitle.textContent = "أنجزت كل مهام هذا اليوم!";
    elements.emptyText.textContent = "أحسنت، خذ استراحة تستحقها.";
  }

  const completed = allForDay.filter((task) => task.done).length;
  const pending = allForDay.length - completed;
  if (allForDay.length === 0) {
    elements.tasksFooterText.textContent = "أضف مهمة واحدة لتبدأ خطتك.";
  } else if (pending === 0) {
    elements.tasksFooterText.textContent = "أحسنت، أنهيت كل مهام هذا اليوم.";
  } else {
    elements.tasksFooterText.textContent = `باقي ${taskCountText(pending)} — ابدأ بالأعلى أولوية.`;
  }
}

function renderStats() {
  const allForDay = selectedDayTasks();
  const completed = allForDay.filter((task) => task.done).length;
  const total = allForDay.length;
  const progress = total ? Math.round((completed / total) * 100) : 0;

  elements.statTotal.textContent = numberText(total);
  elements.statDayLabel.textContent = selectedDate === localDateISO() ? "مهام اليوم" : "مهام الخطة";
  elements.heroTasksLabel.textContent = selectedDate === localDateISO() ? "مهام اليوم" : "مهام الخطة";
  elements.statDone.textContent = numberText(completed);
  elements.statFocus.textContent = minutesText(state.focusMinutes);
  elements.focusTotalTime.textContent = minutesText(state.focusMinutes);
  elements.navTaskCount.textContent = numberText(total);
  elements.tasksHeadingCount.textContent = numberText(total);
  elements.statDoneCaption.textContent = total ? `${numberText(completed)} من ${numberText(total)} مكتملة` : "ابدأ بخطوة بسيطة";
  elements.heroProgressValue.textContent = `${numberText(progress)}٪`;
  elements.heroProgressBar.style.width = `${progress}%`;
  elements.heroTaskCount.textContent = taskCountText(total);

  if (total === 0) {
    elements.heroProgressText.textContent = "أضف أول مهمة إلى خطتك";
  } else if (completed === total) {
    elements.heroProgressText.textContent = "ممتاز! أنهيت الخطة";
  } else {
    elements.heroProgressText.textContent = `${numberText(completed)} من ${numberText(total)} أُنجزت`;
  }
}

function renderSubjects() {
  const allForDay = selectedDayTasks();
  const planLabel = selectedDate === localDateISO() ? "خطة اليوم" : "الخطة المحددة";
  elements.subjectsGrid.innerHTML = SUBJECT_CARDS.map((subject) => {
    const grouped = allForDay.filter((task) => subjectGroup(task.subject) === subject.key);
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
        <div class="subject-footer"><span>${completedText}</span><span>${grouped.length ? planLabel : "جاهزة للتخطيط"}</span></div>
      </article>`;
  }).join("");
}

function getWeekDates(anchorISO = selectedDate) {
  const anchor = parseLocalDate(anchorISO);
  const daysFromSaturday = (anchor.getDay() + 1) % 7;
  const saturday = new Date(anchor);
  saturday.setDate(anchor.getDate() - daysFromSaturday);
  return Array.from({ length: 7 }, (_, index) => {
    const date = new Date(saturday);
    date.setDate(saturday.getDate() + index);
    return date;
  });
}

function renderWeek() {
  const dates = getWeekDates();
  const today = localDateISO();
  elements.weekTitle.textContent = selectedDate === today ? "هذا الأسبوع" : "أسبوع الخطة";
  const abbreviatedDays = ["س", "ح", "ن", "ث", "ر", "خ", "ج"];
  const data = dates.map((date, index) => {
    const iso = localDateISO(date);
    const tasks = state.tasks.filter((task) => task.date === iso);
    const completed = tasks.filter((task) => task.done).length;
    return { iso, date, label: abbreviatedDays[index], total: tasks.length, completed, isToday: iso === today, isSelected: iso === selectedDate };
  });
  const maxTotal = Math.max(1, ...data.map((day) => day.total));
  const plannedTotal = data.reduce((sum, day) => sum + day.total, 0);
  const completedTotal = data.reduce((sum, day) => sum + day.completed, 0);
  elements.weekTotal.textContent = taskCountText(plannedTotal);
  elements.weekChart.innerHTML = data.map((day) => {
    const barHeight = day.total ? Math.max(14, (day.total / maxTotal) * 58) : 4;
    const doneHeight = day.total ? Math.round((day.completed / day.total) * 100) : 0;
    const label = dateLabel(day.iso);
    return `
      <button class="chart-day${day.isToday ? " is-today" : ""}${day.isSelected ? " is-selected" : ""}" type="button" data-date="${day.iso}" aria-label="${escapeHTML(label)}: ${numberText(day.completed)} من ${numberText(day.total)} مهام مكتملة">
        <span class="chart-value">${numberText(day.total)}</span>
        <span class="chart-bar-wrap"><span class="chart-bar" style="height:${barHeight}px"><i class="chart-bar-fill" style="height:${doneHeight}%"></i></span></span>
        <span class="chart-label">${day.label}</span>
      </button>`;
  }).join("");
  elements.weekFooterText.textContent = plannedTotal === 0
    ? "أضف مهامًا إلى أيام الأسبوع"
    : `أُنجز ${numberText(completedTotal)} من ${numberText(plannedTotal)} مهام هذا الأسبوع`;
}

function renderOverviewPreview() {
  const tasks = selectedDayTasks().slice().sort((a, b) => Number(a.done) - Number(b.done) || a.time.localeCompare(b.time));
  const isToday = selectedDate === localDateISO();
  elements.homePlanDate.textContent = isToday ? "خطة اليوم" : `خطة ${dateLabel(selectedDate)}`;
  elements.subjectsPlanDate.textContent = isToday ? "خطة اليوم" : `خطة ${dateLabel(selectedDate)}`;
  elements.focusTotalTime.textContent = minutesText(state.focusMinutes);

  if (tasks.length === 0) {
    elements.homeTaskPreview.innerHTML = `
      <div class="preview-empty">
        <span class="preview-empty-icon" aria-hidden="true">✦</span>
        <div><strong>ابدأ بخطوة صغيرة</strong><span>أضف مهمة واحدة، وخطتك تبدأ بالوضوح.</span></div>
      </div>`;
    return;
  }

  const visible = tasks.slice(0, 2);
  const rows = visible.map((task) => `
    <article class="preview-task${task.done ? " is-done" : ""}">
      <span class="preview-time">${escapeHTML(task.time)}</span>
      <span class="preview-task-copy"><strong>${escapeHTML(task.title)}</strong><small>${escapeHTML(task.subject)} · ${task.done ? "مكتملة" : "قيد الإنجاز"}</small></span>
      <span class="preview-task-state" aria-hidden="true">${task.done ? "✓" : "•"}</span>
    </article>`).join("");
  const moreCount = tasks.length - visible.length;
  elements.homeTaskPreview.innerHTML = rows + (moreCount > 0
    ? "<p class=\"preview-more\">يوجد المزيد من المهام في المخطط.</p>"
    : "");
}

function renderAll() {
  initializeDate();
  renderTasks();
  renderStats();
  renderSubjects();
  renderWeek();
  renderOverviewPreview();
}

function showToast(message) {
  elements.toast.textContent = message;
  elements.toast.classList.add("is-visible");
  window.clearTimeout(toastTimeout);
  toastTimeout = window.setTimeout(() => elements.toast.classList.remove("is-visible"), 2500);
}

function prepareProfileForm(profile = null) {
  elements.profileForm.reset();
  elements.profileError.hidden = true;
  elements.profileError.textContent = "";
  elements.profileName.value = profile?.name || "";
  elements.profileCountry.value = profile?.country || "dz";
  populateStageOptions(elements.profileCountry.value, profile?.stage || "", profile?.year || "");
  elements.profileTitle.textContent = profile ? "عدّل ملفك الدراسي" : "خلّينا نجهّز مساحتك";
  elements.profileDescription.textContent = profile
    ? "حدّث بلدك أو مرحلتك الدراسية، وستظهر المعلومات في ملفك."
    : "اكتب اسمك واختر بلدك؛ بنعرض لك المراحل والسنوات المناسبة.";
  elements.profileSubmitLabel.textContent = profile ? "حفظ التغييرات" : "ابدأ استخدام دَرْب";
}

function showOnboarding(profile = null) {
  prepareProfileForm(profile);
  elements.appShell.hidden = true;
  elements.onboarding.hidden = false;
  window.setTimeout(() => elements.profileName.focus(), 50);
}

function activateApp(profile) {
  activeProfile = profile;
  elements.welcomeTitle.textContent = profile?.name ? `أهلًا، ${profile.name}` : "أهلًا بك في دَرْب";
  elements.profileInitial.textContent = Array.from(profile?.name || "د")[0];
  elements.profileDisplayName.textContent = profile?.name || "ملفي الدراسي";
  elements.profileEducation.textContent = profile
    ? `${profile.countryName} · ${profile.stageLabel} · ${profile.yearLabel}`
    : "بيانات الدراسة";
  elements.onboarding.hidden = true;
  elements.appShell.hidden = false;
  setAppView(viewFromLocation(), { updateUrl: false, scroll: false });
  renderAll();
}

function handleProfileSubmit(event) {
  event.preventDefault();
  const name = elements.profileName.value.trim().slice(0, 40);
  const country = elements.profileCountry.value;
  const system = EDUCATION_SYSTEMS[country];
  const stage = system?.stages.find((item) => item.value === elements.profileStage.value);
  const year = stage?.years.find((item) => item.value === elements.profileYear.value);

  if (!name || !system || !stage || !year) {
    elements.profileError.textContent = "تأكد من الاسم والبلد والمرحلة والسنة الدراسية.";
    elements.profileError.hidden = false;
    return;
  }

  const profile = {
    name,
    country,
    countryName: system.name,
    stage: stage.value,
    stageLabel: stage.label,
    year: year.value,
    yearLabel: year.label,
  };
  let saved = true;
  try {
    window.localStorage.setItem(PROFILE_STORAGE_KEY, JSON.stringify(profile));
  } catch (error) {
    saved = false;
    console.warn("Could not save the local study profile.", error);
  }
  activateApp(profile);
  showToast(saved ? `أهلًا ${name}، ملفك الدراسي جاهز.` : "تعذّر حفظ الملف، لكن تقدر تتابع استخدام دَرْب.");
}

function attachProfileEvents() {
  elements.profileCountry.addEventListener("change", () => {
    populateStageOptions(elements.profileCountry.value);
  });
  elements.profileStage.addEventListener("change", () => {
    populateYearOptions(elements.profileCountry.value, elements.profileStage.value);
  });
  elements.profileForm.addEventListener("submit", handleProfileSubmit);
  const editProfile = () => showOnboarding(activeProfile);
  elements.editProfileButton.addEventListener("click", editProfile);
  elements.mobileProfileEditButton.addEventListener("click", editProfile);
}

function openTaskDialog(task = null) {
  editingTaskId = task ? task.id : null;
  elements.taskId.value = editingTaskId || "";
  elements.dialogTitle.textContent = task ? "عدّل المهمة" : "أضف مهمة دراسية";
  elements.saveTaskLabel.textContent = task ? "احفظ التعديلات" : "أضف إلى خطتي";
  elements.taskTitle.value = task ? task.title : "";
  elements.taskSubject.value = task ? task.subject : "الرياضيات";
  elements.taskPriority.value = task ? task.priority || "normal" : "normal";
  elements.taskDate.value = task ? task.date : selectedDate;
  elements.taskTime.value = task ? task.time : "17:00";
  elements.taskDuration.value = String(task ? task.duration : 25);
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
  editingTaskId = null;
  elements.taskId.value = "";
  elements.dialogTitle.textContent = "أضف مهمة دراسية";
  elements.saveTaskLabel.textContent = "أضف إلى خطتي";
  elements.taskSubject.value = "الرياضيات";
  elements.taskPriority.value = "normal";
  elements.taskDate.value = selectedDate;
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

function setSelectedDate(value) {
  if (!/^\d{4}-\d{2}-\d{2}$/.test(value)) return;
  selectedDate = value;
  setFilter("all");
  renderAll();
}

function handleTaskAction(event) {
  const button = event.target.closest("button[data-action]");
  if (!button) return;
  const { action, id } = button.dataset;
  const task = state.tasks.find((item) => item.id === id);
  if (!task) return;

  if (action === "edit") {
    openTaskDialog(task);
    return;
  }
  if (action === "toggle") {
    task.done = !task.done;
    saveState();
    renderAll();
    if (task.done) showToast("أحسنت! أضفت إنجازًا جديدًا ✨");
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

function isAppView(view) {
  return Object.prototype.hasOwnProperty.call(APP_VIEW_LABELS, view);
}

function viewFromLocation() {
  const requested = window.location.hash.replace(/^#/, "");
  return isAppView(requested) ? requested : "overview";
}

function setAppView(view, { updateUrl = true, scroll = true } = {}) {
  const nextView = isAppView(view) ? view : "overview";
  const changed = nextView !== activeView;
  activeView = nextView;

  document.querySelectorAll(".app-view").forEach((page) => {
    const isCurrent = page.dataset.view === nextView;
    page.hidden = !isCurrent;
    page.setAttribute("aria-hidden", String(!isCurrent));
  });
  document.querySelectorAll(".nav-link").forEach((link) => {
    const isCurrent = link.dataset.nav === nextView;
    link.classList.toggle("is-active", isCurrent);
    if (isCurrent) link.setAttribute("aria-current", "page");
    else link.removeAttribute("aria-current");
  });
  elements.currentPageName.textContent = APP_VIEW_LABELS[nextView];

  if (updateUrl && window.location.hash !== `#${nextView}`) {
    try {
      window.history.pushState({ view: nextView }, "", `#${nextView}`);
    } catch (error) {
      window.location.hash = `#${nextView}`;
    }
  }
  if (scroll && changed) window.scrollTo({ top: 0, behavior: "smooth" });
}

function syncAppViewFromLocation() {
  if (elements.appShell.hidden) return;
  setAppView(viewFromLocation(), { updateUrl: false, scroll: false });
}

function attachNavigation() {
  document.querySelectorAll(".nav-link").forEach((link) => {
    link.addEventListener("click", (event) => {
      event.preventDefault();
      setAppView(link.dataset.nav);
    });
  });
  document.querySelectorAll("[data-view-link]").forEach((button) => {
    button.addEventListener("click", () => setAppView(button.dataset.viewLink));
  });
  window.addEventListener("popstate", syncAppViewFromLocation);
  window.addEventListener("hashchange", syncAppViewFromLocation);
}

function attachEvents() {
  document.getElementById("openTaskDialog").addEventListener("click", () => openTaskDialog());
  document.getElementById("panelAddTask").addEventListener("click", () => openTaskDialog());
  document.getElementById("emptyAddTask").addEventListener("click", () => openTaskDialog());
  document.getElementById("closeTaskDialog").addEventListener("click", closeTaskDialog);
  document.getElementById("cancelTask").addEventListener("click", closeTaskDialog);
  document.getElementById("previousDay").addEventListener("click", () => setSelectedDate(shiftDate(selectedDate, -1)));
  document.getElementById("nextDay").addEventListener("click", () => setSelectedDate(shiftDate(selectedDate, 1)));
  document.getElementById("goToToday").addEventListener("click", () => setSelectedDate(localDateISO()));
  elements.selectedDate.addEventListener("change", () => setSelectedDate(elements.selectedDate.value));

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
    const details = {
      title,
      subject: elements.taskSubject.value,
      priority: elements.taskPriority.value,
      date: elements.taskDate.value || selectedDate,
      time: elements.taskTime.value || "17:00",
      duration: Number(elements.taskDuration.value) || 25,
    };
    if (editingTaskId) {
      const task = state.tasks.find((item) => item.id === editingTaskId);
      if (task) Object.assign(task, details);
      showToast("تم تحديث المهمة.");
    } else {
      state.tasks.push({ id: makeId(), ...details, done: false });
      showToast("أُضيفت المهمة إلى خطتك.");
    }
    selectedDate = details.date;
    saveState();
    setFilter("all");
    renderAll();
    closeTaskDialog();
  });

  elements.tasksList.addEventListener("click", handleTaskAction);
  elements.weekChart.addEventListener("click", (event) => {
    const dayButton = event.target.closest("button[data-date]");
    if (dayButton) setSelectedDate(dayButton.dataset.date);
  });
  document.querySelectorAll(".filter-button").forEach((button) => {
    button.addEventListener("click", () => setFilter(button.dataset.filter));
  });
  elements.timerStart.addEventListener("click", () => timerRunning ? pauseTimer() : startTimer());
  document.getElementById("timerReset").addEventListener("click", resetTimer);
  document.getElementById("heroFocusButton").addEventListener("click", () => {
    setAppView("focus");
    if (!timerRunning) startTimer();
  });
  attachNavigation();
}

attachEvents();
attachProfileEvents();
updateTimerDisplay();

const savedProfile = loadProfile();
if (savedProfile) {
  activateApp(savedProfile);
} else {
  showOnboarding();
}
