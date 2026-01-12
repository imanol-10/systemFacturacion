package com.unam.facturacion.domain.enums;

public enum EstadoFactura {
    PENDIENTE,  // No se ha pagado nada o falta una parte
    PAGADA,     // Se pagó el total
    VENCIDA, PARCIALMENTE_PAGADA, ANULADA     // (Para la HU-11 más adelante)
}
