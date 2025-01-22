package net.minecraft.client.multiplayer;

import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class CacheSlot<C extends CacheSlot.Cleaner<C>, D> {
    private final Function<C, D> operation;
    @Nullable
    private C context;
    @Nullable
    private D value;

    public CacheSlot(Function<C, D> function) {
        this.operation = function;
    }

    public D compute(C cleaner) {
        if (cleaner == this.context && this.value != null) {
            return this.value;
        }

        D object = this.operation.apply(cleaner);
        this.value = object;
        this.context = cleaner;
        cleaner.registerForCleaning(this);
        return object;
    }

    public void clear() {
        this.value = null;
        this.context = null;
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface Cleaner<C extends CacheSlot.Cleaner<C>> {
        void registerForCleaning(CacheSlot<C, ?> cacheSlot);
    }
}

