package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;

@Environment(EnvType.CLIENT)
public abstract class C_66318806 extends C_90464606<TextureAtlas.C_59162852> implements AutoCloseable {
    private final TextureAtlas f_78727938;

    public C_66318806(TextureManager textureManager, Identifier identifier, String string) {
        this.f_78727938 = new TextureAtlas(string);
        textureManager.register(identifier, this.f_78727938);
    }

    protected abstract Iterable<Identifier> m_71220021();

    protected TextureAtlasSprite m_12551835(Identifier identifier) {
        return this.f_78727938.getSprite(identifier);
    }

    protected TextureAtlas.C_59162852 m_74108857(ResourceManager resourceManager, C_74621486 c_74621486) {
        c_74621486.start();
        c_74621486.push("stitching");
        TextureAtlas.C_59162852 c_59162852 = this.f_78727938.m_29655603(resourceManager, this.m_71220021(), c_74621486);
        c_74621486.pop();
        c_74621486.stop();
        return c_59162852;
    }

    protected void m_30962579(TextureAtlas.C_59162852 c_59162852, ResourceManager resourceManager, C_74621486 c_74621486) {
        c_74621486.start();
        c_74621486.push("upload");
        this.f_78727938.m_70235832(c_59162852);
        c_74621486.pop();
        c_74621486.stop();
    }

    @Override
    public void close() {
        this.f_78727938.clear();
    }
}

