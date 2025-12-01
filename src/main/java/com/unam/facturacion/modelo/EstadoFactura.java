package com.unam.facturacion.modelo;

public enum EstadoFactura {
    PENDIENTE,  // No se ha pagado nada o falta una parte
    PAGADA,     // Se pagó el total
    ANULADA     // (Para la HU-11 más adelante)
}
