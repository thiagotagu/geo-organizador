package com.diginews.geo_organizador.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Trecho da rota")
public record Leg(
        Point from,
        Point to,
        @Schema(description = "Distância do trecho em km", example = "55.761")
        double distanceKm,
        @Schema(description = "Ordem do trecho iniciando em 1", example = "1")
        int order,
        @Schema(description = "Distância acumulada até este trecho em km", example = "343.318")
        double cumulativeKm
) {}
