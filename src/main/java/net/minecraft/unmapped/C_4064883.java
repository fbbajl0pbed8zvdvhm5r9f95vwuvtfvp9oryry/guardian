package net.minecraft.unmapped;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;

public class C_4064883 implements C_3804018 {
    protected final ResourceManager f_3440691;
    protected final CompletableFuture<?>[] f_2907334;
    private final CompletableFuture<Void> f_1720397;
    protected final List<ResourceReloadListener<?>> f_2918194;
    protected C_5231057 f_1967329 = C_5231057.f_8010411;
    protected boolean f_1130351 = false;
    private int f_7306016;
    private boolean f_7874197;

    public C_4064883(ResourceManager resourceManager, List<ResourceReloadListener<?>> list, CompletableFuture<Void> completableFuture) {
        this.f_3440691 = resourceManager;
        this.f_2918194 = list;
        this.f_2907334 = new CompletableFuture[list.size()];
        this.f_1720397 = completableFuture;
    }

    protected void m_5342211() {
        for (int i = 0; i < this.f_2918194.size(); i++) {
            this.f_2907334[i] = this.f_2918194.get(i).m_4229852(this.f_3440691, C_0361706.f_8701212);
        }
    }

    @Override
    public void m_5455753() {
        while (this.m_6591174() != C_5231057.f_2117923) {
            Thread.yield();
        }
    }

    @Override
    public C_5231057 m_6591174() {
        if (!this.f_7874197 && this.f_1720397 != null) {
            if (this.f_1720397.isDone()) {
                this.f_7874197 = true;
            }

            this.f_1967329 = C_5231057.f_8010411;
            return this.f_1967329;
        } else {
            if (!this.f_1130351) {
                this.f_1130351 = true;
                this.m_5342211();
            }

            if (this.m_4674965()) {
                return this.f_1967329;
            } else if (this.f_7306016 < this.f_2918194.size()) {
                ResourceReloadListener<?> resourceReloadListener = this.f_2918194.get(this.f_7306016);
                this.m_8694097(resourceReloadListener, this.f_2907334[this.f_7306016], this.f_7306016);
                this.f_1967329 = C_5231057.f_7634799;
                this.f_7306016++;
                return this.f_1967329;
            } else {
                this.m_2565107();
                this.f_1967329 = C_5231057.f_2117923;
                return this.f_1967329;
            }
        }
    }

    protected void m_2565107() {
    }

    protected boolean m_4674965() {
        for (CompletableFuture<?> completableFuture : this.f_2907334) {
            if (!completableFuture.isDone()) {
                this.f_1967329 = C_5231057.f_8010411;
                return true;
            }
        }

        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int m_8048295() {
        int i = this.f_1720397 == null ? 0 : 2;
        return i + this.f_2918194.size() * 2 + this.f_2918194.size();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int m_5506368() {
        int i = this.f_7306016;
        if (this.f_1720397 != null && this.f_7874197) {
            i += 2;
        }

        for (int j = 0; j < this.f_2907334.length; j++) {
            if (this.f_2907334[j] != null && this.f_2907334[j].isDone()) {
                i += 2;
            }
        }

        return i;
    }

    protected void m_8694097(ResourceReloadListener<?> resourceReloadListener, CompletableFuture<?> completableFuture, int i) {
        ((ResourceReloadListener<Object>)resourceReloadListener).m_1532676(this.f_3440691, completableFuture.join(), C_0361706.f_8701212);
    }
}

