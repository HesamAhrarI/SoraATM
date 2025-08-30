package me.hesamai.soraatm.listeners;

import me.hesamai.soraatm.database.Database;
import me.hesamai.soraatm.utils.MessageManager;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.sql.SQLException;
import java.util.UUID;

public class ChatListener implements Listener {

    private final Economy econ;

    public ChatListener(Economy econ) {
        this.econ = econ;
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent e) {
        Player player = e.getPlayer();
        UUID uuid = player.getUniqueId();
        String message = e.getMessage();

        if (ATMClickListener.waitingForDeposit.containsKey(uuid)) {
            e.setCancelled(true);
            handleDeposit(player, message);
            return;
        }

        if (ATMClickListener.waitingForWithdraw.containsKey(uuid)) {
            e.setCancelled(true);
            handleWithdraw(player, message);
            return;
        }

        if (ATMClickListener.waitingForTransfer.containsKey(uuid)) {
            e.setCancelled(true);
            handleTransferCard(player, message);
            return;
        }

        for (String key : ATMClickListener.waitingForTransferAmount.keySet()) {
            if (key.startsWith(uuid.toString() + ":")) {
                e.setCancelled(true);
                handleTransferAmount(player, message, key);
                break;
            }
        }
    }

    private void handleDeposit(Player player, String message) {
        UUID uuid = player.getUniqueId();
        double amount;

        try {
            amount = Double.parseDouble(message.replace(",", ""));
            if (amount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            player.sendMessage(MessageManager.get("invalid-number"));
            ATMClickListener.waitingForDeposit.remove(uuid);
            return;
        }

        if (econ.getBalance(player) < amount) {
            player.sendMessage(MessageManager.get("not-enough-money"));
            ATMClickListener.waitingForDeposit.remove(uuid);
            return;
        }

        try {
            String card = Database.getCard(uuid.toString());
            if (card == null) {
                player.sendMessage(MessageManager.get("no-card", player.getName()));
                ATMClickListener.waitingForDeposit.remove(uuid);
                return;
            }

            econ.withdrawPlayer(player, amount);
            Database.depositCard(card, amount);
            player.sendMessage(MessageManager.get("transfer-success")
                    .replace("%amount%", String.format("%,.0f", amount))
                    .replace("%card%", card));

        } catch (SQLException ex) {
            player.sendMessage(MessageManager.get("database-error"));
            ex.printStackTrace();
        } finally {
            ATMClickListener.waitingForDeposit.remove(uuid);
        }
    }

    private void handleWithdraw(Player player, String message) {
        UUID uuid = player.getUniqueId();
        double amount;

        try {
            amount = Double.parseDouble(message.replace(",", ""));
            if (amount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            player.sendMessage(MessageManager.get("invalid-number"));
            ATMClickListener.waitingForWithdraw.remove(uuid);
            return;
        }

        try {
            String card = Database.getCard(uuid.toString());
            if (card == null) {
                player.sendMessage(MessageManager.get("no-card", player.getName()));
                ATMClickListener.waitingForWithdraw.remove(uuid);
                return;
            }

            double cardBalance = Database.getCardBalance(card);
            if (cardBalance < amount) {
                player.sendMessage(MessageManager.get("not-enough-card-balance"));
                ATMClickListener.waitingForWithdraw.remove(uuid);
                return;
            }

            Database.withdrawCard(card, amount);
            econ.depositPlayer(player, amount);
            player.sendMessage(MessageManager.get("transfer-success")
                    .replace("%amount%", String.format("%,.0f", amount))
                    .replace("%card%", card));

        } catch (SQLException ex) {
            player.sendMessage(MessageManager.get("database-error"));
            ex.printStackTrace();
        } finally {
            ATMClickListener.waitingForWithdraw.remove(uuid);
        }
    }

    private void handleTransferCard(Player player, String message) {
        UUID uuid = player.getUniqueId();
        String targetCard = message.trim();

        if (!targetCard.matches("\\d{4} - \\d{4} - \\d{4} - \\d{4}")) {
            player.sendMessage(MessageManager.get("invalid-card-format"));
            ATMClickListener.waitingForTransfer.remove(uuid);
            return;
        }

        try {
            if (!Database.cardExists(targetCard)) {
                player.sendMessage(MessageManager.get("card-not-exist"));
                ATMClickListener.waitingForTransfer.remove(uuid);
                return;
            }

            String sourceCard = Database.getCard(uuid.toString());
            if (sourceCard.equals(targetCard)) {
                player.sendMessage(MessageManager.get("cannot-transfer-self"));
                ATMClickListener.waitingForTransfer.remove(uuid);
                return;
            }

            player.sendMessage(MessageManager.get("enter-transfer-card"));
            ATMClickListener.waitingForTransfer.remove(uuid);
            ATMClickListener.waitingForTransferAmount.put(uuid + ":" + targetCard, true);

        } catch (SQLException ex) {
            player.sendMessage(MessageManager.get("database-error"));
            ex.printStackTrace();
            ATMClickListener.waitingForTransfer.remove(uuid);
        }
    }

    private void handleTransferAmount(Player player, String message, String key) {
        UUID uuid = player.getUniqueId();
        String targetCard = key.split(":")[1];
        double amount;

        try {
            amount = Double.parseDouble(message.replace(",", ""));
            if (amount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            player.sendMessage(MessageManager.get("invalid-number"));
            ATMClickListener.waitingForTransferAmount.remove(key);
            return;
        }

        try {
            String sourceCard = Database.getCard(uuid.toString());
            if (sourceCard == null) {
                player.sendMessage(MessageManager.get("no-card", player.getName()));
                ATMClickListener.waitingForTransferAmount.remove(key);
                return;
            }

            double sourceBalance = Database.getCardBalance(sourceCard);
            if (sourceBalance < amount) {
                player.sendMessage(MessageManager.get("not-enough-card-balance"));
                ATMClickListener.waitingForTransferAmount.remove(key);
                return;
            }

            if (!Database.cardExists(targetCard)) {
                player.sendMessage(MessageManager.get("card-not-exist"));
                ATMClickListener.waitingForTransferAmount.remove(key);
                return;
            }

            Database.withdrawCard(sourceCard, amount);
            Database.depositCard(targetCard, amount);
            player.sendMessage(MessageManager.get("transfer-success")
                    .replace("%amount%", String.format("%,.0f", amount))
                    .replace("%card%", targetCard));

            String targetUUID = Database.getUUIDFromCard(targetCard);
            Player targetPlayer = Bukkit.getPlayer(targetUUID);
            if (targetPlayer != null && targetPlayer.isOnline()) {
                targetPlayer.sendMessage(MessageManager.get("receive-success")
                        .replace("%amount%", String.format("%,.0f", amount))
                        .replace("%player%", player.getName()));
            }

        } catch (SQLException ex) {
            player.sendMessage(MessageManager.get("database-error"));
            ex.printStackTrace();
        } finally {
            ATMClickListener.waitingForTransferAmount.remove(key);
        }
    }
}