// Frontend del gestor de tareas: JavaScript sin dependencias ni compilación.

const API = "/api";
const PAGE_SIZE = 10;

const state = { page: 1, total: 0, userId: "", users: [] };

const STATUS_LABELS = { pendiente: "Pendiente", en_curso: "En curso", completada: "Completada" };
const NEXT_STATUS = { pendiente: "en_curso", en_curso: "completada", completada: "pendiente" };
const NEXT_LABEL = { pendiente: "Empezar", en_curso: "Completar", completada: "Reabrir" };

async function api(path, options = {}) {
  const response = await fetch(API + path, {
    headers: { "Content-Type": "application/json" },
    ...options,
  });
  if (!response.ok) {
    const body = await response.json().catch(() => ({}));
    const detail = typeof body.message === "string" && body.message ? body.message : "Error " + response.status;
    throw new Error(detail);
  }
  return response.status === 204 ? null : response.json();
}

function userName(id) {
  const user = state.users.find((u) => u.id === id);
  return user ? user.name : "Sin asignar";
}

function formatDate(iso) {
  return new Date(iso + "T00:00:00").toLocaleDateString("es-ES");
}

async function loadUsers() {
  state.users = await api("/users");
  for (const selectId of ["user-filter", "user_id"]) {
    const select = document.getElementById(selectId);
    for (const user of state.users) {
      const option = document.createElement("option");
      option.value = user.id;
      option.textContent = user.name;
      select.appendChild(option);
    }
  }
}

function renderTask(task) {
  const li = document.createElement("li");
  li.className = "task " + task.status;

  const info = document.createElement("div");
  const title = document.createElement("div");
  title.className = "titulo";
  title.textContent = task.title;
  info.appendChild(title);

  if (task.description) {
    const description = document.createElement("div");
    description.textContent = task.description;
    info.appendChild(description);
  }

  const meta = document.createElement("div");
  meta.className = "meta";
  const priorityClass = task.priority === "alta" ? "etiqueta prioridad-alta" : "etiqueta";
  meta.innerHTML =
    `<span class="${priorityClass}">${task.priority}</span> · ` +
    `${STATUS_LABELS[task.status]} · ${userName(task.userId)}`;
  if (task.dueDate) {
    const due = document.createElement("span");
    due.textContent = " · Vence el " + formatDate(task.dueDate);
    if (task.overdue) due.className = "vencida";
    meta.appendChild(due);
  }
  info.appendChild(meta);

  const actions = document.createElement("div");
  actions.className = "acciones";

  const advance = document.createElement("button");
  advance.textContent = NEXT_LABEL[task.status];
  advance.addEventListener("click", async () => {
    await api(`/tasks/${task.id}`, {
      method: "PATCH",
      body: JSON.stringify({ status: NEXT_STATUS[task.status] }),
    });
    loadTasks();
  });

  const remove = document.createElement("button");
  remove.className = "secundario";
  remove.textContent = "Borrar";
  remove.addEventListener("click", async () => {
    await api(`/tasks/${task.id}`, { method: "DELETE" });
    loadTasks();
  });

  actions.append(advance, remove);
  li.append(info, actions);
  return li;
}

async function loadTasks() {
  let query = `?page=${state.page}&size=${PAGE_SIZE}`;
  if (state.userId) query += `&userId=${state.userId}`;
  const data = await api("/tasks" + query);
  state.total = data.total;

  const list = document.getElementById("task-list");
  list.replaceChildren(...data.items.map(renderTask));

  const pages = Math.max(1, Math.ceil(state.total / PAGE_SIZE));
  document.getElementById("total").textContent = `(${state.total})`;
  document.getElementById("page-info").textContent = `Página ${state.page} de ${pages}`;
  document.getElementById("prev").disabled = state.page <= 1;
  document.getElementById("next").disabled = state.page >= pages;
}

document.getElementById("task-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = event.target;
  const error = document.getElementById("form-error");
  const payload = {
    title: form.title.value,
    description: form.description.value,
    priority: form.priority.value,
    dueDate: form.due_date.value || null,
    userId: form.user_id.value ? Number(form.user_id.value) : null,
  };
  try {
    await api("/tasks", { method: "POST", body: JSON.stringify(payload) });
    form.reset();
    error.hidden = true;
    state.page = 1;
    loadTasks();
  } catch (err) {
    error.textContent = err.message;
    error.hidden = false;
  }
});

document.getElementById("user-filter").addEventListener("change", (event) => {
  state.userId = event.target.value;
  state.page = 1;
  loadTasks();
});

document.getElementById("prev").addEventListener("click", () => { state.page--; loadTasks(); });
document.getElementById("next").addEventListener("click", () => { state.page++; loadTasks(); });

loadUsers().then(loadTasks);
