package com.mergexp.util;

import com.cryptomorin.xseries.XMaterial;
import com.mergexp.MergeXPPlugin;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class XPBottleManager {
    
    private final MergeXPPlugin plugin;
    private final NamespacedKey mergedKey;
    
    public XPBottleManager(MergeXPPlugin plugin) {
        this.plugin = plugin;
        this.mergedKey = new NamespacedKey(plugin, "merged_amount");
    }
    
    public boolean isXPBottle(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return false;
        }
        return XMaterial.matchXMaterial(item).equals(XMaterial.EXPERIENCE_BOTTLE);
    }
    
    public int getMergedAmount(ItemStack item) {
        if (!isXPBottle(item)) {
            return 0;
        }
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return 1;
        }
        
        if (meta.getPersistentDataContainer().has(mergedKey, PersistentDataType.INTEGER)) {
            return meta.getPersistentDataContainer().get(mergedKey, PersistentDataType.INTEGER);
        }
        
        return 1;
    }
    
    public ItemStack createMergedBottle(int totalAmount) {
        ItemStack bottle = XMaterial.EXPERIENCE_BOTTLE.parseItem();
        if (bottle == null) {
            bottle = new ItemStack(Material.EXPERIENCE_BOTTLE);
        }
        
        ItemMeta meta = bottle.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(plugin.getConfigManager().getMergedBottleName(totalAmount));
            meta.setLore(plugin.getConfigManager().getMergedBottleLore(totalAmount));
            meta.getPersistentDataContainer().set(mergedKey, PersistentDataType.INTEGER, totalAmount);
            bottle.setItemMeta(meta);
        }
        
        return bottle;
    }
}