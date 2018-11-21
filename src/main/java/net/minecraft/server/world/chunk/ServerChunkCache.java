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
import net.minecraft.unmapped.C_1166271;
import net.minecraft.unmapped.C_3480970;
import net.minecraft.unmapped.C_5079592;
import net.minecraft.unmapped.C_8168133;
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
    private static final int f_1100845 = (int)Math.pow(17.0, 2.0);
    public static final int f_8714914 = 33 + ChunkStatus.m_2492549();
    private static final List<ChunkStatus> f_3810208 = ChunkStatus.m_3027297();
    private final ServerChunkCache.C_5673942 f_4636032;
    private final AbstractChunkGenerator<?> generator;
    private final ChunkStorage storage;
    private final World world;
    private final Thread f_3237884;
    private final Queue<Runnable> f_0359679 = Queues.newConcurrentLinkedQueue();
    private final C_3480970 f_2275423 = new C_3480970();
    private final Long2ObjectLinkedOpenHashMap<ChunkHolder> chunks = new Long2ObjectLinkedOpenHashMap<>();
    private volatile Long2ObjectLinkedOpenHashMap<ChunkHolder> f_9122398 = this.chunks.clone();
    private final LongSet chunksToUnload = new LongOpenHashSet();
    private boolean f_0513682 = false;
    private int f_0827215;
    private long f_8151254;
    private final ExecutorService f_6449133;
    private final AtomicInteger f_0214878 = new AtomicInteger(1);
    private final List<Long2ObjectLinkedOpenHashMap<List<Runnable>>> f_7766732 = IntStream.range(0, f_8714914 + 2)
        .mapToObj(ix -> new Long2ObjectLinkedOpenHashMap())
        .collect(Collectors.toList());
    private int f_6558117 = this.f_7766732.size();
    private final ChunkMap f_4570328;
    private final AtomicInteger f_3153642 = new AtomicInteger();
    private final AtomicInteger f_3593992 = new AtomicInteger();
    private final AtomicInteger f_8306639 = new AtomicInteger();
    private int f_8060891 = 0;
    private boolean f_1416803 = true;
    private boolean f_3340189 = true;

    public ServerChunkCache(World world, ChunkStorage chunkStorage, AbstractChunkGenerator<?> abstractChunkGenerator, int i, int j) {
        this.world = world;
        this.storage = chunkStorage;
        this.generator = abstractChunkGenerator;
        this.f_3237884 = Thread.currentThread();
        if (j <= 0) {
            this.f_6449133 = MoreExecutors.newDirectExecutorService();
        } else {
            this.f_6449133 = new ForkJoinPool(j, forkJoinPool -> {
                ForkJoinWorkerThread forkJoinWorkerThread = new ForkJoinWorkerThread(forkJoinPool) {};
                forkJoinWorkerThread.setName("WorldGen-Worker-" + this.f_0214878.getAndIncrement());
                return forkJoinWorkerThread;
            }, (thread, throwable) -> LOGGER.error(String.format("Caught exception in thread %s", thread), throwable), true);
        }

        this.f_4570328 = new ChunkMap(this, this.f_0359679::addAll, world.getDimension().hasSkyLight());
        this.f_4636032 = new ServerChunkCache.C_5673942();
        this.m_5351683(i);
    }

    @Override
    public C_5079592 m_4366730() {
        return this.f_4570328;
    }

    public static double m_2087241(ChunkPos chunkPos, Entity entity) {
        double d = chunkPos.x * 16 + 8;
        double e = chunkPos.z * 16 + 8;
        double f = d - entity.x;
        double g = e - entity.z;
        return f * f + g * g;
    }

    public static int m_7366936(ChunkPos chunkPos, Entity entity) {
        return m_3024795(chunkPos, MathHelper.floor(entity.x / 16.0), MathHelper.floor(entity.z / 16.0));
    }

    private static int m_3024795(ChunkPos chunkPos, int i, int j) {
        int k = chunkPos.x - i;
        int l = chunkPos.z - j;
        return Math.max(Math.abs(k), Math.abs(l));
    }

    public CompletableFuture<ChunkAccess> m_1351490(ProtoChunk protoChunk) {
        return CompletableFuture.supplyAsync(() -> {
            ChunkPos chunkPos = protoChunk.getPos();
            WorldChunk worldChunk;
            if (protoChunk instanceof ImposterProtoChunk) {
                worldChunk = ((ImposterProtoChunk)protoChunk).m_8442175();
            } else {
                worldChunk = new WorldChunk(this.world, protoChunk, chunkPos.x, chunkPos.z);
            }

            this.f_4570328.m_1716694(worldChunk::load);
            ChunkHolder chunkHolder = this.m_3511768(chunkPos.toLong());
            worldChunk.m_6551237(() -> ChunkHolder.m_8368201(chunkHolder.m_1169452()));
            return worldChunk;
        }, this.f_0359679::add);
    }

    public CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>> m_4020588(ChunkPos chunkPos) {
        CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.C_7867660>> completableFuture = this.m_0597054(chunkPos, 1, i -> ChunkStatus.FULL_CHUNK);
        return completableFuture.thenApplyAsync(
            either -> {
                Optional<ChunkHolder.C_7867660> optional = this.m_0597054(chunkPos, 1, i -> ChunkStatus.FULL_CHUNK)
                    .getNow((Either<List<ChunkAccess>, ChunkHolder.C_7867660>)either)
                    .right();
                return optional.isPresent() ? Either.right(optional.get()) : either.mapLeft(list -> {
                    WorldChunk worldChunk = (WorldChunk)list.get(list.size() / 2);
                    if (!Objects.equals(chunkPos, worldChunk.getPos())) {
                        throw new IllegalStateException();
                    }

                    worldChunk.doPostProcessing();
                    this.f_3153642.getAndIncrement();
                    Packet<?>[] packets = new Packet[2];
                    this.f_2275423.m_7910441(chunkPos.toLong()).forEach(serverPlayerEntity -> {
                        ChunkPos chunkPos2 = serverPlayerEntity.m_7607614();
                        if (m_3024795(chunkPos, chunkPos2.x, chunkPos2.z) <= this.f_0827215) {
                            if (packets[0] == null) {
                                packets[0] = new WorldChunkS2CPacket(worldChunk, 65535);
                                packets[1] = new C_8168133(worldChunk.getPos(), this.m_4366730());
                            }

                            serverPlayerEntity.m_0015132(chunkPos, packets[0], packets[1]);
                        }
                    });
                    return worldChunk;
                });
            },
            this.f_4570328::m_1716694
        );
    }

    public CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>> m_5270310(ChunkPos chunkPos) {
        return this.m_0597054(chunkPos, 2, i -> ChunkStatus.FULL_CHUNK)
            .thenApply(
                either -> {
                    Optional<ChunkHolder.C_7867660> optional = this.m_0597054(chunkPos, 1, i -> ChunkStatus.FULL_CHUNK)
                        .getNow((Either<List<ChunkAccess>, ChunkHolder.C_7867660>)either)
                        .right();
                    return optional.isPresent() ? Either.right(optional.get()) : either.mapLeft(list -> (WorldChunk)list.get(list.size() / 2));
                }
            );
    }

    public void m_9706814(int i) {
        this.f_3153642.set(0);
        this.f_8060891 = i;
        this.f_3593992.set(0);
        this.f_8306639.set(0);
    }

    public String m_3499926() {
        int i = this.f_3593992.get();
        int j = this.f_8306639.get();
        int k = this.m_9576280();
        int l = this.f_3153642.get();
        return String.format("%5d | %5d | %5d | %5d (%3d%% %3d%%)", i, i - j, k, l, (int)(j * 100.0F / i), (int)(l * 100.0F / this.f_8060891));
    }

    private int m_6452456() {
        return 33 - this.f_0827215;
    }

    public boolean m_7521319() {
        return this.f_4636032.m_2237676()
            || this.f_7766732.stream().anyMatch(long2ObjectLinkedOpenHashMap -> !long2ObjectLinkedOpenHashMap.isEmpty())
            || this.m_9576280() != 0
            || this.m_4366730().m_9257012();
    }

    @Nullable
    private ChunkHolder m_3511768(long l) {
        return this.chunks.get(l);
    }

    @Nullable
    private ChunkHolder m_2627917(long l) {
        return this.f_9122398.get(l);
    }

    @Nullable
    @Override
    public ChunkAccess getChunk(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        boolean bl2 = Thread.currentThread() == this.f_3237884;
        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> completableFuture;
        if (bl2) {
            completableFuture = this.m_4133705(i, j, chunkStatus, bl);

            while (!completableFuture.isDone()) {
                if (!this.m_9134099()) {
                    Thread.yield();
                }
            }
        } else {
            completableFuture = CompletableFuture.<CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>>>supplyAsync(
                    () -> this.m_4133705(i, j, chunkStatus, bl), this.f_0359679::add
                )
                .thenCompose(completableFuturex -> (CompletionStage<Either<ChunkAccess, ChunkHolder.C_7867660>>)completableFuturex);
        }

        return completableFuture.join().map(chunkAccess -> (ChunkAccess)chunkAccess, c_7867660 -> {
            if (bl) {
                throw new IllegalStateException("Chunk not there when requested: " + c_7867660);
            } else {
                return null;
            }
        });
    }

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> m_4133705(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        ChunkPos chunkPos = new ChunkPos(i, j);
        long l = chunkPos.toLong();
        ChunkHolder chunkHolder = this.m_2627917(l);
        int k = 33 + ChunkStatus.m_0650033(chunkStatus);
        if (bl && (chunkHolder == null || chunkHolder.m_1169452() > k)) {
            this.m_2201764();
            chunkHolder = this.m_2627917(l);
            if (chunkHolder == null || chunkHolder.m_1169452() > k) {
                this.f_4636032.m_7723428(k, chunkPos);
                this.m_2201764();
                chunkHolder = this.m_2627917(l);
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
        ChunkHolder chunkHolder = this.m_2627917(new ChunkPos(i, j).toLong());
        int k = 33 + ChunkStatus.m_0650033(ChunkStatus.FULL_CHUNK);
        return chunkHolder != null && chunkHolder.m_1169452() <= k
            ? chunkHolder.m_7793487(ChunkStatus.FULL_CHUNK).getNow(ChunkHolder.f_3066090).left().isPresent()
            : false;
    }

    @Override
    public BlockView m_6525570(int i, int j) {
        long l = ChunkPos.toLong(i, j);
        ChunkHolder chunkHolder = this.m_2627917(l);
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

    public boolean m_9134099() {
        if (this.m_2201764()) {
            return true;
        }

        Runnable runnable = this.f_0359679.poll();
        if (runnable != null) {
            runnable.run();
            return true;
        }

        if (256 - this.m_9576280() > 0 && this.f_6558117 < this.f_7766732.size()) {
            Long2ObjectLinkedOpenHashMap<List<Runnable>> long2ObjectLinkedOpenHashMap = this.f_7766732.get(this.f_6558117);
            List<Runnable> list = long2ObjectLinkedOpenHashMap.removeFirst();

            while (this.f_6558117 < this.f_7766732.size() && this.f_7766732.get(this.f_6558117).isEmpty()) {
                this.f_6558117++;
            }

            this.f_8306639.addAndGet(list.size());
            list.forEach(Runnable::run);
            return true;
        } else {
            return false;
        }
    }

    private boolean m_2201764() {
        if (this.f_4636032.m_4302175(this)) {
            this.m_4467670();
            return true;
        } else {
            return false;
        }
    }

    public void m_0356515() {
        this.f_4570328.m_9888070();
    }

    @Override
    public boolean m_9814056(Entity entity) {
        ChunkHolder chunkHolder = this.m_2627917(ChunkPos.toLong(MathHelper.floor(entity.x) >> 4, MathHelper.floor(entity.z) >> 4));
        if (chunkHolder == null) {
            return false;
        }

        Either<WorldChunk, ChunkHolder.C_7867660> either = chunkHolder.m_6544019().getNow(ChunkHolder.f_2456820);
        return either.left().isPresent();
    }

    @Environment(EnvType.CLIENT)
    public String m_6561631(ChunkPos chunkPos) {
        ChunkHolder chunkHolder = this.m_2627917(chunkPos.toLong());
        if (chunkHolder == null) {
            return "null";
        }

        String string = chunkHolder.m_1169452() + "\n";
        ChunkStatus chunkStatus = chunkHolder.m_6053616();
        ChunkAccess chunkAccess = chunkHolder.m_1358760();
        if (chunkStatus != null) {
            string = string + "St: §" + chunkStatus.m_0881561() + chunkStatus + '§' + "r\n";
        }

        if (chunkAccess != null) {
            string = string + "Ch: §" + chunkAccess.getStatus().m_0881561() + chunkAccess.getStatus() + '§' + "r\n";
        }

        ChunkHolder.C_7318955 c_7318955 = chunkHolder.m_1602626();
        string = string + "§" + c_7318955.ordinal() + c_7318955;
        return string + '§' + "r";
    }

    private int m_9576280() {
        if (this.f_6449133 instanceof ForkJoinPool) {
            ForkJoinPool forkJoinPool = (ForkJoinPool)this.f_6449133;
            return forkJoinPool.getQueuedSubmissionCount() + (int)forkJoinPool.getQueuedTaskCount();
        } else {
            return 0;
        }
    }

    private void m_9619660(long l, int i, Runnable runnable) {
        this.f_7766732.get(i).computeIfAbsent(l, lx -> Lists.newArrayList()).add(runnable);
        this.f_6558117 = Math.min(this.f_6558117, i);
        this.f_3593992.getAndIncrement();
    }

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> m_3092206(ChunkPos chunkPos, int i, ChunkStatus chunkStatus) {
        if (chunkStatus == ChunkStatus.EMPTY) {
            return CompletableFuture.supplyAsync(() -> {
                ChunkAccess chunkAccess = this.storage.loadProtoChunk(this.world, chunkPos.x, chunkPos.z);
                if (chunkAccess != null) {
                    chunkAccess.setLastSaveTime(this.world.getTime());
                    return Either.left(chunkAccess);
                } else {
                    return Either.left(new ProtoChunk(chunkPos, UpgradeData.EMPTY));
                }
            }, runnable -> this.m_9619660(chunkPos.toLong(), i, runnable));
        }

        CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.C_7867660>> completableFuture = this.m_0597054(
            chunkPos, chunkStatus.getRange(), ix -> this.m_2515318(chunkStatus, ix)
        );
        return CompletableFuture.<Object>supplyAsync(() -> null, runnable -> this.m_9619660(chunkPos.toLong(), i, runnable))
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
            }, c_7867660 -> CompletableFuture.completedFuture(Either.right(c_7867660))), this.f_6449133));
    }

    private CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.C_7867660>> m_0597054(ChunkPos chunkPos, int i, IntFunction<ChunkStatus> intFunction) {
        List<CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>>> list = Lists.newArrayList();
        int j = chunkPos.x;
        int k = chunkPos.z;

        for (int l = -i; l <= i; l++) {
            for (int m = -i; m <= i; m++) {
                int n = Math.max(Math.abs(m), Math.abs(l));
                ChunkPos chunkPos2 = new ChunkPos(j + m, k + l);
                long o = chunkPos2.toLong();
                ChunkHolder chunkHolder = this.m_3511768(o);
                if (chunkHolder == null) {
                    return CompletableFuture.completedFuture(Either.right(ChunkHolder.C_7867660.f_7337344));
                }

                ChunkStatus chunkStatus = intFunction.apply(n);
                CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> completableFuture = chunkHolder.m_0883002(chunkStatus, this);
                list.add(completableFuture);
            }
        }

        CompletableFuture<List<Either<ChunkAccess, ChunkHolder.C_7867660>>> completableFuture2 = Utils.m_7512452(list);
        return completableFuture2.thenApply(listx -> {
            List<ChunkAccess> list2 = Lists.newArrayList();

            for (Either<ChunkAccess, ChunkHolder.C_7867660> either : listx) {
                Optional<ChunkAccess> optional = either.left();
                if (!optional.isPresent()) {
                    return Either.right(either.right().get());
                }

                list2.add(optional.get());
            }

            return Either.left(list2);
        });
    }

    private ChunkStatus m_2515318(ChunkStatus chunkStatus, int i) {
        ChunkStatus chunkStatus2;
        if (i == 0) {
            chunkStatus2 = chunkStatus.m_4282424();
        } else {
            chunkStatus2 = ChunkStatus.m_8278601(ChunkStatus.m_0650033(chunkStatus) + i);
        }

        return chunkStatus2;
    }

    @Nullable
    private ChunkHolder m_6807718(long l, int i, @Nullable ChunkHolder chunkHolder, int j) {
        if (i > f_8714914) {
            if (j <= f_8714914) {
                this.chunksToUnload.add(l);
                if (chunkHolder != null) {
                    chunkHolder.m_9637996(i);
                }
            }
        } else {
            if (chunkHolder != null) {
                Long2ObjectMap<List<Runnable>> long2ObjectMap = this.f_7766732.get(j);
                List<Runnable> list = long2ObjectMap.remove(l);
                if (j == this.f_6558117) {
                    while (this.f_6558117 < this.f_7766732.size() && this.f_7766732.get(this.f_6558117).isEmpty()) {
                        this.f_6558117++;
                    }
                }

                if (list != null) {
                    this.f_7766732.get(i).computeIfAbsent(l, lx -> Lists.newArrayList()).addAll(list);
                    this.f_6558117 = Math.min(this.f_6558117, i);
                }

                this.chunksToUnload.remove(l);
            }

            if (chunkHolder == null) {
                chunkHolder = new ChunkHolder(new ChunkPos(l), i, this.m_4366730(), this.f_2275423);
                this.chunks.put(l, chunkHolder);
                this.f_0513682 = true;
            } else {
                chunkHolder.m_9637996(i);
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
        for (ChunkHolder chunkHolder : this.f_9122398.values()) {
            WorldChunk worldChunk = chunkHolder.m_7951067();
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
            this.f_4570328.close();
            this.f_6449133.shutdown();
            if (!this.f_6449133.awaitTermination(3L, TimeUnit.SECONDS)) {
                this.f_6449133.shutdownNow();
            }

            this.f_9122398.values().forEach(chunkHolder -> {
                ChunkAccess chunkAccess = chunkHolder.m_1358760();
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
        this.world.m_6826177().push("purge");
        this.f_4636032.m_2549008();
        this.m_4467670();
        this.world.m_6826177().swap("light");
        this.m_0356515();
        this.world.m_6826177().swap("chunks");
        this.m_6552410();
        this.world.m_6826177().swap("unload");
        this.m_8818944(booleanSupplier);
        this.world.m_6826177().swap("promote_chunks");
        this.world.m_6826177().swap("storage");

        boolean bl;
        do {
            bl = this.storage.m_3920056();
        } while (bl && booleanSupplier.getAsBoolean());

        this.world.m_6826177().pop();
    }

    private void m_8818944(BooleanSupplier booleanSupplier) {
        if (!this.world.m_4213525()) {
            LongIterator longIterator = this.chunksToUnload.iterator();

            for (int i = 0; longIterator.hasNext() && (booleanSupplier.getAsBoolean() || i < 200 || this.chunksToUnload.size() > 2000); longIterator.remove()) {
                long l = longIterator.nextLong();
                ChunkHolder chunkHolder = this.chunks.remove(l);
                if (chunkHolder != null) {
                    this.f_0513682 = true;
                    i++;
                    CompletableFuture<ChunkAccess> completableFuture = chunkHolder.m_1243352();
                    completableFuture.thenAcceptAsync(chunkAccess -> {
                        if (chunkAccess != null) {
                            this.saveChunk(chunkAccess, true);

                            for (int ix = 0; ix < 16; ix++) {
                                this.f_4570328.m_3567210(chunkAccess.getPos().x, ix, chunkAccess.getPos().z, true);
                            }
                        }
                    }, this.f_0359679::add);
                }
            }
        }
    }

    private void m_4467670() {
        if (this.f_0513682) {
            this.f_9122398 = this.chunks.clone();
            this.f_0513682 = false;
        }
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
            int i = this.f_4636032.m_7778878();
            int j = this.world.getGameRules().getInt("randomTickSpeed");
            BlockPos blockPos = this.world.getSpawnPoint();
            boolean bl3 = worldData.getTime() % 400L == 0L;
            ObjectBidirectionalIterator<Entry<ChunkHolder>> objectBidirectionalIterator = this.f_9122398.long2ObjectEntrySet().fastIterator();

            while (objectBidirectionalIterator.hasNext()) {
                Entry<ChunkHolder> entry = objectBidirectionalIterator.next();
                ChunkHolder chunkHolder = entry.getValue();
                WorldChunk worldChunk = chunkHolder.m_7951067();
                if (worldChunk != null) {
                    chunkHolder.sendChanges(worldChunk, this.f_0827215);
                    ChunkPos chunkPos = chunkHolder.getPos();
                    if (!this.f_2275423.m_7910441(chunkPos.toLong()).noneMatch(serverPlayerEntity -> m_2087241(chunkPos, serverPlayerEntity) < 16384.0)) {
                        worldChunk.setInhabitedTime(worldChunk.getInhabitedTime() + m);
                        if (bl2 && (this.f_1416803 || this.f_3340189) && this.world.getWorldBorder().contains(worldChunk.getPos())) {
                            this.world.m_6826177().push("spawner");

                            for (MobCategory mobCategory : MobCategory.values()) {
                                if ((!mobCategory.isPeaceful() || this.f_3340189)
                                    && (mobCategory.isPeaceful() || this.f_1416803)
                                    && (!mobCategory.isRare() || bl3)) {
                                    int k = mobCategory.getCap() * i / f_1100845;
                                    int n = this.world.getEntityCount(mobCategory.getType(), k);
                                    if (n <= k) {
                                        NaturalSpawner.tick(mobCategory, this.world, worldChunk, blockPos);
                                    }
                                }
                            }

                            this.world.m_6826177().pop();
                        }

                        this.world.m_5999736(worldChunk, j);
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
        return this.f_9122398.size();
    }

    public void m_4669967(BlockPos blockPos) {
        int i = blockPos.getX() >> 4;
        int j = blockPos.getZ() >> 4;
        ChunkHolder chunkHolder = this.m_2627917(ChunkPos.toLong(i, j));
        if (chunkHolder != null) {
            chunkHolder.onBlockChanged(blockPos.getX() & 15, blockPos.getY(), blockPos.getZ() & 15);
        }
    }

    @Override
    public void m_9405110(LightType lightType, int i, int j, int k) {
        this.f_4570328.m_1716694(() -> {
            ChunkHolder chunkHolder = this.m_2627917(ChunkPos.toLong(i, k));
            if (chunkHolder != null) {
                chunkHolder.m_8575060(lightType, j);
            }
        });
    }

    public void m_5924045(ChunkPos chunkPos, int i) {
        this.f_4636032.m_7543068(chunkPos, i);
    }

    @Override
    public void m_5359146(ChunkPos chunkPos, boolean bl) {
        this.f_4636032.m_2619693(chunkPos, bl);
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
                this.f_4636032.m_9883721(l, this.m_6452456(), serverPlayerEntity);
            }
        } else {
            long m = serverPlayerEntity.m_7607614().toLong();
            this.f_2275423.m_2915508(m, serverPlayerEntity);
            if (!bl2) {
                this.f_4636032.m_2005702(m, serverPlayerEntity);
            }
        }

        for (int k = i - this.f_0827215; k <= i + this.f_0827215; k++) {
            for (int n = j - this.f_0827215; n <= j + this.f_0827215; n++) {
                ChunkPos chunkPos = new ChunkPos(k, n);
                this.m_6154414(serverPlayerEntity, chunkPos, new Packet[2], !bl && !bl3, bl && !bl2);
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
                this.f_4636032.m_2005702(m, serverPlayerEntity);
            }

            if (bl && !bl2 || bl3) {
                this.f_4636032.m_9883721(n, this.m_6452456(), serverPlayerEntity);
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
                    this.m_6154414(serverPlayerEntity, chunkPos, new Packet[2], bl4, bl5);
                }
            }
        }
    }

    public void m_5351683(int i) {
        int j = MathHelper.clamp(i + 1, 3, 33);
        if (j != this.f_0827215) {
            for (ChunkHolder chunkHolder : this.chunks.values()) {
                ChunkPos chunkPos = chunkHolder.getPos();
                Packet<?>[] packets = new Packet[2];
                this.f_2275423.m_7910441(chunkPos.toLong()).forEach(serverPlayerEntity -> {
                    int jx = m_7366936(chunkPos, serverPlayerEntity);
                    boolean bl = jx <= this.f_0827215;
                    boolean bl2 = jx <= j;
                    this.m_6154414(serverPlayerEntity, chunkPos, packets, bl, bl2);
                });
            }

            this.f_0827215 = j;
            int k = this.m_6452456();
            this.f_4636032.m_2338214(k);
        }
    }

    private void m_6154414(ServerPlayerEntity serverPlayerEntity, ChunkPos chunkPos, Packet<?>[] packets, boolean bl, boolean bl2) {
        if (serverPlayerEntity.world == this.world) {
            if (bl2 && !bl) {
                ChunkHolder chunkHolder = this.m_2627917(chunkPos.toLong());
                if (chunkHolder != null) {
                    WorldChunk worldChunk = chunkHolder.m_7951067();
                    if (worldChunk != null) {
                        this.f_4570328.m_1716694(() -> {
                            if (packets[0] == null) {
                                packets[0] = new WorldChunkS2CPacket(worldChunk, 65535);
                                packets[1] = new C_8168133(chunkPos, this.m_4366730());
                            }

                            serverPlayerEntity.m_0015132(chunkPos, packets[0], packets[1]);
                        });
                    }
                }
            }

            if (!bl2 && bl) {
                serverPlayerEntity.m_1175838(chunkPos);
            }
        }
    }

    public boolean m_8276379(ServerPlayerEntity serverPlayerEntity, int i, int j) {
        ChunkPos chunkPos = new ChunkPos(i, j);
        ChunkHolder chunkHolder = this.m_2627917(chunkPos.toLong());
        if (chunkHolder == null) {
            return false;
        } else {
            return chunkHolder.m_7951067() != null ? m_7366936(chunkPos, serverPlayerEntity) <= this.f_0827215 : false;
        }
    }

    @Override
    public void m_2520307(boolean bl, boolean bl2) {
        this.f_1416803 = bl;
        this.f_3340189 = bl2;
    }

    class C_5673942 extends C_1166271 {
        private C_5673942() {
        }

        @Override
        protected boolean m_0213106(long l) {
            return ServerChunkCache.this.chunksToUnload.contains(l);
        }

        @Nullable
        @Override
        protected ChunkHolder m_1614636(long l) {
            return ServerChunkCache.this.m_3511768(l);
        }

        @Nullable
        @Override
        protected ChunkHolder m_2717151(long l, int i, @Nullable ChunkHolder chunkHolder, int j) {
            return ServerChunkCache.this.m_6807718(l, i, chunkHolder, j);
        }
    }
}

