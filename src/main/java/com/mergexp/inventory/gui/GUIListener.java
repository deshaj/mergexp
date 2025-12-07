package com.mergexp.inventory.gui;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class GUIListener implements Listener {
    private final GUIManager guiManager;
    
    public GUIListener(GUIManager guiManager) {
        this.guiManager = guiManager;
    }
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onClick(InventoryClickEvent event) {
        this.guiManager.handleClick(event);
    }
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onOpen(InventoryOpenEvent event) {
        this.guiManager.handleOpen(event);
    }
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onClose(InventoryCloseEvent event) {
        this.guiManager.handleClose(event);
    }
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onQuit(PlayerQuitEvent event) {
        this.guiManager.handlePlayerQuit(event.getPlayer());
    }
}