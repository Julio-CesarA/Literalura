package com.catalogo.libros.client;

import com.catalogo.libros.model.Libro;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class ClienteGutendex {
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String URL_BASE = "https://gutendex.com/books/";

    public Libro buscarLibroPorTitulo(String titulo) throws IOException, InterruptedException{
        String urlBusqueda = URL_BASE + "?search=" + URLEncoder.encode(titulo, StandardCharsets.UTF_8);
        HttpRequest solicitud = HttpRequest.newBuilder()
                .uri(URI.create(urlBusqueda))
                .build();

        HttpResponse<String> respuesta = httpClient.send(solicitud, HttpResponse.BodyHandlers.ofString());
        RespuestaApi respuestaApi = mapper.readValue(respuesta.body(), RespuestaApi.class);
        return respuestaApi.getResultados().isEmpty() ? null : respuestaApi.getResultados().get(0);
    }
}

@JsonIgnoreProperties(ignoreUnknown = true)
class RespuestaApi{
    private List<Libro> resultados;

    public List<Libro> getResultados() {
        return resultados;
    }

    public void setResultados(List<Libro> resultados) {
        this.resultados = resultados;
    }
}
