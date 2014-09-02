package net.minecraft.client.render.block.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.entity.model.SignBlockEntityModel;
import net.minecraft.client.util.Texts;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SignBlockEntityRenderer extends BlockEntityRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/sign.png");
    private final SignBlockEntityModel model = new SignBlockEntityModel();

    public void render(SignBlockEntity var1, double var2, double var4, double var6, float var8, int var9) {
        Block var10 = var1.getBlock();
        GlStateManager.pushMatrix();
        float var11 = 0.6666667F;
        if (var10 == Blocks.STANDING_SIGN) {
            GlStateManager.translate((float)var2 + 0.5F, (float)var4 + 0.75F * var11, (float)var6 + 0.5F);
            float var12 = var1.getDataValue() * 360 / 16.0F;
            GlStateManager.rotate(-var12, 0.0F, 1.0F, 0.0F);
            this.model.stick.visible = true;
        } else {
            int var19 = var1.getDataValue();
            float var13 = 0.0F;
            if (var19 == 2) {
                var13 = 180.0F;
            }

            if (var19 == 4) {
                var13 = 90.0F;
            }

            if (var19 == 5) {
                var13 = -90.0F;
            }

            GlStateManager.translate((float)var2 + 0.5F, (float)var4 + 0.75F * var11, (float)var6 + 0.5F);
            GlStateManager.rotate(-var13, 0.0F, 1.0F, 0.0F);
            GlStateManager.translate(0.0F, -0.3125F, -0.4375F);
            this.model.stick.visible = false;
        }

        if (var9 >= 0) {
            this.bindTexture(DESTROY_STAGE_TEXTURE[var9]);
            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.scale(4.0F, 2.0F, 1.0F);
            GlStateManager.translate(0.0625F, 0.0625F, 0.0625F);
            GlStateManager.matrixMode(5888);
        } else {
            this.bindTexture(TEXTURE);
        }

        GlStateManager.enableRescaleNormal();
        GlStateManager.pushMatrix();
        GlStateManager.scale(var11, -var11, -var11);
        this.model.render();
        GlStateManager.popMatrix();
        TextRenderer var20 = this.getTextRenderer();
        float var21 = 0.015625F * var11;
        GlStateManager.translate(0.0F, 0.5F * var11, 0.07F * var11);
        GlStateManager.scale(var21, -var21, var21);
        GL11.glNormal3f(0.0F, 0.0F, -1.0F * var21);
        GlStateManager.depthMask(false);
        byte var14 = 0;
        if (var9 < 0) {
            for (int var15 = 0; var15 < var1.text.length; var15++) {
                if (var1.text[var15] != null) {
                    Text var16 = var1.text[var15];
                    List var17 = Texts.wrapLines(var16, 90, var20, false, true);
                    String var18 = var17 != null && var17.size() > 0 ? ((Text)var17.get(0)).asFormattedString() : "";
                    if (var15 == var1.lineBeingEdited) {
                        var18 = "> " + var18 + " <";
                        var20.draw(var18, -var20.getStringWidth(var18) / 2, var15 * 10 - var1.text.length * 5, var14);
                    } else {
                        var20.draw(var18, -var20.getStringWidth(var18) / 2, var15 * 10 - var1.text.length * 5, var14);
                    }
                }
            }
        }

        GlStateManager.depthMask(true);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
        if (var9 >= 0) {
            GlStateManager.matrixMode(5890);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
        }
    }
}

