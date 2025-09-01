package com.diginews.geo_organizador.service;

import com.diginews.geo_organizador.dto.Leg;
import com.diginews.geo_organizador.dto.Point;
import com.diginews.geo_organizador.dto.RouteRequest;
import com.diginews.geo_organizador.dto.RouteResponse;

import java.util.*;

public class RouteService {

    public RouteResponse buildGreedyRoute(RouteRequest req) {
        if (req == null || req.origin() == null || req.destinations() == null || req.destinations().isEmpty()) {
            throw new IllegalArgumentException("Origin e pelo menos 1 destino são obrigatórios.");
        }

        var origin = req.origin();
        var remaining = new ArrayList<>(req.destinations());
        List<Leg> legs = new ArrayList<>();
        var current = origin;
        double cumulative = 0.0;
        int order = 1;

        while (!remaining.isEmpty()) {
            Point next = null;
            double best = Double.MAX_VALUE;

            for (var p : remaining) {
                double d = Geo.haversineKm(current.lat(), current.lng(), p.lat(), p.lng());
                if (d < best) {
                    best = d;
                    next = p;
                }
            }
            cumulative += best;
            legs.add(new Leg(current, next, round(best), order++, round(cumulative)));
            current = next;
            remaining.remove(next);
        }

        // (opcional) pequena melhora de rota 2-opt sobre a sequência final
        legs = twoOptImprove(legs);

        double total = legs.isEmpty() ? 0.0 : legs.get(legs.size() - 1).cumulativeKm();
        return new RouteResponse(origin, renumber(legs), round(total));
    }

    // 2-opt muito simples: tenta trocar pares de arestas para reduzir distância total
    private List<Leg> twoOptImprove(List<Leg> legs) {
        if (legs.size() < 3) return legs;
        var points = new ArrayList<Point>();
        points.add(legs.get(0).from());
        for (var leg : legs) points.add(leg.to());

        boolean improved = true;
        while (improved) {
            improved = false;
            for (int i = 1; i < points.size() - 2; i++) {
                for (int k = i + 1; k < points.size() - 1; k++) {
                    double delta = deltaSwap(points, i, k);
                    if (delta < -1e-6) { // melhora
                        reverse(points, i, k);
                        improved = true;
                    }
                }
            }
        }

        // reconstruir legs e cumulativo
        var newLegs = new ArrayList<Leg>();
        double cum = 0.0;
        int order = 1;
        for (int i = 0; i < points.size() - 1; i++) {
            var from = points.get(i);
            var to = points.get(i + 1);
            double d = Geo.haversineKm(from.lat(), from.lng(), to.lat(), to.lng());
            cum += d;
            newLegs.add(new Leg(from, to, round(d), order++, round(cum)));
        }
        return newLegs;
    }

    private static double deltaSwap(List<Point> pts, int i, int k) {
        var a = pts.get(i - 1);
        var b = pts.get(i);
        var c = pts.get(k);
        var d = pts.get(k + 1);

        double before = Geo.haversineKm(a.lat(), a.lng(), b.lat(), b.lng()) +
                Geo.haversineKm(c.lat(), c.lng(), d.lat(), d.lng());

        double after  = Geo.haversineKm(a.lat(), a.lng(), c.lat(), c.lng()) +
                Geo.haversineKm(b.lat(), b.lng(), d.lat(), d.lng());

        return after - before;
    }

    private static void reverse(List<Point> pts, int start, int end) {
        while (start < end) {
            var tmp = pts.get(start);
            pts.set(start, pts.get(end));
            pts.set(end, tmp);
            start++; end--;
        }
    }

    private static double round(double v) { return Math.round(v * 1000.0) / 1000.0; }

    private static List<Leg> renumber(List<Leg> legs) {
        var out = new ArrayList<Leg>(legs.size());
        double cum = 0.0;
        int i = 1;
        for (var leg : legs) {
            cum += leg.distanceKm();
            out.add(new Leg(leg.from(), leg.to(), leg.distanceKm(), i++, round(cum)));
        }
        return out;
    }
}
