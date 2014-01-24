package net.minecraft.client.render.entity;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.model.entity.EndermanModel;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class EndermanRenderer extends MobRenderer {
    private static final Identifier ENDERMAN_EYES_LOCATION = new Identifier("textures/entity/enderman/enderman_eyes.png");
    private static final Identifier ENDERMAN_LOCATION = new Identifier("textures/entity/enderman/enderman.png");
    private EndermanModel model;
    private Random random = new Random();

    public EndermanRenderer() {
        super(new EndermanModel(), 0.5F);
        this.model = (EndermanModel)super.model;
        this.setDecorationModel(this.model);
    }

    public void render(EndermanEntity var1, double var2, double var4, double var6, float var8, float var9) {
        this.model.carryingBlock = var1.getCarriedBlock().getMaterial() != Material.AIR;
        this.model.angry = var1.isAngry();
        if (var1.isAngry()) {
            double var10 = 0.02;
            var2 += this.random.nextGaussian() * var10;
            var6 += this.random.nextGaussian() * var10;
        }

        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(EndermanEntity var1) {
        return ENDERMAN_LOCATION;
    }

    protected void renderMore(EndermanEntity var1, float var2) {
        super.renderMore(var1, var2);
        if (var1.getCarriedBlock().getMaterial() != Material.AIR) {
            GL11.glEnable(32826);
            GL11.glPushMatrix();
            float var3 = 0.5F;
            GL11.glTranslatef(0.0F, 0.6875F, -0.75F);
            var3 *= 1.0F;
            GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(-var3, -var3, var3);
            int var4 = var1.getLightLevel(var2);
            int var5 = var4 % 65536;
            int var6 = var4 / 65536;
            GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var5 / 1.0F, var6 / 1.0F);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.bindTexture(TextureAtlas.BLOCKS_LOCATION);
            BlockRenderDispatcher.INSTANCE.renderAsItem(var1.getCarriedBlock(), var1.getCarriedBlockMetadata(), 1.0F);
            GL11.glPopMatrix();
            GL11.glDisable(32826);
        }
    }

    protected int bindTexture(EndermanEntity var1, int var2, float var3) {
        if (var2 != 0) {
            return 0;
        }

        this.bindTexture(ENDERMAN_EYES_LOCATION);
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
        GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var6 / 1.0F, var7 / 1.0F);
        GL11.glEnable(2896);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, var4);
        return 1;
    }
}

