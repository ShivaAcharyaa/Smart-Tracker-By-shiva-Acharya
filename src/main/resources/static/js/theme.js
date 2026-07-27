// Applied synchronously (not deferred) so the correct theme is set before
// first paint - avoids a flash of the wrong theme on page load.
(function () {
    const saved = localStorage.getItem('smarttrack-theme') || 'dark';
    document.documentElement.setAttribute('data-theme', saved);
})();

/**
 * Switches the active theme and persists the choice. Used by the
 * light/dark toggle on the Settings page.
 */
function setTheme(mode) {
    document.documentElement.setAttribute('data-theme', mode);
    localStorage.setItem('smarttrack-theme', mode);
}
