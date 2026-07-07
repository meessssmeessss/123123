package nl.reallife.core.listeners;

import net.md_5.bungee.api.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;

/**
 * Dispensers dienen als prullenbak: alles wat erin gestopt wordt, verdwijnt
 * definitief zodra het menu gesloten wordt.
 */
public class TrashListener implements Listener {

    public static final String TITEL = ChatColor.RED + "Prullenbak";

    @EventHandler
    public void onKlikDispenser(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getClickedBlock() == null) return;
        if (event.getClickedBlock().getType() != Material.DISPENSER) return;

        event.setCancelled(true);
        Player player = event.getPlayer();

        player.sendMessage(ChatColor.RED + "Dit is een prullenbak! Alles wat je hierin stopt, gaat naar de vuilnisman.");

        Inventory prullenbak = Bukkit.createInventory(null, 27, TITEL);
        player.openInventory(prullenbak);
    }

    @EventHandler
    public void onSluiten(InventoryCloseEvent event) {
        // Items simpelweg niet teruggeven: als het venster de prullenbak was,
        // is alles wat erin lag nu weg. We doen hier expres niets mee.
    }
}
