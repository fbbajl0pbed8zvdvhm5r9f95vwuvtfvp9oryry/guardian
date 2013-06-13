package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.SilverfishModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.monster.SilverfishEntity;

@Environment(EnvType.CLIENT)
public class SilverfishRenderer extends MobRenderer {
    private static final Identifier SILVERFISH_LOCATION = new Identifier("textures/entity/silverfish.png");

    public SilverfishRenderer() {
        super(new SilverfishModel(), 0.3F);
    }

    protected float getDeathYaw(SilverfishEntity var1) {
        return 180.0F;
    }

    public void render(SilverfishEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(SilverfishEntity var1) {
        return SILVERFISH_LOCATION;
    }

    protected int bindTexture(SilverfishEntity var1, int var2, float var3) {
        return -1;
    }
}

