package com.mergexp.inventory.gui;

import com.mergexp.inventory.InventoryGUI;
import com.mergexp.inventory.InventoryHandler;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.Inventory;

import java.util.HashMap;
import java.util.Map;

public class GUIManager {
    private final Map<Inventory, InventoryHandler> activeInventories = new HashMap<>();
    private final Map<Player, Boolean> processingClose = new HashMap<>();
    
    public void openGUI(InventoryGUI gui, Player player) {
        this.registerHandledInventory(gui.getInventory(), gui);
        player.openInventory(gui.getInventory());
    }
    
    public void registerHandledInventory(Inventory inventory, InventoryHandler handler) {
        this.activeInventories.put(inventory, handler);
    }
    
    public void unregisterInventory(Inventory inventory) {
        this.activeInventories.remove(inventory);
    }
    
    public void handleClick(InventoryClickEvent event) {
        InventoryHandler handler = this.activeInventories.get(event.getInventory());
        if (handler != null) {
            handler.onClick(event);
        }
    }
    
    public void handleOpen(InventoryOpenEvent event) {
        InventoryHandler handler = this.activeInventories.get(event.getInventory());
        if (handler != null) {
            handler.onOpen(event);
        }
    }
    
    public void handleClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        Inventory inventory = event.getInventory();
        
        if (processingClose.getOrDefault(player, false)) {
            return;
        }
        
        processingClose.put(player, true);
        
        try {
            InventoryHandler handler = this.activeInventories.get(inventory);
            if (handler != null) {
                handler.onClose(event);
                this.unregisterInventory(inventory);
            }
        } finally {
            processingClose.remove(player);
        }
    }
    
    public void handlePlayerQuit(Player player) {
        if (player.getOpenInventory() != null) {
            Inventory topInventory = player.getOpenInventory().getTopInventory();
            if (this.activeInventories.containsKey(topInventory)) {
                player.closeInventory();
            }
        }
    }
}