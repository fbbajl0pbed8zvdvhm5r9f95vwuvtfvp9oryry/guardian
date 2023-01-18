package net.minecraft.world.level.timers;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import com.google.common.primitives.UnsignedLong;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import org.slf4j.Logger;

public class TimerQueue<T> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String CALLBACK_DATA_TAG = "Callback";
    private static final String TIMER_NAME_TAG = "Name";
    private static final String TIMER_TRIGGER_TIME_TAG = "TriggerTime";
    private final TimerCallbacks<T> callbacksRegistry;
    private final Queue<Event<T>> queue;
    private UnsignedLong sequentialId;
    private final Table<String, Long, Event<T>> events;

    private static <T> Comparator<Event<T>> createComparator() {
        return Comparator.comparingLong((event) -> {
            return event.triggerTime;
        }).thenComparing((event) -> {
            return event.sequentialId;
        });
    }

    public TimerQueue(TimerCallbacks<T> timerCallbacks, Stream<? extends Dynamic<?>> stream) {
        this(timerCallbacks);
        this.queue.clear();
        this.events.clear();
        this.sequentialId = UnsignedLong.ZERO;
        stream.forEach((dynamic) -> {
            Tag tag = (Tag)dynamic.convert(NbtOps.INSTANCE).getValue();
            if (tag instanceof CompoundTag compoundTag) {
                this.loadEvent(compoundTag);
            } else {
                LOGGER.warn((String)"Invalid format of events: {}", (Object)tag);
            }

        });
    }

    public TimerQueue(TimerCallbacks<T> timerCallbacks) {
        this.queue = new PriorityQueue(createComparator());
        this.sequentialId = UnsignedLong.ZERO;
        this.events = HashBasedTable.create();
        this.callbacksRegistry = timerCallbacks;
    }

    public void tick(T object, long l) {
        while(true) {
            Event<T> event = (Event)this.queue.peek();
            if (event == null || event.triggerTime > l) {
                return;
            }

            this.queue.remove();
            this.events.remove(event.id, l);
            event.callback.handle(object, this, l);
        }
    }

    public void schedule(String string, long l, TimerCallback<T> timerCallback) {
        if (!this.events.contains(string, l)) {
            this.sequentialId = this.sequentialId.plus(UnsignedLong.ONE);
            Event<T> event = new Event(l, this.sequentialId, string, timerCallback);
            this.events.put(string, l, event);
            this.queue.add(event);
        }
    }

    public int remove(String string) {
        Collection<Event<T>> collection = this.events.row(string).values();
        Queue var10001 = this.queue;
        Objects.requireNonNull(var10001);
        collection.forEach(var10001::remove);
        int i = collection.size();
        collection.clear();
        return i;
    }

    public Set<String> getEventsIds() {
        return Collections.unmodifiableSet(this.events.rowKeySet());
    }

    private void loadEvent(CompoundTag compoundTag) {
        CompoundTag compoundTag2 = compoundTag.getCompound("Callback");
        TimerCallback<T> timerCallback = this.callbacksRegistry.deserialize(compoundTag2);
        if (timerCallback != null) {
            String string = compoundTag.getString("Name");
            long l = compoundTag.getLong("TriggerTime");
            this.schedule(string, l, timerCallback);
        }

    }

    private CompoundTag storeEvent(Event<T> event) {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("Name", event.id);
        compoundTag.putLong("TriggerTime", event.triggerTime);
        compoundTag.put("Callback", this.callbacksRegistry.serialize(event.callback));
        return compoundTag;
    }

    public ListTag store() {
        ListTag listTag = new ListTag();
        Stream var10000 = this.queue.stream().sorted(createComparator()).map(this::storeEvent);
        Objects.requireNonNull(listTag);
        var10000.forEach(listTag::add);
        return listTag;
    }

    public static class Event<T> {
        public final long triggerTime;
        public final UnsignedLong sequentialId;
        public final String id;
        public final TimerCallback<T> callback;

        Event(long l, UnsignedLong unsignedLong, String string, TimerCallback<T> timerCallback) {
            this.triggerTime = l;
            this.sequentialId = unsignedLong;
            this.id = string;
            this.callback = timerCallback;
        }
    }
}

