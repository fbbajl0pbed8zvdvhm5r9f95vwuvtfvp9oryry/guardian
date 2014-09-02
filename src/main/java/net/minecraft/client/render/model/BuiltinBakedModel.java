package net.minecraft.client.render.model;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4801;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BuiltinBakedModel implements BakedModel {
    private class_4801 field_11295;

    public BuiltinBakedModel(class_4801 var1) {
        this.field_11295 = var1;
    }

    @Override
    public List getByDirection(Direction var1) {
        return null;
    }

    @Override
    public List getQuads() {
        return null;
    }

    @Override
    public boolean useAmbientOcclusion() {
        return false;
    }

    @Override
    public boolean hasDepth() {
        return true;
    }

    @Override
    public boolean isBuiltin() {
        return true;
    }

    @Override
    public Sprite getParticleSprite() {
        return null;
    }

    @Override
    public class_4801 method_10377() {
        return this.field_11295;
    }
}

