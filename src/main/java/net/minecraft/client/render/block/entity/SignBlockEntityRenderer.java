package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.entity.model.SignBlockEntityModel;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SignBlockEntityRenderer extends BlockEntityRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/sign.png");
    private final SignBlockEntityModel model = new SignBlockEntityModel();

    public void render(SignBlockEntity var1, double var2, double var4, double var6, float var8) {
        Block var9 = var1.getBlock();
        GL11.glPushMatrix();
        float var10 = 0.6666667F;
        if (var9 == Blocks.STANDING_SIGN) {
            GL11.glTranslatef((float)var2 + 0.5F, (float)var4 + 0.75F * var10, (float)var6 + 0.5F);
            float var11 = var1.getDataValue() * 360 / 16.0F;
            GL11.glRotatef(-var11, 0.0F, 1.0F, 0.0F);
            this.model.stick.visible = true;
        } else {
            int var16 = var1.getDataValue();
            float var12 = 0.0F;
            if (var16 == 2) {
                var12 = 180.0F;
            }

            if (var16 == 4) {
                var12 = 90.0F;
            }

            if (var16 == 5) {
                var12 = -90.0F;
            }

            GL11.glTranslatef((float)var2 + 0.5F, (float)var4 + 0.75F * var10, (float)var6 + 0.5F);
            GL11.glRotatef(-var12, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(0.0F, -0.3125F, -0.4375F);
            this.model.stick.visible = false;
        }

        this.bindTexture(TEXTURE);
        GL11.glPushMatrix();
        GL11.glScalef(var10, -var10, -var10);
        this.model.render();
        GL11.glPopMatrix();
        TextRenderer var17 = this.getTextRenderer();
        float var18 = 0.016666668F * var10;
        GL11.glTranslatef(0.0F, 0.5F * var10, 0.07F * var10);
        GL11.glScalef(var18, -var18, var18);
        GL11.glNormal3f(0.0F, 0.0F, -1.0F * var18);
        GL11.glDepthMask(false);
        byte var13 = 0;

        for (int var14 = 0; var14 < var1.field_560.length; var14++) {
            String var15 = var1.field_560[var14];
            if (var14 == var1.lineBeingEdited) {
                var15 = "> " + var15 + " <";
                var17.draw(var15, -var17.getStringWidth(var15) / 2, var14 * 10 - var1.field_560.length * 5, var13);
            } else {
                var17.draw(var15, -var17.getStringWidth(var15) / 2, var14 * 10 - var1.field_560.length * 5, var13);
            }
        }

        GL11.glDepthMask(true);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }
}

