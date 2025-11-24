package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

/**
 * Adaptador para RecyclerView que gestiona la visualización de una lista de productos.
 *
 * Este adaptador se encarga de:
 * - Crear y gestionar las vistas de cada item de producto
 * - Enlazar datos de productos con las vistas correspondientes
 * - Manejar eventos de clic en los items
 * - Cargar y mostrar imágenes de productos usando Glide
 * - Mostrar el estado del producto (COMPRADO/PENDIENTE) con colores diferenciados
 *
 * @param productos Lista mutable de productos a mostrar
 * @param onItemClick Lambda function que se ejecuta al hacer clic en un producto
 *
 * @author Diego Sanchez
 * @version 1.2
 * @since 2025
 */
class ProductoAdapter(
    private val productos: MutableList<Producto>,
    private val onItemClick: (Producto) -> Unit
) : RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder>() {

    /**
     * Crea nuevas instancias de ViewHolder cuando el RecyclerView las necesita.
     *
     * Este método infla el layout del item de producto y crea un nuevo ViewHolder.
     * Es llamado por el RecyclerView cuando necesita un nuevo ViewHolder para representar un item.
     *
     * @param parent El ViewGroup padre en el que se añadirá la nueva vista
     * @param viewType El tipo de vista, útil cuando hay múltiples tipos de items
     * @return Nueva instancia de ProductoViewHolder
     */

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_producto, parent, false)
        return ProductoViewHolder(view)
    }

    /**
     * Enlaza los datos de un producto específico con las vistas del ViewHolder.
     *
     * Este método es llamado por el RecyclerView para mostrar los datos en una posición específica.
     * Actualiza el contenido del ViewHolder para reflejar el producto en la posición dada.
     *
     * @param holder El ViewHolder que debe ser actualizado
     * @param position La posición del item en la lista de datos
     */
    override fun onBindViewHolder(holder: ProductoViewHolder, position: Int) {
        holder.bind(productos[position])
    }

    override fun getItemCount(): Int = productos.size

    inner class ProductoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivProducto: ImageView = itemView.findViewById(R.id.ivProducto)
        private val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        private val tvCodigo: TextView = itemView.findViewById(R.id.tvCodigo)
        private val tvPedidoPor: TextView = itemView.findViewById(R.id.tvPedidoPor)
        private val tvEstado: TextView = itemView.findViewById(R.id.tvEstado)

        /**
         * Enlaza los datos de un producto con las vistas del ViewHolder.
         *
         * Este método actualiza todas las vistas del item con la información del producto,
         * incluyendo texto, estado y imagen.
         *
         * @param producto El producto cuyos datos se mostrarán en el item
         */
        fun bind(producto: Producto) {
            tvNombre.text = producto.nombre
            tvCodigo.text = "Código: ${producto.codigo}"
            tvPedidoPor.text = "Pedido por: ${producto.pedidoPor}"

            if (producto.comprado) {
                tvEstado.text = "COMPRADO"
                tvEstado.setTextColor(ContextCompat.getColor(itemView.context, android.R.color.holo_green_dark))
            } else {
                tvEstado.text = "PENDIENTE"
                tvEstado.setTextColor(ContextCompat.getColor(itemView.context, android.R.color.holo_red_dark))
            }

            // Cargar imagen con Glide
            Glide.with(itemView.context)
                .load(producto.imagenUrl)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(ivProducto)

            itemView.setOnClickListener {
                onItemClick(producto)
            }
        }
    }
}