package com.playcity.stats;

import org.bstats.bukkit.Metrics;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.util.Properties;

record UsageMetrics(String status, Metrics reporter) {
    // Called by the I/O worker: the bStats constructor reads its shared configuration.
    static UsageMetrics start(Plugin plugin, boolean enabled) {
        if (!enabled) {
            return inactive("disabled by Stats config");
        }
        try {
            Properties properties = new Properties();
            try (var stream = plugin.getResource("META-INF/stats-bstats.properties")) {
                if (stream == null) throw new IOException("Missing bStats build metadata");
                properties.load(stream);
            }
            int projectId = Integer.parseInt(properties.getProperty("pluginId"));
            if (projectId == 0) {
                return inactive("unregistered build");
            }
            File sharedFile = new File(plugin.getDataFolder().getParentFile(), "bStats/config.yml");
            if (sharedFile.exists()) {
                YamlConfiguration shared = new YamlConfiguration();
                shared.load(sharedFile);
                if (!shared.getBoolean("enabled", true)) {
                    return inactive("disabled by server config");
                }
            }
            return new UsageMetrics("configured (project " + projectId + ")", new Metrics(plugin, projectId));
        } catch (IOException | InvalidConfigurationException | RuntimeException e) {
            plugin.getLogger().warning("Could not initialize bStats: " + e.getClass().getSimpleName());
            return inactive("initialization failed");
        }
    }

    private static UsageMetrics inactive(String reason) {
        return new UsageMetrics(reason, null);
    }

    void stop() {
        if (reporter != null) reporter.shutdown();
    }
}
