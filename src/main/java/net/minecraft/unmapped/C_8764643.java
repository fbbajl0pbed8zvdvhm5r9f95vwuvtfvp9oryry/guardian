package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;

@Environment(EnvType.CLIENT)
public abstract class C_8764643 extends C_0318732<TextureAtlas.C_5897828> implements AutoCloseable {
    private final TextureAtlas f_1021892;

    public C_8764643(TextureManager textureManager, Identifier identifier, String string) {
        this.f_1021892 = new TextureAtlas(string);
        textureManager.register(identifier, this.f_1021892);
    }

    protected abstract Iterable<Identifier> m_3011828();

    protected TextureAtlasSprite m_1380731(Identifier identifier) {
        return this.f_1021892.getSprite(identifier);
    }

    protected TextureAtlas.C_5897828 m_5568442(ResourceManager resourceManager, C_5142493 c_5142493) {
        c_5142493.start();
        c_5142493.push("stitching");
        TextureAtlas.C_5897828 c_5897828 = this.f_1021892.m_7090936(resourceManager, this.m_3011828(), c_5142493);
        c_5142493.pop();
        c_5142493.stop();
        return c_5897828;
    }

    protected void m_0692734(TextureAtlas.C_5897828 c_5897828, ResourceManager resourceManager, C_5142493 c_5142493) {
        c_5142493.start();
        c_5142493.push("upload");
        this.f_1021892.m_3299210(c_5897828);
        c_5142493.pop();
        c_5142493.stop();
    }

    @Override
    public void close() {
        this.f_1021892.clear();
    }
}

