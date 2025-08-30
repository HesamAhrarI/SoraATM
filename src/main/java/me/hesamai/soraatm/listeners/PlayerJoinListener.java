package me.hesamai.soraatm.listeners;

import me.hesamai.soraatm.Main;
import me.hesamai.soraatm.database.Database;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.sql.SQLException;

public class PlayerJoinListener implements Listener {

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (!player.hasPlayedBefore()) {
            boolean giveMoney = Main.getInstance().getConfig().getBoolean("general.on-first-join.money", true);
            double amount = Main.getInstance().getConfig().getDouble("general.on-first-join.amount", 1000);

            if (giveMoney && amount > 0) {
                try {
                    String card = Database.getCard(player.getUniqueId().toString());
                    if (card != null) {
                        Database.depositCard(card, amount);
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}