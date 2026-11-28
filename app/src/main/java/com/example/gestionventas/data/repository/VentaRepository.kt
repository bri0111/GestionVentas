package com.example.gestionventas.data.repository

import com.example.gestionventas.data.local.VentaDao
import com.example.gestionventas.data.local.VentaEntity
import kotlinx.coroutines.flow.Flow

class VentaRepository(private val dao: VentaDao) {

    fun obtenerTodas(): Flow<List<VentaEntity>> = dao.obtenerTodas()

    fun obtenerPorVendedor(username: String): Flow<List<VentaEntity>> = dao.obtenerPorVendedor(username)

    suspend fun obtenerVenta(id: Long): VentaEntity? = dao.obtenerPorId(id)

    suspend fun obtenerPorCodigo(codigo: String): VentaEntity? = dao.obtenerPorCodigo(codigo)

    suspend fun guardar(venta: VentaEntity): Long = dao.insertar(venta)

    suspend fun actualizar(venta: VentaEntity) = dao.actualizar(venta)

    suspend fun existeCodigo(codigo: String, idExcluir: Long = -1L): Boolean =
        dao.contarPorCodigo(codigo, idExcluir) > 0

    suspend fun cambiarEstado(id: Long, nuevoEstado: String) = dao.cambiarEstado(id, nuevoEstado)

    suspend fun eliminar(id: Long) = dao.eliminarPorId(id)
}