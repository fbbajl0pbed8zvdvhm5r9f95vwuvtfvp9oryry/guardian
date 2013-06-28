package net.minecraft.server;

import java.awt.GraphicsEnvironment;
import java.io.File;
import java.net.Proxy;
import java.security.KeyPair;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Bootstrap;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.CommandRegistryProvider;
import net.minecraft.server.command.Console;
import net.minecraft.server.dedicated.MinecraftDedicatedServer;
import net.minecraft.server.network.PacketListenerManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.world.ServerWorldManager;
import net.minecraft.stat.Stats;
import net.minecraft.text.ChatMessage;
import net.minecraft.util.Tickable;
import net.minecraft.util.class_737;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.provider.server.PlayerCountProvider;
import net.minecraft.util.crash.provider.server.ProfilerLocationProvider;
import net.minecraft.util.crash.provider.server.ServerVec3dPoolSizeProvider;
import net.minecraft.util.logging.LogManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.util.snooper.Snoopable;
import net.minecraft.util.snooper.Snooper;
import net.minecraft.world.DemoServerWorld;
import net.minecraft.world.GameMode;
import net.minecraft.world.MultiServerWorld;
import net.minecraft.world.SaveHandler;
import net.minecraft.world.World;
import net.minecraft.world.level.LevelGeneratorType;
import net.minecraft.world.level.LevelInfo;
import net.minecraft.world.level.LevelProperties;
import net.minecraft.world.level.storage.AnvilLevelStorage;
import net.minecraft.world.level.storage.LevelStorageAccess;
import net.minecraft.world.level.storage.WorldSaveException;

public abstract class MinecraftServer implements CommandSource, Runnable, Snoopable {
    private static MinecraftServer instance;
    private final LevelStorageAccess saveStorage;
    private final Snooper snooper = new Snooper("server", this, getTimeMillis());
    private final File gameDir;
    private final List tickables = new ArrayList();
    private final CommandRegistryProvider provider;
    public final Profiler profiler = new Profiler();
    private String serverIp;
    private int serverPort = -1;
    public ServerWorld[] worlds;
    private PlayerManager playerManager;
    private boolean running = true;
    private boolean stopped;
    private int ticks;
    protected Proxy proxy = Proxy.NO_PROXY;
    public String progressType;
    public int progress;
    private boolean onlineMode;
    private boolean spawnAnimals;
    private boolean spawnNpcs;
    private boolean pvpEnabled;
    private boolean flightEnabled;
    private String motd;
    private int worldHeight;
    private long field_3832;
    private long field_3833;
    private long field_3834;
    private long field_3835;
    public final long[] field_3853 = new long[100];
    public final long[] field_3854 = new long[100];
    public final long[] field_3855 = new long[100];
    public final long[] field_3856 = new long[100];
    public final long[] lastTickLengths = new long[100];
    public long[][] field_3858;
    private KeyPair keyPair;
    private String userName;
    private String levelName;
    @Environment(EnvType.CLIENT)
    private String displayName;
    private boolean demo;
    private boolean forceWorldUpgrade;
    private boolean shouldResetWorld;
    private String resourcePackUrl = "";
    private boolean loading;
    private long lastWarnTime;
    private String serverOperation;
    private boolean profiling;
    private boolean forceGameMode;

    public MinecraftServer(File var1) {
        instance = this;
        this.gameDir = var1;
        this.provider = new CommandManager();
        this.saveStorage = new AnvilLevelStorage(var1);
        this.method_4501();
    }

    private void method_4501() {
        Bootstrap.registerDispenserBehaviors();
    }

    protected abstract boolean setupServer();

    protected void upgradeWorld(String var1) {
        if (this.getSaveStorage().needsConversion(var1)) {
            this.getLogManager().info("Converting map!");
            this.setServerOperation("menu.convertingLevel");
            this.getSaveStorage().convert(var1, new class_737(this));
        }
    }

    protected synchronized void setServerOperation(String var1) {
        this.serverOperation = var1;
    }

    @Environment(EnvType.CLIENT)
    public synchronized String getServerOperation() {
        return this.serverOperation;
    }

    protected void setupWorld(String var1, String var2, long var3, LevelGeneratorType var5, String var6) {
        this.upgradeWorld(var1);
        this.setServerOperation("menu.loadingLevel");
        this.worlds = new ServerWorld[3];
        this.field_3858 = new long[this.worlds.length][100];
        SaveHandler var7 = this.saveStorage.createSaveHandler(var1, true);
        LevelProperties var9 = var7.getLevelProperties();
        LevelInfo var8;
        if (var9 == null) {
            var8 = new LevelInfo(var3, this.method_3026(), this.shouldGenerateStructures(), this.isHardcore(), var5);
            var8.setGeneratorOptions(var6);
        } else {
            var8 = new LevelInfo(var9);
        }

        if (this.forceWorldUpgrade) {
            var8.setBonusChest();
        }

        for (int var10 = 0; var10 < this.worlds.length; var10++) {
            byte var11 = 0;
            if (var10 == 1) {
                var11 = -1;
            }

            if (var10 == 2) {
                var11 = 1;
            }

            if (var10 == 0) {
                if (this.isDemo()) {
                    this.worlds[var10] = new DemoServerWorld(this, var7, var2, var11, this.profiler, this.getLogManager());
                } else {
                    this.worlds[var10] = new ServerWorld(this, var7, var2, var11, var8, this.profiler, this.getLogManager());
                }
            } else {
                this.worlds[var10] = new MultiServerWorld(this, var7, var2, var11, var8, this.worlds[0], this.profiler, this.getLogManager());
            }

            this.worlds[var10].addListener(new ServerWorldManager(this, this.worlds[var10]));
            if (!this.isSinglePlayer()) {
                this.worlds[var10].getLevelProperties().getGameMode(this.method_3026());
            }

            this.playerManager.setMainWorld(this.worlds);
        }

        this.method_3016(this.method_3029());
        this.prepareWorlds();
    }

    protected void prepareWorlds() {
        byte var1 = 16;
        byte var2 = 4;
        short var3 = 192;
        short var4 = 625;
        int var5 = 0;
        this.setServerOperation("menu.generatingTerrain");
        byte var6 = 0;
        this.getLogManager().info("Preparing start region for level " + var6);
        ServerWorld var7 = this.worlds[var6];
        BlockPos var8 = var7.getWorldSpawnPos();
        long var9 = getTimeMillis();

        for (short var11 = -192; var11 <= 192 && this.isRunning(); var11 += 16) {
            for (short var12 = -192; var12 <= 192 && this.isRunning(); var12 += 16) {
                long var13 = getTimeMillis();
                if (var13 - var9 > 1000L) {
                    this.logProgress("Preparing spawn area", var5 * 100 / 625);
                    var9 = var13;
                }

                var5++;
                var7.chunkCache.getOrGenerateChunk(var8.x + var11 >> 4, var8.z + var12 >> 4);
            }
        }

        this.save();
    }

    public abstract boolean shouldGenerateStructures();

    public abstract GameMode method_3026();

    public abstract int method_3029();

    public abstract boolean isHardcore();

    public abstract int getOpPermissionLevel();

    protected void logProgress(String var1, int var2) {
        this.progressType = var1;
        this.progress = var2;
        this.getLogManager().info(var1 + ": " + var2 + "%");
    }

    protected void save() {
        this.progressType = null;
        this.progress = 0;
    }

    protected void saveWorlds(boolean var1) {
        if (!this.shouldResetWorld) {
            for (ServerWorld var5 : this.worlds) {
                if (var5 != null) {
                    if (!var1) {
                        this.getLogManager().info("Saving chunks for level '" + var5.getLevelProperties().getLevelName() + "'/" + var5.dimension.getName());
                    }

                    try {
                        var5.method_2138(true, null);
                    } catch (WorldSaveException var7) {
                        this.getLogManager().warn(var7.getMessage());
                    }
                }
            }
        }
    }

    public void stopServer() {
        if (!this.shouldResetWorld) {
            this.getLogManager().info("Stopping server");
            if (this.getLAN() != null) {
                this.getLAN().stop();
            }

            if (this.playerManager != null) {
                this.getLogManager().info("Saving players");
                this.playerManager.saveAllPlayerData();
                this.playerManager.disconnectAllPlayers();
            }

            this.getLogManager().info("Saving worlds");
            this.saveWorlds(false);

            for (int var1 = 0; var1 < this.worlds.length; var1++) {
                ServerWorld var2 = this.worlds[var1];
                var2.close();
            }

            if (this.snooper != null && this.snooper.isActive()) {
                this.snooper.cancel();
            }
        }
    }

    public String getServerIp() {
        return this.serverIp;
    }

    public void setServerIp(String var1) {
        this.serverIp = var1;
    }

    public boolean isRunning() {
        return this.running;
    }

    public void stopRunning() {
        this.running = false;
    }

    @Override
    public void run() {
        try {
            if (this.setupServer()) {
                long var1 = getTimeMillis();
                long var51 = 0L;

                while (this.running) {
                    long var5 = getTimeMillis();
                    long var7 = var5 - var1;
                    if (var7 > 2000L && var1 - this.lastWarnTime >= 15000L) {
                        this.getLogManager().warn("Can't keep up! Did the system time change, or is the server overloaded?");
                        var7 = 2000L;
                        this.lastWarnTime = var1;
                    }

                    if (var7 < 0L) {
                        this.getLogManager().warn("Time ran backwards! Did the system time change?");
                        var7 = 0L;
                    }

                    var51 += var7;
                    var1 = var5;
                    if (this.worlds[0].isReady()) {
                        this.setupWorld();
                        var51 = 0L;
                    } else {
                        while (var51 > 50L) {
                            var51 -= 50L;
                            this.setupWorld();
                        }
                    }

                    Thread.sleep(1L);
                    this.loading = true;
                }
            } else {
                this.setCrashReport(null);
            }
        } catch (Throwable var48) {
            var48.printStackTrace();
            this.getLogManager().severe("Encountered an unexpected exception " + var48.getClass().getSimpleName(), var48);
            CrashReport var2 = null;
            if (var48 instanceof CrashException) {
                var2 = this.populateCrashReport(((CrashException)var48).getReport());
            } else {
                var2 = this.populateCrashReport(new CrashReport("Exception in server tick loop", var48));
            }

            File var3 = new File(
                new File(this.getRunDirectory(), "crash-reports"), "crash-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + "-server.txt"
            );
            if (var2.method_5008(var3, this.getLogManager())) {
                this.getLogManager().severe("This crash report has been saved to: " + var3.getAbsolutePath());
            } else {
                this.getLogManager().severe("We were unable to save this crash report to disk.");
            }

            this.setCrashReport(var2);
        } finally {
            try {
                this.stopServer();
                this.stopped = true;
            } catch (Throwable var46) {
                var46.printStackTrace();
            } finally {
                this.exit();
            }
        }
    }

    protected File getRunDirectory() {
        return new File(".");
    }

    protected void setCrashReport(CrashReport var1) {
    }

    protected void exit() {
    }

    public void setupWorld() {
        long var1 = System.nanoTime();
        Box.getLocalPool().tick();
        this.ticks++;
        if (this.profiling) {
            this.profiling = false;
            this.profiler.enabled = true;
            this.profiler.reset();
        }

        this.profiler.push("root");
        this.tick();
        if (this.ticks % 900 == 0) {
            this.profiler.push("save");
            this.playerManager.saveAllPlayerData();
            this.saveWorlds(true);
            this.profiler.pop();
        }

        this.profiler.push("tallying");
        this.lastTickLengths[this.ticks % 100] = System.nanoTime() - var1;
        this.field_3853[this.ticks % 100] = Packet.totalPacketsSent - this.field_3832;
        this.field_3832 = Packet.totalPacketsSent;
        this.field_3854[this.ticks % 100] = Packet.totalBytesSent - this.field_3833;
        this.field_3833 = Packet.totalBytesSent;
        this.field_3855[this.ticks % 100] = Packet.totalPacketsReceived - this.field_3834;
        this.field_3834 = Packet.totalPacketsReceived;
        this.field_3856[this.ticks % 100] = Packet.totalBytesReceived - this.field_3835;
        this.field_3835 = Packet.totalBytesReceived;
        this.profiler.pop();
        this.profiler.push("snooper");
        if (!this.snooper.isActive() && this.ticks > 100) {
            this.snooper.setActive();
        }

        if (this.ticks % 6000 == 0) {
            this.snooper.addCpuInfo();
        }

        this.profiler.pop();
        this.profiler.pop();
    }

    public void tick() {
        this.profiler.push("levels");

        for (int var1 = 0; var1 < this.worlds.length; var1++) {
            long var2 = System.nanoTime();
            if (var1 == 0 || this.isNetherAllowed()) {
                ServerWorld var4 = this.worlds[var1];
                this.profiler.push(var4.getLevelProperties().getLevelName());
                this.profiler.push("pools");
                var4.getVectorPool().tick();
                this.profiler.pop();
                if (this.ticks % 20 == 0) {
                    this.profiler.push("timeSync");
                    this.playerManager
                        .sendToDimension(
                            new WorldTimeUpdateS2CPacket(var4.getLastUpdateTime(), var4.getTimeOfDay(), var4.getGameRules().getBoolean("doDaylightCycle")),
                            var4.dimension.dimensionType
                        );
                    this.profiler.pop();
                }

                this.profiler.push("tick");

                try {
                    var4.tick();
                } catch (Throwable var8) {
                    CrashReport var6 = CrashReport.create(var8, "Exception ticking world");
                    var4.addToCrashReport(var6);
                    throw new CrashException(var6);
                }

                try {
                    var4.tickEntities();
                } catch (Throwable var7) {
                    CrashReport var10 = CrashReport.create(var7, "Exception ticking world entities");
                    var4.addToCrashReport(var10);
                    throw new CrashException(var10);
                }

                this.profiler.pop();
                this.profiler.push("tracker");
                var4.getEntityTracker().method_2095();
                this.profiler.pop();
                this.profiler.pop();
            }

            this.field_3858[var1][this.ticks % 100] = System.nanoTime() - var2;
        }

        this.profiler.swap("connection");
        this.getLAN().handlePackets();
        this.profiler.swap("players");
        this.playerManager.updatePlayerLatency();
        this.profiler.swap("tickables");

        for (int var9 = 0; var9 < this.tickables.size(); var9++) {
            ((Tickable)this.tickables.get(var9)).tick();
        }

        this.profiler.pop();
    }

    public boolean isNetherAllowed() {
        return true;
    }

    @Environment(EnvType.SERVER)
    public void addTickable(Tickable var1) {
        this.tickables.add(var1);
    }

    public void startServerThread() {
        new class_739(this, "Server thread").start();
    }

    @Environment(EnvType.SERVER)
    public static void main(String[] var0) {
        Stats.method_2269();
        LogManager var1 = null;

        try {
            boolean var2 = !GraphicsEnvironment.isHeadless();
            String var3 = null;
            String var4 = ".";
            String var5 = null;
            boolean var6 = false;
            boolean var7 = false;
            int var8 = -1;

            for (int var9 = 0; var9 < var0.length; var9++) {
                String var10 = var0[var9];
                String var11 = var9 == var0.length - 1 ? null : var0[var9 + 1];
                boolean var12 = false;
                if (var10.equals("nogui") || var10.equals("--nogui")) {
                    var2 = false;
                } else if (var10.equals("--port") && var11 != null) {
                    var12 = true;

                    try {
                        var8 = Integer.parseInt(var11);
                    } catch (NumberFormatException var14) {
                    }
                } else if (var10.equals("--singleplayer") && var11 != null) {
                    var12 = true;
                    var3 = var11;
                } else if (var10.equals("--universe") && var11 != null) {
                    var12 = true;
                    var4 = var11;
                } else if (var10.equals("--world") && var11 != null) {
                    var12 = true;
                    var5 = var11;
                } else if (var10.equals("--demo")) {
                    var6 = true;
                } else if (var10.equals("--bonusChest")) {
                    var7 = true;
                }

                if (var12) {
                    var9++;
                }
            }

            MinecraftDedicatedServer var16 = new MinecraftDedicatedServer(new File(var4));
            var1 = var16.getLogManager();
            if (var3 != null) {
                var16.setUserName(var3);
            }

            if (var5 != null) {
                var16.setLevelName(var5);
            }

            if (var8 >= 0) {
                var16.setServerPort(var8);
            }

            if (var6) {
                var16.setDemo(true);
            }

            if (var7) {
                var16.setForceWorldUpgrade(true);
            }

            if (var2) {
                var16.createGui();
            }

            var16.startServerThread();
            Runtime.getRuntime().addShutdownHook(new class_738(var16));
        } catch (Exception var15) {
            if (var1 != null) {
                var1.severe("Failed to start the minecraft server", var15);
            } else {
                Logger.getAnonymousLogger().log(Level.SEVERE, "Failed to start the minecraft server", var15);
            }
        }
    }

    public File getFile(String var1) {
        return new File(this.getRunDirectory(), var1);
    }

    public void info(String var1) {
        this.getLogManager().info(var1);
    }

    public void warn(String var1) {
        this.getLogManager().warn(var1);
    }

    public ServerWorld getWorld(int var1) {
        if (var1 == -1) {
            return this.worlds[1];
        } else {
            return var1 == 1 ? this.worlds[2] : this.worlds[0];
        }
    }

    public String getIp() {
        return this.serverIp;
    }

    public int getPort() {
        return this.serverPort;
    }

    public String getMotd() {
        return this.motd;
    }

    public String getVersion() {
        return "1.6.1";
    }

    public int getCurrentPlayerCount() {
        return this.playerManager.getCurrentPlayerCount();
    }

    public int getMaxPlayerCount() {
        return this.playerManager.getMaxPlayerCount();
    }

    public String[] getPlayerNames() {
        return this.playerManager.getPlayerNames();
    }

    public String method_2026() {
        return "";
    }

    public String method_2036(String var1) {
        Console.INSTANCE.destroy();
        this.provider.execute(Console.INSTANCE, var1);
        return Console.INSTANCE.getTextAsString();
    }

    public boolean isDebuggingEnabled() {
        return false;
    }

    public void logError(String var1) {
        this.getLogManager().severe(var1);
    }

    public void log(String var1) {
        if (this.isDebuggingEnabled()) {
            this.getLogManager().info(var1);
        }
    }

    public String getServerModName() {
        return "vanilla";
    }

    public CrashReport populateCrashReport(CrashReport var1) {
        var1.getSystemDetailsSection().add("Profiler Position", new ProfilerLocationProvider(this));
        if (this.worlds != null && this.worlds.length > 0 && this.worlds[0] != null) {
            var1.getSystemDetailsSection().add("Vec3 Pool Size", new ServerVec3dPoolSizeProvider(this));
        }

        if (this.playerManager != null) {
            var1.getSystemDetailsSection().add("Player Count", new PlayerCountProvider(this));
        }

        return var1;
    }

    public List method_2998(CommandSource var1, String var2) {
        ArrayList var3 = new ArrayList();
        if (var2.startsWith("/")) {
            var2 = var2.substring(1);
            boolean var11 = !var2.contains(" ");
            List var12 = this.provider.method_3311(var1, var2);
            if (var12 != null) {
                for (String var14 : var12) {
                    if (var11) {
                        var3.add("/" + var14);
                    } else {
                        var3.add(var14);
                    }
                }
            }

            return var3;
        } else {
            String[] var4 = var2.split(" ", -1);
            String var5 = var4[var4.length - 1];

            for (String var9 : this.playerManager.getPlayerNames()) {
                if (AbstractCommand.method_2883(var5, var9)) {
                    var3.add(var9);
                }
            }

            return var3;
        }
    }

    public static MinecraftServer getServer() {
        return instance;
    }

    @Override
    public String getUsername() {
        return "Server";
    }

    @Override
    public void method_5505(ChatMessage var1) {
        this.getLogManager().info(var1.toString());
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return true;
    }

    public CommandRegistryProvider getCommandManager() {
        return this.provider;
    }

    public KeyPair getKeyPair() {
        return this.keyPair;
    }

    public int getServerPort() {
        return this.serverPort;
    }

    public void setServerPort(int var1) {
        this.serverPort = var1;
    }

    public String getUserName() {
        return this.userName;
    }

    public void setUserName(String var1) {
        this.userName = var1;
    }

    public boolean isSinglePlayer() {
        return this.userName != null;
    }

    public String getLevelName() {
        return this.levelName;
    }

    public void setLevelName(String var1) {
        this.levelName = var1;
    }

    public void setKeyPair(KeyPair var1) {
        this.keyPair = var1;
    }

    @Environment(EnvType.CLIENT)
    public void setServerName(String var1) {
        this.displayName = var1;
    }

    @Environment(EnvType.CLIENT)
    public String getServerName() {
        return this.displayName;
    }

    public void method_3016(int var1) {
        for (int var2 = 0; var2 < this.worlds.length; var2++) {
            ServerWorld var3 = this.worlds[var2];
            if (var3 != null) {
                if (var3.getLevelProperties().isHardcore()) {
                    var3.difficulty = 3;
                    var3.setMobSpawning(true, true);
                } else if (this.isSinglePlayer()) {
                    var3.difficulty = var1;
                    var3.setMobSpawning(var3.difficulty > 0, true);
                } else {
                    var3.difficulty = var1;
                    var3.setMobSpawning(this.isMonsterSpawningEnabled(), this.spawnAnimals);
                }
            }
        }
    }

    protected boolean isMonsterSpawningEnabled() {
        return true;
    }

    public boolean isDemo() {
        return this.demo;
    }

    public void setDemo(boolean var1) {
        this.demo = var1;
    }

    public void setForceWorldUpgrade(boolean var1) {
        this.forceWorldUpgrade = var1;
    }

    public LevelStorageAccess getSaveStorage() {
        return this.saveStorage;
    }

    public void method_2980() {
        this.shouldResetWorld = true;
        this.getSaveStorage().clearAll();

        for (int var1 = 0; var1 < this.worlds.length; var1++) {
            ServerWorld var2 = this.worlds[var1];
            if (var2 != null) {
                var2.close();
            }
        }

        this.getSaveStorage().deleteLevel(this.worlds[0].getSaveHandler().getWorldName());
        this.stopRunning();
    }

    public String getResourcePackUrl() {
        return this.resourcePackUrl;
    }

    public void method_3043(String var1) {
        this.resourcePackUrl = var1;
    }

    @Override
    public void addSnooperInfo(Snooper var1) {
        var1.addSnooper("whitelist_enabled", false);
        var1.addSnooper("whitelist_count", 0);
        var1.addSnooper("players_current", this.getCurrentPlayerCount());
        var1.addSnooper("players_max", this.getMaxPlayerCount());
        var1.addSnooper("players_seen", this.playerManager.getSavedPlayerIds().length);
        var1.addSnooper("uses_auth", this.onlineMode);
        var1.addSnooper("gui_state", this.hasGui() ? "enabled" : "disabled");
        var1.addSnooper("run_time", (getTimeMillis() - var1.getStartTime()) / 60L * 1000L);
        var1.addSnooper("avg_tick_ms", (int)(MathHelper.average(this.lastTickLengths) * 1.0E-6));
        var1.addSnooper("avg_sent_packet_count", (int)MathHelper.average(this.field_3853));
        var1.addSnooper("avg_sent_packet_size", (int)MathHelper.average(this.field_3854));
        var1.addSnooper("avg_rec_packet_count", (int)MathHelper.average(this.field_3855));
        var1.addSnooper("avg_rec_packet_size", (int)MathHelper.average(this.field_3856));
        int var2 = 0;

        for (int var3 = 0; var3 < this.worlds.length; var3++) {
            if (this.worlds[var3] != null) {
                ServerWorld var4 = this.worlds[var3];
                LevelProperties var5 = var4.getLevelProperties();
                var1.addSnooper("world[" + var2 + "][dimension]", var4.dimension.dimensionType);
                var1.addSnooper("world[" + var2 + "][mode]", var5.getGamemode());
                var1.addSnooper("world[" + var2 + "][difficulty]", var4.difficulty);
                var1.addSnooper("world[" + var2 + "][hardcore]", var5.isHardcore());
                var1.addSnooper("world[" + var2 + "][generator_name]", var5.getGeneratorType().getName());
                var1.addSnooper("world[" + var2 + "][generator_version]", var5.getGeneratorType().getVersion());
                var1.addSnooper("world[" + var2 + "][height]", this.worldHeight);
                var1.addSnooper("world[" + var2 + "][chunks_loaded]", var4.getChunkProvider().getLoadedChunksCount());
                var2++;
            }
        }

        var1.addSnooper("worlds", var2);
    }

    @Override
    public void addSnooper(Snooper var1) {
        var1.addSnooper("singleplayer", this.isSinglePlayer());
        var1.addSnooper("server_brand", this.getServerModName());
        var1.addSnooper("gui_supported", GraphicsEnvironment.isHeadless() ? "headless" : "supported");
        var1.addSnooper("dedicated", this.isDedicated());
    }

    @Override
    public boolean isSnooperEnabled() {
        return true;
    }

    public int method_2982() {
        return 16;
    }

    public abstract boolean isDedicated();

    public boolean isOnlineMode() {
        return this.onlineMode;
    }

    public void setOnlineMode(boolean var1) {
        this.onlineMode = var1;
    }

    public boolean shouldSpawnAnimals() {
        return this.spawnAnimals;
    }

    public void setSpawnAnimals(boolean var1) {
        this.spawnAnimals = var1;
    }

    public boolean shouldSpawnNpcs() {
        return this.spawnNpcs;
    }

    public void setSpawnNpcs(boolean var1) {
        this.spawnNpcs = var1;
    }

    public boolean isPvpEnabled() {
        return this.pvpEnabled;
    }

    public void setPvpEnabled(boolean var1) {
        this.pvpEnabled = var1;
    }

    public boolean isFlightEnabled() {
        return this.flightEnabled;
    }

    public void setFlightEnabled(boolean var1) {
        this.flightEnabled = var1;
    }

    public abstract boolean areCommandBlocksEnabled();

    public String getServerMotd() {
        return this.motd;
    }

    public void setMotd(String var1) {
        this.motd = var1;
    }

    public int getWorldHeight() {
        return this.worldHeight;
    }

    public void setWorldHeight(int var1) {
        this.worldHeight = var1;
    }

    public boolean isStopped() {
        return this.stopped;
    }

    public PlayerManager getPlayerManager() {
        return this.playerManager;
    }

    public void setPlayerManager(PlayerManager var1) {
        this.playerManager = var1;
    }

    public void method_2999(GameMode var1) {
        for (int var2 = 0; var2 < this.worlds.length; var2++) {
            getServer().worlds[var2].getLevelProperties().getGameMode(var1);
        }
    }

    public abstract PacketListenerManager getLAN();

    @Environment(EnvType.CLIENT)
    public boolean isLoading() {
        return this.loading;
    }

    public boolean hasGui() {
        return false;
    }

    public abstract String openToLAN(GameMode mode, boolean cheats);

    public int getTicks() {
        return this.ticks;
    }

    public void enableProfiler() {
        this.profiling = true;
    }

    @Environment(EnvType.CLIENT)
    public Snooper getSnooper() {
        return this.snooper;
    }

    @Override
    public BlockPos getPosition() {
        return new BlockPos(0, 0, 0);
    }

    @Override
    public World getWorld() {
        return this.worlds[0];
    }

    public int getSpawnProtectionRadius() {
        return 16;
    }

    public boolean method_5385(World var1, int var2, int var3, int var4, PlayerEntity var5) {
        return false;
    }

    @Override
    public abstract LogManager getLogManager();

    public void setForceGameMode(boolean var1) {
        this.forceGameMode = var1;
    }

    public boolean shouldForceGameMode() {
        return this.forceGameMode;
    }

    public Proxy getProxy() {
        return this.proxy;
    }

    public static long getTimeMillis() {
        return System.currentTimeMillis();
    }
}

