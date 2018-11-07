package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.model.entity.IllagerModel;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.mob.monster.illager.VindicatorEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_39814277;

@Environment(EnvType.CLIENT)
public class VindicatorRenderer extends C_39814277 {
    private static final Identifier VINDICATOR_LOCATION = new Identifier("textures/entity/illager/vindicator.png");

    public VindicatorRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new IllagerModel(0.0F, 0.0F, 64, 64), 0.5F);
        this.addLayer(new ItemInHandLayer(this) {
            @Override
            public void render(LivingEntity livingEntity, float f, float g, float h, float i, float j, float k, float l) {
                if (((VindicatorEntity)livingEntity).isAggressive()) {
                    super.render(livingEntity, f, g, h, i, j, k, l);
                }
            }

            @Override
            protected void translateArm(Arm arm) {
                ((IllagerModel)this.parent.getModel()).getArmModel(arm).transform(0.0625F);
            }
        });
    }

    public void render(MonsterEntity monsterEntity, double d, double e, double f, float g, float h) {
        super.render(monsterEntity, d, e, f, g, h);
    }

    protected Identifier getTextureLocation(MonsterEntity monsterEntity) {
        return VINDICATOR_LOCATION;
    }

    protected void applyScale(MonsterEntity monsterEntity, float f) {
        float g = 0.9375F;
        GlStateManager.scale(0.9375F, 0.9375F, 0.9375F);
    }
}

