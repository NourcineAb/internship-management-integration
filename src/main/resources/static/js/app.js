/* Progressive enhancement only: every page works without JavaScript except
   dynamic deliverable rows (a single row is always rendered by the server). */
(function () {
  'use strict';

  var root = document.documentElement;
  var app = document.getElementById('app');

  /* Theme and font scale preferences share storage keys with the CSR shell. */
  var readPreference = function (key, fallback) {
    try { return window.localStorage.getItem(key) || fallback; } catch (error) { return fallback; }
  };
  var writePreference = function (key, value) {
    try { window.localStorage.setItem(key, value); } catch (error) { /* Keep preference for this page. */ }
  };
  var themeButton = document.querySelector('[data-theme-toggle]');
  var scaleButtons = {
    decrease: document.querySelector('[data-font-scale-decrease]'),
    reset: document.querySelector('[data-font-scale-reset]'),
    increase: document.querySelector('[data-font-scale-increase]')
  };
  var scaleOutput = document.querySelector('[data-font-scale-value]');
  var currentScale = Number(readPreference('im.ui.fontScale', root.style.getPropertyValue('--ui-scale') || '1'));
  if (!Number.isFinite(currentScale)) { currentScale = 1; }
  var clampScale = function (scale) {
    return Math.round(Math.min(1.4, Math.max(0.9, Math.round(scale * 10) / 10)) * 10) / 10;
  };
  var renderScale = function () {
    currentScale = clampScale(currentScale);
    root.style.setProperty('--ui-scale', String(currentScale));
    if (scaleOutput) { scaleOutput.textContent = String(Math.round(currentScale * 100)) + '%'; }
    if (scaleButtons.decrease) { scaleButtons.decrease.disabled = currentScale <= 0.9; }
    if (scaleButtons.increase) { scaleButtons.increase.disabled = currentScale >= 1.4; }
  };
  var renderTheme = function () {
    var dark = root.getAttribute('data-theme') === 'dark';
    if (themeButton) {
      var label = themeButton.getAttribute(dark ? 'data-label-light' : 'data-label-dark');
      themeButton.setAttribute('aria-label', label || '');
      themeButton.setAttribute('title', label || '');
      var icon = themeButton.querySelector('[data-theme-icon]');
      if (icon) { icon.textContent = dark ? '☀' : '☾'; }
    }
  };
  renderScale();
  renderTheme();
  if (themeButton) {
    themeButton.addEventListener('click', function () {
      var theme = root.getAttribute('data-theme') === 'dark' ? 'light' : 'dark';
      root.setAttribute('data-theme', theme);
      writePreference('im.ui.theme', theme);
      renderTheme();
    });
  }
  if (scaleButtons.decrease) {
    scaleButtons.decrease.addEventListener('click', function () {
      currentScale = clampScale(currentScale - 0.1);
      writePreference('im.ui.fontScale', String(currentScale));
      renderScale();
    });
  }
  if (scaleButtons.increase) {
    scaleButtons.increase.addEventListener('click', function () {
      currentScale = clampScale(currentScale + 0.1);
      writePreference('im.ui.fontScale', String(currentScale));
      renderScale();
    });
  }
  if (scaleButtons.reset) {
    scaleButtons.reset.addEventListener('click', function () {
      currentScale = 1;
      writePreference('im.ui.fontScale', '1');
      renderScale();
    });
  }

  /* SSR flash messages use one toast per message; pause dismissal on hover/focus. */
  var toastHost = document.querySelector('[data-toast-host]');
  if (toastHost) {
    var toastTimers = new Map();
    var dismissToast = function (toast) {
      var timer = toastTimers.get(toast);
      if (timer) { window.clearTimeout(timer); }
      toastTimers.delete(toast);
      toast.remove();
    };
    var scheduleToastDismissal = function (toast) {
      if (!toast.isConnected || toast.matches(':hover') || toast.contains(document.activeElement)) { return; }
      var previous = toastTimers.get(toast);
      if (previous) { window.clearTimeout(previous); }
      toastTimers.set(toast, window.setTimeout(function () { dismissToast(toast); }, 6000));
    };
    toastHost.querySelectorAll('[data-toast]').forEach(function (toast) {
      scheduleToastDismissal(toast);
      toast.addEventListener('mouseenter', function () {
        var timer = toastTimers.get(toast);
        if (timer) { window.clearTimeout(timer); }
        toastTimers.delete(toast);
      });
      toast.addEventListener('mouseleave', function () { scheduleToastDismissal(toast); });
      toast.addEventListener('focusin', function () {
        var timer = toastTimers.get(toast);
        if (timer) { window.clearTimeout(timer); }
        toastTimers.delete(toast);
      });
      toast.addEventListener('focusout', function (event) {
        if (!toast.contains(event.relatedTarget)) { scheduleToastDismissal(toast); }
      });
    });
    toastHost.addEventListener('click', function (event) {
      var close = event.target.closest('[data-toast-dismiss]');
      var toast = close && close.closest('[data-toast]');
      if (toast) { dismissToast(toast); }
    });
  }

  /* Mobile sidebar */
  document.addEventListener('click', function (event) {
    if (event.target.closest('[data-sidebar-toggle]') && app) {
      app.classList.toggle('is-sidebar-open');
    } else if (event.target.closest('[data-sidebar-close]') && app) {
      app.classList.remove('is-sidebar-open');
    }
  });
  document.addEventListener('keydown', function (event) {
    if (event.key === 'Escape' && app) { app.classList.remove('is-sidebar-open'); }
  });

  /* Dismissible alerts */
  document.addEventListener('click', function (event) {
    var close = event.target.closest('[data-dismiss]');
    if (close) {
      var alert = close.closest('.alert');
      if (alert) { alert.remove(); }
    }
  });

  /* Close the user menu when clicking elsewhere */
  document.addEventListener('click', function (event) {
    document.querySelectorAll('details.user-menu[open]').forEach(function (menu) {
      if (!menu.contains(event.target)) { menu.removeAttribute('open'); }
    });
  });

  /* Dialogs opened by a trigger: <button data-dialog-open="id"> */
  document.addEventListener('click', function (event) {
    var opener = event.target.closest('[data-dialog-open]');
    if (opener) {
      var dialog = document.getElementById(opener.getAttribute('data-dialog-open'));
      if (dialog && typeof dialog.showModal === 'function') {
        dialog.showModal();
        var focusable = dialog.querySelector('textarea, input, select');
        if (focusable) { focusable.focus(); }
      }
    }
    var closer = event.target.closest('[data-dialog-close]');
    if (closer) {
      var parent = closer.closest('dialog');
      if (parent) { parent.close(); }
    }
    if (event.target.tagName === 'DIALOG') { event.target.close(); }
  });

  /* Confirmation for sensitive actions: <form data-confirm="..." data-confirm-label="..."> */
  var confirmDialog = document.getElementById('confirm-dialog');
  var pendingForm = null;
  var pendingSubmitter = null;
  document.addEventListener('submit', function (event) {
    var form = event.target;
    if (!(form instanceof HTMLFormElement)) { return; }

    if (form.hasAttribute('data-confirm') && !form.__confirmed && confirmDialog && typeof confirmDialog.showModal === 'function') {
      event.preventDefault();
      pendingForm = form;
      pendingSubmitter = event.submitter || null;
      confirmDialog.querySelector('[data-confirm-title]').textContent = form.getAttribute('data-confirm-title') || 'Confirmer cette action ?';
      confirmDialog.querySelector('[data-confirm-message]').textContent = form.getAttribute('data-confirm');
      confirmDialog.querySelector('[data-confirm-accept]').textContent = form.getAttribute('data-confirm-label') || 'Confirmer';
      confirmDialog.showModal();
      return;
    }

    /* Loading state + double-submit guard */
    if (form.__submitting) { event.preventDefault(); return; }
    form.__submitting = true;
    var button = event.submitter || form.querySelector('button[type="submit"], button:not([type])');
    if (button && !button.hasAttribute('data-no-loading')) { button.classList.add('is-loading'); button.setAttribute('aria-busy', 'true'); }
    root.classList.add('is-navigating');
  });
  if (confirmDialog) {
    confirmDialog.addEventListener('click', function (event) {
      if (event.target.closest('[data-confirm-accept]') && pendingForm) {
        var form = pendingForm;
        var submitter = pendingSubmitter;
        pendingForm = null;
        pendingSubmitter = null;
        confirmDialog.close();
        form.__confirmed = true;
        if (typeof form.requestSubmit === 'function') { form.requestSubmit(submitter || undefined); } else { form.submit(); }
      } else if (event.target.closest('[data-confirm-cancel]') || event.target === confirmDialog) {
        pendingForm = null;
        pendingSubmitter = null;
        confirmDialog.close();
      }
    });
  }

  /* Navigation progress for internal links */
  document.addEventListener('click', function (event) {
    var link = event.target.closest('a[href]');
    if (!link || event.defaultPrevented || event.metaKey || event.ctrlKey || event.shiftKey || event.button !== 0) { return; }
    var href = link.getAttribute('href');
    if (!href || href.charAt(0) === '#' || link.target === '_blank' || link.hasAttribute('download')) { return; }
    if (link.origin === window.location.origin) { root.classList.add('is-navigating'); }
  });
  window.addEventListener('pageshow', function () { root.classList.remove('is-navigating'); });

  /* Range inputs mirror their value in an <output> */
  document.querySelectorAll('input[type="range"][data-output]').forEach(function (range) {
    var output = document.getElementById(range.getAttribute('data-output'));
    var sync = function () { if (output) { output.textContent = range.value + ' %'; } };
    range.addEventListener('input', sync);
    sync();
  });

  /* Copy a value: <button data-copy="#selector"> */
  document.addEventListener('click', function (event) {
    var button = event.target.closest('[data-copy]');
    if (!button) { return; }
    var source = document.querySelector(button.getAttribute('data-copy'));
    if (!source || !navigator.clipboard) { return; }
    navigator.clipboard.writeText(source.textContent.trim()).then(function () {
      var label = button.querySelector('[data-copy-label]');
      var previous = label ? label.textContent : '';
      if (label) { label.textContent = 'Copié'; setTimeout(function () { label.textContent = previous; }, 1800); }
    });
  });

  /* Deliverables: add / remove rows, keep indexes contiguous for Spring list binding */
  var list = document.querySelector('[data-deliverables]');
  if (list) {
    var template = document.getElementById('deliverable-template');
    var renumber = function () {
      var rows = list.querySelectorAll('[data-deliverable-row]');
      rows.forEach(function (row, index) {
        row.querySelectorAll('[data-field]').forEach(function (input) {
          var name = input.getAttribute('data-field');
          input.name = 'deliverables[' + index + '].' + name;
          var id = 'deliverables' + index + '_' + name;
          input.id = id;
          var label = input.closest('.field') && input.closest('.field').querySelector('label');
          if (label) { label.setAttribute('for', id); }
        });
        var remove = row.querySelector('[data-remove-deliverable]');
        if (remove) { remove.hidden = rows.length === 1; }
      });
    };
    document.addEventListener('click', function (event) {
      if (event.target.closest('[data-add-deliverable]') && template) {
        list.appendChild(template.content.firstElementChild.cloneNode(true));
        renumber();
        var last = list.querySelector('[data-deliverable-row]:last-child [data-field="title"]');
        if (last) { last.focus(); }
      }
      var remove = event.target.closest('[data-remove-deliverable]');
      if (remove) {
        var row = remove.closest('[data-deliverable-row]');
        if (row && list.querySelectorAll('[data-deliverable-row]').length > 1) { row.remove(); renumber(); }
      }
    });
    renumber();
  }

  /* Move focus to the first invalid field after a failed submission */
  var firstError = document.querySelector('.field.has-error .input, .field.has-error .select, .field.has-error .textarea');
  if (firstError) { firstError.focus({ preventScroll: false }); }
})();
