package com.example.supermarket;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private CartAdapter adapter;
    private List<Producto> listaDeProductosDelCarrito;
    private SupermarketDbHelper dbHelper;
    private TextView textoCarritoVacio;
    private MaterialCardView summaryCard;
    private TextView totalArticlesText, totalPriceText;
    private Button buyButton;

    private static final int TAMANO_IMAGEN = 108;
    private static final int BORDE_INICIAL = 27;
    private static final int ESPACIO_ENTRE_IMAGENES = 6;
    private static final int TAMANO_CELDA = TAMANO_IMAGEN + ESPACIO_ENTRE_IMAGENES;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        dbHelper = new SupermarketDbHelper(this);
        recyclerView = findViewById(R.id.recycler_view_carrito);
        textoCarritoVacio = findViewById(R.id.texto_carrito_vacio);
        summaryCard = findViewById(R.id.summary_card);
        totalArticlesText = findViewById(R.id.total_articles_text);
        totalPriceText = findViewById(R.id.total_price_text);
        buyButton = findViewById(R.id.buy_button);

        cargarProductosDelCarrito();

        if (listaDeProductosDelCarrito.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            summaryCard.setVisibility(View.GONE);
            textoCarritoVacio.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            summaryCard.setVisibility(View.VISIBLE);
            textoCarritoVacio.setVisibility(View.GONE);

            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            adapter = new CartAdapter(listaDeProductosDelCarrito);
            recyclerView.setAdapter(adapter);

            actualizarResumenCompra();
        }

        buyButton.setOnClickListener(v -> {
            Toast.makeText(this, "¡Gracias por tu compra!", Toast.LENGTH_SHORT).show();
        });

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.menu_cart);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.menu_products) {
                finish();
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                return true;
            }
            return false;
        });
    }

    private void actualizarResumenCompra() {
        int totalArticulos = 0;
        double precioTotal = 0.0;

        for (Producto p : listaDeProductosDelCarrito) {
            totalArticulos += p.getCantidad();
            precioTotal += p.getPrecioTotal();
        }

        totalArticlesText.setText(String.format(Locale.getDefault(), "Total de artículos: %d", totalArticulos));
        totalPriceText.setText(String.format(Locale.getDefault(), "Precio total: %.2f€", precioTotal));
    }

    private void cargarProductosDelCarrito() {
        listaDeProductosDelCarrito = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String selection = ProductContract.ProductEntry.COLUMN_NAME_CANTIDAD + " > ?";
        String[] selectionArgs = { "0" };

        Cursor cursor = db.query(
            ProductContract.ProductEntry.TABLE_NAME, null, selection, selectionArgs, null, null, null
        );

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        Bitmap spritesheet = BitmapFactory.decodeResource(getResources(), R.drawable.comidabitmap, options);

        while (cursor.moveToNext()) {
            long id = cursor.getLong(cursor.getColumnIndexOrThrow(ProductContract.ProductEntry._ID));
            String nombre = cursor.getString(cursor.getColumnIndexOrThrow(ProductContract.ProductEntry.COLUMN_NAME_NOMBRE));
            double precio = cursor.getDouble(cursor.getColumnIndexOrThrow(ProductContract.ProductEntry.COLUMN_NAME_PRECIO));
            int coordX = cursor.getInt(cursor.getColumnIndexOrThrow(ProductContract.ProductEntry.COLUMN_NAME_COORD_X));
            int coordY = cursor.getInt(cursor.getColumnIndexOrThrow(ProductContract.ProductEntry.COLUMN_NAME_COORD_Y));
            int cantidad = cursor.getInt(cursor.getColumnIndexOrThrow(ProductContract.ProductEntry.COLUMN_NAME_CANTIDAD));

            int pixelX = BORDE_INICIAL + (coordX * TAMANO_CELDA);
            int pixelY = BORDE_INICIAL + (coordY * TAMANO_CELDA);

            Bitmap productoBitmap = Bitmap.createBitmap(spritesheet, pixelX, pixelY, TAMANO_IMAGEN, TAMANO_IMAGEN);

            listaDeProductosDelCarrito.add(new Producto(id, nombre, productoBitmap, precio, cantidad));
        }
        cursor.close();
        spritesheet.recycle();
    }
}
