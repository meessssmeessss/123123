package nl.reallife.core.commands;

import net.md_5.bungee.api.ChatColor;
import nl.reallife.core.RealLifeCore;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class DelPermsCommand implements CommandExecutor {

    private final RealLifeCore plugin;

    public DelPermsCommand(RealLifeCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.isOp()) {
            sender.sendMessage(ChatColor.RED + "Je hebt geen toestemming voor dit commando.");
            return true;
        }
        if (args.length != 2) {
            sender.sendMessage(ChatColor.RED + "Gebruik: /delperms <groep> <speler>");
            return true;
        }

        Player doel = Bukkit.getPlayer(args[1]);
        if (doel == null) {
            sender.sendMessage(ChatColor.RED + "Die speler is niet online.");
            return true;
        }

        boolean succes = plugin.getPermissionManager().verwijderGroep(doel, args[0]);
        if (succes) {
            sender.sendMessage(ChatColor.GRAY + doel.getName() + " is verwijderd uit de groep '" + args[0] + "'.");
            doel.sendMessage(ChatColor.GRAY + "Je bent verwijderd uit de groep '" + args[0] + "'.");
        } else {
            sender.sendMessage(ChatColor.RED + doel.getName() + " zat niet in die groep.");
        }
        return true;
    }
}
