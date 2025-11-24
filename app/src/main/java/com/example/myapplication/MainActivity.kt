package com.example.myapplication

import android.app.AlertDialog
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText


/**
 * Esta aplicación muestra una lista de productos, permite agregar nuevos productos,
 * filtrar por estado, nombre,  y texto.
 *
 * Las carecteristicas principales
 *  - Lista de productos con RecyclerView
 *  - Filtros por estados
 *  - Busqueda en tiempo real
 *  - Agregar nuevos productos
 *  - Persistencia de datos local
 *
 * @author Diego Sánchez
 * @version 1.0
 * @since 2025
 */
class MainActivity : AppCompatActivity() {
    private lateinit var listaProductos: MutableList<Producto> //Productos cargados desde el almacenamiento local
    private lateinit var listaProductosFiltrados: MutableList<Producto>
    private lateinit var adapter: ProductoAdapter //Adaptador para el recyclerview
    private lateinit var recyclerView: RecyclerView //Muestra la lista de productos
    private lateinit var fabAgregar: FloatingActionButton //Boton de agregar productos
    private lateinit var productoManager: ProductoManager //gestor de productos responsable de la persistencia de datos
    private lateinit var etBuscar: TextInputEditText // Campo de texto para la busqueda
    private lateinit var btnTodos: MaterialButton //Muestra todos los productos
    private lateinit var btnPendientes: MaterialButton // el boton para filtrar productos pendientes
    private lateinit var btnComprados: MaterialButton // el boton para filtrar productos pendientes

    private var filtroEstado: String = "TODOS" //deja el filtro activo en todos
    private var textoBusqueda: String = ""

    /**
     * Método llamado cuando la actividad es creada por primera vez.
     *
     * Responsabilidades:
     * - Inflar el layout de la actividad
     * - Inicializar el gestor de productos
     * - Configurar todas las vistas y listeners
     * - Cargar datos iniciales
     *
     * @param savedInstanceState Estado previo de la actividad si existe
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        productoManager = ProductoManager(this)

        initViews() //Asignar vistas y variables
        cargarProductos() //cargar productos desde almacenamiento
        setupRecyclerView() // Configura el recyclerView y adaptador
        setupClickListeners() // edita los clicks
        setupFiltros() // configura sistema de libros
    }

    /**
     * Inicializa y asigna todas las vistas del layout a las variables correspondientes.
     *
     * Este método utiliza findViewById para conectar los elementos de XML con las variables Kotlin.
     */
    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerView)
        fabAgregar = findViewById(R.id.fabAgregar)

        // Inicializar views de filtros
        etBuscar = findViewById(R.id.etBuscar)
        btnTodos = findViewById(R.id.btnTodos)
        btnPendientes = findViewById(R.id.btnPendientes)
        btnComprados = findViewById(R.id.btnComprados)
    }

    /**
     * Carga los productos desde el almacenamiento local
     */
    private fun cargarProductos() {
        listaProductos = productoManager.cargarProductos()
        listaProductosFiltrados = ArrayList(listaProductos)
        if (listaProductos.isEmpty()) {
            agregarProductosEjemplo()//Esto se hace para tener algunos ejemplos hardcodeados
        }
    }

    /**
     * Configura el RecyclerView con su adaptador y layout manager.
     *
     * Incluye un click listener para cada item que navega a la actividad de detalle.
     */
    private fun setupRecyclerView() {
        adapter = ProductoAdapter(listaProductosFiltrados) { producto ->
            val posicion = listaProductos.indexOfFirst { it.id == producto.id }
            val intent = Intent(this, DetalleProductoActivity::class.java).apply {
                putExtra("producto", producto)
                putExtra("posicion", posicion)
            }
            startActivityForResult(intent, REQUEST_CODE_DETALLE)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun setupClickListeners() {
        fabAgregar.setOnClickListener {
            mostrarDialogoAgregarProducto()
        }
    }

    /**
     * Configura el sistema completo de filtros incluyendo:
     * - Búsqueda por texto en tiempo real
     * - Filtros por estado mediante botones
     */
    private fun setupFiltros() {
        // Configurar buscador por texto
        etBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                textoBusqueda = s.toString().trim()
                aplicarFiltros()
            }
        })

        // Configurar botones de filtro por estado
        btnTodos.setOnClickListener {
            cambiarFiltroEstado("TODOS")
        }

        btnPendientes.setOnClickListener {
            cambiarFiltroEstado("PENDIENTES")
        }

        btnComprados.setOnClickListener {
            cambiarFiltroEstado("COMPRADOS")
        }

        // Establecer estado inicial
        cambiarFiltroEstado("TODOS")
    }

    private fun cambiarFiltroEstado(nuevoFiltro: String) {
        filtroEstado = nuevoFiltro

        // Resetear estilos de todos los botones
        resetearEstilosBotones()

        // Aplicar estilo al botón activo
        when (filtroEstado) {
            "TODOS" -> {
                btnTodos.setBackgroundColor(ContextCompat.getColor(this, R.color.black))
                btnTodos.setTextColor(ContextCompat.getColor(this, android.R.color.white))
            }
            "PENDIENTES" -> {
                btnPendientes.setBackgroundColor(ContextCompat.getColor(this, R.color.black))
                btnPendientes.setTextColor(ContextCompat.getColor(this, android.R.color.white))
            }
            "COMPRADOS" -> {
                btnComprados.setBackgroundColor(ContextCompat.getColor(this, R.color.black))
                btnComprados.setTextColor(ContextCompat.getColor(this, android.R.color.white))
            }
        }

        aplicarFiltros()
    }

    private fun resetearEstilosBotones() {
        val colorFondo = ContextCompat.getColor(this, android.R.color.transparent)
        val colorTexto = ContextCompat.getColor(this, android.R.color.black)

        btnTodos.setBackgroundColor(colorFondo)
        btnTodos.setTextColor(colorTexto)

        btnPendientes.setBackgroundColor(colorFondo)
        btnPendientes.setTextColor(colorTexto)

        btnComprados.setBackgroundColor(colorFondo)
        btnComprados.setTextColor(colorTexto)
    }

    /**
     * Aplica todos los filtros activos (texto y estado) a la lista de productos.
     *
     * Filtra la lista completa según:
     * - Texto de búsqueda (código, nombre o pedido por)
     * - Estado del producto (comprado/pendiente)
     *
     * Actualiza el adaptador con los resultados filtrados.
     */
    private fun aplicarFiltros() {
        listaProductosFiltrados.clear()

        for (producto in listaProductos) {
            val coincideTexto = textoBusqueda.isEmpty() ||
                    producto.codigo.contains(textoBusqueda, true) ||
                    producto.nombre.contains(textoBusqueda, true) ||
                    producto.pedidoPor.contains(textoBusqueda, true)

            val coincideEstado = when (filtroEstado) {
                "TODOS" -> true //todos los productos
                "PENDIENTES" -> !producto.comprado //productos no comprados
                "COMPRADOS" -> producto.comprado // productos comprados
                else -> true
            }

            if (coincideTexto && coincideEstado) {
                listaProductosFiltrados.add(producto)
            }
        }

        adapter.notifyDataSetChanged()

        // Mostrar mensaje si no hay resultados
        if (listaProductosFiltrados.isEmpty()) {
            Toast.makeText(this, "No se encontraron productos", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Muestra un diálogo para agregar un nuevo producto.
     *
     * El diálogo incluye campos para:
     * - Código del producto
     * - Nombre del producto
     * - Pedido por (nombre de la persona)
     * - URL de imagen (opcional)
     */
    private fun mostrarDialogoAgregarProducto() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_agregar_producto, null)
        val etCodigo = dialogView.findViewById<EditText>(R.id.etCodigo)
        val etNombre = dialogView.findViewById<EditText>(R.id.etNombre)
        val etPedidoPor = dialogView.findViewById<EditText>(R.id.etPedidoPor)
        val etImagenUrl = dialogView.findViewById<EditText>(R.id.etImagenUrl)
        val btnAgregar = dialogView.findViewById<Button>(R.id.btnAgregar)

        val builder = AlertDialog.Builder(this)
            .setView(dialogView)
            .setTitle("Agregar Nuevo Producto")

        val dialog = builder.show()

        btnAgregar.setOnClickListener {
            val codigo = etCodigo.text.toString().trim()
            val nombre = etNombre.text.toString().trim()
            val pedidoPor = etPedidoPor.text.toString().trim()
            var imagenUrl = etImagenUrl.text.toString().trim()

            if (validarDatos(codigo, nombre, pedidoPor)) {
                if (imagenUrl.isBlank()) {
                    imagenUrl = "https://via.placeholder.com/150?text=Producto"
                }

                val nuevoProducto = Producto(
                    id = productoManager.obtenerUltimoId(),
                    codigo = codigo,
                    nombre = nombre,
                    pedidoPor = pedidoPor,
                    imagenUrl = imagenUrl
                )
                listaProductos.add(nuevoProducto)
                productoManager.guardarProductos(listaProductos)

                // Aplicar filtros actuales al nuevo producto
                aplicarFiltros()

                dialog.dismiss()
                Toast.makeText(this, "Producto agregado", Toast.LENGTH_SHORT).show()
            } else {
                if (codigo.isBlank()) etCodigo.error = "Este campo es obligatorio"
                if (nombre.isBlank()) etNombre.error = "Este campo es obligatorio"
                if (pedidoPor.isBlank()) etPedidoPor.error = "Este campo es obligatorio"
            }
        }
    }

    /**
     * Maneja el resultado de actividades hijas.
     *
     * Recibe productos actualizados desde DetalleProductoActivity
     * y actualiza la lista principal.
     *
     * @param requestCode Código de solicitud para identificar la actividad
     * @param resultCode Código de resultado (éxito/fracaso)
     * @param data Intent con datos devueltos
     */
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_DETALLE && resultCode == RESULT_OK) {
            // Actualizar la lista cuando regresamos de DetalleProductoActivity
            val productoActualizado = data?.getParcelableExtra<Producto>("productoActualizado")
            val posicion = data?.getIntExtra("posicion", -1) ?: -1

            if (productoActualizado != null && posicion != -1) {
                listaProductos[posicion] = productoActualizado
                productoManager.guardarProductos(listaProductos)

                // Re-aplicar filtros por si el cambio de estado afecta al filtro actual
                aplicarFiltros()
            }
        }
    }

    /**
     * Valida que los datos obligatorios para un producto estén presentes.
     *
     * @param codigo Código del producto
     * @param nombre Nombre del producto
     * @param pedidoPor Nombre de quien pidió el producto
     * @return true si todos los campos son válidos, false en caso contrario
     */
    private fun validarDatos(codigo: String, nombre: String, pedidoPor: String): Boolean {
        return codigo.isNotBlank() && nombre.isNotBlank() && pedidoPor.isNotBlank()
    }

    /**
     * Esto son los ejemplos
     */
    private fun agregarProductosEjemplo() {
        val productosEjemplo = listOf(
            Producto(
                id = 0,
                codigo = "PROD001",
                nombre = "Laptop Gaming",
                pedidoPor = "Carlos Rodríguez",
                imagenUrl = "https://s1.significados.com/foto/url6-og.jpg?class=ogImageRectangle"
            ),
            Producto(
                id = 1,
                codigo = "PROD002",
                nombre = "Mouse Inalámbrico",
                pedidoPor = "Ana García",
                imagenUrl = "https://via.placeholder.com/150/00FF00/FFFFFF?text=Mouse"
            ),
            Producto(
                id = 2,
                codigo = "PROD003",
                nombre = "Teclado Mecánico",
                pedidoPor = "Miguel López",
                imagenUrl = "https://via.placeholder.com/150/0000FF/FFFFFF?text=Teclado",
                comprado = false // Cambiado a true para probar filtros
            )
        )

        listaProductos.addAll(productosEjemplo)
        productoManager.guardarProductos(listaProductos)
        aplicarFiltros()
    }

    companion object {
        private const val REQUEST_CODE_DETALLE = 1
    }
}