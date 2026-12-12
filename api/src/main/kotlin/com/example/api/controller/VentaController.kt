package com.example.api.controller

import com.example.api.model.Venta
import com.example.api.repository.VentaRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/ventas")
class VentaController(private val repository: VentaRepository) {

    
    @GetMapping
    fun obtenerTodas(): List<Venta> = repository.findAll()

    
    @GetMapping("/{id}")
    fun obtenerPorId(@PathVariable id: Long): ResponseEntity<Venta> {
        return repository.findById(id)
            .map { ResponseEntity.ok(it) }
            .orElse(ResponseEntity.notFound().build())
    }

    
    @PostMapping
    fun crearVenta(@RequestBody venta: Venta): Venta {
        return repository.save(venta)
    }

    
    @PutMapping("/{id}")
    fun actualizarVenta(@PathVariable id: Long, @RequestBody ventaActualizada: Venta): ResponseEntity<Venta> {
        return repository.findById(id).map { ventaExistente ->
            // Como Venta ya no es un data class, asignamos los valores uno por uno
            ventaExistente.tipoServicio = ventaActualizada.tipoServicio
            ventaExistente.fechaOperacion = ventaActualizada.fechaOperacion
            ventaExistente.cliente = ventaActualizada.cliente
            ventaExistente.monto = ventaActualizada.monto
            ventaExistente.codigoAutorizacion = ventaActualizada.codigoAutorizacion
            ventaExistente.estado = ventaActualizada.estado
            ventaExistente.vendedorUsername = ventaActualizada.vendedorUsername

            ResponseEntity.ok(repository.save(ventaExistente))
        }.orElse(ResponseEntity.notFound().build())
    }

    
    @DeleteMapping("/{id}")
    fun eliminarVenta(@PathVariable id: Long): ResponseEntity<Void> {
        return if (repository.existsById(id)) {
            repository.deleteById(id)
            ResponseEntity.ok().build()
        } else {
            ResponseEntity.notFound().build()
        }
    }
}