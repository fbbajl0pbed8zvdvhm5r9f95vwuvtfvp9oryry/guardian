package net.minecraft.client.world;

import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DataCache<C extends DataCache.CacheContext<C>, D> {
    private final Function<C, D> dataFunction;
    @Nullable
    private C context;
    @Nullable
    private D data;

    public DataCache(Function<C, D> dataFunction) {
        this.dataFunction = dataFunction;
    }

    public D compute(C context) {
        if (context == this.context && this.data != null) {
            return this.data;
        }

        D object = this.dataFunction.apply(context);
        this.data = object;
        this.context = context;
        context.registerForCleaning(this);
        return object;
    }

    public void clean() {
        this.data = null;
        this.context = null;
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface CacheContext<C extends DataCache.CacheContext<C>> {
        void registerForCleaning(DataCache<C, ?> dataCache);
    }
}

