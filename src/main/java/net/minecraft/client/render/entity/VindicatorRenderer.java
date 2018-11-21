package net.minecraft.client.render.entity;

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
        super(entityRenderDispatcher);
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

    protected Identifier getTextureLocation(MonsterEntity monsterEntity) {
        return VINDICATOR_LOCATION;
    }
}

