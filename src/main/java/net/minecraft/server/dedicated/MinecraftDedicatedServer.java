package net.minecraft.server.dedicated;

import java.io.File;
import java.io.IOException;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.NetworkEncryptionUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.gui.DedicatedServerGui;
import net.minecraft.server.network.PacketListenerManager;
import net.minecraft.server.network.class_774;
import net.minecraft.server.rcon.QueryResponseHandler;
import net.minecraft.server.rcon.RconServer;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.provider.server.DedicatedServerTypeProvider;
import net.minecraft.util.crash.provider.server.IsDedicatedServerModdedProvider;
import net.minecraft.util.logging.LogManager;
import net.minecraft.util.logging.LogManagerImpl;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.snooper.Snooper;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;
import net.minecraft.world.level.LevelGeneratorType;
import net.minecraft.world.level.LevelInfo;

public class MinecraftDedicatedServer extends MinecraftServer implements DedicatedServer {
    private final List commandQueue = Collections.synchronizedList(new ArrayList());
    private final LogManager field_6081;
    private QueryResponseHandler queryResponseHandler;
    private RconServer rconServer;
    private AbstractPropertiesHandler abstractPropertiesHandler;
    private boolean shouldGenerateStructures;
    private GameMode field_2736;
    private PacketListenerManager field_2737;
    private boolean hasGui;

    public MinecraftDedicatedServer(File var1) {
        super(var1);
        this.field_6081 = new LogManagerImpl("Minecraft-Server", null, new File(var1, "server.log").getAbsolutePath());
        new class_771(this);
    }

    @Override
    protected boolean setupServer() {
        class_772 var1 = new class_772(this);
        var1.setDaemon(true);
        var1.start();
        this.getLogManager().info("Starting minecraft server version 1.6.1");
        if (Runtime.getRuntime().maxMemory() / 1024L / 1024L < 512L) {
            this.getLogManager().warn("To start the server with more ram, launch it as \"java -Xmx1024M -Xms1024M -jar minecraft_server.jar\"");
        }

        this.getLogManager().info("Loading properties");
        this.abstractPropertiesHandler = new AbstractPropertiesHandler(new File("server.properties"), this.getLogManager());
        if (this.isSinglePlayer()) {
            this.setServerIp("127.0.0.1");
        } else {
            this.setOnlineMode(this.abstractPropertiesHandler.getBooleanOrDefault("online-mode", true));
            this.setServerIp(this.abstractPropertiesHandler.getOrDefault("server-ip", ""));
        }

        this.setSpawnAnimals(this.abstractPropertiesHandler.getBooleanOrDefault("spawn-animals", true));
        this.setSpawnNpcs(this.abstractPropertiesHandler.getBooleanOrDefault("spawn-npcs", true));
        this.setPvpEnabled(this.abstractPropertiesHandler.getBooleanOrDefault("pvp", true));
        this.setFlightEnabled(this.abstractPropertiesHandler.getBooleanOrDefault("allow-flight", false));
        this.method_3043(this.abstractPropertiesHandler.getOrDefault("texture-pack", ""));
        this.setMotd(this.abstractPropertiesHandler.getOrDefault("motd", "A Minecraft Server"));
        this.setForceGameMode(this.abstractPropertiesHandler.getBooleanOrDefault("force-gamemode", false));
        if (this.abstractPropertiesHandler.getIntOrDefault("difficulty", 1) < 0) {
            this.abstractPropertiesHandler.set("difficulty", 0);
        } else if (this.abstractPropertiesHandler.getIntOrDefault("difficulty", 1) > 3) {
            this.abstractPropertiesHandler.set("difficulty", 3);
        }

        this.shouldGenerateStructures = this.abstractPropertiesHandler.getBooleanOrDefault("generate-structures", true);
        int var2 = this.abstractPropertiesHandler.getIntOrDefault("gamemode", GameMode.SURVIVAL.getGameModeId());
        this.field_2736 = LevelInfo.method_3754(var2);
        this.getLogManager().info("Default game type: " + this.field_2736);
        InetAddress var3 = null;
        if (this.getServerIp().length() > 0) {
            var3 = InetAddress.getByName(this.getServerIp());
        }

        if (this.getServerPort() < 0) {
            this.setServerPort(this.abstractPropertiesHandler.getIntOrDefault("server-port", 25565));
        }

        this.getLogManager().info("Generating keypair");
        this.setKeyPair(NetworkEncryptionUtils.generateServerKeyPair());
        this.getLogManager().info("Starting Minecraft server on " + (this.getServerIp().length() == 0 ? "*" : this.getServerIp()) + ":" + this.getServerPort());

        try {
            this.field_2737 = new class_774(this, var3, this.getServerPort());
        } catch (IOException var16) {
            this.getLogManager().warn("**** FAILED TO BIND TO PORT!");
            this.getLogManager().warn("The exception was: {0}", var16.toString());
            this.getLogManager().warn("Perhaps a server is already running on that port?");
            return false;
        }

        if (!this.isOnlineMode()) {
            this.getLogManager().warn("**** SERVER IS RUNNING IN OFFLINE/INSECURE MODE!");
            this.getLogManager().warn("The server will make no attempt to authenticate usernames. Beware.");
            this.getLogManager()
                .warn(
                    "While this makes the game possible to play without internet access, it also opens up the ability for hackers to connect with any username they choose."
                );
            this.getLogManager().warn("To change this, set \"online-mode\" to \"true\" in the server.properties file.");
        }

        this.setPlayerManager(new DedicatedPlayerManager(this));
        long var4 = System.nanoTime();
        if (this.getLevelName() == null) {
            this.setLevelName(this.abstractPropertiesHandler.getOrDefault("level-name", "world"));
        }

        String var6 = this.abstractPropertiesHandler.getOrDefault("level-seed", "");
        String var7 = this.abstractPropertiesHandler.getOrDefault("level-type", "DEFAULT");
        String var8 = this.abstractPropertiesHandler.getOrDefault("generator-settings", "");
        long var9 = new Random().nextLong();
        if (var6.length() > 0) {
            try {
                long var11 = Long.parseLong(var6);
                if (var11 != 0L) {
                    var9 = var11;
                }
            } catch (NumberFormatException var15) {
                var9 = var6.hashCode();
            }
        }

        LevelGeneratorType var17 = LevelGeneratorType.getTypeFromName(var7);
        if (var17 == null) {
            var17 = LevelGeneratorType.DEFAULT;
        }

        this.setWorldHeight(this.abstractPropertiesHandler.getIntOrDefault("max-build-height", 256));
        this.setWorldHeight((this.getWorldHeight() + 8) / 16 * 16);
        this.setWorldHeight(MathHelper.clamp(this.getWorldHeight(), 64, 256));
        this.abstractPropertiesHandler.set("max-build-height", this.getWorldHeight());
        this.getLogManager().info("Preparing level \"" + this.getLevelName() + "\"");
        this.setupWorld(this.getLevelName(), this.getLevelName(), var9, var17, var8);
        long var12 = System.nanoTime() - var4;
        String var14 = String.format("%.3fs", var12 / 1.0E9);
        this.getLogManager().info("Done (" + var14 + ")! For help, type \"help\" or \"?\"");
        if (this.abstractPropertiesHandler.getBooleanOrDefault("enable-query", false)) {
            this.getLogManager().info("Starting GS4 status listener");
            this.queryResponseHandler = new QueryResponseHandler(this);
            this.queryResponseHandler.start();
        }

        if (this.abstractPropertiesHandler.getBooleanOrDefault("enable-rcon", false)) {
            this.getLogManager().info("Starting remote control listener");
            this.rconServer = new RconServer(this);
            this.rconServer.start();
        }

        return true;
    }

    @Override
    public boolean shouldGenerateStructures() {
        return this.shouldGenerateStructures;
    }

    @Override
    public GameMode method_3026() {
        return this.field_2736;
    }

    @Override
    public int method_3029() {
        return this.abstractPropertiesHandler.getIntOrDefault("difficulty", 1);
    }

    @Override
    public boolean isHardcore() {
        return this.abstractPropertiesHandler.getBooleanOrDefault("hardcore", false);
    }

    @Override
    protected void setCrashReport(CrashReport var1) {
        while (this.isRunning()) {
            this.executeQueuedCommands();

            try {
                Thread.sleep(10L);
            } catch (InterruptedException var3) {
                var3.printStackTrace();
            }
        }
    }

    @Override
    public CrashReport populateCrashReport(CrashReport var1) {
        var1 = super.populateCrashReport(var1);
        var1.getSystemDetailsSection().add("Is Modded", new IsDedicatedServerModdedProvider(this));
        var1.getSystemDetailsSection().add("Type", new DedicatedServerTypeProvider(this));
        return var1;
    }

    @Override
    protected void exit() {
        System.exit(0);
    }

    @Override
    protected void tick() {
        super.tick();
        this.executeQueuedCommands();
    }

    @Override
    public boolean isNetherAllowed() {
        return this.abstractPropertiesHandler.getBooleanOrDefault("allow-nether", true);
    }

    @Override
    public boolean isMonsterSpawningEnabled() {
        return this.abstractPropertiesHandler.getBooleanOrDefault("spawn-monsters", true);
    }

    @Override
    public void addSnooperInfo(Snooper var1) {
        var1.addSnooper("whitelist_enabled", this.getPlayerManager().isWhitelistEnabled());
        var1.addSnooper("whitelist_count", this.getPlayerManager().getWhitelist().size());
        super.addSnooperInfo(var1);
    }

    @Override
    public boolean isSnooperEnabled() {
        return this.abstractPropertiesHandler.getBooleanOrDefault("snooper-enabled", true);
    }

    public void enqueueCommand(String var1, CommandSource var2) {
        this.commandQueue.add(new PendingServerCommand(var1, var2));
    }

    public void executeQueuedCommands() {
        while (!this.commandQueue.isEmpty()) {
            PendingServerCommand var1 = (PendingServerCommand)this.commandQueue.remove(0);
            this.getCommandManager().execute(var1.source, var1.command);
        }
    }

    @Override
    public boolean isDedicated() {
        return true;
    }

    public DedicatedPlayerManager getPlayerManager() {
        return (DedicatedPlayerManager)super.getPlayerManager();
    }

    @Override
    public PacketListenerManager getLAN() {
        return this.field_2737;
    }

    @Override
    public int getIntOrDefault(String var1, int var2) {
        return this.abstractPropertiesHandler.getIntOrDefault(var1, var2);
    }

    @Override
    public String getOrDefault(String var1, String var2) {
        return this.abstractPropertiesHandler.getOrDefault(var1, var2);
    }

    public boolean getBooleanOrDefault(String var1, boolean var2) {
        return this.abstractPropertiesHandler.getBooleanOrDefault(var1, var2);
    }

    @Override
    public void setProperty(String var1, Object var2) {
        this.abstractPropertiesHandler.set(var1, var2);
    }

    @Override
    public void saveAbstractPropertiesHandler() {
        this.abstractPropertiesHandler.save();
    }

    @Override
    public String getPropertiesFilePath() {
        File var1 = this.abstractPropertiesHandler.getPropertiesFile();
        return var1 != null ? var1.getAbsolutePath() : "No settings file";
    }

    @Environment(EnvType.SERVER)
    public void createGui() {
        DedicatedServerGui.create(this);
        this.hasGui = true;
    }

    @Override
    public String openToLAN(GameMode var1, boolean var2) {
        return "";
    }

    @Override
    public boolean hasGui() {
        return this.hasGui;
    }

    @Override
    public int getSpawnProtectionRadius() {
        return this.abstractPropertiesHandler.getIntOrDefault("spawn-protection", super.getSpawnProtectionRadius());
    }

    @Override
    public boolean areCommandBlocksEnabled() {
        return this.abstractPropertiesHandler.getBooleanOrDefault("enable-command-block", false);
    }

    @Override
    public LogManager getLogManager() {
        return this.field_6081;
    }

    @Override
    public boolean method_5385(World var1, int var2, int var3, int var4, PlayerEntity var5) {
        if (var1.dimension.dimensionType != 0) {
            return false;
        }

        if (this.getPlayerManager().getAdmins().isEmpty()) {
            return false;
        }

        if (this.getPlayerManager().canCheat(var5.getUsername())) {
            return false;
        }

        if (this.getSpawnProtectionRadius() <= 0) {
            return false;
        }

        BlockPos var6 = var1.getWorldSpawnPos();
        int var7 = MathHelper.abs(var2 - var6.x);
        int var8 = MathHelper.abs(var4 - var6.z);
        int var9 = Math.max(var7, var8);
        return var9 <= this.getSpawnProtectionRadius();
    }

    @Override
    public int getOpPermissionLevel() {
        return this.abstractPropertiesHandler.getIntOrDefault("op-permission-level", 4);
    }
}

