package me.hesamai.soraatm;

import me.hesamai.soraatm.commands.ATMCommand;
import me.hesamai.soraatm.commands.ATMTabCompleter;
import me.hesamai.soraatm.database.Database;
import me.hesamai.soraatm.gui.ATMGui;
import me.hesamai.soraatm.listeners.*;
import me.hesamai.soraatm.placeholders.ATMPlaceholders;
import me.hesamai.soraatm.utils.MessageManager;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class Main extends JavaPlugin {

    private Economy econ;
    private static Main instance;

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) return false;
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) return false;
        econ = rsp.getProvider();
        return econ != null;
    }
    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        ATMGui.init(this);
        MessageManager.init(this);

        if (!setupEconomy()) {
            getLogger().severe("Vault not found or economy plugin missing. Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        getServer().getPluginManager().registerEvents(new GuiListener(), this);
        getServer().getPluginManager().registerEvents(new ATMClickListener(econ), this);
        getServer().getPluginManager().registerEvents(new ChatListener(econ), this);
        getServer().getPluginManager().registerEvents(new BlockListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(), this);

        try {
            Database.init(getDataFolder() + "/atm.db");
        } catch (Exception e) {
            e.printStackTrace();
            getLogger().severe("Could not connect to SQLite database!");
        }

        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new ATMPlaceholders().register();
            getLogger().info("PlaceholderAPI hook successful!");
        } else {
            getLogger().warning("PlaceholderAPI not found, placeholders disabled.");
        }

        getCommand("atm").setExecutor(new ATMCommand());
        getCommand("atm").setTabCompleter(new ATMTabCompleter());

        getLogger().info("-----------------------------------------");
        getLogger().info("     ATM Plugin Enabled Successfully!    ");
        getLogger().info("-----------------------------------------");
    }

    @Override
    public void onDisable() {
        instance = null;

        getLogger().info("-----------------------------------------");
        getLogger().info("       ATM Plugin Disabled. Goodbye!     ");
        getLogger().info("-----------------------------------------");
    }

    public static Main getInstance() {
        return instance;
    }
}