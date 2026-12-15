package me.marzshop.gui.menu;

import me.marzshop.config.ConfigManager;
import me.marzshop.economy.VaultEconomyService;
import me.marzshop.shop.ShopItem;
import me.marzshop.util.ColorUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Map;

public class BuyMenu {

    private final ConfigManager configManager;
    private final VaultEconomyService economyService;

    public BuyMenu(ConfigManager configManager, VaultEconomyService economyService) {
        this.configManager = configManager;
        this.economyService = economyService;
    }

    public Inventory build(Player player, ShopItem item, int amount) {
        Inventory inv = Bukkit.createInventory(null, 27, ColorUtil.colorize("&a&lMua Vật Phẩm &8- &f" + item.getDisplayName()));

        Map<Integer, Integer> slotAmounts = Map.of(
                10, 1,
                11, 8,
                12, 16,
                13, 32,
                14, 64
        );

        for (Map.Entry<Integer, Integer> entry : slotAmounts.entrySet()) {
            int val = entry.getValue();
            ItemStack btn = new ItemStack(val == amount ? Material.CYAN_DYE : Material.LIGHT_BLUE_DYE, Math.min(64, val));
            ItemMeta meta = btn.getItemMeta();
            if (meta != null) {
                meta.displayName(ColorUtil.colorize((val == amount ? "&b&l" : "&7") + "Số lượng: " + val));
                meta.lore(List.of(ColorUtil.colorize("&7Tổng giá: &a" + economyService.format(item.getBuyPrice() * val))));
                btn.setItemMeta(meta);
            }
            inv.setItem(entry.getKey(), btn);
        }

        // Thông tin tóm tắt ở slot 4
        double totalCost = item.getBuyPrice() * amount;
        double balance = economyService.getBalance(player);
        ItemStack summary = item.createItemStack(Math.min(64, amount));
        ItemMeta sMeta = summary.getItemMeta();
        if (sMeta != null) {
            sMeta.lore(List.of(
                    ColorUtil.colorize("&7Số lượng chọn: &f" + amount),
                    ColorUtil.colorize("&7Đơn giá: &f" + economyService.format(item.getBuyPrice())),
                    ColorUtil.colorize("&7Tổng tiền: &a" + economyService.format(totalCost)),
                    ColorUtil.colorize("&7Số dư hiện tại: &e" + economyService.format(balance))
            ));
            summary.setItemMeta(sMeta);
        }
        inv.setItem(4, summary);

        inv.setItem(18, namedItem(Material.ARROW, "&c&lQuay Lại"));
        inv.setItem(22, namedItem(Material.RED_CONCRETE, "&c&lHủy Bỏ"));
        inv.setItem(24, namedItem(Material.LIME_CONCRETE, "&a&lXác Nhận Mua"));

        MainMenu.fillGlass(inv, Material.GRAY_STAINED_GLASS_PANE);
        return inv;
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
