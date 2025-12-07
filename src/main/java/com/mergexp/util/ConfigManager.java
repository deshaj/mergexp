package com.mergexp.util;

import com.mergexp.MergeXPPlugin;
import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;
import java.util.stream.Collectors;

@Getter
public class ConfigManager {
    
    private final MergeXPPlugin plugin;
    private final FileConfiguration config;
    
    public ConfigManager(MergeXPPlugin plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
    }
    
    public String getGUITitle() {
        return colorize(config.getString("gui.title", "&6&lMerge XP Bottles"));
    }
    
    public int getGUISize() {
        return config.getInt("gui.size", 54);
    }
    
    public String getMessage(String path) {
        return colorize(config.getString("messages." + path, ""));
    }
    
    public String getMergedBottleName(int amount) {
        return colorize(config.getString("merged-bottle.name", "&b&lMerged XP Bottle")
            .replace("%amount%", String.valueOf(amount)));
    }
    
    public List<String> getMergedBottleLore(int amount) {
        return config.getStringList("merged-bottle.lore").stream()
            .map(line -> colorize(line.replace("%amount%", String.valueOf(amount))))
            .collect(Collectors.toList());
    }
    
    public String getInfoName() {
        return colorize(config.getString("gui-items.info.name", "&e&lHow to Use"));
    }
    
    public List<String> getInfoLore() {
        return config.getStringList("gui-items.info.lore").stream()
            .map(this::colorize)
            .collect(Collectors.toList());
    }
    
    public String getBorderName() {
        return colorize(config.getString("gui-items.border.name", " "));
    }
    
    public String colorize(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}