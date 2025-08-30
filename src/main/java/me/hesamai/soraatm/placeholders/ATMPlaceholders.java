package me.hesamai.soraatm.placeholders;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import me.hesamai.soraatm.database.Database;
import me.hesamai.soraatm.Main;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.sql.SQLException;

public class ATMPlaceholders extends PlaceholderExpansion {

    @Override
    public @NotNull String getIdentifier() {
        return "soraatm";
    }

    @Override
    public @NotNull String getAuthor() {
        return "HesamAI";
    }

    @Override
    public @NotNull String getVersion() {
        return Main.getInstance().getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onPlaceholderRequest(Player player, @NotNull String identifier) {
        if (player == null) return "";

        try {
            switch (identifier.toLowerCase()) {
                case "balance":
                    double bal = Database.getBalance(player.getUniqueId().toString());
                    return String.format("%,.2f", bal);

                case "card":
                    String card = Database.getCard(player.getUniqueId().toString());
                    return card == null ? "NO CARD" : card;

                default:
                    return null;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "ERR";
        }
    }
}