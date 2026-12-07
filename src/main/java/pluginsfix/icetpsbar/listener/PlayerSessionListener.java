package pluginsfix.icetpsbar.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import pluginsfix.icetpsbar.bossbar.TpsBarService;

public final class PlayerSessionListener implements Listener {
    private static final String PERMISSION_AUTO = "icetpsbar.auto";

    private final TpsBarService tpsBarService;

    public PlayerSessionListener(TpsBarService tpsBarService) {
        this.tpsBarService = tpsBarService;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (!tpsBarService.isAutoEnableOnJoin()) {
            return;
        }
        Player player = event.getPlayer();
        if (player.hasPermission(PERMISSION_AUTO)) {
            tpsBarService.enable(player);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        tpsBarService.handleQuit(event.getPlayer());
    }
}
