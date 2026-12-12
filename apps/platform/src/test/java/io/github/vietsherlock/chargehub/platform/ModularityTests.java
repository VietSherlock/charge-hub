package io.github.vietsherlock.chargehub.platform;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularityTests {

    @Test
    void verifies() {
        ApplicationModules.of(PlatformApplication.class).verify();
    }
}
