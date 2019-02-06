package net.minecraft.server.world.chunk;

import com.google.common.collect.Queues;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import java.util.stream.Stream;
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
import net.minecraft.unmapped.C_3480970;
import net.minecraft.unmapped.C_6792903;
import net.minecraft.unmapped.C_9126287;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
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

public class ServerChunkCache extends ChunkSource implements ChunkHolder.C_0417715 {
    private static final int f_1100845 = (int)Math.pow(17.0, 2.0);
    public static final int f_8714914 = 33 + ChunkStatus.m_2492549();
    private static final List<ChunkStatus> f_3810208 = ChunkStatus.m_3027297();
    private final C_1166271 f_4870492;
    private final AbstractChunkGenerator<?> generator;
    private final ServerWorld world;
    private final Thread f_4151025;
    private final ChunkMap f_4570328;
    private final Queue<Runnable> f_0359679 = Queues.newConcurrentLinkedQueue();
    private final C_3480970 f_2275423 = new C_3480970();
    private final C_6792903 f_0774654;
    private final SavedDataStorage f_8923098;
    private int f_0827215;
    private long f_8151254;
    private boolean f_1416803 = true;
    private boolean f_3340189 = true;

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
        this.generator = abstractChunkGenerator;
        this.f_4151025 = Thread.currentThread();
        File file2 = new File(serverWorld.getDimension().getType().getDir(file), "data");
        file2.mkdirs();
        this.f_8923098 = new SavedDataStorage(file2, dataFixer);
        this.f_0774654 = new C_6792903(
            serverWorld, file, dataFixer, structureManager, executor, this, this.f_0359679::add, this, this.getGenerator(), c_9126287, supplier
        );
        this.f_4570328 = this.f_0774654.m_1796994();
        this.f_4870492 = this.f_0774654.m_5233415();
        this.m_5351683(i);
    }

    public ChunkMap m_4366730() {
        return this.f_4570328;
    }

    @Nullable
    private ChunkHolder m_3511768(long l) {
        return this.f_0774654.m_5505302(l);
    }

    private static double m_2087241(ChunkPos chunkPos, Entity entity) {
        double d = chunkPos.x * 16 + 8;
        double e = chunkPos.z * 16 + 8;
        double f = d - entity.x;
        double g = e - entity.z;
        return f * f + g * g;
    }

    private static int m_5282748(ChunkPos chunkPos, ServerPlayerEntity serverPlayerEntity, boolean bl) {
        int i;
        int j;
        if (bl) {
            ChunkPos chunkPos2 = serverPlayerEntity.m_7607614();
            i = chunkPos2.x;
            j = chunkPos2.z;
        } else {
            i = MathHelper.floor(serverPlayerEntity.x / 16.0);
            j = MathHelper.floor(serverPlayerEntity.z / 16.0);
        }

        return m_3024795(chunkPos, i, j);
    }

    public static int m_7366936(ChunkPos chunkPos, Entity entity) {
        return m_3024795(chunkPos, MathHelper.floor(entity.x / 16.0), MathHelper.floor(entity.z / 16.0));
    }

    private static int m_3024795(ChunkPos chunkPos, int i, int j) {
        int k = chunkPos.x - i;
        int l = chunkPos.z - j;
        return Math.max(Math.abs(k), Math.abs(l));
    }

    public int m_6205293() {
        return this.f_0774654.m_0988070();
    }

    @Nullable
    @Override
    public ChunkAccess getChunk(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> completableFuture = this.m_5536108(i, j, chunkStatus, bl);
        return completableFuture.join().map(chunkAccess -> (ChunkAccess)chunkAccess, c_7867660 -> {
            if (bl) {
                throw new IllegalStateException("Chunk not there when requested: " + c_7867660);
            } else {
                return null;
            }
        });
    }

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> m_5536108(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        boolean bl2 = Thread.currentThread() == this.f_4151025;
        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> completableFuture;
        if (bl2) {
            completableFuture = this.m_4133705(i, j, chunkStatus, bl);

            while (!completableFuture.isDone()) {
                if (!this.m_7516654()) {
                    Thread.yield();
                }
            }
        } else {
            completableFuture = CompletableFuture.<CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>>>supplyAsync(
                    () -> this.m_4133705(i, j, chunkStatus, bl), this.f_0359679::add
                )
                .thenCompose(completableFuturex -> (CompletionStage<Either<ChunkAccess, ChunkHolder.C_7867660>>)completableFuturex);
        }

        return completableFuture;
    }

    private CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> m_4133705(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        ChunkPos chunkPos = new ChunkPos(i, j);
        long l = chunkPos.toLong();
        ChunkHolder chunkHolder = this.m_3511768(l);
        int k = 33 + ChunkStatus.m_0650033(chunkStatus);
        if (bl && (chunkHolder == null || chunkHolder.m_1169452() > k)) {
            this.m_2201764();
            chunkHolder = this.m_3511768(l);
            if (chunkHolder == null || chunkHolder.m_1169452() > k) {
                this.f_4870492.m_9417472(C_0971125.f_4243322, chunkPos, k, chunkPos);
                this.m_2201764();
                chunkHolder = this.m_3511768(l);
            }

            if (chunkHolder == null || chunkHolder.m_1169452() > k) {
                throw new IllegalStateException("No chunk holder after ticket has been added");
            }
        }

        if (chunkHolder != null && chunkHolder.m_1169452() <= k) {
            return chunkHolder.m_7793487(chunkStatus);
        } else if (bl) {
            throw new IllegalStateException("No future after ticket has been added");
        } else {
            return ChunkHolder.f_8524750;
        }
    }

    @Override
    public boolean m_1631706(int i, int j) {
        ChunkHolder chunkHolder = this.m_3511768(new ChunkPos(i, j).toLong());
        int k = 33 + ChunkStatus.m_0650033(ChunkStatus.FULL_CHUNK);
        return chunkHolder != null && chunkHolder.m_1169452() <= k
            ? chunkHolder.m_7793487(ChunkStatus.FULL_CHUNK).getNow(ChunkHolder.f_3066090).left().isPresent()
            : false;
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

    public boolean m_7516654() {
        if (this.m_2201764()) {
            return true;
        } else {
            Runnable runnable = this.f_0359679.poll();
            if (runnable != null) {
                runnable.run();
                return true;
            } else {
                return false;
            }
        }
    }

    private boolean m_2201764() {
        if (this.f_4870492.m_4302175(this.f_0774654)) {
            this.f_0774654.m_7724926();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean m_9814056(Entity entity) {
        ChunkHolder chunkHolder = this.m_3511768(ChunkPos.toLong(MathHelper.floor(entity.x) >> 4, MathHelper.floor(entity.z) >> 4));
        if (chunkHolder == null) {
            return false;
        }

        Either<WorldChunk, ChunkHolder.C_7867660> either = chunkHolder.m_6544019().getNow(ChunkHolder.f_2456820);
        return either.left().isPresent();
    }

    public void m_3054615(boolean bl) {
        this.f_0774654.m_8857664(bl);
    }

    @Override
    public void close() throws IOException {
        this.f_4570328.close();
        this.f_0774654.close();
    }

    @Override
    public void tick(BooleanSupplier booleanSupplier) {
        this.world.m_6826177().push("purge");
        this.f_4870492.m_2549008();
        this.m_2201764();
        this.world.m_6826177().swap("light");
        this.f_4570328.m_8792114();
        this.world.m_6826177().swap("chunks");
        this.m_6552410();
        this.world.m_6826177().swap("unload");
        this.f_0774654.m_1986821(booleanSupplier);
        this.world.m_6826177().pop();
    }

    private void m_6552410() {
        long l = this.world.getTime();
        long m = l - this.f_8151254;
        this.f_8151254 = l;
        WorldData worldData = this.world.getData();
        boolean bl = worldData.getGeneratorType() == WorldGeneratorType.DEBUG_ALL_BLOCK_STATES;
        boolean bl2 = this.world.getGameRules().getBoolean("doMobSpawning");
        if (!bl) {
            this.world.m_6826177().push("pollingChunks");
            int i = this.f_4870492.m_7778878();
            int j = this.world.getGameRules().getInt("randomTickSpeed");
            BlockPos blockPos = this.world.getSpawnPoint();
            boolean bl3 = worldData.getTime() % 400L == 0L;
            MobCategory[] mobCategorys = MobCategory.values();
            Object2IntMap<MobCategory> object2IntMap = this.world.m_4786041();
            ObjectBidirectionalIterator<Entry<ChunkHolder>> objectBidirectionalIterator = this.f_0774654.m_1784332();

            while (objectBidirectionalIterator.hasNext()) {
                Entry<ChunkHolder> entry = objectBidirectionalIterator.next();
                ChunkHolder chunkHolder = entry.getValue();
                WorldChunk worldChunk = chunkHolder.m_7951067();
                if (worldChunk != null) {
                    chunkHolder.sendChanges(worldChunk);
                    ChunkPos chunkPos = chunkHolder.getPos();
                    if (!this.f_2275423.m_7910441(chunkPos.toLong()).noneMatch(serverPlayerEntity -> m_2087241(chunkPos, serverPlayerEntity) < 16384.0)) {
                        worldChunk.setInhabitedTime(worldChunk.getInhabitedTime() + m);
                        if (bl2 && (this.f_1416803 || this.f_3340189) && this.world.getWorldBorder().contains(worldChunk.getPos())) {
                            this.world.m_6826177().push("spawner");

                            for (MobCategory mobCategory : mobCategorys) {
                                if (mobCategory != MobCategory.f_4501862
                                    && (!mobCategory.isPeaceful() || this.f_3340189)
                                    && (mobCategory.isPeaceful() || this.f_1416803)
                                    && (!mobCategory.isRare() || bl3)) {
                                    int k = mobCategory.getCap() * i / f_1100845;
                                    if (object2IntMap.getInt(mobCategory) <= k) {
                                        NaturalSpawner.tick(mobCategory, this.world, worldChunk, blockPos);
                                    }
                                }
                            }

                            this.world.m_6826177().pop();
                        }

                        this.world.m_0004286(worldChunk, j);
                    }
                }
            }

            this.world.m_6826177().pop();
            if (bl2) {
                this.generator.m_2645757(this.world, this.f_1416803, this.f_3340189);
            }
        }
    }

    @Override
    public String getDebugInfo() {
        return "ServerChunkCache: " + this.size();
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
    public void m_9405110(LightType lightType, int i, int j, int k) {
        this.f_0359679.add(() -> {
            ChunkHolder chunkHolder = this.m_3511768(ChunkPos.toLong(i, k));
            if (chunkHolder != null) {
                chunkHolder.m_8575060(lightType, j);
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

    private boolean m_0298208(ServerPlayerEntity serverPlayerEntity) {
        return serverPlayerEntity.isSpectator() && !this.world.getGameRules().getBoolean("spectatorsGenerateChunks");
    }

    public void m_3358979(ServerPlayerEntity serverPlayerEntity) {
        this.m_2121899(serverPlayerEntity, true);
    }

    public void m_2621273(ServerPlayerEntity serverPlayerEntity) {
        this.m_2121899(serverPlayerEntity, false);
    }

    private void m_2121899(ServerPlayerEntity serverPlayerEntity, boolean bl) {
        boolean bl2 = this.m_0298208(serverPlayerEntity);
        boolean bl3 = this.f_2275423.m_3925509(serverPlayerEntity);
        int i = MathHelper.floor(serverPlayerEntity.x) >> 4;
        int j = MathHelper.floor(serverPlayerEntity.z) >> 4;
        long l = ChunkPos.toLong(i, j);
        if (bl) {
            this.f_2275423.m_2728050(l, serverPlayerEntity, bl2);
            if (!bl2) {
                this.f_4870492.m_9883721(l, serverPlayerEntity);
            }
        } else {
            long m = serverPlayerEntity.m_7607614().toLong();
            this.f_2275423.m_2915508(m, serverPlayerEntity);
            if (!bl2) {
                this.f_4870492.m_2005702(m, serverPlayerEntity);
            }
        }

        for (int k = i - this.f_0827215; k <= i + this.f_0827215; k++) {
            for (int n = j - this.f_0827215; n <= j + this.f_0827215; n++) {
                ChunkPos chunkPos = new ChunkPos(k, n);
                this.f_0774654.m_7586484(serverPlayerEntity, chunkPos, new Packet[2], !bl && !bl3, bl && !bl2);
            }
        }
    }

    public void m_5175284(ServerPlayerEntity serverPlayerEntity) {
        int i = MathHelper.floor(serverPlayerEntity.x) >> 4;
        int j = MathHelper.floor(serverPlayerEntity.z) >> 4;
        int k = serverPlayerEntity.m_7607614().x;
        int l = serverPlayerEntity.m_7607614().z;
        long m = ChunkPos.toLong(k, l);
        long n = ChunkPos.toLong(i, j);
        boolean bl = this.f_2275423.m_3925509(serverPlayerEntity);
        boolean bl2 = this.m_0298208(serverPlayerEntity);
        boolean bl3 = m != n;
        if (bl3 || bl != bl2) {
            if (!bl && bl2 || bl3) {
                this.f_4870492.m_2005702(m, serverPlayerEntity);
            }

            if (bl && !bl2 || bl3) {
                this.f_4870492.m_9883721(n, serverPlayerEntity);
            }

            if (!bl && bl2) {
                this.f_2275423.m_9994339(serverPlayerEntity);
            }

            if (bl && !bl2) {
                this.f_2275423.m_7826886(serverPlayerEntity);
            }

            if (bl3) {
                this.f_2275423.m_1047081(m, n, serverPlayerEntity);
            }

            int o = Math.min(i, k) - this.f_0827215;
            int p = Math.min(j, l) - this.f_0827215;
            int q = Math.max(i, k) + this.f_0827215;
            int r = Math.max(j, l) + this.f_0827215;

            for (int s = o; s <= q; s++) {
                for (int t = p; t <= r; t++) {
                    ChunkPos chunkPos = new ChunkPos(s, t);
                    boolean bl4 = !bl && m_3024795(chunkPos, k, l) <= this.f_0827215;
                    boolean bl5 = !bl2 && m_3024795(chunkPos, i, j) <= this.f_0827215;
                    this.f_0774654.m_7586484(serverPlayerEntity, chunkPos, new Packet[2], bl4, bl5);
                }
            }
        }
    }

    public void m_5351683(int i) {
        int j = MathHelper.clamp(i + 1, 3, 33);
        if (j != this.f_0827215) {
            this.f_0774654.m_0588788(this.f_0827215, j);
            this.f_0827215 = j;
            this.f_4870492.m_2338214(j);
        }
    }

    public boolean m_8276379(ServerPlayerEntity serverPlayerEntity, int i, int j) {
        ChunkPos chunkPos = new ChunkPos(i, j);
        ChunkHolder chunkHolder = this.m_3511768(chunkPos.toLong());
        if (chunkHolder == null) {
            return false;
        } else {
            return chunkHolder.m_7951067() != null ? m_5282748(chunkPos, serverPlayerEntity, false) <= this.f_0827215 : false;
        }
    }

    @Override
    public Stream<ServerPlayerEntity> m_0671356(ChunkPos chunkPos, boolean bl, boolean bl2) {
        return this.f_2275423.m_7910441(chunkPos.toLong()).filter(serverPlayerEntity -> {
            int i = m_5282748(chunkPos, serverPlayerEntity, bl2);
            return i > this.f_0827215 ? false : !bl || i == this.f_0827215;
        });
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
}

