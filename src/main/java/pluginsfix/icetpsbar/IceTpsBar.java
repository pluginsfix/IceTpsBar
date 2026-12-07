package pluginsfix.icetpsbar;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import pluginsfix.icetpsbar.bossbar.TpsBarService;
import pluginsfix.icetpsbar.command.TpsBarCommand;
import pluginsfix.icetpsbar.config.PluginConfigLoader;
import pluginsfix.icetpsbar.domain.TpsBarFormatter;
import pluginsfix.icetpsbar.listener.PlayerSessionListener;
import pluginsfix.icetpsbar.text.Messages;

public final class IceTpsBar extends JavaPlugin {
    private TpsBarService tpsBarService;

    @Override
    public void onEnable() {
        Messages messages = new Messages(this);
        PluginConfigLoader configLoader = new PluginConfigLoader(this);
        TpsBarFormatter formatter = new TpsBarFormatter();

        this.tpsBarService = new TpsBarService(this, configLoader, formatter);
        this.tpsBarService.start();

        TpsBarCommand commandHandler = new TpsBarCommand(this.tpsBarService, messages);
        PluginCommand command = getCommand("tpsbar");
        if (command != null) {
            command.setExecutor(commandHandler);
            command.setTabCompleter(commandHandler);
        } else {
            getLogger().severe("Command 'tpsbar' is missing from plugin.yml");
        }

        getServer().getPluginManager().registerEvents(new PlayerSessionListener(this.tpsBarService), this);
    }

    @Override
    public void onDisable() {
        if (this.tpsBarService != null) {
            this.tpsBarService.shutdown();
        }
    }
}
