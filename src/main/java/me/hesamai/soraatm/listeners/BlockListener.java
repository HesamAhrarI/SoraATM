package me.hesamai.soraatm.listeners;

import me.hesamai.soraatm.Main;
import me.hesamai.soraatm.gui.ATMGui;
import me.hesamai.soraatm.utils.MessageManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.block.Action;

public class BlockListener implements Listener {

    @EventHandler
    public void onBlockRightClick(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Block clickedBlock = e.getClickedBlock();
        if (clickedBlock == null) return;

        if (!Main.getInstance().getConfig().contains("blocks")) return;

        for (String key : Main.getInstance().getConfig().getConfigurationSection("blocks").getKeys(false)) {
            String path = "blocks." + key;

            Material blockType = Material.valueOf(Main.getInstance().getConfig().getString(path + ".type"));
            String worldName = Main.getInstance().getConfig().getString(path + ".world");
            int x = Main.getInstance().getConfig().getInt(path + ".x");
            int y = Main.getInstance().getConfig().getInt(path + ".y");
            int z = Main.getInstance().getConfig().getInt(path + ".z");

            Location blockLoc = new Location(Bukkit.getWorld(worldName), x, y, z);

            if (clickedBlock.getLocation().equals(blockLoc) && clickedBlock.getType() == blockType) {
                e.setCancelled(true);
                ATMGui.open(e.getPlayer());
                return;
            }
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent e) {
        Block block = e.getBlock();
        Player player = e.getPlayer();

        if (!Main.getInstance().getConfig().contains("blocks")) return;

        for (String key : Main.getInstance().getConfig().getConfigurationSection("blocks").getKeys(false)) {
            String path = "blocks." + key;

            Material blockType = Material.valueOf(Main.getInstance().getConfig().getString(path + ".type"));
            String worldName = Main.getInstance().getConfig().getString(path + ".world");
            int x = Main.getInstance().getConfig().getInt(path + ".x");
            int y = Main.getInstance().getConfig().getInt(path + ".y");
            int z = Main.getInstance().getConfig().getInt(path + ".z");

            Location blockLoc = new Location(Bukkit.getWorld(worldName), x, y, z);

            if (block.getLocation().equals(blockLoc) && block.getType() == blockType) {
                if (!player.hasPermission("soraatm.admin")) {
                    e.setCancelled(true);
                    player.sendMessage(MessageManager.get("no-permission"));
                }
                return;
            }
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent e) {
        Block block = e.getBlock();
        Player player = e.getPlayer();

        if (!Main.getInstance().getConfig().contains("blocks")) return;

        for (String key : Main.getInstance().getConfig().getConfigurationSection("blocks").getKeys(false)) {
            String path = "blocks." + key;

            Material blockType = Material.valueOf(Main.getInstance().getConfig().getString(path + ".type"));
            String worldName = Main.getInstance().getConfig().getString(path + ".world");
            int x = Main.getInstance().getConfig().getInt(path + ".x");
            int y = Main.getInstance().getConfig().getInt(path + ".y");
            int z = Main.getInstance().getConfig().getInt(path + ".z");

            Location blockLoc = new Location(Bukkit.getWorld(worldName), x, y, z);

            if (block.getLocation().equals(blockLoc) && block.getType() == blockType) {
                if (!player.hasPermission("soraatm.admin")) {
                    e.setCancelled(true);
                    player.sendMessage(MessageManager.get("no-permission"));
                }
                return;
            }
        }
    }
}