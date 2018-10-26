package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerRenderer;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class SpinAttackLayer implements EntityRenderLayer<ClientPlayerEntity> {
    public static final Identifier RIPTIDE_TEXTURE = new Identifier("textures/entity/trident_riptide.png");
    private final PlayerRenderer renderer;
    private final SpinAttackLayer.Model model;

    public SpinAttackLayer(PlayerRenderer playerRenderer) {
        this.renderer = playerRenderer;
        this.model = new SpinAttackLayer.Model();
    }

    public void render(ClientPlayerEntity clientPlayerEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (clientPlayerEntity.isDoingSpinAttack()) {
            GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            this.renderer.bindTexture(RIPTIDE_TEXTURE);

            for (int m = 0; m < 3; m++) {
                GlStateManager.m_55305366();
                GlStateManager.m_51248307(i * -(45 + m * 5), 0.0F, 1.0F, 0.0F);
                float n = 0.75F * m;
                GlStateManager.m_77345436(n, n, n);
                GlStateManager.m_36201038(0.0F, -0.2F + 0.6F * m, 0.0F);
                this.model.render(clientPlayerEntity, f, g, i, j, k, l);
                GlStateManager.m_23590488();
            }
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    static class Model extends net.minecraft.client.render.model.Model {
        private final ModelPart part;

        public Model() {
            this.textureWidth = 64;
            this.textureHeight = 64;
            this.part = new ModelPart(this, 0, 0);
            this.part.addBox(-8.0F, -16.0F, -8.0F, 16, 32, 16);
        }

        @Override
        public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
            this.part.render(k);
        }
    }
}

