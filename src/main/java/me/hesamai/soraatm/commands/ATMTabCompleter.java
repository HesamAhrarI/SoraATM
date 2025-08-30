package me.hesamai.soraatm.commands;

import me.hesamai.soraatm.Main;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ATMTabCompleter implements TabCompleter {

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender,
                                                @NotNull Command command,
                                                @NotNull String alias,
                                                @NotNull String[] args) {

        if (args.length == 1) {
            List<String> subcommands = new ArrayList<>();
            subcommands.add("gui");
            if (sender.hasPermission("soraatm.admin")) {
                subcommands.add("reload");
                subcommands.add("information");
                subcommands.add("setblock");
                subcommands.add("removeblock");
                subcommands.add("teleport");
            }
            return filter(subcommands, args[0]);
        }

        if (args.length == 2) {
            if ("information".equalsIgnoreCase(args[0]) && sender.hasPermission("soraatm.admin")) {
                List<String> players = Bukkit.getOnlinePlayers()
                        .stream()
                        .map(Player::getName)
                        .collect(Collectors.toList());
                return filter(players, args[1]);
            }

            if ((args[0].equalsIgnoreCase("teleport") || args[0].equalsIgnoreCase("removeblock"))
                    && sender.hasPermission("soraatm.admin")) {

                FileConfiguration cfg = Main.getInstance().getConfig();
                if (cfg.isConfigurationSection("blocks")) {
                    List<String> ids = new ArrayList<>(cfg.getConfigurationSection("blocks").getKeys(false));
                    return filter(ids, args[1]);
                }
            }
        }

        return Collections.emptyList();
    }

    private List<String> filter(List<String> options, String arg) {
        String lower = arg.toLowerCase();
        List<String> result = new ArrayList<>();
        for (String s : options) {
            if (s.toLowerCase().startsWith(lower)) {
                result.add(s);
            }
        }
        return result;
    }
}