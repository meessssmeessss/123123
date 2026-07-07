package nl.reallife.core.managers;

import net.md_5.bungee.api.ChatColor;
import nl.reallife.core.RealLifeCore;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class PoliceManager {

    private final RealLifeCore plugin;
    private final File cellenBestand;
    private final Map<String, Location> cellen = new HashMap<>();
    private final Set<UUID> geboeid = new HashSet<>();
    private final Map<UUID, BukkitRunnable> actieveStraffen = new HashMap<>();

    private static final double NORMALE_SNELHEID = 0.1;
    private static final double GEBOEID_SNELHEID = 0.04;

    public PoliceManager(RealLifeCore plugin) {
        this.plugin = plugin;
        this.cellenBestand = new File(plugin.getDataFolder(), "cellen.yml");
        laden();
    }

    // ---------- Handboeien ----------

    public boolean isGeboeid(UUID uuid) {
        return geboeid.contains(uuid);
    }

    public void boei(Player speler) {
        geboeid.add(speler.getUniqueId());
        var attribuut = speler.getAttribute(Attribute.MOVEMENT_SPEED);
        if (attribuut != null) attribuut.setBaseValue(GEBOEID_SNELHEID);
    }

    public void ontboei(Player speler) {
        geboeid.remove(speler.getUniqueId());
        var attribuut = speler.getAttribute(Attribute.MOVEMENT_SPEED);
        if (attribuut != null) attribuut.setBaseValue(NORMALE_SNELHEID);
    }

    // ---------- Cellen ----------

    public void maakCel(String naam, Location locatie) {
        cellen.put(naam.toLowerCase(), locatie);
        opslaan();
    }

    public Location getCel(String naam) {
        return cellen.get(naam.toLowerCase());
    }

    // ---------- Gevangenisstraf ----------

    public boolean isInGevangenis(UUID uuid) {
        return actieveStraffen.containsKey(uuid);
    }

    public void stuurNaarGevangenis(Player speler, String celNaam, int minuten) {
        Location cel = getCel(celNaam);
        if (cel == null) return;

        // Bestaande straf annuleren indien van toepassing
        BukkitRunnable bestaande = actieveStraffen.remove(speler.getUniqueId());
        if (bestaande != null) bestaande.cancel();

        speler.teleport(cel);

        long eindTijd = System.currentTimeMillis() + (minuten * 60_000L);

        BukkitRunnable taak = new BukkitRunnable() {
            @Override
            public void run() {
                long resterendMs = eindTijd - System.currentTimeMillis();
                if (resterendMs <= 0) {
                    actieveStraffen.remove(speler.getUniqueId());
                    speler.sendTitle("", "", 0, 0, 0);
                    if (speler.isOnline()) {
                        speler.sendMessage(ChatColor.GRAY + "Je hebt je straf uitgezeten. Een agent moet je nu vrijlaten.");
                    }
                    meldAgenten(speler.getName() + " heeft zijn/haar straf uitgezeten en mag vrijgelaten worden.");
                    cancel();
                    return;
                }

                long resterendSec = resterendMs / 1000;
                long min = resterendSec / 60;
                long sec = resterendSec % 60;
                String tekst = ChatColor.DARK_GRAY.toString() + ChatColor.BOLD + String.format("%02d:%02d", min, sec);
                speler.sendTitle(" ", tekst, 0, 25, 0);
            }
        };
        taak.runTaskTimer(plugin, 0L, 20L);
        actieveStraffen.put(speler.getUniqueId(), taak);
    }

    private void meldAgenten(String bericht) {
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.isOp() || plugin.getPermissionManager().heeftGroepPermissie(online, "reallife.politie")) {
                online.sendMessage(ChatColor.GRAY + bericht);
            }
        }
    }

    private void laden() {
        if (!cellenBestand.exists()) return;
        FileConfiguration cfg = YamlConfiguration.loadConfiguration(cellenBestand);
        if (cfg.getConfigurationSection("cellen") == null) return;
        for (String naam : cfg.getConfigurationSection("cellen").getKeys(false)) {
            String pad = "cellen." + naam;
            World wereld = Bukkit.getWorld(cfg.getString(pad + ".wereld"));
            if (wereld == null) continue;
            double x = cfg.getDouble(pad + ".x");
            double y = cfg.getDouble(pad + ".y");
            double z = cfg.getDouble(pad + ".z");
            float yaw = (float) cfg.getDouble(pad + ".yaw");
            float pitch = (float) cfg.getDouble(pad + ".pitch");
            cellen.put(naam, new Location(wereld, x, y, z, yaw, pitch));
        }
    }

    private void opslaan() {
        FileConfiguration cfg = new YamlConfiguration();
        for (Map.Entry<String, Location> entry : cellen.entrySet()) {
            String pad = "cellen." + entry.getKey();
            Location loc = entry.getValue();
            cfg.set(pad + ".wereld", loc.getWorld().getName());
            cfg.set(pad + ".x", loc.getX());
            cfg.set(pad + ".y", loc.getY());
            cfg.set(pad + ".z", loc.getZ());
            cfg.set(pad + ".yaw", loc.getYaw());
            cfg.set(pad + ".pitch", loc.getPitch());
        }
        try {
            plugin.getDataFolder().mkdirs();
            cfg.save(cellenBestand);
        } catch (IOException e) {
            plugin.getLogger().warning("Kon cellen.yml niet opslaan: " + e.getMessage());
        }
    }
}
