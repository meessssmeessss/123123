package nl.reallife.core.commands;

import net.md_5.bungee.api.ChatColor;
import nl.reallife.core.RealLifeCore;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class MaakCelCommand implements CommandExecutor {

    private final RealLifeCore plugin;

    public MaakCelCommand(RealLifeCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Alleen spelers kunnen dit commando gebruiken.");
            return true;
        }
        Player player = (Player) sender;

        if (!player.isOp()) {
            player.sendMessage(ChatColor.RED + "Je hebt geen toestemming voor dit commando.");
            return true;
        }
        if (args.length != 1) {
            player.sendMessage(ChatColor.RED + "Gebruik: /maakcel <naam>");
            return true;
        }

        plugin.getPoliceManager().maakCel(args[0], player.getLocation());
        player.sendMessage(ChatColor.GRAY + "Cel '" + args[0] + "' is aangemaakt op je huidige locatie.");
        return true;
    }
}
