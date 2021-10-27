package net.minecraft.world.ticks;

import com.google.common.collect.ImmutableList;
import it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.ChunkPos;

public class LevelChunkTicks<T> implements SerializableTickContainer<T>, TickContainerAccess<T> {
    private final Queue<ScheduledTick<T>> tickQueue;
    @Nullable
    private List<SavedTick<T>> pendingTicks;
    private final Set<ScheduledTick<?>> ticksPerPosition;
    @Nullable
    private BiConsumer<LevelChunkTicks<T>, ScheduledTick<T>> onTickAdded;

    public LevelChunkTicks() {
        this.tickQueue = new PriorityQueue(ScheduledTick.DRAIN_ORDER);
        this.ticksPerPosition = new ObjectOpenCustomHashSet(ScheduledTick.UNIQUE_TICK_HASH);
    }

    public LevelChunkTicks(List<SavedTick<T>> list) {
        this.tickQueue = new PriorityQueue(ScheduledTick.DRAIN_ORDER);
        this.ticksPerPosition = new ObjectOpenCustomHashSet(ScheduledTick.UNIQUE_TICK_HASH);
        this.pendingTicks = list;
        Iterator var2 = list.iterator();

        while(var2.hasNext()) {
            SavedTick<T> savedTick = (SavedTick)var2.next();
            this.ticksPerPosition.add(ScheduledTick.probe(savedTick.type(), savedTick.pos()));
        }

    }

    public void setOnTickAdded(@Nullable BiConsumer<LevelChunkTicks<T>, ScheduledTick<T>> biConsumer) {
        this.onTickAdded = biConsumer;
    }

    @Nullable
    public ScheduledTick<T> peek() {
        return (ScheduledTick)this.tickQueue.peek();
    }

    @Nullable
    public ScheduledTick<T> poll() {
        ScheduledTick<T> scheduledTick = (ScheduledTick)this.tickQueue.poll();
        if (scheduledTick != null) {
            this.ticksPerPosition.remove(scheduledTick);
        }

        return scheduledTick;
    }

    public void schedule(ScheduledTick<T> scheduledTick) {
        if (this.ticksPerPosition.add(scheduledTick)) {
            this.scheduleUnchecked(scheduledTick);
        }

    }

    private void scheduleUnchecked(ScheduledTick<T> scheduledTick) {
        this.tickQueue.add(scheduledTick);
        if (this.onTickAdded != null) {
            this.onTickAdded.accept(this, scheduledTick);
        }

    }

    public boolean hasScheduledTick(BlockPos blockPos, T object) {
        return this.ticksPerPosition.contains(ScheduledTick.probe(object, blockPos));
    }

    public void removeIf(Predicate<ScheduledTick<T>> predicate) {
        Iterator<ScheduledTick<T>> iterator = this.tickQueue.iterator();

        while(iterator.hasNext()) {
            ScheduledTick<T> scheduledTick = (ScheduledTick)iterator.next();
            if (predicate.test(scheduledTick)) {
                iterator.remove();
                this.ticksPerPosition.remove(scheduledTick);
            }
        }

    }

    public Stream<ScheduledTick<T>> getAll() {
        return this.tickQueue.stream();
    }

    public int count() {
        return this.tickQueue.size() + (this.pendingTicks != null ? this.pendingTicks.size() : 0);
    }

    public ListTag save(long l, Function<T, String> function) {
        ListTag listTag = new ListTag();
        Iterator var5;
        if (this.pendingTicks != null) {
            var5 = this.pendingTicks.iterator();

            while(var5.hasNext()) {
                SavedTick<T> savedTick = (SavedTick)var5.next();
                listTag.add(savedTick.save(function));
            }
        }

        var5 = this.tickQueue.iterator();

        while(var5.hasNext()) {
            ScheduledTick<T> scheduledTick = (ScheduledTick)var5.next();
            listTag.add(SavedTick.saveTick(scheduledTick, function, l));
        }

        return listTag;
    }

    public void unpack(long l) {
        if (this.pendingTicks != null) {
            int i = -this.pendingTicks.size();
            Iterator var4 = this.pendingTicks.iterator();

            while(var4.hasNext()) {
                SavedTick<T> savedTick = (SavedTick)var4.next();
                this.scheduleUnchecked(savedTick.unpack(l, (long)(i++)));
            }
        }

        this.pendingTicks = null;
    }

    public static <T> LevelChunkTicks<T> load(ListTag listTag, Function<String, Optional<T>> function, ChunkPos chunkPos) {
        ImmutableList.Builder<SavedTick<T>> builder = ImmutableList.builder();
        Objects.requireNonNull(builder);
        SavedTick.loadTickList(listTag, function, chunkPos, builder::add);
        return new LevelChunkTicks(builder.build());
    }
}

