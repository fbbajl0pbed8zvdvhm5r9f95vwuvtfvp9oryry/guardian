package net.minecraft.client.render.model;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4801;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BasicBakedModel implements BakedModel {
    protected final List quads;
    protected final List directionalQuads;
    protected final boolean ambientOcclusion;
    protected final boolean depth;
    /**
     * The particle sprite
     */
    protected final Sprite sprite;
    protected final class_4801 field_11330;

    public BasicBakedModel(List var1, List var2, boolean var3, boolean var4, Sprite var5, class_4801 var6) {
        this.quads = var1;
        this.directionalQuads = var2;
        this.ambientOcclusion = var3;
        this.depth = var4;
        this.sprite = var5;
        this.field_11330 = var6;
    }

    @Override
    public List getByDirection(Direction var1) {
        return (List)this.directionalQuads.get(var1.ordinal());
    }

    @Override
    public List getQuads() {
        return this.quads;
    }

    @Override
    public boolean useAmbientOcclusion() {
        return this.ambientOcclusion;
    }

    @Override
    public boolean hasDepth() {
        return this.depth;
    }

    @Override
    public boolean isBuiltin() {
        return false;
    }

    @Override
    public Sprite getParticleSprite() {
        return this.sprite;
    }

    @Override
    public class_4801 method_10377() {
        return this.field_11330;
    }
}

