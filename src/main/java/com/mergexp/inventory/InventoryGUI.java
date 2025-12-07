package com.mergexp.inventory;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public abstract class InventoryGUI implements InventoryHandler {
    private Inventory inventory;
    private final Map<Integer, InventoryButton> buttonMap = new HashMap<>();
    
    public InventoryGUI() {
    }
    
    public Inventory getInventory() {
        if (this.inventory == null) {
            this.inventory = this.createInventory();
        }
        return this.inventory;
    }
    
    public void addButton(int slot, InventoryButton button) {
        this.buttonMap.put(slot, button);
    }
    
    public void decorate(Player player) {
        this.buttonMap.forEach((slot, button) -> {
            ItemStack icon = button.getIconCreator().apply(player);
            this.getInventory().setItem(slot, icon);
        });
    }
    
    @Override
    public void onClick(InventoryClickEvent event) {
        if (event.getClickedInventory() == null) {
            event.setCancelled(true);
            return;
        }
        
        if (event.getClickedInventory().equals(this.getInventory())) {
            int slot = event.getSlot();
            InventoryButton button = this.buttonMap.get(slot);
            
            if (button != null) {
                event.setCancelled(true);
                button.getEventConsumer().accept(event);
            }
        } else {
            if (event.getClick() == ClickType.SHIFT_LEFT || event.getClick() == ClickType.SHIFT_RIGHT) {
                event.setCancelled(true);
            }
        }
    }
    
    @Override
    public void onOpen(InventoryOpenEvent event) {
        this.decorate((Player) event.getPlayer());
    }
    
    @Override
    public void onClose(InventoryCloseEvent event) {
    }
    
    protected abstract Inventory createInventory();
}