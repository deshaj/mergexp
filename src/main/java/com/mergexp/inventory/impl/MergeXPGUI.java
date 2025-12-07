package com.mergexp.inventory.impl;

import com.cryptomorin.xseries.XMaterial;
import com.mergexp.MergeXPPlugin;
import com.mergexp.inventory.InventoryButton;
import com.mergexp.inventory.InventoryGUI;
import com.mergexp.util.ItemBuilder;
import com.mergexp.util.XPBottleManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class MergeXPGUI extends InventoryGUI {
    
    private final MergeXPPlugin plugin;
    private final XPBottleManager bottleManager;
    private final List<Integer> borderSlots;
    private final List<Integer> storageSlots;
    private final Set<UUID> processedPlayers;
    
    public MergeXPGUI(MergeXPPlugin plugin) {
        this.plugin = plugin;
        this.bottleManager = new XPBottleManager(plugin);
        this.processedPlayers = new HashSet<>();
        
        this.borderSlots = Arrays.asList(
            0, 1, 2, 3, 4, 5, 6, 7, 8,
            9, 17, 18, 26, 27, 35, 36, 44,
            45, 46, 47, 48, 50, 51, 52, 53
        );
        
        this.storageSlots = new ArrayList<>();
        for (int i = 0; i < 54; i++) {
            if (!borderSlots.contains(i) && i != 49) {
                storageSlots.add(i);
            }
        }
    }
    
    @Override
    protected Inventory createInventory() {
        return Bukkit.createInventory(null, plugin.getConfigManager().getGUISize(), 
            plugin.getConfigManager().getGUITitle());
    }
    
    @Override
    public void decorate(Player player) {
        ItemStack borderItem = XMaterial.GRAY_STAINED_GLASS_PANE.parseItem();
        if (borderItem == null) {
            borderItem = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        }
        borderItem = new ItemBuilder(borderItem)
            .name(plugin.getConfigManager().getBorderName())
            .build();
        
        for (int slot : borderSlots) {
            ItemStack finalBorderItem = borderItem;
            addButton(slot, new InventoryButton()
                .creator(p -> finalBorderItem)
                .consumer(e -> {})
            );
        }
        
        ItemStack infoItem = XMaterial.BOOK.parseItem();
        if (infoItem == null) {
            infoItem = new ItemStack(Material.BOOK);
        }
        infoItem = new ItemBuilder(infoItem)
            .name(plugin.getConfigManager().getInfoName())
            .lore(plugin.getConfigManager().getInfoLore())
            .build();
        
        ItemStack finalInfoItem = infoItem;
        addButton(49, new InventoryButton()
            .creator(p -> finalInfoItem)
            .consumer(e -> {})
        );
        
        super.decorate(player);
    }
    
    @Override
    public void onClick(InventoryClickEvent event) {
        if (event.getClickedInventory() == null) {
            event.setCancelled(true);
            return;
        }
        
        if (event.getClickedInventory().equals(this.getInventory())) {
            int slot = event.getSlot();
            
            if (borderSlots.contains(slot) || slot == 49) {
                event.setCancelled(true);
                return;
            }
            
            if (!storageSlots.contains(slot)) {
                event.setCancelled(true);
                return;
            }
        } else {
            if (event.getClick() == ClickType.SHIFT_LEFT || event.getClick() == ClickType.SHIFT_RIGHT) {
                ItemStack clickedItem = event.getCurrentItem();
                if (clickedItem != null && clickedItem.getType() != Material.AIR) {
                    if (!bottleManager.isXPBottle(clickedItem)) {
                        event.setCancelled(true);
                        return;
                    }
                    
                    event.setCancelled(true);
                    
                    int amountToMove = clickedItem.getAmount();
                    ItemStack toMove = clickedItem.clone();
                    
                    for (int slot : storageSlots) {
                        if (amountToMove <= 0) break;
                        
                        ItemStack slotItem = this.getInventory().getItem(slot);
                        if (slotItem == null || slotItem.getType() == Material.AIR) {
                            ItemStack moveStack = toMove.clone();
                            moveStack.setAmount(Math.min(amountToMove, toMove.getMaxStackSize()));
                            this.getInventory().setItem(slot, moveStack);
                            amountToMove -= moveStack.getAmount();
                        } else if (slotItem.isSimilar(toMove)) {
                            int spaceLeft = toMove.getMaxStackSize() - slotItem.getAmount();
                            if (spaceLeft > 0) {
                                int addAmount = Math.min(spaceLeft, amountToMove);
                                slotItem.setAmount(slotItem.getAmount() + addAmount);
                                amountToMove -= addAmount;
                            }
                        }
                    }
                    
                    if (amountToMove < clickedItem.getAmount()) {
                        if (amountToMove > 0) {
                            clickedItem.setAmount(amountToMove);
                        } else {
                            event.getClickedInventory().setItem(event.getSlot(), null);
                        }
                    }
                }
            }
        }
    }
    
    @Override
    public void onClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        UUID playerId = player.getUniqueId();
        
        if (processedPlayers.contains(playerId)) {
            return;
        }
        
        processedPlayers.add(playerId);
        
        Inventory inventory = event.getInventory();
        
        List<ItemStack> validBottles = new ArrayList<>();
        List<ItemStack> invalidItems = new ArrayList<>();
        
        for (int slot : storageSlots) {
            ItemStack item = inventory.getItem(slot);
            if (item != null && item.getType() != Material.AIR) {
                if (bottleManager.isXPBottle(item)) {
                    validBottles.add(item.clone());
                } else {
                    invalidItems.add(item.clone());
                }
                inventory.setItem(slot, null);
            }
        }
        
        if (!invalidItems.isEmpty()) {
            returnItemsToPlayer(player, validBottles);
            returnItemsToPlayer(player, invalidItems);
            player.sendMessage(plugin.getConfigManager().getMessage("invalid-item"));
            player.sendMessage(plugin.getConfigManager().getMessage("items-returned"));
            processedPlayers.remove(playerId);
            return;
        }
        
        if (validBottles.isEmpty()) {
            player.sendMessage(plugin.getConfigManager().getMessage("no-bottles"));
            processedPlayers.remove(playerId);
            return;
        }
        
        int totalBottles = 0;
        for (ItemStack bottle : validBottles) {
            int mergedAmount = bottleManager.getMergedAmount(bottle);
            int stackSize = bottle.getAmount();
            totalBottles += mergedAmount * stackSize;
        }
        
        ItemStack mergedBottle = bottleManager.createMergedBottle(totalBottles);
        
        Map<Integer, ItemStack> leftover = player.getInventory().addItem(mergedBottle);
        if (!leftover.isEmpty()) {
            for (ItemStack item : leftover.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), item);
            }
        }
        
        player.sendMessage(plugin.getConfigManager().getMessage("success")
            .replace("%amount%", String.valueOf(totalBottles)));
        
        processedPlayers.remove(playerId);
        
        super.onClose(event);
    }
    
    private void returnItemsToPlayer(Player player, List<ItemStack> items) {
        for (ItemStack item : items) {
            Map<Integer, ItemStack> leftover = player.getInventory().addItem(item);
            if (!leftover.isEmpty()) {
                for (ItemStack drop : leftover.values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), drop);
                }
            }
        }
    }
}