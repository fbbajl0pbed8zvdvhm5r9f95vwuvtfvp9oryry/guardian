package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public abstract class C_3465323 extends C_9680243 {
    protected TextureAtlasSprite f_6871557;

    protected C_3465323(World world, double d, double e, double f) {
        super(world, d, e, f);
    }

    protected C_3465323(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, g, h, i);
    }

    protected void m_7161721(TextureAtlasSprite textureAtlasSprite) {
        this.f_6871557 = textureAtlasSprite;
    }

    @Override
    protected float m_0783457() {
        return this.f_6871557.getUMin();
    }

    @Override
    protected float m_9318665() {
        return this.f_6871557.getUMax();
    }

    @Override
    protected float m_9900573() {
        return this.f_6871557.getVMin();
    }

    @Override
    protected float m_8079442() {
        return this.f_6871557.getVMax();
    }

    public void m_2412347(C_9875924 c_9875924) {
        this.m_7161721(c_9875924.m_1473339(this.random));
    }

    public void m_2443314(C_9875924 c_9875924) {
        this.m_7161721(c_9875924.m_1741368(this.age, this.lifetime));
    }
}

