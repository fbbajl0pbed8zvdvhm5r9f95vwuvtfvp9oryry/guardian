package net.minecraft.util;

import com.google.common.util.concurrent.ListenableFuture;

public interface BlockableEventLoop {
    ListenableFuture executeTask(Runnable runnable);

    boolean isOnSameThread();
}

