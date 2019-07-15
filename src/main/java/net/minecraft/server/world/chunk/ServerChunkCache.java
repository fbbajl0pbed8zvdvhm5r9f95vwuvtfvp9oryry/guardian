package net.minecraft.server.world.chunk;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.ChunkHolder;
import net.minecraft.server.ChunkMap;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.unmapped.C_27121018;
import net.minecraft.unmapped.C_41155727;
import net.minecraft.unmapped.C_60332046;
import net.minecraft.unmapped.C_61669465;
import net.minecraft.unmapped.C_74621486;
import net.minecraft.unmapped.C_94545702;
import net.minecraft.util.BlockableEventLoop;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.SectionPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.BlockView;
import net.minecraft.world.GameRules;
import net.minecraft.world.LightType;
import net.minecraft.world.NaturalSpawner;
import net.minecraft.world.World;
import net.minecraft.world.WorldData;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.storage.SavedDataStorage;

public class ServerChunkCache extends ChunkSource {
    private static final int f_61101671 = (int)Math.pow(17.0, 2.0);
    private static final List<ChunkStatus> f_04831459 = ChunkStatus.m_82504149();
    private final C_41155727 f_68956462;
    private final AbstractChunkGenerator<?> generator;
    private final ServerWorld world;
    private final Thread f_50264301;
    private final ChunkMap f_30559579;
    private final ServerChunkCache.C_93634876 f_87754918;
    public final C_60332046 f_66201429;
    private final SavedDataStorage f_66959253;
    private long f_86752768;
    private boolean f_83678066 = true;
    private boolean f_11324694 = true;
    private final long[] f_29215210 = new long[4];
    private final ChunkStatus[] f_85832170 = new ChunkStatus[4];
    private final ChunkAccess[] f_64459168 = new ChunkAccess[4];

    public ServerChunkCache(
        ServerWorld serverWorld,
        File file,
        DataFixer dataFixer,
        StructureManager structureManager,
        Executor executor,
        AbstractChunkGenerator<?> abstractChunkGenerator,
        int i,
        C_27121018 c_27121018,
        Supplier<SavedDataStorage> supplier
    ) {
        this.world = serverWorld;
        this.f_87754918 = new ServerChunkCache.C_93634876(serverWorld);
        this.generator = abstractChunkGenerator;
        this.f_50264301 = Thread.currentThread();
        File file2 = serverWorld.getDimension().getType().getDir(file);
        File file3 = new File(file2, "data");
        file3.mkdirs();
        this.f_66959253 = new SavedDataStorage(file3, dataFixer);
        this.f_66201429 = new C_60332046(
            serverWorld, file, dataFixer, structureManager, executor, this.f_87754918, this, this.getGenerator(), c_27121018, supplier, i
        );
        this.f_30559579 = this.f_66201429.m_77331163();
        this.f_68956462 = this.f_66201429.m_64107165();
        this.m_06150295();
    }

    public ChunkMap m_01002137() {
        return this.f_30559579;
    }

    @Nullable
    private ChunkHolder m_59150326(long l) {
        return this.f_66201429.m_85625761(l);
    }

    public int m_49309773() {
        return this.f_66201429.m_79453447();
    }

    private void m_85589428(long l, ChunkAccess chunkAccess, ChunkStatus chunkStatus) {
        for (int i = 3; i > 0; i--) {
            this.f_29215210[i] = this.f_29215210[i - 1];
            this.f_85832170[i] = this.f_85832170[i - 1];
            this.f_64459168[i] = this.f_64459168[i - 1];
        }

        this.f_29215210[0] = l;
        this.f_85832170[0] = chunkStatus;
        this.f_64459168[0] = chunkAccess;
    }

    @Nullable
    @Override
    public ChunkAccess getChunk(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        if (Thread.currentThread() != this.f_50264301) {
            return CompletableFuture.<ChunkAccess>supplyAsync(() -> this.getChunk(i, j, chunkStatus, bl), this.f_87754918).join();
        }

        long l = ChunkPos.toLong(i, j);

        for (int k = 0; k < 4; k++) {
            if (l == this.f_29215210[k] && chunkStatus == this.f_85832170[k]) {
                ChunkAccess chunkAccess = this.f_64459168[k];
                if (chunkAccess != null || !bl) {
                    return chunkAccess;
                }
            }
        }

        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> completableFuture = this.m_12466789(i, j, chunkStatus, bl);
        this.f_87754918.managedBlock(completableFuture::isDone);
        ChunkAccess chunkAccess2 = completableFuture.join().map(chunkAccess -> (ChunkAccess)chunkAccess, c_79647026 -> {
            if (bl) {
                throw new IllegalStateException("Chunk not there when requested: " + c_79647026);
            } else {
                return null;
            }
        });
        this.m_85589428(l, chunkAccess2, chunkStatus);
        return chunkAccess2;
    }

    @Nullable
    @Override
    public WorldChunk m_52120779(int i, int j) {
        if (Thread.currentThread() != this.f_50264301) {
            return null;
        }

        long l = ChunkPos.toLong(i, j);

        for (int k = 0; k < 4; k++) {
            if (l == this.f_29215210[k] && this.f_85832170[k] == ChunkStatus.FULL_CHUNK) {
                ChunkAccess chunkAccess = this.f_64459168[k];
                return chunkAccess instanceof WorldChunk ? (WorldChunk)chunkAccess : null;
            }
        }

        ChunkHolder chunkHolder = this.m_59150326(l);
        if (chunkHolder == null) {
            return null;
        }

        Either<ChunkAccess, ChunkHolder.C_79647026> either = chunkHolder.m_63280540(ChunkStatus.FULL_CHUNK).getNow(null);
        if (either == null) {
            return null;
        }

        ChunkAccess chunkAccess2 = either.left().orElse(null);
        if (chunkAccess2 != null) {
            this.m_85589428(l, chunkAccess2, ChunkStatus.FULL_CHUNK);
            if (chunkAccess2 instanceof WorldChunk) {
                return (WorldChunk)chunkAccess2;
            }
        }

        return null;
    }

    private void m_06150295() {
        Arrays.fill(this.f_29215210, ChunkPos.INVALID);
        Arrays.fill(this.f_85832170, null);
        Arrays.fill(this.f_64459168, null);
    }

    @Environment(EnvType.CLIENT)
    public CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> m_65050384(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        boolean bl2 = Thread.currentThread() == this.f_50264301;
        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> completableFuture;
        if (bl2) {
            completableFuture = this.m_12466789(i, j, chunkStatus, bl);
            this.f_87754918.managedBlock(completableFuture::isDone);
        } else {
            completableFuture = CompletableFuture.<CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>>>supplyAsync(
                    () -> this.m_12466789(i, j, chunkStatus, bl), this.f_87754918
                )
                .thenCompose(completableFuturex -> (CompletionStage<Either<ChunkAccess, ChunkHolder.C_79647026>>)completableFuturex);
        }

        return completableFuture;
    }

    private CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> m_12466789(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        ChunkPos chunkPos = new ChunkPos(i, j);
        long l = chunkPos.toLong();
        int k = 33 + ChunkStatus.m_18089344(chunkStatus);
        ChunkHolder chunkHolder = this.m_59150326(l);
        if (bl) {
            this.f_68956462.m_02368225(C_61669465.UNKNOWN, chunkPos, k, chunkPos);
            if (this.m_93695798(chunkHolder, k)) {
                C_74621486 c_74621486 = this.world.m_29372137();
                c_74621486.push("chunkLoad");
                this.m_42307027();
                chunkHolder = this.m_59150326(l);
                c_74621486.pop();
                if (this.m_93695798(chunkHolder, k)) {
                    throw new IllegalStateException("No chunk holder after ticket has been added");
                }
            }
        }

        return this.m_93695798(chunkHolder, k) ? ChunkHolder.f_32075045 : chunkHolder.m_76831749(chunkStatus, this.f_66201429);
    }

    private boolean m_93695798(@Nullable ChunkHolder chunkHolder, int i) {
        return chunkHolder == null || chunkHolder.m_45095840() > i;
    }

    @Override
    public boolean m_78010890(int i, int j) {
        ChunkHolder chunkHolder = this.m_59150326(new ChunkPos(i, j).toLong());
        int k = 33 + ChunkStatus.m_18089344(ChunkStatus.FULL_CHUNK);
        return !this.m_93695798(chunkHolder, k);
    }

    @Override
    public BlockView m_16648713(int i, int j) {
        long l = ChunkPos.toLong(i, j);
        ChunkHolder chunkHolder = this.m_59150326(l);
        if (chunkHolder == null) {
            return null;
        }

        int k = f_04831459.size() - 1;

        while (true) {
            ChunkStatus chunkStatus = f_04831459.get(k);
            Optional<ChunkAccess> optional = chunkHolder.m_41494639(chunkStatus).getNow(ChunkHolder.f_84074002).left();
            if (optional.isPresent()) {
                return optional.get();
            }

            if (chunkStatus == ChunkStatus.LIGHTED.m_49204464()) {
                return null;
            }

            k--;
        }
    }

    public World m_75338665() {
        return this.world;
    }

    public boolean m_76590268() {
        return this.f_87754918.runNextTask();
    }

    private boolean m_42307027() {
        boolean bl = this.f_68956462.m_97279282(this.f_66201429);
        boolean bl2 = this.f_66201429.m_51303436();
        if (!bl && !bl2) {
            return false;
        }

        this.m_06150295();
        return true;
    }

    @Override
    public boolean m_58065033(Entity entity) {
        long l = ChunkPos.toLong(MathHelper.floor(entity.x) >> 4, MathHelper.floor(entity.z) >> 4);
        return this.m_53691047(l, ChunkHolder::m_55678831);
    }

    @Override
    public boolean m_15297547(ChunkPos chunkPos) {
        return this.m_53691047(chunkPos.toLong(), ChunkHolder::m_55678831);
    }

    @Override
    public boolean m_08795432(BlockPos blockPos) {
        long l = ChunkPos.toLong(blockPos.getX() >> 4, blockPos.getZ() >> 4);
        return this.m_53691047(l, ChunkHolder::m_37476313);
    }

    public boolean m_04323439(Entity entity) {
        long l = ChunkPos.toLong(MathHelper.floor(entity.x) >> 4, MathHelper.floor(entity.z) >> 4);
        return this.m_53691047(l, ChunkHolder::m_76116656);
    }

    private boolean m_53691047(long l, Function<ChunkHolder, CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>>> function) {
        ChunkHolder chunkHolder = this.m_59150326(l);
        if (chunkHolder == null) {
            return false;
        }

        Either<WorldChunk, ChunkHolder.C_79647026> either = function.apply(chunkHolder).getNow(ChunkHolder.f_18643398);
        return either.left().isPresent();
    }

    public void m_64303010(boolean bl) {
        this.m_42307027();
        this.f_66201429.m_31625480(bl);
    }

    @Override
    public void close() throws IOException {
        this.m_64303010(true);
        this.f_30559579.close();
        this.f_66201429.close();
    }

    @Override
    public void tick(BooleanSupplier booleanSupplier) {
        this.world.m_29372137().push("purge");
        this.f_68956462.m_81131323();
        this.m_42307027();
        this.world.m_29372137().swap("chunks");
        this.m_24692602();
        this.world.m_29372137().swap("unload");
        this.f_66201429.m_28798491(booleanSupplier);
        this.world.m_29372137().pop();
        this.m_06150295();
    }

    private void m_24692602() {
        long l = this.world.getTime();
        long m = l - this.f_86752768;
        this.f_86752768 = l;
        WorldData worldData = this.world.getData();
        boolean bl = worldData.getGeneratorType() == WorldGeneratorType.DEBUG_ALL_BLOCK_STATES;
        boolean bl2 = this.world.getGameRules().getBoolean(GameRules.DO_MOB_SPAWNING);
        if (!bl) {
            this.world.m_29372137().push("pollingChunks");
            int i = this.world.getGameRules().getInt(GameRules.RANDOM_TICK_SPEED);
            BlockPos blockPos = this.world.getSpawnPoint();
            boolean bl3 = worldData.getTime() % 400L == 0L;
            this.world.m_29372137().push("naturalSpawnCount");
            int j = this.f_68956462.m_91747579();
            MobCategory[] mobCategorys = MobCategory.values();
            Object2IntMap<MobCategory> object2IntMap = this.world.m_19392405();
            this.world.m_29372137().pop();
            this.f_66201429
                .m_35163247()
                .forEach(
                    chunkHolder -> {
                        Optional<WorldChunk> optional = chunkHolder.m_55678831().getNow(ChunkHolder.f_18643398).left();
                        if (optional.isPresent()) {
                            WorldChunk worldChunk = optional.get();
                            this.world.m_29372137().push("broadcast");
                            chunkHolder.sendChanges(worldChunk);
                            this.world.m_29372137().pop();
                            ChunkPos chunkPos = chunkHolder.getPos();
                            if (!this.f_66201429.m_31313483(chunkPos)) {
                                worldChunk.setInhabitedTime(worldChunk.getInhabitedTime() + m);
                                if (bl2 && (this.f_83678066 || this.f_11324694) && this.world.getWorldBorder().contains(worldChunk.getPos())) {
                                    this.world.m_29372137().push("spawner");

                                    for (MobCategory mobCategory : mobCategorys) {
                                        if (mobCategory != MobCategory.MISC
                                            && (!mobCategory.isPeaceful() || this.f_11324694)
                                            && (mobCategory.isPeaceful() || this.f_83678066)
                                            && (!mobCategory.isRare() || bl3)) {
                                            int k = mobCategory.getCap() * j / f_61101671;
                                            if (object2IntMap.getInt(mobCategory) <= k) {
                                                NaturalSpawner.tick(mobCategory, this.world, worldChunk, blockPos);
                                            }
                                        }
                                    }

                                    this.world.m_29372137().pop();
                                }

                                this.world.m_16299344(worldChunk, i);
                            }
                        }
                    }
                );
            this.world.m_29372137().push("customSpawners");
            if (bl2) {
                this.generator.m_24100391(this.world, this.f_83678066, this.f_11324694);
            }

            this.world.m_29372137().pop();
            this.world.m_29372137().pop();
        }

        this.f_66201429.m_74253027();
    }

    @Override
    public String getDebugInfo() {
        return "ServerChunkCache: " + this.size();
    }

    @VisibleForTesting
    public int m_95112775() {
        return this.f_87754918.getPendingTasksCount();
    }

    @Override
    public AbstractChunkGenerator<?> getGenerator() {
        return this.generator;
    }

    public int size() {
        return this.f_66201429.m_92923281();
    }

    public void m_17007416(BlockPos blockPos) {
        int i = blockPos.getX() >> 4;
        int j = blockPos.getZ() >> 4;
        ChunkHolder chunkHolder = this.m_59150326(ChunkPos.toLong(i, j));
        if (chunkHolder != null) {
            chunkHolder.onBlockChanged(blockPos.getX() & 15, blockPos.getY(), blockPos.getZ() & 15);
        }
    }

    @Override
    public void m_52243058(LightType lightType, SectionPos sectionPos) {
        this.f_87754918.execute(() -> {
            ChunkHolder chunkHolder = this.m_59150326(sectionPos.toChunkPos().toLong());
            if (chunkHolder != null) {
                chunkHolder.m_88239860(lightType, sectionPos.y());
            }
        });
    }

    public <T> void m_94955033(C_61669465<T> c_61669465, ChunkPos chunkPos, int i, T object) {
        this.f_68956462.m_21213213(c_61669465, chunkPos, i, object);
    }

    public <T> void m_81147796(C_61669465<T> c_61669465, ChunkPos chunkPos, int i, T object) {
        this.f_68956462.m_78148001(c_61669465, chunkPos, i, object);
    }

    @Override
    public void m_51642709(ChunkPos chunkPos, boolean bl) {
        this.f_68956462.m_94365818(chunkPos, bl);
    }

    public void m_03398161(ServerPlayerEntity serverPlayerEntity) {
        this.f_66201429.m_06365436(serverPlayerEntity);
    }

    public void m_10706321(Entity entity) {
        this.f_66201429.m_60719704(entity);
    }

    public void m_41132996(Entity entity) {
        this.f_66201429.m_27109927(entity);
    }

    public void m_74378524(Entity entity, Packet<?> packet) {
        this.f_66201429.m_03263688(entity, packet);
    }

    public void m_94809627(Entity entity, Packet<?> packet) {
        this.f_66201429.m_15658954(entity, packet);
    }

    public void m_12981703(int i) {
        this.f_66201429.m_77213616(i);
    }

    @Override
    public void m_31486492(boolean bl, boolean bl2) {
        this.f_83678066 = bl;
        this.f_11324694 = bl2;
    }

    @Environment(EnvType.CLIENT)
    public String m_96423619(ChunkPos chunkPos) {
        return this.f_66201429.m_25963090(chunkPos);
    }

    public SavedDataStorage m_09238577() {
        return this.f_66959253;
    }

    public C_94545702 m_16643113() {
        return this.f_66201429.m_47486040();
    }

    final class C_93634876 extends BlockableEventLoop<Runnable> {
        private C_93634876(World world) {
            super("Chunk source main thread executor for " + Registry.DIMENSION_TYPE.getKey(world.getDimension().getType()));
        }

        @Override
        protected Runnable wrapTask(Runnable runnable) {
            return runnable;
        }

        @Override
        protected boolean shouldRun(Runnable runnable) {
            return true;
        }

        @Override
        protected boolean shouldScheduleTasks() {
            return true;
        }

        @Override
        protected Thread getThread() {
            return ServerChunkCache.this.f_50264301;
        }

        @Override
        protected boolean runNextTask() {
            if (ServerChunkCache.this.m_42307027()) {
                return true;
            }

            ServerChunkCache.this.f_30559579.m_20819690();
            return super.runNextTask();
        }
    }
}

