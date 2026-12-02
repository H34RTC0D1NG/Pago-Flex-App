package com.movil.pagoflex.ui.theme

import androidx.compose.ui.graphics.Color

/** Color de UN botón. Cada botón de la app tiene su propia instancia, independiente de las demás. */
class ColorBoton(val valor: Color)

/**
 * Un ColorBoton por cada botón de la app. Todos parten con el mismo color (0xFF5B3FD9),
 * pero cada uno es un objeto distinto: para cambiar solo un botón, edita únicamente su línea.
 * Ejemplo:
 *     val inicioPagarAhora = ColorBoton(Color(0xFFFF6B4A))
 */
object ColoresBotones {
    val ingresoIngresar = ColorBoton(Color(0xFF5B3FD9))
    val ingresoCuentaCliente = ColorBoton(Color(0xFF5B3FD9))
    val ingresoCuentaAdmin = ColorBoton(Color(0xFF5B3FD9))
    val ingresoCrearCuenta = ColorBoton(Color(0xFF5B3FD9))
    val registroCrearCuenta = ColorBoton(Color(0xFF5B3FD9))
    val inicioPagarAhora = ColorBoton(Color(0xFF5B3FD9))
    val inicioCompromisos = ColorBoton(Color(0xFF5B3FD9))
    val inicioHistorial = ColorBoton(Color(0xFF5B3FD9))
    val inicioIndicadores = ColorBoton(Color(0xFF5B3FD9))
    val inicioRecomendar = ColorBoton(Color(0xFF5B3FD9))
    val inicioPerfil = ColorBoton(Color(0xFF5B3FD9))
    val inicioAjustes = ColorBoton(Color(0xFF5B3FD9))
    val inicioCerrarSesion = ColorBoton(Color(0xFF5B3FD9))
    val detallePagar = ColorBoton(Color(0xFF5B3FD9))
    val detalleReportar = ColorBoton(Color(0xFF5B3FD9))
    val detalleVerComprobante = ColorBoton(Color(0xFF5B3FD9))
    val pagoConfirmar = ColorBoton(Color(0xFF5B3FD9))
    val comprobanteVerLogros = ColorBoton(Color(0xFF5B3FD9))
    val comprobanteCompartir = ColorBoton(Color(0xFF5B3FD9))
    val comprobanteVolverInicio = ColorBoton(Color(0xFF5B3FD9))
    val reporteEnviar = ColorBoton(Color(0xFF5B3FD9))
    val indicadoresActualizar = ColorBoton(Color(0xFF5B3FD9))
    val referidosCompartirCodigo = ColorBoton(Color(0xFF5B3FD9))
    val referidosEnviar = ColorBoton(Color(0xFF5B3FD9))
    val perfilEditar = ColorBoton(Color(0xFF5B3FD9))
    val perfilCerrarSesion = ColorBoton(Color(0xFF5B3FD9))
    val editarPerfilGuardar = ColorBoton(Color(0xFF5B3FD9))
    val adminPersonas = ColorBoton(Color(0xFF5B3FD9))
    val adminCobros = ColorBoton(Color(0xFF5B3FD9))
    val adminReportes = ColorBoton(Color(0xFF5B3FD9))
    val adminIndicadores = ColorBoton(Color(0xFF5B3FD9))
    val adminActualizarDatos = ColorBoton(Color(0xFF5B3FD9))
    val adminCerrarSesion = ColorBoton(Color(0xFF5B3FD9))
    val adminAgregarPersona = ColorBoton(Color(0xFF5B3FD9))
    val adminGuardarPersona = ColorBoton(Color(0xFF5B3FD9))
    val adminNuevoCobro = ColorBoton(Color(0xFF5B3FD9))
    val adminGuardarCobro = ColorBoton(Color(0xFF5B3FD9))
}
