package com.diginews.geo_organizador.dto;

// Point.java

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Ponto geográfico (WGS84)")
public record Point(
        @Schema(description = "Identificador único do ponto", example = "123")
        @NotNull Long id,

        @Schema(description = "Latitude em graus decimais", example = "-23.55052")
        @NotNull double lat,

        @Schema(description = "Longitude em graus decimais", example = "-46.63331")
        @NotNull double lng,

        @Schema(description = "Rótulo do ponto", example = "Origem - SP")
        @NotBlank String label
) {}
