package me.marzshop.gui;

import me.marzshop.MarzShop;
import me.marzshop.config.ConfigManager;
import me.marzshop.economy.VaultEconomyService;
import me.marzshop.gui.menu.*;
import me.marzshop.gui.session.GuiType;
import me.marzshop.gui.session.ShopSession;
import me.marzshop.leaderboard.LeaderboardService;
import me.marzshop.shop.ShopCategory;
import me.marzshop.shop.ShopItem;
import me.marzshop.shop.ShopRegistry;
import me.marzshop.transaction.TransactionResult;
import me.marzshop.transaction.TransactionService;
import me.marzshop.util.ColorUtil;
import me.marzshop.util.InventoryUtil;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GuiManager {

    private final MarzShop plugin;
    private final ConfigManager configManager;
    private final VaultEconomyService economyService;
    private final ShopRegistry shopRegistry;
    private final TransactionService transactionService;
    private final LeaderboardService leaderboardService;

    private final Map<UUID, ShopSession> sessions = new ConcurrentHashMap<>();
    private final Map<UUID, Inventory> activeInventories = new ConcurrentHashMap<>();

    private final MainMenu mainMenu;
    private final CategoryMenu categoryMenu;
    private final BuyMenu buyMenu;
    private final SellMenu sellMenu;
    private final LeaderboardMenu leaderboardMenu;

    public GuiManager(MarzShop plugin,
                      ConfigManager configManager,
                      VaultEconomyService economyService,
                      ShopRegistry shopRegistry,
                      TransactionService transactionService,
                      LeaderboardService leaderboardService) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.economyService = economyService;
        this.shopRegistry = shopRegistry;
        this.transactionService = transactionService;
        this.leaderboardService = leaderboardService;

        this.mainMenu = new MainMenu(configManager, economyService, shopRegistry);
        this.categoryMenu = new CategoryMenu(configManager, economyService);
        this.buyMenu = new BuyMenu(configManager, economyService);
        this.sellMenu = new SellMenu(configManager, economyService);
        this.leaderboardMenu = new LeaderboardMenu(configManager, economyService, leaderboardService);
    }

    public ShopSession getOrCreateSession(Player player) {
        return sessions.computeIfAbsent(player.getUniqueId(), ShopSession::new);
    }

    public void clearSession(UUID uuid) {
        sessions.remove(uuid);
        activeInventories.remove(uuid);
    }

    public void closeAllSessions() {
        for (UUID uuid : sessions.keySet()) {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null && p.isOnline()) {
                p.closeInventory();
            }
        }
        sessions.clear();
        activeInventories.clear();
    }

    public boolean isShopInventory(Player player, Inventory inventory) {
        Inventory current = activeInventories.get(player.getUniqueId());
        return InventoryUtil.isSameInventory(current, inventory);
    }

    public void openMainMenu(Player player) {
        ShopSession session = getOrCreateSession(player);
        session.advanceToken(GuiType.MAIN);
        Inventory inv = mainMenu.build(player);
        attachAndOpen(player, inv);
    }

    public void openCategoryMenu(Player player, ShopCategory category) {
        if (category == null) {
            return;
        }
        ShopSession session = getOrCreateSession(player);
        session.advanceToken(GuiType.CATEGORY);
        session.setSelectedCategoryId(category.getId());
        Inventory inv = categoryMenu.build(player, category);
        attachAndOpen(player, inv);
    }

    public void openBuyMenu(Player player, ShopItem item, int initialAmount) {
        if (item == null) {
            return;
        }
        ShopSession session = getOrCreateSession(player);
        session.advanceToken(GuiType.BUY);
        session.setSelectedCategoryId(item.getCategoryId());
        session.setSelectedItemId(item.getId());
        session.setSelectedAmount(Math.max(1, initialAmount));
        Inventory inv = buyMenu.build(player, item, session.getSelectedAmount());
        attachAndOpen(player, inv);
    }

    public void openSellMenu(Player player, ShopItem item, int initialAmount) {
        if (item == null) {
            return;
        }
        ShopSession session = getOrCreateSession(player);
        session.advanceToken(GuiType.SELL);
        session.setSelectedCategoryId(item.getCategoryId());
        session.setSelectedItemId(item.getId());
        session.setSelectedAmount(Math.max(1, initialAmount));
        Inventory inv = sellMenu.build(player, item, session.getSelectedAmount());
        attachAndOpen(player, inv);
    }

    public void openLeaderboardMenu(Player player) {
        ShopSession session = getOrCreateSession(player);
        session.advanceToken(GuiType.LEADERBOARD);
        Inventory inv = leaderboardMenu.build(player);
        attachAndOpen(player, inv);
    }

    private void attachAndOpen(Player player, Inventory inv) {
        activeInventories.put(player.getUniqueId(), inv);
        player.openInventory(inv);
        playSound(player, configManager.getSound("open-gui", Sound.UI_BUTTON_CLICK));
    }

    public void handleClose(Player player, Inventory closedInventory) {
        Inventory current = activeInventories.get(player.getUniqueId());
        if (InventoryUtil.isSameInventory(current, closedInventory)) {
            activeInventories.remove(player.getUniqueId());
            ShopSession session = sessions.get(player.getUniqueId());
            if (session != null) {
                session.releaseLock();
            }
        }
    }

    public void handleClick(Player player, int rawSlot, ClickType clickType) {
        ShopSession session = sessions.get(player.getUniqueId());
        if (session == null || !isShopInventory(player, player.getOpenInventory().getTopInventory())) {
            return;
        }

        // Chống click spam khi đang xử lý giao dịch
        if (!session.tryAcquireLock()) {
            return;
        }

        try {
            switch (session.getCurrentType()) {
                case MAIN -> handleMainClick(player, rawSlot);
                case CATEGORY -> handleCategoryClick(player, session, rawSlot, clickType);
                case BUY -> handleBuyClick(player, session, rawSlot);
                case SELL -> handleSellClick(player, session, rawSlot);
                case LEADERBOARD -> handleLeaderboardClick(player, rawSlot);
            }
        } finally {
            session.releaseLock();
        }
    }

    private void handleMainClick(Player player, int slot) {
        int topSlot = configManager.getGuiConfig().getInt("main-menu.top10-slot", 40);
        int closeSlot = configManager.getGuiConfig().getInt("main-menu.close-slot", 44);

        if (slot == closeSlot) {
            player.closeInventory();
            return;
        }
        if (slot == topSlot) {
            openLeaderboardMenu(player);
            return;
        }
        ShopCategory clickedCategory = shopRegistry.getCategoryBySlot(slot);
        if (clickedCategory != null) {
            openCategoryMenu(player, clickedCategory);
        }
    }

    private void handleCategoryClick(Player player, ShopSession session, int slot, ClickType clickType) {
        int backSlot = configManager.getGuiConfig().getInt("category-menu.back-slot", 45);
        if (slot == backSlot) {
            openMainMenu(player);
            return;
        }

        ShopCategory category = shopRegistry.getCategory(session.getSelectedCategoryId());
        if (category == null) {
            openMainMenu(player);
            return;
        }

        ShopItem item = category.getItemBySlot(slot);
        if (item == null) {
            return;
        }

        if (clickType == ClickType.RIGHT || clickType == ClickType.SHIFT_RIGHT) {
            if (!item.isSellable()) {
                player.sendMessage(ColorUtil.colorize(configManager.getMessage("transaction.not-sellable")));
                playSound(player, configManager.getSound("error", Sound.ENTITY_VILLAGER_NO));
                return;
            }
            openSellMenu(player, item, 1);
        } else {
            if (!item.isBuyable()) {
                player.sendMessage(ColorUtil.colorize(configManager.getMessage("transaction.not-buyable")));
                playSound(player, configManager.getSound("error", Sound.ENTITY_VILLAGER_NO));
                return;
            }
            openBuyMenu(player, item, 1);
        }
    }

    private void handleBuyClick(Player player, ShopSession session, int slot) {
        ShopCategory category = shopRegistry.getCategory(session.getSelectedCategoryId());
        ShopItem item = category != null ? category.getItemById(session.getSelectedItemId()) : null;
        if (item == null) {
            openMainMenu(player);
            return;
        }

        // Các nút chọn số lượng mặc định ở hàng trên: slot 10=1, 11=8, 12=16, 13=32, 14=64
        Map<Integer, Integer> presets = Map.of(
                10, 1,
                11, 8,
                12, 16,
                13, 32,
                14, 64
        );
        if (presets.containsKey(slot)) {
            int chosen = Math.min(presets.get(slot), configManager.getMaxCustomAmount());
            session.setSelectedAmount(chosen);
            openBuyMenu(player, item, chosen);
            return;
        }

        int confirmSlot = configManager.getGuiConfig().getInt("trade-menu.confirm-slot", 24);
        int cancelSlot = configManager.getGuiConfig().getInt("trade-menu.cancel-slot", 22);
        int backSlot = configManager.getGuiConfig().getInt("trade-menu.back-slot", 18);

        if (slot == backSlot) {
            openCategoryMenu(player, category);
        } else if (slot == cancelSlot) {
            player.closeInventory();
        } else if (slot == confirmSlot) {
            TransactionResult result = transactionService.buyItem(player, item, session.getSelectedAmount());
            player.sendMessage(ColorUtil.colorize(result.message()));
            playSound(player, configManager.getSound(result.isSuccess() ? "success" : "error",
                    result.isSuccess() ? Sound.ENTITY_EXPERIENCE_ORB_PICKUP : Sound.ENTITY_VILLAGER_NO));
            openBuyMenu(player, item, session.getSelectedAmount());
        }
    }

    private void handleSellClick(Player player, ShopSession session, int slot) {
        ShopCategory category = shopRegistry.getCategory(session.getSelectedCategoryId());
        ShopItem item = category != null ? category.getItemById(session.getSelectedItemId()) : null;
        if (item == null) {
            openMainMenu(player);
            return;
        }

        int owned = InventoryUtil.countMatchingItems(player.getInventory(), item.createItemStack(1));
        if (slot == 10) {
            session.setSelectedAmount(Math.max(1, Math.min(1, owned)));
            openSellMenu(player, item, session.getSelectedAmount());
            return;
        }
        if (slot == 11) {
            session.setSelectedAmount(Math.max(1, Math.min(16, owned)));
            openSellMenu(player, item, session.getSelectedAmount());
            return;
        }
        if (slot == 12) {
            session.setSelectedAmount(Math.max(1, Math.min(64, owned)));
            openSellMenu(player, item, session.getSelectedAmount());
            return;
        }
        if (slot == 13) {
            session.setSelectedAmount(Math.max(1, owned));
            openSellMenu(player, item, session.getSelectedAmount());
            return;
        }

        int confirmSlot = configManager.getGuiConfig().getInt("trade-menu.confirm-slot", 24);
        int cancelSlot = configManager.getGuiConfig().getInt("trade-menu.cancel-slot", 22);
        int backSlot = configManager.getGuiConfig().getInt("trade-menu.back-slot", 18);

        if (slot == backSlot) {
            openCategoryMenu(player, category);
        } else if (slot == cancelSlot) {
            player.closeInventory();
        } else if (slot == confirmSlot) {
            TransactionResult result = transactionService.sellItem(player, item, session.getSelectedAmount());
            player.sendMessage(ColorUtil.colorize(result.message()));
            playSound(player, configManager.getSound(result.isSuccess() ? "success" : "error",
                    result.isSuccess() ? Sound.ENTITY_EXPERIENCE_ORB_PICKUP : Sound.ENTITY_VILLAGER_NO));
            int newOwned = InventoryUtil.countMatchingItems(player.getInventory(), item.createItemStack(1));
            openSellMenu(player, item, Math.max(1, Math.min(session.getSelectedAmount(), newOwned)));
        }
    }

    private void handleLeaderboardClick(Player player, int slot) {
        int backSlot = configManager.getGuiConfig().getInt("leaderboard-menu.back-slot", 49);
        if (slot == backSlot) {
            openMainMenu(player);
        }
    }

    private void playSound(Player player, Sound sound) {
        if (sound != null) {
            player.playSound(player.getLocation(), sound, 0.8f, 1.0f);
        }
    }
}
