document.addEventListener('DOMContentLoaded', () => {

    // --- ELEMENTOS DEL DOM ---
    
    // Navegación
    const navClientes = document.getElementById('nav-clientes');
    const navMasiva = document.getElementById('nav-masiva');
    
    // Paneles (Vistas)
    const formClienteGroup = document.querySelector('.content .form-group');
    const clienteInfoDiv = document.getElementById('cliente-info');
    const panelMasiva = document.getElementById('panel-masiva');

    // Elementos de Clientes
    const cuitInput = document.getElementById('cuit-input');
    const searchBtn = document.getElementById('search-btn');
    const cuentasDiv = document.getElementById('cuentas-asociadas');
    const cuentaSelect = document.getElementById('cuenta-select');
    const serviciosDiv = document.getElementById('servicios-contratados');
    const generarFacturaBtn = document.getElementById('generar-factura-btn');
    
    // Modal Factura
    const modal = document.getElementById('factura-modal');
    const modalCloseBtn = document.getElementById('modal-close-btn');
    const spanClose = document.getElementsByClassName('close-btn')[0];

    // Elementos de Masiva
    const periodoInput = document.getElementById('periodo-input');
    const btnEjecutarMasiva = document.getElementById('btn-ejecutar-masiva');
    const resultadoMasivaDiv = document.getElementById('resultado-masiva');

    // Elementos de PAGO (T-30)
    const btnAbrirPago = document.getElementById('abrir-pago-btn');
    const modalPago = document.getElementById('pago-modal');
    const btnConfirmarPago = document.getElementById('btn-confirmar-pago');
    const closePagoBtn = document.getElementsByClassName('close-btn-pago')[0];
    
    const inputPagoIdFactura = document.getElementById('pago-id-factura');
    const inputPagoMonto = document.getElementById('pago-monto');
    const inputPagoMedio = document.getElementById('pago-medio');

    // --- NUEVOS ELEMENTOS ANULACIÓN (T-33) ---
    const btnAbrirAnular = document.getElementById('abrir-anular-btn');
    const modalAnular = document.getElementById('anular-modal');
    const btnConfirmarAnular = document.getElementById('btn-confirmar-anular');
    const closeAnularBtn = document.getElementsByClassName('close-btn-anular')[0];
    const inputAnularId = document.getElementById('anular-id-factura');


    // Estado
    let clienteActual = null;
    let cuentaSeleccionada = null;


    // --- 1. NAVEGACIÓN (Cambiar de pantalla) ---
    
    navClientes.addEventListener('click', () => {
        mostrarPantalla('CLIENTES');
    });

    navMasiva.addEventListener('click', () => {
        mostrarPantalla('MASIVA');
    });

    function mostrarPantalla(pantalla) {
        navClientes.classList.remove('active');
        navMasiva.classList.remove('active');

        if (pantalla === 'CLIENTES') {
            navClientes.classList.add('active');
            formClienteGroup.classList.remove('hidden');
            if (clienteActual) clienteInfoDiv.classList.remove('hidden');
            panelMasiva.classList.add('hidden');
            document.querySelector('.content h2').textContent = " Gestión de Clientes ";
        } 
        else if (pantalla === 'MASIVA') {
            navMasiva.classList.add('active');
            formClienteGroup.classList.add('hidden');
            clienteInfoDiv.classList.add('hidden');
            panelMasiva.classList.remove('hidden');
            document.querySelector('.content h2').textContent = ""; 
        }
    }


    // --- 2. LÓGICA DE CLIENTES (HU-01 a HU-06) ---
    
    searchBtn.addEventListener('click', () => {
        const cuit = cuitInput.value;
        if (!cuit) return alert('Ingrese CUIT');

        fetch(`/api/clientes/${cuit}`)
            .then(r => { if(!r.ok) throw new Error('Cliente no encontrado'); return r.json(); })
            .then(cliente => {
                clienteActual = cliente;
                document.getElementById('cliente-razon-social').textContent = cliente.razonSocial;
                document.getElementById('cliente-iva').textContent = cliente.condicionFiscal;
                
                cuentasDiv.innerHTML = '';
                cuentaSelect.innerHTML = '<option value="">Seleccione...</option>';
                serviciosDiv.innerHTML = '';
                
                // Reseteamos botones
                generarFacturaBtn.disabled = true;
                btnAbrirPago.disabled = true;
                btnAbrirAnular.disabled = true;

                if (cliente.cuentas) {
                    cliente.cuentas.forEach(c => {
                        cuentasDiv.innerHTML += `<p>Alias: ${c.alias} [${c.estado}]</p>`;
                        const opt = document.createElement('option');
                        opt.value = c.idCuenta;
                        opt.textContent = c.alias;
                        cuentaSelect.appendChild(opt);
                    });
                }
                clienteInfoDiv.classList.remove('hidden');
            })
            .catch(e => alert(e.message));
    });

    cuentaSelect.addEventListener('change', () => {
        const id = cuentaSelect.value;
        if (!id) { 
            generarFacturaBtn.disabled = true; 
            btnAbrirPago.disabled = true;
            btnAbrirAnular.disabled = true;
            return; 
        }
        
        cuentaSeleccionada = clienteActual.cuentas.find(c => c.idCuenta == id);
        serviciosDiv.innerHTML = '<h4>Servicios:</h4>';
        
        if (cuentaSeleccionada.serviciosContratados && cuentaSeleccionada.serviciosContratados.length > 0) {
            const ul = document.createElement('ul');
            cuentaSeleccionada.serviciosContratados.forEach(s => {
                const li = document.createElement('li');
                li.textContent = `${s.nombre} - $${s.precioUnitario}`;
                ul.appendChild(li);
            });
            serviciosDiv.appendChild(ul);
            
            // ACTIVAMOS LOS BOTONES DE ACCIÓN
            generarFacturaBtn.disabled = false;
            btnAbrirPago.disabled = false;
            btnAbrirAnular.disabled = false; // 

        } else {
            serviciosDiv.innerHTML += '<p>Sin servicios.</p>';
            generarFacturaBtn.disabled = true;
            btnAbrirPago.disabled = true;
            btnAbrirAnular.disabled = true;
        }
    });

    generarFacturaBtn.addEventListener('click', () => {
        fetch(`/api/facturacion/cuentas/${cuentaSeleccionada.idCuenta}/generar`, { method: 'POST' })
            .then(r => r.json())
            .then(f => {
                document.getElementById('factura-nro').textContent = f.numeroFactura;
                document.getElementById('factura-cliente').textContent = f.cliente.razonSocial;
                document.getElementById('factura-total').textContent = f.total;
                modal.classList.remove('hidden');
            });
    });

    const closeModal = () => modal.classList.add('hidden');
    spanClose.onclick = closeModal;
    modalCloseBtn.onclick = closeModal;


    // --- 3. LÓGICA DE FACTURACIÓN MASIVA (HU-07) ---
    
    btnEjecutarMasiva.addEventListener('click', () => {
        const periodo = periodoInput.value;
        if (!periodo) return alert("Ingrese un período");

        btnEjecutarMasiva.disabled = true;
        btnEjecutarMasiva.textContent = "Procesando...";
        resultadoMasivaDiv.classList.add('hidden');

        fetch(`/api/facturacion/masiva?periodo=${periodo}`, { method: 'POST' })
        .then(response => {
            if (!response.ok) throw new Error("Error en el proceso masivo");
            return response.json();
        })
        .then(proceso => {
            document.getElementById('res-fecha').textContent = proceso.fechaEjecucion;
            document.getElementById('res-periodo').textContent = proceso.periodoFacturado;
            document.getElementById('res-cantidad').textContent = proceso.cantidadFacturasGeneradas;
            document.getElementById('res-total').textContent = proceso.montoTotalFacturado;
            document.getElementById('res-obs').textContent = proceso.observaciones;

            resultadoMasivaDiv.classList.remove('hidden');
        })
        .catch(error => {
            alert("Error: " + error.message);
        })
        .finally(() => {
            btnEjecutarMasiva.disabled = false;
            btnEjecutarMasiva.textContent = "Ejecutar Proceso";
        });
    });


    // --- 4. LÓGICA DE PAGOS (HU-09 y HU-10) ---

    btnAbrirPago.addEventListener('click', () => {
        modalPago.classList.remove('hidden');
    });

    const cerrarModalPago = () => {
        modalPago.classList.add('hidden');
        inputPagoIdFactura.value = '';
        inputPagoMonto.value = '';
    };
    closePagoBtn.onclick = cerrarModalPago;

    btnConfirmarPago.addEventListener('click', () => {
        const idFactura = inputPagoIdFactura.value;
        const monto = inputPagoMonto.value;
        const medio = inputPagoMedio.value;

        if(!idFactura || !monto) return alert("Complete los datos de ID y Monto");

        const datosPago = {
            idFactura: parseInt(idFactura),
            monto: parseFloat(monto),
            medioPago: medio
        };

        btnConfirmarPago.disabled = true;
        btnConfirmarPago.textContent = "Procesando...";

        fetch('/api/pagos', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(datosPago)
        })
        .then(response => {
            if(!response.ok) return response.text().then(text => { throw new Error(text) });
            return response.json();
        })
        .then(pago => {
            alert(`¡Pago registrado exitosamente!\nID Pago: ${pago.idPago}\nMonto: $${pago.monto}`);
            cerrarModalPago();
        })
        .catch(err => alert("Error al pagar: " + err.message))
        .finally(() => {
            btnConfirmarPago.disabled = false;
            btnConfirmarPago.textContent = "Confirmar Pago";
        });
    });


    // --- 5. LÓGICA DE ANULACIÓN (HU-11) ---

    btnAbrirAnular.addEventListener('click', () => {
        modalAnular.classList.remove('hidden');
    });

    const cerrarModalAnular = () => {
        modalAnular.classList.add('hidden');
        inputAnularId.value = '';
    };
    closeAnularBtn.onclick = cerrarModalAnular;

    btnConfirmarAnular.addEventListener('click', () => {
        const id = inputAnularId.value;
        if(!id) return alert("Ingrese ID de factura");

        if(!confirm("¿Está seguro de anular la factura " + id + "? Esta acción es irreversible.")) return;

        btnConfirmarAnular.disabled = true;
        btnConfirmarAnular.textContent = "Procesando...";

        fetch(`/api/facturacion/${id}/anular`, { method: 'POST' })
        .then(r => {
            if(!r.ok) return r.text().then(t => { throw new Error(t) });
            return r.json();
        })
        .then(nc => {
            alert(`Factura ANULADA correctamente.\nSe generó la Nota de Crédito ID: ${nc.idNotaCredito}`);
            cerrarModalAnular();
        })
        .catch(e => alert("Error al anular: " + e.message))
        .finally(() => {
            btnConfirmarAnular.disabled = false;
            btnConfirmarAnular.textContent = "Confirmar Anulación";
        });
    });

});