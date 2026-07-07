package nl.reallife.core.listeners;

import net.md_5.bungee.api.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import java.util.Set;

/**
 * Blokkeert een vaste lijst commando's voor spelers zonder OP,
 * bv. om chat-opmaak-exploits via /me te voorkomen.
 */
public class ForbiddenCommandListener implements Listener {

    private static final Set<String> VERBODEN = Set.of(
            "/minecraft:me", "/me", "/plugins", "/pl"
    );

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (player.isOp()) return;

        String bericht = event.getMessage().toLowerCase();
        String commandDeel = bericht.split(" ")[0];

        if (VERBODEN.contains(commandDeel)) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "Dit commando is niet toegestaan.");
        }
    }
}
