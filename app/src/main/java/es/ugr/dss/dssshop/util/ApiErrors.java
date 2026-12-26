package es.ugr.dss.dssshop.util;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import okhttp3.ResponseBody;
import retrofit2.Response;

/**
 * Lee el mensaje de error que envía el servidor en las respuestas 4xx/5xx.
 * */
public final class ApiErrors {

    private ApiErrors() { }

    /**
     * Spring devuelve los errores como un JSON con los campos status, error y message.
     * Devuelve ese message, o fallback si no hay cuerpo o no se puede leer.
     */
    public static String message(Response<?> response, String fallback) {
        try (ResponseBody body = response.errorBody()) {
            if (body != null) {
                JsonObject json = JsonParser.parseString(body.string()).getAsJsonObject();
                if (json.has("message") && !json.get("message").isJsonNull()) {
                    String message = json.get("message").getAsString();
                    if (!message.isEmpty()) {
                        return message;
                    }
                }
            }
        } catch (Exception e) {
            // Cuerpo vacío o que no es JSON, así que se usa el mensaje por defecto
        }
        return fallback;
    }
}
