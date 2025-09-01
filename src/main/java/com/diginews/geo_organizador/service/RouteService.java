package com.diginews.geo_organizador.service;

import com.diginews.geo_organizador.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class RouteService {

    private final PointResolverService resolver;

    public RouteResponse buildGreedyRoute(RouteRequest req) {
        if (req == null || req.origin() == null || req.destinations() == null || req.destinations().isEmpty()) {
            return new RouteResponse(null, null, 0,"Origin e pelo menos 1 destino são obrigatórios.");
        }
        try {
            Point origin = resolver.resolve(req.origin());
            List<Point> remaining = new ArrayList<>(resolver.resolveAll(req.destinations()));

        var legs = new ArrayList<Leg>();
        var current = origin;
        double cumulative = 0.0;
        int order = 1;

        while (!remaining.isEmpty()) {
            Point next = null;
            double best = Double.MAX_VALUE;

            for (var p : remaining) {
                double d = Geo.haversineKm(current.lat(), current.lng(), p.lat(), p.lng());
                if (d < best) { best = d; next = p; }
            }

            cumulative += best;
            legs.add(new Leg(current, next, round(best), order++, round(cumulative)));
            current = next;
            remaining.remove(next);
        }

        // (se tiver 2-opt aqui, mantém)
        double total = legs.isEmpty() ? 0.0 : legs.get(legs.size() - 1).cumulativeKm();
        return new RouteResponse(origin, legs, round(total),"");

        }catch (Exception e){
            return new RouteResponse(null, null, 0,e.getMessage());
        }
    }

    private static double round(double v) { return Math.round(v * 1000.0) / 1000.0; }

    public Point obter(@Valid Point origin) {
        return resolver.resolve(origin);
    }
}

