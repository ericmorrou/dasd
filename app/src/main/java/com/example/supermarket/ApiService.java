package com.example.supermarket;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiService {
    // Le decimos a Retrofit que haga una petición GET al fichero "get_products.php"
    @GET("get_productos.php")
    Call<List<ProductServer>> getProducts();
}
