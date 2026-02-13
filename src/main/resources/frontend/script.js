async function uploadCSV() {
    const file = document.getElementById('csv-file').files[0];
    if (!file) {
        document.getElementById("upload-status").textContent = "Pick a CSV first.";
    }
    const content = await file.text();

    const resp = await fetch("/uploadText", {
        method: "POST",
        headers: { "Content-Type": "application/json; charset=utf-8" },
        body: JSON.stringify({ filename: file.name, content })
    });

    document.getElementById("upload-status").textContent = await resp.text();
}

// This function is just for testing. Actual parsing is done in the PipelineService
/*async function parseDSL() {
    const DSL_input = document.getElementById("dsl-input").value;

    const resp = await fetch("/parse", {
        method: "POST",
        headers: { "Content-Type": "text/plain; charset=utf-8" },
        body: DSL_input
    });

    const DSL_result = await resp.text();
    document.getElementById("result").innerText = DSL_result;

    await generateAndRender();
}*/

async function generateAndRender() {
   const DSL_text = document.getElementById("dsl-input").value;

    const resp = await fetch('/generate', {
        method: "POST",
        headers: { "Content-Type": "text/plain; charset=utf-8" },
        body: DSL_text
    });

    const md = await resp.text();

    const html = await Promise.resolve(marked.parse(md)); // don't do the suggestion or it breaks
    document.getElementById("output-results").innerHTML = html;
}


