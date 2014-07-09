package net.minecraft.client.render.block.entity;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.client.render.TextRenderUtils;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.model.block.entity.SignModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SignRenderer extends BlockEntityRenderer {
    private static final Identifier BACKGROUND_LOCATION = new Identifier("textures/entity/sign.png");
    private final SignModel model = new SignModel();

    public void render(SignBlockEntity var1, double var2, double var4, double var6, float var8) {
        Block var9 = var1.getBlock();
        GlStateManager.pushMatrix();
        float var10 = 0.6666667F;
        if (var9 == Blocks.STANDING_SIGN) {
            GlStateManager.translatef((float)var2 + 0.5F, (float)var4 + 0.75F * var10, (float)var6 + 0.5F);
            float var11 = var1.getBlockMetadata() * 360 / 16.0F;
            GlStateManager.rotatef(-var11, 0.0F, 1.0F, 0.0F);
            this.model.pole.visible = true;
        } else {
            int var18 = var1.getBlockMetadata();
            float var12 = 0.0F;
            if (var18 == 2) {
                var12 = 180.0F;
            }

            if (var18 == 4) {
                var12 = 90.0F;
            }

            if (var18 == 5) {
                var12 = -90.0F;
            }

            GlStateManager.translatef((float)var2 + 0.5F, (float)var4 + 0.75F * var10, (float)var6 + 0.5F);
            GlStateManager.rotatef(-var12, 0.0F, 1.0F, 0.0F);
            GlStateManager.translatef(0.0F, -0.3125F, -0.4375F);
            this.model.pole.visible = false;
        }

        this.bindTexture(BACKGROUND_LOCATION);
        GlStateManager.pushMatrix();
        GlStateManager.scalef(var10, -var10, -var10);
        this.model.render();
        GlStateManager.popMatrix();
        TextRenderer var19 = this.getTextRenderer();
        float var20 = 0.015625F * var10;
        GlStateManager.translatef(0.0F, 0.5F * var10, 0.07F * var10);
        GlStateManager.scalef(var20, -var20, var20);
        GL11.glNormal3f(0.0F, 0.0F, -1.0F * var20);
        GlStateManager.depthMask(false);
        byte var13 = 0;

        for (int var14 = 0; var14 < var1.lines.length; var14++) {
            if (var1.lines[var14] != null) {
                Text var15 = var1.lines[var14];
                List var16 = TextRenderUtils.wrapText(var15, 90, var19, false, true);
                String var17 = var16 != null && var16.size() > 0 ? ((Text)var16.get(0)).getFormattedString() : "";
                if (var14 == var1.currentRow) {
                    var17 = "> " + var17 + " <";
                    var19.draw(var17, -var19.getWidth(var17) / 2, var14 * 10 - var1.lines.length * 5, var13);
                } else {
                    var19.draw(var17, -var19.getWidth(var17) / 2, var14 * 10 - var1.lines.length * 5, var13);
                }
            }
        }

        GlStateManager.depthMask(true);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }
}

