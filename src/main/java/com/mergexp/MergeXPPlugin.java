package com.mergexp;

import com.mergexp.command.MergeXPCommand;
import com.mergexp.inventory.gui.GUIListener;
import com.mergexp.inventory.gui.GUIManager;
import com.mergexp.listener.BottleConsumeListener;
import com.mergexp.util.ConfigManager;
import com.mergexp.util.XPBottleManager;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public class MergeXPPlugin extends JavaPlugin {
    
    private GUIManager guiManager;
    private ConfigManager configManager;
    private XPBottleManager bottleManager;
    
    @Override
    public void onEnable() {
        saveDefaultConfig();
        
        this.configManager = new ConfigManager(this);
        this.bottleManager = new XPBottleManager(this);
        this.guiManager = new GUIManager();
        
        registerCommands();
        registerListeners();
        
        getLogger().info("MergeXP has been enabled!");
    }
    
    @Override
    public void onDisable() {
        getLogger().info("MergeXP has been disabled!");
    }
    
    private void registerCommands() {
        getCommand("mergexp").setExecutor(new MergeXPCommand(this));
    }
    
    private void registerListeners() {
        Bukkit.getPluginManager().registerEvents(new GUIListener(guiManager), this);
        Bukkit.getPluginManager().registerEvents(new BottleConsumeListener(this), this);
    }
}