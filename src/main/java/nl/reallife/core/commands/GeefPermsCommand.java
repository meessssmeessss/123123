package nl.reallife.core.commands;

import net.md_5.bungee.api.ChatColor;
import nl.reallife.core.RealLifeCore;
import nl.reallife.core.managers.PermissionManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class GeefPermsCommand implements CommandExecutor {

    private final RealLifeCore plugin;

    public GeefPermsCommand(RealLifeCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.isOp()) {
            sender.sendMessage(ChatColor.RED + "Je hebt geen toestemming voor dit commando.");
            return true;
        }
        if (args.length != 2) {
            sender.sendMessage(ChatColor.RED + "Gebruik: /geefperms <groep> <speler>");
            sender.sendMessage(ChatColor.GRAY + "Beschikbare groepen: gemeente, staff, agent");
            return true;
        }

        if (!PermissionManager.bestaatGroep(args[0])) {
            sender.sendMessage(ChatColor.RED + "Die groep bestaat niet. Beschikbaar: gemeente, staff, agent");
            return true;
        }

        Player doel = Bukkit.getPlayer(args[1]);
        if (doel == null) {
            sender.sendMessage(ChatColor.RED + "Die speler is niet online.");
            return true;
        }

        plugin.getPermissionManager().geefGroep(doel, args[0]);
        sender.sendMessage(ChatColor.GRAY + doel.getName() + " heeft nu de groep '" + args[0] + "'.");
        doel.sendMessage(ChatColor.GRAY + "Je bent toegevoegd aan de groep '" + args[0] + "'.");
        return true;
    }
}
