package nl.reallife.core.commands;

import net.md_5.bungee.api.ChatColor;
import nl.reallife.core.RealLifeCore;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class PlotDeleteCommand implements CommandExecutor {

    private final RealLifeCore plugin;

    public PlotDeleteCommand(RealLifeCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.isOp()) {
            sender.sendMessage(ChatColor.RED + "Je hebt geen toestemming voor dit commando.");
            return true;
        }
        if (args.length != 1) {
            sender.sendMessage(ChatColor.RED + "Gebruik: /plotdelete <plotnaam>");
            return true;
        }

        boolean succes = plugin.getPlotManager().verwijderPlot(args[0]);
        if (succes) {
            sender.sendMessage(ChatColor.GRAY + "Plot '" + args[0] + "' is volledig verwijderd.");
        } else {
            sender.sendMessage(ChatColor.RED + "Dat plot bestaat niet.");
        }
        return true;
    }
}
