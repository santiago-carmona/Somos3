/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/javascript.js to edit this template
 */

function mostrarImagen(input) {
    if (input.files && input.files[0]) {
        const imagen = input.files[0];
        const maximo = 512 * 1024;
        if (imagen.size <= maximo) {
            const lector = new FileReader();
            lector.onload = function (e) {
                const vista = document.getElementById('blah');
                vista.src = e.target.result;
                vista.classList.remove('d-none');
                vista.height = 200;
            };
            lector.readAsDataURL(imagen);
        } else {
            alert("La imagen seleccionada es muy grande... no debe superar los 512 Kb!");
            input.value = "";
        }
    }
}

document.addEventListener('DOMContentLoaded', function () {
    // Pasa los datos del registro al modal de confirmar eliminación
    const confirmModal = document.getElementById('confirmModal');
    if (confirmModal) {
        confirmModal.addEventListener('show.bs.modal', function (event) {
            const boton = event.relatedTarget;
            document.getElementById('modalId').value = boton.getAttribute('data-bs-id');
            document.getElementById('modalDescripcion').textContent = boton.getAttribute('data-bs-descripcion');
        });
    }
    setTimeout(function () {
        document.querySelectorAll('.toast').forEach(function (t) { t.classList.remove('show'); });
    }, 4000);
});

function crearFilaTalla(nombre, existencias) {
    const fila = document.createElement('div');
    fila.className = 'input-group mb-2 fila-talla';

    const inNombre = document.createElement('input');
    inNombre.type = 'text';
    inNombre.name = 'tallaNombre';
    inNombre.className = 'form-control';
    inNombre.setAttribute('list', 'tallasSugeridas');
    inNombre.maxLength = 20;
    inNombre.placeholder = 'Talla';
    inNombre.required = true;
    inNombre.value = nombre || '';

    const inStock = document.createElement('input');
    inStock.type = 'number';
    inStock.name = 'tallaExistencias';
    inStock.className = 'form-control';
    inStock.min = 0;
    inStock.placeholder = 'Stock';
    inStock.required = true;
    inStock.value = existencias == null ? 0 : existencias;

    const quitar = document.createElement('button');
    quitar.type = 'button';
    quitar.className = 'btn btn-outline-danger js-quitar-talla';
    quitar.innerHTML = '<i class="fa-solid fa-xmark"></i>';

    fila.append(inNombre, inStock, quitar);
    return fila;
}

document.addEventListener('click', function (e) {
    const agregar = e.target.closest('.js-agregar-talla');
    if (agregar) {
        document.getElementById(agregar.dataset.target).appendChild(crearFilaTalla('', 0));
        return;
    }
    const quitar = e.target.closest('.js-quitar-talla');
    if (quitar) {
        quitar.closest('.fila-talla').remove();
    }
});

document.addEventListener('DOMContentLoaded', function () {
    // Si hay un producto nuevo, este empieza con una fila de talla vacía
    document.querySelectorAll('.editor-tallas').forEach(function (editor) {
        if (!editor.querySelector('.fila-talla')) {
            editor.appendChild(crearFilaTalla('', 0));
        }
    });

    const filtroNombre = document.getElementById('filtroNombre');
    if (filtroNombre) {
        const filtroCategoria = document.getElementById('filtroCategoria');
        const filtroStock = document.getElementById('filtroStock');
        const filas = document.querySelectorAll('tr.fila-producto');
        const sinResultados = document.getElementById('sinResultados');
        const aplicar = function () {
            const texto = filtroNombre.value.trim().toLowerCase();
            let visibles = 0;
            filas.forEach(function (fila) {
                const ok = fila.dataset.nombre.includes(texto)
                    && (!filtroCategoria.value || fila.dataset.categoria === filtroCategoria.value)
                    && (!filtroStock.value || fila.dataset.stock === filtroStock.value);
                fila.classList.toggle('d-none', !ok);
                if (ok) { visibles++; }
            });
            if (sinResultados) { sinResultados.classList.toggle('d-none', visibles > 0); }
        };
        [filtroNombre, filtroCategoria, filtroStock].forEach(function (el) {
            el.addEventListener('input', aplicar);
            el.addEventListener('change', aplicar);
        });
    }

    const cantidad = document.getElementById('cantidad');
    if (cantidad) {
        const ajustar = function (delta) {
            const max = parseInt(cantidad.max, 10) || 1;
            let valor = (parseInt(cantidad.value, 10) || 1) + delta;
            cantidad.value = Math.min(Math.max(valor, 1), max);
        };
        const menos = document.querySelector('.js-menos');
        const mas = document.querySelector('.js-mas');
        if (menos) { menos.addEventListener('click', function () { ajustar(-1); }); }
        if (mas) { mas.addEventListener('click', function () { ajustar(1); }); }
        // Al elegir una talla, el máximo pasa a ser el stock de esa talla
        document.querySelectorAll('.talla-radio').forEach(function (radio) {
            radio.addEventListener('change', function () {
                cantidad.max = radio.dataset.max;
                ajustar(0);
            });
        });
        const marcada = document.querySelector('.talla-radio:checked');
        if (marcada) { cantidad.max = marcada.dataset.max; ajustar(0); }
    }
});
