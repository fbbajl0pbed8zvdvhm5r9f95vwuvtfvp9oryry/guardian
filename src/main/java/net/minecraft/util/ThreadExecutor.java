package net.minecraft.util;

import com.google.common.util.concurrent.ListenableFuture;

public interface ThreadExecutor {
    ListenableFuture submit(Runnable task);

    boolean isOnThread();
}

