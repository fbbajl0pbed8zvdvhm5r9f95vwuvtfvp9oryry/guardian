package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.model.entity.IronGolemModel;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.IronGolemEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class IronGolemRenderer extends MobRenderer {
    private static final Identifier IRON_GOLEM_LOCATION = new Identifier("textures/entity/iron_golem.png");
    private final IronGolemModel model = (IronGolemModel)this.model;

    public IronGolemRenderer(EntityRenderDispatcher var1) {
        super(var1, new IronGolemModel(), 0.5F);
    }

    public void render(IronGolemEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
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

    protected void renderLayers(IronGolemEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        super.renderLayers(var1, var2, var3, var4, var5, var6, var7, var8);
        if (var1.getLookingAtVillagerTicks() != 0) {
            GL11.glEnable(32826);
            GL11.glPushMatrix();
            GL11.glRotatef(5.0F + 180.0F * this.model.rightArm.rotationX / (float) Math.PI, 1.0F, 0.0F, 0.0F);
            GL11.glTranslatef(-0.6875F, 1.25F, -0.9375F);
            GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
            float var9 = 0.8F;
            GL11.glScalef(var9, -var9, var9);
            int var10 = var1.getLightLevel(var4);
            int var11 = var10 % 65536;
            int var12 = var10 / 65536;
            GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var11 / 1.0F, var12 / 1.0F);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.bindTexture(TextureAtlas.BLOCKS_LOCATION);
            BlockRenderDispatcher.INSTANCE.renderAsItem(Blocks.RED_FLOWER, 0, 1.0F);
            GL11.glPopMatrix();
            GL11.glDisable(32826);
        }
    }
}

