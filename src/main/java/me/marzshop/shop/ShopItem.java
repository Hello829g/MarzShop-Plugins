package me.marzshop.shop;

import me.marzshop.util.ColorUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class ShopItem {

    private final String id;
    private final String categoryId;
    private final Material material;
    private final int slot;
    private final double buyPrice;
    private final double sellPrice;
    private final String displayName;
    private final List<String> description;

    public ShopItem(String id,
                    String categoryId,
                    Material material,
                    int slot,
                    double buyPrice,
                    double sellPrice,
                    String displayName,
                    List<String> description) {
        this.id = id;
        this.categoryId = categoryId;
        this.material = material;
        this.slot = slot;
        this.buyPrice = buyPrice;
        this.sellPrice = sellPrice;
        this.displayName = displayName;
        this.description = description != null ? List.copyOf(description) : List.of();
    }

    public String getId() {
        return id;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public Material getMaterial() {
        return material;
    }

    public int getSlot() {
        return slot;
    }

    public double getBuyPrice() {
        return buyPrice;
    }

    public boolean isBuyable() {
        return buyPrice >= 0.0;
    }

    public double getSellPrice() {
        return sellPrice;
    }

    public boolean isSellable() {
        return sellPrice > 0.0;
    }

    public String getDisplayName() {
        return displayName;
    }

    public List<String> getDescription() {
        return description;
    }

    /**
     * Tạo ItemStack vật phẩm thuần túy dùng cho giao dịch mua/bán (không gắn lore giá của shop).
     */
    public ItemStack createItemStack(int amount) {
        ItemStack stack = new ItemStack(material, Math.max(1, amount));
        ItemMeta meta = stack.getItemMeta();
        if (meta != null && displayName != null && !displayName.isBlank()) {
            meta.displayName(ColorUtil.colorize(displayName));
            stack.setItemMeta(meta);
        }
        return stack;
    }

    /**
     * Tạo ItemStack hiển thị trong GUI danh mục kèm thông tin giá mua/bán và hướng dẫn thao tác.
     */
    public ItemStack createCatalogDisplayStack(String formattedBuy, String formattedSell, List<String> actionHints) {
        ItemStack stack = createItemStack(1);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            List<Component> lore = new ArrayList<>();
            for (String descLine : description) {
                lore.add(ColorUtil.colorize(descLine));
            }
            lore.add(Component.empty());
            lore.add(ColorUtil.colorize(buyPrice >= 0
                    ? "&aGiá mua: &f" + formattedBuy
                    : "&cKhông thể mua"));
            lore.add(ColorUtil.colorize(isSellable()
                    ? "&eGiá bán: &f" + formattedSell
                    : "&7Không thể bán"));
            if (actionHints != null && !actionHints.isEmpty()) {
                lore.add(Component.empty());
                for (String hint : actionHints) {
                    lore.add(ColorUtil.colorize(hint));
                }
            }
            meta.lore(lore);
            stack.setItemMeta(meta);
        }
        return stack;
    }
}
