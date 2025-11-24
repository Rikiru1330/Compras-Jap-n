package com.example.myapplication

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Gestor de persistencia para la entidad Producto.
 *
 * Esta clase se encarga de todas las operaciones de almacenamiento y recuperación
 * de productos utilizando SharedPreferences como mecanismo de persistencia local
 * y Gson para la serialización/deserialización JSON.
 *
 * Implementa un patrón Repository simplificado para abstraer las operaciones
 * de almacenamiento del resto de la aplicación.
 *
 * @param context Contexto de la aplicación para acceder a SharedPreferences
 *
 * @author Diego Sánchez
 * @version 1.0
 * @since 2025
 */
class ProductoManager(private val context: Context) {
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences("productos_app", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val keyProductos = "lista_productos"

    /**
     * Guarda la lista completa de productos en el almacenamiento persistente.
     *
     * Este método serializa la lista de productos a formato JSON y la almacena
     * en SharedPreferences. Utiliza apply() para una escritura asíncrona y no
     * bloqueante.
     *
     * @param productos Lista de productos a serializar y guardar
     *
     * Ejemplo de uso:
     * ```kotlin
     * productoManager.guardarProductos(listaProductos)
     * ```
     *
     * @see SharedPreferences.Editor.apply
     * @see Gson.toJson
     */
    fun guardarProductos(productos: List<Producto>) {
        val json = gson.toJson(productos)
        sharedPreferences.edit().putString(keyProductos, json).apply()
    }

    /**
     * Carga y deserializa la lista de productos desde el almacenamiento persistente.
     *
     * Este método recupera el JSON almacenado, lo deserializa a una lista de
     * objetos Producto y maneja los casos donde no existan datos previos.
     *
     * @return MutableList<Producto> Lista de productos recuperada, o lista vacía si no hay datos
     *
     * @throws com.google.gson.JsonSyntaxException Si el JSON almacenado está corrupto o es inválido
     * @see Gson.fromJson
     * @see TypeToken
     */
    fun cargarProductos(): MutableList<Producto> {
        val json = sharedPreferences.getString(keyProductos, null)
        return if (json != null) {
            val type = object : TypeToken<MutableList<Producto>>() {}.type
            gson.fromJson(json, type) ?: mutableListOf()
        } else {
            mutableListOf()
        }
    }

    /**
     * Genera un nuevo ID único para un producto basado en los IDs existentes.
     *
     * Calcula el siguiente ID disponible encontrando el ID máximo actual
     * y sumándole 1. Si no hay productos, comienza desde 0.
     *
     * @return Int Nuevo ID único para un producto
     *
     * @throws NoSuchElementException Si la lista está vacía (manejado internamente)
     * @see MutableList.maxOf
     */
    fun obtenerUltimoId(): Int {
        val productos = cargarProductos()
        return if (productos.isNotEmpty()) productos.maxOf { it.id } + 1 else 0
    }
}