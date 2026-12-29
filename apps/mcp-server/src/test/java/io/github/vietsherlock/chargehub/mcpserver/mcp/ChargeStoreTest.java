package io.github.vietsherlock.chargehub.mcpserver.mcp;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class ChargeStoreTest {
    @Test
    void loadsTenChargers() throws Exception {
        assertEquals(10, new ChargeStore().data().evses().size());
    }
}
