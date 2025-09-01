package com.diginews.geo_organizador.controller;


import com.diginews.geo_organizador.dto.Point;
import com.diginews.geo_organizador.dto.RouteRequest;
import com.diginews.geo_organizador.dto.RouteResponse;
import com.diginews.geo_organizador.service.RouteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Routes", description = "Ordenação e construção de rotas por proximidade")
@RestController
@RequestMapping("/api/rota")
public class RouteController {

    private final RouteService routeService;

    public RouteController(RouteService routeService) {
        this.routeService = routeService;
    }

    @Operation(summary = "Ordena destinos por proximidade (Haversine)",
            description = "Recebe 1 origem e N destinos e retorna os trechos em ordem crescente de distância.")
    @PostMapping("/organizar")
    public ResponseEntity<RouteResponse> nearest(@RequestBody @Valid RouteRequest request) {
        var resp = routeService.buildGreedyRoute(request);
        return ResponseEntity.ok(resp);
    }


    @Operation(summary = "Obter latitude/longitude",
            description = "Recebe 1 origem")
    @PostMapping("/obter")
    public ResponseEntity<Point> obter(@RequestBody @Valid Point origin) {
        var resp = routeService.obter(origin);
        return ResponseEntity.ok(resp);
    }
}
