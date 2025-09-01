package com.diginews.geo_organizador.dto;

// RouteResponse.java

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Resposta contendo a rota e métricas")
public record RouteResponse(
        Point origin,
        List<Leg> legs,
        @Schema(description = "Distância total em km", example = "1025.573")
        double totalDistanceKm,
        String msgErro
) {}
