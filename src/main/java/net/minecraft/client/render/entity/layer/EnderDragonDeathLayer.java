package net.minecraft.client.render.entity.layer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.EnderDragonModel;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;

@Environment(EnvType.CLIENT)
public class EnderDragonDeathLayer extends EntityRenderLayer<EnderDragonEntity, EnderDragonModel> {
    public EnderDragonDeathLayer(EntityRenderLayerParent<EnderDragonEntity, EnderDragonModel> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void render(EnderDragonEntity enderDragonEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (enderDragonEntity.ticksSinceDeath > 0) {
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder bufferBuilder = tessellator.getBuffer();
            Lighting.turnOff();
            float m = (enderDragonEntity.ticksSinceDeath + h) / 200.0F;
            float n = 0.0F;
            if (m > 0.8F) {
                n = (m - 0.8F) / 0.2F;
            }

            Random random = new Random(432L);
            GlStateManager.disableBoundTexture();
            GlStateManager.shadeModel(7425);
            GlStateManager.enableBlend();
            GlStateManager.blendFactor(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            GlStateManager.disableAlphaFunc();
            GlStateManager.enableCull();
            GlStateManager.depthMask(false);
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0F, -1.0F, -2.0F);

            for (int o = 0; o < (m + m * m) / 2.0F * 60.0F; o++) {
                GlStateManager.rotate(random.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotate(random.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);
                GlStateManager.rotate(random.nextFloat() * 360.0F, 0.0F, 0.0F, 1.0F);
                GlStateManager.rotate(random.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotate(random.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);
                GlStateManager.rotate(random.nextFloat() * 360.0F + m * 90.0F, 0.0F, 0.0F, 1.0F);
                float p = random.nextFloat() * 20.0F + 5.0F + n * 10.0F;
                float q = random.nextFloat() * 2.0F + 1.0F + n * 2.0F;
                bufferBuilder.begin(6, DefaultVertexFormat.POSITION_COLOR);
                bufferBuilder.vertex(0.0, 0.0, 0.0).color(255, 255, 255, (int)(255.0F * (1.0F - n))).nextVertex();
                bufferBuilder.vertex(-0.866 * q, p, -0.5F * q).color(255, 0, 255, 0).nextVertex();
                bufferBuilder.vertex(0.866 * q, p, -0.5F * q).color(255, 0, 255, 0).nextVertex();
                bufferBuilder.vertex(0.0, p, 1.0F * q).color(255, 0, 255, 0).nextVertex();
                bufferBuilder.vertex(-0.866 * q, p, -0.5F * q).color(255, 0, 255, 0).nextVertex();
                tessellator.end();
            }

            GlStateManager.popMatrix();
            GlStateManager.depthMask(true);
            GlStateManager.disableCull();
            GlStateManager.disableBlend();
            GlStateManager.shadeModel(7424);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableBoundTexture();
            GlStateManager.enableAlphaFunc();
            Lighting.turnOn();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

