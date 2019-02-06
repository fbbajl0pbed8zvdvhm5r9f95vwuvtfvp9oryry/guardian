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
import net.minecraft.unmapped.C_27121018;
import net.minecraft.unmapped.C_41155727;
import net.minecraft.unmapped.C_60332046;
import net.minecraft.unmapped.C_61669465;
import net.minecraft.unmapped.C_71214466;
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

public class ServerChunkCache extends ChunkSource implements ChunkHolder.C_15003952 {
    private static final int f_61101671 = (int)Math.pow(17.0, 2.0);
    public static final int f_31875654 = 33 + ChunkStatus.m_25463468();
    private static final List<ChunkStatus> f_04831459 = ChunkStatus.m_82504149();
    private final C_41155727 f_68956462;
    private final AbstractChunkGenerator<?> generator;
    private final ServerWorld world;
    private final Thread f_50264301;
    private final ChunkMap f_30559579;
    private final Queue<Runnable> f_19995933 = Queues.newConcurrentLinkedQueue();
    private final C_71214466 f_41747219 = new C_71214466();
    private final C_60332046 f_66201429;
    private final SavedDataStorage f_66959253;
    private int f_26066649;
    private long f_86752768;
    private boolean f_83678066 = true;
    private boolean f_11324694 = true;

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
        this.generator = abstractChunkGenerator;
        this.f_50264301 = Thread.currentThread();
        File file2 = new File(serverWorld.getDimension().getType().getDir(file), "data");
        file2.mkdirs();
        this.f_66959253 = new SavedDataStorage(file2, dataFixer);
        this.f_66201429 = new C_60332046(
            serverWorld, file, dataFixer, structureManager, executor, this, this.f_19995933::add, this, this.getGenerator(), c_27121018, supplier
        );
        this.f_30559579 = this.f_66201429.m_77331163();
        this.f_68956462 = this.f_66201429.m_64107165();
        this.m_12981703(i);
    }

    public ChunkMap m_01002137() {
        return this.f_30559579;
    }

    @Nullable
    private ChunkHolder m_59150326(long l) {
        return this.f_66201429.m_85625761(l);
    }

    private static double m_70697620(ChunkPos chunkPos, Entity entity) {
        double d = chunkPos.x * 16 + 8;
        double e = chunkPos.z * 16 + 8;
        double f = d - entity.x;
        double g = e - entity.z;
        return f * f + g * g;
    }

    private static int m_38039621(ChunkPos chunkPos, ServerPlayerEntity serverPlayerEntity, boolean bl) {
        int i;
        int j;
        if (bl) {
            ChunkPos chunkPos2 = serverPlayerEntity.m_36445792();
            i = chunkPos2.x;
            j = chunkPos2.z;
        } else {
            i = MathHelper.floor(serverPlayerEntity.x / 16.0);
            j = MathHelper.floor(serverPlayerEntity.z / 16.0);
        }

        return m_51785241(chunkPos, i, j);
    }

    public static int m_97828905(ChunkPos chunkPos, Entity entity) {
        return m_51785241(chunkPos, MathHelper.floor(entity.x / 16.0), MathHelper.floor(entity.z / 16.0));
    }

    private static int m_51785241(ChunkPos chunkPos, int i, int j) {
        int k = chunkPos.x - i;
        int l = chunkPos.z - j;
        return Math.max(Math.abs(k), Math.abs(l));
    }

    public int m_49309773() {
        return this.f_66201429.m_79453447();
    }

    @Nullable
    @Override
    public ChunkAccess getChunk(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> completableFuture = this.m_65050384(i, j, chunkStatus, bl);
        return completableFuture.join().map(chunkAccess -> (ChunkAccess)chunkAccess, c_79647026 -> {
            if (bl) {
                throw new IllegalStateException("Chunk not there when requested: " + c_79647026);
            } else {
                return null;
            }
        });
    }

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> m_65050384(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        boolean bl2 = Thread.currentThread() == this.f_50264301;
        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> completableFuture;
        if (bl2) {
            completableFuture = this.m_12466789(i, j, chunkStatus, bl);

            while (!completableFuture.isDone()) {
                if (!this.m_72234618()) {
                    Thread.yield();
                }
            }
        } else {
            completableFuture = CompletableFuture.<CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>>>supplyAsync(
                    () -> this.m_12466789(i, j, chunkStatus, bl), this.f_19995933::add
                )
                .thenCompose(completableFuturex -> (CompletionStage<Either<ChunkAccess, ChunkHolder.C_79647026>>)completableFuturex);
        }

        return completableFuture;
    }

    private CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> m_12466789(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        ChunkPos chunkPos = new ChunkPos(i, j);
        long l = chunkPos.toLong();
        ChunkHolder chunkHolder = this.m_59150326(l);
        int k = 33 + ChunkStatus.m_18089344(chunkStatus);
        if (bl && (chunkHolder == null || chunkHolder.m_45095840() > k)) {
            this.m_42307027();
            chunkHolder = this.m_59150326(l);
            if (chunkHolder == null || chunkHolder.m_45095840() > k) {
                this.f_68956462.m_02368225(C_61669465.UNKNOWN, chunkPos, k, chunkPos);
                this.m_42307027();
                chunkHolder = this.m_59150326(l);
            }

            if (chunkHolder == null || chunkHolder.m_45095840() > k) {
                throw new IllegalStateException("No chunk holder after ticket has been added");
            }
        }

        if (chunkHolder != null && chunkHolder.m_45095840() <= k) {
            return chunkHolder.m_96207847(chunkStatus);
        } else if (bl) {
            throw new IllegalStateException("No future after ticket has been added");
        } else {
            return ChunkHolder.f_32075045;
        }
    }

    @Override
    public boolean m_78010890(int i, int j) {
        ChunkHolder chunkHolder = this.m_59150326(new ChunkPos(i, j).toLong());
        int k = 33 + ChunkStatus.m_18089344(ChunkStatus.FULL_CHUNK);
        return chunkHolder != null && chunkHolder.m_45095840() <= k
            ? chunkHolder.m_96207847(ChunkStatus.FULL_CHUNK).getNow(ChunkHolder.f_84074002).left().isPresent()
            : false;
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

    public boolean m_72234618() {
        if (this.m_42307027()) {
            return true;
        } else {
            Runnable runnable = this.f_19995933.poll();
            if (runnable != null) {
                runnable.run();
                return true;
            } else {
                return false;
            }
        }
    }

    private boolean m_42307027() {
        if (this.f_68956462.m_97279282(this.f_66201429)) {
            this.f_66201429.m_51303436();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean m_58065033(Entity entity) {
        ChunkHolder chunkHolder = this.m_59150326(ChunkPos.toLong(MathHelper.floor(entity.x) >> 4, MathHelper.floor(entity.z) >> 4));
        if (chunkHolder == null) {
            return false;
        }

        Either<WorldChunk, ChunkHolder.C_79647026> either = chunkHolder.m_55678831().getNow(ChunkHolder.f_18643398);
        return either.left().isPresent();
    }

    public void m_64303010(boolean bl) {
        this.f_66201429.m_31625480(bl);
    }

    @Override
    public void close() throws IOException {
        this.f_30559579.close();
        this.f_66201429.close();
    }

    @Override
    public void tick(BooleanSupplier booleanSupplier) {
        this.world.m_29372137().push("purge");
        this.f_68956462.m_81131323();
        this.m_42307027();
        this.world.m_29372137().swap("light");
        this.f_30559579.m_20819690();
        this.world.m_29372137().swap("chunks");
        this.m_24692602();
        this.world.m_29372137().swap("unload");
        this.f_66201429.m_28798491(booleanSupplier);
        this.world.m_29372137().pop();
    }

    private void m_24692602() {
        long l = this.world.getTime();
        long m = l - this.f_86752768;
        this.f_86752768 = l;
        WorldData worldData = this.world.getData();
        boolean bl = worldData.getGeneratorType() == WorldGeneratorType.DEBUG_ALL_BLOCK_STATES;
        boolean bl2 = this.world.getGameRules().getBoolean("doMobSpawning");
        if (!bl) {
            this.world.m_29372137().push("pollingChunks");
            int i = this.f_68956462.m_91747579();
            int j = this.world.getGameRules().getInt("randomTickSpeed");
            BlockPos blockPos = this.world.getSpawnPoint();
            boolean bl3 = worldData.getTime() % 400L == 0L;
            MobCategory[] mobCategorys = MobCategory.values();
            Object2IntMap<MobCategory> object2IntMap = this.world.m_19392405();
            ObjectBidirectionalIterator<Entry<ChunkHolder>> objectBidirectionalIterator = this.f_66201429.m_35163247();

            while (objectBidirectionalIterator.hasNext()) {
                Entry<ChunkHolder> entry = objectBidirectionalIterator.next();
                ChunkHolder chunkHolder = entry.getValue();
                WorldChunk worldChunk = chunkHolder.m_80853977();
                if (worldChunk != null) {
                    chunkHolder.sendChanges(worldChunk);
                    ChunkPos chunkPos = chunkHolder.getPos();
                    if (!this.f_41747219.m_31487869(chunkPos.toLong()).noneMatch(serverPlayerEntity -> m_70697620(chunkPos, serverPlayerEntity) < 16384.0)) {
                        worldChunk.setInhabitedTime(worldChunk.getInhabitedTime() + m);
                        if (bl2 && (this.f_83678066 || this.f_11324694) && this.world.getWorldBorder().contains(worldChunk.getPos())) {
                            this.world.m_29372137().push("spawner");

                            for (MobCategory mobCategory : mobCategorys) {
                                if (mobCategory != MobCategory.MISC
                                    && (!mobCategory.isPeaceful() || this.f_11324694)
                                    && (mobCategory.isPeaceful() || this.f_83678066)
                                    && (!mobCategory.isRare() || bl3)) {
                                    int k = mobCategory.getCap() * i / f_61101671;
                                    if (object2IntMap.getInt(mobCategory) <= k) {
                                        NaturalSpawner.tick(mobCategory, this.world, worldChunk, blockPos);
                                    }
                                }
                            }

                            this.world.m_29372137().pop();
                        }

                        this.world.m_16299344(worldChunk, j);
                    }
                }
            }

            this.world.m_29372137().pop();
            if (bl2) {
                this.generator.m_24100391(this.world, this.f_83678066, this.f_11324694);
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
    public void m_52243058(LightType lightType, int i, int j, int k) {
        this.f_19995933.add(() -> {
            ChunkHolder chunkHolder = this.m_59150326(ChunkPos.toLong(i, k));
            if (chunkHolder != null) {
                chunkHolder.m_88239860(lightType, j);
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

    private boolean m_94211550(ServerPlayerEntity serverPlayerEntity) {
        return serverPlayerEntity.isSpectator() && !this.world.getGameRules().getBoolean("spectatorsGenerateChunks");
    }

    public void m_42139205(ServerPlayerEntity serverPlayerEntity) {
        this.m_03398161(serverPlayerEntity, true);
    }

    public void m_38786195(ServerPlayerEntity serverPlayerEntity) {
        this.m_03398161(serverPlayerEntity, false);
    }

    private void m_03398161(ServerPlayerEntity serverPlayerEntity, boolean bl) {
        boolean bl2 = this.m_94211550(serverPlayerEntity);
        boolean bl3 = this.f_41747219.m_09273060(serverPlayerEntity);
        int i = MathHelper.floor(serverPlayerEntity.x) >> 4;
        int j = MathHelper.floor(serverPlayerEntity.z) >> 4;
        long l = ChunkPos.toLong(i, j);
        if (bl) {
            this.f_41747219.m_58247788(l, serverPlayerEntity, bl2);
            if (!bl2) {
                this.f_68956462.m_94138486(l, serverPlayerEntity);
            }
        } else {
            long m = serverPlayerEntity.m_36445792().toLong();
            this.f_41747219.m_30949504(m, serverPlayerEntity);
            if (!bl2) {
                this.f_68956462.m_29194452(m, serverPlayerEntity);
            }
        }

        for (int k = i - this.f_26066649; k <= i + this.f_26066649; k++) {
            for (int n = j - this.f_26066649; n <= j + this.f_26066649; n++) {
                ChunkPos chunkPos = new ChunkPos(k, n);
                this.f_66201429.m_55480450(serverPlayerEntity, chunkPos, new Packet[2], !bl && !bl3, bl && !bl2);
            }
        }
    }

    public void m_83314048(ServerPlayerEntity serverPlayerEntity) {
        int i = MathHelper.floor(serverPlayerEntity.x) >> 4;
        int j = MathHelper.floor(serverPlayerEntity.z) >> 4;
        int k = serverPlayerEntity.m_36445792().x;
        int l = serverPlayerEntity.m_36445792().z;
        long m = ChunkPos.toLong(k, l);
        long n = ChunkPos.toLong(i, j);
        boolean bl = this.f_41747219.m_09273060(serverPlayerEntity);
        boolean bl2 = this.m_94211550(serverPlayerEntity);
        boolean bl3 = m != n;
        if (bl3 || bl != bl2) {
            if (!bl && bl2 || bl3) {
                this.f_68956462.m_29194452(m, serverPlayerEntity);
            }

            if (bl && !bl2 || bl3) {
                this.f_68956462.m_94138486(n, serverPlayerEntity);
            }

            if (!bl && bl2) {
                this.f_41747219.m_40623288(serverPlayerEntity);
            }

            if (bl && !bl2) {
                this.f_41747219.m_14952563(serverPlayerEntity);
            }

            if (bl3) {
                this.f_41747219.m_45034854(m, n, serverPlayerEntity);
            }

            int o = Math.min(i, k) - this.f_26066649;
            int p = Math.min(j, l) - this.f_26066649;
            int q = Math.max(i, k) + this.f_26066649;
            int r = Math.max(j, l) + this.f_26066649;

            for (int s = o; s <= q; s++) {
                for (int t = p; t <= r; t++) {
                    ChunkPos chunkPos = new ChunkPos(s, t);
                    boolean bl4 = !bl && m_51785241(chunkPos, k, l) <= this.f_26066649;
                    boolean bl5 = !bl2 && m_51785241(chunkPos, i, j) <= this.f_26066649;
                    this.f_66201429.m_55480450(serverPlayerEntity, chunkPos, new Packet[2], bl4, bl5);
                }
            }
        }
    }

    public void m_12981703(int i) {
        int j = MathHelper.clamp(i + 1, 3, 33);
        if (j != this.f_26066649) {
            this.f_66201429.m_77213616(this.f_26066649, j);
            this.f_26066649 = j;
            this.f_68956462.m_01466700(j);
        }
    }

    public boolean m_38987274(ServerPlayerEntity serverPlayerEntity, int i, int j) {
        ChunkPos chunkPos = new ChunkPos(i, j);
        ChunkHolder chunkHolder = this.m_59150326(chunkPos.toLong());
        if (chunkHolder == null) {
            return false;
        } else {
            return chunkHolder.m_80853977() != null ? m_38039621(chunkPos, serverPlayerEntity, false) <= this.f_26066649 : false;
        }
    }

    @Override
    public Stream<ServerPlayerEntity> m_75267705(ChunkPos chunkPos, boolean bl, boolean bl2) {
        return this.f_41747219.m_31487869(chunkPos.toLong()).filter(serverPlayerEntity -> {
            int i = m_38039621(chunkPos, serverPlayerEntity, bl2);
            return i > this.f_26066649 ? false : !bl || i == this.f_26066649;
        });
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
}

