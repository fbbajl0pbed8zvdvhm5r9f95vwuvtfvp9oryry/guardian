package net.minecraft.client.render.entity.layer;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.model.Box;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class StuckArrowLayer implements EntityRenderLayer<LivingEntity> {
    private final LivingEntityRenderer<?> parent;

    public StuckArrowLayer(LivingEntityRenderer<?> livingEntityRenderer) {
        this.parent = livingEntityRenderer;
    }

    @Override
    public void render(LivingEntity livingEntity, float f, float g, float h, float i, float j, float k, float l) {
        int m = livingEntity.getStuckArrows();
        if (m > 0) {
            Entity entity = new ArrowEntity(livingEntity.world, livingEntity.x, livingEntity.y, livingEntity.z);
            Random random = new Random(livingEntity.getNetworkId());
            Lighting.turnOff();

            for (int n = 0; n < m; n++) {
                GlStateManager.m_55305366();
                ModelPart modelPart = this.parent.getModel().pickPart(random);
                Box box = modelPart.boxes.get(random.nextInt(modelPart.boxes.size()));
                modelPart.transform(0.0625F);
                float o = random.nextFloat();
                float p = random.nextFloat();
                float q = random.nextFloat();
                float r = (box.minX + (box.maxX - box.minX) * o) / 16.0F;
                float s = (box.minY + (box.maxY - box.minY) * p) / 16.0F;
                float t = (box.minZ + (box.maxZ - box.minZ) * q) / 16.0F;
                GlStateManager.m_36201038(r, s, t);
                o = o * 2.0F - 1.0F;
                p = p * 2.0F - 1.0F;
                q = q * 2.0F - 1.0F;
                o *= -1.0F;
                p *= -1.0F;
                q *= -1.0F;
                float u = MathHelper.sqrt(o * o + q * q);
                entity.yaw = (float)(Math.atan2(o, q) * 180.0F / (float)Math.PI);
                entity.pitch = (float)(Math.atan2(p, u) * 180.0F / (float)Math.PI);
                entity.lastYaw = entity.yaw;
                entity.lastPitch = entity.pitch;
                double d = 0.0;
                double e = 0.0;
                double v = 0.0;
                this.parent.getDispatcher().render(entity, 0.0, 0.0, 0.0, 0.0F, h, false);
                GlStateManager.m_23590488();
            }

            Lighting.turnOn();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

