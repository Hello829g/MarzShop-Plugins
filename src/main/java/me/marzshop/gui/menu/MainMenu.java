package me.marzshop.gui.menu;

import me.marzshop.config.ConfigManager;
import me.marzshop.economy.VaultEconomyService;
import me.marzshop.shop.ShopCategory;
import me.marzshop.shop.ShopRegistry;
import me.marzshop.util.ColorUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class MainMenu {

    private final ConfigManager configManager;
    private final VaultEconomyService economyService;
    private final ShopRegistry shopRegistry;

    public MainMenu(ConfigManager configManager, VaultEconomyService economyService, ShopRegistry shopRegistry) {
        this.configManager = configManager;
        this.economyService = economyService;
        this.shopRegistry = shopRegistry;
    }

    public Inventory build(Player player) {
        int size = configManager.getGuiConfig().getInt("main-menu.size", 54);
        String title = configManager.getGuiConfig().getString("main-menu.title", "&b&lMARZSHOP &8- &7Cửa Hàng Chính");
        Inventory inv = Bukkit.createInventory(null, size, ColorUtil.colorize(title));

        fillGlass(inv, Material.LIGHT_BLUE_STAINED_GLASS_PANE);

        for (ShopCategory category : shopRegistry.getAllCategories()) {
            if (category.getSlot() >= 0 && category.getSlot() < size) {
                ItemStack icon = new ItemStack(category.getIcon());
                ItemMeta meta = icon.getItemMeta();
                if (meta != null) {
                    meta.displayName(ColorUtil.colorize(category.getTitle()));
                    List<Component> lore = new ArrayList<>(ColorUtil.colorizeList(category.getDescription()));
                    lore.add(Component.empty());
                    lore.add(ColorUtil.colorize("&eClick để xem danh mục"));
                    meta.lore(lore);
                    icon.setItemMeta(meta);
                }
                inv.setItem(category.getSlot(), icon);
            }
        }

        int topSlot = configManager.getGuiConfig().getInt("main-menu.top10-slot", 40);
        if (topSlot >= 0 && topSlot < size) {
            ItemStack topBtn = new ItemStack(Material.GOLD_INGOT);
            ItemMeta meta = topBtn.getItemMeta();
            if (meta != null) {
                meta.displayName(ColorUtil.colorize("&6&lTOP 10 ĐẠI GIA"));
                meta.lore(List.of(
                        ColorUtil.colorize("&7Xem bảng xếp hạng số dư"),
                        ColorUtil.colorize("&7Số dư của bạn: &a" + economyService.format(economyService.getBalance(player))),
                        ColorUtil.colorize("&eClick để mở TOP 10")
                ));
                topBtn.setItemMeta(meta);
            }
            inv.setItem(topSlot, topBtn);
        }

        int closeSlot = configManager.getGuiConfig().getInt("main-menu.close-slot", 44);
        if (closeSlot >= 0 && closeSlot < size) {
            ItemStack closeBtn = new ItemStack(Material.BARRIER);
            ItemMeta meta = closeBtn.getItemMeta();
            if (meta != null) {
                meta.displayName(ColorUtil.colorize("&c&lĐóng Cửa Hàng"));
                closeBtn.setItemMeta(meta);
            }
            inv.setItem(closeSlot, closeBtn);
        }

        return inv;
    }

    public static void fillGlass(Inventory inv, Material pane) {
        ItemStack glass = new ItemStack(pane);
        ItemMeta meta = glass.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.empty());
            glass.setItemMeta(meta);
        }
        for (int i = 0; i < inv.getSize(); i++) {
            if (inv.getItem(i) == null) {
                inv.setItem(i, glass);
            }
        }
    }
}
