package nl.reallife.core.listeners;

import net.md_5.bungee.api.ChatColor;
import nl.reallife.core.RealLifeCore;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;

public class HeistListener implements Listener {

    private static final int DUUR_SECONDEN = 20;
    private static final int COOLDOWN_MINUTEN = 30;

    private final RealLifeCore plugin;
    private final Map<String, Long> cooldowns = new HashMap<>();

    public HeistListener(RealLifeCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onKlik(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getClickedBlock() == null) return;
        if (event.getClickedBlock().getType() != Material.RED_SANDSTONE_STAIRS) return;

        Player player = event.getPlayer();
        if (player.getInventory().getItemInMainHand().getType() != Material.TNT) return;

        event.setCancelled(true);

        Location blokLocatie = event.getClickedBlock().getLocation();
        String key = locatieKey(blokLocatie);

        Long cooldownTot = cooldowns.get(key);
        if (cooldownTot != null && System.currentTimeMillis() < cooldownTot) {
            long resterendMin = (cooldownTot - System.currentTimeMillis()) / 60_000L + 1;
            player.sendMessage(ChatColor.RED + "Er is net een plofkraak geweest, wacht nog " + resterendMin + " minuten.");
            return;
        }

        // 1 TNT uit de hand halen
        ItemStack hand = player.getInventory().getItemInMainHand();
        hand.setAmount(hand.getAmount() - 1);

        cooldowns.put(key, System.currentTimeMillis() + (COOLDOWN_MINUTEN * 60_000L));
        player.sendMessage(ChatColor.GRAY + "De plofkraak is begonnen...");

        new BukkitRunnable() {
            int resterend = DUUR_SECONDEN;

            @Override
            public void run() {
                if (resterend <= 0) {
                    ontplof(blokLocatie);
                    cancel();
                    return;
                }
                String tekst = ChatColor.DARK_GRAY.toString() + ChatColor.BOLD + resterend;
                for (org.bukkit.entity.Player nabij : blokLocatie.getWorld().getPlayers()) {
                    if (nabij.getLocation().distance(blokLocatie) <= 30) {
                        nabij.sendTitle(" ", tekst, 0, 25, 0);
                    }
                }
                resterend--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private void ontplof(Location locatie) {
        // Lage kracht + breakBlocks=false: explosie-effect en beperkte schade, geen blokschade.
        locatie.getWorld().createExplosion(locatie.clone().add(0.5, 0.5, 0.5), 1.5f, false, false);

        new BukkitRunnable() {
            @Override
            public void run() {
                int aantal = plugin.getFitnessManager().willekeurig(20, 40);
                Location dropLocatie = locatie.clone().add(0.5, 1, 0.5);
                dropLocatie.getWorld().dropItemNaturally(dropLocatie, new ItemStack(Material.IRON_INGOT, aantal));
            }
        }.runTaskLater(plugin, 20L);
    }

    private String locatieKey(Location loc) {
        return loc.getWorld().getName() + ":" + loc.getBlockX() + ":" + loc.getBlockY() + ":" + loc.getBlockZ();
    }
}
