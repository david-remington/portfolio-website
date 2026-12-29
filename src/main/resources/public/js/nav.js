// Collapsible primary navigation for narrow screens.
//
// Without JavaScript, narrow screens get a non-sticky header with the links
// wrapping onto a second row. This script opts in to the collapsed menu by
// marking <html> with "js-nav", which styles.css uses to keep the header
// sticky on one row and hide the links behind the toggle button.
(function () {
    document.documentElement.classList.add("js-nav");

    function init() {
        const toggle = document.querySelector(".nav-toggle");
        const menu = toggle && document.getElementById(toggle.getAttribute("aria-controls"));
        if (!toggle || !menu) return;

        const header = toggle.closest(".site-header");
        // Keep in step with the narrow-screen breakpoint in styles.css.
        const narrow = window.matchMedia("(max-width: 720px)");

        function setOpen(open) {
            toggle.setAttribute("aria-expanded", String(open));
            header.classList.toggle("menu-open", open);
        }

        const isOpen = () => toggle.getAttribute("aria-expanded") === "true";

        toggle.addEventListener("click", () => setOpen(!isOpen()));

        // Following a link closes the menu, so the page isn't left covered.
        menu.addEventListener("click", (event) => {
            if (event.target.closest("a")) setOpen(false);
        });

        document.addEventListener("keydown", (event) => {
            if (event.key === "Escape" && isOpen()) {
                setOpen(false);
                toggle.focus();
            }
        });

        document.addEventListener("click", (event) => {
            if (isOpen() && !header.contains(event.target)) setOpen(false);
        });

        // Tabbing out of the header closes the menu, so it can't cover the newly
        // focused element. (relatedTarget is null when focus leaves the page.)
        header.addEventListener("focusout", (event) => {
            if (isOpen() && event.relatedTarget && !header.contains(event.relatedTarget)) setOpen(false);
        });

        // Widening past the breakpoint shows the full nav, so drop the open state.
        narrow.addEventListener("change", (event) => {
            if (!event.matches) setOpen(false);
        });
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", init);
    } else {
        init();
    }
})();
