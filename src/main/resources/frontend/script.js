/**
 * --- Global variables for static page elements ---
 */

// Buttons
const uploadBtn = document.getElementById("uploadBtn");
const runBtn = document.getElementById("runBtn");
const clearBtn = document.getElementById("clearBtn");
const resetBtn = document.getElementById("resetBtn");
const downloadBtn = document.getElementById("downloadBtn");

// User input
const fileInput = document.getElementById("csvFileInput");
const DSLInput = document.getElementById("dsl-input");

// Output
const generatorOutput = document.getElementById("output-results");
let lastRunTime = document.getElementById("last-run");

// Errors
const uploadStatus = document.getElementById("upload-status");
const outputError = document.getElementById("output-status");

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
downloadBtn.addEventListener("click", downloadResults);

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
        uploadStatus.textContent = "Please choose a CSV file first.";
        return;
    }

    try {
        // Attempt to upload the file
        uploadStatus.textContent = `Uploading ${file.name}...`;
        uploadBtn.disabled = true;

        const content = await file.text();

        // Store the file in output/uploads (handled by server)
        const resp = await fetch("/uploadText", {
            method: "POST",
            headers: { "Content-Type": "application/json; charset=utf-8" },
            body: JSON.stringify({ filename: file.name, content })
        });
        uploadStatus.textContent = await resp.text();

    } catch (err) {
        console.error(err);
        uploadStatus.textContent = "Upload failed. Please try again.";

    } finally {
        uploadBtn.disabled = false;
        fileInput.value = ""; // lets user upload the same file again later
    }
}


// Calls the pipeline to generate and display results
async function generateAndRender() {

    // Checks if user has uploaded a file
    if (!DSLInput.value) {
        generatorOutput.innerHTML = "Please enter your DSL code first.";
        return;
    }

    setStatus("running");

    try {
        // TODO: add updates to 'last run'
        // Calls the generator (handled by server)
        const resp = await fetch('/generate', {
            method: "POST",
            headers: { "Content-Type": "text/plain; charset=utf-8" },
            body: DSLInput.value
        });

        // Display the output
        const md = await resp.text();
        generatorOutput.innerHTML  = await Promise.resolve(marked.parse(md)); // don't change or it breaks
        lastMarkdown = md;
        setStatus("done");
        setLastRun();

    } catch (err) {
        setStatus("error");
        console.error(err);
        generatorOutput.innerHTML = err;
    }
}

// Clears the input when Clear button is pressed
function clearInput() {
    DSLInput.value = "";
    uploadStatus.textContent = "";
}

// Clears the input & output when Reset button is pressed
function clearPage() {
    DSLInput.value = "";
    uploadStatus.textContent = "";
    outputError.textContent = "";
    generatorOutput.innerHTML = "";
    lastRunTime.textContent = "-";
    lastMarkdown = "";
}


// Saves the output Markdown file to the user's computer
function downloadResults() {
    if (!lastMarkdown) {
        outputError.textContent = "No results to download yet. Click Run first."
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