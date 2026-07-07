package nl.reallife.core.commands;

import net.md_5.bungee.api.ChatColor;
import nl.reallife.core.RealLifeCore;
import nl.reallife.core.models.Plot;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PlotRemoveCommand implements CommandExecutor {

    private final RealLifeCore plugin;

    public PlotRemoveCommand(RealLifeCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Alleen spelers kunnen dit commando gebruiken.");
            return true;
        }
        Player player = (Player) sender;

        if (args.length != 2) {
            player.sendMessage(ChatColor.RED + "Gebruik: /plotremove <plotnaam> <speler>");
            return true;
        }

        Plot plot = plugin.getPlotManager().getPlot(args[0]);
        if (plot == null) {
            player.sendMessage(ChatColor.RED + "Dat plot bestaat niet.");
            return true;
        }

        if (!plot.getEigenaar().equals(player.getUniqueId()) && !plugin.getPermissionManager().magOfIsOp(player, "reallife.plot.beheer")) {
            player.sendMessage(ChatColor.RED + "Alleen de eigenaar van het plot kan spelers verwijderen.");
            return true;
        }

        OfflinePlayer doel = Bukkit.getOfflinePlayer(args[1]);
        plot.verwijderLid(doel.getUniqueId());
        plugin.getPlotManager().opslaan();

        player.sendMessage(ChatColor.GRAY + args[1] + " is verwijderd van plot '" + plot.getNaam() + "'.");
        return true;
    }
}
