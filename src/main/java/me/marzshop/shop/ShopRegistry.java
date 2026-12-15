package me.marzshop.shop;

import me.marzshop.config.ConfigManager;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ShopRegistry {

    private final JavaPlugin plugin;
    private final ConfigManager configManager;
    private final Map<String, ShopCategory> categories = new LinkedHashMap<>();

    public ShopRegistry(JavaPlugin plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
    }

    public void reloadShops() {
        categories.clear();
        FileConfiguration shopsConfig = configManager.getShopsConfig();
        if (shopsConfig == null) {
            return;
        }
        ConfigurationSection categoriesSection = shopsConfig.getConfigurationSection("categories");
        if (categoriesSection == null) {
            plugin.getLogger().warning("Không tìm thấy mục 'categories' trong shops.yml");
            return;
        }

        for (String catId : categoriesSection.getKeys(false)) {
            ConfigurationSection catSec = categoriesSection.getConfigurationSection(catId);
            if (catSec == null) {
                continue;
            }

            String title = catSec.getString("title", "&b" + catId);
            String iconName = catSec.getString("icon", "CHEST");
            Material icon = Material.matchMaterial(iconName);
            if (icon == null || icon.isAir()) {
                plugin.getLogger().warning("Material danh mục không hợp lệ tại '" + catId + "': " + iconName + ". Dùng CHEST mặc định.");
                icon = Material.CHEST;
            }

            int slot = catSec.getInt("slot", 10);
            List<String> desc = catSec.getStringList("description");
            ShopCategory category = new ShopCategory(catId, title, icon, slot, desc);

            ConfigurationSection itemsSec = catSec.getConfigurationSection("items");
            if (itemsSec != null) {
                for (String itemId : itemsSec.getKeys(false)) {
                    ConfigurationSection itemSec = itemsSec.getConfigurationSection(itemId);
                    if (itemSec == null) {
                        continue;
                    }
                    String matName = itemSec.getString("material", "");
                    Material mat = Material.matchMaterial(matName);
                    if (mat == null || mat.isAir()) {
                        plugin.getLogger().warning("Bỏ qua vật phẩm '" + itemId + "' trong '" + catId + "' do material không hợp lệ: " + matName);
                        continue;
                    }

                    int itemSlot = itemSec.getInt("slot", 0);
                    double buyPrice = itemSec.getDouble("buy-price", -1.0);
                    double sellPrice = itemSec.getDouble("sell-price", -1.0);
                    String displayName = itemSec.getString("name", "");
                    List<String> lore = itemSec.getStringList("lore");

                    category.addItem(new ShopItem(itemId, catId, mat, itemSlot, buyPrice, sellPrice, displayName, lore));
                }
            }

            categories.put(catId, category);
        }

        plugin.getLogger().info("Đã tải " + categories.size() + " danh mục cửa hàng từ shops.yml");
    }

    public ShopCategory getCategory(String id) {
        return categories.get(id);
    }

    public ShopCategory getCategoryBySlot(int slot) {
        for (ShopCategory cat : categories.values()) {
            if (cat.getSlot() == slot) {
                return cat;
            }
        }
        return null;
    }

    public Collection<ShopCategory> getAllCategories() {
        return categories.values();
    }
}
