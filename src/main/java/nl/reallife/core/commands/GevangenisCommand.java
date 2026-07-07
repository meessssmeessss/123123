package nl.reallife.core.commands;

import net.md_5.bungee.api.ChatColor;
import nl.reallife.core.RealLifeCore;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class GevangenisCommand implements CommandExecutor {

    private final RealLifeCore plugin;

    public GevangenisCommand(RealLifeCore plugin) {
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
        if (args.length != 3) {
            agent.sendMessage(ChatColor.RED + "Gebruik: /gevangenis <celnummer> <speler> <minuten>");
            return true;
        }

        Location cel = plugin.getPoliceManager().getCel(args[0]);
        if (cel == null) {
            agent.sendMessage(ChatColor.RED + "Die cel bestaat niet. Maak 'm eerst met /maakcel.");
            return true;
        }

        Player doel = Bukkit.getPlayer(args[1]);
        if (doel == null) {
            agent.sendMessage(ChatColor.RED + "Die speler is niet online.");
            return true;
        }

        int minuten;
        try {
            minuten = Integer.parseInt(args[2]);
        } catch (NumberFormatException e) {
            agent.sendMessage(ChatColor.RED + "Ongeldig aantal minuten.");
            return true;
        }

        plugin.getPoliceManager().stuurNaarGevangenis(doel, args[0], minuten);
        agent.sendMessage(ChatColor.GRAY + doel.getName() + " is naar cel '" + args[0] + "' gestuurd voor " + minuten + " minuten.");
        doel.sendMessage(ChatColor.GRAY + "Je bent opgesloten voor " + minuten + " minuten.");
        return true;
    }
}
