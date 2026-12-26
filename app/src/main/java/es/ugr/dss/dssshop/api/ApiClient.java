package es.ugr.dss.dssshop.api;

import es.ugr.dss.dssshop.session.SessionManager;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Cliente HTTP de la tienda de la Práctica 1. Añade la sesión del usuario a cada petición
 * mediante un interceptor y ofrece el contrato REST como ProductApi.
 * */
public final class ApiClient {

    /**
     * 10.0.2.2 es la dirección que usa el emulador de Android para llegar al localhost del
     * ordenador, y el puerto 8080 es el del servidor de la Práctica 1. En un móvil físico
     * habría que usar la IP del ordenador en la red local.
     * */
    private static final String BASE_URL =
            "http://10.0.2.2:8080/";

    // Si hay sesión iniciada, añade la cabecera Authorization (Basic) a cada petición.
    // Sin sesión la petición sale tal cual, porque el catálogo es público.
    private static final OkHttpClient httpClient =
            new OkHttpClient.Builder()
                    .addInterceptor(chain -> {
                        Request request = chain.request();
                        String auth = SessionManager.getInstance().getAuthorizationHeader();
                        if (auth != null) {
                            request = request.newBuilder()
                                    .header("Authorization", auth)
                                    .build();
                        }
                        return chain.proceed(request);
                    })
                    .build();

    private static final Retrofit retrofit =
            new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(httpClient)
                    .addConverterFactory(
                            GsonConverterFactory.create())
                    .build();

    private static final ProductApi productApi = retrofit.create(ProductApi.class);

    private ApiClient() { }

    /**
     * Devuelve la interfaz con los endpoints de la tienda.
     * */
    public static ProductApi getProductApi() {
        return productApi;
    }
}
