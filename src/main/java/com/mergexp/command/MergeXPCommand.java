package com.mergexp.command;

import com.mergexp.MergeXPPlugin;
import com.mergexp.inventory.impl.MergeXPGUI;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class MergeXPCommand implements CommandExecutor {
    
    private final MergeXPPlugin plugin;
    
    public MergeXPCommand(MergeXPPlugin plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by players!");
            return true;
        }
        
        Player player = (Player) sender;
        MergeXPGUI gui = new MergeXPGUI(plugin);
        plugin.getGuiManager().openGUI(gui, player);
        
        return true;
    }
}