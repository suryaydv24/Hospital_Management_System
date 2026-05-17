document.addEventListener('DOMContentLoaded', () => {
  let pendingConfirmForm = null;
  const confirmationDialog = document.createElement('div');
  confirmationDialog.className = 'confirm-dialog';
  confirmationDialog.hidden = true;
  confirmationDialog.innerHTML = `
    <div class="confirm-dialog__box" role="dialog" aria-modal="true" aria-labelledby="confirm-dialog-title">
      <h2 id="confirm-dialog-title">Confirm deletion</h2>
      <p data-confirm-message></p>
      <div class="confirm-dialog__actions">
        <button type="button" class="button danger" data-confirm-yes>Yes</button>
        <button type="button" class="button ghost" data-confirm-no>No</button>
      </div>
    </div>
  `;
  document.body.appendChild(confirmationDialog);
  const confirmMessage = confirmationDialog.querySelector('[data-confirm-message]');
  const confirmYes = confirmationDialog.querySelector('[data-confirm-yes]');
  const confirmNo = confirmationDialog.querySelector('[data-confirm-no]');
  const closeConfirmation = () => {
    confirmationDialog.hidden = true;
    pendingConfirmForm = null;
  };
  confirmYes.addEventListener('click', () => {
    if (!pendingConfirmForm) return;
    pendingConfirmForm.dataset.confirmed = 'true';
    pendingConfirmForm.submit();
  });
  confirmNo.addEventListener('click', closeConfirmation);
  confirmationDialog.addEventListener('click', (event) => {
    if (event.target === confirmationDialog) closeConfirmation();
  });
  document.addEventListener('keydown', (event) => {
    if (event.key === 'Escape' && !confirmationDialog.hidden) closeConfirmation();
  });
  document.querySelectorAll('[data-confirm-dialog]').forEach((form) => {
    form.addEventListener('submit', (event) => {
      if (form.dataset.confirmed === 'true') return;
      event.preventDefault();
      pendingConfirmForm = form;
      confirmMessage.textContent = form.dataset.confirmDialog;
      confirmationDialog.hidden = false;
      confirmNo.focus();
    });
  });
  document.querySelectorAll('[data-confirm]').forEach((form) => {
    form.addEventListener('submit', (event) => {
      if (!confirm(form.dataset.confirm || 'Are you sure?')) event.preventDefault();
    });
  });
  document.querySelectorAll('form[data-validate]').forEach((form) => {
    form.addEventListener('submit', (event) => {
      if (!form.checkValidity()) {
        event.preventDefault();
        form.reportValidity();
      }
    });
  });
  document.querySelectorAll('input[data-no-future-date]').forEach((input) => {
    const today = new Date().toISOString().split('T')[0];
    input.max = today;
    input.addEventListener('change', () => {
      input.setCustomValidity(input.value && input.value > today ? 'Date of birth cannot be a future date.' : '');
    });
  });
  document.querySelectorAll('input[data-no-past-datetime]').forEach((input) => {
    const setMinimum = () => {
      const now = new Date();
      if (now.getSeconds() > 0 || now.getMilliseconds() > 0) now.setMinutes(now.getMinutes() + 1);
      now.setSeconds(0, 0);
      input.min = now.toLocaleString('sv-SE').replace(' ', 'T').slice(0, 16);
    };
    const validate = () => {
      setMinimum();
      input.setCustomValidity(input.value && input.value < input.min ? 'Appointment date and time cannot be in the past.' : '');
    };
    setMinimum();
    input.addEventListener('change', validate);
    input.addEventListener('input', validate);
  });
  document.querySelectorAll('form[data-focus-cycle]').forEach((form) => {
    const fields = Array.from(form.querySelectorAll('[data-focus-order]'))
      .sort((a, b) => Number(a.dataset.focusOrder) - Number(b.dataset.focusOrder));
    fields.forEach((field, index) => {
      field.tabIndex = index + 1;
      field.addEventListener('keydown', (event) => {
        if (event.key !== 'Tab' || event.shiftKey) return;
        if (index !== fields.length - 1) return;
        event.preventDefault();
        fields[0].focus();
      });
    });
  });
  document.querySelectorAll('form[data-newsletter]').forEach((form) => {
    form.addEventListener('submit', (event) => {
      event.preventDefault();
      if (!form.checkValidity()) {
        form.reportValidity();
        return;
      }
      const message = form.querySelector('.footer-newsletter-message');
      if (message) message.textContent = 'Thank you for subscribing.';
      form.reset();
    });
  });
  document.querySelectorAll('[data-print-report]').forEach((button) => {
    button.addEventListener('click', () => window.print());
  });
});
