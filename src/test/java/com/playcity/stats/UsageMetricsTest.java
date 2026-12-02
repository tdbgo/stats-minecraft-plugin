package com.playcity.stats;

import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

class UsageMetricsTest {
    @TempDir Path plugins;

    @Test
    void pluginOptOutSkipsAllInitialization() {
        assertEquals("disabled by Stats config", UsageMetrics.start(null, false).status());
    }

    @Test
    void unregisteredBuildLeavesSharedConfigurationUntouched() {
        UsageMetrics metrics = UsageMetrics.start(pluginWithId(0), true);
        assertEquals("unregistered build", metrics.status());
        assertNull(metrics.reporter());
        assertFalse(Files.exists(plugins.resolve("bStats")));
    }

    @Test
    void registeredBuildHonorsServerWideOptOut() throws Exception {
        Path config = Files.createDirectories(plugins.resolve("bStats")).resolve("config.yml");
        Files.writeString(config, "enabled: false\n");
        UsageMetrics metrics = UsageMetrics.start(pluginWithId(1), true);
        assertEquals("disabled by server config", metrics.status());
        assertNull(metrics.reporter());
        assertEquals("enabled: false\n", Files.readString(config));
    }

    private Plugin pluginWithId(int id) {
        return (Plugin) Proxy.newProxyInstance(Plugin.class.getClassLoader(), new Class<?>[]{Plugin.class},
            (proxy, method, args) -> switch (method.getName()) {
                case "getResource" -> new ByteArrayInputStream(("pluginId=" + id).getBytes(StandardCharsets.UTF_8));
                case "getDataFolder" -> plugins.resolve("Stats").toFile();
                case "getLogger" -> Logger.getLogger("StatsTest");
                default -> throw new AssertionError(method);
            });
    }
}
