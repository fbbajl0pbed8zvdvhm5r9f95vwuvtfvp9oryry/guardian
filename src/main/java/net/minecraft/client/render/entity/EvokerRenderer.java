package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.model.entity.IllagerModel;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.mob.monster.illager.IllagerSpellcaster;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_39814277;

@Environment(EnvType.CLIENT)
public class EvokerRenderer extends C_39814277 {
    private static final Identifier EVOKER_LOCATION = new Identifier("textures/entity/illager/evoker.png");

    public EvokerRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new IllagerModel(0.0F, 0.0F, 64, 64), 0.5F);
        this.addLayer(new ItemInHandLayer(this) {
            @Override
            public void render(LivingEntity livingEntity, float f, float g, float h, float i, float j, float k, float l) {
                if (((IllagerSpellcaster)livingEntity).isCastingSpell()) {
                    super.render(livingEntity, f, g, h, i, j, k, l);
                }
            }

            @Override
            protected void translateArm(Arm arm) {
                ((IllagerModel)this.parent.getModel()).getArmModel(arm).transform(0.0625F);
            }
        });
    }

    protected Identifier getTextureLocation(MonsterEntity monsterEntity) {
        return EVOKER_LOCATION;
    }

    protected void applyScale(MonsterEntity monsterEntity, float f) {
        float g = 0.9375F;
        GlStateManager.scale(0.9375F, 0.9375F, 0.9375F);
    }
}

