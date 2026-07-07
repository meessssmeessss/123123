package nl.reallife.core.commands;

import net.md_5.bungee.api.ChatColor;
import nl.reallife.core.RealLifeCore;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ScoreboardToggleCommand implements CommandExecutor {

    private final RealLifeCore plugin;

    public ScoreboardToggleCommand(RealLifeCore plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Alleen spelers kunnen dit commando gebruiken.");
            return true;
        }
        Player player = (Player) sender;

        boolean nuAan = plugin.getScoreboardManager().toggle(player);
        if (nuAan) {
            player.sendMessage(ChatColor.GRAY + "Het scoreboard is weer ingeschakeld.");
        } else {
            player.sendMessage(ChatColor.GRAY + "Het scoreboard is uitgeschakeld.");
        }
        return true;
    }
}
