package net.minecraft.unmapped;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;

public class C_77204483 implements C_17695012 {
    protected final ResourceManager f_19112275;
    protected final CompletableFuture<?>[] f_54158673;
    private final CompletableFuture<Void> f_18656977;
    protected final List<ResourceReloadListener<?>> f_19845317;
    protected C_34489637 f_54435642 = C_34489637.PREPARING;
    protected boolean f_21337317 = false;
    private int f_08498590;
    private boolean f_42776647;

    public C_77204483(ResourceManager resourceManager, List<ResourceReloadListener<?>> list, CompletableFuture<Void> completableFuture) {
        this.f_19112275 = resourceManager;
        this.f_19845317 = list;
        this.f_54158673 = new CompletableFuture[list.size()];
        this.f_18656977 = completableFuture;
    }

    protected void m_26202771() {
        for (int i = 0; i < this.f_19845317.size(); i++) {
            this.f_54158673[i] = this.f_19845317.get(i).m_24588393(this.f_19112275, C_45729948.f_29046737);
        }
    }

    @Override
    public void m_31076974() {
        while (this.m_26364994() != C_34489637.DONE) {
            Thread.yield();
        }
    }

    @Override
    public C_34489637 m_26364994() {
        if (!this.f_42776647 && this.f_18656977 != null) {
            if (this.f_18656977.isDone()) {
                this.f_42776647 = true;
            }

            this.f_54435642 = C_34489637.PREPARING;
            return this.f_54435642;
        } else {
            if (!this.f_21337317) {
                this.f_21337317 = true;
                this.m_26202771();
            }

            if (this.m_36943135()) {
                return this.f_54435642;
            } else if (this.f_08498590 < this.f_19845317.size()) {
                ResourceReloadListener<?> resourceReloadListener = this.f_19845317.get(this.f_08498590);
                this.m_90364949(resourceReloadListener, this.f_54158673[this.f_08498590], this.f_08498590);
                this.f_54435642 = C_34489637.APPLYING;
                this.f_08498590++;
                return this.f_54435642;
            } else {
                this.m_05085979();
                this.f_54435642 = C_34489637.DONE;
                return this.f_54435642;
            }
        }
    }

    protected void m_05085979() {
    }

    protected boolean m_36943135() {
        for (CompletableFuture<?> completableFuture : this.f_54158673) {
            if (!completableFuture.isDone()) {
                this.f_54435642 = C_34489637.PREPARING;
                return true;
            }
        }

        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int m_41260802() {
        int i = this.f_18656977 == null ? 0 : 2;
        return i + this.f_19845317.size() * 2 + this.f_19845317.size();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int m_98266169() {
        int i = this.f_08498590;
        if (this.f_18656977 != null && this.f_42776647) {
            i += 2;
        }

        for (int j = 0; j < this.f_54158673.length; j++) {
            if (this.f_54158673[j] != null && this.f_54158673[j].isDone()) {
                i += 2;
            }
        }

        return i;
    }

    protected void m_90364949(ResourceReloadListener<?> resourceReloadListener, CompletableFuture<?> completableFuture, int i) {
        ((ResourceReloadListener<Object>)resourceReloadListener).m_40864572(this.f_19112275, completableFuture.join(), C_45729948.f_29046737);
    }
}

