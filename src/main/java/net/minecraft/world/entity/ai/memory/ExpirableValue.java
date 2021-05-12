package net.minecraft.world.entity.ai.memory;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.util.VisibleForDebug;

public class ExpirableValue<T> {
    private final T value;
    private long timeToLive;

    public ExpirableValue(T object, long l) {
        this.value = object;
        this.timeToLive = l;
    }

    public void tick() {
        if (this.canExpire()) {
            --this.timeToLive;
        }

    }

    public static <T> ExpirableValue<T> of(T object) {
        return new ExpirableValue(object, Long.MAX_VALUE);
    }

    public static <T> ExpirableValue<T> of(T object, long l) {
        return new ExpirableValue(object, l);
    }

    public long getTimeToLive() {
        return this.timeToLive;
    }

    public T getValue() {
        return this.value;
    }

    public boolean hasExpired() {
        return this.timeToLive <= 0L;
    }

    public String toString() {
        Object var10000 = this.value;
        return "" + var10000 + (this.canExpire() ? " (ttl: " + this.timeToLive + ")" : "");
    }

    @VisibleForDebug
    public boolean canExpire() {
        return this.timeToLive != Long.MAX_VALUE;
    }

    public static <T> Codec<ExpirableValue<T>> codec(Codec<T> codec) {
        return RecordCodecBuilder.create((instance) -> {
            return instance.group(codec.fieldOf("value").forGetter((expirableValue) -> {
                return expirableValue.value;
            }), Codec.LONG.optionalFieldOf("ttl").forGetter((expirableValue) -> {
                return expirableValue.canExpire() ? Optional.of(expirableValue.timeToLive) : Optional.empty();
            })).apply(instance, (BiFunction)((object, optional) -> {
                return new ExpirableValue(object, (Long)optional.orElse(Long.MAX_VALUE));
            }));
        });
    }
}

