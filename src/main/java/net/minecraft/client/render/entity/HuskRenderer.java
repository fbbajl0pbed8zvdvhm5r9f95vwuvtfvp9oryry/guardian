package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_15214485;

@Environment(EnvType.CLIENT)
public class HuskRenderer extends C_15214485 {
    private static final Identifier HUSK_LOCATION = new Identifier("textures/entity/zombie/husk.png");

    public HuskRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    protected void applyScale(ZombieEntity zombieEntity, float f) {
        float g = 1.0625F;
        GlStateManager.scale(1.0625F, 1.0625F, 1.0625F);
        super.applyScale(zombieEntity, f);
    }

    @Override
    protected Identifier getTextureLocation(ZombieEntity zombieEntity) {
        return HUSK_LOCATION;
    }
}

