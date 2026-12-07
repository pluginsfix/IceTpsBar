package pluginsfix.icetpsbar.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import pluginsfix.icetpsbar.bossbar.TpsBarService;
import pluginsfix.icetpsbar.text.Messages;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class TpsBarCommand implements CommandExecutor, TabCompleter {
    private static final String PERMISSION_USE = "icetpsbar.use";
    private static final String PERMISSION_RELOAD = "icetpsbar.reload";

    private final TpsBarService tpsBarService;
    private final Messages messages;

    public TpsBarCommand(TpsBarService tpsBarService, Messages messages) {
        this.tpsBarService = tpsBarService;
        this.messages = messages;
    }

    @Override
    public boolean onCommand(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {
        if (!sender.hasPermission(PERMISSION_USE)) {
            messages.send(sender, "command.no-permission");
            return true;
        }

        if (args.length == 0) {
            handleToggle(sender);
            return true;
        }

        if (args.length > 1) {
            messages.send(sender, "command.usage");
            return true;
        }

        String subcommand = args[0].toLowerCase(Locale.ROOT);
        switch (subcommand) {
            case "on" -> handleEnable(sender);
            case "off" -> handleDisable(sender);
            case "reload" -> handleReload(sender);
            case "help" -> messages.send(sender, "command.help");
            default -> messages.send(sender, "command.usage");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {
        if (!sender.hasPermission(PERMISSION_USE) || args.length != 1) {
            return Collections.emptyList();
        }

        String prefix = args[0].toLowerCase(Locale.ROOT);
        List<String> suggestions = new ArrayList<>();
        addIfStartsWith(suggestions, "on", prefix);
        addIfStartsWith(suggestions, "off", prefix);
        addIfStartsWith(suggestions, "help", prefix);
        if (sender.hasPermission(PERMISSION_RELOAD)) {
            addIfStartsWith(suggestions, "reload", prefix);
        }
        return suggestions;
    }

    private void handleToggle(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            messages.send(sender, "command.player-only");
            return;
        }
        boolean enabled = tpsBarService.toggle(player);
        messages.send(player, enabled ? "tpsbar.enabled" : "tpsbar.disabled");
    }

    private void handleEnable(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            messages.send(sender, "command.player-only");
            return;
        }
        boolean enabled = tpsBarService.enable(player);
        messages.send(player, enabled ? "tpsbar.enabled" : "tpsbar.already-enabled");
    }

    private void handleDisable(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            messages.send(sender, "command.player-only");
            return;
        }
        boolean disabled = tpsBarService.disable(player);
        messages.send(player, disabled ? "tpsbar.disabled" : "tpsbar.already-disabled");
    }

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission(PERMISSION_RELOAD)) {
            messages.send(sender, "command.no-permission");
            return;
        }
        messages.reload();
        boolean reloaded = tpsBarService.reload();
        messages.send(sender, reloaded ? "command.reloaded" : "command.reload-failed");
    }

    private static void addIfStartsWith(List<String> target, String candidate, String prefix) {
        if (candidate.startsWith(prefix)) {
            target.add(candidate);
        }
    }
}
