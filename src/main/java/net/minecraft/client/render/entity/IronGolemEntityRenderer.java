package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GLX;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.entity.model.IronGolemEntityModel;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class IronGolemEntityRenderer extends MobEntityRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/iron_golem.png");
    private final IronGolemEntityModel field_2140 = (IronGolemEntityModel)this.model;

    public IronGolemEntityRenderer() {
        super(new IronGolemEntityModel(), 0.5F);
    }

    public void render(IronGolemEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(IronGolemEntity var1) {
        return TEXTURE;
    }

    protected void method_5777(IronGolemEntity var1, float var2, float var3, float var4) {
        super.method_5777(var1, var2, var3, var4);
        if (!(var1.field_6749 < 0.01)) {
            float var5 = 13.0F;
            float var6 = var1.field_6750 - var1.field_6749 * (1.0F - var4) + 6.0F;
            float var7 = (Math.abs(var6 % var5 - var5 * 0.5F) - var5 * 0.25F) / (var5 * 0.25F);
            GL11.glRotatef(6.5F * var7, 0.0F, 0.0F, 1.0F);
        }
    }

    protected void method_1604(IronGolemEntity var1, float var2) {
        super.method_5785(var1, var2);
        if (var1.getLookingAtVillagerTicks() != 0) {
            GL11.glEnable(32826);
            GL11.glPushMatrix();
            GL11.glRotatef(5.0F + 180.0F * this.field_2140.field_1553.posX / (float) Math.PI, 1.0F, 0.0F, 0.0F);
            GL11.glTranslatef(-0.6875F, 1.25F, -0.9375F);
            GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
            float var3 = 0.8F;
            GL11.glScalef(var3, -var3, var3);
            int var4 = var1.getLightmapCoordinates(var2);
            int var5 = var4 % 65536;
            int var6 = var4 / 65536;
            GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, var5 / 1.0F, var6 / 1.0F);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
            this.field_2112.method_1447(Block.RED_FLOWER, 0, 1.0F);
            GL11.glPopMatrix();
            GL11.glDisable(32826);
        }
    }
}

