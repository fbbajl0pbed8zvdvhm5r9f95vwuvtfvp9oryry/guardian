package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.IronGolemFlowerInHandLayer;
import net.minecraft.client.render.model.entity.IronGolemModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.IronGolemEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class IronGolemRenderer extends MobRenderer {
    private static final Identifier IRON_GOLEM_LOCATION = new Identifier("textures/entity/iron_golem.png");

    public IronGolemRenderer(EntityRenderDispatcher var1) {
        super(var1, new IronGolemModel(), 0.5F);
        this.addLayer(new IronGolemFlowerInHandLayer(this));
    }

    protected Identifier getTextureLocation(IronGolemEntity var1) {
        return IRON_GOLEM_LOCATION;
    }

    protected void applyRotation(IronGolemEntity var1, float var2, float var3, float var4) {
        super.applyRotation(var1, var2, var3, var4);
        if (!(var1.walkAnimationSpeed < 0.01)) {
            float var5 = 13.0F;
            float var6 = var1.walkAnimationProgress - var1.walkAnimationSpeed * (1.0F - var4) + 6.0F;
            float var7 = (Math.abs(var6 % var5 - var5 * 0.5F) - var5 * 0.25F) / (var5 * 0.25F);
            GL11.glRotatef(6.5F * var7, 0.0F, 0.0F, 1.0F);
        }
    }
}

