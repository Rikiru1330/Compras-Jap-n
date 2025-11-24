package com.example.myapplication

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

/**
 * Clase de datos que representa un producto en el sistema de gestión.
 *
 * Esta clase modela la entidad principal de la aplicación, conteniendo toda la información
 * necesaria para identificar, describir y trackear el estado de un producto.
 *
 * Implementa la interfaz Parcelable para permitir la serialización y paso entre actividades
 * mediante Intents, y utiliza la anotación @Parcelize para generar automáticamente
 * el código de serialización.
 *
 * @property id Identificador único del producto (clave primaria)
 * @property codigo Código identificador del producto para uso empresarial
 * @property nombre Nombre descriptivo del producto
 * @property pedidoPor Persona que realizó el pedido del producto
 * @property imagenUrl URL de la imagen representativa del producto
 * @property comprado Estado de compra del producto (true = comprado, false = pendiente)
 *
 * @author Diego Sánchez
 * @version 1.0
 * @since 2025
 */
@Parcelize
data class Producto(
    val id: Int,
    val codigo: String,
    val nombre: String,
    val pedidoPor: String,
    val imagenUrl: String,
    var comprado: Boolean = false
) : Parcelable {

    /**
     * Constructor secundario sin parámetros requerido para la deserialización con Gson.
     *
     * Gson y otras librerías de serialización JSON requieren un constructor sin argumentos
     * para crear instancias de la clase durante el proceso de deserialización.
     *
     * Inicializa todos los campos con valores por defecto:
     * - id: 0 (valor temporal, debe ser reemplazado)
     * - codigo: String vacía
     * - nombre: String vacía
     * - pedidoPor: String vacía
     * - imagenUrl: String vacía
     * - comprado: false
     */
    // Constructor sin parámetros para Gson
    constructor() : this(0, "", "", "", "", false)
}