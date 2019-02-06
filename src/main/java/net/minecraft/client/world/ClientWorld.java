package net.minecraft.client.world;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.entity.particle.FireworksParticles;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.client.world.chunk.ClientChunkCache;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.TagManager;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_03883278;
import net.minecraft.unmapped.C_74621486;
import net.minecraft.util.Tickable;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.map.SavedMapData;
import net.minecraft.world.tick.EmptyTickList;
import net.minecraft.world.tick.TickList;

@Environment(EnvType.CLIENT)
public class ClientWorld extends World {
    private final List<Entity> globalEntities = Lists.newArrayList();
    private final Int2ObjectMap<Entity> entitiesById = new Int2ObjectOpenHashMap<>();
    private final List<BlockEntity> blockEntities = Lists.newArrayList();
    private final ClientPlayNetworkHandler networkHandler;
    private final WorldRenderer worldRenderer;
    private final Minecraft minecraft = Minecraft.getInstance();
    private int f_96164401;
    private int f_74260179;
    private int ambientSoundDelay = this.random.nextInt(12000);
    private Scoreboard scoreboard = new Scoreboard();
    private final Map<String, SavedMapData> maps = Maps.newHashMap();

    public ClientWorld(
        ClientPlayNetworkHandler clientPlayNetworkHandler,
        WorldSettings worldSettings,
        DimensionType dimensionType,
        Difficulty difficulty,
        C_74621486 c_74621486,
        WorldRenderer worldRenderer
    ) {
        super(new WorldData(worldSettings, "MpServer"), dimensionType, (world, dimension) -> new ClientChunkCache((ClientWorld)world), c_74621486, true);
        this.networkHandler = clientPlayNetworkHandler;
        this.worldRenderer = worldRenderer;
        this.getData().setDifficulty(difficulty);
        this.setSpawnPoint(new BlockPos(8, 64, 8));
        this.initAmbientDarkness();
        this.initWeather();
    }

    @Override
    public void tick(BooleanSupplier booleanSupplier) {
        super.tick(booleanSupplier);
        this.tickTime();
        this.m_29372137().swap("blocks");
        this.chunkSource.tick(booleanSupplier);
        this.m_22961896();
        this.m_29372137().pop();
    }

    public Iterable<Entity> m_95018451() {
        return Iterables.concat(this.entitiesById.values(), this.globalEntities);
    }

    public void tickEntities() {
        C_74621486 c_74621486 = this.m_29372137();
        c_74621486.push("entities");
        c_74621486.push("global");

        for (int i = 0; i < this.globalEntities.size(); i++) {
            Entity entity = this.globalEntities.get(i);
            this.m_97911892(entityx -> {
                entityx.ticks++;
                entityx.tick();
            }, entity);
            if (entity.removed) {
                this.globalEntities.remove(i--);
            }
        }

        c_74621486.swap("regular");
        ObjectIterator<Entry<Entity>> objectIterator = this.entitiesById.int2ObjectEntrySet().iterator();

        while (objectIterator.hasNext()) {
            Entry<Entity> entry = objectIterator.next();
            Entity entity2 = entry.getValue();
            if (!entity2.isRiding()) {
                c_74621486.push("tick");
                if (!entity2.removed) {
                    this.m_97911892(this::tickEntity, entity2);
                }

                c_74621486.pop();
                c_74621486.push("remove");
                if (entity2.removed) {
                    objectIterator.remove();
                    this.m_71198084(entity2);
                }

                c_74621486.pop();
            }
        }

        c_74621486.pop();
        this.m_22115664();
        c_74621486.pop();
    }

    public void m_22115664() {
        C_74621486 c_74621486 = this.m_29372137();
        c_74621486.push("blockEntities");
        if (!this.blockEntities.isEmpty()) {
            this.tickingBlockEntities.removeAll(this.blockEntities);
            this.blockEntities.removeAll(this.blockEntities);
            this.blockEntities.clear();
        }

        this.isTickingBlockEntities = true;
        Iterator<BlockEntity> iterator = this.tickingBlockEntities.iterator();

        while (iterator.hasNext()) {
            BlockEntity blockEntity = iterator.next();
            if (!blockEntity.isRemoved() && blockEntity.hasWorld()) {
                BlockPos blockPos = blockEntity.getPos();
                if (this.isChunkLoaded(blockPos) && this.getWorldBorder().contains(blockPos)) {
                    try {
                        c_74621486.push(() -> String.valueOf(BlockEntityType.getKey(blockEntity.getType())));
                        ((Tickable)blockEntity).tick();
                        c_74621486.pop();
                    } catch (Throwable throwable) {
                        CrashReport crashReport = CrashReport.of(throwable, "Ticking block entity");
                        CrashReportCategory crashReportCategory = crashReport.addCategory("Block entity being ticked");
                        blockEntity.populateCrashReport(crashReportCategory);
                        throw new CrashException(crashReport);
                    }
                }
            }

            if (blockEntity.isRemoved()) {
                iterator.remove();
                this.blockEntities.remove(blockEntity);
                if (this.isChunkLoaded(blockEntity.getPos())) {
                    this.getChunk(blockEntity.getPos()).removeBlockEntity(blockEntity.getPos());
                }
            }
        }

        this.isTickingBlockEntities = false;
        c_74621486.swap("pendingBlockEntities");
        if (!this.pendingBlockEntities.isEmpty()) {
            for (int i = 0; i < this.pendingBlockEntities.size(); i++) {
                BlockEntity blockEntity2 = this.pendingBlockEntities.get(i);
                if (!blockEntity2.isRemoved()) {
                    if (!this.blockEntities.contains(blockEntity2)) {
                        this.addBlockEntity(blockEntity2);
                    }

                    if (this.isChunkLoaded(blockEntity2.getPos())) {
                        WorldChunk worldChunk = this.getChunk(blockEntity2.getPos());
                        BlockState blockState = worldChunk.getBlockState(blockEntity2.getPos());
                        worldChunk.setBlockEntity(blockEntity2.getPos(), blockEntity2);
                        this.notifyBlockChanged(blockEntity2.getPos(), blockState, blockState, 3);
                    }
                }
            }

            this.pendingBlockEntities.clear();
        }

        c_74621486.pop();
    }

    public void m_97911892(Consumer<Entity> consumer, Entity entity) {
        try {
            consumer.accept(entity);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Ticking entity");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Entity being ticked");
            entity.populateCrashReport(crashReportCategory);
            throw new CrashException(crashReport);
        }
    }

    public void m_31703470(WorldChunk worldChunk) {
        worldChunk.setLoaded(false);
        this.blockEntities.addAll(worldChunk.getBlockEntities().values());
    }

    @Override
    public boolean isChunkLoaded(int i, int j) {
        return true;
    }

    private void m_22961896() {
        int i = this.minecraft.options.viewDistance;
        int j = MathHelper.floor(this.minecraft.player.x / 16.0);
        int k = MathHelper.floor(this.minecraft.player.z / 16.0);
        if (this.ambientSoundDelay > 0) {
            this.ambientSoundDelay--;
        } else {
            for (int l = 0; l < 10; l++) {
                int m = j + this.f_96164401;
                int n = k + this.f_74260179;
                int o = m * 16;
                int p = n * 16;
                this.f_74260179++;
                if (this.f_74260179 >= i) {
                    this.f_74260179 = -i;
                    this.f_96164401++;
                    if (this.f_96164401 >= i) {
                        this.f_96164401 = -i;
                    }
                }

                WorldChunk worldChunk = this.m_27928573(m, n);
                this.randomTickLCG = this.randomTickLCG * 3 + 1013904223;
                int q = this.randomTickLCG >> 2;
                int r = q & 15;
                int s = q >> 8 & 15;
                int t = q >> 16 & 0xFF;
                double d = this.minecraft.player.squaredDistanceTo(r + 0.5, t + 0.5, s + 0.5);
                if (this.minecraft.player != null && d > 4.0 && d < 256.0) {
                    BlockPos blockPos = new BlockPos(r + o, t, s + p);
                    BlockState blockState = worldChunk.getBlockState(blockPos);
                    r += o;
                    s += p;
                    if (blockState.isAir() && this.getLight(blockPos, 0) <= this.random.nextInt(8) && this.getLight(LightType.SKY, blockPos) <= 0) {
                        this.playSound(
                            r + 0.5, t + 0.5, s + 0.5, SoundEvents.AMBIENT_CAVE, SoundCategory.AMBIENT, 0.7F, 0.8F + this.random.nextFloat() * 0.2F, false
                        );
                        this.ambientSoundDelay = this.random.nextInt(12000) + 6000;
                    }
                }
            }
        }
    }

    public int m_59492290() {
        return this.entitiesById.size();
    }

    public void m_70690634(LightningBoltEntity lightningBoltEntity) {
        this.globalEntities.add(lightningBoltEntity);
    }

    public void m_17512834(int i, ClientPlayerEntity clientPlayerEntity) {
        this.m_99979799(i, clientPlayerEntity);
        this.players.add(clientPlayerEntity);
    }

    public void forceEntity(int i, Entity entity) {
        this.m_99979799(i, entity);
    }

    private void m_99979799(int i, Entity entity) {
        this.removeEntity(i);
        this.entitiesById.put(i, entity);
        this.getChunkSource().getChunk(MathHelper.floor(entity.x / 16.0), MathHelper.floor(entity.z / 16.0), ChunkStatus.FULL_CHUNK, true).addEntity(entity);
    }

    public void removeEntity(int i) {
        Entity entity = this.entitiesById.remove(i);
        if (entity != null) {
            entity.remove();
            this.m_71198084(entity);
        }
    }

    private void m_71198084(Entity entity) {
        if (entity.hasPassengers()) {
            entity.yeetPassengers();
        }

        if (entity.isRiding()) {
            entity.stopRiding();
        }

        if (entity.inChunk) {
            this.m_27928573(entity.chunkX, entity.chunkZ).removeEntity(entity);
        }

        this.players.remove(entity);
    }

    public void m_11330387(WorldChunk worldChunk) {
        for (Entry<Entity> entry : this.entitiesById.int2ObjectEntrySet()) {
            Entity entity = entry.getValue();
            int i = MathHelper.floor(entity.x / 16.0);
            int j = MathHelper.floor(entity.z / 16.0);
            if (i == worldChunk.getPos().x && j == worldChunk.getPos().z) {
                worldChunk.addEntity(entity);
            }
        }
    }

    @Nullable
    @Override
    public Entity getEntity(int i) {
        return this.entitiesById.get(i);
    }

    public void setBlockStateFromPacket(BlockPos blockPos, BlockState blockState) {
        this.setBlockState(blockPos, blockState, 19);
    }

    @Override
    public void disconnect() {
        this.networkHandler.getConnection().disconnect(new TranslatableText("multiplayer.status.quitting"));
    }

    @Override
    protected void tickWeather() {
    }

    public void doRandomDisplayTicks(int i, int j, int k) {
        int l = 32;
        Random random = new Random();
        ItemStack itemStack = this.minecraft.player.getItemInMainHand();
        boolean bl = this.minecraft.interactionManager.getGameMode() == GameMode.CREATIVE
            && !itemStack.isEmpty()
            && itemStack.getItem() == Blocks.BARRIER.asItem();
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int m = 0; m < 667; m++) {
            this.doRandomDisplayTick(i, j, k, 16, random, bl, mutable);
            this.doRandomDisplayTick(i, j, k, 32, random, bl, mutable);
        }
    }

    public void doRandomDisplayTick(int i, int j, int k, int l, Random random, boolean bl, BlockPos.Mutable mutable) {
        int m = i + this.random.nextInt(l) - this.random.nextInt(l);
        int n = j + this.random.nextInt(l) - this.random.nextInt(l);
        int o = k + this.random.nextInt(l) - this.random.nextInt(l);
        mutable.set(m, n, o);
        BlockState blockState = this.getBlockState(mutable);
        blockState.getBlock().randomDisplayTick(blockState, this, mutable, random);
        FluidState fluidState = this.getFluidState(mutable);
        if (!fluidState.isEmpty()) {
            fluidState.randomDisplayTick(this, mutable, random);
            ParticleOptions particleOptions = fluidState.getDripParticle();
            if (particleOptions != null && this.random.nextInt(10) == 0) {
                boolean bl2 = Block.isFaceFull(blockState.getCollisionShape(this, mutable), Direction.DOWN);
                BlockPos blockPos = mutable.down();
                this.addDripParticles(blockPos, this.getBlockState(blockPos), particleOptions, bl2);
            }
        }

        if (bl && blockState.getBlock() == Blocks.BARRIER) {
            this.addParticle(ParticleTypes.BARRIER, m + 0.5F, n + 0.5F, o + 0.5F, 0.0, 0.0, 0.0);
        }
    }

    private void addDripParticles(BlockPos blockPos, BlockState blockState, ParticleOptions particleOptions, boolean bl) {
        if (blockState.getFluidState().isEmpty()) {
            VoxelShape voxelShape = blockState.getCollisionShape(this, blockPos);
            double d = voxelShape.max(Direction.Axis.Y);
            if (d < 1.0) {
                if (bl) {
                    this.addDripParticle(
                        blockPos.getX(), blockPos.getX() + 1, blockPos.getZ(), blockPos.getZ() + 1, blockPos.getY() + 1 - 0.05, particleOptions
                    );
                }
            } else if (!blockState.is(BlockTags.IMPERMEABLE)) {
                double e = voxelShape.min(Direction.Axis.Y);
                if (e > 0.0) {
                    this.addDripParticle(blockPos, particleOptions, voxelShape, blockPos.getY() + e - 0.05);
                } else {
                    BlockPos blockPos2 = blockPos.down();
                    BlockState blockState2 = this.getBlockState(blockPos2);
                    VoxelShape voxelShape2 = blockState2.getCollisionShape(this, blockPos2);
                    double f = voxelShape2.max(Direction.Axis.Y);
                    if (f < 1.0 && blockState2.getFluidState().isEmpty()) {
                        this.addDripParticle(blockPos, particleOptions, voxelShape, blockPos.getY() - 0.05);
                    }
                }
            }
        }
    }

    private void addDripParticle(BlockPos blockPos, ParticleOptions particleOptions, VoxelShape voxelShape, double d) {
        this.addDripParticle(
            blockPos.getX() + voxelShape.min(Direction.Axis.X),
            blockPos.getX() + voxelShape.max(Direction.Axis.X),
            blockPos.getZ() + voxelShape.min(Direction.Axis.Z),
            blockPos.getZ() + voxelShape.max(Direction.Axis.Z),
            d,
            particleOptions
        );
    }

    private void addDripParticle(double d, double e, double f, double g, double h, ParticleOptions particleOptions) {
        this.addParticle(
            particleOptions, MathHelper.m_23874002(this.random.nextDouble(), d, e), h, MathHelper.m_23874002(this.random.nextDouble(), f, g), 0.0, 0.0, 0.0
        );
    }

    public void unloadEntities() {
        ObjectIterator<Entry<Entity>> objectIterator = this.entitiesById.int2ObjectEntrySet().iterator();

        while (objectIterator.hasNext()) {
            Entry<Entity> entry = objectIterator.next();
            Entity entity = entry.getValue();
            if (entity.removed) {
                objectIterator.remove();
                this.m_71198084(entity);
            }
        }
    }

    @Override
    public CrashReportCategory populateCrashReport(CrashReport crashReport) {
        CrashReportCategory crashReportCategory = super.populateCrashReport(crashReport);
        crashReportCategory.add("Server brand", () -> this.minecraft.player.getServerBrand());
        crashReportCategory.add(
            "Server type", () -> this.minecraft.getServer() == null ? "Non-integrated multiplayer server" : "Integrated singleplayer server"
        );
        return crashReportCategory;
    }

    @Override
    public void playSound(
        @Nullable PlayerEntity playerEntity, double d, double e, double f, SoundEvent soundEvent, SoundCategory soundCategory, float g, float h
    ) {
        if (playerEntity == this.minecraft.player) {
            this.playSound(d, e, f, soundEvent, soundCategory, g, h, false);
        }
    }

    @Override
    public void playSound(@Nullable PlayerEntity playerEntity, Entity entity, SoundEvent soundEvent, SoundCategory soundCategory, float f, float g) {
        if (playerEntity == this.minecraft.player) {
            this.minecraft.getSoundManager().play(new C_03883278(soundEvent, soundCategory, entity));
        }
    }

    public void playSound(BlockPos blockPos, SoundEvent soundEvent, SoundCategory soundCategory, float f, float g, boolean bl) {
        this.playSound(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, soundEvent, soundCategory, f, g, bl);
    }

    @Override
    public void playSound(double d, double e, double f, SoundEvent soundEvent, SoundCategory soundCategory, float g, float h, boolean bl) {
        double i = this.minecraft.getCamera().squaredDistanceTo(d, e, f);
        SimpleSoundInstance simpleSoundInstance = new SimpleSoundInstance(soundEvent, soundCategory, g, h, (float)d, (float)e, (float)f);
        if (bl && i > 100.0) {
            double j = Math.sqrt(i) / 40.0;
            this.minecraft.getSoundManager().play(simpleSoundInstance, (int)(j * 20.0));
        } else {
            this.minecraft.getSoundManager().play(simpleSoundInstance);
        }
    }

    @Override
    public void addFireworksParticle(double d, double e, double f, double g, double h, double i, @Nullable NbtCompound nbtCompound) {
        this.minecraft.particleManager.add(new FireworksParticles.Starter(this, d, e, f, g, h, i, this.minecraft.particleManager, nbtCompound));
    }

    @Override
    public void sendPacketToServer(Packet<?> packet) {
        this.networkHandler.sendPacket(packet);
    }

    @Override
    public CraftingManager getCraftingManager() {
        return this.networkHandler.getCraftingManager();
    }

    public void setScoreboard(Scoreboard scoreboard) {
        this.scoreboard = scoreboard;
    }

    @Override
    public void setTimeOfDay(long l) {
        if (l < 0L) {
            l = -l;
            this.getGameRules().set("doDaylightCycle", "false", null);
        } else {
            this.getGameRules().set("doDaylightCycle", "true", null);
        }

        super.setTimeOfDay(l);
    }

    @Override
    public TickList<Block> getBlockTicks() {
        return EmptyTickList.getInstance();
    }

    @Override
    public TickList<Fluid> getFluidTicks() {
        return EmptyTickList.getInstance();
    }

    public ClientChunkCache getChunkSource() {
        return (ClientChunkCache)super.getChunkSource();
    }

    @Nullable
    @Override
    public SavedMapData m_60370760(String string) {
        return this.maps.get(string);
    }

    @Override
    public void m_83496163(SavedMapData savedMapData) {
        this.maps.put(savedMapData.getId(), savedMapData);
    }

    @Override
    public int m_16217915() {
        return 0;
    }

    @Override
    public Scoreboard getScoreboard() {
        return this.scoreboard;
    }

    @Override
    public TagManager getTagManager() {
        return this.networkHandler.getTags();
    }

    @Override
    public void notifyBlockChanged(BlockPos blockPos, BlockState blockState, BlockState blockState2, int i) {
        this.worldRenderer.m_90986344(this, blockPos, blockState, blockState2, i);
    }

    @Override
    public void m_22276279(BlockPos blockPos) {
        this.worldRenderer.m_74927347(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    public void m_34980464(int i, int j, int k) {
        this.worldRenderer.m_84457783(i, j, k);
    }

    @Override
    public void updateBlockMiningProgress(int i, BlockPos blockPos, int j) {
        this.worldRenderer.m_83094077(i, blockPos, j);
    }

    @Override
    public void doGlobalEvent(int i, BlockPos blockPos, int j) {
        this.worldRenderer.m_86253275(i, blockPos, j);
    }

    @Override
    public void doEvent(@Nullable PlayerEntity playerEntity, int i, BlockPos blockPos, int j) {
        try {
            this.worldRenderer.m_13444117(playerEntity, i, blockPos, j);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Playing level event");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Level event being played");
            crashReportCategory.add("Block coordinates", CrashReportCategory.formatPosition(blockPos));
            crashReportCategory.add("Event source", playerEntity);
            crashReportCategory.add("Event type", i);
            crashReportCategory.add("Event data", j);
            throw new CrashException(crashReport);
        }
    }

    @Override
    public void addParticle(ParticleOptions particleOptions, double d, double e, double f, double g, double h, double i) {
        this.worldRenderer.m_57165972(particleOptions, particleOptions.getType().ignoreDistance(), d, e, f, g, h, i);
    }

    @Override
    public void addParticle(ParticleOptions particleOptions, boolean bl, double d, double e, double f, double g, double h, double i) {
        this.worldRenderer.m_57165972(particleOptions, particleOptions.getType().ignoreDistance() || bl, d, e, f, g, h, i);
    }

    @Override
    public void addGlobalParticle(ParticleOptions particleOptions, double d, double e, double f, double g, double h, double i) {
        this.worldRenderer.m_90456491(particleOptions, false, true, d, e, f, g, h, i);
    }

    @Override
    public void m_13125295(ParticleOptions particleOptions, boolean bl, double d, double e, double f, double g, double h, double i) {
        this.worldRenderer.m_90456491(particleOptions, particleOptions.getType().ignoreDistance() || bl, true, d, e, f, g, h, i);
    }
}

