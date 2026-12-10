
package com.cale.demo.infrastructure.adapter.out.ia;

import com.cale.demo.application.excepciones.ErrorProveedorIAException;
import com.cale.demo.application.port.out.ia.GeneradorIAPort;
import com.cale.demo.infrastructure.config.GeminiProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Component
public class GeminiAdapter implements GeneradorIAPort {

    private static final String API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/";

    private final GeminiProperties properties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private static final Logger log = LoggerFactory.getLogger(GeminiAdapter.class);

    public GeminiAdapter(GeminiProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    @Override
    public String generarDescripcion(String titulo) {
        
        if (properties.key() == null || properties.key().isBlank()
            || properties.model() == null || properties.model().isBlank()) {
                throw new ErrorProveedorIAException(
                "El servicio de IA no está configurado.",
                ErrorProveedorIAException.Tipo.SERVICE_UNAVAILABLE
            );
        }
        

        String prompt = """
                Actuá como asistente de redacción para un blog.

                A partir del siguiente título, generá una descripción
                informativa en español.

                Condiciones:
                - Máximo 50 palabras.
                - Tono claro y profesional.
                - No inventes datos específicos.
                - Devolvé únicamente la descripción.

                Título: %s
                """.formatted(titulo);

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of(
                                "parts", List.of(
                                        Map.of("text", prompt)
                                )
                        )
                ),
                "generationConfig", Map.of(
                        "maxOutputTokens", 120,
                        "temperature", 0.7
                )
        );

        try {
            String json = objectMapper.writeValueAsString(requestBody);

            String url = API_URL
                    + properties.model()
                    + ":generateContent";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", properties.key())
                    .timeout(Duration.ofSeconds(30))
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {

                int status = response.statusCode();

                ErrorProveedorIAException.Tipo tipo;

                if (status == 429 || status >= 500) {
                    tipo = ErrorProveedorIAException.Tipo.SERVICE_UNAVAILABLE;
                } else {
                    tipo = ErrorProveedorIAException.Tipo.BAD_GATEWAY;
                }

                throw new ErrorProveedorIAException(
                        "Error al comunicarse con Gemini. HTTP " + status,
                        tipo
                );
            }

            JsonNode jsonResponse = objectMapper.readTree(response.body());
            JsonNode usage = jsonResponse.path("usageMetadata");

            int tokensEntrada = usage.path("promptTokenCount").asInt();
            int tokensSalida = usage.path("candidatesTokenCount").asInt();
            int tokensTotales = usage.path("totalTokenCount").asInt();
            log.info(
                    "Consumo Gemini - Entrada: {} tokens, Salida: {} tokens, Total: {} tokens",
                    tokensEntrada,
                    tokensSalida,
                    tokensTotales
            );

            JsonNode textNode = jsonResponse
                    .path("candidates")
                    .path(0)
                    .path("content")
                    .path("parts")
                    .path(0)
                    .path("text");

            if (textNode.isMissingNode() || textNode.isNull()
                    || textNode.asText().isBlank()) {
                throw new IllegalStateException(
                        "Gemini no devolvió una descripción."
                );
            }

            return textNode.asText().trim();

        } catch (HttpTimeoutException e) {
            throw new ErrorProveedorIAException(
                    "Gemini tardó demasiado en responder.",
                    ErrorProveedorIAException.Tipo.GATEWAY_TIMEOUT, e
            );

        } catch (IOException e) {
            throw new ErrorProveedorIAException(
                    "Error de comunicación con Gemini.",
                    ErrorProveedorIAException.Tipo.SERVICE_UNAVAILABLE, e
            );

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

            throw new ErrorProveedorIAException(
                    "La comunicación con Gemini fue interrumpida.",
                    ErrorProveedorIAException.Tipo.SERVICE_UNAVAILABLE, e
            );
        }
    }
}
