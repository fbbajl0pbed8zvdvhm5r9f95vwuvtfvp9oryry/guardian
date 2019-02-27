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
public class C_2001027 extends SimpleTexture {
    private CompletableFuture<SimpleTexture.C_9355505> f_2465824;

    public C_2001027(ResourceManager resourceManager, Identifier identifier, Executor executor) {
        super(identifier);
        this.f_2465824 = CompletableFuture.supplyAsync(() -> SimpleTexture.C_9355505.m_2931065(resourceManager, identifier), executor);
    }

    @Override
    protected SimpleTexture.C_9355505 m_8770517(ResourceManager resourceManager) {
        if (this.f_2465824 != null) {
            SimpleTexture.C_9355505 c_9355505 = this.f_2465824.join();
            this.f_2465824 = null;
            return c_9355505;
        } else {
            return SimpleTexture.C_9355505.m_2931065(resourceManager, this.location);
        }
    }

    public CompletableFuture<Void> m_9548119() {
        return this.f_2465824 == null ? CompletableFuture.completedFuture(null) : this.f_2465824.thenApply(c_9355505 -> null);
    }

    @Override
    public void m_9242679(TextureManager textureManager, ResourceManager resourceManager, Identifier identifier, Executor executor) {
        this.f_2465824 = CompletableFuture.supplyAsync(() -> SimpleTexture.C_9355505.m_2931065(resourceManager, this.location), Utils.m_5883471());
        this.f_2465824.thenRunAsync(() -> textureManager.register(this.location, this), executor);
    }
}

