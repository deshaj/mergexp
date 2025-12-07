package com.mergexp.listener;

import com.mergexp.MergeXPPlugin;
import com.mergexp.util.XPBottleManager;
import org.bukkit.entity.Player;
import org.bukkit.entity.ThrownExpBottle;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ExpBottleEvent;
import org.bukkit.inventory.ItemStack;

public class BottleConsumeListener implements Listener {
    
    private final MergeXPPlugin plugin;
    private final XPBottleManager bottleManager;
    
    public BottleConsumeListener(MergeXPPlugin plugin) {
        this.plugin = plugin;
        this.bottleManager = plugin.getBottleManager();
    }
    
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onExpBottleBreak(ExpBottleEvent event) {
        ThrownExpBottle bottle = event.getEntity();
        
        if (!(bottle.getShooter() instanceof Player)) {
            return;
        }
        
        Player player = (Player) bottle.getShooter();
        ItemStack item = player.getInventory().getItemInMainHand();
        
        if (!bottleManager.isXPBottle(item)) {
            item = player.getInventory().getItemInOffHand();
        }
        
        if (!bottleManager.isXPBottle(item)) {
            return;
        }
        
        int mergedAmount = bottleManager.getMergedAmount(item);
        
        if (mergedAmount > 1) {
            event.setExperience(0);
            event.setShowEffect(true);
            
            int xpPerBottle = getXPPerBottle();
            int totalXP = xpPerBottle * mergedAmount;
            
            player.giveExp(totalXP);
        }
    }
    
    private int getXPPerBottle() {
        return plugin.getConfig().getInt("xp-per-bottle", 7);
    }
}