package com.example.api.model

import jakarta.persistence.*

@Entity
@Table(name = "ventas")
class Venta(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var tipoServicio: String = "",
    var fechaOperacion: String = "",
    var cliente: String = "",
    var monto: Double = 0.0,
    var codigoAutorizacion: String = "",
    var estado: String = "",
    var vendedorUsername: String = ""
) {
    
    constructor() : this(null, "", "", "", 0.0, "", "", "")
}