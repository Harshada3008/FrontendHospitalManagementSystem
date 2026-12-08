function openAdd() {
    document.getElementById("addPopup").showModal();
}
function closePopup(id) {
    document.getElementById(id).close();
}
async function openUpdate() {
    const selected = document.querySelector('input[name="selectedRecord"]:checked');
    if (!selected) { alert("Please select a record."); return; }
    try {
        const response = await fetch("/physicians/selected?id=" + encodeURIComponent(selected.value));
        if (!response.ok) throw new Error("Request failed");
        const record = await response.json();
        const form = document.getElementById("updateForm");
        form.reset();
        form.elements.namedItem("id").value = selected.value;
        for (const field of ['name', 'position']) {
            form.elements.namedItem(field).value = record[field] ?? "";
        }
        document.getElementById("updatePopup").showModal();
    } catch (error) { alert("Unable to load selected record."); }
}
