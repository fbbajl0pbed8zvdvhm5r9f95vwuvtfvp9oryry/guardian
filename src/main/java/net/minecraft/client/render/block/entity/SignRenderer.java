package net.minecraft.client.render.block.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.StandingSignBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.TextRenderUtils;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.model.block.entity.SignModel;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class SignRenderer extends BlockEntityRenderer<SignBlockEntity> {
    private static final Identifier f_0091994 = new Identifier("textures/entity/signs/oak.png");
    private static final Identifier f_2312690 = new Identifier("textures/entity/signs/spruce.png");
    private static final Identifier f_8560681 = new Identifier("textures/entity/signs/birch.png");
    private static final Identifier f_1871183 = new Identifier("textures/entity/signs/acacia.png");
    private static final Identifier f_2438840 = new Identifier("textures/entity/signs/jungle.png");
    private static final Identifier f_7822150 = new Identifier("textures/entity/signs/dark_oak.png");
    private final SignModel model = new SignModel();

    public void render(SignBlockEntity signBlockEntity, double d, double e, double f, float g, int i) {
        BlockState blockState = signBlockEntity.getBlockState();
        GlStateManager.pushMatrix();
        float h = 0.6666667F;
        if (blockState.getBlock() instanceof StandingSignBlock) {
            GlStateManager.translatef((float)d + 0.5F, (float)e + 0.5F, (float)f + 0.5F);
            GlStateManager.rotatef(-(blockState.get(StandingSignBlock.ROTATION) * 360 / 16.0F), 0.0F, 1.0F, 0.0F);
            this.model.getPole().visible = true;
        } else {
            if (!(blockState.getBlock() instanceof WallSignBlock)) {
                GlStateManager.popMatrix();
                return;
            }

            GlStateManager.translatef((float)d + 0.5F, (float)e + 0.5F, (float)f + 0.5F);
            GlStateManager.rotatef(-blockState.get(WallSignBlock.FACING).getRotation(), 0.0F, 1.0F, 0.0F);
            GlStateManager.translatef(0.0F, -0.3125F, -0.4375F);
            this.model.getPole().visible = false;
        }

        if (i >= 0) {
            this.bindTexture(MINING_PROGRESS_LOCATIONS[i]);
            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.scalef(4.0F, 2.0F, 1.0F);
            GlStateManager.translatef(0.0625F, 0.0625F, 0.0625F);
            GlStateManager.matrixMode(5888);
        } else {
            this.bindTexture(this.m_5423468(blockState.getBlock()));
        }

        GlStateManager.enableRescaleNormal();
        GlStateManager.pushMatrix();
        GlStateManager.scalef(0.6666667F, -0.6666667F, -0.6666667F);
        this.model.render();
        GlStateManager.popMatrix();
        TextRenderer textRenderer = this.getTextRenderer();
        float j = 0.010416667F;
        GlStateManager.translatef(0.0F, 0.33333334F, 0.046666667F);
        GlStateManager.scalef(0.010416667F, -0.010416667F, 0.010416667F);
        GlStateManager.normal3f(0.0F, 0.0F, -0.010416667F);
        GlStateManager.depthMask(false);
        int k = signBlockEntity.m_1949716().m_5786352();
        if (i < 0) {
            for (int l = 0; l < 4; l++) {
                String string = signBlockEntity.getLineForRendering(l, text -> {
                    List<Text> list = TextRenderUtils.wrapText(text, 90, textRenderer, false, true);
                    return list.isEmpty() ? "" : list.get(0).getFormattedString();
                });
                if (string != null) {
                    textRenderer.draw(string, -textRenderer.getWidth(string) / 2, l * 10 - signBlockEntity.lines.length * 5, k);
                    if (l == signBlockEntity.m_1320115() && signBlockEntity.m_2221635() >= 0) {
                        int m = textRenderer.getWidth(string.substring(0, Math.max(Math.min(signBlockEntity.m_2221635(), string.length()), 0)));
                        int n = textRenderer.isBidirectional() ? -1 : 1;
                        int o = (m - textRenderer.getWidth(string) / 2) * n;
                        int p = l * 10 - signBlockEntity.lines.length * 5;
                        if (signBlockEntity.m_1572083()) {
                            if (signBlockEntity.m_2221635() < string.length()) {
                                GuiElement.fill(o, p - 1, o + 1, p + 9, 0xFF000000 | k);
                            } else {
                                textRenderer.draw("_", o, p, k);
                            }
                        }

                        if (signBlockEntity.m_2864102() != signBlockEntity.m_2221635()) {
                            int q = Math.min(signBlockEntity.m_2221635(), signBlockEntity.m_2864102());
                            int r = Math.max(signBlockEntity.m_2221635(), signBlockEntity.m_2864102());
                            int s = (textRenderer.getWidth(string.substring(0, q)) - textRenderer.getWidth(string) / 2) * n;
                            int t = (textRenderer.getWidth(string.substring(0, r)) - textRenderer.getWidth(string) / 2) * n;
                            this.m_6441722(Math.min(s, t), p, Math.max(s, t), p + 9);
                        }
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

    private Identifier m_5423468(Block block) {
        if (block == Blocks.OAK_STANDING_SIGN || block == Blocks.OAK_WALL_SIGN) {
            return f_0091994;
        } else if (block == Blocks.SPRUCE_STANDING_SIGN || block == Blocks.SPRUCE_WALL_SIGN) {
            return f_2312690;
        } else if (block == Blocks.BIRCH_STANDING_SIGN || block == Blocks.BIRCH_WALL_SIGN) {
            return f_8560681;
        } else if (block == Blocks.ACACIA_STANDING_SIGN || block == Blocks.ACACIA_WALL_SIGN) {
            return f_1871183;
        } else if (block == Blocks.JUNGLE_STANDING_SIGN || block == Blocks.JUNGLE_WALL_SIGN) {
            return f_2438840;
        } else {
            return block != Blocks.DARK_OAK_STANDING_SIGN && block != Blocks.DARK_OAK_WALL_SIGN ? f_0091994 : f_7822150;
        }
    }

    private void m_6441722(int i, int j, int k, int l) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        GlStateManager.color4f(0.0F, 0.0F, 255.0F, 255.0F);
        GlStateManager.disableTexture();
        GlStateManager.enableColorLogicOp();
        GlStateManager.logicOp(GlStateManager.n.OR_REVERSE);
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION);
        bufferBuilder.vertex(i, l, 0.0).nextVertex();
        bufferBuilder.vertex(k, l, 0.0).nextVertex();
        bufferBuilder.vertex(k, j, 0.0).nextVertex();
        bufferBuilder.vertex(i, j, 0.0).nextVertex();
        tessellator.end();
        GlStateManager.disableColorLogicOp();
        GlStateManager.enableTexture();
    }
}

