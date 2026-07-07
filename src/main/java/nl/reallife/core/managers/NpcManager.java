package nl.reallife.core.managers;

import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.npc.NPC;
import net.citizensnpcs.api.npc.NPCRegistry;
import net.md_5.bungee.api.ChatColor;
import nl.reallife.core.RealLifeCore;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;

/**
 * Beheert de vaste verkoop-NPC's via de Citizens-plugin (indien geïnstalleerd).
 * De NPC's blijven na een herstart gewoon bestaan, want Citizens slaat ze zelf
 * op in zijn eigen databestanden - hier hoeven we niets voor te doen.
 *
 * Belangrijk: Citizens moet apart op de server geïnstalleerd zijn
 * (spigotmc.org/resources/citizens.13811). Zonder Citizens werken de
 * /spawnwietverkoop en /spawnplofkraakverkoop commando's niet.
 */
public class NpcManager {

    public static final String METADATA_TYPE = "reallife_npc_type";

    private final RealLifeCore plugin;

    public NpcManager(RealLifeCore plugin) {
        this.plugin = plugin;
    }

    public boolean isCitizensBeschikbaar() {
        return Bukkit.getPluginManager().getPlugin("Citizens") != null && CitizensAPI.hasImplementation();
    }

    /**
     * Spawnt een stilstaande, skin-bare NPC op de locatie van de speler.
     * Het skin instellen doe je na het spawnen zelf met het Citizens-commando
     * "/npc skin <naam>" terwijl je de NPC hebt geselecteerd (klik erop),
     * of via de andere Citizens skin-opties. Wij kunnen vanuit deze plugin
     * geen los PNG-bestand omzetten naar een Minecraft-skin.
     */
    public NPC spawnNpc(Location locatie, String naam, String type) {
        NPCRegistry registry = CitizensAPI.getNPCRegistry();
        NPC npc = registry.createNPC(EntityType.PLAYER, ChatColor.translateAlternateColorCodes('&', naam));
        npc.data().setPersistent(METADATA_TYPE, type);
        npc.spawn(locatie);

        // Citizens-NPC's bewegen sowieso niet uit zichzelf (geen navigatie/AI ingesteld).
        npc.setProtected(true);

        return npc;
    }

    /** Geeft het reallife-type ("wiet" of "plofkraak") van een NPC terug, of null als het geen van onze NPC's is. */
    public String getType(NPC npc) {
        if (npc == null) return null;
        Object waarde = npc.data().get(METADATA_TYPE);
        return waarde != null ? waarde.toString() : null;
    }
}
