async function uploadCSV() {
    const file = document.getElementById('csvFile').files[0];
    if (!file) {
        document.getElementById("uploadStatus").textContent = "Pick a CSV first.";
    }
    const content = await file.text();

    const resp = await fetch("/uploadText", {
        method: "POST",
        headers: { "Content-Type": "application/json; charset=utf-8" },
        body: JSON.stringify({ filename: file.name, content })
    });

    document.getElementById("uploadStatus").textContent = await resp.text();
}



async function parseDSL() {
    const DSL_input = document.getElementById("dsl_input").value;

    const resp = await fetch("/parse", {
        method: "POST",
        headers: { "Content-Type": "text/plain; charset=utf-8" },
        body: DSL_input
    })

    const DSL_result = await resp.text();

    document.getElementById("result").innerText = DSL_result;
}


