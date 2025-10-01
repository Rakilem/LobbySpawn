package com.rakilem;

import cn.nukkit.Player;
import cn.nukkit.command.Command;
import cn.nukkit.command.CommandSender;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerJoinEvent;
import cn.nukkit.level.Level;
import cn.nukkit.level.Location;
import cn.nukkit.plugin.PluginBase;
import cn.nukkit.utils.Config;

import java.io.File;

public class LobbySpawn extends PluginBase implements Listener {

    private Config config;

    @Override
    public void onEnable() {
        this.getLogger().info("LobbySpawn has been enabled successfully.");
        this.getServer().getPluginManager().registerEvents(this, this);

        File configFile = new File(getDataFolder(), "config.yml");
        if (!configFile.exists()) {
            saveDefaultConfig();
        }
        config = getConfig();
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        String worldName = config.getString("world", "world");
        double x = config.getDouble("x", 0.5);
        double y = config.getDouble("y", 64);
        double z = config.getDouble("z", 0.5);

        Level level = getServer().getLevelByName(worldName);
        if (level == null) {
            level = getServer().getDefaultLevel();
        }

        // Teleport only position, without rotation
        Location loc = new Location(x, y, z, level);
        player.teleport(loc);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("setlobby")) {
            if (!(sender instanceof Player)) {
                sender.sendMessage("§cThis command can only be used by a player.");
                return true;
            }

            Player player = (Player) sender;

            if (!player.isOp()) {
                player.sendMessage("§cYou don't have permission to use this command.");
                return true;
            }

            Location loc = player.getLocation();
            Level level = player.getLevel();

            config.set("world", level.getName());
            config.set("x", loc.getX());
            config.set("y", loc.getY());
            config.set("z", loc.getZ());
            config.save();

            player.sendMessage("§aLobby location saved successfully.");
            return true;
        }
        return false;
    }
}
