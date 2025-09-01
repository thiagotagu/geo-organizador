package com.diginews.geo_organizador.service;
// src/main/java/com/diginews/geo_organizador/geocode/NominatimClient.java

import com.diginews.geo_organizador.dto.Point;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Component
@RequiredArgsConstructor
public class NominatimClient {

    private static final String BASE = "https://nominatim.openstreetmap.org";

    private final RestTemplate nominatimRestTemplate;

    public Optional<Point> geocode(Point in) {
        String query = buildQuery(in);
        if (query == null || query.isBlank()) return Optional.empty();

        String street = in.endereco() != null && !in.endereco().isBlank() ? in.endereco().trim().toLowerCase() : null;
        String city = in.cidade() != null && !in.cidade().isBlank() ? in.cidade().trim().toLowerCase() : null;
        String state = in.estado() != null && !in.estado().isBlank() ? in.estado().trim().toLowerCase() : null;
        String postal = (in.cep() != null && !in.cep().isBlank()) ? in.cep().trim() : null;


        URI uri = UriComponentsBuilder.fromHttpUrl(BASE)
                .path("/search")
                .queryParamIfPresent("street", Optional.ofNullable(street))
                .queryParamIfPresent("postalcode", Optional.ofNullable(postal))
                .queryParam("city", city)
                .queryParam("state", state)
                .queryParam("country", "brazil")
                .queryParam("format", "json")
                .queryParam("addressdetails", "1")
                .queryParam("limit", "1")
                .build()
                .toUri();

        RequestEntity<Void> req = RequestEntity.get(uri).build();

        ResponseEntity<List<Map<String, Object>>> resp = nominatimRestTemplate.exchange(
                req, new ParameterizedTypeReference<>() {}
        );

        List<Map<String, Object>> body = resp.getBody();
        if (body == null || body.isEmpty()) return Optional.empty();

        Map<String, Object> first = body.get(0);
        double lat = Double.parseDouble(first.get("lat").toString());
        double lon = Double.parseDouble(first.get("lon").toString());
        String display = Objects.toString(first.get("display_name"), in.label());

        return Optional.of(new Point(
                in.id(),
                lat,
                lon,
                display,      // se quiser manter o rótulo original: use in.label()
                in.cep(),
                in.endereco(),
                in.estado(),
                in.cidade()
        ));
    }

    private String buildQuery(Point p) {
        String cep = p.cep() == null ? "" : p.cep().trim();
        String end = p.endereco() == null ? "" : p.endereco().trim();

        if (!cep.isEmpty() && !end.isEmpty()) return cep + " " + end;
        if (!cep.isEmpty()) return cep + " Brazil";
        if (!end.isEmpty()) return end;
        return null;
    }
}
