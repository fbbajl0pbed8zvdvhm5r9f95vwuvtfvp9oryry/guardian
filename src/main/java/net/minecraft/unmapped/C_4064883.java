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

public class C_4064883<S> implements C_3804018 {
    protected final ResourceManager f_3440691;
    protected final CompletableFuture<C_8987975> f_3538713 = new CompletableFuture<>();
    protected final CompletableFuture<List<S>> f_8870687;
    private final Set<ResourceReloadListener> f_5577933;
    private final int f_9218917;
    private int f_4503865;
    private int f_1543941;
    private final AtomicInteger f_7285734 = new AtomicInteger();
    private final AtomicInteger f_5778529 = new AtomicInteger();

    public static C_4064883<Void> m_2578623(
        ResourceManager resourceManager,
        List<ResourceReloadListener> list,
        Executor executor,
        Executor executor2,
        CompletableFuture<C_8987975> completableFuture
    ) {
        return new C_4064883<>(
            executor,
            executor2,
            resourceManager,
            list,
            (c_4125937, resourceManagerx, resourceReloadListener, executor2x, executor3) -> resourceReloadListener.m_2814469(
                c_4125937, resourceManagerx, C_0361706.f_8701212, C_0361706.f_8701212, executor, executor3
            ),
            completableFuture
        );
    }

    protected C_4064883(
        Executor executor,
        final Executor executor2,
        ResourceManager resourceManager,
        List<ResourceReloadListener> list,
        C_4064883.C_8485919<S> c_8485919,
        CompletableFuture<C_8987975> completableFuture
    ) {
        this.f_3440691 = resourceManager;
        this.f_9218917 = list.size();
        this.f_7285734.incrementAndGet();
        completableFuture.thenRun(this.f_5778529::incrementAndGet);
        List<CompletableFuture<S>> list2 = new ArrayList<>();
        CompletableFuture<?> completableFuture2 = completableFuture;
        this.f_5577933 = Sets.newHashSet(list);

        for (final ResourceReloadListener resourceReloadListener : list) {
            final CompletableFuture<?> completableFuture3 = completableFuture2;
            CompletableFuture<S> completableFuture4 = c_8485919.create(new ResourceReloadListener.C_4125937() {
                @Override
                public <T> CompletableFuture<T> m_1060725(T object) {
                    executor2.execute(() -> {
                        C_4064883.this.f_5577933.remove(resourceReloadListener);
                        if (C_4064883.this.f_5577933.isEmpty()) {
                            C_4064883.this.f_3538713.complete(C_8987975.f_8720562);
                        }
                    });
                    return C_4064883.this.f_3538713.thenCombine((CompletionStage<? extends T>)completableFuture3, (c_8987975, object2) -> object);
                }
            }, resourceManager, resourceReloadListener, runnable -> {
                this.f_7285734.incrementAndGet();
                executor.execute(() -> {
                    runnable.run();
                    this.f_5778529.incrementAndGet();
                });
            }, runnable -> {
                this.f_4503865++;
                executor2.execute(() -> {
                    runnable.run();
                    this.f_1543941++;
                });
            });
            list2.add(completableFuture4);
            completableFuture2 = completableFuture4;
        }

        this.f_8870687 = Utils.m_7512452(list2);
    }

    @Override
    public CompletableFuture<C_8987975> m_6559868() {
        return this.f_8870687.thenApply(list -> C_8987975.f_8720562);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float m_5506368() {
        int i = this.f_9218917 - this.f_5577933.size();
        float f = this.f_5778529.get() * 2 + this.f_1543941 * 2 + i * 1;
        float g = this.f_7285734.get() * 2 + this.f_4503865 * 2 + this.f_9218917 * 1;
        return f / g;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean m_9404959() {
        return this.f_3538713.isDone();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean m_8959263() {
        return this.f_8870687.isDone();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void m_7024814() {
        if (this.f_8870687.isCompletedExceptionally()) {
            this.f_8870687.join();
        }
    }

    public interface C_8485919<S> {
        CompletableFuture<S> create(
            ResourceReloadListener.C_4125937 c_4125937,
            ResourceManager resourceManager,
            ResourceReloadListener resourceReloadListener,
            Executor executor,
            Executor executor2
        );
    }
}

