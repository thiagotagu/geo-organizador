package com.diginews.geo_organizador.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@Schema(description = "Requisição de ordenação por proximidade")
public record RouteRequest(
        @NotNull @Valid Point origin,
        @NotEmpty @Valid List<Point> destinations
) {}
