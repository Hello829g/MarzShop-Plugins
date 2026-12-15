package me.marzshop.shop;

import org.bukkit.Material;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class ShopCategory {

    private final String id;
    private final String title;
    private final Material icon;
    private final int slot;
    private final java.util.List<String> description;
    private final Map<String, ShopItem> itemsById = new LinkedHashMap<>();
    private final Map<Integer, ShopItem> itemsBySlot = new LinkedHashMap<>();

    public ShopCategory(String id, String title, Material icon, int slot, java.util.List<String> description) {
        this.id = id;
        this.title = title;
        this.icon = icon;
        this.slot = slot;
        this.description = description != null ? java.util.List.copyOf(description) : java.util.List.of();
    }

    public void addItem(ShopItem item) {
        itemsById.put(item.getId(), item);
        itemsBySlot.put(item.getSlot(), item);
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Material getIcon() {
        return icon;
    }

    public int getSlot() {
        return slot;
    }

    public java.util.List<String> getDescription() {
        return description;
    }

    public ShopItem getItemById(String id) {
        return itemsById.get(id);
    }

    public ShopItem getItemBySlot(int slot) {
        return itemsBySlot.get(slot);
    }

    public Collection<ShopItem> getItems() {
        return itemsById.values();
    }
}
