/*
 * app.js — Ferretería "Don Pepe"
 * SweetAlert + validaciones JavaScript (reto 2 del laboratorio S6). Sección 14.1 de la especificación.
 *
 * Se activa con atributos data-* en el HTML, así las JSP no llevan JavaScript:
 *   data-flash="success|error|warning" data-texto="..."  -> mensaje emergente al cargar la página
 *   <form data-confirmar="¿Seguro?">                       -> pide confirmación antes de enviar
 *   <form class="needs-validation" novalidate>             -> validación HTML5 con estilos de Bootstrap
 *   <form data-validar-clave>                              -> los campos clave y claveRepetida deben coincidir
 *   [data-aviso-precio]                                     -> aviso si precioVenta < precioCompra
 *   <button data-imprimir>                                  -> imprime la página (comprobante)
 *   <h:commandButton p:data-confirmar-clic="¿Seguro?">      -> confirmación en botones de JSF (también AJAX)
 *
 * Importante: esto solo AYUDA al usuario. Las reglas se vuelven a validar en Java (Fachada) y en la BD.
 */
(function () {
    'use strict';

    const hayAlertas = typeof window.Swal !== 'undefined';

    const TITULOS = { success: 'Éxito', error: 'Error', warning: 'Atención' };
    const COLOR_PRINCIPAL = '#1E2761';

    /* 1. Mensajes flash con SweetAlert (uno detrás de otro). */
    async function mostrarMensajesFlash() {
        if (!hayAlertas) {
            return; // Sin SweetAlert se quedan las alertas de Bootstrap.
        }
        const mensajes = document.querySelectorAll('[data-flash]');
        for (const elemento of mensajes) {
            elemento.classList.add('d-none');
            const tipo = elemento.dataset.flash;
            await Swal.fire({
                icon: tipo,
                title: TITULOS[tipo] || 'Mensaje',
                text: elemento.dataset.texto,
                confirmButtonColor: COLOR_PRINCIPAL
            });
        }
    }

    /* 2. Claves iguales en los formularios con data-validar-clave. */
    function validarClaves(formulario) {
        if (!formulario.hasAttribute('data-validar-clave')) {
            return;
        }
        const clave = formulario.elements.namedItem('clave');
        const repetida = formulario.elements.namedItem('claveRepetida');
        if (!clave || !repetida) {
            return;
        }
        repetida.setCustomValidity(clave.value === repetida.value ? '' : 'Las contraseñas no coinciden');
    }

    /* 3. Aviso (no bloquea) si el precio de venta es menor que el de compra. */
    function revisarPrecios(formulario) {
        const compra = formulario.elements.namedItem('precioCompra');
        const venta = formulario.elements.namedItem('precioVenta');
        const aviso = formulario.querySelector('[data-aviso-precio]');
        if (!compra || !venta || !aviso) {
            return;
        }
        const pc = parseFloat(compra.value);
        const pv = parseFloat(venta.value);
        aviso.classList.toggle('d-none', !(pc > 0 && pv > 0 && pv < pc));
    }

    /* 4. Confirmación antes de enviar (data-confirmar). */
    function confirmarEnvio(formulario) {
        const pregunta = formulario.dataset.confirmar;
        const enviar = function () {
            formulario.dataset.confirmado = 'si';
            formulario.submit(); // submit() no vuelve a disparar el evento: no se pregunta dos veces
        };
        if (!hayAlertas) {
            if (window.confirm(pregunta)) {
                enviar();
            }
            return;
        }
        Swal.fire({
            icon: 'warning',
            title: '¿Está seguro?',
            text: pregunta,
            showCancelButton: true,
            confirmButtonText: 'Sí, continuar',
            cancelButtonText: 'Cancelar',
            confirmButtonColor: COLOR_PRINCIPAL,
            cancelButtonColor: '#6c757d',
            reverseButtons: true
        }).then(function (resultado) {
            if (resultado.isConfirmed) {
                enviar();
            }
        });
    }

    /* Un solo manejador de "submit" para todos los formularios: primero valida, luego confirma. */
    document.addEventListener('submit', function (evento) {
        const formulario = evento.target;

        if (formulario.classList.contains('needs-validation') || formulario.hasAttribute('data-validar-clave')) {
            validarClaves(formulario);
            if (!formulario.checkValidity()) {
                evento.preventDefault();
                evento.stopPropagation();
                formulario.classList.add('was-validated');
                return;
            }
        }

        if (formulario.dataset.confirmar && formulario.dataset.confirmado !== 'si') {
            evento.preventDefault();
            confirmarEnvio(formulario);
        }
    });

    /*
     * 5. Confirmación en botones de JSF (data-confirmar-clic). JSF envía el formulario desde el propio botón
     * (y en AJAX desde su onclick), por eso se intercepta el clic en la fase de CAPTURA, antes que JSF.
     * Si el usuario acepta, se repite el clic y esta vez se deja pasar.
     */
    document.addEventListener('click', function (evento) {
        const boton = evento.target.closest('[data-confirmar-clic]');
        if (!boton || boton.disabled) {
            return;
        }
        if (boton.dataset.confirmado === 'si') {
            delete boton.dataset.confirmado;
            return;
        }
        evento.preventDefault();
        evento.stopImmediatePropagation();
        const continuar = function () {
            boton.dataset.confirmado = 'si';
            boton.click();
        };
        const pregunta = boton.dataset.confirmarClic;
        if (!hayAlertas) {
            if (window.confirm(pregunta)) {
                continuar();
            }
            return;
        }
        Swal.fire({
            icon: 'warning',
            title: '¿Está seguro?',
            text: pregunta,
            showCancelButton: true,
            confirmButtonText: 'Sí, continuar',
            cancelButtonText: 'Cancelar',
            confirmButtonColor: COLOR_PRINCIPAL,
            cancelButtonColor: '#6c757d',
            reverseButtons: true
        }).then(function (resultado) {
            if (resultado.isConfirmed) {
                continuar();
            }
        });
    }, true);

    /* Botón Imprimir del comprobante (data-imprimir): sin JavaScript dentro de la JSP. */
    document.addEventListener('click', function (evento) {
        if (evento.target.closest('[data-imprimir]')) {
            window.print();
        }
    });

    /* Revalida mientras el usuario escribe. */
    document.addEventListener('input', function (evento) {
        const formulario = evento.target.form;
        if (!formulario) {
            return;
        }
        validarClaves(formulario);
        revisarPrecios(formulario);
    });

    document.addEventListener('DOMContentLoaded', function () {
        document.querySelectorAll('form').forEach(revisarPrecios);
        mostrarMensajesFlash();
    });
})();
