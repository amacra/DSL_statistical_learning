/**
 * --- Global variables for static page elements ---
 */

// Buttons
const uploadBtn = document.getElementById("uploadBtn");
const runBtn = document.getElementById("runBtn");
const clearBtn = document.getElementById("clearBtn");
const resetBtn = document.getElementById("resetBtn");
const downloadResultsBtn = document.getElementById("downloadResultsBtn");
const downloadPDFBtn = document.getElementById("downloadPDFBtn");

// User input
const fileInput = document.getElementById("csvFileInput");
const DSLInput = document.getElementById("dsl-input");

// Output
const generatorOutput = document.getElementById("output-results");
let lastRunTime = document.getElementById("last-run");

// Errors
const uploadStatus = document.getElementById("upload-status");
const outputStatus = document.getElementById("output-status");

// Status Indicator
const statusEl = document.getElementById("status");
const statusTextEl = document.getElementById("status-text");

// Stores most recent Markdown file
let lastMarkdown = "";



/**
 * --- Event Listeners for buttons ---
 */

fileInput.addEventListener("change", uploadCSV);
runBtn.addEventListener("click", generateAndRender);
clearBtn.addEventListener("click", clearInput);
resetBtn.addEventListener("click", clearPage);
downloadPDFBtn.addEventListener("click", downloadPDF);

downloadResultsBtn.addEventListener("click", () => {
    window.location.href = "/downloadResults";
});



uploadBtn.addEventListener("click", () => {
    // Only the button opens the file selection dialog
    fileInput.click();
});



/**
 * --- Functionality for buttons ---
 */

// Upload the CSV file from user's computer
async function uploadCSV() {
    const file = fileInput.files[0];

    // Checks if user has uploaded a file
    if (!file) {
        setUploadMsg("Please choose a CSV file first.", true);
        return;
    }

    try {
        // Attempt to upload the file
        setUploadMsg(`Uploading ${file.name}...`, false);
        uploadBtn.disabled = true;

        const content = await file.text();

        // Store the file in output/uploads (handled by server)
        const resp = await fetch("/uploadText", {
            method: "POST",
            headers: { "Content-Type": "application/json; charset=utf-8" },
            body: JSON.stringify({ filename: file.name, content })
        });

        const msg = await resp.text(); // read once

        if (!resp.ok) {
            setUploadMsg(msg || `Upload failed (${resp.status})`, true);
            return;
        }
        setUploadMsg(msg || `Uploaded ${file.name}.`, false);

    } catch (err) {
        console.error(err);
        setUploadMsg("Upload failed. Please try again.", true);
        setStatus("error");

    } finally {
        uploadBtn.disabled = false;
        fileInput.value = ""; // lets user upload the same file again later
    }
}


// Calls the pipeline to generate and display results
async function generateAndRender() {

    // Checks if user has input any DSL
    if (!DSLInput.value) {
        showOutputError("Please enter your DSL code first.");
        setStatus("error");
        return;
    }

    setStatus("running");
    clearOutputError();

    try {
        const md = await fetchOrThrow('/generate', {
            method: "POST",
            headers: { "Content-Type": "text/plain; charset=utf-8" },
            body: DSLInput.value
        });

        // Display the output
        generatorOutput.innerHTML  = await Promise.resolve(marked.parse(md)); // don't change or it breaks
        // Cache-bust plot images so the browser fetches fresh versions
        generatorOutput.querySelectorAll('img').forEach(img => {
            img.src = img.src.split('?')[0] + '?t=' + Date.now();
        });
        lastMarkdown = md;
        setStatus("done");
        setLastRun();
        showOutputHint("Done! Download the resulting CSV file using \"Download Results (.zip)\" above.");

    } catch (err) {
        setStatus("error");
        console.error(err);
        showOutputError(err.message);
        generatorOutput.innerHTML = "";
    }
}

// Clears the input when Clear button is pressed
function clearInput() {
    DSLInput.value = "";
    uploadStatus.textContent = "";
    setStatus("idle");
}

// Clears the input & output when Reset button is pressed
function clearPage() {
    DSLInput.value = "";
    uploadStatus.textContent = "";
    generatorOutput.innerHTML = "";
    lastRunTime.textContent = "-";
    lastMarkdown = "";
    setStatus("idle");
    clearOutputError();
}


// Saves the output Markdown file to the user's computer
function downloadMarkdown() {
    if (!lastMarkdown) {
        showOutputError("No results to download yet. Click Run first.");
        setStatus("error");
        return;
    }

    const blob = new Blob([lastMarkdown], { type: "text/markdown;charset=utf-8" });
    const url = URL.createObjectURL(blob);

    const a = document.createElement("a");
    a.href = url;
    a.download = "report.md";   // filename on user's computer
    document.body.appendChild(a);
    a.click();
    a.remove();

    URL.revokeObjectURL(url);
}

function downloadPDF() {
    const reportHtml = document.getElementById("output-results").innerHTML;

    const w = window.open("", "_blank");
    w.document.open();
    w.document.write(`
    <!doctype html>
    <html>
      <head>
        <meta charset="utf-8">
        <title>DSL Report</title>
        <style>
          body { font-family: system-ui, -apple-system, Segoe UI, Roboto, Arial, sans-serif; padding: 24px; }
          img { max-width: 100%; height: auto; }
          pre, code { font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace; }
          pre { white-space: pre-wrap; word-break: break-word; }
          h1,h2,h3 { margin: 16px 0 8px; }
        </style>
      </head>
      <body>
        ${reportHtml}
      </body>
    </html>
  `);
    w.document.close();

    // Give images a moment to load before printing
    w.onload = () => {
        w.focus();
        w.print();
    };
}



/**
 * --- Helper functions ---
 */

// Helper function to update the Status indicator
function setStatus(state) {
    // remove the previous state
    statusEl.classList.remove(
        "status--idle",
        "status--running",
        "status--done",
        "status--error"
    );

    statusEl.classList.add(`status--${state}`);

    if (state === "idle") statusTextEl.textContent = "Idle";
    if (state === "running") statusTextEl.textContent = "Running...";
    if (state === "done") statusTextEl.textContent = "Done";
    if (state === "error") statusTextEl.textContent = "Error";
}

// Sets the 'Last Run' indicator to current time
function setLastRun() {
    let now = new Date();
    const timeOptions = {
        hour: '2-digit',
        minute: '2-digit',
        hour12: false
    };
    const formattedTime = now.toLocaleTimeString('en-US', timeOptions);

    lastRunTime.textContent = formattedTime;
}

// Fetches from backend (if success), or throws error
async function fetchOrThrow(url, options) {
    const resp = await fetch(url, options);

    const contentType = resp.headers.get("content-type") || "";
    const bodyText = await resp.text(); // read once

    if (resp.ok) return bodyText;

    // If the server ever returns HTML, don't show it raw
    const looksLikeHtml = contentType.includes("text/html") || /<\/?[a-z][\s\S]*>/i.test(bodyText);
    const msg = looksLikeHtml
        ? `Request failed (${resp.status}). Server returned an HTML error page — check server logs.`
        : (bodyText || `Request failed (${resp.status}).`);

    throw new Error(msg);
}

// Displays the output error
function showOutputError(message) {
    outputStatus.textContent = message;   // safe
    outputStatus.classList.remove("muted");
    outputStatus.classList.add("error");
}

// Displays a success/info hint in the output status area
function showOutputHint(message) {
    outputStatus.textContent = message;
    outputStatus.classList.remove("muted", "error");
    outputStatus.classList.add("success");
}

// Removes the output error
function clearOutputError() {
    outputStatus.textContent = "";
    outputStatus.classList.remove("error", "success");
    outputStatus.classList.add("muted");
}

// Sets the file upload status message
function setUploadMsg(message, isError) {
    uploadStatus.textContent = message;
    uploadStatus.className = isError ? "error" : "muted";
}