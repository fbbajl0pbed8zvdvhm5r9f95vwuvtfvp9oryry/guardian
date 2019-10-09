package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Vector3f;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.ComponentRenderUtils;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public class SignRenderer extends BlockEntityRenderer<SignBlockEntity> {
    private final ModelPart sign = new ModelPart(64, 32, 0, 0);
    private final ModelPart stick;

    public SignRenderer(BlockEntityRenderDispatcher blockEntityRenderDispatcher) {
        super(blockEntityRenderDispatcher);
        this.sign.addBox(-12.0F, -14.0F, -1.0F, 24.0F, 12.0F, 2.0F, 0.0F);
        this.stick = new ModelPart(64, 32, 0, 14);
        this.stick.addBox(-1.0F, -2.0F, -1.0F, 2.0F, 14.0F, 2.0F, 0.0F);
    }

    public void render(SignBlockEntity signBlockEntity, double d, double e, double f, float g, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, int j) {
        BlockState blockState = signBlockEntity.getBlockState();
        poseStack.pushPose();
        float h = 0.6666667F;
        float k;
        if (blockState.getBlock() instanceof StandingSignBlock) {
            poseStack.translate(0.5, 0.5, 0.5);
            k = -((float)((Integer)blockState.getValue(StandingSignBlock.ROTATION) * 360) / 16.0F);
            poseStack.mulPose(Vector3f.YP.rotationDegrees(k));
            this.stick.visible = true;
        } else {
            poseStack.translate(0.5, 0.5, 0.5);
            k = -((Direction)blockState.getValue(WallSignBlock.FACING)).toYRot();
            poseStack.mulPose(Vector3f.YP.rotationDegrees(k));
            poseStack.translate(0.0, -0.3125, -0.4375);
            this.stick.visible = false;
        }

        TextureAtlasSprite textureAtlasSprite = this.getSprite(this.getTexture(blockState.getBlock()));
        poseStack.pushPose();
        poseStack.scale(0.6666667F, -0.6666667F, -0.6666667F);
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(RenderType.entitySolid(TextureAtlas.LOCATION_BLOCKS));
        this.sign.render(poseStack, vertexConsumer, 0.0625F, i, j, textureAtlasSprite);
        this.stick.render(poseStack, vertexConsumer, 0.0625F, i, j, textureAtlasSprite);
        poseStack.popPose();
        Font font = this.renderer.getFont();
        float m = 0.010416667F;
        poseStack.translate(0.0, 0.3333333432674408, 0.046666666865348816);
        poseStack.scale(0.010416667F, -0.010416667F, 0.010416667F);
        int n = signBlockEntity.getColor().getTextColor();

        for(int o = 0; o < 4; ++o) {
            String string = signBlockEntity.getRenderMessage(o, (component) -> {
                List<Component> list = ComponentRenderUtils.wrapComponents(component, 90, font, false, true);
                return list.isEmpty() ? "" : ((Component)list.get(0)).getColoredString();
            });
            if (string != null) {
                float p = (float)(-font.width(string) / 2);
                font.drawInBatch(string, p, (float)(o * 10 - signBlockEntity.messages.length * 5), n, false, poseStack.getPose(), multiBufferSource, false, 0, i);
                if (o == signBlockEntity.getSelectedLine() && signBlockEntity.getCursorPos() >= 0) {
                    int q = font.width(string.substring(0, Math.max(Math.min(signBlockEntity.getCursorPos(), string.length()), 0)));
                    int r = font.isBidirectional() ? -1 : 1;
                    int s = (q - font.width(string) / 2) * r;
                    int t = o * 10 - signBlockEntity.messages.length * 5;
                    int var10001;
                    if (signBlockEntity.isShowCursor()) {
                        if (signBlockEntity.getCursorPos() < string.length()) {
                            var10001 = t - 1;
                            int var10002 = s + 1;
                            font.getClass();
                            GuiComponent.fill(s, var10001, var10002, t + 9, -16777216 | n);
                        } else {
                            font.drawInBatch("_", (float)s, (float)t, n, false, poseStack.getPose(), multiBufferSource, false, 0, i);
                        }
                    }

                    if (signBlockEntity.getSelectionPos() != signBlockEntity.getCursorPos()) {
                        int u = Math.min(signBlockEntity.getCursorPos(), signBlockEntity.getSelectionPos());
                        int v = Math.max(signBlockEntity.getCursorPos(), signBlockEntity.getSelectionPos());
                        int w = (font.width(string.substring(0, u)) - font.width(string) / 2) * r;
                        int x = (font.width(string.substring(0, v)) - font.width(string) / 2) * r;
                        RenderSystem.pushMatrix();
                        RenderSystem.multMatrix(poseStack.getPose());
                        var10001 = Math.min(w, x);
                        int var10003 = Math.max(w, x);
                        font.getClass();
                        this.renderHighlight(var10001, t, var10003, t + 9);
                        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                        RenderSystem.popMatrix();
                    }
                }
            }
        }

        poseStack.popPose();
    }

    private ResourceLocation getTexture(Block block) {
        if (block != Blocks.OAK_SIGN && block != Blocks.OAK_WALL_SIGN) {
            if (block != Blocks.SPRUCE_SIGN && block != Blocks.SPRUCE_WALL_SIGN) {
                if (block != Blocks.BIRCH_SIGN && block != Blocks.BIRCH_WALL_SIGN) {
                    if (block != Blocks.ACACIA_SIGN && block != Blocks.ACACIA_WALL_SIGN) {
                        if (block != Blocks.JUNGLE_SIGN && block != Blocks.JUNGLE_WALL_SIGN) {
                            return block != Blocks.DARK_OAK_SIGN && block != Blocks.DARK_OAK_WALL_SIGN ? ModelBakery.OAK_SIGN_TEXTURE : ModelBakery.DARK_OAK_SIGN_TEXTURE;
                        } else {
                            return ModelBakery.JUNGLE_SIGN_TEXTURE;
                        }
                    } else {
                        return ModelBakery.ACACIA_SIGN_TEXTURE;
                    }
                } else {
                    return ModelBakery.BIRCH_SIGN_TEXTURE;
                }
            } else {
                return ModelBakery.SPRUCE_SIGN_TEXTURE;
            }
        } else {
            return ModelBakery.OAK_SIGN_TEXTURE;
        }
    }

    private void renderHighlight(int i, int j, int k, int l) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        RenderSystem.color4f(0.0F, 0.0F, 1.0F, 1.0F);
        RenderSystem.disableTexture();
        RenderSystem.enableColorLogicOp();
        RenderSystem.logicOp(GlStateManager.LogicOp.OR_REVERSE);
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION);
        bufferBuilder.vertex((double)i, (double)l, 0.0).endVertex();
        bufferBuilder.vertex((double)k, (double)l, 0.0).endVertex();
        bufferBuilder.vertex((double)k, (double)j, 0.0).endVertex();
        bufferBuilder.vertex((double)i, (double)j, 0.0).endVertex();
        bufferBuilder.end();
        BufferUploader.end(bufferBuilder);
        RenderSystem.disableColorLogicOp();
        RenderSystem.enableTexture();
    }
}

