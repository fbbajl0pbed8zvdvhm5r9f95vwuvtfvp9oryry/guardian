package net.minecraft.server.world;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCategory;
import net.minecraft.entity.EntityTracker;
import net.minecraft.entity.LightningBoltEntity;
import net.minecraft.entity.MobSpawnerHelper;
import net.minecraft.entity.PortalTeleporter;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.Tradable;
import net.minecraft.entity.mob.WaterCreatureEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.BlockActionS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitySpawnGlobalS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.scoreboard.ScoreboardState;
import net.minecraft.scoreboard.ServerScoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerWorldManager;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.ScheduledTick;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.util.class_797;
import net.minecraft.util.collection.IntObjectStorage;
import net.minecraft.util.collection.Weighting;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LayeredBiomeSource;
import net.minecraft.world.SaveHandler;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkProvider;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.ChunkStorage;
import net.minecraft.world.chunk.ServerChunkProvider;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.gen.feature.BonusChestFeature;
import net.minecraft.world.level.LevelInfo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerWorld extends World {
    private static final Logger LOGGER = LogManager.getLogger();
    private final MinecraftServer server;
    private final EntityTracker entityTracker;
    private final PlayerWorldManager playerWorldManager;
    private Set field_2811;
    private TreeSet scheduledTicks;
    public ServerChunkProvider chunkCache;
    public boolean savingDisabled;
    private boolean ready;
    private int idleTimeout;
    private final PortalTeleporter portalTeleporter;
    private final MobSpawnerHelper field_6728 = new MobSpawnerHelper();
    private class_797[] field_2815 = new class_797[]{new class_797(null), new class_797(null)};
    private int field_2816;
    private static final WeightedRandomChestContent[] field_2817 = new WeightedRandomChestContent[]{
        new WeightedRandomChestContent(Items.STICK, 0, 1, 3, 10),
        new WeightedRandomChestContent(Item.fromBlock(Blocks.PLANKS), 0, 1, 3, 10),
        new WeightedRandomChestContent(Item.fromBlock(Blocks.LOG), 0, 1, 3, 10),
        new WeightedRandomChestContent(Items.STONE_AXE, 0, 1, 1, 3),
        new WeightedRandomChestContent(Items.WOODEN_AXE, 0, 1, 1, 5),
        new WeightedRandomChestContent(Items.STONE_PICKAXE, 0, 1, 1, 3),
        new WeightedRandomChestContent(Items.WOODEN_PICKAXE, 0, 1, 1, 5),
        new WeightedRandomChestContent(Items.APPLE, 0, 2, 3, 5),
        new WeightedRandomChestContent(Items.BREAD, 0, 2, 3, 3),
        new WeightedRandomChestContent(Item.fromBlock(Blocks.LOG2), 0, 1, 3, 10)
    };
    private List field_6729 = new ArrayList();
    private IntObjectStorage field_2818;

    public ServerWorld(MinecraftServer var1, SaveHandler var2, String var3, int var4, LevelInfo var5, Profiler var6) {
        super(var2, var3, var5, Dimension.getById(var4), var6);
        this.server = var1;
        this.entityTracker = new EntityTracker(this);
        this.playerWorldManager = new PlayerWorldManager(this);
        if (this.field_2818 == null) {
            this.field_2818 = new IntObjectStorage();
        }

        if (this.field_2811 == null) {
            this.field_2811 = new HashSet();
        }

        if (this.scheduledTicks == null) {
            this.scheduledTicks = new TreeSet();
        }

        this.portalTeleporter = new PortalTeleporter(this);
        this.scoreboard = new ServerScoreboard(var1);
        ScoreboardState var7 = (ScoreboardState)this.persistentStateManager.getOrCreate(ScoreboardState.class, "scoreboard");
        if (var7 == null) {
            var7 = new ScoreboardState();
            this.persistentStateManager.replace("scoreboard", var7);
        }

        var7.setScoreboard(this.scoreboard);
        ((ServerScoreboard)this.scoreboard).setScoreboardState(var7);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getLevelProperties().isHardcore() && this.difficulty != Difficulty.HARD) {
            this.difficulty = Difficulty.HARD;
        }

        this.dimension.biomeSource.method_3859();
        if (this.isReady()) {
            if (this.getGameRules().getBoolean("doDaylightCycle")) {
                long var1 = this.levelProperties.getTimeOfDay() + 24000L;
                this.levelProperties.setDayTime(var1 - var1 % 24000L);
            }

            this.awakenPlayers();
        }

        this.profiler.push("mobSpawner");
        if (this.getGameRules().getBoolean("doMobSpawning")) {
            this.field_6728.tickSpawners(this, this.spawnAnimals, this.spawnMonsters, this.levelProperties.getTime() % 400L == 0L);
        }

        this.profiler.swap("chunkSource");
        this.chunkProvider.tickChunks();
        int var3 = this.method_3597(1.0F);
        if (var3 != this.ambientDarkness) {
            this.ambientDarkness = var3;
        }

        this.levelProperties.setTime(this.levelProperties.getTime() + 1L);
        if (this.getGameRules().getBoolean("doDaylightCycle")) {
            this.levelProperties.setDayTime(this.levelProperties.getTimeOfDay() + 1L);
        }

        this.profiler.swap("tickPending");
        this.method_3644(false);
        this.profiler.swap("tickBlocks");
        this.tickBlocks();
        this.profiler.swap("chunkMap");
        this.playerWorldManager.method_2111();
        this.profiler.swap("village");
        this.villageState.method_2839();
        this.zombieSiegeManager.method_2835();
        this.profiler.swap("portalForcer");
        this.portalTeleporter.method_4698(this.getLastUpdateTime());
        this.profiler.pop();
        this.method_2131();
    }

    public SpawnEntry method_2136(EntityCategory var1, int var2, int var3, int var4) {
        List var5 = this.getChunkProvider().method_3865(var1, var2, var3, var4);
        return var5 != null && !var5.isEmpty() ? (SpawnEntry)Weighting.getRandom(this.random, var5) : null;
    }

    @Override
    public void updateSleepingStatus() {
        this.ready = !this.playerEntities.isEmpty();

        for (PlayerEntity var2 : this.playerEntities) {
            if (!var2.isSleeping()) {
                this.ready = false;
                break;
            }
        }
    }

    protected void awakenPlayers() {
        this.ready = false;

        for (PlayerEntity var2 : this.playerEntities) {
            if (var2.isSleeping()) {
                var2.awaken(false, false, true);
            }
        }

        this.resetWeather();
    }

    private void resetWeather() {
        this.levelProperties.setRainTime(0);
        this.levelProperties.setRaining(false);
        this.levelProperties.setThunderTime(0);
        this.levelProperties.setThundering(false);
    }

    public boolean isReady() {
        if (this.ready && !this.isClient) {
            for (PlayerEntity var2 : this.playerEntities) {
                if (!var2.isSleepingLongEnough()) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setDefaultSpawnClient() {
        if (this.levelProperties.getSpawnY() <= 0) {
            this.levelProperties.setSpawnY(64);
        }

        int var1 = this.levelProperties.getSpawnX();
        int var2 = this.levelProperties.getSpawnZ();
        int var3 = 0;

        while (this.method_3650(var1, var2).getMaterial() == Material.AIR) {
            var1 += this.random.nextInt(8) - this.random.nextInt(8);
            var2 += this.random.nextInt(8) - this.random.nextInt(8);
            if (++var3 == 10000) {
                break;
            }
        }

        this.levelProperties.setSpawnX(var1);
        this.levelProperties.setSpawnZ(var2);
    }

    @Override
    protected void tickBlocks() {
        super.tickBlocks();
        int var1 = 0;
        int var2 = 0;

        for (ChunkPos var4 : this.field_4530) {
            int var5 = var4.x * 16;
            int var6 = var4.z * 16;
            this.profiler.push("getChunk");
            Chunk var7 = this.getChunk(var4.x, var4.z);
            this.method_3605(var5, var6, var7);
            this.profiler.swap("tickChunk");
            var7.populateBlockEntities(false);
            this.profiler.swap("thunder");
            if (this.random.nextInt(100000) == 0 && this.isRaining() && this.isThundering()) {
                this.lcgBlockSeed = this.lcgBlockSeed * 3 + 1013904223;
                int var8 = this.lcgBlockSeed >> 2;
                int var9 = var5 + (var8 & 15);
                int var10 = var6 + (var8 >> 8 & 15);
                int var11 = this.getSurfaceY(var9, var10);
                if (this.isBeingRainedOn(var9, var11, var10)) {
                    this.addEntity(new LightningBoltEntity(this, var9, var11, var10));
                }
            }

            this.profiler.swap("iceandsnow");
            if (this.random.nextInt(16) == 0) {
                this.lcgBlockSeed = this.lcgBlockSeed * 3 + 1013904223;
                int var18 = this.lcgBlockSeed >> 2;
                int var20 = var18 & 15;
                int var22 = var18 >> 8 & 15;
                int var24 = this.getSurfaceY(var20 + var5, var22 + var6);
                if (this.method_3732(var20 + var5, var24 - 1, var22 + var6)) {
                    this.method_4719(var20 + var5, var24 - 1, var22 + var6, Blocks.ICE);
                }

                if (this.isRaining() && this.method_6409(var20 + var5, var24, var22 + var6, true)) {
                    this.method_4719(var20 + var5, var24, var22 + var6, Blocks.SNOW_LAYER);
                }

                if (this.isRaining()) {
                    Biome var12 = this.getBiome(var20 + var5, var22 + var6);
                    if (var12.method_3830()) {
                        this.getBlock(var20 + var5, var24 - 1, var22 + var6).method_457(this, var20 + var5, var24 - 1, var22 + var6);
                    }
                }
            }

            this.profiler.swap("tickBlocks");

            for (ChunkSection var25 : var7.getBlockStorage()) {
                if (var25 != null && var25.hasTickableBlocks()) {
                    for (int var26 = 0; var26 < 3; var26++) {
                        this.lcgBlockSeed = this.lcgBlockSeed * 3 + 1013904223;
                        int var13 = this.lcgBlockSeed >> 2;
                        int var14 = var13 & 15;
                        int var15 = var13 >> 8 & 15;
                        int var16 = var13 >> 16 & 15;
                        var2++;
                        Block var17 = var25.getBlock(var14, var16, var15);
                        if (var17.ticksRandomly()) {
                            var1++;
                            var17.onTick(this, var14 + var5, var16 + var25.getYOffset(), var15 + var6, this.random);
                        }
                    }
                }
            }

            this.profiler.pop();
        }
    }

    @Override
    public boolean isTicking(int var1, int var2, int var3, Block var4) {
        ScheduledTick var5 = new ScheduledTick(var1, var2, var3, var4);
        return this.field_6729.contains(var5);
    }

    @Override
    public void method_3599(int var1, int var2, int var3, Block var4, int var5) {
        this.setTickPriority(var1, var2, var3, var4, var5, 0);
    }

    @Override
    public void setTickPriority(int var1, int var2, int var3, Block var4, int var5, int var6) {
        ScheduledTick var7 = new ScheduledTick(var1, var2, var3, var4);
        byte var8 = 0;
        if (this.immediateUpdates && var4.getMaterial() != Material.AIR) {
            if (var4.doImmediateUpdates()) {
                var8 = 8;
                if (this.isRegionLoaded(var7.x - var8, var7.y - var8, var7.z - var8, var7.x + var8, var7.y + var8, var7.z + var8)) {
                    Block var9 = this.getBlock(var7.x, var7.y, var7.z);
                    if (var9.getMaterial() != Material.AIR && var9 == var7.getBlock()) {
                        var9.onTick(this, var7.x, var7.y, var7.z, this.random);
                    }
                }

                return;
            }

            var5 = 1;
        }

        if (this.isRegionLoaded(var1 - var8, var2 - var8, var3 - var8, var1 + var8, var2 + var8, var3 + var8)) {
            if (var4.getMaterial() != Material.AIR) {
                var7.setTime(var5 + this.levelProperties.getTime());
                var7.setPriority(var6);
            }

            if (!this.field_2811.contains(var7)) {
                this.field_2811.add(var7);
                this.scheduledTicks.add(var7);
            }
        }
    }

    @Override
    public void method_3653(int var1, int var2, int var3, Block var4, int var5, int var6) {
        ScheduledTick var7 = new ScheduledTick(var1, var2, var3, var4);
        var7.setPriority(var6);
        if (var4.getMaterial() != Material.AIR) {
            var7.setTime(var5 + this.levelProperties.getTime());
        }

        if (!this.field_2811.contains(var7)) {
            this.field_2811.add(var7);
            this.scheduledTicks.add(var7);
        }
    }

    @Override
    public void tickEntities() {
        if (this.playerEntities.isEmpty()) {
            if (this.idleTimeout++ >= 1200) {
                return;
            }
        } else {
            this.resetIdleTimeout();
        }

        super.tickEntities();
    }

    public void resetIdleTimeout() {
        this.idleTimeout = 0;
    }

    @Override
    public boolean method_3644(boolean var1) {
        int var2 = this.scheduledTicks.size();
        if (var2 != this.field_2811.size()) {
            throw new IllegalStateException("TickNextTick list out of synch");
        }

        if (var2 > 1000) {
            var2 = 1000;
        }

        this.profiler.push("cleaning");

        for (int var3 = 0; var3 < var2; var3++) {
            ScheduledTick var4 = (ScheduledTick)this.scheduledTicks.first();
            if (!var1 && var4.time > this.levelProperties.getTime()) {
                break;
            }

            this.scheduledTicks.remove(var4);
            this.field_2811.remove(var4);
            this.field_6729.add(var4);
        }

        this.profiler.pop();
        this.profiler.push("ticking");
        Iterator var14 = this.field_6729.iterator();

        while (var14.hasNext()) {
            ScheduledTick var15 = (ScheduledTick)var14.next();
            var14.remove();
            byte var5 = 0;
            if (this.isRegionLoaded(var15.x - var5, var15.y - var5, var15.z - var5, var15.x + var5, var15.y + var5, var15.z + var5)) {
                Block var6 = this.getBlock(var15.x, var15.y, var15.z);
                if (var6.getMaterial() != Material.AIR && Block.areBlocksEqual(var6, var15.getBlock())) {
                    try {
                        var6.onTick(this, var15.x, var15.y, var15.z, this.random);
                    } catch (Throwable var13) {
                        CrashReport var8 = CrashReport.create(var13, "Exception while ticking a block");
                        CrashReportSection var9 = var8.addElement("Block being ticked");

                        int var10;
                        try {
                            var10 = this.getBlockData(var15.x, var15.y, var15.z);
                        } catch (Throwable var12) {
                            var10 = -1;
                        }

                        CrashReportSection.method_4431(var9, var15.x, var15.y, var15.z, var6, var10);
                        throw new CrashException(var8);
                    }
                }
            } else {
                this.method_3599(var15.x, var15.y, var15.z, var15.getBlock(), 0);
            }
        }

        this.profiler.pop();
        this.field_6729.clear();
        return !this.scheduledTicks.isEmpty();
    }

    @Override
    public List getScheduledTicks(Chunk var1, boolean var2) {
        ArrayList var3 = null;
        ChunkPos var4 = var1.getChunkPos();
        int var5 = (var4.x << 4) - 2;
        int var6 = var5 + 16 + 2;
        int var7 = (var4.z << 4) - 2;
        int var8 = var7 + 16 + 2;

        for (int var9 = 0; var9 < 2; var9++) {
            Iterator var10;
            if (var9 == 0) {
                var10 = this.scheduledTicks.iterator();
            } else {
                var10 = this.field_6729.iterator();
                if (!this.field_6729.isEmpty()) {
                    LOGGER.debug("toBeTicked = " + this.field_6729.size());
                }
            }

            while (var10.hasNext()) {
                ScheduledTick var11 = (ScheduledTick)var10.next();
                if (var11.x >= var5 && var11.x < var6 && var11.z >= var7 && var11.z < var8) {
                    if (var2) {
                        this.field_2811.remove(var11);
                        var10.remove();
                    }

                    if (var3 == null) {
                        var3 = new ArrayList();
                    }

                    var3.add(var11);
                }
            }
        }

        return var3;
    }

    @Override
    public void checkChunk(Entity var1, boolean var2) {
        if (!this.server.shouldSpawnAnimals() && (var1 instanceof AnimalEntity || var1 instanceof WaterCreatureEntity)) {
            var1.remove();
        }

        if (!this.server.shouldSpawnNpcs() && var1 instanceof Tradable) {
            var1.remove();
        }

        super.checkChunk(var1, var2);
    }

    @Override
    protected ChunkProvider getChunkCache() {
        ChunkStorage var1 = this.saveHandler.getChunkWriter(this.dimension);
        this.chunkCache = new ServerChunkProvider(this, var1, this.dimension.createChunkGenerator());
        return this.chunkCache;
    }

    public List method_2134(int var1, int var2, int var3, int var4, int var5, int var6) {
        ArrayList var7 = new ArrayList();

        for (int var8 = 0; var8 < this.blockEntities.size(); var8++) {
            BlockEntity var9 = (BlockEntity)this.blockEntities.get(var8);
            if (var9.x >= var1 && var9.y >= var2 && var9.z >= var3 && var9.x < var4 && var9.y < var5 && var9.z < var6) {
                var7.add(var9);
            }
        }

        return var7;
    }

    @Override
    public boolean method_3637(PlayerEntity var1, int var2, int var3, int var4) {
        return !this.server.method_5385(this, var2, var3, var4, var1);
    }

    @Override
    protected void setPropertiesInitialized(LevelInfo var1) {
        if (this.field_2818 == null) {
            this.field_2818 = new IntObjectStorage();
        }

        if (this.field_2811 == null) {
            this.field_2811 = new HashSet();
        }

        if (this.scheduledTicks == null) {
            this.scheduledTicks = new TreeSet();
        }

        this.init(var1);
        super.setPropertiesInitialized(var1);
    }

    protected void init(LevelInfo var1) {
        if (!this.dimension.containsWorldSpawn()) {
            this.levelProperties.setSpawnPos(0, this.dimension.getAverageYLevel(), 0);
        } else {
            this.field_4523 = true;
            LayeredBiomeSource var2 = this.dimension.biomeSource;
            List var3 = var2.getBiomes();
            Random var4 = new Random(this.getSeed());
            Vec3i var5 = var2.method_3855(0, 0, 256, var3, var4);
            int var6 = 0;
            int var7 = this.dimension.getAverageYLevel();
            int var8 = 0;
            if (var5 != null) {
                var6 = var5.x;
                var8 = var5.z;
            } else {
                LOGGER.warn("Unable to find spawn biome");
            }

            int var9 = 0;

            while (!this.dimension.isSpawnableBlock(var6, var8)) {
                var6 += var4.nextInt(64) - var4.nextInt(64);
                var8 += var4.nextInt(64) - var4.nextInt(64);
                if (++var9 == 1000) {
                    break;
                }
            }

            this.levelProperties.setSpawnPos(var6, var7, var8);
            this.field_4523 = false;
            if (var1.hasBonusChest()) {
                this.placeBonusChest();
            }
        }
    }

    protected void placeBonusChest() {
        BonusChestFeature var1 = new BonusChestFeature(field_2817, 10);

        for (int var2 = 0; var2 < 10; var2++) {
            int var3 = this.levelProperties.getSpawnX() + this.random.nextInt(6) - this.random.nextInt(6);
            int var4 = this.levelProperties.getSpawnZ() + this.random.nextInt(6) - this.random.nextInt(6);
            int var5 = this.method_3708(var3, var4) + 1;
            if (var1.method_4028(this, this.random, var3, var5, var4)) {
                break;
            }
        }
    }

    public BlockPos getWorldSpawn() {
        return this.dimension.getWorldSpawn();
    }

    public void save(boolean var1, ProgressListener var2) {
        if (this.chunkProvider.isSavingEnabled()) {
            if (var2 != null) {
                var2.setTitle("Saving level");
            }

            this.method_2132();
            if (var2 != null) {
                var2.setTask("Saving chunks");
            }

            this.chunkProvider.saveChunks(var1, var2);

            for (Chunk var5 : Lists.newArrayList(this.chunkCache.getChunks())) {
                if (var5 != null && !this.playerWorldManager.method_8116(var5.chunkX, var5.chunkZ)) {
                    this.chunkCache.scheduleUnload(var5.chunkX, var5.chunkZ);
                }
            }
        }
    }

    public void method_5323() {
        if (this.chunkProvider.isSavingEnabled()) {
            this.chunkProvider.flushChunks();
        }
    }

    protected void method_2132() {
        this.readSaveLock();
        this.saveHandler.saveWorld(this.levelProperties, this.server.getPlayerManager().getUserData());
        this.persistentStateManager.save();
    }

    @Override
    protected void onEntitySpawned(Entity var1) {
        super.onEntitySpawned(var1);
        this.field_2818.set(var1.getEntityId(), var1);
        Entity[] var2 = var1.getParts();
        if (var2 != null) {
            for (int var3 = 0; var3 < var2.length; var3++) {
                this.field_2818.set(var2[var3].getEntityId(), var2[var3]);
            }
        }
    }

    @Override
    protected void onEntityRemoved(Entity var1) {
        super.onEntityRemoved(var1);
        this.field_2818.remove(var1.getEntityId());
        Entity[] var2 = var1.getParts();
        if (var2 != null) {
            for (int var3 = 0; var3 < var2.length; var3++) {
                this.field_2818.remove(var2[var3].getEntityId());
            }
        }
    }

    @Override
    public Entity getEntityById(int var1) {
        return (Entity)this.field_2818.get(var1);
    }

    @Override
    public boolean addEntity(Entity var1) {
        if (super.addEntity(var1)) {
            this.server.getPlayerManager().sendToAround(var1.x, var1.y, var1.z, 512.0, this.dimension.dimensionType, new EntitySpawnGlobalS2CPacket(var1));
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void sendEntityStatus(Entity var1, byte var2) {
        this.getEntityTracker().sendToAllTrackingEntities(var1, new EntityStatusS2CPacket(var1, var2));
    }

    @Override
    public Explosion createExplosion(Entity var1, double var2, double var4, double var6, float var8, boolean var9, boolean var10) {
        Explosion var11 = new Explosion(this, var1, var2, var4, var6, var8);
        var11.createFire = var9;
        var11.destructive = var10;
        var11.collectBlocksAndDamageEntities();
        var11.affectWorld(false);
        if (!var10) {
            var11.affectedBlocks.clear();
        }

        for (PlayerEntity var13 : this.playerEntities) {
            if (var13.squaredDistanceTo(var2, var4, var6) < 4096.0) {
                ((ServerPlayerEntity)var13)
                    .networkHandler
                    .sendPacket(new ExplosionS2CPacket(var2, var4, var6, var8, var11.affectedBlocks, (Vec3d)var11.getAffectedPlayers().get(var13)));
            }
        }

        return var11;
    }

    @Override
    public void method_3654(int var1, int var2, int var3, Block var4, int var5, int var6) {
        BlockAction var7 = new BlockAction(var1, var2, var3, var4, var5, var6);

        for (BlockAction var9 : this.field_2815[this.field_2816]) {
            if (var9.equals(var7)) {
                return;
            }
        }

        this.field_2815[this.field_2816].add(var7);
    }

    private void method_2131() {
        while (!this.field_2815[this.field_2816].isEmpty()) {
            int var1 = this.field_2816;
            this.field_2816 ^= 1;

            for (BlockAction var3 : this.field_2815[var1]) {
                if (this.method_2137(var3)) {
                    this.server
                        .getPlayerManager()
                        .sendToAround(
                            var3.method_3810(),
                            var3.method_3811(),
                            var3.method_3812(),
                            64.0,
                            this.dimension.dimensionType,
                            new BlockActionS2CPacket(
                                var3.method_3810(), var3.method_3811(), var3.method_3812(), var3.getBlock(), var3.getType(), var3.getData()
                            )
                        );
                }
            }

            this.field_2815[var1].clear();
        }
    }

    private boolean method_2137(BlockAction var1) {
        Block var2 = this.getBlock(var1.method_3810(), var1.method_3811(), var1.method_3812());
        return var2 == var1.getBlock()
            ? var2.method_435(this, var1.method_3810(), var1.method_3811(), var1.method_3812(), var1.getType(), var1.getData())
            : false;
    }

    public void close() {
        this.saveHandler.clear();
    }

    @Override
    protected void tickWeather() {
        boolean var1 = this.isRaining();
        super.tickWeather();
        if (this.rainGradientPrev != this.rainGradient) {
            this.server.getPlayerManager().sendToDimension(new GameStateChangeS2CPacket(7, this.rainGradient), this.dimension.dimensionType);
        }

        if (this.thunderGradientPrev != this.thunderGradient) {
            this.server.getPlayerManager().sendToDimension(new GameStateChangeS2CPacket(8, this.thunderGradient), this.dimension.dimensionType);
        }

        if (var1 != this.isRaining()) {
            if (var1) {
                this.server.getPlayerManager().sendToAll(new GameStateChangeS2CPacket(2, 0.0F));
            } else {
                this.server.getPlayerManager().sendToAll(new GameStateChangeS2CPacket(1, 0.0F));
            }

            this.server.getPlayerManager().sendToAll(new GameStateChangeS2CPacket(7, this.rainGradient));
            this.server.getPlayerManager().sendToAll(new GameStateChangeS2CPacket(8, this.thunderGradient));
        }
    }

    @Override
    protected int getNextMapId() {
        return this.server.getPlayerManager().getViewDistance();
    }

    public MinecraftServer getServer() {
        return this.server;
    }

    public EntityTracker getEntityTracker() {
        return this.entityTracker;
    }

    public PlayerWorldManager getPlayerWorldManager() {
        return this.playerWorldManager;
    }

    public PortalTeleporter getPortalTeleporter() {
        return this.portalTeleporter;
    }

    public void method_8132(String var1, double var2, double var4, double var6, int var8, double var9, double var11, double var13, double var15) {
        ParticleS2CPacket var17 = new ParticleS2CPacket(
            var1, (float)var2, (float)var4, (float)var6, (float)var9, (float)var11, (float)var13, (float)var15, var8
        );

        for (int var18 = 0; var18 < this.playerEntities.size(); var18++) {
            ServerPlayerEntity var19 = (ServerPlayerEntity)this.playerEntities.get(var18);
            BlockPos var20 = var19.getPosition();
            double var21 = var2 - var20.x;
            double var23 = var4 - var20.y;
            double var25 = var6 - var20.z;
            double var27 = var21 * var21 + var23 * var23 + var25 * var25;
            if (var27 <= 256.0) {
                var19.networkHandler.sendPacket(var17);
            }
        }
    }
}

