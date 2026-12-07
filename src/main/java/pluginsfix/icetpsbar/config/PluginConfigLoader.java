package pluginsfix.icetpsbar.config;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.Plugin;
import pluginsfix.icetpsbar.domain.TpsBarSettings;

import java.util.Objects;

public final class PluginConfigLoader {
    private final Plugin plugin;

    public PluginConfigLoader(Plugin plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig();
    }

    public TpsBarSettings load() {
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();

        long updateIntervalTicks = config.getLong("update-interval-ticks");
        boolean autoEnableOnJoin = config.getBoolean("auto-enable-on-join");
        String titleTemplate = requireString(config, "bossbar.title");
        String overlayName = requireString(config, "bossbar.overlay");
        String goodBarColor = requireString(config, "bossbar.colors.good");
        String mediumBarColor = requireString(config, "bossbar.colors.medium");
        String lowBarColor = requireString(config, "bossbar.colors.low");
        String goodTextColor = requireString(config, "bossbar.text-colors.good");
        String mediumTextColor = requireString(config, "bossbar.text-colors.medium");
        String lowTextColor = requireString(config, "bossbar.text-colors.low");
        double goodThreshold = config.getDouble("bossbar.thresholds.good");
        double mediumThreshold = config.getDouble("bossbar.thresholds.medium");

        return new TpsBarSettings(
                updateIntervalTicks,
                autoEnableOnJoin,
                titleTemplate,
                overlayName,
                goodBarColor,
                mediumBarColor,
                lowBarColor,
                goodTextColor,
                mediumTextColor,
                lowTextColor,
                goodThreshold,
                mediumThreshold
        );
    }

    private static String requireString(FileConfiguration config, String path) {
        String value = config.getString(path);
        return Objects.requireNonNull(value, "Missing required config key: " + path);
    }
}
