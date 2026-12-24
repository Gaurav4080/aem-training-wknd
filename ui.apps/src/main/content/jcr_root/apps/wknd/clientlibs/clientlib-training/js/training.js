/*
 * Training demos that run in the BROWSER (client side).
 * Several components load this library, so it guards against running twice.
 */
(function () {
    "use strict";
    if (window.wkndTrainingLoaded) {
        return;
    }
    window.wkndTrainingLoaded = true;

    function escapeHtml(value) {
        var div = document.createElement("div");
        div.textContent = value == null ? "" : String(value);
        return div.innerHTML;
    }

    // Client-side card: fetch the Sling Model as JSON and build the HTML here.
    function renderClientCards() {
        document.querySelectorAll("[data-training-client-card]").forEach(function (el) {
            var url = el.getAttribute("data-training-client-card");
            fetch(url, { credentials: "same-origin" })
                .then(function (r) { return r.json(); })
                .then(function (card) {
                    el.innerHTML =
                        '<p class="cmp-training__badge">Rendered in the BROWSER at ' + new Date().toLocaleTimeString() +
                        " from " + escapeHtml(url) + "</p>" +
                        '<h3 class="cmp-training__title">' + escapeHtml(card.title) + "</h3>" +
                        (card.text ? "<p>" + escapeHtml(card.text) + "</p>" : "") +
                        '<ul class="cmp-training__facts"><li>OSGi greeting: ' + escapeHtml(card.greeting) +
                        "</li><li>Model built on the server at " + escapeHtml(card.renderedAt) + "</li></ul>";
                })
                .catch(function (e) {
                    el.innerHTML = '<p class="cmp-training__badge">Could not load ' + escapeHtml(url) + ": " + escapeHtml(e) + "</p>";
                });
        });
    }

    // Personal greeting: the only uncached request on the page.
    function loadPersonalGreetings() {
        document.querySelectorAll("[data-training-whoami]").forEach(function (el) {
            var out = el.querySelector("[data-training-whoami-out]");
            fetch(el.getAttribute("data-training-whoami"), { credentials: "same-origin", cache: "no-store" })
                .then(function (r) { return r.json(); })
                .then(function (me) {
                    out.textContent = "Hello, " + me.userId + " (served at " + me.servedAt + ")";
                })
                .catch(function () {
                    out.textContent = "could not load the personal part";
                });
        });
    }

    // Data layer: push events where analytics and personalisation tools listen.
    function wireDataLayer() {
        window.adobeDataLayer = window.adobeDataLayer || [];
        document.querySelectorAll("[data-training-datalayer]").forEach(function (box) {
            var log = box.querySelector("[data-training-dl-log]");
            box.querySelectorAll("[data-training-dl-event]").forEach(function (button) {
                button.addEventListener("click", function () {
                    var event = {
                        event: "training:click",
                        eventInfo: {
                            label: button.getAttribute("data-training-dl-event"),
                            page: document.title,
                            time: new Date().toISOString()
                        }
                    };
                    window.adobeDataLayer.push(event);
                    console.log("Pushed to adobeDataLayer:", event);
                    log.textContent = "adobeDataLayer.push(" + JSON.stringify(event, null, 2) + ")\n\n" + log.textContent;
                });
            });
        });
    }

    function init() {
        renderClientCards();
        loadPersonalGreetings();
        wireDataLayer();
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", init);
    } else {
        init();
    }
}());
