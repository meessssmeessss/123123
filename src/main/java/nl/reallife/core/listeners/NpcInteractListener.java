package nl.reallife.core.listeners;

import net.citizensnpcs.api.event.NPCRightClickEvent;
import net.md_5.bungee.api.ChatColor;
import nl.reallife.core.RealLifeCore;
import nl.reallife.core.models.PlayerData;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

public class NpcInteractListener implements Listener {

    private static final Material VERWERKT_WIET = Material.SUGAR;
    private static final int[] VERKOOP_AANKONDIGINGEN = {20, 15, 10, 5, 4, 3, 2, 1};

    private final RealLifeCore plugin;

    public NpcInteractListener(RealLifeCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onNpcKlik(NPCRightClickEvent event) {
        String type = plugin.getNpcManager().getType(event.getNPC());
        if (type == null) return;

        Player player = event.getClicker();

        if (type.equals("wiet")) {
            startWietVerkoop(player);
        } else if (type.equals("plofkraak")) {
            startTntKoop(player);
        }
    }

    private void startWietVerkoop(Player player) {
        int aantal = telItem(player, VERWERKT_WIET);
        player.sendMessage(ChatColor.GRAY + "Je hebt " + aantal + " verwerkte wiet bij je. Typ hoeveel je wilt verkopen:");

        InputListener.vraagInvoer(player, "Typ het aantal dat je wilt verkopen:", tekst -> {
            int hoeveelheid;
            try {
                hoeveelheid = Integer.parseInt(tekst.trim());
            } catch (NumberFormatException e) {
                player.sendMessage(ChatColor.RED + "Ongeldig aantal.");
                return;
            }
            if (hoeveelheid <= 0) {
                player.sendMessage(ChatColor.RED + "Ongeldig aantal.");
                return;
            }
            if (telItem(player, VERWERKT_WIET) < hoeveelheid) {
                player.sendMessage(ChatColor.RED + "Je hebt niet genoeg verwerkte wiet om te verkopen.");
                return;
            }

            verwijderItems(player, VERWERKT_WIET, hoeveelheid);
            player.sendMessage(ChatColor.GRAY + "Verkoop gestart, dit duurt 20 seconden...");

            new BukkitRunnable() {
                int resterend = 20;

                @Override
                public void run() {
                    for (int a : VERKOOP_AANKONDIGINGEN) {
                        if (resterend == a) {
                            player.sendMessage(ChatColor.GRAY + "Nog " + ChatColor.WHITE + a + ChatColor.GRAY + " seconden...");
                            break;
                        }
                    }
                    if (resterend <= 0) {
                        int totaal = 0;
                        for (int i = 0; i < hoeveelheid; i++) {
                            totaal += plugin.getFitnessManager().willekeurig(5, 10) * 100;
                        }
                        PlayerData data = plugin.getPlayerDataManager().get(player.getUniqueId());
                        data.addSaldo(totaal);
                        player.sendMessage(ChatColor.GRAY + "Je hebt je wiet verkocht voor €" + totaal + ".");
                        cancel();
                        return;
                    }
                    resterend--;
                }
            }.runTaskTimer(plugin, 0L, 20L);
        });
    }

    private void startTntKoop(Player player) {
        player.sendMessage(ChatColor.GRAY + "1 TNT kost 20 iron_ingots. Typ hoeveel je wilt kopen:");

        InputListener.vraagInvoer(player, "Typ het aantal TNT dat je wilt kopen:", tekst -> {
            int hoeveelheid;
            try {
                hoeveelheid = Integer.parseInt(tekst.trim());
            } catch (NumberFormatException e) {
                player.sendMessage(ChatColor.RED + "Ongeldig aantal.");
                return;
            }
            if (hoeveelheid <= 0) {
                player.sendMessage(ChatColor.RED + "Ongeldig aantal.");
                return;
            }

            int nodig = hoeveelheid * 20;
            if (telItem(player, Material.IRON_INGOT) < nodig) {
                player.sendMessage(ChatColor.RED + "Je hebt niet genoeg contant geld bij je.");
                return;
            }

            verwijderItems(player, Material.IRON_INGOT, nodig);
            player.getInventory().addItem(new ItemStack(Material.TNT, hoeveelheid));
            player.sendMessage(ChatColor.GRAY + "Je hebt zojuist " + hoeveelheid + " tnt gekocht.");
        });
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
