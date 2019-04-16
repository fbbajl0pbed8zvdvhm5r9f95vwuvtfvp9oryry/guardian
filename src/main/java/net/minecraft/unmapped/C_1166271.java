package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntMaps;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectAVLTreeSet;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSortedSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import javax.annotation.Nullable;
import net.minecraft.server.ChunkHolder;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.SectionPos;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class C_1166271 {
    private static final Logger f_1855725 = LogManager.getLogger();
    private static final int f_5318875 = 33 + ChunkStatus.m_0650033(ChunkStatus.FULL_CHUNK) - 2;
    private final Long2ObjectMap<ObjectSet<ServerPlayerEntity>> f_1214733 = new Long2ObjectOpenHashMap<>();
    private final Long2ObjectMap<ObjectSet<ServerPlayerEntity>> f_9338628 = new Long2ObjectOpenHashMap<>();
    private final Long2ObjectOpenHashMap<ObjectSortedSet<C_1583565<?>>> f_1746220 = new Long2ObjectOpenHashMap<>();
    private final C_1166271.C_6384796 f_4361942 = new C_1166271.C_6384796();
    private final C_1166271.C_6578587 f_3474491 = new C_1166271.C_6578587();
    private int f_2612803;
    private final C_1166271.C_0165189 f_5745511 = new C_1166271.C_0165189(8);
    private final C_1166271.C_9932653 f_1108611 = new C_1166271.C_9932653(33);
    private final Set<ChunkHolder> f_9480356 = Sets.newHashSet();
    private final ChunkHolder.C_5701759 f_3354077;
    private final C_6600273<C_5409725.C_6769437<Runnable>> f_3105043;
    private final C_6600273<C_5409725.C_9787737> f_3293377;
    private final LongSet f_1141999 = new LongOpenHashSet();
    private final Executor f_3302485;
    private long f_2661612;

    protected C_1166271(Executor executor, Executor executor2) {
        C_7154685<Runnable> c_7154685 = C_7154685.m_6029101(executor2, "player ticket throttler");
        C_5409725 c_5409725 = new C_5409725(ImmutableList.of(c_7154685), executor, 15);
        this.f_3354077 = c_5409725;
        this.f_3105043 = c_5409725.m_0163845(c_7154685, true);
        this.f_3293377 = c_5409725.m_4668090(c_7154685);
        this.f_3302485 = executor2;
    }

    protected void m_0273535(int i) {
        int j = this.m_7107081();
        this.f_2612803 = i;
        int k = this.m_7107081();

        for (Entry<ObjectSet<ServerPlayerEntity>> entry : this.f_9338628.long2ObjectEntrySet()) {
            this.f_3474491.m_8042407(entry.getLongKey(), k, k < j);
        }
    }

    protected void m_2549008() {
        this.f_2661612++;
        ObjectIterator<Entry<ObjectSortedSet<C_1583565<?>>>> objectIterator = this.f_1746220.long2ObjectEntrySet().fastIterator();

        while (objectIterator.hasNext()) {
            Entry<ObjectSortedSet<C_1583565<?>>> entry = objectIterator.next();
            if (entry.getValue().removeIf(c_1583565 -> c_1583565.m_4867989() == C_0971125.f_4243322 && c_1583565.m_3622139() != this.f_2661612)) {
                this.f_4361942.m_6041496(entry.getLongKey(), this.m_9750437(entry.getValue()), false);
            }

            if (entry.getValue().isEmpty()) {
                objectIterator.remove();
            }
        }
    }

    private int m_9750437(ObjectSortedSet<C_1583565<?>> objectSortedSet) {
        ObjectBidirectionalIterator<C_1583565<?>> objectBidirectionalIterator = objectSortedSet.iterator();
        return objectBidirectionalIterator.hasNext() ? objectBidirectionalIterator.next().m_1084080() : C_6792903.f_6981430 + 1;
    }

    protected abstract boolean m_0213106(long l);

    @Nullable
    protected abstract ChunkHolder m_1614636(long l);

    @Nullable
    protected abstract ChunkHolder m_2717151(long l, int i, @Nullable ChunkHolder chunkHolder, int j);

    public boolean m_4302175(C_6792903 c_6792903) {
        this.f_5745511.m_5835611();
        this.f_1108611.m_5835611();
        this.f_3474491.m_9728986();
        int i = Integer.MAX_VALUE - this.f_4361942.m_4988806(Integer.MAX_VALUE);
        boolean bl = i != 0;
        if (bl) {
        }

        if (!this.f_9480356.isEmpty()) {
            this.f_9480356.forEach(chunkHolderx -> chunkHolderx.m_1911196(c_6792903));
            this.f_9480356.clear();
            return true;
        }

        if (!this.f_1141999.isEmpty()) {
            LongIterator longIterator = this.f_1141999.iterator();

            while (longIterator.hasNext()) {
                long l = longIterator.nextLong();
                if (this.m_7393622(l).stream().anyMatch(c_1583565 -> c_1583565.m_4867989() == C_0971125.f_3058799)) {
                    ChunkHolder chunkHolder = c_6792903.m_9197767(l);
                    if (chunkHolder == null) {
                        throw new IllegalStateException();
                    }

                    CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>> completableFuture = chunkHolder.m_6544019();
                    completableFuture.thenAccept(either -> this.f_3302485.execute(() -> this.f_3293377.tell(C_5409725.m_2619593(() -> {}, l, false))));
                }
            }

            this.f_1141999.clear();
        }

        return bl;
    }

    private void m_2878012(long l, C_1583565<?> c_1583565) {
        ObjectSortedSet<C_1583565<?>> objectSortedSet = this.m_7393622(l);
        ObjectBidirectionalIterator<C_1583565<?>> objectBidirectionalIterator = objectSortedSet.iterator();
        int i;
        if (objectBidirectionalIterator.hasNext()) {
            i = objectBidirectionalIterator.next().m_1084080();
        } else {
            i = C_6792903.f_6981430 + 1;
        }

        if (objectSortedSet.add(c_1583565)) {
        }

        if (c_1583565.m_1084080() < i) {
            this.f_4361942.m_6041496(l, c_1583565.m_1084080(), true);
        }
    }

    private void m_7523030(long l, C_1583565<?> c_1583565) {
        ObjectSortedSet<C_1583565<?>> objectSortedSet = this.m_7393622(l);
        if (objectSortedSet.remove(c_1583565)) {
        }

        if (objectSortedSet.isEmpty()) {
            this.f_1746220.remove(l);
        }

        this.f_4361942.m_6041496(l, this.m_9750437(objectSortedSet), false);
    }

    public <T> void m_9417472(C_0971125<T> c_0971125, ChunkPos chunkPos, int i, T object) {
        this.m_2878012(chunkPos.toLong(), new C_1583565<>(c_0971125, i, object, this.f_2661612));
    }

    public <T> void m_7781256(C_0971125<T> c_0971125, ChunkPos chunkPos, int i, T object) {
        C_1583565<T> c_1583565 = new C_1583565<>(c_0971125, i, object, this.f_2661612);
        this.m_7523030(chunkPos.toLong(), c_1583565);
    }

    public <T> void m_9210055(C_0971125<T> c_0971125, ChunkPos chunkPos, int i, T object) {
        this.m_2878012(chunkPos.toLong(), new C_1583565<>(c_0971125, 33 - i, object, this.f_2661612));
    }

    public <T> void m_4205187(C_0971125<T> c_0971125, ChunkPos chunkPos, int i, T object) {
        C_1583565<T> c_1583565 = new C_1583565<>(c_0971125, 33 - i, object, this.f_2661612);
        this.m_7523030(chunkPos.toLong(), c_1583565);
    }

    private ObjectSortedSet<C_1583565<?>> m_7393622(long l) {
        return this.f_1746220.computeIfAbsent(l, lx -> new ObjectAVLTreeSet<>());
    }

    protected void m_2619693(ChunkPos chunkPos, boolean bl) {
        C_1583565<ChunkPos> c_1583565 = new C_1583565<>(C_0971125.f_8735958, 32, chunkPos, this.f_2661612);
        if (bl) {
            this.m_2878012(chunkPos.toLong(), c_1583565);
        } else {
            this.m_7523030(chunkPos.toLong(), c_1583565);
        }
    }

    private int m_7107081() {
        return 16 - this.f_2612803;
    }

    public void m_9883721(SectionPos sectionPos, ServerPlayerEntity serverPlayerEntity) {
        long l = sectionPos.toChunkPos().toLong();
        serverPlayerEntity.m_3712357(sectionPos);
        serverPlayerEntity.networkHandler.sendPacket(new C_5891488(sectionPos.x(), sectionPos.z()));
        this.f_9338628.computeIfAbsent(sectionPos.toLong(), lx -> new ObjectOpenHashSet<>()).add(serverPlayerEntity);
        this.f_1214733.computeIfAbsent(l, lx -> new ObjectOpenHashSet<>()).add(serverPlayerEntity);
        this.f_5745511.m_6041496(l, 0, true);
        this.f_1108611.m_6041496(l, 0, true);
        this.f_3474491.m_8042407(sectionPos.toLong(), this.m_7107081(), true);
    }

    public void m_2005702(SectionPos sectionPos, ServerPlayerEntity serverPlayerEntity) {
        long l = sectionPos.toChunkPos().toLong();
        ObjectSet<ServerPlayerEntity> objectSet = this.f_9338628.get(sectionPos.toLong());
        if (objectSet != null) {
            objectSet.remove(serverPlayerEntity);
            if (objectSet.isEmpty()) {
                this.f_9338628.remove(sectionPos.toLong());
                this.f_3474491.m_8042407(sectionPos.toLong(), Integer.MAX_VALUE, false);
            }

            ObjectSet<ServerPlayerEntity> objectSet2 = this.f_1214733.get(l);
            objectSet2.remove(serverPlayerEntity);
            if (objectSet2.isEmpty()) {
                this.f_1214733.remove(l);
                this.f_5745511.m_6041496(l, Integer.MAX_VALUE, false);
                this.f_1108611.m_6041496(l, Integer.MAX_VALUE, false);
            }
        }
    }

    protected void m_2338214(int i) {
        this.f_1108611.m_7125646(i);
    }

    public int m_7778878() {
        this.f_5745511.m_5835611();
        return this.f_5745511.f_9862790.size();
    }

    class C_0165189 extends C_2806874 {
        protected final Long2ByteMap f_9862790 = new Long2ByteOpenHashMap();
        protected final int f_2141366;

        protected C_0165189(int i) {
            super(i + 2, 16, 256);
            this.f_2141366 = i;
            this.f_9862790.defaultReturnValue((byte)(i + 2));
        }

        @Override
        protected int m_3448744(long l) {
            return this.f_9862790.get(l);
        }

        @Override
        protected void m_5647383(long l, int i) {
            byte b;
            if (i > this.f_2141366) {
                b = this.f_9862790.remove(l);
            } else {
                b = this.f_9862790.put(l, (byte)i);
            }

            this.m_9980966(l, b, i);
        }

        protected void m_9980966(long l, int i, int j) {
        }

        @Override
        protected int m_9054999(long l) {
            return this.m_3255141(l) ? 0 : Integer.MAX_VALUE;
        }

        private boolean m_3255141(long l) {
            ObjectSet<ServerPlayerEntity> objectSet = C_1166271.this.f_1214733.get(l);
            return objectSet != null && !objectSet.isEmpty();
        }

        public void m_5835611() {
            this.m_1026112(Integer.MAX_VALUE);
        }
    }

    class C_6384796 extends C_2806874 {
        public C_6384796() {
            super(C_6792903.f_6981430 + 2, 16, 256);
        }

        @Override
        protected int m_9054999(long l) {
            ObjectSortedSet<C_1583565<?>> objectSortedSet = C_1166271.this.f_1746220.get(l);
            if (objectSortedSet == null) {
                return Integer.MAX_VALUE;
            }

            ObjectBidirectionalIterator<C_1583565<?>> objectBidirectionalIterator = objectSortedSet.iterator();
            return !objectBidirectionalIterator.hasNext() ? Integer.MAX_VALUE : objectBidirectionalIterator.next().m_1084080();
        }

        @Override
        protected int m_3448744(long l) {
            if (!C_1166271.this.m_0213106(l)) {
                ChunkHolder chunkHolder = C_1166271.this.m_1614636(l);
                if (chunkHolder != null) {
                    return chunkHolder.m_1169452();
                }
            }

            return C_6792903.f_6981430 + 1;
        }

        @Override
        protected void m_5647383(long l, int i) {
            ChunkHolder chunkHolder = C_1166271.this.m_1614636(l);
            int j = chunkHolder == null ? C_6792903.f_6981430 + 1 : chunkHolder.m_1169452();
            if (j != i) {
                chunkHolder = C_1166271.this.m_2717151(l, i, chunkHolder, j);
                if (chunkHolder != null) {
                    C_1166271.this.f_9480356.add(chunkHolder);
                }
            }
        }

        public int m_4988806(int i) {
            return this.m_1026112(i);
        }
    }

    class C_6578587 extends C_0956697 {
        protected final Long2ByteMap f_5852738 = new Long2ByteOpenHashMap();

        protected C_6578587() {
            super(18, 16, 256);
            this.f_5852738.defaultReturnValue((byte)18);
        }

        @Override
        protected int m_3448744(long l) {
            return this.f_5852738.get(l);
        }

        @Override
        protected void m_5647383(long l, int i) {
            if (i > 16) {
                this.f_5852738.remove(l);
            } else {
                this.f_5852738.put(l, (byte)i);
            }
        }

        @Override
        protected int m_3348420(long l) {
            return this.m_7422389(l) ? C_1166271.this.m_7107081() : Integer.MAX_VALUE;
        }

        private boolean m_7422389(long l) {
            ObjectSet<ServerPlayerEntity> objectSet = C_1166271.this.f_9338628.get(l);
            return objectSet != null && !objectSet.isEmpty();
        }

        public void m_9728986() {
            this.m_1026112(Integer.MAX_VALUE);
        }
    }

    class C_9932653 extends C_1166271.C_0165189 {
        private int f_2928785;
        private final Long2IntMap f_9311497 = Long2IntMaps.synchronize(new Long2IntOpenHashMap());
        private final LongSet f_3531148 = new LongOpenHashSet();

        protected C_9932653(int i) {
            super(i);
            this.f_2928785 = 0;
            this.f_9311497.defaultReturnValue(i + 2);
        }

        @Override
        protected void m_9980966(long l, int i, int j) {
            this.f_3531148.add(l);
        }

        public void m_7125646(int i) {
            for (it.unimi.dsi.fastutil.longs.Long2ByteMap.Entry entry : this.f_9862790.long2ByteEntrySet()) {
                byte b = entry.getByteValue();
                long l = entry.getLongKey();
                this.m_0286217(l, b, this.m_6340369(b), b <= i - 2);
            }

            this.f_2928785 = i;
        }

        private void m_0286217(long l, int i, boolean bl, boolean bl2) {
            if (bl != bl2) {
                C_1583565<?> c_1583565 = new C_1583565<>(C_0971125.f_3058799, C_1166271.f_5318875, new ChunkPos(l), C_1166271.this.f_2661612);
                if (bl2) {
                    C_1166271.this.f_3105043.tell(C_5409725.m_8601513(() -> C_1166271.this.f_3302485.execute(() -> {
                        C_1166271.this.m_2878012(l, c_1583565);
                        C_1166271.this.f_1141999.add(l);
                    }), l, () -> i));
                } else {
                    C_1166271.this.f_3293377
                        .tell(C_5409725.m_2619593(() -> C_1166271.this.f_3302485.execute(() -> C_1166271.this.m_7523030(l, c_1583565)), l, true));
                }
            }
        }

        @Override
        public void m_5835611() {
            super.m_5835611();
            if (!this.f_3531148.isEmpty()) {
                LongIterator longIterator = this.f_3531148.iterator();

                while (longIterator.hasNext()) {
                    long l = longIterator.nextLong();
                    int i = this.f_9311497.get(l);
                    int j = this.m_3448744(l);
                    if (i != j) {
                        C_1166271.this.f_3354077.m_4439678(new ChunkPos(l), () -> this.f_9311497.get(l), j, ix -> this.f_9311497.put(l, ix));
                        this.m_0286217(l, j, this.m_6340369(i), this.m_6340369(j));
                    }
                }

                this.f_3531148.clear();
            }
        }

        private boolean m_6340369(int i) {
            return i <= this.f_2928785 - 2;
        }
    }
}

