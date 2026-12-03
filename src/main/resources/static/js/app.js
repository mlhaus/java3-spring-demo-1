// Progressive enhancement for the results page. Everything here has a plain-HTML fallback:
// the filters work with the search button, and each card is an ordinary link to /shoes/{id}.
(function () {
    'use strict';

    var form = document.querySelector('form.search');
    if (form) {
        // Leave empty and default-valued fields out of the URL so links stay short.
        form.addEventListener('submit', function () {
            form.querySelectorAll('input[name], select[name]').forEach(function (field) {
                var value = field.value.trim();
                if (value === '' || value === field.dataset.default) {
                    field.disabled = true;
                }
            });
        });
        form.querySelectorAll('[data-autosubmit]').forEach(function (select) {
            select.addEventListener('change', function () {
                form.requestSubmit();
            });
        });
        // A page restored from the back/forward cache would otherwise keep the fields disabled.
        window.addEventListener('pageshow', function () {
            form.querySelectorAll('[disabled]').forEach(function (field) {
                field.disabled = false;
            });
        });
    }

    // The standalone detail page has its own small language form.
    document.querySelectorAll('form.lang-menu select').forEach(function (select) {
        select.addEventListener('change', function () {
            select.form.submit();
        });
    });

    var dialog = document.getElementById('detail-dialog');
    if (!dialog || typeof dialog.showModal !== 'function') {
        return;
    }
    var content = dialog.querySelector('.detail-dialog-content');

    function showStatus(text) {
        var status = document.createElement('p');
        status.className = 'detail-dialog-status';
        status.textContent = text;
        content.replaceChildren(status);
    }

    function openDetail(url) {
        showStatus(dialog.dataset.loading);
        dialog.showModal();
        document.body.classList.add('has-dialog');
        var fragmentUrl = url + (url.indexOf('?') === -1 ? '?' : '&') + 'fragment=true';
        fetch(fragmentUrl, {headers: {'X-Requested-With': 'fetch'}})
            .then(function (response) {
                if (!response.ok) {
                    throw new Error('HTTP ' + response.status);
                }
                return response.text();
            })
            .then(function (html) {
                // The markup comes from our own server, where Thymeleaf has already escaped the data.
                var parsed = new DOMParser().parseFromString(html, 'text/html');
                content.replaceChildren.apply(content, Array.from(parsed.body.childNodes));
                dialog.scrollTop = 0;
                var close = content.querySelector('[data-close]');
                if (close) {
                    close.focus();
                }
            })
            .catch(function () {
                showStatus(dialog.dataset.failed);
            });
    }

    document.addEventListener('click', function (event) {
        // Let the browser handle ctrl/cmd/middle clicks, which open the full page in a new tab.
        if (event.defaultPrevented || event.button !== 0
            || event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) {
            return;
        }
        var card = event.target.closest('a[data-detail]');
        if (card) {
            event.preventDefault();
            openDetail(card.getAttribute('href'));
            return;
        }
        if (event.target.closest('#detail-dialog [data-close]') || event.target === dialog) {
            event.preventDefault();
            dialog.close();
        }
    });

    dialog.addEventListener('close', function () {
        document.body.classList.remove('has-dialog');
        content.replaceChildren();
    });
})();
