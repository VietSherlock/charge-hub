package io.github.vietsherlock.chargehub.mcp;

import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class ChargeStore {

    private final ChargeData data;
    private final Set<String> alreadyFailed = ConcurrentHashMap.newKeySet();

    public ChargeStore() throws IOException {
        try (InputStream in = new ClassPathResource("fixtures.json").getInputStream()) {
            data = JsonMapper.builder().build().readValue(in, ChargeData.class);
        }
    }

    public ChargeData data() {
        return data;
    }

    public Optional<ChargeData.Evse> evse(String id) {
        return data.evses().stream().filter(e -> e.id().equals(id)).findFirst();
    }

    public List<ChargeData.Evse> getEvsesByLocationId(String locationId) {
        return data.evses().stream()
                .filter(e -> e.locationId().equals(locationId))
                .toList();
    }

    public ChargeData.Tariff tariff(String id) {
        return data.tariffs().stream()
                .filter(t -> t.id().equals(id))
                .findFirst()
                .orElseThrow();
    }

    public Optional<ChargeData.Vehicle> vehicle(String id) {
        return data.vehicles().stream().filter(v -> v.id().equals(id)).findFirst();
    }

    /** A status older than 10 minutes is not trusted. */
    public String statusOf(ChargeData.Evse evse) {
        return evse.minutesAgo() > 10 ? "UNKNOWN" : evse.status();
    }

    public Instant lastUpdated(ChargeData.Evse evse) {
        return Instant.now().minusSeconds(evse.minutesAgo() * 60L);
    }

    /** True only the first time a flaky charger is asked for. */
    public boolean failsNow(ChargeData.Evse evse) {
        return evse.failFirstCall() && alreadyFailed.add(evse.id());
    }
}
