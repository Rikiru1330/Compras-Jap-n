package com.example.myapplication

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.example.myapplication.Producto
import com.example.myapplication.R

/**
 * Actividad para mostrar y gestionar los detalles de un producto específico.
 *
 * Esta actividad permite:
 * - Visualizar información detallada del producto (imagen, código, nombre, solicitante, estado)
 * - Cambiar el estado del producto de PENDIENTE a COMPRADO
 * - Retornar el producto actualizado a la actividad principal
 * - Manejar adecuadamente el ciclo de vida y la comunicación entre actividades
 *
 * Implementa un patrón de master-detail donde esta actividad representa la vista de detalle
 * y se comunica con MainActivity mediante el sistema de resultados de actividad.
 *
 * @author Diego Sánchez
 * @version 1.0
 * @since 2025
 */

class DetalleProductoActivity : AppCompatActivity(){
    private lateinit var ivDetalle: ImageView
    private lateinit var tvCodigoDetalle: TextView
    private lateinit var tvNombreDetalle: TextView
    private lateinit var tvPedidoPorDetalle: TextView
    private lateinit var tvEstadoDetalle: TextView
    private lateinit var btnToken: Button

    private var producto: Producto? = null
    private var posicion: Int = -1

    /**
     * Método llamado cuando la actividad es creada por primera vez.
     *
     * Responsabilidades:
     * - Inflar el layout de la actividad
     * - Inicializar vistas y obtener datos del intent
     * - Configurar la interfaz con los datos del producto
     * - Establecer listeners para interacciones del usuario
     *
     * @param savedInstanceState Estado previo de la actividad si existe
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_producto)

        initViews()
        obtenerProducto()
        mostrarDetalles()
        setupClickListeners()
    }

    private fun initViews() {
        ivDetalle = findViewById(R.id.ivDetalle)
        tvCodigoDetalle = findViewById(R.id.tvCodigoDetalle)
        tvNombreDetalle = findViewById(R.id.tvNombreDetalle)
        tvPedidoPorDetalle = findViewById(R.id.tvPedidoPorDetalle)
        tvEstadoDetalle = findViewById(R.id.tvEstadoDetalle)
        btnToken = findViewById(R.id.btnToken)
    }

    private fun obtenerProducto() {
        producto = intent.getParcelableExtra("producto")
        posicion = intent.getIntExtra("posicion", -1)
    }

    private fun mostrarDetalles() {
        producto?.let { producto ->
            Glide.with(this)
                .load(producto.imagenUrl)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(ivDetalle)

            tvCodigoDetalle.text = "Código: ${producto.codigo}"
            tvNombreDetalle.text = "Nombre: ${producto.nombre}"
            tvPedidoPorDetalle.text = "Pedido por: ${producto.pedidoPor}"

            actualizarEstado(producto.comprado)
        }
    }

    private fun setupClickListeners() {
        btnToken.setOnClickListener {
            producto?.let { producto ->
                if (!producto.comprado) {
                    producto.comprado = true
                    actualizarEstado(true)

                    // Devolver el producto actualizado a MainActivity
                    val resultIntent = Intent().apply {
                        putExtra("productoActualizado", producto)
                        putExtra("posicion", posicion)
                    }
                    setResult(Activity.RESULT_OK, resultIntent)

                    Toast.makeText(this, "Producto marcado como COMPRADO", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun actualizarEstado(comprado: Boolean) {
        if (comprado) {
            tvEstadoDetalle.text = "Estado: COMPRADO"
            tvEstadoDetalle.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark))
            btnToken.isEnabled = false
            btnToken.text = "YA COMPRADO"
            btnToken.setBackgroundColor(ContextCompat.getColor(this, android.R.color.darker_gray))
        } else {
            tvEstadoDetalle.text = "Estado: PENDIENTE"
            tvEstadoDetalle.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark))
            btnToken.isEnabled = true
            btnToken.text = "MARCAR COMO COMPRADO"
            btnToken.setBackgroundColor(ContextCompat.getColor(this, R.color.black))
        }
    }

    override fun onBackPressed() {
        // Devolver el producto (por si hubo cambios)
        producto?.let {
            val resultIntent = Intent().apply {
                putExtra("productoActualizado", it)
                putExtra("posicion", posicion)
            }
            setResult(Activity.RESULT_OK, resultIntent)
        }
        super.onBackPressed()
    }
}