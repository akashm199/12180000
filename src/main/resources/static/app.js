const form = document.querySelector("#banner-form");
const titleInput = document.querySelector("#title");
const lineCountInputs = [...document.querySelectorAll('input[name="line-count"]')];
const lineFields = [1, 2, 3, 4].map((number) => document.querySelector(`#line-${number}`));
const themeSelect = document.querySelector("#theme");
const previewCard = document.querySelector("#preview-card");
const previewTitle = document.querySelector("#preview-title");
const previewLines = document.querySelector("#preview-lines");
const generatedImage = document.querySelector("#generated-image");
const generateButton = document.querySelector("#generate-button");
const statusMessage = document.querySelector("#status");
let generatedImageUrl;

function activeLineCount() {
    return Number(lineCountInputs.find((input) => input.checked).value);
}

function activeLines() {
    return lineFields.slice(0, activeLineCount()).map((field) => field.value.trim());
}

function updatePreview() {
    const count = activeLineCount();
    lineFields.forEach((field, index) => {
        const isVisible = index < count;
        field.hidden = !isVisible;
        field.required = isVisible;
        field.previousElementSibling.hidden = !isVisible;
    });

    previewTitle.textContent = titleInput.value.trim() || "YOUR TITLE";
    previewLines.replaceChildren(...activeLines().map((line) => {
        const element = document.createElement("span");
        element.textContent = line || "Your shayari goes here";
        return element;
    }));

    previewCard.className = `preview-card theme-${themeSelect.value}`;
    previewCard.hidden = false;
    generatedImage.hidden = true;
    if (generatedImageUrl) {
        URL.revokeObjectURL(generatedImageUrl);
        generatedImageUrl = undefined;
        generatedImage.removeAttribute("src");
    }
}

function showStatus(message, kind = "") {
    statusMessage.textContent = message;
    statusMessage.className = `status ${kind}`.trim();
}

async function errorMessage(response) {
    try {
        const body = await response.json();
        return body.detail || body.message || "Please check the title and shayari, then try again.";
    } catch {
        return "The banner could not be generated. Please try again.";
    }
}

lineCountInputs.forEach((input) => input.addEventListener("change", updatePreview));
lineFields.forEach((field) => field.addEventListener("input", updatePreview));
titleInput.addEventListener("input", updatePreview);
themeSelect.addEventListener("change", updatePreview);

form.addEventListener("submit", async (event) => {
    event.preventDefault();
    if (!form.reportValidity()) {
        return;
    }

    generateButton.disabled = true;
    showStatus("Creating your banner…");
    try {
        const response = await fetch("/api/banner", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
                title: titleInput.value.trim(),
                lines: activeLines(),
                theme: themeSelect.value
            })
        });

        if (!response.ok) {
            showStatus(await errorMessage(response), "error");
            return;
        }

        const imageBlob = await response.blob();
        generatedImageUrl = URL.createObjectURL(imageBlob);
        generatedImage.src = generatedImageUrl;
        generatedImage.hidden = false;
        previewCard.hidden = true;

        const fileName = response.headers.get("X-Banner-File-Name") || "shayari-banner.png";
        const downloadLink = document.createElement("a");
        downloadLink.href = generatedImageUrl;
        downloadLink.download = fileName;
        document.body.append(downloadLink);
        downloadLink.click();
        downloadLink.remove();
        showStatus(`Downloaded ${fileName}. A copy was saved on the server.`, "success");
    } catch {
        showStatus("Could not reach the server. Check your connection and try again.", "error");
    } finally {
        generateButton.disabled = false;
    }
});

updatePreview();
