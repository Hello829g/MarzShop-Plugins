package me.marzshop.transaction;

import me.marzshop.config.ConfigManager;
import me.marzshop.economy.VaultEconomyService;
import me.marzshop.shop.ShopItem;
import me.marzshop.util.InventoryUtil;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class TransactionService {

    private final JavaPlugin plugin;
    private final VaultEconomyService economyService;
    private final ConfigManager configManager;

    public TransactionService(JavaPlugin plugin, VaultEconomyService economyService, ConfigManager configManager) {
        this.plugin = plugin;
        this.economyService = economyService;
        this.configManager = configManager;
    }

    public TransactionResult buyItem(Player player, ShopItem item, int amount) {
        if (player == null || !player.isOnline() || item == null) {
            return TransactionResult.fail(configManager.getMessage("transaction.invalid-session"));
        }
        int maxAmount = configManager.getMaxCustomAmount();
        if (amount <= 0 || amount > maxAmount) {
            return TransactionResult.fail(configManager.getMessage("transaction.invalid-amount")
                    .replace("%max%", String.valueOf(maxAmount)));
        }
        if (item.getBuyPrice() < 0) {
            return TransactionResult.fail(configManager.getMessage("transaction.not-buyable"));
        }

        double totalCost = item.getBuyPrice() * amount;
        if (!economyService.hasEnough(player, totalCost)) {
            return TransactionResult.fail(configManager.getMessage("transaction.insufficient-funds")
                    .replace("%cost%", economyService.format(totalCost)));
        }

        ItemStack template = item.createItemStack(1);
        if (!InventoryUtil.hasSpaceFor(player.getInventory(), template, amount)) {
            return TransactionResult.fail(configManager.getMessage("transaction.inventory-full"));
        }

        EconomyResponse withdrawResponse = economyService.withdraw(player, totalCost);
        if (!withdrawResponse.transactionSuccess()) {
            return TransactionResult.fail(configManager.getMessage("transaction.withdraw-failed")
                    .replace("%reason%", withdrawResponse.errorMessage != null ? withdrawResponse.errorMessage : "Lỗi không xác định"));
        }

        ItemStack toGive = item.createItemStack(amount);
        Map<Integer, ItemStack> leftover = player.getInventory().addItem(toGive);
        if (!leftover.isEmpty()) {
            int ungivenCount = leftover.values().stream().mapToInt(ItemStack::getAmount).sum();
            double refundAmount = item.getBuyPrice() * ungivenCount;
            economyService.deposit(player, refundAmount);
            int delivered = amount - ungivenCount;
            return TransactionResult.partial(
                    configManager.getMessage("transaction.partial-buy")
                            .replace("%amount%", String.valueOf(delivered))
                            .replace("%item%", item.getDisplayName())
                            .replace("%refund%", economyService.format(refundAmount))
            );
        }

        return TransactionResult.success(
                configManager.getMessage("transaction.buy-success")
                        .replace("%amount%", String.valueOf(amount))
                        .replace("%item%", item.getDisplayName())
                        .replace("%total%", economyService.format(totalCost))
        );
    }

    public TransactionResult sellItem(Player player, ShopItem item, int amount) {
        if (player == null || !player.isOnline() || item == null) {
            return TransactionResult.fail(configManager.getMessage("transaction.invalid-session"));
        }
        int maxAmount = configManager.getMaxCustomAmount();
        if (amount <= 0 || amount > maxAmount) {
            return TransactionResult.fail(configManager.getMessage("transaction.invalid-amount")
                    .replace("%max%", String.valueOf(maxAmount)));
        }
        if (!item.isSellable() || item.getSellPrice() <= 0) {
            return TransactionResult.fail(configManager.getMessage("transaction.not-sellable"));
        }

        ItemStack matcher = item.createItemStack(1);
        int availableCount = InventoryUtil.countMatchingItems(player.getInventory(), matcher);
        if (availableCount < amount) {
            return TransactionResult.fail(configManager.getMessage("transaction.not-enough-items")
                    .replace("%have%", String.valueOf(availableCount))
                    .replace("%need%", String.valueOf(amount)));
        }

        boolean removed = InventoryUtil.removeMatchingItems(player.getInventory(), matcher, amount);
        if (!removed) {
            return TransactionResult.fail(configManager.getMessage("transaction.remove-failed"));
        }

        double totalEarned = item.getSellPrice() * amount;
        EconomyResponse depositResponse = economyService.deposit(player, totalEarned);
        if (!depositResponse.transactionSuccess()) {
            // Hoàn trả lại vật phẩm nếu cộng tiền thất bại để không bao giờ mất đồ người chơi
            player.getInventory().addItem(item.createItemStack(amount));
            plugin.getLogger().warning("Hoàn trả vật phẩm do lỗi deposit cho " + player.getName() + ": " + depositResponse.errorMessage);
            return TransactionResult.fail(configManager.getMessage("transaction.deposit-failed"));
        }

        return TransactionResult.success(
                configManager.getMessage("transaction.sell-success")
                        .replace("%amount%", String.valueOf(amount))
                        .replace("%item%", item.getDisplayName())
                        .replace("%total%", economyService.format(totalEarned))
        );
    }
}
