package me.marzshop.gui.menu;

import me.marzshop.config.ConfigManager;
import me.marzshop.economy.VaultEconomyService;
import me.marzshop.shop.ShopItem;
import me.marzshop.util.ColorUtil;
import me.marzshop.util.InventoryUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class SellMenu {

    private final ConfigManager configManager;
    private final VaultEconomyService economyService;

    public SellMenu(ConfigManager configManager, VaultEconomyService economyService) {
        this.configManager = configManager;
        this.economyService = economyService;
    }

    public Inventory build(Player player, ShopItem item, int amount) {
        Inventory inv = Bukkit.createInventory(null, 27, ColorUtil.colorize("&e&lBán Vật Phẩm &8- &f" + item.getDisplayName()));
        int owned = InventoryUtil.countMatchingItems(player.getInventory(), item.createItemStack(1));

        inv.setItem(10, optionButton(Material.PAPER, 1, "&fBán 1", item.getSellPrice() * 1));
        inv.setItem(11, optionButton(Material.PAPER, 16, "&fBán 16", item.getSellPrice() * 16));
        inv.setItem(12, optionButton(Material.PAPER, 64, "&fBán 64", item.getSellPrice() * 64));
        inv.setItem(13, optionButton(Material.CHEST, Math.max(1, Math.min(64, owned)), "&eBán tối đa đang có (" + owned + ")", item.getSellPrice() * owned));

        double totalEarn = item.getSellPrice() * amount;
        ItemStack summary = item.createItemStack(Math.min(64, amount));
        ItemMeta sMeta = summary.getItemMeta();
        if (sMeta != null) {
            sMeta.lore(List.of(
                    ColorUtil.colorize("&7Đang có trong kho: &f" + owned),
                    ColorUtil.colorize("&7Số lượng bán: &f" + amount),
                    ColorUtil.colorize("&7Đơn giá bán: &e" + economyService.format(item.getSellPrice())),
                    ColorUtil.colorize("&7Tổng nhận được: &a" + economyService.format(totalEarn))
            ));
            summary.setItemMeta(sMeta);
        }
        inv.setItem(4, summary);

        inv.setItem(18, namedItem(Material.ARROW, "&c&lQuay Lại"));
        inv.setItem(22, namedItem(Material.RED_CONCRETE, "&c&lHủy Bỏ"));
        inv.setItem(24, namedItem(Material.LIME_CONCRETE, "&a&lXác Nhận Bán"));

        MainMenu.fillGlass(inv, Material.GRAY_STAINED_GLASS_PANE);
        return inv;
    }

    private ItemStack optionButton(Material mat, int visualCount, String label, double total) {
        ItemStack stack = new ItemStack(mat, Math.max(1, Math.min(64, visualCount)));
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.colorize(label));
            meta.lore(List.of(ColorUtil.colorize("&7Nhận: &a" + economyService.format(total))));
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private ItemStack namedItem(Material mat, String name) {
        ItemStack stack = new ItemStack(mat);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.colorize(name));
            stack.setItemMeta(meta);
        }
        return stack;
    }
}
