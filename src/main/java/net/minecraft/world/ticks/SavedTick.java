package net.minecraft.world.ticks;

import it.unimi.dsi.fastutil.Hash.Strategy;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.ChunkPos;

public record SavedTick<T>(T type, BlockPos pos, int delay, TickPriority priority) {
    private static final String TAG_ID = "i";
    private static final String TAG_X = "x";
    private static final String TAG_Y = "y";
    private static final String TAG_Z = "z";
    private static final String TAG_DELAY = "t";
    private static final String TAG_PRIORITY = "p";
    public static final Strategy<SavedTick<?>> UNIQUE_TICK_HASH = new Strategy<SavedTick<?>>() {
        public int hashCode(SavedTick<?> savedTick) {
            return 31 * savedTick.pos().hashCode() + savedTick.type().hashCode();
        }

        public boolean equals(@Nullable SavedTick<?> savedTick, @Nullable SavedTick<?> savedTick2) {
            if (savedTick == savedTick2) {
                return true;
            } else {
                return savedTick != null && savedTick2 != null ? savedTick.type() == savedTick2.type() && savedTick.pos().equals(savedTick2.pos()) : false;
            }
        }
    };

    public static <T> void loadTickList(ListTag tag, Function<String, Optional<T>> function, ChunkPos chunkPos, Consumer<SavedTick<T>> consumer) {
        long l = chunkPos.toLong();

        for (int i = 0; i < tag.size(); i++) {
            CompoundTag compoundTag = tag.getCompound(i);
            loadTick(compoundTag, function).ifPresent(savedTick -> {
                if (ChunkPos.asLong(savedTick.pos()) == l) {
                    consumer.accept((SavedTick<T>)savedTick);
                }
            });
        }
    }

    public static <T> Optional<SavedTick<T>> loadTick(CompoundTag tag, Function<String, Optional<T>> function) {
        return function.apply(tag.getString("i")).map(object -> {
            BlockPos blockPos = new BlockPos(tag.getInt("x"), tag.getInt("y"), tag.getInt("z"));
            return new SavedTick<>((T)object, blockPos, tag.getInt("t"), TickPriority.byValue(tag.getInt("p")));
        });
    }

    private static CompoundTag saveTick(String id, BlockPos pos, int delay, TickPriority priority) {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("i", id);
        compoundTag.putInt("x", pos.getX());
        compoundTag.putInt("y", pos.getY());
        compoundTag.putInt("z", pos.getZ());
        compoundTag.putInt("t", delay);
        compoundTag.putInt("p", priority.getValue());
        return compoundTag;
    }

    public static <T> CompoundTag saveTick(ScheduledTick<T> tick, Function<T, String> function, long l) {
        return saveTick(function.apply(tick.type()), tick.pos(), (int)(tick.triggerTick() - l), tick.priority());
    }

    public CompoundTag save(Function<T, String> function) {
        return saveTick(function.apply(this.type), this.pos, this.delay, this.priority);
    }

    public ScheduledTick<T> unpack(long l, long subTickOrder) {
        return new ScheduledTick<>(this.type, this.pos, l + this.delay, this.priority, subTickOrder);
    }

    public static <T> SavedTick<T> probe(T type, BlockPos pos) {
        return new SavedTick<>(type, pos, 0, TickPriority.NORMAL);
    }
}

