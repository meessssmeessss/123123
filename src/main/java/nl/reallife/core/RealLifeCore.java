package nl.reallife.core;

import nl.reallife.core.commands.*;
import nl.reallife.core.listeners.*;
import nl.reallife.core.managers.*;
import org.bukkit.plugin.java.JavaPlugin;

public final class RealLifeCore extends JavaPlugin {

    private static RealLifeCore instance;

    private PlayerDataManager playerDataManager;
    private EconomyManager economyManager;
    private PlotManager plotManager;
    private FitnessManager fitnessManager;
    private ScoreboardManager scoreboardManager;
    private PermissionManager permissionManager;
    private PoliceManager policeManager;
    private NpcManager npcManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        this.permissionManager = new PermissionManager(this);
        this.playerDataManager = new PlayerDataManager(this);
        this.economyManager = new EconomyManager(this);
        this.plotManager = new PlotManager(this);
        this.fitnessManager = new FitnessManager(this);
        this.scoreboardManager = new ScoreboardManager(this);
        this.policeManager = new PoliceManager(this);
        this.npcManager = new NpcManager(this);

        // Listeners
        getServer().getPluginManager().registerEvents(new ATMListener(this), this);
        getServer().getPluginManager().registerEvents(new ChatListener(this), this);
        getServer().getPluginManager().registerEvents(new InputListener(this), this);
        getServer().getPluginManager().registerEvents(new MovementListener(this), this);
        getServer().getPluginManager().registerEvents(new PlotProtectionListener(this), this);
        getServer().getPluginManager().registerEvents(new ConsumeListener(this), this);
        getServer().getPluginManager().registerEvents(new TrashListener(), this);
        getServer().getPluginManager().registerEvents(new ForbiddenCommandListener(), this);
        getServer().getPluginManager().registerEvents(new WeedListener(this), this);
        getServer().getPluginManager().registerEvents(new HeistListener(this), this);
        getServer().getPluginManager().registerEvents(playerDataManager, this);
        getServer().getPluginManager().registerEvents(scoreboardManager, this);

        if (npcManager.isCitizensBeschikbaar()) {
            getServer().getPluginManager().registerEvents(new NpcInteractListener(this), this);
        } else {
            getLogger().warning("Citizens is niet gevonden. De wiet- en plofkraak-NPC's werken pas zodra Citizens geïnstalleerd is.");
        }

        // Commands - economie
        getCommand("checksaldo").setExecutor(new CheckSaldoCommand(this));
        getCommand("maakover").setExecutor(new MaakOverCommand(this));

        // Commands - plots
        getCommand("plotmaak").setExecutor(new PlotMaakCommand(this));
        getCommand("plotadd").setExecutor(new PlotAddCommand(this));
        getCommand("plotremove").setExecutor(new PlotRemoveCommand(this));
        getCommand("plotdelete").setExecutor(new PlotDeleteCommand(this));
        getCommand("plotinfo").setExecutor(new PlotInfoCommand(this));

        // Commands - fitheid
        getCommand("sportzonemaken").setExecutor(new SportZoneCommand(this));
        getCommand("sport").setExecutor(new SportCommand(this));
        getCommand("zetfitheid").setExecutor(new ZetFitheidCommand(this));

        // Commands - chat/scoreboard
        getCommand("zetprefix").setExecutor(new ZetPrefixCommand(this));
        getCommand("zetstadnaam").setExecutor(new ZetStadnaamCommand(this));
        getCommand("zetscoreboardkleur").setExecutor(new ZetScoreboardKleurCommand(this));
        getCommand("scoreboard").setExecutor(new ScoreboardToggleCommand(this));

        // Commands - permissies
        getCommand("geefperms").setExecutor(new GeefPermsCommand(this));
        getCommand("delperms").setExecutor(new DelPermsCommand(this));

        // Commands - politie
        getCommand("handboei").setExecutor(new HandboeiCommand(this));
        getCommand("doorzoek").setExecutor(new DoorzoekCommand(this));
        getCommand("gevangenis").setExecutor(new GevangenisCommand(this));
        getCommand("maakcel").setExecutor(new MaakCelCommand(this));

        // Commands - wiet & plofkraak
        getCommand("spawnwietverkoop").setExecutor(new SpawnWietVerkoopCommand(this));
        getCommand("spawnplofkraakverkoop").setExecutor(new SpawnPlofkraakVerkoopCommand(this));

        // Scoreboard elke seconde bijwerken (tijd/datum + info)
        scoreboardManager.startUpdateTask();

        getLogger().info("ReallifeCore is ingeschakeld.");
    }

    @Override
    public void onDisable() {
        if (plotManager != null) plotManager.opslaan();
        if (playerDataManager != null) playerDataManager.opslaanAlles();
        if (permissionManager != null) permissionManager.opslaan();
        getLogger().info("ReallifeCore is uitgeschakeld.");
    }

    public static RealLifeCore getInstance() {
        return instance;
    }

    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }

    public EconomyManager getEconomyManager() {
        return economyManager;
    }

    public PlotManager getPlotManager() {
        return plotManager;
    }

    public FitnessManager getFitnessManager() {
        return fitnessManager;
    }

    public ScoreboardManager getScoreboardManager() {
        return scoreboardManager;
    }

    public PermissionManager getPermissionManager() {
        return permissionManager;
    }

    public PoliceManager getPoliceManager() {
        return policeManager;
    }

    public NpcManager getNpcManager() {
        return npcManager;
    }
}
