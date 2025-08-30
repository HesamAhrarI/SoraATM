package me.hesamai.soraatm.listeners;

import me.hesamai.soraatm.gui.ATMGui;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public class GuiListener implements Listener {

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        if (!e.getView().getTitle().equals(ATMGui.getGuiTitle())) return;
        e.setCancelled(true);
    }
}