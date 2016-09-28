package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.layer.EntityRenderLayer;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.model.entity.VindicatorModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.mob.monster.illager.VindicatorEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class VindicatorRenderer extends MobRenderer<MonsterEntity> {
    private static final Identifier VINDICATOR_LOCATION = new Identifier("textures/entity/illager/vindicator.png");

    public VindicatorRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new VindicatorModel(0.0F), 0.5F);
        this.addLayer(new VindicatorRenderer.C_54920422(this));
    }

    public void render(MonsterEntity monsterEntity, double d, double e, double f, float g, float h) {
        super.render(monsterEntity, d, e, f, g, h);
    }

    protected Identifier getTextureLocation(MonsterEntity monsterEntity) {
        return VINDICATOR_LOCATION;
    }

    protected void applyScale(MonsterEntity monsterEntity, float f) {
        float g = 0.9375F;
        GlStateManager.scalef(0.9375F, 0.9375F, 0.9375F);
    }

    @Environment(EnvType.CLIENT)
    static class C_54920422 implements EntityRenderLayer<VindicatorEntity> {
        private final VindicatorRenderer f_80418748;
        private final ItemStack f_53736576 = new ItemStack(Items.IRON_AXE);

        public C_54920422(VindicatorRenderer vindicatorRenderer) {
            this.f_80418748 = vindicatorRenderer;
        }

        public void render(VindicatorEntity vindicatorEntity, float f, float g, float h, float i, float j, float k, float l) {
            if (vindicatorEntity.isAggressive()) {
                GlStateManager.pushMatrix();
                ((VindicatorModel)this.f_80418748.getModel()).rightArm.transform(0.0625F);
                GlStateManager.rotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
                boolean bl = false;
                GlStateManager.translatef(0.0625F, 0.125F, -0.625F);
                Minecraft.getInstance()
                    .getItemInHandRenderer()
                    .render(vindicatorEntity, this.f_53736576, ModelTransformations.Type.THIRD_PERSON_RIGHT_HAND, false);
                GlStateManager.popMatrix();
            }
        }

        @Override
        public boolean colorsWhenDamaged() {
            return true;
        }
    }
}

