package com.example.supermarket;

import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private List<Producto> listaDeProductos;
    private SupermarketDbHelper dbHelper;

    private static final int TAMANO_IMAGEN = 108;
    private static final int BORDE_INICIAL = 27;
    private static final int ESPACIO_ENTRE_IMAGENES = 6;
    private static final int TAMANO_CELDA = TAMANO_IMAGEN + ESPACIO_ENTRE_IMAGENES;

    private static final String BASE_URL = "http://10.0.2.2/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new SupermarketDbHelper(this);
        recyclerView = findViewById(R.id.recycler_view_productos);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        listaDeProductos = new ArrayList<>();
        adapter = new ProductAdapter(this, listaDeProductos);
        recyclerView.setAdapter(adapter);

        cargarProductosDesdeDb();

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.menu_products);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.menu_products) {
                return true;
            } else if (itemId == R.id.menu_cart) {
                abrirCarritoSiEsPosible();
                return true;
            }
            return false;
        });
    }

    private void abrirCarritoSiEsPosible() {
        if (hayProductosSeleccionados()) {
            Intent intent = new Intent(this, CartActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        } else {
            // --- REEMPLAZAMOS EL TOAST POR UN ALERTDIALOG ---
            new AlertDialog.Builder(this)
                .setTitle("Carrito Vacío")
                .setMessage("Necesitas añadir al menos un producto al carrito para poder continuar.")
                .setPositiveButton("Aceptar", (dialog, which) -> dialog.dismiss())
                .show();
        }
    }

    private boolean hayProductosSeleccionados() {
        for (Producto p : listaDeProductos) {
            if (p.getCantidad() > 0) {
                return true;
            }
        }
        return false;
    }

    private void cargarProductosDesdeDb() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(ProductContract.ProductEntry.TABLE_NAME, null, null, null, null, null, null);

        if (cursor.getCount() == 0) {
            cursor.close();
            poblarDbDesdeServidor();
        } else {
            cursor.close();
            actualizarListaDesdeDbLocal();
        }
    }

    private void poblarDbDesdeServidor() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApiService apiService = retrofit.create(ApiService.class);
        Call<List<ProductServer>> call = apiService.getProducts();

        Toast.makeText(this, "Conectando al servidor...", Toast.LENGTH_SHORT).show();

        call.enqueue(new Callback<List<ProductServer>>() {
            @Override
            public void onResponse(Call<List<ProductServer>> call, Response<List<ProductServer>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<ProductServer> productosDelServidor = response.body();

                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    db.beginTransaction();
                    try {
                        for (ProductServer p : productosDelServidor) {
                            ContentValues values = new ContentValues();
                            values.put(ProductContract.ProductEntry.COLUMN_NAME_NOMBRE, p.getNombre());
                            values.put(ProductContract.ProductEntry.COLUMN_NAME_PRECIO, p.getPrecio());
                            values.put(ProductContract.ProductEntry.COLUMN_NAME_COORD_X, p.getCoordX());
                            values.put(ProductContract.ProductEntry.COLUMN_NAME_COORD_Y, p.getCoordY());
                            values.put(ProductContract.ProductEntry.COLUMN_NAME_CANTIDAD, 0);
                            db.insert(ProductContract.ProductEntry.TABLE_NAME, null, values);
                        }
                        db.setTransactionSuccessful();
                    } finally {
                        db.endTransaction();
                    }
                    Toast.makeText(MainActivity.this, "Datos descargados y guardados", Toast.LENGTH_SHORT).show();
                    actualizarListaDesdeDbLocal();
                } else {
                     Toast.makeText(MainActivity.this, "Respuesta del servidor no válida", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<ProductServer>> call, Throwable t) {
                Log.e("API_ERROR", "Fallo en la conexión: " + t.getMessage());
                Toast.makeText(MainActivity.this, "Error de red. ¿XAMPP está encendido?", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void actualizarListaDesdeDbLocal() {
        listaDeProductos.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(ProductContract.ProductEntry.TABLE_NAME, null, null, null, null, null, null);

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

            listaDeProductos.add(new Producto(id, nombre, productoBitmap, precio, cantidad));
        }
        cursor.close();
        spritesheet.recycle();
        
        new Handler(Looper.getMainLooper()).post(() -> adapter.notifyDataSetChanged());
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.menu_products);
        
        if (adapter != null) {
            actualizarListaDesdeDbLocal();
        } 
    }
}
