package com.example.supermarket;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductoViewHolder> {

    private List<Producto> listaDeProductos;
    private SupermarketDbHelper dbHelper;

    // El adapter ahora necesita el Context para poder inicializar el DbHelper
    public ProductAdapter(Context context, List<Producto> listaDeProductos) {
        this.listaDeProductos = listaDeProductos;
        this.dbHelper = new SupermarketDbHelper(context);
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_producto, parent, false);
        return new ProductoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto producto = listaDeProductos.get(position);
        holder.bind(producto);
    }

    @Override
    public int getItemCount() {
        return listaDeProductos.size();
    }

    // Método para refrescar la lista desde MainActivity
    public void actualizarLista(List<Producto> nuevaLista) {
        this.listaDeProductos = nuevaLista;
        notifyDataSetChanged();
    }

    class ProductoViewHolder extends RecyclerView.ViewHolder {

        ImageView imagenProducto;
        TextView nombreProducto, precioUnidad, precioTotal, cantidadProducto;
        Button botonMas, botonMenos;

        public ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            imagenProducto = itemView.findViewById(R.id.imagen_producto);
            nombreProducto = itemView.findViewById(R.id.nombre_producto);
            precioUnidad = itemView.findViewById(R.id.precio_unidad);
            precioTotal = itemView.findViewById(R.id.precio_total);
            cantidadProducto = itemView.findViewById(R.id.cantidad_producto);
            botonMas = itemView.findViewById(R.id.boton_mas);
            botonMenos = itemView.findViewById(R.id.boton_menos);
        }

        void bind(final Producto producto) {
            imagenProducto.setImageBitmap(producto.getImagen());
            nombreProducto.setText(producto.getNombre());
            actualizarVistas(producto);

            botonMas.setOnClickListener(v -> {
                producto.setCantidad(producto.getCantidad() + 1);
                actualizarVistas(producto);
                actualizarCantidadEnDb(producto);
            });

            botonMenos.setOnClickListener(v -> {
                if (producto.getCantidad() > 0) { // Solo actualizamos si es mayor que 0
                    producto.setCantidad(producto.getCantidad() - 1);
                    actualizarVistas(producto);
                    actualizarCantidadEnDb(producto);
                }
            });
        }

        private void actualizarVistas(Producto producto) {
            cantidadProducto.setText(String.valueOf(producto.getCantidad()));
            precioUnidad.setText(String.format(Locale.getDefault(), "Precio/ud: %.2f€", producto.getPrecioUnidad()));
            precioTotal.setText(String.format(Locale.getDefault(), "Total: %.2f€", producto.getPrecioTotal()));
        }

        private void actualizarCantidadEnDb(Producto producto) {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(ProductContract.ProductEntry.COLUMN_NAME_CANTIDAD, producto.getCantidad());

            String selection = ProductContract.ProductEntry._ID + " = ?";
            String[] selectionArgs = { String.valueOf(producto.getId()) };

            db.update(ProductContract.ProductEntry.TABLE_NAME, values, selection, selectionArgs);
        }
    }
}
