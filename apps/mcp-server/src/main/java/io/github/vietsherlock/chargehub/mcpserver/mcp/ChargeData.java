package io.github.vietsherlock.chargehub.mcpserver.mcp;

import java.math.BigDecimal;
import java.util.List;

public record ChargeData(
        List<Operator> operators,
        List<Location> locations,
        List<Tariff> tariffs,
        List<Evse> evses,
        List<Vehicle> vehicles) {

    public record Operator(String id, String name) {}

    public record Location(String id, String name, String operatorId, double lat, double lon) {}

    public record Tariff(
            String id, BigDecimal perKwh, BigDecimal perMinute, BigDecimal perSession, BigDecimal vatPercent) {}

    public record Evse(
            String id,
            String locationId,
            String tariffId,
            String connector,
            int maxKw,
            String status,
            int minutesAgo,
            boolean failFirstCall) {}

    public record Vehicle(String id, String driverId, String connector, int avgDcKw) {}
}
