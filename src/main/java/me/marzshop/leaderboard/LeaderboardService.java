package me.marzshop.leaderboard;

import me.marzshop.config.ConfigManager;
import me.marzshop.economy.VaultEconomyService;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

public class LeaderboardService {

    public record LeaderboardEntry(int rank, UUID uuid, String name, double balance) {}

    private final JavaPlugin plugin;
    private final VaultEconomyService economyService;
    private final ConfigManager configManager;
    private final Map<UUID, String> knownPlayers = new ConcurrentHashMap<>();
    private final AtomicReference<List<LeaderboardEntry>> topTenCache = new AtomicReference<>(List.of());
    private final File cacheFile;
    private BukkitTask refreshTask;

    public LeaderboardService(JavaPlugin plugin, VaultEconomyService economyService, ConfigManager configManager) {
        this.plugin = plugin;
        this.economyService = economyService;
        this.configManager = configManager;
        this.cacheFile = new File(plugin.getDataFolder(), "leaderboard-cache.yml");
        loadKnownPlayersFromCache();
        seedKnownPlayersFromServer();
    }

    public void recordPlayer(Player player) {
        if (player != null) {
            knownPlayers.put(player.getUniqueId(), player.getName());
        }
    }

    public void start() {
        stopTaskOnly();
        long intervalTicks = Math.max(20L, configManager.getLeaderboardIntervalSeconds() * 20L);
        refreshNow();
        this.refreshTask = Bukkit.getScheduler().runTaskTimer(plugin, this::refreshNow, intervalTicks, intervalTicks);
    }

    public void stopTaskOnly() {
        if (this.refreshTask != null) {
            this.refreshTask.cancel();
            this.refreshTask = null;
        }
    }

    public void stopAndSave() {
        stopTaskOnly();
        saveKnownPlayersToCache();
    }

    public void refreshNow() {
        if (!economyService.isAvailable()) {
            return;
        }

        List> candidates = new ArrayList<>(knownPlayers.entrySet());
        List<LeaderboardEntry> computed = new ArrayList<>(candidates.size());

        for (Map.Entry<UUID, String> entry : candidates) {
            OfflinePlayer offline = Bukkit.getOfflinePlayer(entry.getKey());
            String name = offline.getName() != null ? offline.getName() : entry.getValue();
            double balance = economyService.getBalance(offline);
            computed.add(new LeaderboardEntry(0, entry.getKey(), name, balance));
        }

        computed.sort(Comparator.comparingDouble(LeaderboardEntry::balance).reversed());

        int limit = Math.min(10, computed.size());
        List<LeaderboardEntry> ranked = new ArrayList<>(limit);
        for (int i = 0; i < limit; i++) {
            LeaderboardEntry raw = computed.get(i);
            ranked.add(new LeaderboardEntry(i + 1, raw.uuid(), raw.name(), raw.balance()));
        }

        topTenCache.set(List.copyOf(ranked));
    }

    public List<LeaderboardEntry> getTopTen() {
        return topTenCache.get();
    }

    private void seedKnownPlayersFromServer() {
        for (OfflinePlayer op : Bukkit.getOfflinePlayers()) {
            if (op.getUniqueId() != null) {
                String name = op.getName() != null ? op.getName() : op.getUniqueId().toString().substring(0, 8);
                knownPlayers.putIfAbsent(op.getUniqueId(), name);
            }
        }
    }

    private void loadKnownPlayersFromCache() {
        if (!cacheFile.exists()) {
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(cacheFile);
        for (String key : yaml.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                String name = yaml.getString(key, uuid.toString().substring(0, 8));
                knownPlayers.put(uuid, name);
            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("Bỏ qua UUID không hợp lệ trong leaderboard-cache.yml: " + key);
            }
        }
    }

    private void saveKnownPlayersToCache() {
        YamlConfiguration yaml = new YamlConfiguration();
        for (Map.Entry<UUID, String> entry : knownPlayers.entrySet()) {
            yaml.set(entry.getKey().toString(), entry.getValue());
        }
        try {
            if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
                return;
            }
            yaml.save(cacheFile);
        } catch (IOException ex) {
            plugin.getLogger().warning("Không thể lưu leaderboard-cache.yml: " + ex.getMessage());
        }
    }
}
