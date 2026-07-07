package nl.reallife.core.managers;

import nl.reallife.core.RealLifeCore;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachment;

import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * Simpel eigen permissiesysteem met vaste groepen. Geen externe
 * permissie-plugin nodig. Groepen en hun rechten liggen hieronder vast;
 * welke speler in welke groep zit wordt opgeslagen in perms.yml.
 */
public class PermissionManager {

    public static final String GROEP_GEMEENTE = "gemeente";
    public static final String GROEP_STAFF = "staff";
    public static final String GROEP_AGENT = "agent";

    // Groep -> lijst van permissienodes die die groep krijgt
    private static final Map<String, List<String>> GROEP_PERMISSIES = new HashMap<>();
    static {
        GROEP_PERMISSIES.put(GROEP_GEMEENTE, List.of("reallife.plot.beheer", "reallife.prefix.beheer"));
        GROEP_PERMISSIES.put(GROEP_STAFF, List.of(
                "reallife.fitheid.beheer",
                "essentials.kick",
                "essentials.mute",
                "essentials.unmute",
                "essentials.tempban",
                "essentials.teleport",
                "essentials.tp",
                "essentials.tell",
                "essentials.msg"
        ));
        GROEP_PERMISSIES.put(GROEP_AGENT, List.of("reallife.politie"));
    }

    private final RealLifeCore plugin;
    private final File bestand;
    private final Map<UUID, Set<String>> spelerGroepen = new HashMap<>();
    private final Map<UUID, PermissionAttachment> attachments = new HashMap<>();

    public PermissionManager(RealLifeCore plugin) {
        this.plugin = plugin;
        this.bestand = new File(plugin.getDataFolder(), "perms.yml");
        laden();
    }

    public static boolean bestaatGroep(String naam) {
        return GROEP_PERMISSIES.containsKey(naam.toLowerCase());
    }

    public boolean geefGroep(Player speler, String groep) {
        groep = groep.toLowerCase();
        if (!bestaatGroep(groep)) return false;
        spelerGroepen.computeIfAbsent(speler.getUniqueId(), id -> new HashSet<>()).add(groep);
        pasToe(speler);
        opslaan();
        return true;
    }

    public boolean verwijderGroep(Player speler, String groep) {
        groep = groep.toLowerCase();
        Set<String> groepen = spelerGroepen.get(speler.getUniqueId());
        if (groepen == null || !groepen.remove(groep)) return false;
        pasToe(speler);
        opslaan();
        return true;
    }

    public boolean heeftGroepPermissie(Player speler, String permissieNode) {
        Set<String> groepen = spelerGroepen.get(speler.getUniqueId());
        if (groepen == null) return false;
        for (String groep : groepen) {
            List<String> perms = GROEP_PERMISSIES.get(groep);
            if (perms != null && perms.contains(permissieNode)) return true;
        }
        return false;
    }

    /** Handig voor commands: OP mag altijd, anders check op groepspermissie. */
    public boolean magOfIsOp(Player speler, String permissieNode) {
        return speler.isOp() || heeftGroepPermissie(speler, permissieNode);
    }

    public void pasToe(Player speler) {
        PermissionAttachment attachment = attachments.get(speler.getUniqueId());
        if (attachment == null) {
            attachment = speler.addAttachment(plugin);
            attachments.put(speler.getUniqueId(), attachment);
        }
        Set<String> groepen = spelerGroepen.getOrDefault(speler.getUniqueId(), Collections.emptySet());
        for (List<String> perms : GROEP_PERMISSIES.values()) {
            for (String perm : perms) {
                attachment.setPermission(perm, false);
            }
        }
        for (String groep : groepen) {
            for (String perm : GROEP_PERMISSIES.getOrDefault(groep, Collections.emptyList())) {
                attachment.setPermission(perm, true);
            }
        }
    }

    public void verwijderAttachment(Player speler) {
        PermissionAttachment attachment = attachments.remove(speler.getUniqueId());
        if (attachment != null) {
            try {
                speler.removeAttachment(attachment);
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    private void laden() {
        if (!bestand.exists()) return;
        FileConfiguration cfg = YamlConfiguration.loadConfiguration(bestand);
        if (cfg.getConfigurationSection("spelers") == null) return;
        for (String uuidStr : cfg.getConfigurationSection("spelers").getKeys(false)) {
            UUID uuid = UUID.fromString(uuidStr);
            List<String> groepen = cfg.getStringList("spelers." + uuidStr);
            spelerGroepen.put(uuid, new HashSet<>(groepen));
        }
    }

    public void opslaan() {
        FileConfiguration cfg = new YamlConfiguration();
        for (Map.Entry<UUID, Set<String>> entry : spelerGroepen.entrySet()) {
            cfg.set("spelers." + entry.getKey(), new ArrayList<>(entry.getValue()));
        }
        try {
            plugin.getDataFolder().mkdirs();
            cfg.save(bestand);
        } catch (IOException e) {
            plugin.getLogger().warning("Kon perms.yml niet opslaan: " + e.getMessage());
        }
    }
}
