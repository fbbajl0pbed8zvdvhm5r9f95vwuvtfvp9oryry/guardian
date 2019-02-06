package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public abstract class C_36462708 extends C_49686641 {
    protected TextureAtlasSprite f_08967018;

    protected C_36462708(World world, double d, double e, double f) {
        super(world, d, e, f);
    }

    protected C_36462708(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, g, h, i);
    }

    protected void m_60095883(TextureAtlasSprite textureAtlasSprite) {
        this.f_08967018 = textureAtlasSprite;
    }

    @Override
    protected float m_88347102() {
        return this.f_08967018.getUMin();
    }

    @Override
    protected float m_09923853() {
        return this.f_08967018.getUMax();
    }

    @Override
    protected float m_08353743() {
        return this.f_08967018.getVMin();
    }

    @Override
    protected float m_87273612() {
        return this.f_08967018.getVMax();
    }

    public void m_63049113(C_89347655 c_89347655) {
        this.m_60095883(c_89347655.m_62884343(this.random));
    }

    public void m_74392424(C_89347655 c_89347655) {
        this.m_60095883(c_89347655.m_26337173(this.age, this.lifetime));
    }
}

