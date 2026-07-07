package nl.reallife.core.commands;

import net.md_5.bungee.api.ChatColor;
import nl.reallife.core.RealLifeCore;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SpawnPlofkraakVerkoopCommand implements CommandExecutor {

    private final RealLifeCore plugin;

    public SpawnPlofkraakVerkoopCommand(RealLifeCore plugin) {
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
        if (!plugin.getNpcManager().isCitizensBeschikbaar()) {
            player.sendMessage(ChatColor.RED + "Citizens is niet geïnstalleerd of niet actief op deze server. Installeer Citizens om NPC's te kunnen spawnen.");
            return true;
        }

        plugin.getNpcManager().spawnNpc(player.getLocation(), "&8&lTNT Verkoop", "plofkraak");
        player.sendMessage(ChatColor.GRAY + "De plofkraakverkoop-NPC is gespawnd. Stel de skin in met /npc skin <naam> terwijl je 'm geselecteerd hebt.");
        return true;
    }
}
