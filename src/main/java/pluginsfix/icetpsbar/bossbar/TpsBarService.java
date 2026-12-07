package pluginsfix.icetpsbar.bossbar;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import pluginsfix.icetpsbar.config.PluginConfigLoader;
import pluginsfix.icetpsbar.domain.ServerMetricsSnapshot;
import pluginsfix.icetpsbar.domain.TpsBarFormatter;
import pluginsfix.icetpsbar.domain.TpsBarSettings;
import pluginsfix.icetpsbar.domain.TpsStatus;
import pluginsfix.icetpsbar.text.TextFormatter;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class TpsBarService {
    private static final long BYTES_PER_MB = 1024L * 1024L;

    private final Plugin plugin;
    private final Logger logger;
    private final PluginConfigLoader configLoader;
    private final TpsBarFormatter formatter;
    private final Map<UUID, BossBar> activeBars = new ConcurrentHashMap<>();

    private volatile TpsBarSettings settings;
    private ScheduledTask refreshTask;

    public TpsBarService(Plugin plugin, PluginConfigLoader configLoader, TpsBarFormatter formatter) {
        this.plugin = plugin;
        this.logger = plugin.getLogger();
        this.configLoader = configLoader;
        this.formatter = formatter;
        this.settings = configLoader.load();
    }

    public void start() {
        scheduleRefreshTask();
    }

    public boolean reload() {
        try {
            TpsBarSettings loaded = configLoader.load();
            this.settings = loaded;
            cancelRefreshTask();
            scheduleRefreshTask();
            refreshAll();
            return true;
        } catch (RuntimeException exception) {
            logger.log(Level.WARNING, "Failed to reload config.yml; keeping previous settings", exception);
            return false;
        }
    }

    public void shutdown() {
        cancelRefreshTask();
        for (Map.Entry<UUID, BossBar> entry : activeBars.entrySet()) {
            Player player = Bukkit.getPlayer(entry.getKey());
            if (player != null) {
                player.hideBossBar(entry.getValue());
            }
        }
        activeBars.clear();
    }

    public boolean enable(Player player) {
        UUID playerId = player.getUniqueId();
        if (activeBars.containsKey(playerId)) {
            return false;
        }
        TpsBarSettings current = this.settings;
        ServerMetricsSnapshot snapshot = captureMetrics();
        BossBar bar = createBossBar(snapshot, current);
        BossBar existing = activeBars.putIfAbsent(playerId, bar);
        if (existing != null) {
            return false;
        }
        player.showBossBar(bar);
        return true;
    }

    public boolean disable(Player player) {
        BossBar bar = activeBars.remove(player.getUniqueId());
        if (bar == null) {
            return false;
        }
        player.hideBossBar(bar);
        return true;
    }

    public boolean toggle(Player player) {
        if (activeBars.containsKey(player.getUniqueId())) {
            disable(player);
            return false;
        }
        enable(player);
        return true;
    }

    public boolean isAutoEnableOnJoin() {
        return settings.autoEnableOnJoin();
    }

    public void handleQuit(Player player) {
        BossBar bar = activeBars.remove(player.getUniqueId());
        if (bar != null) {
            player.hideBossBar(bar);
        }
    }

    private void scheduleRefreshTask() {
        long interval = settings.updateIntervalTicks();
        this.refreshTask = Bukkit.getGlobalRegionScheduler().runAtFixedRate(
                plugin,
                task -> refreshAll(),
                1L,
                interval
        );
    }

    private void cancelRefreshTask() {
        if (this.refreshTask != null) {
            this.refreshTask.cancel();
            this.refreshTask = null;
        }
    }

    private void refreshAll() {
        if (activeBars.isEmpty()) {
            return;
        }
        TpsBarSettings current = this.settings;
        ServerMetricsSnapshot snapshot = captureMetrics();
        Component title = TextFormatter.parse(formatter.formatTitle(snapshot, current));
        float progress = formatter.calculateProgress(snapshot.tps1m());
        TpsStatus status = formatter.evaluateStatus(snapshot.tps1m(), current);
        BossBar.Color color = parseColor(formatter.selectBarColorName(status, current));
        BossBar.Overlay overlay = parseOverlay(current.overlayName());

        for (BossBar bar : activeBars.values()) {
            bar.name(title);
            bar.progress(progress);
            bar.color(color);
            bar.overlay(overlay);
        }
    }

    private BossBar createBossBar(ServerMetricsSnapshot snapshot, TpsBarSettings current) {
        Component title = TextFormatter.parse(formatter.formatTitle(snapshot, current));
        float progress = formatter.calculateProgress(snapshot.tps1m());
        TpsStatus status = formatter.evaluateStatus(snapshot.tps1m(), current);
        BossBar.Color color = parseColor(formatter.selectBarColorName(status, current));
        BossBar.Overlay overlay = parseOverlay(current.overlayName());
        return BossBar.bossBar(title, progress, color, overlay);
    }

    private ServerMetricsSnapshot captureMetrics() {
        double[] tps = Bukkit.getTPS();
        double tps1m = tps.length > 0 ? tps[0] : 20.0;
        double tps5m = tps.length > 1 ? tps[1] : tps1m;
        double tps15m = tps.length > 2 ? tps[2] : tps5m;
        double mspt = Bukkit.getAverageTickTime();

        Runtime runtime = Runtime.getRuntime();
        long maxMemoryMb = runtime.maxMemory() / BYTES_PER_MB;
        long totalMemoryMb = runtime.totalMemory() / BYTES_PER_MB;
        long freeMemoryMb = runtime.freeMemory() / BYTES_PER_MB;
        long usedMemoryMb = Math.max(0L, totalMemoryMb - freeMemoryMb);

        int online = Bukkit.getOnlinePlayers().size();
        int maxPlayers = Bukkit.getMaxPlayers();

        return new ServerMetricsSnapshot(
                tps1m,
                tps5m,
                tps15m,
                mspt,
                usedMemoryMb,
                maxMemoryMb,
                online,
                maxPlayers
        );
    }

    private BossBar.Color parseColor(String name) {
        try {
            return BossBar.Color.valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            logger.warning("Invalid bossbar color in config.yml: color=" + name);
            return BossBar.Color.YELLOW;
        }
    }

    private BossBar.Overlay parseOverlay(String name) {
        try {
            return BossBar.Overlay.valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            logger.warning("Invalid bossbar overlay in config.yml: overlay=" + name);
            return BossBar.Overlay.PROGRESS;
        }
    }
}
