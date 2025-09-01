package com.diginews.geo_organizador.dto;

// Point.java

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Ponto geográfico (WGS84)")
public record Point(
        @Schema(description = "Identificador único do ponto", example = "123")
        @NotNull Long id,

        @Schema(description = "Latitude em graus decimais (0 para autocompletar via geocodificação)", example = "-22.89905")
        double lat,

        @Schema(description = "Longitude em graus decimais (0 para autocompletar via geocodificação)", example = "-43.18137")
        double lng,

        @Schema(description = "Rótulo do ponto", example = "Cliente XPTO")
        @NotBlank String label,

        @Schema(description = "CEP do endereço (usado quando lat/lng=0)", example = "20081-000")
        String cep,

        @Schema(description = "Endereço livre (usado quando lat/lng=0). Ex: 'Rua do acre 21, centro, Rio de Janeiro/RJ'")
        String endereco,

        @Schema(description = "Rio de Janeiro'")
        String estado,

        @Schema(description = "Rio de Janeiro'")
        String cidade

) {}
