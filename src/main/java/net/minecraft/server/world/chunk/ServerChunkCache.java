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
import net.minecraft.unmapped.C_0971125;
import net.minecraft.unmapped.C_1166271;
import net.minecraft.unmapped.C_5142493;
import net.minecraft.unmapped.C_6792903;
import net.minecraft.unmapped.C_6863048;
import net.minecraft.unmapped.C_9126287;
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
    private static final int f_1100845 = (int)Math.pow(17.0, 2.0);
    private static final List<ChunkStatus> f_3810208 = ChunkStatus.m_3027297();
    private final C_1166271 f_4870492;
    private final AbstractChunkGenerator<?> generator;
    private final ServerWorld world;
    private final Thread f_4151025;
    private final ChunkMap f_4570328;
    private final ServerChunkCache.C_0404052 f_3062548;
    public final C_6792903 f_0774654;
    private final SavedDataStorage f_8923098;
    private long f_8151254;
    private boolean f_1416803 = true;
    private boolean f_3340189 = true;
    private final long[] f_4751044 = new long[4];
    private final ChunkStatus[] f_8971636 = new ChunkStatus[4];
    private final ChunkAccess[] f_7043100 = new ChunkAccess[4];

    public ServerChunkCache(
        ServerWorld serverWorld,
        File file,
        DataFixer dataFixer,
        StructureManager structureManager,
        Executor executor,
        AbstractChunkGenerator<?> abstractChunkGenerator,
        int i,
        C_9126287 c_9126287,
        Supplier<SavedDataStorage> supplier
    ) {
        this.world = serverWorld;
        this.f_3062548 = new ServerChunkCache.C_0404052(serverWorld);
        this.generator = abstractChunkGenerator;
        this.f_4151025 = Thread.currentThread();
        File file2 = serverWorld.getDimension().getType().getDir(file);
        File file3 = new File(file2, "data");
        file3.mkdirs();
        this.f_8923098 = new SavedDataStorage(file3, dataFixer);
        this.f_0774654 = new C_6792903(
            serverWorld, file, dataFixer, structureManager, executor, this.f_3062548, this, this.getGenerator(), c_9126287, supplier, i
        );
        this.f_4570328 = this.f_0774654.m_1796994();
        this.f_4870492 = this.f_0774654.m_5233415();
        this.m_6922636();
    }

    public ChunkMap m_4366730() {
        return this.f_4570328;
    }

    @Nullable
    private ChunkHolder m_3511768(long l) {
        return this.f_0774654.m_5505302(l);
    }

    public int m_6205293() {
        return this.f_0774654.m_0988070();
    }

    private void m_9382782(long l, ChunkAccess chunkAccess, ChunkStatus chunkStatus) {
        for (int i = 3; i > 0; i--) {
            this.f_4751044[i] = this.f_4751044[i - 1];
            this.f_8971636[i] = this.f_8971636[i - 1];
            this.f_7043100[i] = this.f_7043100[i - 1];
        }

        this.f_4751044[0] = l;
        this.f_8971636[0] = chunkStatus;
        this.f_7043100[0] = chunkAccess;
    }

    @Nullable
    @Override
    public ChunkAccess getChunk(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        if (Thread.currentThread() != this.f_4151025) {
            return CompletableFuture.<ChunkAccess>supplyAsync(() -> this.getChunk(i, j, chunkStatus, bl), this.f_3062548).join();
        }

        long l = ChunkPos.toLong(i, j);

        for (int k = 0; k < 4; k++) {
            if (l == this.f_4751044[k] && chunkStatus == this.f_8971636[k]) {
                ChunkAccess chunkAccess = this.f_7043100[k];
                if (chunkAccess != null || !bl) {
                    return chunkAccess;
                }
            }
        }

        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> completableFuture = this.m_4133705(i, j, chunkStatus, bl);
        this.f_3062548.managedBlock(completableFuture::isDone);
        ChunkAccess chunkAccess2 = completableFuture.join().map(chunkAccess -> (ChunkAccess)chunkAccess, c_7867660 -> {
            if (bl) {
                throw new IllegalStateException("Chunk not there when requested: " + c_7867660);
            } else {
                return null;
            }
        });
        this.m_9382782(l, chunkAccess2, chunkStatus);
        return chunkAccess2;
    }

    @Nullable
    @Override
    public WorldChunk m_6628034(int i, int j) {
        if (Thread.currentThread() != this.f_4151025) {
            return null;
        }

        long l = ChunkPos.toLong(i, j);

        for (int k = 0; k < 4; k++) {
            if (l == this.f_4751044[k] && this.f_8971636[k] == ChunkStatus.FULL_CHUNK) {
                ChunkAccess chunkAccess = this.f_7043100[k];
                return chunkAccess instanceof WorldChunk ? (WorldChunk)chunkAccess : null;
            }
        }

        ChunkHolder chunkHolder = this.m_3511768(l);
        if (chunkHolder == null) {
            return null;
        }

        Either<ChunkAccess, ChunkHolder.C_7867660> either = chunkHolder.m_4715833(ChunkStatus.FULL_CHUNK).getNow(null);
        if (either == null) {
            return null;
        }

        ChunkAccess chunkAccess2 = either.left().orElse(null);
        if (chunkAccess2 != null) {
            this.m_9382782(l, chunkAccess2, ChunkStatus.FULL_CHUNK);
            if (chunkAccess2 instanceof WorldChunk) {
                return (WorldChunk)chunkAccess2;
            }
        }

        return null;
    }

    private void m_6922636() {
        Arrays.fill(this.f_4751044, ChunkPos.INVALID);
        Arrays.fill(this.f_8971636, null);
        Arrays.fill(this.f_7043100, null);
    }

    @Environment(EnvType.CLIENT)
    public CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> m_5536108(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        boolean bl2 = Thread.currentThread() == this.f_4151025;
        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> completableFuture;
        if (bl2) {
            completableFuture = this.m_4133705(i, j, chunkStatus, bl);
            this.f_3062548.managedBlock(completableFuture::isDone);
        } else {
            completableFuture = CompletableFuture.<CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>>>supplyAsync(
                    () -> this.m_4133705(i, j, chunkStatus, bl), this.f_3062548
                )
                .thenCompose(completableFuturex -> (CompletionStage<Either<ChunkAccess, ChunkHolder.C_7867660>>)completableFuturex);
        }

        return completableFuture;
    }

    private CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> m_4133705(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        ChunkPos chunkPos = new ChunkPos(i, j);
        long l = chunkPos.toLong();
        int k = 33 + ChunkStatus.m_0650033(chunkStatus);
        ChunkHolder chunkHolder = this.m_3511768(l);
        if (bl) {
            this.f_4870492.m_9417472(C_0971125.f_4243322, chunkPos, k, chunkPos);
            if (this.m_2430761(chunkHolder, k)) {
                C_5142493 c_5142493 = this.world.m_6826177();
                c_5142493.push("chunkLoad");
                this.m_2201764();
                chunkHolder = this.m_3511768(l);
                c_5142493.pop();
                if (this.m_2430761(chunkHolder, k)) {
                    throw new IllegalStateException("No chunk holder after ticket has been added");
                }
            }
        }

        return this.m_2430761(chunkHolder, k) ? ChunkHolder.f_8524750 : chunkHolder.m_0883002(chunkStatus, this.f_0774654);
    }

    private boolean m_2430761(@Nullable ChunkHolder chunkHolder, int i) {
        return chunkHolder == null || chunkHolder.m_1169452() > i;
    }

    @Override
    public boolean m_1631706(int i, int j) {
        ChunkHolder chunkHolder = this.m_3511768(new ChunkPos(i, j).toLong());
        int k = 33 + ChunkStatus.m_0650033(ChunkStatus.FULL_CHUNK);
        return !this.m_2430761(chunkHolder, k);
    }

    @Override
    public BlockView m_6525570(int i, int j) {
        long l = ChunkPos.toLong(i, j);
        ChunkHolder chunkHolder = this.m_3511768(l);
        if (chunkHolder == null) {
            return null;
        }

        int k = f_3810208.size() - 1;

        while (true) {
            ChunkStatus chunkStatus = f_3810208.get(k);
            Optional<ChunkAccess> optional = chunkHolder.m_3248288(chunkStatus).getNow(ChunkHolder.f_3066090).left();
            if (optional.isPresent()) {
                return optional.get();
            }

            if (chunkStatus == ChunkStatus.LIGHTED.m_4282424()) {
                return null;
            }

            k--;
        }
    }

    public World m_8827957() {
        return this.world;
    }

    public boolean m_5821838() {
        return this.f_3062548.runNextTask();
    }

    private boolean m_2201764() {
        boolean bl = this.f_4870492.m_4302175(this.f_0774654);
        boolean bl2 = this.f_0774654.m_7724926();
        if (!bl && !bl2) {
            return false;
        }

        this.m_6922636();
        return true;
    }

    @Override
    public boolean m_9814056(Entity entity) {
        long l = ChunkPos.toLong(MathHelper.floor(entity.x) >> 4, MathHelper.floor(entity.z) >> 4);
        return this.m_5112921(l, ChunkHolder::m_6544019);
    }

    @Override
    public boolean m_2278037(ChunkPos chunkPos) {
        return this.m_5112921(chunkPos.toLong(), ChunkHolder::m_6544019);
    }

    @Override
    public boolean m_1740465(BlockPos blockPos) {
        long l = ChunkPos.toLong(blockPos.getX() >> 4, blockPos.getZ() >> 4);
        return this.m_5112921(l, ChunkHolder::m_5038132);
    }

    public boolean m_1245526(Entity entity) {
        long l = ChunkPos.toLong(MathHelper.floor(entity.x) >> 4, MathHelper.floor(entity.z) >> 4);
        return this.m_5112921(l, ChunkHolder::m_2075996);
    }

    private boolean m_5112921(long l, Function<ChunkHolder, CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>>> function) {
        ChunkHolder chunkHolder = this.m_3511768(l);
        if (chunkHolder == null) {
            return false;
        }

        Either<WorldChunk, ChunkHolder.C_7867660> either = function.apply(chunkHolder).getNow(ChunkHolder.f_2456820);
        return either.left().isPresent();
    }

    public void m_3054615(boolean bl) {
        this.m_2201764();
        this.f_0774654.m_8857664(bl);
    }

    @Override
    public void close() throws IOException {
        this.m_3054615(true);
        this.f_4570328.close();
        this.f_0774654.close();
    }

    @Override
    public void tick(BooleanSupplier booleanSupplier) {
        this.world.m_6826177().push("purge");
        this.f_4870492.m_2549008();
        this.m_2201764();
        this.world.m_6826177().swap("chunks");
        this.m_6552410();
        this.world.m_6826177().swap("unload");
        this.f_0774654.m_1986821(booleanSupplier);
        this.world.m_6826177().pop();
        this.m_6922636();
    }

    private void m_6552410() {
        long l = this.world.getTime();
        long m = l - this.f_8151254;
        this.f_8151254 = l;
        WorldData worldData = this.world.getData();
        boolean bl = worldData.getGeneratorType() == WorldGeneratorType.DEBUG_ALL_BLOCK_STATES;
        boolean bl2 = this.world.getGameRules().getBoolean(GameRules.DO_MOB_SPAWNING);
        if (!bl) {
            this.world.m_6826177().push("pollingChunks");
            int i = this.world.getGameRules().getInt(GameRules.RANDOM_TICK_SPEED);
            BlockPos blockPos = this.world.getSpawnPoint();
            boolean bl3 = worldData.getTime() % 400L == 0L;
            this.world.m_6826177().push("naturalSpawnCount");
            int j = this.f_4870492.m_7778878();
            MobCategory[] mobCategorys = MobCategory.values();
            Object2IntMap<MobCategory> object2IntMap = this.world.m_4786041();
            this.world.m_6826177().pop();
            this.f_0774654
                .m_1784332()
                .forEach(
                    chunkHolder -> {
                        Optional<WorldChunk> optional = chunkHolder.m_6544019().getNow(ChunkHolder.f_2456820).left();
                        if (optional.isPresent()) {
                            WorldChunk worldChunk = optional.get();
                            this.world.m_6826177().push("broadcast");
                            chunkHolder.sendChanges(worldChunk);
                            this.world.m_6826177().pop();
                            ChunkPos chunkPos = chunkHolder.getPos();
                            if (!this.f_0774654.m_5449505(chunkPos)) {
                                worldChunk.setInhabitedTime(worldChunk.getInhabitedTime() + m);
                                if (bl2 && (this.f_1416803 || this.f_3340189) && this.world.getWorldBorder().contains(worldChunk.getPos())) {
                                    this.world.m_6826177().push("spawner");

                                    for (MobCategory mobCategory : mobCategorys) {
                                        if (mobCategory != MobCategory.f_4501862
                                            && (!mobCategory.isPeaceful() || this.f_3340189)
                                            && (mobCategory.isPeaceful() || this.f_1416803)
                                            && (!mobCategory.isRare() || bl3)) {
                                            int k = mobCategory.getCap() * j / f_1100845;
                                            if (object2IntMap.getInt(mobCategory) <= k) {
                                                NaturalSpawner.tick(mobCategory, this.world, worldChunk, blockPos);
                                            }
                                        }
                                    }

                                    this.world.m_6826177().pop();
                                }

                                this.world.m_0004286(worldChunk, i);
                            }
                        }
                    }
                );
            this.world.m_6826177().push("customSpawners");
            if (bl2) {
                this.generator.m_2645757(this.world, this.f_1416803, this.f_3340189);
            }

            this.world.m_6826177().pop();
            this.world.m_6826177().pop();
        }

        this.f_0774654.m_0387035();
    }

    @Override
    public String getDebugInfo() {
        return "ServerChunkCache: " + this.size();
    }

    @VisibleForTesting
    public int m_6390367() {
        return this.f_3062548.getPendingTasksCount();
    }

    @Override
    public AbstractChunkGenerator<?> getGenerator() {
        return this.generator;
    }

    public int size() {
        return this.f_0774654.m_6728158();
    }

    public void m_4669967(BlockPos blockPos) {
        int i = blockPos.getX() >> 4;
        int j = blockPos.getZ() >> 4;
        ChunkHolder chunkHolder = this.m_3511768(ChunkPos.toLong(i, j));
        if (chunkHolder != null) {
            chunkHolder.onBlockChanged(blockPos.getX() & 15, blockPos.getY(), blockPos.getZ() & 15);
        }
    }

    @Override
    public void m_9405110(LightType lightType, SectionPos sectionPos) {
        this.f_3062548.execute(() -> {
            ChunkHolder chunkHolder = this.m_3511768(sectionPos.toChunkPos().toLong());
            if (chunkHolder != null) {
                chunkHolder.m_8575060(lightType, sectionPos.y());
            }
        });
    }

    public <T> void m_2807050(C_0971125<T> c_0971125, ChunkPos chunkPos, int i, T object) {
        this.f_4870492.m_9210055(c_0971125, chunkPos, i, object);
    }

    public <T> void m_0228457(C_0971125<T> c_0971125, ChunkPos chunkPos, int i, T object) {
        this.f_4870492.m_4205187(c_0971125, chunkPos, i, object);
    }

    @Override
    public void m_5359146(ChunkPos chunkPos, boolean bl) {
        this.f_4870492.m_2619693(chunkPos, bl);
    }

    public void m_2121899(ServerPlayerEntity serverPlayerEntity) {
        this.f_0774654.m_0311107(serverPlayerEntity);
    }

    public void m_5449126(Entity entity) {
        this.f_0774654.m_7923061(entity);
    }

    public void m_2128961(Entity entity) {
        this.f_0774654.m_5967801(entity);
    }

    public void m_0675996(Entity entity, Packet<?> packet) {
        this.f_0774654.m_3656010(entity, packet);
    }

    public void m_1970912(Entity entity, Packet<?> packet) {
        this.f_0774654.m_0359543(entity, packet);
    }

    public void m_5351683(int i) {
        this.f_0774654.m_0588788(i);
    }

    @Override
    public void m_2520307(boolean bl, boolean bl2) {
        this.f_1416803 = bl;
        this.f_3340189 = bl2;
    }

    @Environment(EnvType.CLIENT)
    public String m_6143938(ChunkPos chunkPos) {
        return this.f_0774654.m_3448141(chunkPos);
    }

    public SavedDataStorage m_8121453() {
        return this.f_8923098;
    }

    public C_6863048 m_9273838() {
        return this.f_0774654.m_3230823();
    }

    final class C_0404052 extends BlockableEventLoop<Runnable> {
        private C_0404052(World world) {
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
            return ServerChunkCache.this.f_4151025;
        }

        @Override
        protected boolean runNextTask() {
            if (ServerChunkCache.this.m_2201764()) {
                return true;
            }

            ServerChunkCache.this.f_4570328.m_8792114();
            return super.runNextTask();
        }
    }
}

