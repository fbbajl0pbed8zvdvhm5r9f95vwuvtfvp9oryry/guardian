package net.minecraft.world.debug;

import javax.annotation.Nullable;
import net.minecraft.server.world.ServerWorld;

public interface DebugTrackable {
    void registerTracking(ServerWorld world, DebugTrackable.Tracker tracker);

    interface DebugDataSupplier<T> {
        @Nullable
        T get();
    }

    interface Tracker {
        <T> void track(DebugSubscriptionType<T> type, DebugTrackable.DebugDataSupplier<T> dataSupplier);
    }
}

