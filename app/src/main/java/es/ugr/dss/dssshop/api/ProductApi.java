package es.ugr.dss.dssshop.api;

import java.util.List;

import es.ugr.dss.dssshop.model.OrderRequest;
import es.ugr.dss.dssshop.model.OrderResponse;
import es.ugr.dss.dssshop.model.Product;
import es.ugr.dss.dssshop.model.UserInfo;
import es.ugr.dss.dssshop.model.Warehouse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

/**
 * Contrato REST de la tienda de la Práctica 1. Cada metodo es un endpoint, y los permisos
 * los decide el servidor (401 si falta la sesión y 403 si el rol no basta).
 * */
public interface ProductApi {

    /** Lista de productos, de acceso público. */
    @GET("api/products")
    Call<List<Product>> getProducts();

    /** Almacenes de la tienda con su posición, de acceso público. */
    @GET("api/warehouses")
    Call<List<Warehouse>> getWarehouses();

    /** Comprueba las credenciales enviadas y devuelve usuario y roles (401 si son incorrectas). */
    @GET("api/me")
    Call<UserInfo> getMe();

    /** Requiere ADMIN o MANAGER. */
    @POST("api/products")
    Call<Product> createProduct(@Body Product product);

    /** Modifica nombre, precio y stock. Requiere ADMIN o MANAGER, y da 404 si el producto ya no existe. */
    @PUT("api/products/{id}")
    Call<Product> updateProduct(@Path("id") long id, @Body Product product);

    /** Compra, que requiere estar autenticado. Da 409 si falta stock y 404 si un producto ya no existe. */
    @POST("api/orders")
    Call<OrderResponse> createOrder(@Body OrderRequest order);

    /** Requiere ADMIN. Responde 204 sin cuerpo, por eso devuelve Call con Void. */
    @DELETE("api/products/{id}")
    Call<Void> deleteProduct(@Path("id") long id);
}
