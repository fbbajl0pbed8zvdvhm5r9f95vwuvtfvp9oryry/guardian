package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.DrownedOuterLayer;
import net.minecraft.client.render.model.entity.DrownedModel;
import net.minecraft.entity.living.mob.monster.DrownedEntity;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class DrownedRenderer extends ZombieRenderer<DrownedEntity, DrownedModel<DrownedEntity>> {
    private static final Identifier TEXTURE_LOCATION = new Identifier("textures/entity/zombie/drowned.png");

    public DrownedRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new DrownedModel<>(0.0F, 0.0F, 64, 64), new DrownedModel<>(0.5F, true), new DrownedModel<>(1.0F, true));
        this.addLayer(new DrownedOuterLayer<>(this));
    }

    @Nullable
    @Override
    protected Identifier getTextureLocation(ZombieEntity zombieEntity) {
        return TEXTURE_LOCATION;
    }

    protected void applyRotation(DrownedEntity drownedEntity, float f, float g, float h) {
        float i = drownedEntity.getSwimAmount(h);
        super.applyRotation(drownedEntity, f, g, h);
        if (i > 0.0F) {
            GlStateManager.rotate(MathHelper.m_59757993(i, drownedEntity.pitch, -10.0F - drownedEntity.pitch), 1.0F, 0.0F, 0.0F);
        }
    }
}

