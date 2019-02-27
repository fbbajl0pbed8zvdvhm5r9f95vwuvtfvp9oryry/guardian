package net.minecraft.unmapped;

import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.util.Utils;

public class C_77204483<S> implements C_17695012 {
    protected final ResourceManager f_19112275;
    protected final CompletableFuture<C_75765617> f_44139102 = new CompletableFuture<>();
    protected final CompletableFuture<List<S>> f_09468671;
    private final Set<ResourceReloadListener> f_05853916;
    private final int f_63727840;
    private int f_93395906;
    private int f_67752813;
    private final AtomicInteger f_92271983 = new AtomicInteger();
    private final AtomicInteger f_05231862 = new AtomicInteger();

    public static C_77204483<Void> m_37427665(
        ResourceManager resourceManager,
        List<ResourceReloadListener> list,
        Executor executor,
        Executor executor2,
        CompletableFuture<C_75765617> completableFuture
    ) {
        return new C_77204483<>(
            executor,
            executor2,
            resourceManager,
            list,
            (c_61012229, resourceManagerx, resourceReloadListener, executor2x, executor3) -> resourceReloadListener.m_24588393(
                c_61012229, resourceManagerx, C_45729948.f_29046737, C_45729948.f_29046737, executor, executor3
            ),
            completableFuture
        );
    }

    protected C_77204483(
        Executor executor,
        final Executor executor2,
        ResourceManager resourceManager,
        List<ResourceReloadListener> list,
        C_77204483.C_12410409<S> c_12410409,
        CompletableFuture<C_75765617> completableFuture
    ) {
        this.f_19112275 = resourceManager;
        this.f_63727840 = list.size();
        this.f_92271983.incrementAndGet();
        completableFuture.thenRun(this.f_05231862::incrementAndGet);
        List<CompletableFuture<S>> list2 = new ArrayList<>();
        CompletableFuture<?> completableFuture2 = completableFuture;
        this.f_05853916 = Sets.newHashSet(list);

        for (final ResourceReloadListener resourceReloadListener : list) {
            final CompletableFuture<?> completableFuture3 = completableFuture2;
            CompletableFuture<S> completableFuture4 = c_12410409.m_15782421(new ResourceReloadListener.C_61012229() {
                @Override
                public <T> CompletableFuture<T> m_66684198(T object) {
                    executor2.execute(() -> {
                        C_77204483.this.f_05853916.remove(resourceReloadListener);
                        if (C_77204483.this.f_05853916.isEmpty()) {
                            C_77204483.this.f_44139102.complete(C_75765617.INSTANCE);
                        }
                    });
                    return C_77204483.this.f_44139102.thenCombine((CompletionStage<? extends T>)completableFuture3, (c_75765617, object2) -> object);
                }
            }, resourceManager, resourceReloadListener, runnable -> {
                this.f_92271983.incrementAndGet();
                executor.execute(() -> {
                    runnable.run();
                    this.f_05231862.incrementAndGet();
                });
            }, runnable -> {
                this.f_93395906++;
                executor2.execute(() -> {
                    runnable.run();
                    this.f_67752813++;
                });
            });
            list2.add(completableFuture4);
            completableFuture2 = completableFuture4;
        }

        this.f_09468671 = Utils.m_53647348(list2);
    }

    @Override
    public CompletableFuture<C_75765617> m_58614058() {
        return this.f_09468671.thenApply(list -> C_75765617.INSTANCE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float m_98266169() {
        int i = this.f_63727840 - this.f_05853916.size();
        float f = this.f_05231862.get() * 2 + this.f_67752813 * 2 + i * 1;
        float g = this.f_92271983.get() * 2 + this.f_93395906 * 2 + this.f_63727840 * 1;
        return f / g;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean m_16882347() {
        return this.f_44139102.isDone();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean m_77649850() {
        return this.f_09468671.isDone();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void m_29451477() {
        if (this.f_09468671.isCompletedExceptionally()) {
            this.f_09468671.join();
        }
    }

    public interface C_12410409<S> {
        CompletableFuture<S> m_15782421(
            ResourceReloadListener.C_61012229 c_61012229,
            ResourceManager resourceManager,
            ResourceReloadListener resourceReloadListener,
            Executor executor,
            Executor executor2
        );
    }
}

