package nl.reallife.core.listeners;

import net.md_5.bungee.api.ChatColor;
import nl.reallife.core.RealLifeCore;
import nl.reallife.core.models.PlayerData;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;

public class ConsumeListener implements Listener {

    private final RealLifeCore plugin;

    public ConsumeListener(RealLifeCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onConsume(PlayerItemConsumeEvent event) {
        ItemStack item = event.getItem();
        if (item.getType() != Material.POTION) return;
        if (!(item.getItemMeta() instanceof PotionMeta meta)) return;

        Player player = event.getPlayer();
        int max = plugin.getConfig().getInt("fitheid.max", 200);
        PlayerData data = plugin.getPlayerDataManager().get(player.getUniqueId());

        boolean isWaterbottle = meta.getAllEffects().isEmpty();

        if (isWaterbottle) {
            if (!plugin.getFitnessManager().magWaterbottleDrinken(player)) {
                event.setCancelled(true);
                player.sendMessage(ChatColor.RED + "Je hebt al genoeg gedronken.");
                return;
            }
            int winst = plugin.getFitnessManager().willekeurig(0, 2);
            data.setFitheid(data.getFitheid() + winst, max);
            plugin.getFitnessManager().updateEffecten(player, data.getFitheid(), max);
            int cooldownMinuten = plugin.getConfig().getInt("fitheid.waterbottle-cooldown-minuten", 15);
            plugin.getFitnessManager().zetWaterbottleCooldown(player, cooldownMinuten);
            if (winst > 0) {
                player.sendMessage(ChatColor.GRAY + "Je hebt water gedronken, je fitheid is met " + winst + " punten gestegen. (" + data.getFitheid() + "/" + max + ")");
            }
        } else {
            int verlies = plugin.getFitnessManager().willekeurig(0, 2);
            if (verlies > 0) {
                data.setFitheid(data.getFitheid() - verlies, max);
                plugin.getFitnessManager().updateEffecten(player, data.getFitheid(), max);
                player.sendMessage(ChatColor.GRAY + "Je hebt een speciale drank genomen, hierdoor is je fitheid met " + verlies + " gezakt.");
            }
        }
    }
}
