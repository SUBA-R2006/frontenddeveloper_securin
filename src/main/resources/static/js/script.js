let currentPage = 0;

function getSeverity(score) {
    if (!score) return "N/A";
    if (score >= 9) return "Critical";
    if (score >= 7) return "High";
    if (score >= 4) return "Medium";
    return "Low";
}

function getBadgeColor(score) {
    if (!score) return "secondary";
    if (score >= 9) return "danger";
    if (score >= 7) return "warning";
    if (score >= 4) return "info";
    return "success";
}

function loadData() {

    const size = document.getElementById("pageSize").value;

    fetch(`http://localhost:9090/cves/list?page=${currentPage}&size=${size}`)
        .then(res => res.json())
        .then(data => {

            document.getElementById("totalRecords").innerText =
                data.totalElements;

            let table = document.getElementById("cveTable");
            table.innerHTML = "";

            data.content.forEach(cve => {

                const severity = getSeverity(cve.baseScore);
                const badgeColor = getBadgeColor(cve.baseScore);

                let row = `
                    <tr onclick="viewDetails('${cve.cveId}')"
                        style="cursor:pointer;">
                        <td>${cve.cveId}</td>
                        <td>
                            <span class="badge bg-${badgeColor}">
                                ${severity}
                            </span>
                        </td>
                        <td>${cve.baseScore ?? "N/A"}</td>
                        <td>${cve.published ?? "N/A"}</td>
                    </tr>
                `;

                table.innerHTML += row;
            });
        });
}

function nextPage() {
    currentPage++;
    loadData();
}

function prevPage() {
    if (currentPage > 0) {
        currentPage--;
        loadData();
    }
}

function viewDetails(id) {
    window.location.href = `details.html?id=${id}`;
}

document.getElementById("pageSize").addEventListener("change", () => {
    currentPage = 0;
    loadData();
});

loadData();