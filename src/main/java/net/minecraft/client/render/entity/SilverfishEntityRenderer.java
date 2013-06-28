package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.SilverfishEntityModel;
import net.minecraft.entity.mob.SilverfishEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class SilverfishEntityRenderer extends MobEntityRenderer {
    private static final Identifier SILVERFISH_TEX = new Identifier("textures/entity/silverfish.png");

    public SilverfishEntityRenderer() {
        super(new SilverfishEntityModel(), 0.3F);
    }

    protected float method_5771(SilverfishEntity var1) {
        return 180.0F;
    }

    public void render(SilverfishEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(SilverfishEntity var1) {
        return SILVERFISH_TEX;
    }

    protected int method_1592(SilverfishEntity var1, int var2, float var3) {
        return -1;
    }
}

