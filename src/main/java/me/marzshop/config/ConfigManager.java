package me.marzshop.config;

import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class ConfigManager {

    private final JavaPlugin plugin;
    private FileConfiguration config;
    private FileConfiguration shopsConfig;
    private FileConfiguration messagesConfig;
    private FileConfiguration guiConfig;
    private FileConfiguration leaderboardConfig;

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean loadAll() {
        try {
            if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
                plugin.getLogger().severe("Không thể tạo thư mục dữ liệu plugin.");
                return false;
            }

            this.config = loadOrSave("config.yml");
            this.shopsConfig = loadOrSave("shops.yml");
            this.messagesConfig = loadOrSave("messages.yml");
            this.guiConfig = loadOrSave("gui.yml");
            this.leaderboardConfig = loadOrSave("leaderboard.yml");

            validateValues();
            return true;
        } catch (Exception ex) {
            plugin.getLogger().severe("Lỗi khi đọc file cấu hình: " + ex.getMessage());
            return false;
        }
    }

    private FileConfiguration loadOrSave(String fileName) throws IOException {
        File file = new File(plugin.getDataFolder(), fileName);
        if (!file.exists()) {
            plugin.saveResource(fileName, false);
        }
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.load(file);
        return yaml;
    }

    private void validateValues() {
        if (config.getInt("max-custom-amount", 512) <= 0) {
            plugin.getLogger().warning("max-custom-amount <= 0 trong config.yml, đặt lại thành 512.");
            config.set("max-custom-amount", 512);
        }
        if (leaderboardConfig.getLong("update-interval-seconds", 60L) < 5L) {
            plugin.getLogger().warning("update-interval-seconds < 5 trong leaderboard.yml, đặt lại thành 5.");
            leaderboardConfig.set("update-interval-seconds", 5L);
        }
    }

    public FileConfiguration getShopsConfig() {
        return shopsConfig;
    }

    public FileConfiguration getGuiConfig() {
        return guiConfig;
    }

    public FileConfiguration getLeaderboardConfig() {
        return leaderboardConfig;
    }

    public int getMaxCustomAmount() {
        return config.getInt("max-custom-amount", 512);
    }

    public List<Integer> getPresetBuyAmounts() {
        List<Integer> list = config.getIntegerList("default-buy-amounts");
        return list.isEmpty() ? List.of(1, 8, 16, 32, 64) : list;
    }

    public long getLeaderboardIntervalSeconds() {
        return leaderboardConfig.getLong("update-interval-seconds", 60L);
    }

    public String getMessage(String path) {
        String prefix = messagesConfig != null ? messagesConfig.getString("prefix", "&b[MarzShop] &r") : "&b[MarzShop] &r";
        String raw = messagesConfig != null ? messagesConfig.getString(path, "&cThiếu thông báo: " + path) : path;
        return prefix + raw;
    }

    public String getRawMessage(String path) {
        return messagesConfig != null ? messagesConfig.getString(path, path) : path;
    }

    public Sound getSound(String key, Sound fallback) {
        if (config == null) {
            return fallback;
        }
        String name = config.getString("sounds." + key, "");
        if (name == null || name.isBlank()) {
            return fallback;
        }
        try {
            return Sound.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return fallback;
        }
    }
}
