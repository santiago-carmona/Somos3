/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/javascript.js to edit this template
 */

document.addEventListener('DOMContentLoaded', function () {
    const lista = document.getElementById('listaProductos');
    if (!lista) return;

    const porPagina = parseInt(lista.dataset.porPagina, 10) || 8;
    const original = Array.from(lista.querySelectorAll('.producto-item'));
    const selector = document.getElementById('ordenProductos');
    const nav = document.getElementById('paginacion');
    let ordenados = original.slice();
    let pagina = 1;

    function ordenar() {
        const tipo = selector ? selector.value : 'default';
        ordenados = original.slice();
        if (tipo === 'az') {
            ordenados.sort((a, b) => a.dataset.nombre.localeCompare(b.dataset.nombre, 'es'));
        } else if (tipo === 'precioAsc') {
            ordenados.sort((a, b) => Number(a.dataset.precio) - Number(b.dataset.precio));
        } else if (tipo === 'precioDesc') {
            ordenados.sort((a, b) => Number(b.dataset.precio) - Number(a.dataset.precio));
        }
    }

    function boton(texto, destino, activa) {
        const b = document.createElement('button');
        b.type = 'button';
        b.className = 'btn-pagina' + (activa ? ' activa' : '');
        b.textContent = texto;
        b.addEventListener('click', function () {
            pagina = destino;
            mostrar();
            lista.scrollIntoView({behavior: 'smooth', block: 'start'});
        });
        return b;
    }

    function mostrar() {
        const total = Math.max(1, Math.ceil(ordenados.length / porPagina));
        if (pagina > total) pagina = total;
        ordenados.forEach(function (el, i) {
            lista.appendChild(el); // reacomoda en el nuevo orden
            el.classList.toggle('d-none', i < (pagina - 1) * porPagina || i >= pagina * porPagina);
        });
        nav.innerHTML = '';
        if (total <= 1) return;
        if (pagina > 1) nav.appendChild(boton('<', pagina - 1, false));
        for (let n = 1; n <= total; n++) nav.appendChild(boton(String(n), n, n === pagina));
        if (pagina < total) nav.appendChild(boton('>', pagina + 1, false));
    }

    if (selector) {
        selector.addEventListener('change', function () {
            ordenar();
            pagina = 1;
            mostrar();
        });
    }
    ordenar();
    mostrar();
});

