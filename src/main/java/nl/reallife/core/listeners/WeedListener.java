package nl.reallife.core.listeners;

import net.md_5.bungee.api.ChatColor;
import nl.reallife.core.RealLifeCore;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class WeedListener implements Listener {

    private static final Material WIET_PLANT = Material.LARGE_FERN;
    private static final Material GROEI_ONDERGROND = Material.GRASS_BLOCK;
    private static final Material VERWERK_BLOK = Material.SPRUCE_PRESSURE_PLATE;
    private static final Material RUW_PRODUCT = Material.GREEN_DYE;
    private static final Material VERWERKT_PRODUCT = Material.SUGAR; // "Wiet"
    private static final int[] AANKONDIGINGEN_OOGST = {15, 5, 4, 3, 2, 1};
    private static final int[] AANKONDIGINGEN_VERWERK = {15, 10, 5, 4, 3, 2, 1};

    private final RealLifeCore plugin;
    private final Set<UUID> bezigMetOogsten = new HashSet<>();
    private final Set<UUID> bezigMetVerwerken = new HashSet<>();

    public WeedListener(RealLifeCore plugin) {
        this.plugin = plugin;
    }

    /** Iedereen mag de wietplant neerzetten op gras, ondanks de algemene bouw-vergrendeling. */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlaatsen(BlockPlaceEvent event) {
        if (event.getBlock().getType() != WIET_PLANT) return;
        if (event.getBlockPlaced().getRelative(0, -1, 0).getType() != GROEI_ONDERGROND
                && event.getBlockAgainst().getType() != GROEI_ONDERGROND) {
            return;
        }
        event.setCancelled(false);
    }

    @EventHandler
    public void onInteractie(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getClickedBlock() == null) return;

        Material type = event.getClickedBlock().getType();
        Player player = event.getPlayer();

        if (type == WIET_PLANT) {
            oogst(player);
        } else if (type == VERWERK_BLOK) {
            verwerk(player);
        }
    }

    private void oogst(Player player) {
        if (bezigMetOogsten.contains(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "Je bent al aan het oogsten.");
            return;
        }
        bezigMetOogsten.add(player.getUniqueId());
        player.sendMessage(ChatColor.GRAY + "Je begint met oogsten...");

        new BukkitRunnable() {
            int resterend = 15;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    bezigMetOogsten.remove(player.getUniqueId());
                    cancel();
                    return;
                }
                for (int a : AANKONDIGINGEN_OOGST) {
                    if (resterend == a) {
                        player.sendMessage(ChatColor.GRAY + "Nog " + ChatColor.WHITE + a + ChatColor.GRAY + " seconden oogsten...");
                        break;
                    }
                }
                if (resterend <= 0) {
                    bezigMetOogsten.remove(player.getUniqueId());
                    player.getInventory().addItem(new ItemStack(RUW_PRODUCT, 1));
                    player.sendMessage(ChatColor.GRAY + "Je hebt geoogst! Je hebt 1 " + RUW_PRODUCT.name() + " ontvangen.");
                    cancel();
                    return;
                }
                resterend--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private void verwerk(Player player) {
        if (bezigMetVerwerken.contains(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "Je bent al aan het verwerken.");
            return;
        }

        int aanwezig = telItem(player, RUW_PRODUCT);
        if (aanwezig < 5) {
            player.sendMessage(ChatColor.RED + "Je hebt niet genoeg om te verwerken (5 nodig).");
            return;
        }

        verwijderItems(player, RUW_PRODUCT, 5);
        bezigMetVerwerken.add(player.getUniqueId());
        player.sendMessage(ChatColor.GRAY + "Je begint met verwerken...");

        new BukkitRunnable() {
            int resterend = 15;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    bezigMetVerwerken.remove(player.getUniqueId());
                    cancel();
                    return;
                }
                for (int a : AANKONDIGINGEN_VERWERK) {
                    if (resterend == a) {
                        player.sendMessage(ChatColor.GRAY + "Nog " + ChatColor.WHITE + a + ChatColor.GRAY + " seconden verwerken...");
                        break;
                    }
                }
                if (resterend <= 0) {
                    bezigMetVerwerken.remove(player.getUniqueId());
                    player.getInventory().addItem(new ItemStack(VERWERKT_PRODUCT, 1));
                    player.sendMessage(ChatColor.GRAY + "Je hebt 1 Wiet ontvangen.");
                    cancel();
                    return;
                }
                resterend--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private int telItem(Player player, Material materiaal) {
        int aantal = 0;
        for (ItemStack stack : player.getInventory().getContents()) {
            if (stack != null && stack.getType() == materiaal) {
                aantal += stack.getAmount();
            }
        }
        return aantal;
    }

    private void verwijderItems(Player player, Material materiaal, int aantal) {
        int resterend = aantal;
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length && resterend > 0; i++) {
            ItemStack stack = contents[i];
            if (stack != null && stack.getType() == materiaal) {
                int afhalen = Math.min(stack.getAmount(), resterend);
                stack.setAmount(stack.getAmount() - afhalen);
                resterend -= afhalen;
                player.getInventory().setItem(i, stack.getAmount() <= 0 ? null : stack);
            }
        }
    }
}
