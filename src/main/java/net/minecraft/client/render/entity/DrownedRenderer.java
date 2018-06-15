package net.minecraft.client.render.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ArmorLayer;
import net.minecraft.client.render.entity.layer.DrownedOuterLayer;
import net.minecraft.client.render.model.entity.DrownedModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class DrownedRenderer extends ZombieRenderer {
    private static final Identifier TEXTURE_LOCATION = new Identifier("textures/entity/zombie/drowned.png");
    private float bodyAngle;

    public DrownedRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new DrownedModel(0.0F, 0.0F, 64, 64));
        this.addLayer(new DrownedOuterLayer(this));
    }

    @Override
    protected ArmorLayer createArmorLayer() {
        return new ArmorLayer(this) {
            @Override
            protected void hideAll() {
                this.innerModel = new DrownedModel(0.5F, true);
                this.outerModel = new DrownedModel(1.0F, true);
            }
        };
    }

    @Nullable
    @Override
    protected Identifier getTextureLocation(ZombieEntity zombieEntity) {
        return TEXTURE_LOCATION;
    }

    @Override
    protected void applyRotation(ZombieEntity zombieEntity, float f, float g, float h) {
        float i = zombieEntity.getSwimAmount(h);
        super.applyRotation(zombieEntity, f, g, h);
        if (i > 0.0F) {
            float j = this.lerp(zombieEntity.pitch, -10.0F - zombieEntity.pitch, i);
            if (!zombieEntity.isSwimming()) {
                j = this.getRotatedAngle(this.bodyAngle, 0.0F, 1.0F - i);
            }

            GlStateManager.rotatef(j, 1.0F, 0.0F, 0.0F);
            if (zombieEntity.isSwimming()) {
                this.bodyAngle = j;
            }
        }
    }

    private float lerp(float f, float g, float h) {
        return f + (g - f) * h;
    }
}

