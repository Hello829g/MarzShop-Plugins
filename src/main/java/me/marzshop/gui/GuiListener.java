package me.marzshop.gui;

import me.marzshop.leaderboard.LeaderboardService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class GuiListener implements Listener {

    private final GuiManager guiManager;
    private final LeaderboardService leaderboardService;

    public GuiListener(GuiManager guiManager, LeaderboardService leaderboardService) {
        this.guiManager = guiManager;
        this.leaderboardService = leaderboardService;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        leaderboardService.recordPlayer(event.getPlayer());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        guiManager.clearSession(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (!guiManager.isShopInventory(player, event.getInventory())) {
            return;
        }

        // Luôn chặn thao tác trực tiếp làm xáo trộn GUI hoặc nhân bản vật phẩm
        event.setCancelled(true);

        if (event.getClickedInventory() == null || !event.getClickedInventory().equals(event.getView().getTopInventory())) {
            return;
        }

        guiManager.handleClick(player, event.getRawSlot(), event.getClick());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (guiManager.isShopInventory(player, event.getInventory())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }
        guiManager.handleClose(player, event.getInventory());
    }
}
