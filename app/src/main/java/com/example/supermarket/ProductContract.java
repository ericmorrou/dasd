package com.example.supermarket;

import android.provider.BaseColumns;

public final class ProductContract {
    private ProductContract() {}

    /* Inner class that defines the table contents */
    public static class ProductEntry implements BaseColumns {
        public static final String TABLE_NAME = "productos";
        public static final String COLUMN_NAME_NOMBRE = "nombre";
        public static final String COLUMN_NAME_PRECIO = "precio";
        public static final String COLUMN_NAME_COORD_X = "coordX";
        public static final String COLUMN_NAME_COORD_Y = "coordY";
        public static final String COLUMN_NAME_CANTIDAD = "cantidad";
    }
}
