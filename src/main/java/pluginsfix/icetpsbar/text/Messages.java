package pluginsfix.icetpsbar.text;

import net.kyori.adventure.text.Component;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Logger;

public final class Messages {
    private static final String FILE_NAME = "messages.yml";
    private static final String PREFIX_MESSAGE = "[message] ";
    private static final String PREFIX_ACTIONBAR = "[actionbar] ";
    private static final String PREFIX_SOUND = "[sound] ";

    private final Plugin plugin;
    private final Logger logger;
    private final Path filePath;
    private volatile Map<String, List<String>> entries = Map.of();

    public Messages(Plugin plugin) {
        this.plugin = plugin;
        this.logger = plugin.getLogger();
        this.filePath = plugin.getDataFolder().toPath().resolve(FILE_NAME);
        reload();
    }

    public void reload() {
        if (!Files.exists(filePath)) {
            plugin.saveResource(FILE_NAME, false);
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(filePath.toFile());
        Map<String, List<String>> loaded = new HashMap<>();
        collectEntries(yaml, "", loaded);
        this.entries = Map.copyOf(loaded);
    }

    public void send(CommandSender sender, String key) {
        List<String> lines = entries.get(key);
        if (lines == null || lines.isEmpty()) {
            logger.warning("Missing message key in messages.yml: key=" + key);
            return;
        }
        for (String line : lines) {
            dispatchLine(sender, line);
        }
    }

    private void dispatchLine(CommandSender sender, String line) {
        if (line.startsWith(PREFIX_MESSAGE)) {
            String raw = line.substring(PREFIX_MESSAGE.length());
            sender.sendMessage(TextFormatter.parse(raw));
            return;
        }
        if (line.startsWith(PREFIX_ACTIONBAR)) {
            if (sender instanceof Player player) {
                String raw = line.substring(PREFIX_ACTIONBAR.length());
                player.sendActionBar(TextFormatter.parse(raw));
            }
            return;
        }
        if (line.startsWith(PREFIX_SOUND)) {
            if (sender instanceof Player player) {
                String soundName = line.substring(PREFIX_SOUND.length()).trim();
                playSound(player, soundName);
            }
            return;
        }
        sender.sendMessage(TextFormatter.parse(line));
    }

    private void playSound(Player player, String soundName) {
        if (soundName.isEmpty()) {
            return;
        }
        String keyName = soundName.toLowerCase(Locale.ROOT).replace('_', '.');
        Sound sound = Registry.SOUNDS.get(NamespacedKey.minecraft(keyName));
        if (sound == null) {
            logger.warning("Unknown sound in messages.yml: sound=" + soundName);
            return;
        }
        player.playSound(player.getLocation(), sound, 1.0f, 1.0f);
    }

    private void collectEntries(ConfigurationSection section, String prefix, Map<String, List<String>> target) {
        for (String key : section.getKeys(false)) {
            String fullKey = prefix.isEmpty() ? key : prefix + "." + key;
            if (section.isConfigurationSection(key)) {
                ConfigurationSection child = section.getConfigurationSection(key);
                if (child != null) {
                    collectEntries(child, fullKey, target);
                }
            } else if (section.isList(key)) {
                target.put(fullKey, List.copyOf(section.getStringList(key)));
            } else if (section.isString(key)) {
                String single = section.getString(key);
                if (single != null) {
                    target.put(fullKey, List.of(single));
                }
            }
        }
    }
}
