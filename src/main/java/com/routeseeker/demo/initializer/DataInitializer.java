package com.routeseeker.demo.initializer;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Component
public class DataInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbc;

    public DataInitializer(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        List<Map<String, Object>> cities = jdbc.queryForList("SELECT id, name FROM cities WHERE name IN (?, ?, ?, ?)", "Bucharest", "Cluj-Napoca", "Timisoara", "Iași");

        for (Map<String, Object> row : cities) {
            Integer cityId = (Integer) row.get("id");
            String cityName = (String) row.get("name");

            double baseLat, baseLng;
            switch (cityName) {
                case "Bucharest":
                    baseLat = 44.4268;
                    baseLng = 26.1025;
                    break;
                case "Cluj-Napoca":
                    baseLat = 46.7712;
                    baseLng = 23.6236;
                    break;
                case "Timisoara":
                    baseLat = 45.7489;
                    baseLng = 21.2087;
                    break;
                case "Iași":
                    baseLat = 47.1585;
                    baseLng = 27.6014;
                    break;
                default:
                    continue;
            }

            for (int i = 1; i <= 5; i++) {
                double latNoise = (Math.random() - 0.5) * 0.09;
                double lngNoise = (Math.random() - 0.5) * 0.09;
                String locName = cityName + " Loc " + i;

                jdbc.update("INSERT INTO locations(name, city_id, latitude, longitude) " + "VALUES (?, ?, ?, ?) ON CONFLICT DO NOTHING", locName, cityId, baseLat + latNoise, baseLng + lngNoise);
            }
        }

        jdbc.update("INSERT INTO graph_node(location_id) " + "SELECT id FROM locations ON CONFLICT DO NOTHING");

        for (Map<String, Object> row : cities) {
            Integer cityId = (Integer) row.get("id");

            List<Map<String, Object>> locs = jdbc.queryForList("SELECT id, latitude, longitude FROM locations WHERE city_id = ? ORDER BY id", cityId);

            int K = 8;

            for (int i = 0; i < locs.size(); i++) {
                Map<String, Object> locA = locs.get(i);
                int idA = (Integer) locA.get("id");
                double latA = ((java.math.BigDecimal) locA.get("latitude")).doubleValue();
                double lngA = ((java.math.BigDecimal) locA.get("longitude")).doubleValue();

                List<Pair<Integer, Double>> distances = new ArrayList<>();

                for (int j = 0; j < locs.size(); j++) {
                    if (i == j) continue;
                    Map<String, Object> locB = locs.get(j);
                    int idB = (Integer) locB.get("id");
                    double latB = ((java.math.BigDecimal) locB.get("latitude")).doubleValue();
                    double lngB = ((java.math.BigDecimal) locB.get("longitude")).doubleValue();

                    // Haversine
                    double dLat = Math.toRadians(latB - latA);
                    double dLng = Math.toRadians(lngB - lngA);
                    double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) + Math.cos(Math.toRadians(latA)) * Math.cos(Math.toRadians(latB)) * Math.sin(dLng / 2) * Math.sin(dLng / 2);
                    double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
                    double earthRadius = 6_371_000;
                    double distM = earthRadius * c;

                    distances.add(new Pair<>(idB, distM));
                }

                distances.sort(Comparator.comparingDouble(Pair::value));
                var filteredDistances = distances.stream().filter(pair -> pair.value() <= 500 && pair.value() >= 200).toList();

                // take only k neighbors
                int limit = Math.min(K, filteredDistances.size());
                for (int idx = 0; idx < limit; idx++) {
                    int idB = filteredDistances.get(idx).key();
                    double dist = filteredDistances.get(idx).value();

                    int src = Math.min(idA, idB);
                    int tgt = Math.max(idA, idB);
                    jdbc.update("INSERT INTO graph_edge(source_id, target_id, distance) " + "VALUES (?, ?, ?) ON CONFLICT DO NOTHING", src, tgt, dist);
                }
            }

        }
    }
}
