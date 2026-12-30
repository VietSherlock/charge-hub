package io.github.vietsherlock.chargehub.mcp;

import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import java.util.List;
import java.util.Map;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
public class LocationTools {

    private final ChargeStore store;

    public LocationTools(ChargeStore store) {
        this.store = store;
    }

    @McpTool(name = "search_location", description = """
        Finds charging locations within a radius of a point, with how many chargers \
        are available at each. Use it when the driver asks where they can charge. \
        Do not use it for one charger's status or prices (use get_evse) or for what a charge would cost (use estimate_cost).
        """)
    public CallToolResult searchLocations(
            @McpToolParam(description = "Latitude, for example 48.1374") double lat,
            @McpToolParam(description = "Longitude, for example 11.5755") double lon,
            @McpToolParam(description = "Search radius in km, 1 to 25") double radiusKm,
            @McpToolParam(description = "Connector: CCS or CHADEMO", required = false) String connectorType,
            @McpToolParam(description = "Minimum charger power in kW", required = false) Integer minKw,
            @McpToolParam(description = "true = only chargers free right now", required = false) Boolean availableNow) {

        if (radiusKm < 1 || radiusKm > 25) {
            return ToolResults.error(
                    ToolResults.VALIDATION,
                    false,
                    "radiusKm must be between 1 and 25, got " + radiusKm,
                    "That search radius is out of range. I can search between 1 and 25 km around you.");
        }
        if (lat < -90 || lat > 90 || lon < -180 || lon > 180) {
            return ToolResults.error(
                    ToolResults.VALIDATION,
                    false,
                    String.format(
                            "lat must be -90 to 90 and lon -180 to 180, but received lat: %s and lon: %s", lat, lon),
                    "That position doesn't look right.");
        }

        /*
            Step 3: write the TODO yourself. It’s a plain Java stream over store.data(). What the tool must do:
            • Input: lat, lon, radius_km (1 to 25), optional connector_type, min_kw, available_now.
            • Output: a list of location summaries: ID, name, operator, distance, the matching EVSE IDs, and EVSE counts by status. No prices. Leave out a location with no matching EVSE.
            • Description: finds charging locations in an area. Not for one charger’s details or prices (use get_evse) and not for what a charge would cost (use estimate_cost).
            • Errors: radius or coordinates out of range is validation, not retryable.
            • Empty result: no matches returns success with an empty list and a count of 0, never isError (task statement 2.2).
        */
        // Output: {ID=L1, name=Marienplatz Garage, operator=ABC Charge, distance=12, matchingEvseIds={DE*ABC*E0001,
        // DE*ABC*E0002}, {AVAILABLE=2,CHARGING=1}}

        List<Map<String, Object>> matchingLocations = detectLocations();

        return ToolResults.success(Map.of("count", matchingLocations.size(), "locations", matchingLocations));
    }

    private List<Map<String, Object>> detectLocations(
            double lat, double lon, double radiusKm, String connectorType, Integer minKw, Boolean availableNow) {
        List<ChargeData.Location> allLocations = store.data().locations();

        for (ChargeData.Location location : allLocations) {
            if (distanceKm(lat, lon, location.lat(), location.lon()) <= radiusKm) {}
        }

        List<Map<String, Object>> foundLocations = List.of();
        // locations should fulfill
        // distance <= radiusKm and
        // contains evse.connector = input connectorType && evse.maxKw >= minKw && evse.status = AVAILABLE &&
        // evse.minutesAgo <= 10
        return foundLocations;
    }

    private static double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.pow(Math.sin(dLon / 2), 2);
        return 6371 * 2 * Math.asin(Math.sqrt(a));
    }
}
