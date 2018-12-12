package net.minecraft.unmapped;

import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectAVLTreeSet;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSortedSet;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.server.ChunkHolder;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.chunk.ServerChunkCache;
import net.minecraft.util.math.ChunkPos;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class C_1166271 extends C_2806874 {
    private static final Logger f_1855725 = LogManager.getLogger();
    private final Long2ObjectOpenHashMap<ObjectSortedSet<C_1583565<?>>> f_1746220 = new Long2ObjectOpenHashMap<>();
    private final C_1166271.C_0165189 f_1511932 = new C_1166271.C_0165189() {
        @Override
        protected boolean m_3255141(long l) {
            return C_1166271.this.m_7393622(l).stream().anyMatch(c_1583565 -> c_1583565.m_4867989() == C_0971125.f_3058799);
        }
    };
    private final Set<ChunkHolder> f_9480356 = Sets.newHashSet();
    private long f_2661612;

    protected C_1166271() {
        super(ServerChunkCache.f_8714914 + 2, 16, 256);
    }

    protected void m_2549008() {
        this.f_2661612++;
        ObjectIterator<Entry<ObjectSortedSet<C_1583565<?>>>> objectIterator = this.f_1746220.long2ObjectEntrySet().fastIterator();

        while (objectIterator.hasNext()) {
            Entry<ObjectSortedSet<C_1583565<?>>> entry = objectIterator.next();
            if (entry.getValue().removeIf(c_1583565 -> c_1583565.m_4867989() == C_0971125.f_4243322 && c_1583565.m_3622139() != this.f_2661612)) {
                this.m_6041496(entry.getLongKey(), this.m_9750437(entry.getValue()), false);
            }

            if (entry.getValue().isEmpty()) {
                objectIterator.remove();
            }
        }
    }

    private int m_9750437(ObjectSortedSet<C_1583565<?>> objectSortedSet) {
        ObjectBidirectionalIterator<C_1583565<?>> objectBidirectionalIterator = objectSortedSet.iterator();
        return objectBidirectionalIterator.hasNext() ? objectBidirectionalIterator.next().m_1084080() : ServerChunkCache.f_8714914 + 1;
    }

    @Override
    protected int m_3448744(long l) {
        if (!this.m_0213106(l)) {
            ChunkHolder chunkHolder = this.m_1614636(l);
            if (chunkHolder != null) {
                return chunkHolder.m_1169452();
            }
        }

        return ServerChunkCache.f_8714914 + 1;
    }

    protected abstract boolean m_0213106(long l);

    @Nullable
    protected abstract ChunkHolder m_1614636(long l);

    @Override
    protected void m_5647383(long l, int i) {
        ChunkHolder chunkHolder = this.m_1614636(l);
        int j = chunkHolder == null ? ServerChunkCache.f_8714914 + 1 : chunkHolder.m_1169452();
        if (j != i) {
            chunkHolder = this.m_2717151(l, i, chunkHolder, j);
            if (chunkHolder != null) {
                this.f_9480356.add(chunkHolder);
            }
        }
    }

    @Nullable
    protected abstract ChunkHolder m_2717151(long l, int i, @Nullable ChunkHolder chunkHolder, int j);

    @Override
    protected int m_9054999(long l) {
        ObjectSortedSet<C_1583565<?>> objectSortedSet = this.f_1746220.get(l);
        if (objectSortedSet == null) {
            return Integer.MAX_VALUE;
        }

        ObjectBidirectionalIterator<C_1583565<?>> objectBidirectionalIterator = objectSortedSet.iterator();
        return !objectBidirectionalIterator.hasNext() ? Integer.MAX_VALUE : objectBidirectionalIterator.next().m_1084080();
    }

    public boolean m_4302175(C_6792903 c_6792903) {
        int i = Integer.MAX_VALUE - this.m_1026112(Integer.MAX_VALUE);
        boolean bl = i != 0;
        if (bl) {
        }

        if (!this.f_9480356.isEmpty()) {
            this.f_9480356.forEach(chunkHolder -> chunkHolder.m_1911196(c_6792903));
            this.f_9480356.clear();
            return true;
        } else {
            return bl;
        }
    }

    private void m_2878012(long l, C_1583565<?> c_1583565) {
        ObjectSortedSet<C_1583565<?>> objectSortedSet = this.m_7393622(l);
        ObjectBidirectionalIterator<C_1583565<?>> objectBidirectionalIterator = objectSortedSet.iterator();
        int i;
        if (objectBidirectionalIterator.hasNext()) {
            i = objectBidirectionalIterator.next().m_1084080();
        } else {
            i = ServerChunkCache.f_8714914 + 1;
        }

        objectSortedSet.add(c_1583565);
        if (c_1583565.m_1084080() < i) {
            this.m_6041496(l, c_1583565.m_1084080(), true);
        }
    }

    public <T> void m_9417472(C_0971125<T> c_0971125, ChunkPos chunkPos, int i, T object) {
        this.m_2878012(chunkPos.toLong(), new C_1583565<>(c_0971125, i, object, this.f_2661612));
    }

    public <T> void m_9210055(C_0971125<T> c_0971125, ChunkPos chunkPos, int i, T object) {
        this.m_2878012(chunkPos.toLong(), new C_1583565<>(c_0971125, 33 - i, object, this.f_2661612));
    }

    public <T> void m_4205187(C_0971125<T> c_0971125, ChunkPos chunkPos, int i, T object) {
        ObjectSortedSet<C_1583565<?>> objectSortedSet = this.m_7393622(chunkPos.toLong());
        C_1583565<T> c_1583565 = new C_1583565<>(c_0971125, 33 - i, object, this.f_2661612);
        objectSortedSet.remove(c_1583565);
        this.m_6041496(chunkPos.toLong(), this.m_9750437(objectSortedSet), false);
    }

    private ObjectSortedSet<C_1583565<?>> m_7393622(long l) {
        return this.f_1746220.computeIfAbsent(l, lx -> new ObjectAVLTreeSet<>());
    }

    protected void m_2619693(ChunkPos chunkPos, boolean bl) {
        C_1583565<ChunkPos> c_1583565 = new C_1583565<>(C_0971125.f_8735958, 32, chunkPos, this.f_2661612);
        if (bl) {
            this.m_2878012(chunkPos.toLong(), c_1583565);
        } else {
            ObjectSortedSet<C_1583565<?>> objectSortedSet = this.m_7393622(chunkPos.toLong());
            objectSortedSet.remove(c_1583565);
            this.m_6041496(chunkPos.toLong(), this.m_9750437(objectSortedSet), false);
        }
    }

    public void m_9883721(long l, int i, ServerPlayerEntity serverPlayerEntity) {
        this.m_2878012(l, serverPlayerEntity.m_5282139(l, i, this.f_2661612));
        this.f_1511932.m_6041496(l, 0, true);
    }

    public void m_2005702(long l, ServerPlayerEntity serverPlayerEntity) {
        ObjectSortedSet<C_1583565<?>> objectSortedSet = this.m_7393622(l);
        objectSortedSet.remove(serverPlayerEntity.m_6670009());
        this.m_6041496(l, this.m_9750437(objectSortedSet), false);
        this.f_1511932
            .m_6041496(l, objectSortedSet.stream().anyMatch(c_1583565 -> c_1583565.m_4867989() == C_0971125.f_3058799) ? 0 : Integer.MAX_VALUE, false);
    }

    protected void m_2338214(int i) {
        for (Entry<ObjectSortedSet<C_1583565<?>>> entry : this.f_1746220.long2ObjectEntrySet()) {
            ObjectSortedSet<C_1583565<?>> objectSortedSet = entry.getValue();
            if (!objectSortedSet.isEmpty()) {
                int j = objectSortedSet.first().m_1084080();

                for (C_1583565<?> c_1583565 : objectSortedSet.stream()
                    .filter(c_1583565x -> c_1583565x.m_4867989() == C_0971125.f_3058799)
                    .collect(Collectors.toList())) {
                    objectSortedSet.remove(c_1583565);
                    objectSortedSet.add(c_1583565.m_4202420(i));
                }

                int k = objectSortedSet.first().m_1084080();
                if (j != k) {
                    this.m_6041496(entry.getLongKey(), k, k < j);
                }
            }
        }
    }

    public int m_7778878() {
        this.f_1511932.m_5835611();
        return this.f_1511932.f_9862790.size();
    }

    abstract static class C_0165189 extends C_2806874 {
        private final Long2ByteMap f_9862790 = new Long2ByteOpenHashMap();

        protected C_0165189() {
            super(10, 16, 256);
            this.f_9862790.defaultReturnValue((byte)10);
        }

        @Override
        protected int m_3448744(long l) {
            return this.f_9862790.get(l);
        }

        @Override
        protected void m_5647383(long l, int i) {
            if (i > 8) {
                this.f_9862790.remove(l);
            } else {
                this.f_9862790.put(l, (byte)i);
            }
        }

        @Override
        protected int m_9054999(long l) {
            return this.m_3255141(l) ? 0 : Integer.MAX_VALUE;
        }

        protected abstract boolean m_3255141(long l);

        public void m_5835611() {
            this.m_1026112(Integer.MAX_VALUE);
        }
    }
}

