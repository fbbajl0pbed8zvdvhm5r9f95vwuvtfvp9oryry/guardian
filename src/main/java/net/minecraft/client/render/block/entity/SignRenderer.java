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

@Environment(EnvType.CLIENT)
public class SignRenderer extends BlockEntityRenderer<SignBlockEntity> {
    private static final Identifier BACKGROUND_LOCATION = new Identifier("textures/entity/sign.png");
    private final SignModel model = new SignModel();

    public void render(SignBlockEntity signBlockEntity, double d, double e, double f, float g, int i) {
        Block block = signBlockEntity.getBlock();
        GlStateManager.pushMatrix();
        float h = 0.6666667F;
        if (block == Blocks.STANDING_SIGN) {
            GlStateManager.translatef((float)d + 0.5F, (float)e + 0.5F, (float)f + 0.5F);
            float j = signBlockEntity.getBlockMetadata() * 360 / 16.0F;
            GlStateManager.rotatef(-j, 0.0F, 1.0F, 0.0F);
            this.model.pole.visible = true;
        } else {
            int k = signBlockEntity.getBlockMetadata();
            float l = 0.0F;
            if (k == 2) {
                l = 180.0F;
            }

            if (k == 4) {
                l = 90.0F;
            }

            if (k == 5) {
                l = -90.0F;
            }

            GlStateManager.translatef((float)d + 0.5F, (float)e + 0.5F, (float)f + 0.5F);
            GlStateManager.rotatef(-l, 0.0F, 1.0F, 0.0F);
            GlStateManager.translatef(0.0F, -0.3125F, -0.4375F);
            this.model.pole.visible = false;
        }

        if (i >= 0) {
            this.bindTexture(MINING_PROGRESS_LOCATIONS[i]);
            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.scalef(4.0F, 2.0F, 1.0F);
            GlStateManager.translatef(0.0625F, 0.0625F, 0.0625F);
            GlStateManager.matrixMode(5888);
        } else {
            this.bindTexture(BACKGROUND_LOCATION);
        }

        GlStateManager.enableRescaleNormal();
        GlStateManager.pushMatrix();
        GlStateManager.scalef(0.6666667F, -0.6666667F, -0.6666667F);
        this.model.render();
        GlStateManager.popMatrix();
        TextRenderer textRenderer = this.getTextRenderer();
        float m = 0.010416667F;
        GlStateManager.translatef(0.0F, 0.33333334F, 0.046666667F);
        GlStateManager.scalef(0.010416667F, -0.010416667F, 0.010416667F);
        GlStateManager.normal3f(0.0F, 0.0F, -0.010416667F);
        GlStateManager.depthMask(false);
        int n = 0;
        if (i < 0) {
            for (int o = 0; o < signBlockEntity.lines.length; o++) {
                if (signBlockEntity.lines[o] != null) {
                    Text text = signBlockEntity.lines[o];
                    List<Text> list = TextRenderUtils.wrapText(text, 90, textRenderer, false, true);
                    String string = list != null && !list.isEmpty() ? list.get(0).getFormattedString() : "";
                    if (o == signBlockEntity.currentRow) {
                        string = "> " + string + " <";
                        textRenderer.draw(string, -textRenderer.getWidth(string) / 2, o * 10 - signBlockEntity.lines.length * 5, 0);
                    } else {
                        textRenderer.draw(string, -textRenderer.getWidth(string) / 2, o * 10 - signBlockEntity.lines.length * 5, 0);
                    }
                }
            }
        }

        GlStateManager.depthMask(true);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
        if (i >= 0) {
            GlStateManager.matrixMode(5890);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
        }
    }
}

