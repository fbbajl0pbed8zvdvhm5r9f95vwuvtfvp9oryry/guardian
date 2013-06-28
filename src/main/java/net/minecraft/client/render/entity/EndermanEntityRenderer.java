package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GLX;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.entity.model.EndermanEntityModel;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class EndermanEntityRenderer extends MobEntityRenderer {
    private static final Identifier field_6479 = new Identifier("textures/entity/enderman/enderman_eyes.png");
    private static final Identifier TEXTURE = new Identifier("textures/entity/enderman/enderman.png");
    private EndermanEntityModel endermanModel;
    private Random random = new Random();

    public EndermanEntityRenderer() {
        super(new EndermanEntityModel(), 0.5F);
        this.endermanModel = (EndermanEntityModel)super.model;
        this.method_5770(this.endermanModel);
    }

    public void render(EndermanEntity var1, double var2, double var4, double var6, float var8, float var9) {
        this.endermanModel.carryingBlock = var1.method_3083() > 0;
        this.endermanModel.angry = var1.isAngry();
        if (var1.isAngry()) {
            double var10 = 0.02;
            var2 += this.random.nextGaussian() * var10;
            var6 += this.random.nextGaussian() * var10;
        }

        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(EndermanEntity var1) {
        return TEXTURE;
    }

    protected void method_1514(EndermanEntity var1, float var2) {
        super.method_5785(var1, var2);
        if (var1.method_3083() > 0) {
            GL11.glEnable(32826);
            GL11.glPushMatrix();
            float var3 = 0.5F;
            GL11.glTranslatef(0.0F, 0.6875F, -0.75F);
            var3 *= 1.0F;
            GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(-var3, -var3, var3);
            int var4 = var1.getLightmapCoordinates(var2);
            int var5 = var4 % 65536;
            int var6 = var4 / 65536;
            GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, var5 / 1.0F, var6 / 1.0F);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
            this.field_2112.method_1447(Block.BLOCKS[var1.method_3083()], var1.method_3084(), 1.0F);
            GL11.glPopMatrix();
            GL11.glDisable(32826);
        }
    }

    protected int method_1515(EndermanEntity var1, int var2, float var3) {
        if (var2 != 0) {
            return -1;
        }

        this.bindTexture(field_6479);
        float var4 = 1.0F;
        GL11.glEnable(3042);
        GL11.glDisable(3008);
        GL11.glBlendFunc(1, 1);
        GL11.glDisable(2896);
        if (var1.isInvisible()) {
            GL11.glDepthMask(false);
        } else {
            GL11.glDepthMask(true);
        }

        char var5 = '\uf0f0';
        int var6 = var5 % 65536;
        int var7 = var5 / 65536;
        GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, var6 / 1.0F, var7 / 1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glEnable(2896);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, var4);
        return 1;
    }
}

