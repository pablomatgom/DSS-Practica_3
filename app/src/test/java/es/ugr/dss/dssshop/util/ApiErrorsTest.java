package es.ugr.dss.dssshop.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import okhttp3.MediaType;
import okhttp3.ResponseBody;
import retrofit2.Response;

/** Lectura del mensaje de error que devuelve Spring en las respuestas 4xx/5xx. */
public class ApiErrorsTest {

    private static final MediaType JSON = MediaType.parse("application/json");

    private static Response<Void> error(int code, String body) {
        return Response.error(code, ResponseBody.create(JSON, body));
    }

    @Test
    public void readsMessageFromSpringErrorJson() {
        Response<Void> response = error(409,
                "{\"status\":409,\"error\":\"Conflict\","
                        + "\"message\":\"Stock insuficiente: Boli (pedidas 5, disponibles 2)\"}");

        assertEquals("Stock insuficiente: Boli (pedidas 5, disponibles 2)",
                ApiErrors.message(response, "por defecto"));
    }

    @Test
    public void usesFallbackWhenBodyIsNotJson() {
        assertEquals("por defecto", ApiErrors.message(error(500, "<html>Error</html>"), "por defecto"));
    }

    @Test
    public void usesFallbackWhenThereIsNoMessageField() {
        assertEquals("por defecto", ApiErrors.message(error(404, "{\"status\":404}"), "por defecto"));
    }

    @Test
    public void usesFallbackWhenMessageIsEmptyOrNull() {
        assertEquals("por defecto", ApiErrors.message(error(400, "{\"message\":\"\"}"), "por defecto"));
        assertEquals("por defecto", ApiErrors.message(error(400, "{\"message\":null}"), "por defecto"));
    }

    @Test
    public void usesFallbackWhenBodyIsEmpty() {
        assertEquals("por defecto", ApiErrors.message(error(500, ""), "por defecto"));
    }
}
