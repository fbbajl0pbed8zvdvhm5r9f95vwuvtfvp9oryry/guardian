package net.minecraft.util.debug;

import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;

public interface DebugValueSource {
    void registerDebugValues(ServerLevel serverLevel, DebugValueSource.Registration registration);

    interface Registration {
        <T> void register(DebugSubscription<T> debugSubscription, DebugValueSource.ValueGetter<T> valueGetter);
    }

    interface ValueGetter<T> {
        @Nullable
        T get();
    }
}

