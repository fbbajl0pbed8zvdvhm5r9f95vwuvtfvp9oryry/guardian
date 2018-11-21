package net.minecraft.server.world.chunk;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.google.common.util.concurrent.MoreExecutors;
import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinWorkerThread;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import java.util.function.IntFunction;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.WorldChunkS2CPacket;
import net.minecraft.server.ChunkHolder;
import net.minecraft.server.ChunkMap;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.unmapped.C_04050123;
import net.minecraft.unmapped.C_08834914;
import net.minecraft.unmapped.C_41155727;
import net.minecraft.unmapped.C_71214466;
import net.minecraft.util.Utils;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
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
import net.minecraft.world.chunk.ImposterProtoChunk;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.chunk.UpgradeData;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.storage.ChunkStorage;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.storage.exception.SessionLockException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerChunkCache extends ChunkSource {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int f_61101671 = (int)Math.pow(17.0, 2.0);
    public static final int f_31875654 = 33 + ChunkStatus.m_25463468();
    private static final List<ChunkStatus> f_04831459 = ChunkStatus.m_82504149();
    private final ServerChunkCache.C_58751600 f_08976720;
    private final AbstractChunkGenerator<?> generator;
    private final ChunkStorage storage;
    private final World world;
    private final Thread f_48585882;
    private final Queue<Runnable> f_19995933 = Queues.newConcurrentLinkedQueue();
    private final C_71214466 f_41747219 = new C_71214466();
    private final Long2ObjectLinkedOpenHashMap<ChunkHolder> chunks = new Long2ObjectLinkedOpenHashMap<>();
    private volatile Long2ObjectLinkedOpenHashMap<ChunkHolder> f_09837778 = this.chunks.clone();
    private final LongSet chunksToUnload = new LongOpenHashSet();
    private boolean f_08959423 = false;
    private int f_26066649;
    private long f_86752768;
    private final ExecutorService f_36363284;
    private final AtomicInteger f_43638814 = new AtomicInteger(1);
    private final List<Long2ObjectLinkedOpenHashMap<List<Runnable>>> f_72340793 = IntStream.range(0, f_31875654 + 2)
        .mapToObj(ix -> new Long2ObjectLinkedOpenHashMap())
        .collect(Collectors.toList());
    private int f_90434733 = this.f_72340793.size();
    private final ChunkMap f_30559579;
    private final AtomicInteger f_67286209 = new AtomicInteger();
    private final AtomicInteger f_06553450 = new AtomicInteger();
    private final AtomicInteger f_77075628 = new AtomicInteger();
    private int f_17809605 = 0;
    private boolean f_83678066 = true;
    private boolean f_11324694 = true;

    public ServerChunkCache(World world, ChunkStorage chunkStorage, AbstractChunkGenerator<?> abstractChunkGenerator, int i, int j) {
        this.world = world;
        this.storage = chunkStorage;
        this.generator = abstractChunkGenerator;
        this.f_48585882 = Thread.currentThread();
        if (j <= 0) {
            this.f_36363284 = MoreExecutors.newDirectExecutorService();
        } else {
            this.f_36363284 = new ForkJoinPool(j, forkJoinPool -> {
                ForkJoinWorkerThread forkJoinWorkerThread = new ForkJoinWorkerThread(forkJoinPool) {};
                forkJoinWorkerThread.setName("WorldGen-Worker-" + this.f_43638814.getAndIncrement());
                return forkJoinWorkerThread;
            }, (thread, throwable) -> LOGGER.error(String.format("Caught exception in thread %s", thread), throwable), true);
        }

        this.f_30559579 = new ChunkMap(this, this.f_19995933::addAll, world.getDimension().hasSkyLight());
        this.f_08976720 = new ServerChunkCache.C_58751600();
        this.m_12981703(i);
    }

    @Override
    public C_04050123 m_42492483() {
        return this.f_30559579;
    }

    public static double m_70697620(ChunkPos chunkPos, Entity entity) {
        double d = chunkPos.x * 16 + 8;
        double e = chunkPos.z * 16 + 8;
        double f = d - entity.x;
        double g = e - entity.z;
        return f * f + g * g;
    }

    public static int m_97828905(ChunkPos chunkPos, Entity entity) {
        return m_51785241(chunkPos, MathHelper.floor(entity.x / 16.0), MathHelper.floor(entity.z / 16.0));
    }

    private static int m_51785241(ChunkPos chunkPos, int i, int j) {
        int k = chunkPos.x - i;
        int l = chunkPos.z - j;
        return Math.max(Math.abs(k), Math.abs(l));
    }

    public CompletableFuture<ChunkAccess> m_66779346(ProtoChunk protoChunk) {
        return CompletableFuture.supplyAsync(() -> {
            ChunkPos chunkPos = protoChunk.getPos();
            WorldChunk worldChunk;
            if (protoChunk instanceof ImposterProtoChunk) {
                worldChunk = ((ImposterProtoChunk)protoChunk).m_89760510();
            } else {
                worldChunk = new WorldChunk(this.world, protoChunk, chunkPos.x, chunkPos.z);
            }

            this.f_30559579.m_15290128(worldChunk::load);
            ChunkHolder chunkHolder = this.m_59150326(chunkPos.toLong());
            worldChunk.m_26577299(() -> ChunkHolder.m_60429249(chunkHolder.m_45095840()));
            return worldChunk;
        }, this.f_19995933::add);
    }

    public CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>> m_19244780(ChunkPos chunkPos) {
        CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.C_79647026>> completableFuture = this.m_69252588(chunkPos, 1, i -> ChunkStatus.FULL_CHUNK);
        return completableFuture.thenApplyAsync(
            either -> {
                Optional<ChunkHolder.C_79647026> optional = this.m_69252588(chunkPos, 1, i -> ChunkStatus.FULL_CHUNK)
                    .getNow((Either<List<ChunkAccess>, ChunkHolder.C_79647026>)either)
                    .right();
                return optional.isPresent() ? Either.right(optional.get()) : either.mapLeft(list -> {
                    WorldChunk worldChunk = (WorldChunk)list.get(list.size() / 2);
                    if (!Objects.equals(chunkPos, worldChunk.getPos())) {
                        throw new IllegalStateException();
                    }

                    worldChunk.doPostProcessing();
                    this.f_67286209.getAndIncrement();
                    Packet<?>[] packets = new Packet[2];
                    this.f_41747219.m_31487869(chunkPos.toLong()).forEach(serverPlayerEntity -> {
                        ChunkPos chunkPos2 = serverPlayerEntity.m_36445792();
                        if (m_51785241(chunkPos, chunkPos2.x, chunkPos2.z) <= this.f_26066649) {
                            if (packets[0] == null) {
                                packets[0] = new WorldChunkS2CPacket(worldChunk, 65535);
                                packets[1] = new C_08834914(worldChunk.getPos(), this.m_42492483());
                            }

                            serverPlayerEntity.m_93900877(chunkPos, packets[0], packets[1]);
                        }
                    });
                    return worldChunk;
                });
            },
            this.f_30559579::m_15290128
        );
    }

    public CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>> m_97798409(ChunkPos chunkPos) {
        return this.m_69252588(chunkPos, 2, i -> ChunkStatus.FULL_CHUNK)
            .thenApply(
                either -> {
                    Optional<ChunkHolder.C_79647026> optional = this.m_69252588(chunkPos, 1, i -> ChunkStatus.FULL_CHUNK)
                        .getNow((Either<List<ChunkAccess>, ChunkHolder.C_79647026>)either)
                        .right();
                    return optional.isPresent() ? Either.right(optional.get()) : either.mapLeft(list -> (WorldChunk)list.get(list.size() / 2));
                }
            );
    }

    public void m_38168637(int i) {
        this.f_67286209.set(0);
        this.f_17809605 = i;
        this.f_06553450.set(0);
        this.f_77075628.set(0);
    }

    public String m_60783460() {
        int i = this.f_06553450.get();
        int j = this.f_77075628.get();
        int k = this.m_78572278();
        int l = this.f_67286209.get();
        return String.format("%5d | %5d | %5d | %5d (%3d%% %3d%%)", i, i - j, k, l, (int)(j * 100.0F / i), (int)(l * 100.0F / this.f_17809605));
    }

    private int m_15400596() {
        return 33 - this.f_26066649;
    }

    public boolean m_00985731() {
        return this.f_08976720.m_56435581()
            || this.f_72340793.stream().anyMatch(long2ObjectLinkedOpenHashMap -> !long2ObjectLinkedOpenHashMap.isEmpty())
            || this.m_78572278() != 0
            || this.m_42492483().m_56287915();
    }

    @Nullable
    private ChunkHolder m_59150326(long l) {
        return this.chunks.get(l);
    }

    @Nullable
    private ChunkHolder m_43125558(long l) {
        return this.f_09837778.get(l);
    }

    @Nullable
    @Override
    public ChunkAccess getChunk(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        boolean bl2 = Thread.currentThread() == this.f_48585882;
        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> completableFuture;
        if (bl2) {
            completableFuture = this.m_12466789(i, j, chunkStatus, bl);

            while (!completableFuture.isDone()) {
                if (!this.m_92360948()) {
                    Thread.yield();
                }
            }
        } else {
            completableFuture = CompletableFuture.<CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>>>supplyAsync(
                    () -> this.m_12466789(i, j, chunkStatus, bl), this.f_19995933::add
                )
                .thenCompose(completableFuturex -> (CompletionStage<Either<ChunkAccess, ChunkHolder.C_79647026>>)completableFuturex);
        }

        return completableFuture.join().map(chunkAccess -> (ChunkAccess)chunkAccess, c_79647026 -> {
            if (bl) {
                throw new IllegalStateException("Chunk not there when requested: " + c_79647026);
            } else {
                return null;
            }
        });
    }

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> m_12466789(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        ChunkPos chunkPos = new ChunkPos(i, j);
        long l = chunkPos.toLong();
        ChunkHolder chunkHolder = this.m_43125558(l);
        int k = 33 + ChunkStatus.m_18089344(chunkStatus);
        if (bl && (chunkHolder == null || chunkHolder.m_45095840() > k)) {
            this.m_42307027();
            chunkHolder = this.m_43125558(l);
            if (chunkHolder == null || chunkHolder.m_45095840() > k) {
                this.f_08976720.m_56713622(k, chunkPos);
                this.m_42307027();
                chunkHolder = this.m_43125558(l);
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
        ChunkHolder chunkHolder = this.m_43125558(new ChunkPos(i, j).toLong());
        int k = 33 + ChunkStatus.m_18089344(ChunkStatus.FULL_CHUNK);
        return chunkHolder != null && chunkHolder.m_45095840() <= k
            ? chunkHolder.m_96207847(ChunkStatus.FULL_CHUNK).getNow(ChunkHolder.f_84074002).left().isPresent()
            : false;
    }

    @Override
    public BlockView m_16648713(int i, int j) {
        long l = ChunkPos.toLong(i, j);
        ChunkHolder chunkHolder = this.m_43125558(l);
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

    public boolean m_92360948() {
        if (this.m_42307027()) {
            return true;
        }

        Runnable runnable = this.f_19995933.poll();
        if (runnable != null) {
            runnable.run();
            return true;
        }

        if (256 - this.m_78572278() > 0 && this.f_90434733 < this.f_72340793.size()) {
            Long2ObjectLinkedOpenHashMap<List<Runnable>> long2ObjectLinkedOpenHashMap = this.f_72340793.get(this.f_90434733);
            List<Runnable> list = long2ObjectLinkedOpenHashMap.removeFirst();

            while (this.f_90434733 < this.f_72340793.size() && this.f_72340793.get(this.f_90434733).isEmpty()) {
                this.f_90434733++;
            }

            this.f_77075628.addAndGet(list.size());
            list.forEach(Runnable::run);
            return true;
        } else {
            return false;
        }
    }

    private boolean m_42307027() {
        if (this.f_08976720.m_97279282(this)) {
            this.m_40519685();
            return true;
        } else {
            return false;
        }
    }

    public void m_94150502() {
        this.f_30559579.m_24100397();
    }

    @Override
    public boolean m_58065033(Entity entity) {
        ChunkHolder chunkHolder = this.m_43125558(ChunkPos.toLong(MathHelper.floor(entity.x) >> 4, MathHelper.floor(entity.z) >> 4));
        if (chunkHolder == null) {
            return false;
        }

        Either<WorldChunk, ChunkHolder.C_79647026> either = chunkHolder.m_55678831().getNow(ChunkHolder.f_18643398);
        return either.left().isPresent();
    }

    @Environment(EnvType.CLIENT)
    public String m_37440671(ChunkPos chunkPos) {
        ChunkHolder chunkHolder = this.m_43125558(chunkPos.toLong());
        if (chunkHolder == null) {
            return "null";
        }

        String string = chunkHolder.m_45095840() + "\n";
        ChunkStatus chunkStatus = chunkHolder.m_43429543();
        ChunkAccess chunkAccess = chunkHolder.m_07544169();
        if (chunkStatus != null) {
            string = string + "St: §" + chunkStatus.m_10947423() + chunkStatus + '§' + "r\n";
        }

        if (chunkAccess != null) {
            string = string + "Ch: §" + chunkAccess.getStatus().m_10947423() + chunkAccess.getStatus() + '§' + "r\n";
        }

        ChunkHolder.C_75441385 c_75441385 = chunkHolder.m_05387600();
        string = string + "§" + c_75441385.ordinal() + c_75441385;
        return string + '§' + "r";
    }

    private int m_78572278() {
        if (this.f_36363284 instanceof ForkJoinPool) {
            ForkJoinPool forkJoinPool = (ForkJoinPool)this.f_36363284;
            return forkJoinPool.getQueuedSubmissionCount() + (int)forkJoinPool.getQueuedTaskCount();
        } else {
            return 0;
        }
    }

    private void m_40801347(long l, int i, Runnable runnable) {
        this.f_72340793.get(i).computeIfAbsent(l, lx -> Lists.newArrayList()).add(runnable);
        this.f_90434733 = Math.min(this.f_90434733, i);
        this.f_06553450.getAndIncrement();
    }

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> m_20520904(ChunkPos chunkPos, int i, ChunkStatus chunkStatus) {
        if (chunkStatus == ChunkStatus.EMPTY) {
            return CompletableFuture.supplyAsync(() -> {
                ChunkAccess chunkAccess = this.storage.loadProtoChunk(this.world, chunkPos.x, chunkPos.z);
                if (chunkAccess != null) {
                    chunkAccess.setLastSaveTime(this.world.getTime());
                    return Either.left(chunkAccess);
                } else {
                    return Either.left(new ProtoChunk(chunkPos, UpgradeData.EMPTY));
                }
            }, runnable -> this.m_40801347(chunkPos.toLong(), i, runnable));
        }

        CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.C_79647026>> completableFuture = this.m_69252588(
            chunkPos, chunkStatus.getRange(), ix -> this.m_13737518(chunkStatus, ix)
        );
        return CompletableFuture.<Object>supplyAsync(() -> null, runnable -> this.m_40801347(chunkPos.toLong(), i, runnable))
            .thenComposeAsync(object -> completableFuture.thenComposeAsync(either -> either.map(list -> {
                try {
                    return chunkStatus.run(this, this.generator, (List<ChunkAccess>)list).thenApply(Either::left);
                } catch (Exception exception) {
                    CrashReport crashReport = CrashReport.of(exception, "Exception generating new chunk");
                    CrashReportCategory crashReportCategory = crashReport.addCategory("Chunk to be generated");
                    crashReportCategory.add("Location", String.format("%d,%d", chunkPos.x, chunkPos.z));
                    crashReportCategory.add("Position hash", ChunkPos.toLong(chunkPos.x, chunkPos.z));
                    crashReportCategory.add("Generator", this.generator);
                    throw new CrashException(crashReport);
                }
            }, c_79647026 -> CompletableFuture.completedFuture(Either.right(c_79647026))), this.f_36363284));
    }

    private CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.C_79647026>> m_69252588(ChunkPos chunkPos, int i, IntFunction<ChunkStatus> intFunction) {
        List<CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>>> list = Lists.newArrayList();
        int j = chunkPos.x;
        int k = chunkPos.z;

        for (int l = -i; l <= i; l++) {
            for (int m = -i; m <= i; m++) {
                int n = Math.max(Math.abs(m), Math.abs(l));
                ChunkPos chunkPos2 = new ChunkPos(j + m, k + l);
                long o = chunkPos2.toLong();
                ChunkHolder chunkHolder = this.m_59150326(o);
                if (chunkHolder == null) {
                    return CompletableFuture.completedFuture(Either.right(ChunkHolder.C_79647026.f_11849484));
                }

                ChunkStatus chunkStatus = intFunction.apply(n);
                CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> completableFuture = chunkHolder.m_76831749(chunkStatus, this);
                list.add(completableFuture);
            }
        }

        CompletableFuture<List<Either<ChunkAccess, ChunkHolder.C_79647026>>> completableFuture2 = Utils.m_53647348(list);
        return completableFuture2.thenApply(listx -> {
            List<ChunkAccess> list2 = Lists.newArrayList();

            for (Either<ChunkAccess, ChunkHolder.C_79647026> either : listx) {
                Optional<ChunkAccess> optional = either.left();
                if (!optional.isPresent()) {
                    return Either.right(either.right().get());
                }

                list2.add(optional.get());
            }

            return Either.left(list2);
        });
    }

    private ChunkStatus m_13737518(ChunkStatus chunkStatus, int i) {
        ChunkStatus chunkStatus2;
        if (i == 0) {
            chunkStatus2 = chunkStatus.m_49204464();
        } else {
            chunkStatus2 = ChunkStatus.m_36707625(ChunkStatus.m_18089344(chunkStatus) + i);
        }

        return chunkStatus2;
    }

    @Nullable
    private ChunkHolder m_10708228(long l, int i, @Nullable ChunkHolder chunkHolder, int j) {
        if (i > f_31875654) {
            if (j <= f_31875654) {
                this.chunksToUnload.add(l);
                if (chunkHolder != null) {
                    chunkHolder.m_80984410(i);
                }
            }
        } else {
            if (chunkHolder != null) {
                Long2ObjectMap<List<Runnable>> long2ObjectMap = this.f_72340793.get(j);
                List<Runnable> list = long2ObjectMap.remove(l);
                if (j == this.f_90434733) {
                    while (this.f_90434733 < this.f_72340793.size() && this.f_72340793.get(this.f_90434733).isEmpty()) {
                        this.f_90434733++;
                    }
                }

                if (list != null) {
                    this.f_72340793.get(i).computeIfAbsent(l, lx -> Lists.newArrayList()).addAll(list);
                    this.f_90434733 = Math.min(this.f_90434733, i);
                }

                this.chunksToUnload.remove(l);
            }

            if (chunkHolder == null) {
                chunkHolder = new ChunkHolder(new ChunkPos(l), i, this.m_42492483(), this.f_41747219);
                this.chunks.put(l, chunkHolder);
                this.f_08959423 = true;
            } else {
                chunkHolder.m_80984410(i);
            }
        }

        return chunkHolder;
    }

    private void saveChunk(ChunkAccess chunkAccess, boolean bl) {
        try {
            if (bl && chunkAccess instanceof WorldChunk) {
                ((WorldChunk)chunkAccess).unload();
            }

            if (!chunkAccess.isDirty()) {
                return;
            }

            chunkAccess.setLastSaveTime(this.world.getTime());
            this.storage.saveChunk(this.world, chunkAccess);
            chunkAccess.setDirty(false);
        } catch (IOException iOException) {
            LOGGER.error("Couldn't save chunk", iOException);
        } catch (SessionLockException sessionLockException) {
            LOGGER.error("Couldn't save chunk; already in use by another instance of Minecraft?", sessionLockException);
        }
    }

    public void save(boolean bl) {
        for (ChunkHolder chunkHolder : this.f_09837778.values()) {
            WorldChunk worldChunk = chunkHolder.m_80853977();
            if (worldChunk != null) {
                this.saveChunk(worldChunk, false);
            }
        }

        if (bl) {
            this.storage.flush();
        }
    }

    @Override
    public void close() {
        try {
            this.f_30559579.close();
            this.f_36363284.shutdown();
            if (!this.f_36363284.awaitTermination(3L, TimeUnit.SECONDS)) {
                this.f_36363284.shutdownNow();
            }

            this.f_09837778.values().forEach(chunkHolder -> {
                ChunkAccess chunkAccess = chunkHolder.m_07544169();
                if (chunkAccess != null) {
                    this.saveChunk(chunkAccess, false);
                }
            });
            this.storage.close();
        } catch (InterruptedException interruptedException) {
            LOGGER.error("Couldn't stop taskManager", interruptedException);
        }
    }

    @Override
    public void tick(BooleanSupplier booleanSupplier) {
        this.world.m_29372137().push("purge");
        this.f_08976720.m_81131323();
        this.m_40519685();
        this.world.m_29372137().swap("light");
        this.m_94150502();
        this.world.m_29372137().swap("chunks");
        this.m_24692602();
        this.world.m_29372137().swap("unload");
        this.m_57073195(booleanSupplier);
        this.world.m_29372137().swap("promote_chunks");
        this.world.m_29372137().swap("storage");

        boolean bl;
        do {
            bl = this.storage.m_82924037();
        } while (bl && booleanSupplier.getAsBoolean());

        this.world.m_29372137().pop();
    }

    private void m_57073195(BooleanSupplier booleanSupplier) {
        if (!this.world.m_20316284()) {
            LongIterator longIterator = this.chunksToUnload.iterator();

            for (int i = 0; longIterator.hasNext() && (booleanSupplier.getAsBoolean() || i < 200 || this.chunksToUnload.size() > 2000); longIterator.remove()) {
                long l = longIterator.nextLong();
                ChunkHolder chunkHolder = this.chunks.remove(l);
                if (chunkHolder != null) {
                    this.f_08959423 = true;
                    i++;
                    CompletableFuture<ChunkAccess> completableFuture = chunkHolder.m_49953931();
                    completableFuture.thenAcceptAsync(chunkAccess -> {
                        if (chunkAccess != null) {
                            this.saveChunk(chunkAccess, true);

                            for (int ix = 0; ix < 16; ix++) {
                                this.f_30559579.m_45169760(chunkAccess.getPos().x, ix, chunkAccess.getPos().z, true);
                            }
                        }
                    }, this.f_19995933::add);
                }
            }
        }
    }

    private void m_40519685() {
        if (this.f_08959423) {
            this.f_09837778 = this.chunks.clone();
            this.f_08959423 = false;
        }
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
            int i = this.f_08976720.m_91747579();
            int j = this.world.getGameRules().getInt("randomTickSpeed");
            BlockPos blockPos = this.world.getSpawnPoint();
            boolean bl3 = worldData.getTime() % 400L == 0L;
            ObjectBidirectionalIterator<Entry<ChunkHolder>> objectBidirectionalIterator = this.f_09837778.long2ObjectEntrySet().fastIterator();

            while (objectBidirectionalIterator.hasNext()) {
                Entry<ChunkHolder> entry = objectBidirectionalIterator.next();
                ChunkHolder chunkHolder = entry.getValue();
                WorldChunk worldChunk = chunkHolder.m_80853977();
                if (worldChunk != null) {
                    chunkHolder.sendChanges(worldChunk, this.f_26066649);
                    ChunkPos chunkPos = chunkHolder.getPos();
                    if (!this.f_41747219.m_31487869(chunkPos.toLong()).noneMatch(serverPlayerEntity -> m_70697620(chunkPos, serverPlayerEntity) < 16384.0)) {
                        worldChunk.setInhabitedTime(worldChunk.getInhabitedTime() + m);
                        if (bl2 && (this.f_83678066 || this.f_11324694) && this.world.getWorldBorder().contains(worldChunk.getPos())) {
                            this.world.m_29372137().push("spawner");

                            for (MobCategory mobCategory : MobCategory.values()) {
                                if ((!mobCategory.isPeaceful() || this.f_11324694)
                                    && (mobCategory.isPeaceful() || this.f_83678066)
                                    && (!mobCategory.isRare() || bl3)) {
                                    int k = mobCategory.getCap() * i / f_61101671;
                                    int n = this.world.getEntityCount(mobCategory.getType(), k);
                                    if (n <= k) {
                                        NaturalSpawner.tick(mobCategory, this.world, worldChunk, blockPos);
                                    }
                                }
                            }

                            this.world.m_29372137().pop();
                        }

                        this.world.m_06812805(worldChunk, j);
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
        return this.f_09837778.size();
    }

    public void m_17007416(BlockPos blockPos) {
        int i = blockPos.getX() >> 4;
        int j = blockPos.getZ() >> 4;
        ChunkHolder chunkHolder = this.m_43125558(ChunkPos.toLong(i, j));
        if (chunkHolder != null) {
            chunkHolder.onBlockChanged(blockPos.getX() & 15, blockPos.getY(), blockPos.getZ() & 15);
        }
    }

    @Override
    public void m_52243058(LightType lightType, int i, int j, int k) {
        this.f_30559579.m_15290128(() -> {
            ChunkHolder chunkHolder = this.m_43125558(ChunkPos.toLong(i, k));
            if (chunkHolder != null) {
                chunkHolder.m_88239860(lightType, j);
            }
        });
    }

    public void m_88356863(ChunkPos chunkPos, int i) {
        this.f_08976720.m_29714397(chunkPos, i);
    }

    @Override
    public void m_51642709(ChunkPos chunkPos, boolean bl) {
        this.f_08976720.m_94365818(chunkPos, bl);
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
                this.f_08976720.m_94138486(l, this.m_15400596(), serverPlayerEntity);
            }
        } else {
            long m = serverPlayerEntity.m_36445792().toLong();
            this.f_41747219.m_30949504(m, serverPlayerEntity);
            if (!bl2) {
                this.f_08976720.m_29194452(m, serverPlayerEntity);
            }
        }

        for (int k = i - this.f_26066649; k <= i + this.f_26066649; k++) {
            for (int n = j - this.f_26066649; n <= j + this.f_26066649; n++) {
                ChunkPos chunkPos = new ChunkPos(k, n);
                this.m_73407030(serverPlayerEntity, chunkPos, new Packet[2], !bl && !bl3, bl && !bl2);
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
                this.f_08976720.m_29194452(m, serverPlayerEntity);
            }

            if (bl && !bl2 || bl3) {
                this.f_08976720.m_94138486(n, this.m_15400596(), serverPlayerEntity);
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
                    this.m_73407030(serverPlayerEntity, chunkPos, new Packet[2], bl4, bl5);
                }
            }
        }
    }

    public void m_12981703(int i) {
        int j = MathHelper.clamp(i + 1, 3, 33);
        if (j != this.f_26066649) {
            for (ChunkHolder chunkHolder : this.chunks.values()) {
                ChunkPos chunkPos = chunkHolder.getPos();
                Packet<?>[] packets = new Packet[2];
                this.f_41747219.m_31487869(chunkPos.toLong()).forEach(serverPlayerEntity -> {
                    int jx = m_97828905(chunkPos, serverPlayerEntity);
                    boolean bl = jx <= this.f_26066649;
                    boolean bl2 = jx <= j;
                    this.m_73407030(serverPlayerEntity, chunkPos, packets, bl, bl2);
                });
            }

            this.f_26066649 = j;
            int k = this.m_15400596();
            this.f_08976720.m_01466700(k);
        }
    }

    private void m_73407030(ServerPlayerEntity serverPlayerEntity, ChunkPos chunkPos, Packet<?>[] packets, boolean bl, boolean bl2) {
        if (serverPlayerEntity.world == this.world) {
            if (bl2 && !bl) {
                ChunkHolder chunkHolder = this.m_43125558(chunkPos.toLong());
                if (chunkHolder != null) {
                    WorldChunk worldChunk = chunkHolder.m_80853977();
                    if (worldChunk != null) {
                        this.f_30559579.m_15290128(() -> {
                            if (packets[0] == null) {
                                packets[0] = new WorldChunkS2CPacket(worldChunk, 65535);
                                packets[1] = new C_08834914(chunkPos, this.m_42492483());
                            }

                            serverPlayerEntity.m_93900877(chunkPos, packets[0], packets[1]);
                        });
                    }
                }
            }

            if (!bl2 && bl) {
                serverPlayerEntity.m_84085736(chunkPos);
            }
        }
    }

    public boolean m_38987274(ServerPlayerEntity serverPlayerEntity, int i, int j) {
        ChunkPos chunkPos = new ChunkPos(i, j);
        ChunkHolder chunkHolder = this.m_43125558(chunkPos.toLong());
        if (chunkHolder == null) {
            return false;
        } else {
            return chunkHolder.m_80853977() != null ? m_97828905(chunkPos, serverPlayerEntity) <= this.f_26066649 : false;
        }
    }

    @Override
    public void m_31486492(boolean bl, boolean bl2) {
        this.f_83678066 = bl;
        this.f_11324694 = bl2;
    }

    class C_58751600 extends C_41155727 {
        private C_58751600() {
        }

        @Override
        protected boolean m_18035266(long l) {
            return ServerChunkCache.this.chunksToUnload.contains(l);
        }

        @Nullable
        @Override
        protected ChunkHolder m_60684065(long l) {
            return ServerChunkCache.this.m_59150326(l);
        }

        @Nullable
        @Override
        protected ChunkHolder m_67681392(long l, int i, @Nullable ChunkHolder chunkHolder, int j) {
            return ServerChunkCache.this.m_10708228(l, i, chunkHolder, j);
        }
    }
}

