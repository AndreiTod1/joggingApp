package com.routeseeker.demo.initializer;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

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
        List<Map<String, Object>> cities = jdbc.queryForList(
                "SELECT id, name FROM cities WHERE name IN (?, ?, ?, ?)",
                "Bucharest", "Cluj-Napoca", "Timisoara", "Iași"
        );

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

            for (int i = 1; i <= 200; i++) {
                double latNoise = (Math.random() - 0.5) * 0.09;
                double lngNoise = (Math.random() - 0.5) * 0.09;
                String locName = cityName + " Loc " + i;

                jdbc.update(
                        "INSERT INTO locations(name, city_id, latitude, longitude) " +
                                "VALUES (?, ?, ?, ?) ON CONFLICT DO NOTHING",
                        locName, cityId, baseLat + latNoise, baseLng + lngNoise
                );
            }
        }

        jdbc.update(
                "INSERT INTO graph_node(location_id) " +
                        "SELECT id FROM locations ON CONFLICT DO NOTHING"
        );

        for (Map<String, Object> row : cities) {
            Integer cityId = (Integer) row.get("id");

            List<Map<String, Object>> locs = jdbc.queryForList(
                    "SELECT id, latitude, longitude FROM locations WHERE city_id = ? ORDER BY id",
                    cityId
            );

            Integer prevId = null;
            double prevLat = 0, prevLng = 0;

            for (Map<String, Object> loc : locs) {
                Integer curId = (Integer) loc.get("id");
                Double curLat = ((java.math.BigDecimal) loc.get("latitude")).doubleValue();
                Double curLng = ((java.math.BigDecimal) loc.get("longitude")).doubleValue();

                if (prevId != null) {
                    double dLat = curLat - prevLat;
                    double dLng = (curLng - prevLng) * Math.cos(Math.toRadians(curLat));
                    double distM = 111320 * Math.sqrt(dLat * dLat + dLng * dLng);

                    int src = Math.min(prevId, curId);
                    int tgt = Math.max(prevId, curId);
                    jdbc.update(
                            "INSERT INTO graph_edge(source_id, target_id, distance) " +
                                    "VALUES (?, ?, ?) ON CONFLICT DO NOTHING",
                            src, tgt, distM
                    );
                }

                prevId = curId;
                prevLat = curLat;
                prevLng = curLng;
            }
        }
    }
}
