package net.minecraft.client.render.block.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.StandingSignBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.TextRenderUtils;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.model.block.entity.SignModel;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.BlockTags;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class SignRenderer extends BlockEntityRenderer<SignBlockEntity> {
    private static final Identifier f_20481925 = new Identifier("textures/entity/signs/oak.png");
    private static final Identifier f_31031910 = new Identifier("textures/entity/signs/spruce.png");
    private static final Identifier f_12618077 = new Identifier("textures/entity/signs/birch.png");
    private static final Identifier f_72965974 = new Identifier("textures/entity/signs/acacia.png");
    private static final Identifier f_04197170 = new Identifier("textures/entity/signs/jungle.png");
    private static final Identifier f_80095105 = new Identifier("textures/entity/signs/dark_oak.png");
    private final SignModel model = new SignModel();

    public void render(SignBlockEntity signBlockEntity, double d, double e, double f, float g, int i) {
        BlockState blockState = signBlockEntity.getBlockState();
        GlStateManager.pushMatrix();
        float h = 0.6666667F;
        if (blockState.getBlock().is(BlockTags.STANDING_SIGNS)) {
            GlStateManager.translate((float)d + 0.5F, (float)e + 0.5F, (float)f + 0.5F);
            GlStateManager.rotate(-(blockState.get(StandingSignBlock.ROTATION) * 360 / 16.0F), 0.0F, 1.0F, 0.0F);
            this.model.getPole().visible = true;
        } else {
            GlStateManager.translate((float)d + 0.5F, (float)e + 0.5F, (float)f + 0.5F);
            GlStateManager.rotate(-blockState.get(WallSignBlock.FACING).getRotation(), 0.0F, 1.0F, 0.0F);
            GlStateManager.translate(0.0F, -0.3125F, -0.4375F);
            this.model.getPole().visible = false;
        }

        if (i >= 0) {
            this.bindTexture(MINING_PROGRESS_LOCATIONS[i]);
            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.scale(4.0F, 2.0F, 1.0F);
            GlStateManager.translate(0.0625F, 0.0625F, 0.0625F);
            GlStateManager.matrixMode(5888);
        } else {
            this.bindTexture(this.m_66300639(blockState.getBlock()));
        }

        GlStateManager.enableRescaleNormal();
        GlStateManager.pushMatrix();
        GlStateManager.scale(0.6666667F, -0.6666667F, -0.6666667F);
        this.model.render();
        GlStateManager.popMatrix();
        TextRenderer textRenderer = this.getTextRenderer();
        float j = 0.010416667F;
        GlStateManager.translate(0.0F, 0.33333334F, 0.046666667F);
        GlStateManager.scale(0.010416667F, -0.010416667F, 0.010416667F);
        GlStateManager.normal(0.0F, 0.0F, -0.010416667F);
        GlStateManager.depthMask(false);
        Lighting.turnOff();
        int k = signBlockEntity.m_51360807().getFireworkColor();
        if (i < 0) {
            for (int l = 0; l < 4; l++) {
                String string = signBlockEntity.getLineForRendering(l, text -> {
                    List<Text> list = TextRenderUtils.wrapText(text, 90, textRenderer, false, true);
                    return list.isEmpty() ? "" : list.get(0).getFormattedString();
                });
                if (string != null) {
                    if (l == signBlockEntity.currentRow) {
                        string = "> " + string + " <";
                    }

                    textRenderer.draw(string, -textRenderer.getWidth(string) / 2, l * 10 - signBlockEntity.lines.length * 5, k);
                }
            }
        }

        Lighting.turnOn();
        GlStateManager.depthMask(true);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
        if (i >= 0) {
            GlStateManager.matrixMode(5890);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
        }
    }

    private Identifier m_66300639(Block block) {
        if (block == Blocks.OAK_STANDING_SIGN || block == Blocks.OAK_WALL_SIGN) {
            return f_20481925;
        } else if (block == Blocks.SPRUCE_STANDING_SIGN || block == Blocks.SPRUCE_WALL_SIGN) {
            return f_31031910;
        } else if (block == Blocks.BIRCH_STANDING_SIGN || block == Blocks.BIRCH_WALL_SIGN) {
            return f_12618077;
        } else if (block == Blocks.ACACIA_STANDING_SIGN || block == Blocks.ACACIA_WALL_SIGN) {
            return f_72965974;
        } else if (block == Blocks.JUNGLE_STANDING_SIGN || block == Blocks.JUNGLE_WALL_SIGN) {
            return f_04197170;
        } else {
            return block != Blocks.DARK_OAK_STANDING_SIGN && block != Blocks.DARK_OAK_WALL_SIGN ? f_20481925 : f_80095105;
        }
    }
}

