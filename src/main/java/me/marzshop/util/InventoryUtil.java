package me.marzshop.util;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public final class InventoryUtil {

    private InventoryUtil() {}

    /**
     * Kiểm tra xem inventory người chơi có đủ chỗ trống để chứa chính xác amount vật phẩm giống template hay không.
     */
    public static boolean hasSpaceFor(PlayerInventory inventory, ItemStack template, int amount) {
        if (inventory == null || template == null || amount <= 0) {
            return false;
        }
        int maxStack = Math.max(1, template.getMaxStackSize());
        int remaining = amount;

        // 1. Cộng dồn vào các stack cùng loại chưa đầy
        ItemStack[] contents = inventory.getStorageContents();
        for (ItemStack slot : contents) {
            if (slot == null || slot.getType().isAir()) {
                continue;
            }
            if (slot.isSimilar(template) && slot.getAmount() < maxStack) {
                int canAdd = maxStack - slot.getAmount();
                remaining -= Math.min(canAdd, remaining);
                if (remaining <= 0) {
                    return true;
                }
            }
        }

        // 2. Dùng các ô trống trong storage (36 ô chính, không tính armor/offhand)
        for (ItemStack slot : contents) {
            if (slot == null || slot.getType().isAir()) {
                remaining -= maxStack;
                if (remaining <= 0) {
                    return true;
                }
            }
        }

        return remaining <= 0;
    }

    /**
     * Đếm tổng số vật phẩm khớp với matcher trong kho đồ của người chơi.
     */
    public static int countMatchingItems(PlayerInventory inventory, ItemStack matcher) {
        if (inventory == null || matcher == null || matcher.getType().isAir()) {
            return 0;
        }
        int total = 0;
        for (ItemStack stack : inventory.getStorageContents()) {
            if (stack != null && !stack.getType().isAir() && stack.isSimilar(matcher)) {
                total += stack.getAmount();
            }
        }
        return total;
    }

    /**
     * Xóa chính xác amount vật phẩm khớp với matcher. Trả về false nếu không đủ số lượng.
     */
    public static boolean removeMatchingItems(PlayerInventory inventory, ItemStack matcher, int amount) {
        if (inventory == null || matcher == null || matcher.getType().isAir() || amount <= 0) {
            return false;
        }
        if (countMatchingItems(inventory, matcher) < amount) {
            return false;
        }

        int toRemove = amount;
        ItemStack[] contents = inventory.getStorageContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack stack = contents[i];
            if (stack == null || stack.getType().isAir() || !stack.isSimilar(matcher)) {
                continue;
            }
            int stackAmount = stack.getAmount();
            if (stackAmount <= toRemove) {
                toRemove -= stackAmount;
                contents[i] = null;
            } else {
                stack.setAmount(stackAmount - toRemove);
                toRemove = 0;
            }
            if (toRemove <= 0) {
                break;
            }
        }
        inventory.setStorageContents(contents);
        return toRemove == 0;
    }

    public static boolean isSameInventory(Inventory a, Inventory b) {
        return a != null && b != null && a.equals(b);
    }
}
