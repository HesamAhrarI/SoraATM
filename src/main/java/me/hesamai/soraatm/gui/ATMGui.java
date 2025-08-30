package me.hesamai.soraatm.gui;

import me.hesamai.soraatm.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ATMGui {

    private static Main plugin;

    public static void init(Main pluginInstance) {
        plugin = pluginInstance;
    }

    public static String getGuiTitle() {
        return ChatColor.translateAlternateColorCodes('&',
                plugin.getConfig().getString("gui.display-name", "&bATM"));
    }

    public static void open(Player player) {
        String title = getGuiTitle();
        Inventory gui = Bukkit.createInventory(null, 36, title);

        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        if (fillerMeta != null) {
            fillerMeta.setDisplayName(" ");
            filler.setItemMeta(fillerMeta);
        }

        for (int i = 0; i < gui.getSize(); i++) {
            int row = i / 9;
            int col = i % 9;
            boolean isBorder = row == 0 || row == (gui.getSize() / 9 - 1) || col == 0 || col == 8;
            if (isBorder) {
                gui.setItem(i, filler);
            }
        }

        addATMItem(gui, 10, Material.GOLD_INGOT, "&aDeposit");
        addATMItem(gui, 13, Material.IRON_INGOT, "&bWithdraw");
        addATMItem(gui, 16, Material.EMERALD, "&eBalance");
        addATMItem(gui, 19, Material.DIAMOND, "&dTransfer");
        addATMItem(gui, 22, Material.NETHERITE_INGOT, "&6Information");
        addATMItem(gui, 25, Material.BOOK, "&cHelp");

        player.openInventory(gui);
    }

    private static void addATMItem(Inventory gui, int slot, Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));
            item.setItemMeta(meta);
        }
        gui.setItem(slot, item);
    }
}