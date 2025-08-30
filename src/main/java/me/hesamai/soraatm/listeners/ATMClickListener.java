package me.hesamai.soraatm.listeners;

import me.hesamai.soraatm.gui.ATMGui;
import me.hesamai.soraatm.database.Database;
import me.hesamai.soraatm.utils.MessageManager;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.sql.SQLException;
import java.util.*;

public class ATMClickListener implements Listener {

    private final Economy econ;
    private final Random random = new Random();

    public static final Map<UUID, Boolean> waitingForDeposit = new HashMap<>();
    public static final Map<UUID, Boolean> waitingForWithdraw = new HashMap<>();
    public static final Map<UUID, Boolean> waitingForTransfer = new HashMap<>();
    public static final Map<String, Boolean> waitingForTransferAmount = new HashMap<>();

    public ATMClickListener(Economy econ) {
        this.econ = econ;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        if (!e.getView().getTitle().equals(ATMGui.getGuiTitle())) return;
        e.setCancelled(true);

        ItemStack clicked = e.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.GRAY_STAINED_GLASS_PANE) return;

        Player player = (Player) e.getWhoClicked();
        UUID uuid = player.getUniqueId();

        try {
            String card = Database.getCard(uuid.toString());

            switch (clicked.getType()) {
                case NETHERITE_INGOT:
                    if (card == null) {
                        card = generateCardNumber();
                        Database.saveCard(uuid.toString(), card);
                    }
                    player.closeInventory();
                    player.sendMessage(MessageManager.get("show-card")
                            .replace("%player%", player.getName())
                            .replace("%card%", card));
                    break;

                case GOLD_INGOT:
                    if (card == null) {
                        player.closeInventory();
                        player.sendMessage(MessageManager.get("no-card", player.getName()));
                        return;
                    }
                    player.closeInventory();
                    player.sendMessage(MessageManager.get("enter-deposit"));
                    waitingForDeposit.put(uuid, true);
                    break;

                case IRON_INGOT:
                    if (card == null) {
                        player.closeInventory();
                        player.sendMessage(MessageManager.get("no-card", player.getName()));
                        return;
                    }
                    player.closeInventory();
                    player.sendMessage(MessageManager.get("enter-withdraw"));
                    waitingForWithdraw.put(uuid, true);
                    break;

                case DIAMOND:
                    player.closeInventory();
                    player.sendMessage(MessageManager.get("enter-transfer-card"));
                    waitingForTransfer.put(uuid, true);
                    break;

                case EMERALD:
                    if (card == null) {
                        player.closeInventory();
                        player.sendMessage(MessageManager.get("no-card", player.getName()));
                        return;
                    }
                    double balance = Database.getCardBalance(card);
                    player.closeInventory();
                    player.sendMessage(MessageManager.get("current-balance")
                            .replace("%balance%", String.format("%,.0f", balance)));
                    break;

                case BOOK:
                    player.closeInventory();
                    player.sendMessage(MessageManager.get("help-message"));
                    break;
            }

        } catch (SQLException ex) {
            player.sendMessage(MessageManager.get("database-error"));
            ex.printStackTrace();
        }
    }

    private String generateCardNumber() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 16; i++) sb.append(random.nextInt(10));
        String raw = sb.toString();
        return raw.substring(0, 4) + " - " + raw.substring(4, 8) + " - " +
                raw.substring(8, 12) + " - " + raw.substring(12, 16);
    }
}