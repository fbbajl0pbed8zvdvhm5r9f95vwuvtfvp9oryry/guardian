package net.minecraft.client.render.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class FlippedSprite implements Sprite {
    private final Sprite delegate;
    private final boolean flipHorizontal;
    private final boolean flipVertical;

    public FlippedSprite(Sprite var1, boolean var2, boolean var3) {
        this.delegate = var1;
        this.flipHorizontal = var2;
        this.flipVertical = var3;
    }

    @Override
    public int getX() {
        return this.delegate.getX();
    }

    @Override
    public int getY() {
        return this.delegate.getY();
    }

    @Override
    public float getUMin() {
        return this.flipHorizontal ? this.delegate.getUMax() : this.delegate.getUMin();
    }

    @Override
    public float getUMax() {
        return this.flipHorizontal ? this.delegate.getUMin() : this.delegate.getUMax();
    }

    @Override
    public float getU(double var1) {
        float var3 = this.getUMax() - this.getUMin();
        return this.getUMin() + var3 * ((float)var1 / 16.0F);
    }

    @Override
    public float getVMin() {
        return this.flipVertical ? this.delegate.getVMin() : this.delegate.getVMin();
    }

    @Override
    public float getVMax() {
        return this.flipVertical ? this.delegate.getVMin() : this.delegate.getVMax();
    }

    @Override
    public float getV(double var1) {
        float var3 = this.getVMax() - this.getVMin();
        return this.getVMin() + var3 * ((float)var1 / 16.0F);
    }

    @Override
    public String getName() {
        return this.delegate.getName();
    }

    @Override
    public int getWidth() {
        return this.delegate.getWidth();
    }

    @Override
    public int getHeight() {
        return this.delegate.getHeight();
    }
}

