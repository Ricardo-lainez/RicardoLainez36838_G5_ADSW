// Funciones compartidas por todas las pantallas de Bocatto
"use strict";

const Bocatto = {
  async api(ruta, datos) {
    const opciones = datos === undefined
      ? { credentials: "same-origin" }
      : { method: "POST", credentials: "same-origin", headers: { "Content-Type": "application/json" }, body: JSON.stringify(datos) };
    const respuesta = await fetch("/api" + ruta, opciones);
    let cuerpo = {};
    try { cuerpo = await respuesta.json(); } catch (e) { cuerpo = { ok: false, mensaje: "Respuesta inválida del servidor" }; }
    if (respuesta.status === 401 && location.pathname.startsWith("/app")) {
      location.href = "/";
      throw new Error(cuerpo.mensaje);
    }
    cuerpo.status = respuesta.status;
    return cuerpo;
  },

  dinero(valor) {
    return "$" + Number(valor || 0).toFixed(2);
  },

  esc(texto) {
    return String(texto == null ? "" : texto)
      .replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/"/g, "&quot;");
  },

  estado(pedido) {
    return `<span class="estado ${pedido.estado}">${Bocatto.esc(pedido.estadoEtiqueta)}</span>`;
  },

  /** Escucha un canal en tiempo real. Es el lado del navegador del patrón Observer. */
  escuchar(canal, alRecibir) {
    // Envoltura que se reconecta sola si el celular suspende la conexión o la red se corta
    const control = { fuente: null, cerrado: false, close() { this.cerrado = true; if (this.fuente) this.fuente.close(); } };
    const abrir = () => {
      if (control.cerrado) return;
      const f = new EventSource("/api/eventos?canal=" + encodeURIComponent(canal));
      f.onmessage = (e) => {
        try { alRecibir(JSON.parse(e.data)); } catch (err) { console.error(err); }
      };
      f.onerror = () => {
        if (f.readyState === EventSource.CLOSED) setTimeout(abrir, 2000);
      };
      control.fuente = f;
    };
    abrir();
    document.addEventListener("visibilitychange", () => {
      if (!document.hidden && !control.cerrado && control.fuente && control.fuente.readyState === EventSource.CLOSED) abrir();
    });
    return control;
  },

  /** Revisa cada cierto tiempo si algo cambió. Respaldo del tiempo real por si la red bloquea los avisos. */
  sincronizar(fn, ms) {
    return setInterval(() => { if (!document.hidden) fn(); }, ms || 3000);
  },

  /** Íconos de línea (SVG en el mismo archivo, sin librerías externas). */
  icono(nombre) {
    const trazos = {
      mesa: '<path d="M3 9h18"/><path d="M5 9v11M19 9v11"/><path d="M8 5h8l2 4H6z"/>',
      telefono: '<path d="M22 16.9v3a2 2 0 0 1-2.2 2 19.8 19.8 0 0 1-8.6-3.1 19.5 19.5 0 0 1-6-6A19.8 19.8 0 0 1 2.1 4.2 2 2 0 0 1 4.1 2h3a2 2 0 0 1 2 1.7c.1.9.4 1.8.7 2.7a2 2 0 0 1-.5 2.1L8 9.8a16 16 0 0 0 6 6l1.3-1.3a2 2 0 0 1 2.1-.4c.9.3 1.8.6 2.7.7a2 2 0 0 1 1.7 2z"/>',
      cocina: '<path d="M6 13.9A4 4 0 0 1 7 6a5 5 0 0 1 10 0 4 4 0 0 1 1 7.9V20H6z"/><path d="M6 17h12"/>',
      caja: '<rect x="2" y="5" width="20" height="14" rx="2"/><path d="M2 10h20"/><path d="M6 15h4"/>',
      estado: '<path d="M12 2a10 10 0 1 0 10 10"/><path d="M12 6v6l4 2"/><path d="M22 4l-6 6"/><path d="M16 4h6v6"/>',
      admin: '<circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.7 1.7 0 0 0 .3 1.8l.1.1a2 2 0 1 1-2.8 2.8l-.1-.1a1.7 1.7 0 0 0-1.8-.3 1.7 1.7 0 0 0-1 1.5V21a2 2 0 0 1-4 0v-.1a1.7 1.7 0 0 0-1.1-1.5 1.7 1.7 0 0 0-1.8.3l-.1.1a2 2 0 1 1-2.8-2.8l.1-.1a1.7 1.7 0 0 0 .3-1.8 1.7 1.7 0 0 0-1.5-1H3a2 2 0 0 1 0-4h.1a1.7 1.7 0 0 0 1.5-1.1 1.7 1.7 0 0 0-.3-1.8l-.1-.1a2 2 0 1 1 2.8-2.8l.1.1a1.7 1.7 0 0 0 1.8.3H9a1.7 1.7 0 0 0 1-1.5V3a2 2 0 0 1 4 0v.1a1.7 1.7 0 0 0 1 1.5 1.7 1.7 0 0 0 1.8-.3l.1-.1a2 2 0 1 1 2.8 2.8l-.1.1a1.7 1.7 0 0 0-.3 1.8V9a1.7 1.7 0 0 0 1.5 1H21a2 2 0 0 1 0 4h-.1a1.7 1.7 0 0 0-1.5 1z"/>',
      salir: '<path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><path d="M16 17l5-5-5-5"/><path d="M21 12H9"/>',
      reloj: '<circle cx="12" cy="12" r="10"/><path d="M12 6v6l4 2"/>',
      buscar: '<circle cx="11" cy="11" r="8"/><path d="M21 21l-4.3-4.3"/>',
      usuario: '<path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/>',
      candado: '<rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/>',
      ojo: '<path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/>',
      ok: '<path d="M22 11.1V12a10 10 0 1 1-5.9-9.1"/><path d="M22 4L12 14l-3-3"/>',
      alerta: '<circle cx="12" cy="12" r="10"/><path d="M12 8v4M12 16h.01"/>',
      info: '<circle cx="12" cy="12" r="10"/><path d="M12 16v-4M12 8h.01"/>',
      campana: '<path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.7 21a2 2 0 0 1-3.4 0"/>',
      ticket: '<path d="M4 2v20l3-2 3 2 2-2 2 2 3-2 3 2V2l-3 2-3-2-2 2-2-2-3 2z"/><path d="M8 8h8M8 12h8M8 16h5"/>',
      efectivo: '<rect x="2" y="6" width="20" height="12" rx="2"/><circle cx="12" cy="12" r="2.5"/><path d="M6 12h.01M18 12h.01"/>',
      digital: '<rect x="5" y="2" width="14" height="20" rx="2"/><path d="M12 18h.01"/><path d="M9 7h6M9 11h6"/>',
      qr: '<rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/><rect x="3" y="14" width="7" height="7" rx="1"/><path d="M14 14h3v3h-3zM20 14v.01M14 20h.01M17 20h4v-3"/>',
      menu: '<path d="M3 2v7c0 1.1.9 2 2 2h4a2 2 0 0 0 2-2V2"/><path d="M7 2v20"/><path d="M21 15V2a5 5 0 0 0-5 5v6c0 1.1.9 2 2 2h3zm0 0v7"/>',
      promo: '<path d="M20.6 13.4l-7.2 7.2a2 2 0 0 1-2.8 0L2 12V2h10l8.6 8.6a2 2 0 0 1 0 2.8z"/><path d="M7 7h.01"/>',
      reporte: '<path d="M3 3v18h18"/><path d="M18 17V9M13 17V5M8 17v-3"/>',
      enviar: '<path d="M22 2L11 13"/><path d="M22 2l-7 20-4-9-9-4z"/>',
      moto: '<circle cx="5.5" cy="17.5" r="3.5"/><circle cx="18.5" cy="17.5" r="3.5"/><path d="M15 6h3l3 6M5.5 17.5L9 9h5l4.5 8.5M12 9l-2-3H7"/>',
      bolsa: '<path d="M6 2L3 6v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6l-3-4z"/><path d="M3 6h18"/><path d="M16 10a4 4 0 0 1-8 0"/>',
      ubicacion: '<path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/>',
      nota: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><path d="M14 2v6h6M16 13H8M16 17H8"/>',
      dinero: '<path d="M12 1v22"/><path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"/>',
      capas: '<path d="M12 2L2 7l10 5 10-5-10-5z"/><path d="M2 17l10 5 10-5M2 12l10 5 10-5"/>',
      eye: '<path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/>',
      mas: '<path d="M12 5v14M5 12h14"/>',
      imprimir: '<path d="M6 9V2h12v7"/><path d="M6 18H4a2 2 0 0 1-2-2v-5a2 2 0 0 1 2-2h16a2 2 0 0 1 2 2v5a2 2 0 0 1-2 2h-2"/><rect x="6" y="14" width="12" height="8"/>',
      recargar: '<path d="M23 4v6h-6M1 20v-6h6"/><path d="M3.5 9a9 9 0 0 1 14.8-3.4L23 10M1 14l4.7 4.4A9 9 0 0 0 20.5 15"/>',
      enlace: '<path d="M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6"/><path d="M15 3h6v6M10 14L21 3"/>',
      editar: '<path d="M12 20h9"/><path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4z"/>',
      wifi: '<path d="M5 12.6a10 10 0 0 1 14 0M1.4 9a15 15 0 0 1 21.2 0M8.5 16.4a5 5 0 0 1 7 0M12 20h.01"/>'
    };
    return `<svg class="ico" viewBox="0 0 24 24" aria-hidden="true">${trazos[nombre] || trazos.info}</svg>`;
  },

  /** Imagen ilustrativa de cada producto (emoji + color de fondo). */
  foto(producto) {
    const n = (producto.nombre || "").toLowerCase();
    const reglas = [
      ["hamburg", "🍔", "#ffe4c7"], ["pizza", "🍕", "#ffe0d1"], ["alita", "🍗", "#ffe2cc"], ["ensalada", "🥗", "#e3f6dc"],
      ["papa", "🍟", "#fff1c4"], ["limonada", "🍋", "#fbf6c8"], ["gaseosa", "🥤", "#ffe0e0"], ["brownie", "🍫", "#f0e1d6"],
      ["helado", "🍨", "#f3e6ff"], ["jugo", "🧃", "#ffeccc"], ["café", "☕", "#efe2d6"], ["cafe", "☕", "#efe2d6"],
      ["sandu", "🥪", "#fbeed8"], ["taco", "🌮", "#ffeec8"], ["pollo", "🍗", "#ffe2cc"], ["agua", "💧", "#e2f1ff"],
      ["cerveza", "🍺", "#fff1c4"], ["postre", "🍰", "#ffe6ee"], ["sopa", "🍲", "#ffe9d6"], ["carne", "🥩", "#ffe0dc"]
    ];
    const r = reglas.find(x => n.includes(x[0]));
    if (r) return { emoji: r[1], tono: r[2] };
    const c = (producto.categoria || "").toLowerCase();
    if (c.includes("bebida")) return { emoji: "🥤", tono: "#e2f1ff" };
    if (c.includes("postre")) return { emoji: "🍰", tono: "#ffe6ee" };
    if (c.includes("acompa")) return { emoji: "🍟", tono: "#fff1c4" };
    return { emoji: "🍽️", tono: "#fdebdd" };
  },

  /** Minutos que pasaron desde una fecha ISO (hora del servidor). */
  minutosDesde(iso) {
    const t = new Date(iso).getTime();
    if (isNaN(t)) return 0;
    return Math.max(0, Math.floor((Date.now() - t) / 60000));
  },

  iniciales(texto) {
    return String(texto || "?").split(/\s+/).filter(Boolean).slice(0, 2).map(p => p[0].toUpperCase()).join("");
  },

  toast(titulo, mensaje, sonar) {
    let caja = document.querySelector(".avisos");
    if (!caja) {
      caja = document.createElement("div");
      caja.className = "avisos";
      document.body.appendChild(caja);
    }
    const t = document.createElement("div");
    t.className = "toast";
    t.innerHTML = `<div class="icono-toast">${Bocatto.icono("campana")}</div><div><small>${Bocatto.esc(titulo)}</small>${Bocatto.esc(mensaje)}</div>`;
    caja.appendChild(t);
    setTimeout(() => { t.classList.add("sale"); setTimeout(() => t.remove(), 320); }, 6000);
    if (sonar) Bocatto.sonido();
  },

  sonido() {
    try {
      const ctx = new (window.AudioContext || window.webkitAudioContext)();
      const osc = ctx.createOscillator();
      const vol = ctx.createGain();
      osc.connect(vol); vol.connect(ctx.destination);
      osc.frequency.value = 880; vol.gain.value = 0.08;
      osc.start(); osc.stop(ctx.currentTime + 0.18);
    } catch (e) { /* sin audio */ }
  },

  /** Dibuja un código QR dentro del elemento usando la librería qrcode-generator (MIT). */
  qr(elemento, texto) {
    const q = qrcode(0, "M");
    q.addData(texto);
    q.make();
    elemento.innerHTML = q.createSvgTag({ cellSize: 4, margin: 2, scalable: true });
  }
};

const PASOS_ESTADO = [
  { clave: "PENDIENTE", titulo: "Pendiente", detalle: "Recibimos tu pedido", emoji: "🧾" },
  { clave: "EN_PREPARACION", titulo: "En preparación", detalle: "La cocina lo está preparando", emoji: "👨‍🍳" },
  { clave: "LISTO", titulo: "Listo", detalle: "Tu pedido ya está listo", emoji: "✅" },
  { clave: "LISTO_PARA_ENTREGAR", titulo: "Listo para entregar", detalle: "Va en camino a tu mesa", emoji: "🛎️" },
  { clave: "PAGADO", titulo: "Pagado", detalle: "Gracias por visitarnos", emoji: "💜" }
];

function dibujarProgreso(pedido) {
  const orden = PASOS_ESTADO.map(p => p.clave);
  const actual = orden.indexOf(pedido.estado);
  return `<div class="progreso">` + PASOS_ESTADO.map((p, i) => `
    <div class="paso ${i < actual ? "hecho" : i === actual ? "actual" : ""}">
      <div class="punto">${i < actual ? "✓" : i + 1}</div>
      <div class="texto"><b>${p.titulo}</b><span>${p.detalle}</span></div>
    </div>`).join("") + `</div>`;
}
