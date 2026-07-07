package nl.reallife.core.commands;

import net.md_5.bungee.api.ChatColor;
import nl.reallife.core.RealLifeCore;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class HandboeiCommand implements CommandExecutor {

    private final RealLifeCore plugin;

    public HandboeiCommand(RealLifeCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Alleen spelers kunnen dit commando gebruiken.");
            return true;
        }
        Player agent = (Player) sender;

        if (!plugin.getPermissionManager().magOfIsOp(agent, "reallife.politie")) {
            agent.sendMessage(ChatColor.RED + "Je hebt geen toestemming voor dit commando.");
            return true;
        }
        if (args.length != 1) {
            agent.sendMessage(ChatColor.RED + "Gebruik: /handboei <speler>");
            return true;
        }

        Player doel = Bukkit.getPlayer(args[0]);
        if (doel == null) {
            agent.sendMessage(ChatColor.RED + "Die speler is niet online.");
            return true;
        }
        if (doel.getLocation().distance(agent.getLocation()) > 5) {
            agent.sendMessage(ChatColor.RED + "Die speler staat niet binnen 5 blokken van je.");
            return true;
        }

        if (plugin.getPoliceManager().isGeboeid(doel.getUniqueId())) {
            plugin.getPoliceManager().ontboei(doel);
            agent.sendMessage(ChatColor.GRAY + doel.getName() + " is losgemaakt.");
            doel.sendMessage(ChatColor.GRAY + "Je bent losgemaakt.");
        } else {
            plugin.getPoliceManager().boei(doel);
            agent.sendMessage(ChatColor.GRAY + doel.getName() + " is geboeid.");
            doel.sendMessage(ChatColor.GRAY + "Je bent geboeid door " + agent.getName() + ".");
        }
        return true;
    }
}
