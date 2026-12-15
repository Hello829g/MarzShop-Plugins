package me.marzshop.economy;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public class VaultEconomyService {

    private final JavaPlugin plugin;
    private Economy economy;

    public VaultEconomyService(JavaPlugin plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
    }

    public boolean setupEconomy() {
        if (plugin.getServer().getPluginManager().getPlugin("Vault") == null) {
            plugin.getLogger().severe("Thiếu plugin Vault trên máy chủ.");
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = plugin.getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null || rsp.getProvider() == null) {
            plugin.getLogger().severe("Vault đã cài nhưng chưa có Economy provider nào đăng ký (hãy kiểm tra EssentialsX).");
            return false;
        }
        this.economy = rsp.getProvider();
        plugin.getLogger().info("Đã kết nối Vault Economy provider: " + this.economy.getName());
        return true;
    }

    public boolean isAvailable() {
        return economy != null;
    }

    public double getBalance(OfflinePlayer player) {
        if (!isAvailable() || player == null) {
            return 0.0;
        }
        try {
            return Math.max(0.0, economy.getBalance(player));
        } catch (Exception ex) {
            plugin.getLogger().warning("Lỗi khi đọc số dư của " + player.getUniqueId() + ": " + ex.getMessage());
            return 0.0;
        }
    }

    public boolean hasEnough(Player player, double amount) {
        if (!isAvailable() || player == null || amount <= 0.0) {
            return false;
        }
        try {
            return economy.has(player, amount);
        } catch (Exception ex) {
            plugin.getLogger().warning("Lỗi khi kiểm tra số dư của " + player.getName() + ": " + ex.getMessage());
            return false;
        }
    }

    public EconomyResponse withdraw(Player player, double amount) {
        if (!isAvailable() || player == null || amount <= 0.0) {
            return new EconomyResponse(0, 0, EconomyResponse.ResponseType.FAILURE, "Economy không khả dụng hoặc số tiền không hợp lệ.");
        }
        return economy.withdrawPlayer(player, amount);
    }

    public EconomyResponse deposit(Player player, double amount) {
        if (!isAvailable() || player == null || amount <= 0.0) {
            return new EconomyResponse(0, 0, EconomyResponse.ResponseType.FAILURE, "Economy không khả dụng hoặc số tiền không hợp lệ.");
        }
        return economy.depositPlayer(player, amount);
    }

    public String format(double amount) {
        if (!isAvailable()) {
            return String.format("%,.2f", amount);
        }
        return economy.format(amount);
    }
}
