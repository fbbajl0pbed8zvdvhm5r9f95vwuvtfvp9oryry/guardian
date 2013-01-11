package net.minecraft.server;

import java.awt.GraphicsEnvironment;
import java.io.File;
import java.security.KeyPair;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.DispenserBlock;
import net.minecraft.item.Item;
import net.minecraft.locale.Language;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.WorldTimePacket;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.handler.CommandHandler;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.network.ConnectionListener;
import net.minecraft.server.world.DemoServerWorld;
import net.minecraft.server.world.ReadOnlyServerWorld;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.world.ServerWorldEventListener;
import net.minecraft.snooper.Snooper;
import net.minecraft.snooper.SnooperPopulator;
import net.minecraft.stat.Stats;
import net.minecraft.text.StringUtils;
import net.minecraft.util.Tickable;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.storage.AnvilWorldStorageSource;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.storage.WorldStorageSource;
import net.minecraft.world.storage.exception.SessionLockException;

public abstract class MinecraftServer implements CommandSource, Runnable, SnooperPopulator {
    public static Logger LOGGER = Logger.getLogger("Minecraft");
    private static MinecraftServer instance = null;
    private final WorldStorageSource worldStorageSource;
    private final Snooper snooper = new Snooper("server", this);
    private final File gameDirectory;
    private final List tickables = new ArrayList();
    private final CommandHandler commandHandler;
    public final Profiler profiler = new Profiler();
    private String serverIp;
    private int serverPort = -1;
    public ServerWorld[] worlds;
    private PlayerManager playerManager;
    private boolean running = true;
    private boolean stopped = false;
    private int ticks = 0;
    public String progressType;
    public int progress;
    private boolean onlineMode;
    private boolean spawnAnimals;
    private boolean spawnNpcs;
    private boolean pvpEnabled;
    private boolean flightEnabled;
    private String motd;
    private int worldHeight;
    private long lastSentPacketCount;
    private long lastSentPacketSize;
    private long lastReceivedPacketCount;
    private long lastReceivedPacketSize;
    public final long[] averageSentPacketCount = new long[100];
    public final long[] averageSentPacketSize = new long[100];
    public final long[] averageReceivedPacketCount = new long[100];
    public final long[] averageReceivedPacketSize = new long[100];
    public final long[] averageTickTimes = new long[100];
    public long[][] worldTickTimes;
    private KeyPair keyPair;
    private String username;
    private String worldSaveName;
    @Environment(EnvType.CLIENT)
    private String worldName;
    private boolean demo;
    private boolean bonusChestEnabled;
    private boolean stopping;
    private String resourcePackUrl = "";
    private boolean loading = false;
    private long lastWarnTime;
    private String loadingStage;
    private boolean profiling;

    public MinecraftServer(File var1) {
        instance = this;
        this.gameDirectory = var1;
        this.commandHandler = new CommandManager();
        this.worldStorageSource = new AnvilWorldStorageSource(var1);
        this.bootstrap();
    }

    private void bootstrap() {
        DispenserBlock.BEHAVIORS.put(Item.ARROW, new MinecraftServer__10164769(this));
        DispenserBlock.BEHAVIORS.put(Item.EGG, new MinecraftServer__14030265(this));
        DispenserBlock.BEHAVIORS.put(Item.SNOWBALL, new MinecraftServer__91057592(this));
        DispenserBlock.BEHAVIORS.put(Item.EXPERIENCE_BOTTLE, new MinecraftServer__29490797(this));
        DispenserBlock.BEHAVIORS.put(Item.POTION, new MinecraftServer__45686073(this));
        DispenserBlock.BEHAVIORS.put(Item.SPAWN_EGG, new MinecraftServer__61132505(this));
        DispenserBlock.BEHAVIORS.put(Item.FIREWORKS, new MinecraftServer__26924956(this));
        DispenserBlock.BEHAVIORS.put(Item.FIRE_CHARGE, new MinecraftServer__45763565(this));
        MinecraftServer__78919150 var1 = new MinecraftServer__78919150(this);
        DispenserBlock.BEHAVIORS.put(Item.MINECART, var1);
        DispenserBlock.BEHAVIORS.put(Item.CHEST_MINECART, var1);
        DispenserBlock.BEHAVIORS.put(Item.FURNACE_MINECART, var1);
        DispenserBlock.BEHAVIORS.put(Item.TNT_MINECART, var1);
        DispenserBlock.BEHAVIORS.put(Item.BOAT, new MinecraftServer__44668523(this));
        MinecraftServer__49887269 var2 = new MinecraftServer__49887269(this);
        DispenserBlock.BEHAVIORS.put(Item.LAVA_BUCKET, var2);
        DispenserBlock.BEHAVIORS.put(Item.WATER_BUCKET, var2);
        DispenserBlock.BEHAVIORS.put(Item.BUCKET, new MinecraftServer__73665004(this));
    }

    protected abstract boolean init();

    protected void convertWorld(String var1) {
        if (this.getWorldStorageSource().needsConversion(var1)) {
            LOGGER.info("Converting map!");
            this.setLoadingStage("menu.convertingLevel");
            this.getWorldStorageSource().convert(var1, new MinecraftServer__80772377(this));
        }
    }

    protected synchronized void setLoadingStage(String var1) {
        this.loadingStage = var1;
    }

    @Environment(EnvType.CLIENT)
    public synchronized String getLoadingStage() {
        return this.loadingStage;
    }

    protected void loadWorld(String var1, String var2, long var3, WorldGeneratorType var5, String var6) {
        this.convertWorld(var1);
        this.setLoadingStage("menu.loadingLevel");
        this.worlds = new ServerWorld[3];
        this.worldTickTimes = new long[this.worlds.length][100];
        WorldStorage var7 = this.worldStorageSource.get(var1, true);
        WorldData var9 = var7.loadData();
        WorldSettings var8;
        if (var9 == null) {
            var8 = new WorldSettings(var3, this.getDefaultGameMode(), this.shouldGenerateStructures(), this.isHardcore(), var5);
            var8.setGeneratorOptions(var6);
        } else {
            var8 = new WorldSettings(var9);
        }

        if (this.bonusChestEnabled) {
            var8.enableBonusChest();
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
                    this.worlds[var10] = new DemoServerWorld(this, var7, var2, var11, this.profiler);
                } else {
                    this.worlds[var10] = new ServerWorld(this, var7, var2, var11, var8, this.profiler);
                }
            } else {
                this.worlds[var10] = new ReadOnlyServerWorld(this, var7, var2, var11, var8, this.worlds[0], this.profiler);
            }

            this.worlds[var10].addEventListener(new ServerWorldEventListener(this, this.worlds[var10]));
            if (!this.isSingleplayer()) {
                this.worlds[var10].getData().setDefaultGameMode(this.getDefaultGameMode());
            }

            this.playerManager.setWorld(this.worlds);
        }

        this.setDifficulty(this.getDefaultDifficulty());
        this.prepareWorlds();
    }

    protected void prepareWorlds() {
        int var5 = 0;
        this.setLoadingStage("menu.generatingTerrain");
        byte var6 = 0;
        LOGGER.info("Preparing start region for level " + var6);
        ServerWorld var7 = this.worlds[var6];
        Vec3i var8 = var7.getSpawnPoint();
        long var9 = System.currentTimeMillis();

        for (short var11 = -192; var11 <= 192 && this.isRunning(); var11 += 16) {
            for (short var12 = -192; var12 <= 192 && this.isRunning(); var12 += 16) {
                long var13 = System.currentTimeMillis();
                if (var13 - var9 > 1000L) {
                    this.logProgress("Preparing spawn area", var5 * 100 / 625);
                    var9 = var13;
                }

                var5++;
                var7.chunkCache.loadChunk(var8.x + var11 >> 4, var8.z + var12 >> 4);
            }
        }

        this.clearProgress();
    }

    public abstract boolean shouldGenerateStructures();

    public abstract WorldSettings__GameMode getDefaultGameMode();

    public abstract int getDefaultDifficulty();

    public abstract boolean isHardcore();

    protected void logProgress(String var1, int var2) {
        this.progressType = var1;
        this.progress = var2;
        LOGGER.info(var1 + ": " + var2 + "%");
    }

    protected void clearProgress() {
        this.progressType = null;
        this.progress = 0;
    }

    protected void saveWorlds(boolean var1) {
        if (!this.stopping) {
            for (ServerWorld var5 : this.worlds) {
                if (var5 != null) {
                    if (!var1) {
                        LOGGER.info("Saving chunks for level '" + var5.getData().getName() + "'/" + var5.dimension.getName());
                    }

                    try {
                        var5.save(true, null);
                    } catch (SessionLockException var7) {
                        LOGGER.warning(var7.getMessage());
                    }
                }
            }
        }
    }

    public void shutdown() {
        if (!this.stopping) {
            LOGGER.info("Stopping server");
            if (this.getConnection() != null) {
                this.getConnection().close();
            }

            if (this.playerManager != null) {
                LOGGER.info("Saving players");
                this.playerManager.saveAll();
                this.playerManager.onServerClosed();
            }

            LOGGER.info("Saving worlds");
            this.saveWorlds(false);

            for (int var1 = 0; var1 < this.worlds.length; var1++) {
                ServerWorld var2 = this.worlds[var1];
                var2.forceSave();
            }

            if (this.snooper != null && this.snooper.isInitialized()) {
                this.snooper.interrupt();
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

    public void stop() {
        this.running = false;
    }

    @Override
    public void run() {
        try {
            if (this.init()) {
                long var1 = System.currentTimeMillis();
                long var51 = 0L;

                while (this.running) {
                    long var5 = System.currentTimeMillis();
                    long var7 = var5 - var1;
                    if (var7 > 2000L && var1 - this.lastWarnTime >= 15000L) {
                        LOGGER.warning("Can't keep up! Did the system time change, or is the server overloaded?");
                        var7 = 2000L;
                        this.lastWarnTime = var1;
                    }

                    if (var7 < 0L) {
                        LOGGER.warning("Time ran backwards! Did the system time change?");
                        var7 = 0L;
                    }

                    var51 += var7;
                    var1 = var5;
                    if (this.worlds[0].canSkipNight()) {
                        this.tick();
                        var51 = 0L;
                    } else {
                        while (var51 > 50L) {
                            var51 -= 50L;
                            this.tick();
                        }
                    }

                    Thread.sleep(1L);
                    this.loading = true;
                }
            } else {
                this.onServerCrashed(null);
            }
        } catch (Throwable var48) {
            var48.printStackTrace();
            LOGGER.log(Level.SEVERE, "Encountered an unexpected exception " + var48.getClass().getSimpleName(), var48);
            CrashReport var2 = null;
            if (var48 instanceof CrashException) {
                var2 = this.populateCrashReport(((CrashException)var48).getReport());
            } else {
                var2 = this.populateCrashReport(new CrashReport("Exception in server tick loop", var48));
            }

            File var3 = new File(
                new File(this.getRunDir(), "crash-reports"), "crash-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + "-server.txt"
            );
            if (var2.save(var3)) {
                LOGGER.severe("This crash report has been saved to: " + var3.getAbsolutePath());
            } else {
                LOGGER.severe("We were unable to save this crash report to disk.");
            }

            this.onServerCrashed(var2);
        } finally {
            try {
                this.shutdown();
                this.stopped = true;
            } catch (Throwable var46) {
                var46.printStackTrace();
            } finally {
                this.exit();
            }
        }
    }

    protected File getRunDir() {
        return new File(".");
    }

    protected void onServerCrashed(CrashReport var1) {
    }

    protected void exit() {
    }

    public void tick() {
        long var1 = System.nanoTime();
        Box.getPool().tick();
        this.ticks++;
        if (this.profiling) {
            this.profiling = false;
            this.profiler.profiling = true;
            this.profiler.reset();
        }

        this.profiler.push("root");
        this.tickWorlds();
        if (this.ticks % 900 == 0) {
            this.profiler.push("save");
            this.playerManager.saveAll();
            this.saveWorlds(true);
            this.profiler.pop();
        }

        this.profiler.push("tallying");
        this.averageTickTimes[this.ticks % 100] = System.nanoTime() - var1;
        this.averageSentPacketCount[this.ticks % 100] = Packet.serialized - this.lastSentPacketCount;
        this.lastSentPacketCount = Packet.serialized;
        this.averageSentPacketSize[this.ticks % 100] = Packet.serializedSize - this.lastSentPacketSize;
        this.lastSentPacketSize = Packet.serializedSize;
        this.averageReceivedPacketCount[this.ticks % 100] = Packet.deserialized - this.lastReceivedPacketCount;
        this.lastReceivedPacketCount = Packet.deserialized;
        this.averageReceivedPacketSize[this.ticks % 100] = Packet.deserializedSize - this.lastReceivedPacketSize;
        this.lastReceivedPacketSize = Packet.deserializedSize;
        this.profiler.pop();
        this.profiler.push("snooper");
        if (!this.snooper.isInitialized() && this.ticks > 100) {
            this.snooper.init();
        }

        if (this.ticks % 6000 == 0) {
            this.snooper.populate();
        }

        this.profiler.pop();
        this.profiler.pop();
    }

    public void tickWorlds() {
        this.profiler.push("levels");

        for (int var1 = 0; var1 < this.worlds.length; var1++) {
            long var2 = System.nanoTime();
            if (var1 == 0 || this.isNetherAllowed()) {
                ServerWorld var4 = this.worlds[var1];
                this.profiler.push(var4.getData().getName());
                this.profiler.push("pools");
                var4.getVec3dPool().tick();
                this.profiler.pop();
                if (this.ticks % 20 == 0) {
                    this.profiler.push("timeSync");
                    this.playerManager.sendPacket(new WorldTimePacket(var4.getTime(), var4.getTimeOfDay()), var4.dimension.id);
                    this.profiler.pop();
                }

                this.profiler.push("tick");

                try {
                    var4.tick();
                } catch (Throwable var8) {
                    CrashReport var6 = CrashReport.of(var8, "Exception ticking world");
                    var4.populateCrashReport(var6);
                    throw new CrashException(var6);
                }

                try {
                    var4.tickEntities();
                } catch (Throwable var7) {
                    CrashReport var10 = CrashReport.of(var7, "Exception ticking world entities");
                    var4.populateCrashReport(var10);
                    throw new CrashException(var10);
                }

                this.profiler.pop();
                this.profiler.push("tracker");
                var4.getEntityMap().tick();
                this.profiler.pop();
                this.profiler.pop();
            }

            this.worldTickTimes[var1][this.ticks % 100] = System.nanoTime() - var2;
        }

        this.profiler.swap("connection");
        this.getConnection().tick();
        this.profiler.swap("players");
        this.playerManager.tick();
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

    @Environment(EnvType.SERVER)
    public static void main(String[] var0) {
        Stats.init();

        try {
            boolean var1 = !GraphicsEnvironment.isHeadless();
            String var2 = null;
            String var3 = ".";
            String var4 = null;
            boolean var5 = false;
            boolean var6 = false;
            int var7 = -1;

            for (int var8 = 0; var8 < var0.length; var8++) {
                String var9 = var0[var8];
                String var10 = var8 == var0.length - 1 ? null : var0[var8 + 1];
                boolean var11 = false;
                if (var9.equals("nogui") || var9.equals("--nogui")) {
                    var1 = false;
                } else if (var9.equals("--port") && var10 != null) {
                    var11 = true;

                    try {
                        var7 = Integer.parseInt(var10);
                    } catch (NumberFormatException var13) {
                    }
                } else if (var9.equals("--singleplayer") && var10 != null) {
                    var11 = true;
                    var2 = var10;
                } else if (var9.equals("--universe") && var10 != null) {
                    var11 = true;
                    var3 = var10;
                } else if (var9.equals("--world") && var10 != null) {
                    var11 = true;
                    var4 = var10;
                } else if (var9.equals("--demo")) {
                    var5 = true;
                } else if (var9.equals("--bonusChest")) {
                    var6 = true;
                }

                if (var11) {
                    var8++;
                }
            }

            DedicatedServer var15 = new DedicatedServer(new File(var3));
            if (var2 != null) {
                var15.setUsername(var2);
            }

            if (var4 != null) {
                var15.setWorldSaveName(var4);
            }

            if (var7 >= 0) {
                var15.setServerPort(var7);
            }

            if (var5) {
                var15.setDemo(true);
            }

            if (var6) {
                var15.enableBonusChest(true);
            }

            if (var1) {
                var15.createGui();
            }

            var15.start();
            Runtime.getRuntime().addShutdownHook(new MinecraftServer__54297108(var15));
        } catch (Exception var14) {
            LOGGER.log(Level.SEVERE, "Failed to start the minecraft server", var14);
        }
    }

    public void start() {
        new MinecraftServer__98761130(this, "Server thread").start();
    }

    public File getFile(String var1) {
        return new File(this.getRunDir(), var1);
    }

    public void info(String var1) {
        LOGGER.info(var1);
    }

    public void warn(String var1) {
        LOGGER.warning(var1);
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

    public String getGameVersion() {
        return "13w02b";
    }

    public int getPlayerCount() {
        return this.playerManager.getCount();
    }

    public int getMaxPlayerCount() {
        return this.playerManager.getMaxCount();
    }

    public String[] getPlayerNames() {
        return this.playerManager.getNames();
    }

    public String getPlugins() {
        return "";
    }

    public String runRconCommand(String var1) {
        Console.INSTANCE.destroy();
        this.commandHandler.run(Console.INSTANCE, var1);
        return Console.INSTANCE.getTextAsString();
    }

    public boolean isDebuggingEnabled() {
        return false;
    }

    public void error(String var1) {
        LOGGER.log(Level.SEVERE, var1);
    }

    public void log(String var1) {
        if (this.isDebuggingEnabled()) {
            LOGGER.log(Level.INFO, var1);
        }
    }

    public String getServerModName() {
        return "vanilla";
    }

    public CrashReport populateCrashReport(CrashReport var1) {
        var1.getSystemDetails().add("Profiler Position", new MinecraftServer__28951039(this));
        if (this.worlds != null && this.worlds.length > 0 && this.worlds[0] != null) {
            var1.getSystemDetails().add("Vec3 Pool Size", new MinecraftServer__98243300(this));
        }

        if (this.playerManager != null) {
            var1.getSystemDetails().add("Player Count", new MinecraftServer__08098790(this));
        }

        return var1;
    }

    public List getCommandSuggestions(CommandSource var1, String var2) {
        ArrayList var3 = new ArrayList();
        if (var2.startsWith("/")) {
            var2 = var2.substring(1);
            boolean var11 = !var2.contains(" ");
            List var12 = this.commandHandler.getSuggestions(var1, var2);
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

            for (String var9 : this.playerManager.getNames()) {
                if (AbstractCommand.doesStringStartWith(var5, var9)) {
                    var3.add(var9);
                }
            }

            return var3;
        }
    }

    public static MinecraftServer getInstance() {
        return instance;
    }

    @Override
    public String getCommandSourceName() {
        return "Server";
    }

    @Override
    public void sendMessage(String var1) {
        LOGGER.info(StringUtils.stripFormatting(var1));
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return true;
    }

    @Override
    public String sendMessage(String var1, Object... var2) {
        return Language.getInstance().translate(var1, var2);
    }

    public CommandHandler getCommandHandler() {
        return this.commandHandler;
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

    public String getUsername() {
        return this.username;
    }

    public void setUsername(String var1) {
        this.username = var1;
    }

    public boolean isSingleplayer() {
        return this.username != null;
    }

    public String getWorldSaveName() {
        return this.worldSaveName;
    }

    public void setWorldSaveName(String var1) {
        this.worldSaveName = var1;
    }

    public void setKeyPair(KeyPair var1) {
        this.keyPair = var1;
    }

    @Environment(EnvType.CLIENT)
    public void setWorldName(String var1) {
        this.worldName = var1;
    }

    @Environment(EnvType.CLIENT)
    public String getWorldName() {
        return this.worldName;
    }

    public void setDifficulty(int var1) {
        for (int var2 = 0; var2 < this.worlds.length; var2++) {
            ServerWorld var3 = this.worlds[var2];
            if (var3 != null) {
                if (var3.getData().isHardcore()) {
                    var3.difficulty = 3;
                    var3.setAllowedMobSpawns(true, true);
                } else if (this.isSingleplayer()) {
                    var3.difficulty = var1;
                    var3.setAllowedMobSpawns(var3.difficulty > 0, true);
                } else {
                    var3.difficulty = var1;
                    var3.setAllowedMobSpawns(this.isMonsterSpawningEnabled(), this.spawnAnimals);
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

    public void enableBonusChest(boolean var1) {
        this.bonusChestEnabled = var1;
    }

    public WorldStorageSource getWorldStorageSource() {
        return this.worldStorageSource;
    }

    public void deleteWorldAndStop() {
        this.stopping = true;
        this.getWorldStorageSource().flush();

        for (int var1 = 0; var1 < this.worlds.length; var1++) {
            ServerWorld var2 = this.worlds[var1];
            if (var2 != null) {
                var2.forceSave();
            }
        }

        this.getWorldStorageSource().delete(this.worlds[0].getStorage().getName());
        this.stop();
    }

    public String getResourcePackUrl() {
        return this.resourcePackUrl;
    }

    public void setResourcePack(String var1) {
        this.resourcePackUrl = var1;
    }

    @Override
    public void populateSnooper(Snooper var1) {
        var1.put("whitelist_enabled", false);
        var1.put("whitelist_count", 0);
        var1.put("players_current", this.getPlayerCount());
        var1.put("players_max", this.getMaxPlayerCount());
        var1.put("players_seen", this.playerManager.getSavedIds().length);
        var1.put("uses_auth", this.onlineMode);
        var1.put("gui_state", this.hasGui() ? "enabled" : "disabled");
        var1.put("avg_tick_ms", (int)(MathHelper.average(this.averageTickTimes) * 1.0E-6));
        var1.put("avg_sent_packet_count", (int)MathHelper.average(this.averageSentPacketCount));
        var1.put("avg_sent_packet_size", (int)MathHelper.average(this.averageSentPacketSize));
        var1.put("avg_rec_packet_count", (int)MathHelper.average(this.averageReceivedPacketCount));
        var1.put("avg_rec_packet_size", (int)MathHelper.average(this.averageReceivedPacketSize));
        int var2 = 0;

        for (int var3 = 0; var3 < this.worlds.length; var3++) {
            if (this.worlds[var3] != null) {
                ServerWorld var4 = this.worlds[var3];
                WorldData var5 = var4.getData();
                var1.put("world[" + var2 + "][dimension]", var4.dimension.id);
                var1.put("world[" + var2 + "][mode]", var5.getDefaultGamemode());
                var1.put("world[" + var2 + "][difficulty]", var4.difficulty);
                var1.put("world[" + var2 + "][hardcore]", var5.isHardcore());
                var1.put("world[" + var2 + "][generator_name]", var5.getGeneratorType().getKey());
                var1.put("world[" + var2 + "][generator_version]", var5.getGeneratorType().getVersion());
                var1.put("world[" + var2 + "][height]", this.worldHeight);
                var1.put("world[" + var2 + "][chunks_loaded]", var4.getChunkSource().size());
                var2++;
            }
        }

        var1.put("worlds", var2);
    }

    @Override
    public void initSnooper(Snooper var1) {
        var1.put("singleplayer", this.isSingleplayer());
        var1.put("server_brand", this.getServerModName());
        var1.put("gui_supported", GraphicsEnvironment.isHeadless() ? "headless" : "supported");
        var1.put("dedicated", this.isDedicated());
    }

    @Override
    public boolean isSnooperEnabled() {
        return true;
    }

    public int getResourcePackResolution() {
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

    public boolean hasStopped() {
        return this.stopped;
    }

    public PlayerManager getPlayerManager() {
        return this.playerManager;
    }

    public void setPlayerManager(PlayerManager var1) {
        this.playerManager = var1;
    }

    public void setDefaultGameMode(WorldSettings__GameMode var1) {
        for (int var2 = 0; var2 < this.worlds.length; var2++) {
            getInstance().worlds[var2].getData().setDefaultGameMode(var1);
        }
    }

    public abstract ConnectionListener getConnection();

    @Environment(EnvType.CLIENT)
    public boolean isLoading() {
        return this.loading;
    }

    public boolean hasGui() {
        return false;
    }

    public abstract String publish(WorldSettings__GameMode worldSettings__GameMode, boolean bl);

    public int getTicks() {
        return this.ticks;
    }

    public void enableProfiling() {
        this.profiling = true;
    }

    @Environment(EnvType.CLIENT)
    public Snooper getSnooper() {
        return this.snooper;
    }

    @Override
    public Vec3i getCommandSourceBlockPos() {
        return new Vec3i(0, 0, 0);
    }

    public int getSpawnProtectionRadius() {
        return 16;
    }
}

