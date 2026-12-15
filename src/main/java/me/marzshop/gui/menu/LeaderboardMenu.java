package me.marzshop.gui.menu;

import me.marzshop.config.ConfigManager;
import me.marzshop.economy.VaultEconomyService;
import me.marzshop.leaderboard.LeaderboardService;
import me.marzshop.util.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class LeaderboardMenu {

    private final ConfigManager configManager;
    private final VaultEconomyService economyService;
    private final LeaderboardService leaderboardService;

    public LeaderboardMenu(ConfigManager configManager,
                           VaultEconomyService economyService,
                           LeaderboardService leaderboardService) {
        this.configManager = configManager;
        this.economyService = economyService;
        this.leaderboardService = leaderboardService;
    }

    public Inventory build(Player viewer) {
        Inventory inv = Bukkit.createInventory(null, 54, ColorUtil.colorize("&6&lTOP 10 NGƯỜI CHƠI GIÀU NHẤT"));
        List<LeaderboardService.LeaderboardEntry> entries = leaderboardService.getTopTen();

        int[] slots = {10, 11, 12, 13, 14, 15, 16, 20, 21, 22};
        for (int i = 0; i < entries.size() && i < slots.length; i++) {
            LeaderboardService.LeaderboardEntry entry = entries.get(i);
            Material medal = switch (entry.rank()) {
                case 1 -> Material.DIAMOND_BLOCK;
                case 2 -> Material.GOLD_BLOCK;
                case 3 -> Material.IRON_BLOCK;
                default -> Material.PLAYER_HEAD;
            };

            ItemStack stack = new ItemStack(medal);
            ItemMeta meta = stack.getItemMeta();
            if (meta != null) {
                meta.displayName(ColorUtil.colorize("&e#" + entry.rank() + " &f" + entry.name()));
                meta.lore(List.of(
                        ColorUtil.colorize("&7Số dư: &a" + economyService.format(entry.balance())),
                        ColorUtil.colorize("&8Hỗ trợ cả người chơi offline")
                ));
                stack.setItemMeta(meta);
            }
            inv.setItem(slots[i], stack);
        }

        ItemStack backBtn = new ItemStack(Material.ARROW);
        ItemMeta backMeta = backBtn.getItemMeta();
        if (backMeta != null) {
            backMeta.displayName(ColorUtil.colorize("&c&lQuay Lại"));
            backBtn.setItemMeta(backMeta);
        }
        inv.setItem(49, backBtn);

        MainMenu.fillGlass(inv, Material.LIGHT_BLUE_STAINED_GLASS_PANE);
        return inv;
    }
}
