package net.minecraft.client.render.entity.layer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.model.Box;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class StuckArrowLayer<T extends LivingEntity, M extends Model<T>> extends EntityRenderLayer<T, M> {
    private final EntityRenderDispatcher f_77932155;

    public StuckArrowLayer(LivingEntityRenderer<T, M> livingEntityRenderer) {
        super(livingEntityRenderer);
        this.f_77932155 = livingEntityRenderer.getDispatcher();
    }

    public void render(T livingEntity, float f, float g, float h, float i, float j, float k, float l) {
        int m = livingEntity.getStuckArrows();
        if (m > 0) {
            Entity entity = new ArrowEntity(livingEntity.world, livingEntity.x, livingEntity.y, livingEntity.z);
            Random random = new Random(livingEntity.getNetworkId());
            Lighting.turnOff();

            for (int n = 0; n < m; n++) {
                GlStateManager.pushMatrix();
                ModelPart modelPart = this.getModel().m_91333115(random);
                Box box = modelPart.boxes.get(random.nextInt(modelPart.boxes.size()));
                modelPart.transform(0.0625F);
                float o = random.nextFloat();
                float p = random.nextFloat();
                float q = random.nextFloat();
                float r = MathHelper.m_59757993(o, box.maxX, box.minX) / 16.0F;
                float s = MathHelper.m_59757993(p, box.maxY, box.minY) / 16.0F;
                float t = MathHelper.m_59757993(q, box.maxZ, box.minZ) / 16.0F;
                GlStateManager.translate(r, s, t);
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
                this.f_77932155.render(entity, 0.0, 0.0, 0.0, 0.0F, h, false);
                GlStateManager.popMatrix();
            }

            Lighting.turnOn();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

