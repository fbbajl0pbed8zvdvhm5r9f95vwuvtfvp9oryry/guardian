package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ChickenRenderer extends MobRenderer {
    private static final Identifier CHICKEN_LOCATION = new Identifier("textures/entity/chicken.png");

    public ChickenRenderer(Model var1, float var2) {
        super(var1, var2);
    }

    public void render(ChickenEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(ChickenEntity var1) {
        return CHICKEN_LOCATION;
    }

    protected float getBob(ChickenEntity var1, float var2) {
        float var3 = var1.lastFlapProgress + (var1.flapProgress - var1.lastFlapProgress) * var2;
        float var4 = var1.lastFlapSpeed + (var1.flapSpeed - var1.lastFlapSpeed) * var2;
        return (MathHelper.sin(var3) + 1.0F) * var4;
    }
}

