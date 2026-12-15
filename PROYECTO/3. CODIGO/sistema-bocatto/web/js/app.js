// Pantallas del personal de Bocatto (mesero, operador, cocinero, cajero y administrador)
"use strict";

const OPCIONES = [
  { clave: "mesa", texto: "Tomar pedido", cu: "CU 0-1", icono: "mesa" },
  { clave: "telefono", texto: "Pedido telefónico", cu: "CU 0-2", icono: "telefono" },
  { clave: "cocina", texto: "Cocina", cu: "CU 0-4", icono: "cocina" },
  { clave: "caja", texto: "Caja", cu: "CU 0-5", icono: "caja" },
  { clave: "estado", texto: "Estado de pedidos", cu: "CU 0-6", icono: "estado" },
  { clave: "admin", texto: "Administración", cu: "CU 0-7", icono: "admin" },
  { clave: "monitor", texto: "Monitor de patrones", cu: "", icono: "monitor" }
];

const app = {
  usuario: null,
  menu: { productos: [], mesas: [] },
  fuentes: [],          // conexiones en tiempo real de la vista actual
  temporizadores: [],   // relojes de la vista actual
  urlRed: location.origin
};

const vista = document.getElementById("vista");
const $ = (sel, raiz = document) => raiz.querySelector(sel);
const I = nombre => Bocatto.icono(nombre);

// ------------------------------------------------------------------ arranque

(async function iniciar() {
  const sesion = await Bocatto.api("/sesion");
  app.usuario = sesion;
  $("#nombreUsuario").textContent = sesion.nombre;
  $("#rolUsuario").textContent = sesion.rolNombre;
  $("#avatarUsuario").textContent = Bocatto.iniciales(sesion.nombre);
  $("#salir").innerHTML = I("salir") + "<span>Salir</span>";
  $("#salir").onclick = async () => { await Bocatto.api("/logout", {}); location.href = "/"; };

  const reloj = () => {
    const d = new Date();
    $("#reloj").innerHTML = I("reloj") + d.toLocaleTimeString("es-EC", { hour: "2-digit", minute: "2-digit" });
  };
  reloj();
  setInterval(reloj, 15000);

  const info = await Bocatto.api("/info");
  app.urlRed = info.urlRed || location.origin;
  await cargarMenu();

  // CU 0-0: el menú lateral muestra solo las funciones del rol
  const permitidas = OPCIONES.filter(o => sesion.permisos.includes(o.clave));
  $("#menuLateral").innerHTML = `<div class="seccion">Funciones de ${Bocatto.esc(sesion.rolNombre)}</div>` +
    permitidas.map(o => `<a href="#${o.clave}" data-clave="${o.clave}"><span class="icono-nav">${I(o.icono)}</span>${o.texto}<span class="cu">${o.cu}</span></a>`).join("") +
    `<div class="pie-lateral"><b><span class="en-vivo">En línea</span></b>Las pantallas se actualizan solas con el patrón Observer. Solo ves las funciones de tu rol.</div>`;

  // El mesero recibe avisos cuando un pedido de mesa está listo (observador PantallaMesero)
  if (sesion.permisos.includes("mesa")) {
    Bocatto.escuchar("mesero", ev => Bocatto.toast("Aviso para el mesero", ev.mensaje, true));
  }

  window.addEventListener("hashchange", mostrarVista);
  if (!location.hash || !sesion.permisos.includes(location.hash.slice(1))) {
    location.hash = permitidas[0].clave;
  } else {
    mostrarVista();
  }
})();

async function cargarMenu() {
  app.menu = await Bocatto.api("/menu");
}

function mostrarVista() {
  app.fuentes.forEach(f => f.close());
  app.fuentes = [];
  app.temporizadores.forEach(t => clearInterval(t));
  app.temporizadores = [];
  const clave = location.hash.slice(1);
  document.querySelectorAll("#menuLateral a").forEach(a => a.classList.toggle("activo", a.dataset.clave === clave));
  const vistas = { mesa: vistaMesa, telefono: vistaTelefono, cocina: vistaCocina, caja: vistaCaja,
                   estado: vistaEstado, admin: vistaAdmin, monitor: vistaMonitor };
  if (!app.usuario.permisos.includes(clave) || !vistas[clave]) {
    vista.innerHTML = aviso("error", "No tienes acceso a esta función.");
    return;
  }
  // reinicia la animación de entrada
  vista.style.animation = "none"; void vista.offsetWidth; vista.style.animation = "";
  vistas[clave]();
}

function escucharEnVista(canal, alRecibir) {
  app.fuentes.push(Bocatto.escuchar(canal, alRecibir));
}

function encabezado(titulo, subtitulo, cu, acciones) {
  return `<div class="encabezado">
    <div class="textos">
      ${cu ? `<div class="kicker">${cu}</div>` : ""}
      <h1>${titulo}</h1><p>${subtitulo}</p>
    </div>
    ${acciones ? `<div class="acciones">${acciones}</div>` : ""}
  </div>`;
}

function aviso(tipo, texto) {
  const icono = { exito: "ok", error: "alerta", info: "info" }[tipo];
  return `<div class="aviso ${tipo}">${I(icono)}<div>${texto}</div></div>`;
}

function titulo(texto, num, derecha) {
  return `<div class="tarjeta-titulo">${num ? `<span class="paso-num">${num}</span>` : ""}<h3>${texto}</h3>${derecha ? `<div class="derecha">${derecha}</div>` : ""}</div>`;
}

function origenHtml(p) {
  const ico = p.canal === "TELEFONO" ? (p.tipoEntrega === "domicilio" ? "moto" : "bolsa") : p.canal === "QR" ? "qr" : "mesa";
  return `<span class="origen">${I(ico)}${Bocatto.esc(p.origen)}</span>`;
}

// ------------------------------------------------------------------ armado de pedido (mesa y teléfono)

function crearArmador(contenedor, alCambiar) {
  const cantidades = {};
  const categorias = [...new Set(app.menu.productos.map(p => p.categoria))];
  let filtro = "Todo";
  let texto = "";
  contenedor.innerHTML = `
    <div class="barra-filtros">
      <div class="campo-icono">${I("buscar")}<input type="text" id="buscarProducto" placeholder="Buscar en el menú…"></div>
      <div class="chips-filtro">${["Todo", ...categorias].map(c => `<button type="button" data-cat="${Bocatto.esc(c)}" class="${c === "Todo" ? "activo" : ""}">${Bocatto.esc(c)}</button>`).join("")}</div>
    </div>
    <div class="productos">
      ${app.menu.productos.map(p => {
        const f = Bocatto.foto(p);
        return `<div class="producto" id="prod-${p.id}" data-cat="${Bocatto.esc(p.categoria)}" data-nombre="${Bocatto.esc(p.nombre.toLowerCase())}">
          <div class="foto" style="--tono:${f.tono}">${f.emoji}</div>
          <div class="info">
            <div><div class="nombre">${Bocatto.esc(p.nombre)}</div><div class="categoria-mini">${Bocatto.esc(p.categoria)}</div></div>
            <div class="precio">${Bocatto.dinero(p.precio)}</div>
          </div>
          <div class="contador">
            <button type="button" data-id="${p.id}" data-d="-1" aria-label="Quitar">−</button>
            <span id="cant-${p.id}">0</span>
            <button type="button" data-id="${p.id}" data-d="1" aria-label="Agregar">+</button>
          </div>
        </div>`;
      }).join("")}
    </div>`;

  function filtrar() {
    contenedor.querySelectorAll(".producto").forEach(el => {
      const okCat = filtro === "Todo" || el.dataset.cat === filtro;
      const okTxt = !texto || el.dataset.nombre.includes(texto);
      el.hidden = !(okCat && okTxt);
    });
  }
  function pintar(id) {
    const n = cantidades[id] || 0;
    $("#cant-" + id, contenedor).textContent = n;
    const tarjeta = $("#prod-" + id, contenedor);
    tarjeta.classList.toggle("elegido", n > 0);
    const previa = tarjeta.querySelector(".insignia");
    if (previa) previa.remove();
    if (n > 0) tarjeta.insertAdjacentHTML("afterbegin", `<span class="insignia">${n}</span>`);
  }
  function cambiar(id, d) {
    cantidades[id] = Math.max(0, (cantidades[id] || 0) + d);
    pintar(id);
    alCambiar();
  }

  contenedor.addEventListener("click", e => {
    const cat = e.target.closest("button[data-cat]");
    if (cat) {
      filtro = cat.dataset.cat;
      contenedor.querySelectorAll("button[data-cat]").forEach(b => b.classList.toggle("activo", b === cat));
      filtrar();
      return;
    }
    const b = e.target.closest("button[data-id]");
    if (b) cambiar(b.dataset.id, Number(b.dataset.d));
  });
  $("#buscarProducto", contenedor).addEventListener("input", e => { texto = e.target.value.trim().toLowerCase(); filtrar(); });

  return {
    items: () => Object.keys(cantidades).filter(id => cantidades[id] > 0).map(id => ({ id, cantidad: cantidades[id] })),
    cambiar,
    limpiar: () => { Object.keys(cantidades).forEach(id => { cantidades[id] = 0; pintar(id); }); alCambiar(); }
  };
}

/** Pinta las líneas de la comanda (resumen) con botones para corregir cantidades. */
function pintarComanda(destino, items, armador) {
  if (!items.length) {
    destino.innerHTML = `<div class="vacio-ilustrado"><div class="burbuja">🍽️</div><b>La comanda está vacía</b>Agrega productos del menú con el botón +</div>`;
    return 0;
  }
  let total = 0;
  destino.innerHTML = items.map(it => {
    const p = app.menu.productos.find(x => x.id === it.id);
    const sub = p.precio * it.cantidad;
    total += sub;
    return `<div class="linea">
      <span class="cant">${it.cantidad}×</span>
      <span class="nom">${Bocatto.esc(p.nombre)}<small>${Bocatto.dinero(p.precio)} c/u</small></span>
      <span class="sub">${Bocatto.dinero(sub)}</span>
    </div>`;
  }).join("");
  return total;
}

function comandaHtml(tituloComanda, subtitulo, icono, derechaHtml, botonTexto, extra) {
  return `
    <div class="tarjeta comanda pegajoso">
      <div class="cabeza">
        <div class="icono-grande">${I(icono)}</div>
        <div><h3 id="tituloResumen">${tituloComanda}</h3><small id="subResumen">${subtitulo}</small></div>
        <div class="mesa-num" id="derechaResumen">${derechaHtml || ""}</div>
      </div>
      <div class="cuerpo">
        <div class="lineas-comanda" id="resumen"></div>
        <label for="obs">Observaciones para cocina</label>
        <textarea id="obs" rows="2" placeholder="Ej.: una hamburguesa sin cebolla"></textarea>
        <div class="totales">
          <div class="fila-total"><span>Productos</span><span id="numItems">0</span></div>
        </div>
        <div class="total"><span>Total</span><span id="total">$0.00</span></div>
        <button class="boton grande bloque" id="registrar">${I("enviar")}${botonTexto}</button>
        <div id="resultado"></div>
        ${extra || ""}
      </div>
    </div>`;
}

// ------------------------------------------------------------------ CU 0-1 Tomar pedido en mesa

function vistaMesa() {
  let mesaSeleccionada = null;
  vista.innerHTML = encabezado("Tomar pedido en mesa", "Escoge la mesa en el plano del salón, agrega los productos y envía la comanda a cocina.", "CU 0-1 · RF-02") + `
    <div class="grilla-2">
      <div class="pila">
        <div class="tarjeta">
          ${titulo("Plano del salón", 1, `<div class="leyenda"><span><i style="background:var(--verde-vivo)"></i>Libre</span><span><i style="background:var(--amarillo-vivo)"></i>Pendiente</span><span><i style="background:var(--azul-vivo)"></i>En cocina</span><span><i style="background:#0a5c40"></i>Lista</span></div>`)}
          <div class="salon" id="salon"></div>
        </div>
        <div class="tarjeta">
          ${titulo("Productos del menú", 2)}
          <div id="productos"></div>
        </div>
      </div>
      ${comandaHtml("Nueva comanda", "Selecciona una mesa", "ticket", `<span>Mesa</span><b>–</b>`, "Registrar y enviar a cocina",
        `<div class="nota-regla">${I("info")}<span>Regla del CU 0-1: el pedido debe tener al menos un producto y una mesa seleccionada.</span></div>`)}
    </div>`;

  async function pintarSalon() {
    const salon = await Bocatto.api("/salon");
    $("#salon").innerHTML = salon.map(m => {
      const p = m.pedido;
      const clase = p ? "ocupada " + p.estado : "libre";
      const texto = p ? p.estadoEtiqueta : "Libre";
      return `<button class="mesa ${clase} ${m.numero === mesaSeleccionada ? "activa" : ""}" data-mesa="${m.numero}" title="Mesa ${m.numero}">
        ${m.pedidosActivos > 1 ? `<span class="globo">${m.pedidosActivos}</span>` : ""}
        <span class="dibujo"><i class="silla s1"></i><i class="silla s2"></i><i class="silla s3"></i><i class="silla s4"></i><span class="tablero">${m.numero}</span></span>
        <span class="rotulo"><i></i>${Bocatto.esc(texto)}</span>
      </button>`;
    }).join("");
  }

  const armador = crearArmador($("#productos"), actualizar);
  function actualizar() {
    const items = armador.items();
    const total = pintarComanda($("#resumen"), items, armador);
    $("#total").textContent = Bocatto.dinero(total);
    $("#numItems").textContent = items.reduce((a, b) => a + b.cantidad, 0);
    $("#tituloResumen").textContent = mesaSeleccionada ? "Comanda de la mesa" : "Nueva comanda";
    $("#subResumen").textContent = mesaSeleccionada ? "Lista para enviar a cocina" : "Selecciona una mesa";
    $("#derechaResumen").innerHTML = `<span>Mesa</span><b>${mesaSeleccionada || "–"}</b>`;
  }
  $("#salon").addEventListener("click", e => {
    const b = e.target.closest(".mesa");
    if (!b) return;
    mesaSeleccionada = Number(b.dataset.mesa);
    vista.querySelectorAll(".mesa").forEach(x => x.classList.toggle("activa", x === b));
    actualizar();
  });
  $("#registrar").onclick = async () => {
    if (!mesaSeleccionada) {
      $("#resultado").innerHTML = aviso("error", "Selecciona una mesa en el plano del salón.");
      return;
    }
    const r = await Bocatto.api("/pedidos/mesa", { mesa: mesaSeleccionada, items: armador.items(), observaciones: $("#obs").value });
    if (r.ok) {
      $("#resultado").innerHTML = aviso("exito", `Pedido #${r.pedido.id} de la mesa ${mesaSeleccionada} registrado ${Bocatto.estado(r.pedido)}<br><small>La cocina ya lo tiene en su pantalla.</small>`);
      armador.limpiar();
      $("#obs").value = "";
      pintarSalon();
    } else {
      $("#resultado").innerHTML = aviso("error", Bocatto.esc(r.mensaje));
    }
  };
  // El plano se refresca cuando cambia el estado de cualquier pedido
  escucharEnVista("cliente", () => pintarSalon());
  pintarSalon();
  actualizar();
}

// ------------------------------------------------------------------ CU 0-2 Pedido telefónico

function vistaTelefono() {
  let tipo = "domicilio";
  vista.innerHTML = encabezado("Tomar pedido telefónico", "Registra el pedido que el cliente hace por llamada. Los datos marcados son obligatorios.", "CU 0-2 · RF-03") + `
    <div class="grilla-2">
      <div class="pila">
        <div class="tarjeta">
          ${titulo("Datos del cliente", 1)}
          <div class="fila">
            <div><label for="nombre">Nombre *</label><div class="campo-icono">${I("usuario")}<input type="text" id="nombre" placeholder="Nombre y apellido"></div>
              <div class="texto-error" id="e-nombre" hidden>${I("alerta")}Ingresa el nombre del cliente.</div></div>
            <div><label for="telefono">Teléfono *</label><div class="campo-icono">${I("telefono")}<input type="tel" id="telefono" placeholder="09XXXXXXXX"></div>
              <div class="texto-error" id="e-telefono" hidden>${I("alerta")}Ingresa un teléfono válido (empieza con 0).</div></div>
          </div>
          <label>Tipo de entrega *</label>
          <div class="segmentado" id="tipo">
            <button class="activo" data-tipo="domicilio">${I("moto")}Entrega a domicilio</button>
            <button data-tipo="retiro">${I("bolsa")}Retiro en local</button>
          </div>
          <div id="bloqueDireccion">
            <label for="direccion">Dirección de entrega *</label>
            <div class="campo-icono">${I("ubicacion")}<input type="text" id="direccion" placeholder="Calle principal, número y referencia"></div>
            <div class="texto-error" id="e-direccion" hidden>${I("alerta")}Ingresa la dirección de entrega.</div>
          </div>
        </div>
        <div class="tarjeta">
          ${titulo("Productos", 2)}
          <div id="productos"></div>
          <div class="texto-error" id="e-productos" hidden>${I("alerta")}Agrega al menos un producto.</div>
        </div>
      </div>
      ${comandaHtml("Pedido por teléfono", "Entrega a domicilio", "telefono", `<span>Canal</span><b style="font-size:18px">📞</b>`, "Registrar pedido",
        `<div class="nota-regla">${I("info")}<span>El sistema no deja registrar si falta el nombre, el teléfono, el tipo de entrega o la dirección (cuando es a domicilio).</span></div>`)}
    </div>`;
  const armador = crearArmador($("#productos"), actualizar);
  function actualizar() {
    const items = armador.items();
    const total = pintarComanda($("#resumen"), items, armador);
    $("#total").textContent = Bocatto.dinero(total);
    $("#numItems").textContent = items.reduce((a, b) => a + b.cantidad, 0);
    const nombre = $("#nombre").value.trim();
    $("#tituloResumen").textContent = nombre ? nombre : "Pedido por teléfono";
    $("#subResumen").textContent = tipo === "domicilio" ? "Entrega a domicilio" : "Retiro en local";
  }
  $("#nombre").addEventListener("input", actualizar);
  vista.querySelectorAll("#tipo button").forEach(b => b.onclick = () => {
    tipo = b.dataset.tipo;
    vista.querySelectorAll("#tipo button").forEach(x => x.classList.toggle("activo", x === b));
    $("#bloqueDireccion").hidden = tipo !== "domicilio";
    actualizar();
  });
  $("#registrar").onclick = async () => {
    ["nombre", "telefono", "direccion", "productos"].forEach(c => {
      $("#e-" + c).hidden = true;
      const campo = $("#" + c);
      if (campo && campo.tagName === "INPUT") campo.classList.remove("campo-error");
    });
    const r = await Bocatto.api("/pedidos/telefono", {
      nombre: $("#nombre").value, telefono: $("#telefono").value, tipoEntrega: tipo,
      direccion: $("#direccion").value, observaciones: $("#obs").value, items: armador.items()
    });
    if (r.ok) {
      $("#resultado").innerHTML = aviso("exito", `Pedido #${r.pedido.id} enviado a cocina ${Bocatto.estado(r.pedido)}`);
      armador.limpiar();
      ["nombre", "telefono", "direccion", "obs"].forEach(c => $("#" + c).value = "");
      actualizar();
    } else {
      (r.camposFaltantes || []).forEach(c => {
        const e = $("#e-" + c); if (e) e.hidden = false;
        const campo = $("#" + c); if (campo && campo.tagName === "INPUT") campo.classList.add("campo-error");
      });
      $("#resultado").innerHTML = aviso("error", Bocatto.esc(r.mensaje));
    }
  };
  actualizar();
}

// ------------------------------------------------------------------ CU 0-4 Cocina (Observer)

function vistaCocina() {
  let resaltar = null;
  let ultimos = [];
  vista.innerHTML = encabezado("Preparación de pedidos", "Tablero de la cocina. Los pedidos nuevos llegan solos y se avanzan en orden.", "CU 0-4 · RF-05",
    `<span class="en-vivo">En vivo · Observer</span>`) + `
    <div class="resumen-cocina" id="kpisCocina"></div>
    <div class="tablero-cocina" id="pedidos"></div>
    <div class="tarjeta" style="margin-top:22px">
      ${titulo("Secuencia de estados", "", `<span class="nota" style="margin:0" id="secuenciaDe"></span>`)}
      <div class="secuencia" id="secuencia"></div>
      <div class="nota-regla">${I("info")}<span>El sistema no permite saltar estados. Cada cambio se guarda y lo ven al instante el mesero, la caja y el cliente desde su celular.</span></div>
    </div>
    <div id="resultado"></div>`;

  const COLUMNAS = [
    { estado: "PENDIENTE", titulo: "Pendientes" },
    { estado: "EN_PREPARACION", titulo: "En preparación" },
    { estado: "LISTO", titulo: "Listos" }
  ];

  function secuencia(pedido) {
    const orden = ["PENDIENTE", "EN_PREPARACION", "LISTO", "LISTO_PARA_ENTREGAR"];
    const nombres = ["Pendiente", "En preparación", "Listo", "Listo para entregar"];
    const i = pedido ? orden.indexOf(pedido.estado) : -1;
    $("#secuencia").innerHTML = nombres.map((n, k) => `<div data-n="${k + 1}" class="${k < i ? "hecho" : k === i ? "actual" : ""}">${n}</div>`).join("");
    $("#secuenciaDe").textContent = pedido ? "Pedido #" + pedido.id : "";
  }

  function textoBoton(estado) {
    return { EN_PREPARACION: "Empezar a preparar", LISTO: "Marcar como listo", LISTO_PARA_ENTREGAR: "Listo para entregar" }[estado];
  }

  function tarjeta(p) {
    const min = Bocatto.minutosDesde(p.horaRegistro);
    return `<div class="pedido-cocina ${p.estado} ${p.id === resaltar ? "nuevo" : ""}" data-pedido="${p.id}">
      <div class="cabecera"><b>#${p.id}</b><span class="tiempo ${min >= 15 ? "tarde" : ""}" data-desde="${p.horaRegistro}">${I("reloj")}${min} min</span></div>
      <div class="meta">${origenHtml(p)}${p.cliente ? `<span class="origen">${I("usuario")}${Bocatto.esc(p.cliente)}</span>` : ""}<span class="origen">${p.hora}</span></div>
      <ul>${p.lineas.map(l => `<li><span class="cant">${l.cantidad}</span>${Bocatto.esc(l.producto)}</li>`).join("")}</ul>
      ${p.observaciones ? `<div class="obs">${I("nota")}${Bocatto.esc(p.observaciones)}</div>` : ""}
      ${p.siguienteEstado ? `<button class="boton ${p.siguienteEstado === "LISTO_PARA_ENTREGAR" ? "verde" : p.siguienteEstado === "LISTO" ? "oscuro" : ""}" data-id="${p.id}" data-estado="${p.siguienteEstado}">${textoBoton(p.siguienteEstado)}</button>` : ""}
    </div>`;
  }

  async function cargar() {
    const pedidos = await Bocatto.api("/cocina/pedidos");
    ultimos = pedidos;
    const cuenta = e => pedidos.filter(p => p.estado === e).length;
    $("#kpisCocina").innerHTML = `
      <div class="kpi amarillo"><div class="icono-kpi">${I("ticket")}</div><div><div class="valor">${cuenta("PENDIENTE")}</div><div class="titulo">Pendientes</div></div></div>
      <div class="kpi azul"><div class="icono-kpi">${I("cocina")}</div><div><div class="valor">${cuenta("EN_PREPARACION")}</div><div class="titulo">En preparación</div></div></div>
      <div class="kpi verde"><div class="icono-kpi">${I("ok")}</div><div><div class="valor">${cuenta("LISTO")}</div><div class="titulo">Listos</div></div></div>
      <div class="kpi"><div class="icono-kpi">${I("reloj")}</div><div><div class="valor">${pedidos.length ? Math.max(...pedidos.map(p => Bocatto.minutosDesde(p.horaRegistro))) : 0} min</div><div class="titulo">Espera más larga</div></div></div>`;
    $("#pedidos").innerHTML = COLUMNAS.map(c => {
      const lista = pedidos.filter(p => p.estado === c.estado);
      return `<div class="columna ${c.estado}">
        <div class="cabeza-col"><i></i>${c.titulo}<span class="conteo">${lista.length}</span></div>
        ${lista.length ? lista.map(tarjeta).join("") : `<div class="vacio-col">Sin pedidos aquí</div>`}
      </div>`;
    }).join("");
    secuencia(pedidos.find(p => p.id === resaltar) || pedidos[0]);
    $("#pedidos").querySelectorAll("button[data-estado]").forEach(b => b.onclick = async () => {
      const r = await Bocatto.api("/cocina/estado", { id: b.dataset.id, estado: b.dataset.estado });
      if (!r.ok) $("#resultado").innerHTML = aviso("error", Bocatto.esc(r.mensaje));
      else { resaltar = r.pedido.id; secuencia(r.pedido); }
    });
  }

  // Observer: PantallaCocina recibe el aviso y la vista se actualiza sola
  escucharEnVista("cocina", ev => {
    if (ev.tipo === "PEDIDO_REGISTRADO") {
      resaltar = ev.pedido.id;
      Bocatto.toast("Nuevo pedido en cocina", ev.mensaje, true);
    }
    cargar();
  });
  // Los minutos de espera avanzan sin recargar
  app.temporizadores.push(setInterval(() => {
    vista.querySelectorAll(".tiempo[data-desde]").forEach(t => {
      const m = Bocatto.minutosDesde(t.dataset.desde);
      t.innerHTML = I("reloj") + m + " min";
      t.classList.toggle("tarde", m >= 15);
    });
  }, 30000));
  cargar();
}

// ------------------------------------------------------------------ CU 0-5 Caja (Strategy)

function vistaCaja() {
  let pedido = null;
  let metodo = "efectivo";
  vista.innerHTML = encabezado("Cobrar pedido en la caja", "Busca el pedido por mesa o por número, escoge el método de pago y registra el cobro.", "CU 0-5 · RF-06",
    `<span class="en-vivo">En vivo · Observer</span>`) + `
    <div class="grilla-2">
      <div class="pila">
        <div class="tarjeta">
          ${titulo("Buscar pedido", 1)}
          <div class="fila" style="grid-template-columns:1fr 1fr auto;align-items:end">
            <div><label for="buscarMesa">Número de mesa</label><div class="campo-icono">${I("mesa")}<input type="number" id="buscarMesa" min="1" placeholder="4"></div></div>
            <div><label for="buscarPedido">o número de pedido</label><div class="campo-icono">${I("ticket")}<input type="text" id="buscarPedido" placeholder="#0045"></div></div>
            <button class="boton oscuro" id="buscar">${I("buscar")}Buscar</button>
          </div>
          <div id="detalle" style="margin-top:18px"></div>
        </div>
        <div class="tarjeta">
          ${titulo("Listos para cobrar", "", `<span class="en-vivo">En vivo</span>`)}
          <div id="porCobrar"></div>
        </div>
      </div>
      <div class="tarjeta pegajoso">
        ${titulo("Método de pago", 2)}
        <div class="metodos" id="metodos">
          <button class="metodo activo" data-metodo="efectivo"><span class="icono-metodo">${I("efectivo")}</span><b>Efectivo</b><small>Calcula el cambio</small></button>
          <button class="metodo" data-metodo="digital"><span class="icono-metodo">${I("digital")}</span><b>Digital</b><small>Transferencia o tarjeta</small></button>
        </div>
        <div id="camposEfectivo">
          <label for="recibido">Monto recibido</label>
          <div class="campo-icono">${I("dinero")}<input type="number" id="recibido" step="0.01" min="0" placeholder="0.00"></div>
          <div class="rapidos" id="rapidos">
            <button type="button" data-monto="exacto">Exacto</button>
            <button type="button" data-monto="5">$5</button><button type="button" data-monto="10">$10</button>
            <button type="button" data-monto="20">$20</button><button type="button" data-monto="50">$50</button>
          </div>
          <div class="cambio-grande" id="cajaCambio"><span>Cambio</span><b id="cambio">$0.00</b></div>
        </div>
        <div id="camposDigital" hidden>
          <label for="comprobante">Número de comprobante</label>
          <div class="campo-icono">${I("ticket")}<input type="text" id="comprobante" placeholder="Ej.: TRX-458912"></div>
        </div>
        <button class="boton grande bloque verde" id="pagar" style="margin-top:20px">${I("ok")}Registrar pago</button>
        <div id="resultado"></div>
        <div class="nota-regla">${I("capas")}<span>Cada método se valida con su propia estrategia (patrón Strategy). Solo se cobra un pedido que ya está listo.</span></div>
      </div>
    </div>`;

  function mostrarDetalle(lista) {
    if (!lista.length) {
      pedido = null;
      $("#detalle").innerHTML = aviso("error", "No hay pedidos sin pagar con ese dato.");
      calcularCambio();
      return;
    }
    pedido = lista[0];
    $("#detalle").innerHTML = `
      <div class="recibo">
        <div class="cab-recibo"><div><b style="font-size:18px">Pedido #${pedido.id}</b><div style="margin-top:6px">${origenHtml(pedido)}</div></div>
          ${pedido.estado === "PAGADO" ? `<span class="sello">${I("ok")}Pagado</span>` : Bocatto.estado(pedido)}</div>
        ${pedido.lineas.map(l => `<div class="linea"><span class="cant">${l.cantidad}×</span><span class="nom">${Bocatto.esc(l.producto)}</span><span class="sub">${Bocatto.dinero(l.subtotal)}</span></div>`).join("")}
        <div class="total" style="margin-bottom:0"><span>Total a pagar</span><span>${Bocatto.dinero(pedido.total)}</span></div>
      </div>
      ${lista.length > 1 ? `<p class="nota">La mesa tiene ${lista.length} pedidos sin pagar. Se muestra el más reciente.</p>` : ""}`;
    calcularCambio();
  }

  function calcularCambio() {
    const recibido = Number($("#recibido").value || 0);
    const falta = pedido && recibido > 0 && recibido < pedido.total;
    const cambio = pedido && recibido >= pedido.total ? recibido - pedido.total : 0;
    $("#cambio").textContent = falta ? "Faltan " + Bocatto.dinero(pedido.total - recibido) : Bocatto.dinero(cambio);
    $("#cajaCambio").classList.toggle("falta", !!falta);
  }

  async function cargarPorCobrar() {
    const lista = await Bocatto.api("/caja/pendientes");
    $("#porCobrar").innerHTML = lista.length
      ? `<div class="por-cobrar">${lista.map(p => `
          <div class="item-cobro">
            <div class="num-pedido">#${p.id}</div>
            <div class="datos"><b>${Bocatto.esc(p.origen)}</b><small>${p.lineas.reduce((a, l) => a + l.cantidad, 0)} productos · ${p.hora}</small></div>
            ${Bocatto.estado(p)}
            <span class="monto">${Bocatto.dinero(p.total)}</span>
            <button class="boton chico" data-id="${p.id}">Cobrar</button>
          </div>`).join("")}</div>`
      : `<div class="vacio-ilustrado"><div class="burbuja">🧾</div><b>Todavía no hay pedidos listos</b>Aparecen aquí apenas la cocina los marca como listos.</div>`;
    $("#porCobrar").querySelectorAll("button[data-id]").forEach(b => b.onclick = async () => {
      $("#buscarPedido").value = b.dataset.id;
      $("#buscarMesa").value = "";
      $("#resultado").innerHTML = "";
      mostrarDetalle(await Bocatto.api("/caja/buscar?pedido=" + b.dataset.id));
    });
  }

  $("#buscar").onclick = async () => {
    const numPedido = $("#buscarPedido").value.trim();
    const ruta = numPedido ? "/caja/buscar?pedido=" + encodeURIComponent(numPedido) : "/caja/buscar?mesa=" + encodeURIComponent($("#buscarMesa").value);
    $("#resultado").innerHTML = "";
    mostrarDetalle(await Bocatto.api(ruta));
  };
  $("#recibido").oninput = calcularCambio;
  $("#rapidos").onclick = e => {
    const b = e.target.closest("button[data-monto]");
    if (!b) return;
    $("#recibido").value = b.dataset.monto === "exacto" ? (pedido ? pedido.total.toFixed(2) : "") : b.dataset.monto;
    calcularCambio();
  };
  vista.querySelectorAll("#metodos button").forEach(b => b.onclick = () => {
    metodo = b.dataset.metodo;
    vista.querySelectorAll("#metodos button").forEach(x => x.classList.toggle("activo", x === b));
    $("#camposEfectivo").hidden = metodo !== "efectivo";
    $("#camposDigital").hidden = metodo !== "digital";
  });
  $("#pagar").onclick = async () => {
    if (!pedido) {
      $("#resultado").innerHTML = aviso("error", "Primero busca el pedido.");
      return;
    }
    const r = await Bocatto.api("/caja/pagar", { id: pedido.id, metodo, recibido: $("#recibido").value, comprobante: $("#comprobante").value });
    if (r.ok) {
      $("#resultado").innerHTML = aviso("exito", `Pedido #${r.pedido.id} pagado y habilitado para entregar.<br><small>${Bocatto.esc(r.mensaje)}</small>`);
      pedido = r.pedido;
      $("#recibido").value = ""; $("#comprobante").value = "";
      mostrarDetalle([r.pedido]);
    } else {
      $("#resultado").innerHTML = aviso("error", Bocatto.esc(r.mensaje));
    }
  };

  // Observer: PantallaCaja se entera cuando un pedido queda listo
  escucharEnVista("caja", ev => {
    if (ev.tipo === "ESTADO_CAMBIADO") Bocatto.toast("Caja", ev.mensaje, true);
    cargarPorCobrar();
  });
  cargarPorCobrar();
}

// ------------------------------------------------------------------ CU 0-6 Estado del pedido (vista del personal)

function vistaEstado() {
  let actual = null;
  vista.innerHTML = encabezado("Estado de pedidos", "Consulta en qué va un pedido. Es lo mismo que ve el cliente desde su celular.", "CU 0-6 · RF-07") + `
    <div class="grilla-2">
      <div class="tarjeta">
        ${titulo("Consultar pedido", 1)}
        <div class="fila" style="grid-template-columns:1fr auto;align-items:end">
          <div><label for="numero">Número de pedido</label><div class="campo-icono">${I("ticket")}<input type="text" id="numero" placeholder="#0045"></div></div>
          <button class="boton oscuro" id="consultar">${I("buscar")}Consultar</button>
        </div>
        <div id="resultado" style="margin-top:18px"></div>
      </div>
      <div class="tarjeta">
        ${titulo("Vista del cliente", "", I("digital"))}
        <p class="nota" style="margin-top:0">El cliente escanea el QR de su mesa y ve esta misma información en su celular, actualizada en tiempo real. Abre la vista de una mesa:</p>
        <div id="enlaces"></div>
      </div>
    </div>`;
  $("#enlaces").innerHTML = app.menu.mesas.map(m =>
    `<a class="chip" href="/estado?qr=${encodeURIComponent(m.codigoQR)}" target="_blank">${I("enlace")}Mesa ${m.numero}</a>`).join("");

  function pintar(p) {
    actual = p;
    $("#resultado").innerHTML = `
      <div class="recibo">
        <div class="cab-recibo" style="margin-bottom:16px"><div><b style="font-size:18px">Pedido #${p.id}</b><div style="margin-top:6px">${origenHtml(p)}</div></div>${Bocatto.estado(p)}</div>
        ${dibujarProgreso(p)}
      </div>
      <p class="nota"><span class="en-vivo">En vivo</span> Última actualización ${p.actualizado}</p>`;
  }
  $("#consultar").onclick = async () => {
    const r = await Bocatto.api("/estado?pedido=" + encodeURIComponent($("#numero").value));
    if (r.ok) pintar(r.pedido);
    else $("#resultado").innerHTML = aviso("error", Bocatto.esc(r.mensaje));
  };
  escucharEnVista("cliente", ev => { if (actual && ev.pedido.id === actual.id) pintar(ev.pedido); });
}

// ------------------------------------------------------------------ CU 0-7 Administración

function vistaAdmin() {
  vista.innerHTML = encabezado("Administración", "Menú digital, códigos QR de las mesas, promociones y reportes.", "CU 0-7 · RF-08") + `
    <div class="pestanas" id="pestanas">
      <button data-p="menu" class="activo">${I("menu")}Menú digital</button>
      <button data-p="mesas">${I("qr")}Mesas y QR</button>
      <button data-p="promos">${I("promo")}Promociones</button>
      <button data-p="reportes">${I("reporte")}Reportes</button>
    </div>
    <div id="contenidoAdmin"></div>`;
  const pestanas = { menu: adminMenu, mesas: adminMesas, promos: adminPromos, reportes: adminReportes };
  vista.querySelectorAll("#pestanas button").forEach(b => b.onclick = () => {
    vista.querySelectorAll("#pestanas button").forEach(x => x.classList.toggle("activo", x === b));
    pestanas[b.dataset.p]();
  });
  adminMenu();
}

async function adminMenu() {
  const productos = await Bocatto.api("/admin/productos");
  const c = $("#contenidoAdmin");
  c.innerHTML = `
    <div class="grilla-2">
      <div class="tarjeta">
        ${titulo("Productos del menú", "", `<span class="nota" style="margin:0">${productos.length} productos</span>`)}
        <table><thead><tr><th>Producto</th><th>Categoría</th><th class="num">Precio</th><th>Disponible</th><th></th></tr></thead>
        <tbody>${productos.map(p => {
          const f = Bocatto.foto(p);
          return `<tr data-id="${p.id}">
            <td><div class="celda-producto"><span class="mini-foto" style="--tono:${f.tono}">${f.emoji}</span><b>${Bocatto.esc(p.nombre)}</b></div></td>
            <td>${Bocatto.esc(p.categoria)}</td><td class="num"><b>${Bocatto.dinero(p.precio)}</b></td>
            <td><span class="estado ${p.disponible ? "LISTO" : "PENDIENTE"}">${p.disponible ? "Disponible" : "Oculto"}</span></td>
            <td class="num"><button class="boton chico secundario" data-editar="${p.id}">${I("editar")}Editar</button></td>
          </tr>`;
        }).join("")}</tbody></table>
      </div>
      <div class="tarjeta pegajoso">
        ${titulo(`<span id="tituloForm">Agregar producto</span>`, "", "")}
        <input type="hidden" id="pid">
        <div class="mini-foto" id="vistaPrevia" style="width:72px;height:72px;font-size:38px;border-radius:16px">🍽️</div>
        <label for="pnombre">Nombre *</label><input type="text" id="pnombre" placeholder="Ej.: Hamburguesa doble">
        <label for="pcategoria">Categoría</label>
        <input type="text" id="pcategoria" list="categorias" placeholder="Platos fuertes, Bebidas…">
        <datalist id="categorias">${[...new Set(productos.map(p => p.categoria))].map(x => `<option value="${Bocatto.esc(x)}">`).join("")}</datalist>
        <label for="pprecio">Precio *</label><div class="campo-icono">${I("dinero")}<input type="number" id="pprecio" step="0.05" min="0" placeholder="0.00"></div>
        <label class="interruptor" style="margin-top:16px"><input type="checkbox" id="pdisponible" checked> Disponible en el menú</label>
        <div style="display:flex;gap:10px;margin-top:20px">
          <button class="boton" id="guardarProducto">${I("ok")}Guardar</button>
          <button class="boton fantasma" id="nuevoProducto">${I("mas")}Nuevo</button>
        </div>
        <div id="resultadoProducto"></div>
        <div class="nota-regla">${I("info")}<span>El nombre y el precio son obligatorios. Si un producto no está disponible, no aparece para pedir.</span></div>
      </div>
    </div>`;
  const previa = () => {
    const f = Bocatto.foto({ nombre: $("#pnombre").value, categoria: $("#pcategoria").value });
    $("#vistaPrevia").textContent = f.emoji;
    $("#vistaPrevia").style.setProperty("--tono", f.tono);
  };
  $("#pnombre").oninput = previa;
  $("#pcategoria").oninput = previa;
  function llenar(p) {
    $("#pid").value = p ? p.id : "";
    $("#pnombre").value = p ? p.nombre : "";
    $("#pcategoria").value = p ? p.categoria : "";
    $("#pprecio").value = p ? p.precio : "";
    $("#pdisponible").checked = p ? p.disponible : true;
    $("#tituloForm").textContent = p ? "Editar " + p.nombre : "Agregar producto";
    previa();
  }
  c.querySelectorAll("[data-editar]").forEach(b => b.onclick = () => llenar(productos.find(p => p.id === b.dataset.editar)));
  $("#nuevoProducto").onclick = () => llenar(null);
  $("#guardarProducto").onclick = async () => {
    const r = await Bocatto.api("/admin/productos", {
      id: $("#pid").value, nombre: $("#pnombre").value, categoria: $("#pcategoria").value,
      precio: $("#pprecio").value, disponible: $("#pdisponible").checked
    });
    if (r.ok) { await cargarMenu(); await adminMenu(); $("#resultadoProducto").innerHTML = aviso("exito", Bocatto.esc(r.mensaje)); }
    else $("#resultadoProducto").innerHTML = aviso("error", Bocatto.esc(r.mensaje));
  };
}

async function adminMesas() {
  const mesas = await Bocatto.api("/admin/mesas");
  const c = $("#contenidoAdmin");
  c.innerHTML = `
    <div class="tarjeta" style="margin-bottom:20px">
      <div style="display:flex;gap:18px;align-items:flex-end;flex-wrap:wrap">
        <div style="flex:1;min-width:280px">
          ${titulo("Códigos QR de las mesas", "", "")}
          <p class="nota" style="margin:0">Cada mesa tiene su QR. El cliente lo escanea con el celular conectado al WiFi del restaurante y abre el menú digital.</p>
          <p class="nota" style="margin:8px 0 0;display:flex;align-items:center;gap:8px">${I("wifi")}Dirección del sistema en la red: <span class="chip">${Bocatto.esc(app.urlRed)}</span></p>
        </div>
        <div style="display:flex;gap:10px;align-items:flex-end">
          <div><label for="nuevaMesa" style="margin-top:0">Agregar mesa número</label><input type="number" id="nuevaMesa" min="1" style="width:170px" placeholder="9"></div>
          <button class="boton" id="agregarMesa">${I("mas")}Crear mesa con QR</button>
          <button class="boton fantasma no-imprimir" onclick="window.print()">${I("imprimir")}Imprimir</button>
        </div>
      </div>
      <div id="resultadoMesa"></div>
    </div>
    <div class="qrs">
      ${mesas.map(m => `
        <div class="qr-mesa">
          <div class="cab-qr"><small>Bocatto Valley</small><b>Mesa ${m.numero}</b></div>
          <div class="cuerpo-qr">
            <div class="qr" id="qr-${m.numero}"></div>
            <span class="indicacion">${I("digital")}Escanea para ver el menú</span>
            <code>${Bocatto.esc(m.codigoQR)}</code>
            <div class="acciones-qr no-imprimir">
              <a class="boton chico secundario" href="/m/${encodeURIComponent(m.codigoQR)}" target="_blank">${I("enlace")}Abrir</a>
              <button class="boton chico fantasma" data-regenerar="${m.numero}">${I("recargar")}Nuevo</button>
            </div>
          </div>
        </div>`).join("")}
    </div>`;
  mesas.forEach(m => Bocatto.qr($("#qr-" + m.numero), app.urlRed + "/m/" + encodeURIComponent(m.codigoQR)));
  async function asignar(numero) {
    const r = await Bocatto.api("/admin/mesas", { mesa: numero });
    await cargarMenu();
    await adminMesas();
    $("#resultadoMesa").innerHTML = aviso(r.ok ? "exito" : "error", Bocatto.esc(r.mensaje));
  }
  c.querySelectorAll("[data-regenerar]").forEach(b => b.onclick = () => asignar(Number(b.dataset.regenerar)));
  $("#agregarMesa").onclick = () => {
    const n = Number($("#nuevaMesa").value);
    if (n > 0) asignar(n);
  };
}

async function adminPromos() {
  const promos = await Bocatto.api("/admin/promociones");
  const c = $("#contenidoAdmin");
  c.innerHTML = `
    <div class="grilla-2">
      <div class="tarjeta">
        ${titulo("Promociones", "", `<span class="nota" style="margin:0">${promos.filter(p => p.vigente).length} vigentes</span>`)}
        ${promos.map(p => `
          <div class="promo-item">
            <div class="icono-promo">${I("promo")}</div>
            <div class="texto-promo">${Bocatto.esc(p.descripcion)}</div>
            <label class="interruptor"><input type="checkbox" data-promo="${p.id}" ${p.vigente ? "checked" : ""}> Vigente</label>
          </div>`).join("") || `<div class="vacio">No hay promociones</div>`}
        <div class="nota-regla">${I("info")}<span>Solo las promociones vigentes se muestran en el menú digital del cliente.</span></div>
      </div>
      <div class="tarjeta">
        ${titulo("Nueva promoción", "", "")}
        <label for="promoDesc">Descripción</label><input type="text" id="promoDesc" placeholder="Ej.: 2x1 en limonadas de 15:00 a 17:00">
        <label class="interruptor" style="margin-top:16px"><input type="checkbox" id="promoVigente" checked> Vigente desde ahora</label>
        <div style="margin-top:18px"><button class="boton" id="guardarPromo">${I("ok")}Guardar promoción</button></div>
        <div id="resultadoPromo"></div>
      </div>
    </div>`;
  c.querySelectorAll("[data-promo]").forEach(chk => chk.onchange = async () => {
    const p = promos.find(x => x.id === chk.dataset.promo);
    await Bocatto.api("/admin/promociones", { id: p.id, descripcion: p.descripcion, vigente: chk.checked });
  });
  $("#guardarPromo").onclick = async () => {
    const r = await Bocatto.api("/admin/promociones", { descripcion: $("#promoDesc").value, vigente: $("#promoVigente").checked });
    if (r.ok) await adminPromos();
    else $("#resultadoPromo").innerHTML = aviso("error", Bocatto.esc(r.mensaje));
  };
}

async function adminReportes() {
  const r = await Bocatto.api("/admin/reportes");
  const barras = (obj, dinero) => {
    const max = Math.max(1, ...Object.values(obj));
    const filas = Object.entries(obj).map(([k, v]) => `
      <div class="barra-dato"><span>${Bocatto.esc(k)}</span><div class="riel"><div class="relleno" style="width:${(v / max) * 100}%"></div></div>
      <b style="text-align:right">${dinero ? Bocatto.dinero(v) : v}</b></div>`).join("");
    return filas || `<div class="vacio">Sin datos todavía</div>`;
  };
  const pagados = r.porEstado["pagado"] || 0;
  $("#contenidoAdmin").innerHTML = `
    <div class="kpis">
      <div class="kpi"><div class="icono-kpi">${I("ticket")}</div><div><div class="valor">${r.totalPedidos}</div><div class="titulo">Pedidos registrados</div></div></div>
      <div class="kpi morado"><div class="icono-kpi">${I("ok")}</div><div><div class="valor">${pagados}</div><div class="titulo">Pedidos pagados</div></div></div>
      <div class="kpi verde"><div class="icono-kpi">${I("dinero")}</div><div><div class="valor">${Bocatto.dinero(r.totalVendido)}</div><div class="titulo">Total vendido</div></div></div>
      <div class="kpi azul"><div class="icono-kpi">${I("reporte")}</div><div><div class="valor">${Bocatto.dinero(pagados ? r.totalVendido / pagados : 0)}</div><div class="titulo">Ticket promedio</div></div></div>
    </div>
    <div class="grilla-2 mitad">
      <div class="tarjeta">${titulo("Pedidos por estado", "", "")}${barras(r.porEstado)}</div>
      <div class="tarjeta">${titulo("Pedidos por canal", "", "")}${barras(r.porCanal)}</div>
      <div class="tarjeta">${titulo("Ventas por método de pago", "", "")}${barras(r.porMetodo, true)}</div>
      <div class="tarjeta">${titulo("Productos más vendidos", "", "")}${barras(r.masVendidos)}</div>
    </div>
    <div class="tarjeta no-imprimir" style="margin-top:20px;display:flex;gap:10px;align-items:center;flex-wrap:wrap">
      <button class="boton secundario" onclick="window.print()">${I("imprimir")}Imprimir reporte</button>
      <button class="boton fantasma" id="reiniciar">${I("recargar")}Reiniciar datos de demostración</button>
      <span class="nota" style="margin:0">Reiniciar borra los pedidos y deja el menú inicial.</span>
    </div>`;
  $("#reiniciar").onclick = async () => {
    if (!confirm("¿Borrar todos los pedidos y volver a los datos iniciales?")) return;
    await Bocatto.api("/admin/reiniciar", {});
    await cargarMenu();
    adminReportes();
  };
}

// ------------------------------------------------------------------ Monitor de patrones

async function vistaMonitor() {
  const datos = await Bocatto.api("/monitor");
  vista.innerHTML = encabezado("Monitor de patrones de diseño", "Aquí se ve en vivo cuándo actúa cada patrón mientras se usa el sistema.", "Observer · Strategy",
    `<span class="en-vivo">En vivo</span>`) + `
    <div class="grilla-2 mitad">
      <div class="tarjeta patron observer">
        <div class="cab-patron"><div class="icono-kpi">${I("campana")}</div><div><h3>Observer</h3><small>CU 0-4 Preparación del pedido</small></div></div>
        <p class="nota" style="margin-top:0">Sujeto: <span class="chip">CentralNotificaciones</span><br>Los controles solo publican el evento y la central avisa a todas las pantallas suscritas.</p>
        <div><b style="font-size:13px">Observadores suscritos</b><br>${datos.observadores.map(o => `<span class="chip">${o.nombre}</span>`).join("")}</div>
        <div style="margin-top:10px"><b style="font-size:13px">Pantallas abiertas ahora</b><br>
          ${Object.entries(datos.pantallasAbiertas).map(([k, v]) => `<span class="chip">${k}: ${v}</span>`).join("")}</div>
      </div>
      <div class="tarjeta patron">
        <div class="cab-patron"><div class="icono-kpi">${I("capas")}</div><div><h3>Strategy</h3><small>CU 0-5 Cobro en caja</small></div></div>
        <p class="nota" style="margin-top:0">Contexto: <span class="chip">ControlCobro</span> Interfaz: <span class="chip">EstrategiaPago</span><br>El cajero escoge el método y el control usa esa estrategia sin un if por cada forma de pago.</p>
        <div><b style="font-size:13px">Estrategias registradas</b><br>${datos.estrategias.map(e => `<span class="chip">${e}</span>`).join("")}</div>
      </div>
    </div>
    <div class="ventana-consola" style="margin-top:20px">
      <div class="barra-ventana"><i style="background:#ff5f57"></i><i style="background:#febc2e"></i><i style="background:#28c840"></i><span style="margin-left:8px">Bitácora de patrones</span><span class="en-vivo" style="margin-left:auto">En vivo</span></div>
      <div class="consola" id="consola"></div>
    </div>
    <p class="nota">Lo mismo se imprime en la consola del servidor. Abre otra pestaña, registra un pedido, cámbialo en cocina y cóbralo para ver cómo aparecen las líneas.</p>`;
  const consola = $("#consola");
  const agregar = linea => {
    const tipo = (linea.match(/\[(\w+)\]/) || [])[1] || "";
    const div = document.createElement("div");
    div.className = tipo;
    div.textContent = linea;
    consola.appendChild(div);
    consola.scrollTop = consola.scrollHeight;
  };
  datos.historial.forEach(agregar);
  escucharEnVista("monitor", ev => agregar(ev.linea));
}
