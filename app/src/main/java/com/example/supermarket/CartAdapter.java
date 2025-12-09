package com.example.supermarket;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private List<Producto> listaDeProductos;

    public CartAdapter(List<Producto> listaDeProductos) {
        this.listaDeProductos = listaDeProductos;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_carrito, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        Producto producto = listaDeProductos.get(position);
        holder.bind(producto);
    }

    @Override
    public int getItemCount() {
        return listaDeProductos.size();
    }

    class CartViewHolder extends RecyclerView.ViewHolder {

        ImageView imagenProducto;
        TextView nombreProducto, cantidadProducto, precioTotal;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            imagenProducto = itemView.findViewById(R.id.imagen_producto_carrito);
            nombreProducto = itemView.findViewById(R.id.nombre_producto_carrito);
            cantidadProducto = itemView.findViewById(R.id.cantidad_producto_carrito);
            precioTotal = itemView.findViewById(R.id.precio_total_carrito);
        }

        void bind(final Producto producto) {
            imagenProducto.setImageBitmap(producto.getImagen());
            nombreProducto.setText(producto.getNombre());
            cantidadProducto.setText(String.format(Locale.getDefault(), "Cantidad: %d", producto.getCantidad()));
            precioTotal.setText(String.format(Locale.getDefault(), "Total: %.2f€", producto.getPrecioTotal()));
        }
    }
}
