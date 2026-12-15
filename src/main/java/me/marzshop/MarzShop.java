package me.marzshop;

import me.marzshop.command.ShopCommand;
import me.marzshop.config.ConfigManager;
import me.marzshop.economy.VaultEconomyService;
import me.marzshop.gui.GuiListener;
import me.marzshop.gui.GuiManager;
import me.marzshop.leaderboard.LeaderboardService;
import me.marzshop.shop.ShopRegistry;
import me.marzshop.transaction.TransactionService;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class MarzShop extends JavaPlugin {

    private ConfigManager configManager;
    private VaultEconomyService economyService;
    private ShopRegistry shopRegistry;
    private TransactionService transactionService;
    private LeaderboardService leaderboardService;
    private GuiManager guiManager;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        if (!this.configManager.loadAll()) {
            getLogger().severe("Không thể tải cấu hình MarzShop. Vui lòng kiểm tra file YAML.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        this.economyService = new VaultEconomyService(this);
        if (!this.economyService.setupEconomy()) {
            getLogger().severe("Không tìm thấy Vault hoặc Economy provider (như EssentialsX). Tắt plugin để đảm bảo an toàn.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        this.shopRegistry = new ShopRegistry(this, this.configManager);
        this.shopRegistry.reloadShops();

        this.transactionService = new TransactionService(this, this.economyService, this.configManager);
        this.leaderboardService = new LeaderboardService(this, this.economyService, this.configManager);
        this.leaderboardService.start();

        this.guiManager = new GuiManager(this, this.configManager, this.economyService, this.shopRegistry, this.transactionService, this.leaderboardService);

        getServer().getPluginManager().registerEvents(new GuiListener(this.guiManager, this.leaderboardService), this);

        PluginCommand shopCommand = getCommand("shop");
        if (shopCommand != null) {
            ShopCommand executor = new ShopCommand(this, this.configManager, this.guiManager, this.leaderboardService);
            shopCommand.setExecutor(executor);
            shopCommand.setTabCompleter(executor);
        }

        getLogger().info("MarzShop đã khởi động thành công trên Paper " + getServer().getMinecraftVersion());
    }

    @Override
    public void onDisable() {
        if (this.leaderboardService != null) {
            this.leaderboardService.stopAndSave();
        }
        if (this.guiManager != null) {
            this.guiManager.closeAllSessions();
        }
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public VaultEconomyService getEconomyService() {
        return economyService;
    }

    public ShopRegistry getShopRegistry() {
        return shopRegistry;
    }

    public TransactionService getTransactionService() {
        return transactionService;
    }

    public LeaderboardService getLeaderboardService() {
        return leaderboardService;
    }

    public GuiManager getGuiManager() {
        return guiManager;
    }
}
