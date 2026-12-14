(() => {
  const UMBRAL_MS = 300;
  const barra = document.querySelector('[data-progress]');
  let timer;

  const programarBarra = () => {
    clearTimeout(timer);
    timer = setTimeout(() => { if (barra) barra.hidden = false; }, UMBRAL_MS);
  };

  const restaurar = () => {
    clearTimeout(timer);
    if (barra) barra.hidden = true;
    document.querySelectorAll('button[aria-busy="true"]').forEach((b) => {
      b.textContent = b.dataset.textoOriginal || b.textContent;
      b.removeAttribute('aria-busy');
      b.disabled = false;
    });
  };

  document.addEventListener('click', (e) => {
    const a = e.target.closest('a[href]');
    if (!a || e.defaultPrevented || e.button !== 0 || e.metaKey || e.ctrlKey || e.shiftKey || e.altKey) return;
    if ((a.target && a.target !== '_self') || a.hasAttribute('download')) return;
    if (a.origin !== location.origin) return;
    if (a.pathname === location.pathname && a.hash) return;
    programarBarra();
  });

  document.addEventListener('submit', (e) => {
    const form = e.target;
    if (!form.checkValidity()) return;
    const boton = form.querySelector('button[type="submit"]');
    if (boton) {
      boton.dataset.textoOriginal = boton.textContent;
      boton.textContent = 'Enviando…';
      boton.setAttribute('aria-busy', 'true');
      boton.disabled = true;
    }
    programarBarra();
  });

  window.addEventListener('pageshow', restaurar);
})();

// Inicializador de botón único para mostrar/ocultar contraseña
document.addEventListener('DOMContentLoaded', () => {
  document.querySelectorAll('input[type="password"]').forEach(input => {
    if (input.dataset.ojoInicializado) return;
    input.dataset.ojoInicializado = "true";

    const wrapper = document.createElement('div');
    wrapper.className = 'field__password-wrap';

    input.parentNode.insertBefore(wrapper, input);
    wrapper.appendChild(input);

    const boton = document.createElement('button');
    boton.type = 'button';
    boton.className = 'field__password-btn';
    boton.innerHTML = '👁️';
    boton.setAttribute('aria-label', 'Mostrar u ocultar contraseña');

    boton.addEventListener('click', () => {
      const esPass = input.type === 'password';
      input.type = esPass ? 'text' : 'password';
      boton.innerHTML = esPass ? '🙈' : '👁️';
    });

    wrapper.appendChild(boton);
  });
});