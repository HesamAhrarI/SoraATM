package me.hesamai.soraatm.utils;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class MessageManager {

    private static FileConfiguration messages;
    private static File file;

    private static String prefix = "";

    public static void init(JavaPlugin plugin) {
        file = new File(plugin.getDataFolder(), "messages.yml");

        if (!file.exists()) {
            plugin.saveResource("messages.yml", false);
        }

        messages = YamlConfiguration.loadConfiguration(file);

        prefix = messages.getString("prefix", "&8[&bSoraATM&8]&r ");
        prefix = ChatColor.translateAlternateColorCodes('&', prefix);
    }

    public static void reload() {
        messages = YamlConfiguration.loadConfiguration(file);
        prefix = messages.getString("prefix", "&8[&bSoraATM&8]&r ");
        prefix = ChatColor.translateAlternateColorCodes('&', prefix);
    }

    public static String get(String path) {
        String msg = messages.getString(path, "&cMissing message: " + path);
        msg = msg.replace("%prefix%", prefix);
        return ChatColor.translateAlternateColorCodes('&', msg);
    }

    public static String get(String path, String playerName) {
        String msg = get(path);
        return msg.replace("%player%", playerName);
    }
}