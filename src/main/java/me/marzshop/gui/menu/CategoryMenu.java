package me.marzshop.gui.menu;

import me.marzshop.config.ConfigManager;
import me.marzshop.economy.VaultEconomyService;
import me.marzshop.shop.ShopCategory;
import me.marzshop.shop.ShopItem;
import me.marzshop.util.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class CategoryMenu {

    private final ConfigManager configManager;
    private final VaultEconomyService economyService;

    public CategoryMenu(ConfigManager configManager, VaultEconomyService economyService) {
        this.configManager = configManager;
        this.economyService = economyService;
    }

    public Inventory build(Player player, ShopCategory category) {
        int size = configManager.getGuiConfig().getInt("category-menu.size", 54);
        String rawTitle = configManager.getGuiConfig().getString("category-menu.title", "&b&l%category%");
        Inventory inv = Bukkit.createInventory(null, size, ColorUtil.colorize(rawTitle.replace("%category%", category.getTitle())));

        List<String> hints = List.of(
                "&aChuột trái: &fMở giao diện mua",
                "&eChuột phải: &fMở giao diện bán"
        );

        for (ShopItem item : category.getItems()) {
            if (item.getSlot() >= 0 && item.getSlot() < size) {
                String buyStr = economyService.format(item.getBuyPrice());
                String sellStr = economyService.format(item.getSellPrice());
                inv.setItem(item.getSlot(), item.createCatalogDisplayStack(buyStr, sellStr, hints));
            }
        }

        int backSlot = configManager.getGuiConfig().getInt("category-menu.back-slot", 45);
        if (backSlot >= 0 && backSlot < size) {
            ItemStack backBtn = new ItemStack(Material.ARROW);
            ItemMeta meta = backBtn.getItemMeta();
            if (meta != null) {
                meta.displayName(ColorUtil.colorize("&c&lQuay Lại"));
                backBtn.setItemMeta(meta);
            }
            inv.setItem(backSlot, backBtn);
        }

        MainMenu.fillGlass(inv, Material.GRAY_STAINED_GLASS_PANE);
        return inv;
    }
}
