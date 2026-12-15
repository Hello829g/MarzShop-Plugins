package me.marzshop.command;

import me.marzshop.MarzShop;
import me.marzshop.config.ConfigManager;
import me.marzshop.gui.GuiManager;
import me.marzshop.leaderboard.LeaderboardService;
import me.marzshop.util.ColorUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

public class ShopCommand implements CommandExecutor, TabCompleter {

    private final MarzShop plugin;
    private final ConfigManager configManager;
    private final GuiManager guiManager;
    private final LeaderboardService leaderboardService;

    public ShopCommand(MarzShop plugin,
                       ConfigManager configManager,
                       GuiManager guiManager,
                       LeaderboardService leaderboardService) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.guiManager = guiManager;
        this.leaderboardService = leaderboardService;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender,
                             @NotNull Command command,
                             @NotNull String label,
                             @NotNull String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(ColorUtil.colorize(configManager.getMessage("general.player-only")));
                return true;
            }
            if (!player.hasPermission("marzshop.use")) {
                player.sendMessage(ColorUtil.colorize(configManager.getMessage("general.no-permission")));
                return true;
            }
            guiManager.openMainMenu(player);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "reload" -> {
                if (!sender.hasPermission("marzshop.reload") && !sender.hasPermission("marzshop.admin")) {
                    sender.sendMessage(ColorUtil.colorize(configManager.getMessage("general.no-permission")));
                    return true;
                }
                if (configManager.loadAll()) {
                    plugin.getShopRegistry().reloadShops();
                    leaderboardService.start();
                    sender.sendMessage(ColorUtil.colorize(configManager.getMessage("general.reloaded")));
                } else {
                    sender.sendMessage(ColorUtil.colorize(configManager.getMessage("general.reload-failed")));
                }
                return true;
            }
            case "help" -> {
                sendHelp(sender);
                return true;
            }
            default -> {
                sender.sendMessage(ColorUtil.colorize(configManager.getMessage("general.unknown-subcommand")));
                sendHelp(sender);
                return true;
            }
        }
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(ColorUtil.colorize("&b&l=== HƯỚNG DẪN MARZSHOP ==="));
        sender.sendMessage(ColorUtil.colorize("&f/shop &7- Mở giao diện cửa hàng chính"));
        sender.sendMessage(ColorUtil.colorize("&f/shop help &7- Xem danh sách lệnh"));
        sender.sendMessage(ColorUtil.colorize("&f/shop reload &7- Tải lại cấu hình (cần quyền marzshop.reload)"));
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender,
                                                @NotNull Command command,
                                                @NotNull String label,
                                                @NotNull String[] args) {
        if (args.length == 1) {
            return List.of("help", "reload");
        }
        return List.of();
    }
}
