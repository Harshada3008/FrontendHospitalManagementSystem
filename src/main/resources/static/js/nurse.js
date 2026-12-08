function openAdd() {
    document.getElementById("addPopup").showModal();
}

function openUpdate() {
    const selected = document.querySelector(
        'input[name="selectedNurse"]:checked'
    );

    if (!selected) {
        alert("Please select a nurse.");
        return;
    }

    document.getElementById("updateId").value = selected.value;

    document.getElementById("updateName").value =
        selected.dataset.name;

    document.getElementById("updatePosition").value =
        selected.dataset.position;

    document.getElementById("updateRegistered").value =
        selected.dataset.registered;

    document.getElementById("updatePopup").showModal();
}

function closePopup(id) {
    document.getElementById(id).close();
}