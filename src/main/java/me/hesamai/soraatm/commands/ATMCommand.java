package me.hesamai.soraatm.commands;

import me.hesamai.soraatm.Main;
import me.hesamai.soraatm.gui.ATMGui;
import me.hesamai.soraatm.utils.MessageManager;
import me.hesamai.soraatm.database.Database;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.sql.SQLException;

public class ATMCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (args.length == 0) {
            sender.sendMessage(MessageManager.get("usage"));
            return true;
        }

        switch (args[0].toLowerCase()) {

            case "gui":
                if (!(sender instanceof Player)) {
                    sender.sendMessage(MessageManager.get("only-players"));
                    return true;
                }
                ATMGui.open((Player) sender);
                break;

            case "reload":
                if (!sender.hasPermission("soraatm.admin")) {
                    sender.sendMessage(MessageManager.get("no-permission"));
                    return true;
                }
                sender.sendMessage(MessageManager.get("reload-start"));
                sender.sendMessage(MessageManager.get("reload-success"));
                break;

            case "information":
                if (!sender.hasPermission("soraatm.admin")) {
                    sender.sendMessage(MessageManager.get("no-permission"));
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage(MessageManager.get("usage"));
                    return true;
                }

                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) {
                    sender.sendMessage(MessageManager.get("player-not-found").replace("%player%", args[1]));
                    return true;
                }

                try {
                    String card = Database.getCard(target.getUniqueId().toString());
                    if (card == null) {
                        sender.sendMessage(MessageManager.get("no-card").replace("%player%", target.getName()));
                    } else {
                        sender.sendMessage(MessageManager.get("show-players-card")
                                .replace("%player%", target.getName())
                                .replace("%card%", card));
                    }
                } catch (SQLException e) {
                    sender.sendMessage(MessageManager.get("database-error"));
                    e.printStackTrace();
                }
                break;

            case "setblock":
                if (!(sender instanceof Player)) {
                    sender.sendMessage(MessageManager.get("only-players"));
                    return true;
                }
                if (!sender.hasPermission("soraatm.admin")) {
                    sender.sendMessage(MessageManager.get("no-permission"));
                    return true;
                }

                Player p = (Player) sender;
                org.bukkit.block.Block targetBlock = p.getTargetBlockExact(5);
                if (targetBlock == null) {
                    p.sendMessage(MessageManager.get("no-target-block"));
                    return true;
                }

                org.bukkit.configuration.file.FileConfiguration cfg = Main.getInstance().getConfig();

                int nextId = 1;
                if (cfg.isConfigurationSection("blocks")) {
                    for (String key : cfg.getConfigurationSection("blocks").getKeys(false)) {
                        try {
                            int id = Integer.parseInt(key);
                            if (id >= nextId) nextId = id + 1;
                        } catch (NumberFormatException ignored) {}
                    }
                }

                cfg.set("blocks." + nextId + ".world", targetBlock.getWorld().getName());
                cfg.set("blocks." + nextId + ".x", targetBlock.getX());
                cfg.set("blocks." + nextId + ".y", targetBlock.getY());
                cfg.set("blocks." + nextId + ".z", targetBlock.getZ());
                cfg.set("blocks." + nextId + ".type", targetBlock.getType().name());

                Main.getInstance().saveConfig();
                p.sendMessage(MessageManager.get("block-set-success").replace("%id%", String.valueOf(nextId)));
                break;

            case "removeblock":
                if (!sender.hasPermission("soraatm.admin")) {
                    sender.sendMessage(MessageManager.get("no-permission"));
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage(MessageManager.get("usage"));
                    return true;
                }

                try {
                    int id = Integer.parseInt(args[1]);
                    org.bukkit.configuration.file.FileConfiguration cfgRm = Main.getInstance().getConfig();

                    if (!cfgRm.isConfigurationSection("blocks." + id)) {
                        sender.sendMessage(MessageManager.get("block-not-found").replace("%id%", args[1]));
                        return true;
                    }

                    cfgRm.set("blocks." + id, null);
                    Main.getInstance().saveConfig();
                    sender.sendMessage(MessageManager.get("block-remove-success").replace("%id%", args[1]));

                } catch (NumberFormatException e) {
                    sender.sendMessage(MessageManager.get("invalid-number"));
                }
                break;

            case "teleport":
                if (!(sender instanceof Player)) {
                    sender.sendMessage(MessageManager.get("only-players"));
                    return true;
                }
                if (!sender.hasPermission("soraatm.admin")) {
                    sender.sendMessage(MessageManager.get("no-permission"));
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage(MessageManager.get("usage"));
                    return true;
                }

                try {
                    int id = Integer.parseInt(args[1]);
                    org.bukkit.configuration.file.FileConfiguration cfgTp = Main.getInstance().getConfig();

                    if (!cfgTp.isConfigurationSection("blocks." + id)) {
                        sender.sendMessage(MessageManager.get("block-not-found").replace("%id%", args[1]));
                        return true;
                    }

                    String worldName = cfgTp.getString("blocks." + id + ".world");
                    int x = cfgTp.getInt("blocks." + id + ".x");
                    int y = cfgTp.getInt("blocks." + id + ".y");
                    int z = cfgTp.getInt("blocks." + id + ".z");

                    if (worldName == null || Bukkit.getWorld(worldName) == null) {
                        sender.sendMessage(MessageManager.get("block-not-found").replace("%id%", args[1]));
                        return true;
                    }

                    Location loc = new Location(Bukkit.getWorld(worldName), x + 0.5, y + 1, z + 0.5);
                    ((Player) sender).teleport(loc);
                    sender.sendMessage(MessageManager.get("teleport-success").replace("%id%", args[1]));

                } catch (NumberFormatException e) {
                    sender.sendMessage(MessageManager.get("invalid-number"));
                }
                break;

            default:
                sender.sendMessage(MessageManager.get("unknown-subcommand"));
                break;
        }

        return true;
    }
}