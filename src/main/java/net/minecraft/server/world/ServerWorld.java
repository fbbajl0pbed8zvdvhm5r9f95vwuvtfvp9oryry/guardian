package net.minecraft.server.world;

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
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.entity.living.mob.passive.Npc;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.mob.water.WaterMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.AddGlobalEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockEventS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEventS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.GameEventS2CPacket;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.scoreboard.SavedScoreboardData;
import net.minecraft.server.ChunkMap;
import net.minecraft.server.EntityMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.scoreboard.ServerScoreboard;
import net.minecraft.server.world.chunk.ServerChunkCache;
import net.minecraft.util.Int2ObjectHashMap;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.Difficulty;
import net.minecraft.world.NaturalSpawner;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biome__SpawnEntry;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;
import net.minecraft.world.chunk.storage.ChunkStorage;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.gen.feature.BonusChestFeature;
import net.minecraft.world.gen.structure.LootEntry;
import net.minecraft.world.storage.WorldStorage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerWorld extends World {
    private static final Logger LOGGER = LogManager.getLogger();
    private final MinecraftServer server;
    private final EntityMap entityMap;
    private final ChunkMap chunkMap;
    private Set scheduledTicks;
    private TreeSet scheduledTicksInOrder;
    public ServerChunkCache chunkCache;
    public boolean savingDisabled;
    private boolean allPlayersSleeping;
    private int idleTimeout;
    private final PortalForcer portalForcer;
    private final NaturalSpawner naturalSpawner = new NaturalSpawner();
    private ServerWorld__BlockEventQueue[] blockEvents = new ServerWorld__BlockEventQueue[]{
        new ServerWorld__BlockEventQueue(null), new ServerWorld__BlockEventQueue(null)
    };
    private int nextBlockEventQueueIndex;
    private static final LootEntry[] BONUS_CHEST_LOOT_ENTRIES = new LootEntry[]{
        new LootEntry(Items.STICK, 0, 1, 3, 10),
        new LootEntry(Item.byBlock(Blocks.PLANKS), 0, 1, 3, 10),
        new LootEntry(Item.byBlock(Blocks.LOG), 0, 1, 3, 10),
        new LootEntry(Items.STONE_AXE, 0, 1, 1, 3),
        new LootEntry(Items.WOODEN_AXE, 0, 1, 1, 5),
        new LootEntry(Items.STONE_PICKAXE, 0, 1, 1, 3),
        new LootEntry(Items.WOODEN_PICKAXE, 0, 1, 1, 5),
        new LootEntry(Items.APPLE, 0, 2, 3, 5),
        new LootEntry(Items.BREAD, 0, 2, 3, 3),
        new LootEntry(Item.byBlock(Blocks.LOG2), 0, 1, 3, 10)
    };
    private List scheduledTicksThisTick = new ArrayList();
    private Int2ObjectHashMap entitiesById;

    public ServerWorld(MinecraftServer var1, WorldStorage var2, String var3, int var4, WorldSettings var5, Profiler var6) {
        super(var2, var3, var5, Dimension.fromId(var4), var6);
        this.server = var1;
        this.entityMap = new EntityMap(this);
        this.chunkMap = new ChunkMap(this);
        if (this.entitiesById == null) {
            this.entitiesById = new Int2ObjectHashMap();
        }

        if (this.scheduledTicks == null) {
            this.scheduledTicks = new HashSet();
        }

        if (this.scheduledTicksInOrder == null) {
            this.scheduledTicksInOrder = new TreeSet();
        }

        this.portalForcer = new PortalForcer(this);
        this.scoreboard = new ServerScoreboard(var1);
        SavedScoreboardData var7 = (SavedScoreboardData)this.savedDataStorage.load(SavedScoreboardData.class, "scoreboard");
        if (var7 == null) {
            var7 = new SavedScoreboardData();
            this.savedDataStorage.set("scoreboard", var7);
        }

        var7.setScoreboard(this.scoreboard);
        ((ServerScoreboard)this.scoreboard).setSavedData(var7);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getData().isHardcore() && this.difficulty != Difficulty.HARD) {
            this.difficulty = Difficulty.HARD;
        }

        this.dimension.biomeSource.tick();
        if (this.canSkipNight()) {
            if (this.getGameRules().getBoolean("doDaylightCycle")) {
                long var1 = this.data.getTimeOfDay() + 24000L;
                this.data.setTimeOfDay(var1 - var1 % 24000L);
            }

            this.wakeSleepingPlayers();
        }

        this.profiler.push("mobSpawner");
        if (this.getGameRules().getBoolean("doMobSpawning")) {
            this.naturalSpawner.tick(this, this.spawnAnimals, this.spawnMonsters, this.data.getTime() % 400L == 0L);
        }

        this.profiler.swap("chunkSource");
        this.chunkSource.tick();
        int var3 = this.calculateAmbientDarkness(1.0F);
        if (var3 != this.ambientDarkness) {
            this.ambientDarkness = var3;
        }

        this.data.setTime(this.data.getTime() + 1L);
        if (this.getGameRules().getBoolean("doDaylightCycle")) {
            this.data.setTimeOfDay(this.data.getTimeOfDay() + 1L);
        }

        this.profiler.swap("tickPending");
        this.doScheduledTicks(false);
        this.profiler.swap("tickBlocks");
        this.tickChunks();
        this.profiler.swap("chunkMap");
        this.chunkMap.tick();
        this.profiler.swap("village");
        this.villages.tick();
        this.villageSiege.tick();
        this.profiler.swap("portalForcer");
        this.portalForcer.tick(this.getTime());
        this.profiler.pop();
        this.doBlockEvents();
    }

    public Biome__SpawnEntry pickSpawnEntry(MobCategory var1, int var2, int var3, int var4) {
        List var5 = this.getChunkSource().getSpawnEntries(var1, var2, var3, var4);
        return var5 != null && !var5.isEmpty() ? (Biome__SpawnEntry)WeightedPicker.pick(this.random, var5) : null;
    }

    @Override
    public void updatePlayersSleepingStatus() {
        this.allPlayersSleeping = !this.players.isEmpty();

        for (PlayerEntity var2 : this.players) {
            if (!var2.isSleeping()) {
                this.allPlayersSleeping = false;
                break;
            }
        }
    }

    protected void wakeSleepingPlayers() {
        this.allPlayersSleeping = false;

        for (PlayerEntity var2 : this.players) {
            if (var2.isSleeping()) {
                var2.wakeUp(false, false, true);
            }
        }

        this.clearWeather();
    }

    private void clearWeather() {
        this.data.setRainTime(0);
        this.data.setRaining(false);
        this.data.setThunderTime(0);
        this.data.setThundering(false);
    }

    public boolean canSkipNight() {
        if (this.allPlayersSleeping && !this.isMultiplayer) {
            for (PlayerEntity var2 : this.players) {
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
    public void resetSpawnPoint() {
        if (this.data.getSpawnY() <= 0) {
            this.data.setSpawnY(64);
        }

        int var1 = this.data.getSpawnX();
        int var2 = this.data.getSpawnZ();
        int var3 = 0;

        while (this.getSurfaceBlock(var1, var2).getMaterial() == Material.AIR) {
            var1 += this.random.nextInt(8) - this.random.nextInt(8);
            var2 += this.random.nextInt(8) - this.random.nextInt(8);
            if (++var3 == 10000) {
                break;
            }
        }

        this.data.setSpawnX(var1);
        this.data.setSpawnZ(var2);
    }

    @Override
    protected void tickChunks() {
        super.tickChunks();
        int var1 = 0;
        int var2 = 0;

        for (ChunkPos var4 : this.tickingChunks) {
            int var5 = var4.x * 16;
            int var6 = var4.z * 16;
            this.profiler.push("getChunk");
            WorldChunk var7 = this.getChunkAt(var4.x, var4.z);
            this.tickAmbienceAndLight(var5, var6, var7);
            this.profiler.swap("tickChunk");
            var7.tick(false);
            this.profiler.swap("thunder");
            if (this.random.nextInt(100000) == 0 && this.isRaining() && this.isThundering()) {
                this.randomTickLCG = this.randomTickLCG * 3 + 1013904223;
                int var8 = this.randomTickLCG >> 2;
                int var9 = var5 + (var8 & 15);
                int var10 = var6 + (var8 >> 8 & 15);
                int var11 = this.getPrecipitationHeight(var9, var10);
                if (this.isRaining(var9, var11, var10)) {
                    this.addGlobalEntity(new LightningBoltEntity(this, var9, var11, var10));
                }
            }

            this.profiler.swap("iceandsnow");
            if (this.random.nextInt(16) == 0) {
                this.randomTickLCG = this.randomTickLCG * 3 + 1013904223;
                int var18 = this.randomTickLCG >> 2;
                int var20 = var18 & 15;
                int var22 = var18 >> 8 & 15;
                int var24 = this.getPrecipitationHeight(var20 + var5, var22 + var6);
                if (this.canFreezeNaturally(var20 + var5, var24 - 1, var22 + var6)) {
                    this.setBlock(var20 + var5, var24 - 1, var22 + var6, Blocks.ICE);
                }

                if (this.isRaining() && this.canSnowFall(var20 + var5, var24, var22 + var6, true)) {
                    this.setBlock(var20 + var5, var24, var22 + var6, Blocks.SNOW_LAYER);
                }

                if (this.isRaining()) {
                    Biome var12 = this.getBiome(var20 + var5, var22 + var6);
                    if (var12.isRainy()) {
                        this.getBlock(var20 + var5, var24 - 1, var22 + var6).randomPrecipitationTick(this, var20 + var5, var24 - 1, var22 + var6);
                    }
                }
            }

            this.profiler.swap("tickBlocks");

            for (WorldChunkSection var25 : var7.getSections()) {
                if (var25 != null && var25.hasRandomTickingBlocks()) {
                    for (int var26 = 0; var26 < 3; var26++) {
                        this.randomTickLCG = this.randomTickLCG * 3 + 1013904223;
                        int var13 = this.randomTickLCG >> 2;
                        int var14 = var13 & 15;
                        int var15 = var13 >> 8 & 15;
                        int var16 = var13 >> 16 & 15;
                        var2++;
                        Block var17 = var25.getBlock(var14, var16, var15);
                        if (var17.ticksRandomly()) {
                            var1++;
                            var17.tick(this, var14 + var5, var16 + var25.getOffsetY(), var15 + var6, this.random);
                        }
                    }
                }
            }

            this.profiler.pop();
        }
    }

    @Override
    public boolean willTickThisTick(int var1, int var2, int var3, Block var4) {
        ScheduledTick var5 = new ScheduledTick(var1, var2, var3, var4);
        return this.scheduledTicksThisTick.contains(var5);
    }

    @Override
    public void scheduleTick(int var1, int var2, int var3, Block var4, int var5) {
        this.scheduleTick(var1, var2, var3, var4, var5, 0);
    }

    @Override
    public void scheduleTick(int var1, int var2, int var3, Block var4, int var5, int var6) {
        ScheduledTick var7 = new ScheduledTick(var1, var2, var3, var4);
        byte var8 = 0;
        if (this.doTicksImmediately && var4.getMaterial() != Material.AIR) {
            if (var4.acceptsImmediateTicks()) {
                var8 = 8;
                if (this.isAreaLoaded(var7.x - var8, var7.y - var8, var7.z - var8, var7.x + var8, var7.y + var8, var7.z + var8)) {
                    Block var9 = this.getBlock(var7.x, var7.y, var7.z);
                    if (var9.getMaterial() != Material.AIR && var9 == var7.getBlock()) {
                        var9.tick(this, var7.x, var7.y, var7.z, this.random);
                    }
                }

                return;
            }

            var5 = 1;
        }

        if (this.isAreaLoaded(var1 - var8, var2 - var8, var3 - var8, var1 + var8, var2 + var8, var3 + var8)) {
            if (var4.getMaterial() != Material.AIR) {
                var7.setTime(var5 + this.data.getTime());
                var7.setPriority(var6);
            }

            if (!this.scheduledTicks.contains(var7)) {
                this.scheduledTicks.add(var7);
                this.scheduledTicksInOrder.add(var7);
            }
        }
    }

    @Override
    public void loadScheduledTick(int var1, int var2, int var3, Block var4, int var5, int var6) {
        ScheduledTick var7 = new ScheduledTick(var1, var2, var3, var4);
        var7.setPriority(var6);
        if (var4.getMaterial() != Material.AIR) {
            var7.setTime(var5 + this.data.getTime());
        }

        if (!this.scheduledTicks.contains(var7)) {
            this.scheduledTicks.add(var7);
            this.scheduledTicksInOrder.add(var7);
        }
    }

    @Override
    public void tickEntities() {
        if (this.players.isEmpty()) {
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
    public boolean doScheduledTicks(boolean var1) {
        int var2 = this.scheduledTicksInOrder.size();
        if (var2 != this.scheduledTicks.size()) {
            throw new IllegalStateException("TickNextTick list out of synch");
        }

        if (var2 > 1000) {
            var2 = 1000;
        }

        this.profiler.push("cleaning");

        for (int var3 = 0; var3 < var2; var3++) {
            ScheduledTick var4 = (ScheduledTick)this.scheduledTicksInOrder.first();
            if (!var1 && var4.time > this.data.getTime()) {
                break;
            }

            this.scheduledTicksInOrder.remove(var4);
            this.scheduledTicks.remove(var4);
            this.scheduledTicksThisTick.add(var4);
        }

        this.profiler.pop();
        this.profiler.push("ticking");
        Iterator var14 = this.scheduledTicksThisTick.iterator();

        while (var14.hasNext()) {
            ScheduledTick var15 = (ScheduledTick)var14.next();
            var14.remove();
            byte var5 = 0;
            if (this.isAreaLoaded(var15.x - var5, var15.y - var5, var15.z - var5, var15.x + var5, var15.y + var5, var15.z + var5)) {
                Block var6 = this.getBlock(var15.x, var15.y, var15.z);
                if (var6.getMaterial() != Material.AIR && Block.areEqual(var6, var15.getBlock())) {
                    try {
                        var6.tick(this, var15.x, var15.y, var15.z, this.random);
                    } catch (Throwable var13) {
                        CrashReport var8 = CrashReport.of(var13, "Exception while ticking a block");
                        CrashReportCategory var9 = var8.addCategory("Block being ticked");

                        int var10;
                        try {
                            var10 = this.getBlockMetadata(var15.x, var15.y, var15.z);
                        } catch (Throwable var12) {
                            var10 = -1;
                        }

                        CrashReportCategory.addBlockDetails(var9, var15.x, var15.y, var15.z, var6, var10);
                        throw new CrashException(var8);
                    }
                }
            } else {
                this.scheduleTick(var15.x, var15.y, var15.z, var15.getBlock(), 0);
            }
        }

        this.profiler.pop();
        this.scheduledTicksThisTick.clear();
        return !this.scheduledTicksInOrder.isEmpty();
    }

    @Override
    public List getScheduledTicks(WorldChunk var1, boolean var2) {
        ArrayList var3 = null;
        ChunkPos var4 = var1.getPos();
        int var5 = (var4.x << 4) - 2;
        int var6 = var5 + 16 + 2;
        int var7 = (var4.z << 4) - 2;
        int var8 = var7 + 16 + 2;

        for (int var9 = 0; var9 < 2; var9++) {
            Iterator var10;
            if (var9 == 0) {
                var10 = this.scheduledTicksInOrder.iterator();
            } else {
                var10 = this.scheduledTicksThisTick.iterator();
                if (!this.scheduledTicksThisTick.isEmpty()) {
                    LOGGER.debug("toBeTicked = " + this.scheduledTicksThisTick.size());
                }
            }

            while (var10.hasNext()) {
                ScheduledTick var11 = (ScheduledTick)var10.next();
                if (var11.x >= var5 && var11.x < var6 && var11.z >= var7 && var11.z < var8) {
                    if (var2) {
                        this.scheduledTicks.remove(var11);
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
    public void tickEntity(Entity var1, boolean var2) {
        if (!this.server.shouldSpawnAnimals() && (var1 instanceof AnimalEntity || var1 instanceof WaterMobEntity)) {
            var1.remove();
        }

        if (!this.server.shouldSpawnNpcs() && var1 instanceof Npc) {
            var1.remove();
        }

        super.tickEntity(var1, var2);
    }

    @Override
    protected ChunkSource createChunkCache() {
        ChunkStorage var1 = this.storage.getChunkStorage(this.dimension);
        this.chunkCache = new ServerChunkCache(this, var1, this.dimension.createChunkGenerator());
        return this.chunkCache;
    }

    public List getBlockEntities(int var1, int var2, int var3, int var4, int var5, int var6) {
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
    public boolean canModify(PlayerEntity var1, int var2, int var3, int var4) {
        return !this.server.isSpawnProtected(this, var2, var3, var4, var1);
    }

    @Override
    protected void init(WorldSettings var1) {
        if (this.entitiesById == null) {
            this.entitiesById = new Int2ObjectHashMap();
        }

        if (this.scheduledTicks == null) {
            this.scheduledTicks = new HashSet();
        }

        if (this.scheduledTicksInOrder == null) {
            this.scheduledTicksInOrder = new TreeSet();
        }

        this.initSpawnPoint(var1);
        super.init(var1);
    }

    protected void initSpawnPoint(WorldSettings var1) {
        if (!this.dimension.hasSpawnPoint()) {
            this.data.setSpawnPoint(0, this.dimension.getMinSpawnY(), 0);
        } else {
            this.searchingSpawnPoint = true;
            BiomeSource var2 = this.dimension.biomeSource;
            List var3 = var2.getBiomesForSpawnPoint();
            Random var4 = new Random(this.getSeed());
            BlockPos var5 = var2.findBiome(0, 0, 256, var3, var4);
            int var6 = 0;
            int var7 = this.dimension.getMinSpawnY();
            int var8 = 0;
            if (var5 != null) {
                var6 = var5.x;
                var8 = var5.z;
            } else {
                LOGGER.warn("Unable to find spawn biome");
            }

            int var9 = 0;

            while (!this.dimension.isValidSpawnPoint(var6, var8)) {
                var6 += var4.nextInt(64) - var4.nextInt(64);
                var8 += var4.nextInt(64) - var4.nextInt(64);
                if (++var9 == 1000) {
                    break;
                }
            }

            this.data.setSpawnPoint(var6, var7, var8);
            this.searchingSpawnPoint = false;
            if (var1.generateBonusChest()) {
                this.placeBonusChest();
            }
        }
    }

    protected void placeBonusChest() {
        BonusChestFeature var1 = new BonusChestFeature(BONUS_CHEST_LOOT_ENTRIES, 10);

        for (int var2 = 0; var2 < 10; var2++) {
            int var3 = this.data.getSpawnX() + this.random.nextInt(6) - this.random.nextInt(6);
            int var4 = this.data.getSpawnZ() + this.random.nextInt(6) - this.random.nextInt(6);
            int var5 = this.getSurfaceHeight(var3, var4) + 1;
            if (var1.place(this, this.random, var3, var5, var4)) {
                break;
            }
        }
    }

    public Vec3i getForcedSpawnPoint() {
        return this.dimension.getForcedSpawnPoint();
    }

    public void save(boolean var1, ProgressListener var2) {
        if (this.chunkSource.shouldSave()) {
            if (var2 != null) {
                var2.progressStartNoAbort("Saving level");
            }

            this.saveData();
            if (var2 != null) {
                var2.progressStage("Saving chunks");
            }

            this.chunkSource.save(var1, var2);
        }
    }

    public void flushChunks() {
        if (this.chunkSource.shouldSave()) {
            this.chunkSource.flush();
        }
    }

    protected void saveData() {
        this.checkSessionLock();
        this.storage.saveData(this.data, this.server.getPlayerManager().getSingleplayerData());
        this.savedDataStorage.save();
    }

    @Override
    protected void notifyEntityAdded(Entity var1) {
        super.notifyEntityAdded(var1);
        this.entitiesById.put(var1.getNetworkId(), var1);
        Entity[] var2 = var1.getParts();
        if (var2 != null) {
            for (int var3 = 0; var3 < var2.length; var3++) {
                this.entitiesById.put(var2[var3].getNetworkId(), var2[var3]);
            }
        }
    }

    @Override
    protected void notifyEntityRemoved(Entity var1) {
        super.notifyEntityRemoved(var1);
        this.entitiesById.remove(var1.getNetworkId());
        Entity[] var2 = var1.getParts();
        if (var2 != null) {
            for (int var3 = 0; var3 < var2.length; var3++) {
                this.entitiesById.remove(var2[var3].getNetworkId());
            }
        }
    }

    @Override
    public Entity getEntity(int var1) {
        return (Entity)this.entitiesById.get(var1);
    }

    @Override
    public boolean addGlobalEntity(Entity var1) {
        if (super.addGlobalEntity(var1)) {
            this.server.getPlayerManager().sendPacket(var1.x, var1.y, var1.z, 512.0, this.dimension.id, new AddGlobalEntityS2CPacket(var1));
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void doEntityEvent(Entity var1, byte var2) {
        this.getEntityMap().sendPacketToAll(var1, new EntityEventS2CPacket(var1, var2));
    }

    @Override
    public Explosion explode(Entity var1, double var2, double var4, double var6, float var8, boolean var9, boolean var10) {
        Explosion var11 = new Explosion(this, var1, var2, var4, var6, var8);
        var11.createFire = var9;
        var11.destructive = var10;
        var11.damageEntities();
        var11.damageBlocks(false);
        if (!var10) {
            var11.damagedBlocks.clear();
        }

        for (PlayerEntity var13 : this.players) {
            if (var13.squaredDistanceTo(var2, var4, var6) < 4096.0) {
                ((ServerPlayerEntity)var13)
                    .networkHandler
                    .sendPacket(new ExplosionS2CPacket(var2, var4, var6, var8, var11.damagedBlocks, (Vec3d)var11.getDamagedPlayers().get(var13)));
            }
        }

        return var11;
    }

    @Override
    public void addBlockEvent(int var1, int var2, int var3, Block var4, int var5, int var6) {
        BlockEvent var7 = new BlockEvent(var1, var2, var3, var4, var5, var6);

        for (BlockEvent var9 : this.blockEvents[this.nextBlockEventQueueIndex]) {
            if (var9.equals(var7)) {
                return;
            }
        }

        this.blockEvents[this.nextBlockEventQueueIndex].add(var7);
    }

    private void doBlockEvents() {
        while (!this.blockEvents[this.nextBlockEventQueueIndex].isEmpty()) {
            int var1 = this.nextBlockEventQueueIndex;
            this.nextBlockEventQueueIndex ^= 1;

            for (BlockEvent var3 : this.blockEvents[var1]) {
                if (this.doBlockEvent(var3)) {
                    this.server
                        .getPlayerManager()
                        .sendPacket(
                            var3.getX(),
                            var3.getY(),
                            var3.getZ(),
                            64.0,
                            this.dimension.id,
                            new BlockEventS2CPacket(var3.getX(), var3.getY(), var3.getZ(), var3.getBlock(), var3.getType(), var3.getData())
                        );
                }
            }

            this.blockEvents[var1].clear();
        }
    }

    private boolean doBlockEvent(BlockEvent var1) {
        Block var2 = this.getBlock(var1.getX(), var1.getY(), var1.getZ());
        return var2 == var1.getBlock() ? var2.doEvent(this, var1.getX(), var1.getY(), var1.getZ(), var1.getType(), var1.getData()) : false;
    }

    public void forceSave() {
        this.storage.forceSave();
    }

    @Override
    protected void tickWeather() {
        boolean var1 = this.isRaining();
        super.tickWeather();
        if (this.prevRain != this.rain) {
            this.server.getPlayerManager().sendPacket(new GameEventS2CPacket(7, this.rain), this.dimension.id);
        }

        if (this.prevThunder != this.thunder) {
            this.server.getPlayerManager().sendPacket(new GameEventS2CPacket(8, this.thunder), this.dimension.id);
        }

        if (var1 != this.isRaining()) {
            if (var1) {
                this.server.getPlayerManager().sendPacket(new GameEventS2CPacket(2, 0.0F));
            } else {
                this.server.getPlayerManager().sendPacket(new GameEventS2CPacket(1, 0.0F));
            }

            this.server.getPlayerManager().sendPacket(new GameEventS2CPacket(7, this.rain));
            this.server.getPlayerManager().sendPacket(new GameEventS2CPacket(8, this.thunder));
        }
    }

    @Override
    protected int getChunkViewDistance() {
        return this.server.getPlayerManager().getChunkViewDistance();
    }

    public MinecraftServer getServer() {
        return this.server;
    }

    public EntityMap getEntityMap() {
        return this.entityMap;
    }

    public ChunkMap getChunkMap() {
        return this.chunkMap;
    }

    public PortalForcer getPortalForcer() {
        return this.portalForcer;
    }

    public void addParticle(String var1, double var2, double var4, double var6, int var8, double var9, double var11, double var13, double var15) {
        ParticleS2CPacket var17 = new ParticleS2CPacket(
            var1, (float)var2, (float)var4, (float)var6, (float)var9, (float)var11, (float)var13, (float)var15, var8
        );

        for (int var18 = 0; var18 < this.players.size(); var18++) {
            ServerPlayerEntity var19 = (ServerPlayerEntity)this.players.get(var18);
            Vec3i var20 = var19.getCommandSourceBlockPos();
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

