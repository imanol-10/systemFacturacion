// Espera a que toda la página HTML se cargue
document.addEventListener('DOMContentLoaded', () => {

    // --- Referencias a los elementos del HTML ---
    const cuitInput = document.getElementById('cuit-input');
    const searchBtn = document.getElementById('search-btn');
    const clienteInfoDiv = document.getElementById('cliente-info');
    const razonSocialSpan = document.getElementById('cliente-razon-social');
    const ivaSpan = document.getElementById('cliente-iva');
    const cuentasDiv = document.getElementById('cuentas-asociadas');
    const cuentaSelect = document.getElementById('cuenta-select');
    const serviciosDiv = document.getElementById('servicios-contratados');
    const generarFacturaBtn = document.getElementById('generar-factura-btn');
    
    // Referencias del Modal
    const modal = document.getElementById('factura-modal');
    const modalCloseBtn = document.getElementById('modal-close-btn');
    const spanClose = document.getElementsByClassName('close-btn')[0];

    // --- Estado de la aplicación ---
    let clienteActual = null;
    let cuentaSeleccionada = null;

    // --- 1. Lógica de Búsqueda de Cliente (HU-01) ---
    searchBtn.addEventListener('click', () => {
        const cuit = cuitInput.value;
        if (!cuit) {
            alert('Por favor, ingrese un CUIT.');
            return;
        }

        // ¡LA LLAMADA A TU API! (GET /api/clientes/{cuit})
        fetch(`/api/clientes/${cuit}`)
            .then(response => {
                if (!response.ok) {
                    throw new Error('Cliente no encontrado');
                }
                return response.json();
            })
            .then(cliente => {
                // Guardamos el cliente en memoria
                clienteActual = cliente;
                
                // Mostramos los datos en la UI
                razonSocialSpan.textContent = cliente.razonSocial;
                ivaSpan.textContent = cliente.condicionFiscal;
                
                // Limpiamos datos anteriores
                cuentasDiv.innerHTML = '';
                cuentaSelect.innerHTML = '<option value="">Seleccione una cuenta...</option>';
                serviciosDiv.innerHTML = '';
                generarFacturaBtn.disabled = true;

                // Cargamos las cuentas (HU-02)
                if (cliente.cuentas && cliente.cuentas.length > 0) {
                    cliente.cuentas.forEach(cuenta => {
                        // Mostramos el alias
                        const p = document.createElement('p');
                        p.textContent = `Alias: ${cuenta.alias} [${cuenta.estado}]`;
                        cuentasDiv.appendChild(p);

                        // Llenamos el <select>
                        const option = document.createElement('option');
                        option.value = cuenta.idCuenta; // El ID es clave
                        option.textContent = cuenta.alias;
                        cuentaSelect.appendChild(option);
                    });
                } else {
                    cuentasDiv.innerHTML = '<p>El cliente no tiene cuentas asociadas.</p>';
                }
                
                // Mostramos el bloque de información
                clienteInfoDiv.classList.remove('hidden');
            })
            .catch(error => {
                alert(error.message);
                clienteInfoDiv.classList.add('hidden');
            });
    });

    // --- 2. Lógica al Seleccionar Cuenta (HU-04) ---
    cuentaSelect.addEventListener('change', () => {
        const idCuentaSeleccionada = cuentaSelect.value;
        
        if (!idCuentaSeleccionada) {
            // Limpiamos si deselecciona
            serviciosDiv.innerHTML = '';
            generarFacturaBtn.disabled = true;
            cuentaSeleccionada = null;
            return;
        }

        // Buscamos la cuenta en el objeto clienteActual
        cuentaSeleccionada = clienteActual.cuentas.find(
            cuenta => cuenta.idCuenta == idCuentaSeleccionada
        );
        
        // Mostramos los servicios contratados (HU-04)
        serviciosDiv.innerHTML = '<h4>Servicios Contratados:</h4>';
        if (cuentaSeleccionada.serviciosContratados && cuentaSeleccionada.serviciosContratados.length > 0) {
            const ul = document.createElement('ul');
            cuentaSeleccionada.serviciosContratados.forEach(servicio => {
                const li = document.createElement('li');
                li.textContent = `${servicio.nombre} - $${servicio.precioUnitario}`;
                ul.appendChild(li);
            });
            serviciosDiv.appendChild(ul);
            
            // Activamos el botón de facturar
            generarFacturaBtn.disabled = false;
        } else {
            serviciosDiv.innerHTML += '<p>Esta cuenta no tiene servicios contratados.</p>';
            generarFacturaBtn.disabled = true;
        }
    });

    // --- 3. Lógica de Generar Factura (HU-05 y HU-06) ---
    generarFacturaBtn.addEventListener('click', () => {
        if (!cuentaSeleccionada) {
            alert("No hay una cuenta seleccionada.");
            return;
        }
        
        const idCuenta = cuentaSeleccionada.idCuenta;
        
        // ¡LA LLAMADA A TU OTRA API! (POST /api/facturacion/cuentas/{id}/generar)
        fetch(`/api/facturacion/cuentas/${idCuenta}/generar`, {
            method: 'POST' // ¡Importante!
        })
        .then(response => {
            if (!response.ok) {
                // Si la respuesta no es OK, intentamos leer el mensaje de error si el backend lo envía
                return response.text().then(text => { throw new Error(text || 'Error al generar la factura') });
            }
            return response.json();
        })
        .then(facturaGenerada => {
            // Llenamos el Modal (HU-06)
            document.getElementById('factura-nro').textContent = facturaGenerada.numeroFactura;
            document.getElementById('factura-cliente').textContent = facturaGenerada.cliente.razonSocial;
            document.getElementById('factura-total').textContent = facturaGenerada.total;
            
            // Mostramos el Modal
            modal.classList.remove('hidden');
        })
        .catch(error => {
            // Mostramos el error de negocio (ej. "La cuenta no tiene servicios")
            alert(`Error: ${error.message}`);
        });
    });
    
    // --- 4. Lógica para cerrar el Modal ---
    const closeModal = () => {
        modal.classList.add('hidden');
    };
    spanClose.onclick = closeModal;
    modalCloseBtn.onclick = closeModal;
    window.onclick = (event) => {
        if (event.target == modal) {
            closeModal();
        }
    };
});