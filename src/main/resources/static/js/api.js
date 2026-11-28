const API = "/api/tasks";

async function getTasks() {
    const res = await fetch(API);
    if (!res.ok) throw new Error("Failed to load tasks");
    return res.json();
}

async function getStats() {
    const res = await fetch(`${API}/stats`);
    if (!res.ok) throw new Error("Failed to load stats");
    return res.json();
}

async function createTask(title, description) {
    const res = await fetch(API, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ title, description }),
    });
    if (!res.ok) throw new Error("Failed to create task");
    return res.json();
}

async function toggleTask(id) {
    const res = await fetch(`${API}/${id}/toggle`, { method: "PATCH" });
    if (!res.ok) throw new Error("Failed to toggle task");
    return res.json();
}

async function deleteTask(id) {
    const res = await fetch(`${API}/${id}`, { method: "DELETE" });
    if (!res.ok) throw new Error("Failed to delete task");
}
