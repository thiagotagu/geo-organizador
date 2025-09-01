package com.diginews.geo_organizador.service;

// src/main/java/com/diginews/geo_organizador/core/PointResolverService.java

import com.diginews.geo_organizador.dto.Point;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PointResolverService {

    private final NominatimClient nominatim;

    // cache simples em memória para reduzir chamadas (chave: cep|endereco)
    private final Map<String, Point> cache = new HashMap<>();

    public Point resolve(Point p) {
        if (!isZero(p.lat()) && !isZero(p.lng())) return p; // já tem coordenadas

        String key = (Objects.toString(p.cep(), "") + "|" + Objects.toString(p.endereco(), "")).toLowerCase();
        if (cache.containsKey(key)) {
            Point c = cache.get(key);
            return new Point(p.id(), c.lat(), c.lng(), p.label(), p.cep(), p.endereco(),p.estado(),p.cidade());
        }


        return nominatim.geocode(p)
                .map(found -> {
                    cache.put(key, found);
                    return new Point(p.id(), found.lat(), found.lng(), p.label(), p.cep(), p.endereco(),p.estado(),p.cidade());
                })
                .orElseThrow(() -> new IllegalArgumentException(
                        "Não foi possível geocodificar o ponto id=" + p.id() + ". Informe lat/lng ou um cep/endereco válidos."
                ));
    }

    public List<Point> resolveAll(List<Point> pts) {
        return pts.stream().map(this::resolve).collect(Collectors.toList());
    }

    private boolean isZero(double v) { return Math.abs(v) < 1e-12; }
}
