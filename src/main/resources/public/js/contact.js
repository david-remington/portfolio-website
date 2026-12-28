// Posts the contact form to the API and reports the result.
// The server is the source of truth for validation; this only presents its answers.
(function () {
    const form = document.getElementById("contact-form");
    const status = document.getElementById("contact-status");
    if (!form || !status) return;

    function show(message, kind) {
        status.textContent = message;
        status.className = "form-status " + kind;
    }

    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        const button = form.querySelector("button[type=submit]");
        const data = Object.fromEntries(new FormData(form));
        if (!data.company) delete data.company;

        button.disabled = true;
        show("Sending…", "");
        try {
            const response = await fetch("/api/contact", {
                method: "POST",
                headers: { "Content-Type": "application/json", "Accept": "application/json" },
                body: JSON.stringify(data),
            });

            if (response.status === 202) {
                form.reset();
                show("Thanks! Your message was sent.", "success");
            } else if (response.status === 400) {
                const problem = await response.json().catch(() => ({}));
                const fields = (problem.violations || []).map((v) => v.field.split(".").pop());
                const unique = [...new Set(fields)];
                show(unique.length ? "Please check: " + unique.join(", ") + "." : "Please check the form and try again.", "error");
            } else if (response.status === 429) {
                const retry = response.headers.get("Retry-After");
                show("Too many messages. Please try again" + (retry ? " in " + Math.ceil(retry / 60) + " minute(s)." : " later."), "error");
            } else {
                show("Something went wrong. Please try again later.", "error");
            }
        } catch (e) {
            show("Network error. Please try again.", "error");
        } finally {
            button.disabled = false;
        }
    });
})();
