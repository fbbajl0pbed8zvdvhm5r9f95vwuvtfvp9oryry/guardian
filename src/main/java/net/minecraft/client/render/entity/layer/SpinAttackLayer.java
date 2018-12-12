package net.minecraft.client.render.entity.layer;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.model.entity.PlayerModel;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_05340280;

@Environment(EnvType.CLIENT)
public class SpinAttackLayer<T extends LivingEntity> extends EntityRenderLayer<T, PlayerModel<T>> {
    public static final Identifier RIPTIDE_TEXTURE = new Identifier("textures/entity/trident_riptide.png");
    private final SpinAttackLayer.Model model = new SpinAttackLayer.Model();

    public SpinAttackLayer(EntityRenderLayerParent<T, PlayerModel<T>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void render(T livingEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (livingEntity.isDoingSpinAttack()) {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.bindTexture(RIPTIDE_TEXTURE);

            for (int m = 0; m < 3; m++) {
                GlStateManager.pushMatrix();
                GlStateManager.rotate(i * -(45 + m * 5), 0.0F, 1.0F, 0.0F);
                float n = 0.75F * m;
                GlStateManager.scale(n, n, n);
                GlStateManager.translate(0.0F, -0.2F + 0.6F * m, 0.0F);
                this.model.m_10056472(f, g, i, j, k, l);
                GlStateManager.popMatrix();
            }
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    static class Model extends C_05340280 {
        private final ModelPart part;

        public Model() {
            this.f_35376783 = 64;
            this.f_50207596 = 64;
            this.part = new ModelPart(this, 0, 0);
            this.part.addBox(-8.0F, -16.0F, -8.0F, 16, 32, 16);
        }

        public void m_10056472(float f, float g, float h, float i, float j, float k) {
            this.part.render(k);
        }
    }
}

