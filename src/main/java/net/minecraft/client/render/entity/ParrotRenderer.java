package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.ParrotModel;
import net.minecraft.entity.living.mob.passive.animal.tameable.ParrotEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ParrotRenderer extends MobRenderer<ParrotEntity> {
    public static final Identifier[] PARROT_LOCATIONS = new Identifier[]{
        new Identifier("textures/entity/parrot/parrot_red_blue.png"),
        new Identifier("textures/entity/parrot/parrot_blue.png"),
        new Identifier("textures/entity/parrot/parrot_green.png"),
        new Identifier("textures/entity/parrot/parrot_yellow_blue.png"),
        new Identifier("textures/entity/parrot/parrot_grey.png")
    };

    public ParrotRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new ParrotModel(), 0.3F);
    }

    protected Identifier getTextureLocation(ParrotEntity parrotEntity) {
        return parrotEntity.isPartyParrot() ? PARROT_LOCATIONS[parrotEntity.ticks / 9 % PARROT_LOCATIONS.length] : PARROT_LOCATIONS[parrotEntity.getVariant()];
    }

    public float getBob(ParrotEntity parrotEntity, float f) {
        return this.getBobReal(parrotEntity, f);
    }

    private float getBobReal(ParrotEntity parrotEntity, float f) {
        float g = parrotEntity.lastFlapProgress + (parrotEntity.flapProgress - parrotEntity.lastFlapProgress) * f;
        float h = parrotEntity.lastFlapSpeed + (parrotEntity.flapSpeed - parrotEntity.lastFlapSpeed) * f;
        return (MathHelper.sin(g) + 1.0F) * h;
    }
}

