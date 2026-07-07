package nl.reallife.core.listeners;

import net.md_5.bungee.api.ChatColor;
import nl.reallife.core.RealLifeCore;
import nl.reallife.core.models.Plot;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Container;
import org.bukkit.block.data.Openable;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerSignOpenEvent;

/**
 * Globale bouw-vergrendeling: ALLEEN OP mag blokken plaatsen/breken,
 * itemframes aanpassen of borden bewerken. Dit geldt overal, ook op
 * spelers hun eigen plot. Plots regelen uitsluitend wie deuren/kisten
 * mag openen (zie onInteractie), niet wie mag bouwen.
 */
public class PlotProtectionListener implements Listener {

    private final RealLifeCore plugin;

    public PlotProtectionListener(RealLifeCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBreek(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (!player.isOp()) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "Je mag hier niet bouwen.");
        }
    }

    @EventHandler
    public void onPlaats(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (!player.isOp()) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "Je mag hier niet bouwen.");
        }
    }

    /** Deuren/kisten blijven wel gekoppeld aan plot-lidmaatschap (geen bouw-actie, maar toegang). */
    @EventHandler
    public void onInteractie(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Block block = event.getClickedBlock();
        if (block == null) return;

        BlockState state = block.getState();
        boolean isDeurOfKist = block.getBlockData() instanceof Openable || state instanceof Container;
        if (!isDeurOfKist) return;

        Plot plot = plugin.getPlotManager().getPlotOpLocatie(block.getLocation());
        if (plot == null) return;

        Player player = event.getPlayer();
        if (!plot.magBouwen(player.getUniqueId()) && !player.isOp()) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "Je mag dit niet openen, dit is plot '" + plot.getNaam() + "'.");
        }
    }

    /** Voorkomt dat niet-OP spelers items in itemframes zetten/draaien. */
    @EventHandler
    public void onItemframeInteractie(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof ItemFrame)) return;
        Player player = event.getPlayer();
        if (!player.isOp()) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "Je mag dit itemframe niet aanpassen.");
        }
    }

    /** Voorkomt dat niet-OP spelers items uit itemframes slaan of ze stukmaken. */
    @EventHandler
    public void onItemframeSchade(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof ItemFrame)) return;
        if (!(event.getDamager() instanceof Player player)) return;
        if (!player.isOp()) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "Je mag dit itemframe niet aanpassen.");
        }
    }

    /** Voorkomt dat niet-OP spelers de tekst van bestaande borden aanpassen. */
    @EventHandler
    public void onBordOpenen(PlayerSignOpenEvent event) {
        Player player = event.getPlayer();
        if (!player.isOp()) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "Je mag dit bord niet aanpassen.");
        }
    }
}
