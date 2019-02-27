package net.minecraft.unmapped;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.SimpleTexture;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.util.Utils;

@Environment(EnvType.CLIENT)
public class C_13267755 extends SimpleTexture {
    private CompletableFuture<SimpleTexture.C_87673425> f_06530732;

    public C_13267755(ResourceManager resourceManager, Identifier identifier, Executor executor) {
        super(identifier);
        this.f_06530732 = CompletableFuture.supplyAsync(() -> SimpleTexture.C_87673425.m_24911074(resourceManager, identifier), executor);
    }

    @Override
    protected SimpleTexture.C_87673425 m_84315009(ResourceManager resourceManager) {
        if (this.f_06530732 != null) {
            SimpleTexture.C_87673425 c_87673425 = this.f_06530732.join();
            this.f_06530732 = null;
            return c_87673425;
        } else {
            return SimpleTexture.C_87673425.m_24911074(resourceManager, this.location);
        }
    }

    public CompletableFuture<Void> m_37215474() {
        return this.f_06530732 == null ? CompletableFuture.completedFuture(null) : this.f_06530732.thenApply(c_87673425 -> null);
    }

    @Override
    public void m_88148470(TextureManager textureManager, ResourceManager resourceManager, Identifier identifier, Executor executor) {
        this.f_06530732 = CompletableFuture.supplyAsync(() -> SimpleTexture.C_87673425.m_24911074(resourceManager, this.location), Utils.m_82786589());
        this.f_06530732.thenRunAsync(() -> textureManager.register(this.location, this), executor);
    }
}

