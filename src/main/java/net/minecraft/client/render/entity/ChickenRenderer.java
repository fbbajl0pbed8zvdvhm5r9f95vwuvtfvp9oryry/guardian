package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.ChickenModel;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ChickenRenderer extends MobRenderer<ChickenEntity> {
    private static final Identifier CHICKEN_LOCATION = new Identifier("textures/entity/chicken.png");

    public ChickenRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new ChickenModel(), 0.3F);
    }

    protected Identifier getTextureLocation(ChickenEntity chickenEntity) {
        return CHICKEN_LOCATION;
    }

    protected float getBob(ChickenEntity chickenEntity, float f) {
        float g = chickenEntity.lastFlapProgress + (chickenEntity.flapProgress - chickenEntity.lastFlapProgress) * f;
        float h = chickenEntity.lastFlapSpeed + (chickenEntity.flapSpeed - chickenEntity.lastFlapSpeed) * f;
        return (MathHelper.sin(g) + 1.0F) * h;
    }
}

