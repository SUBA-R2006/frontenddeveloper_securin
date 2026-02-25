const params = new URLSearchParams(window.location.search);
const id = params.get("id");

fetch(`http://localhost:9090/cves/${id}`)
    .then(res => res.json())
    .then(data => {

        document.getElementById("details").innerHTML = `
            <h3 class="text-warning">${data.cveId}</h3>
            <hr>
            <p><strong>Source:</strong> ${data.sourceIdentifier}</p>
            <p><strong>Score:</strong> ${data.baseScore ?? "N/A"}</p>
            <p><strong>Published:</strong> ${data.published ?? "N/A"}</p>
            <p><strong>Last Modified:</strong> ${data.lastModified ?? "N/A"}</p>
            <hr>
            <p>${data.description}</p>
        `;
    });