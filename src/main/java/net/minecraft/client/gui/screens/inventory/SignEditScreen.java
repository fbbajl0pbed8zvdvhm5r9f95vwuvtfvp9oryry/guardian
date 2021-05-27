package net.minecraft.client.gui.screens.inventory;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Matrix4f;
import java.util.Objects;
import java.util.stream.IntStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.font.TextFieldHelper;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.Material;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;

@Environment(EnvType.CLIENT)
public class SignEditScreen extends Screen {
    private final SignBlockEntity sign;
    private int frame;
    private int line;
    private TextFieldHelper signField;
    private WoodType woodType;
    private SignRenderer.SignModel signModel;
    private final String[] messages;

    public SignEditScreen(SignBlockEntity signBlockEntity, boolean bl) {
        super(new TranslatableComponent("sign.edit"));
        this.messages = (String[])IntStream.range(0, 4).mapToObj((i) -> {
            return signBlockEntity.getMessage(i, bl);
        }).map(Component::getString).toArray((i) -> {
            return new String[i];
        });
        this.sign = signBlockEntity;
    }

    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.addRenderableWidget(new Button(this.width / 2 - 100, this.height / 4 + 120, 200, 20, CommonComponents.GUI_DONE, (button) -> {
            this.onDone();
        }));
        this.sign.setEditable(false);
        this.signField = new TextFieldHelper(() -> {
            return this.messages[this.line];
        }, (string) -> {
            this.messages[this.line] = string;
            this.sign.setMessage(this.line, new TextComponent(string));
        }, TextFieldHelper.createClipboardGetter(this.minecraft), TextFieldHelper.createClipboardSetter(this.minecraft), (string) -> {
            return this.minecraft.font.width(string) <= 90;
        });
        BlockState blockState = this.sign.getBlockState();
        this.woodType = SignRenderer.getWoodType(blockState.getBlock());
        this.signModel = SignRenderer.createSignModel(this.minecraft.getEntityModels(), this.woodType);
    }

    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
        ClientPacketListener clientPacketListener = this.minecraft.getConnection();
        if (clientPacketListener != null) {
            clientPacketListener.send((Packet)(new ServerboundSignUpdatePacket(this.sign.getBlockPos(), this.messages[0], this.messages[1], this.messages[2], this.messages[3])));
        }

        this.sign.setEditable(true);
    }

    public void tick() {
        ++this.frame;
        if (!this.sign.getType().isValid(this.sign.getBlockState())) {
            this.onDone();
        }

    }

    private void onDone() {
        this.sign.setChanged();
        this.minecraft.setScreen((Screen)null);
    }

    public boolean charTyped(char c, int i) {
        this.signField.charTyped(c);
        return true;
    }

    public void onClose() {
        this.onDone();
    }

    public boolean keyPressed(int i, int j, int k) {
        if (i == 265) {
            this.line = this.line - 1 & 3;
            this.signField.setCursorToEnd();
            return true;
        } else if (i != 264 && i != 257 && i != 335) {
            return this.signField.keyPressed(i) ? true : super.keyPressed(i, j, k);
        } else {
            this.line = this.line + 1 & 3;
            this.signField.setCursorToEnd();
            return true;
        }
    }

    public void render(PoseStack poseStack, int i, int j, float f) {
        Lighting.setupForFlatItems();
        this.renderBackground(poseStack);
        drawCenteredString(poseStack, this.font, this.title, this.width / 2, 40, 16777215);
        poseStack.pushPose();
        poseStack.translate((double)(this.width / 2), 0.0, 50.0);
        float g = 93.75F;
        poseStack.scale(93.75F, -93.75F, 93.75F);
        poseStack.translate(0.0, -1.3125, 0.0);
        BlockState blockState = this.sign.getBlockState();
        boolean bl = blockState.getBlock() instanceof StandingSignBlock;
        if (!bl) {
            poseStack.translate(0.0, -0.3125, 0.0);
        }

        boolean bl2 = this.frame / 6 % 2 == 0;
        float h = 0.6666667F;
        poseStack.pushPose();
        poseStack.scale(0.6666667F, -0.6666667F, -0.6666667F);
        MultiBufferSource.BufferSource bufferSource = this.minecraft.renderBuffers().bufferSource();
        Material material = Sheets.getSignMaterial(this.woodType);
        SignRenderer.SignModel var10002 = this.signModel;
        Objects.requireNonNull(var10002);
        VertexConsumer vertexConsumer = material.buffer(bufferSource, var10002::renderType);
        this.signModel.stick.visible = bl;
        this.signModel.root.render(poseStack, vertexConsumer, 15728880, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
        float k = 0.010416667F;
        poseStack.translate(0.0, 0.3333333432674408, 0.046666666865348816);
        poseStack.scale(0.010416667F, -0.010416667F, 0.010416667F);
        int l = this.sign.getColor().getTextColor();
        int m = this.signField.getCursorPos();
        int n = this.signField.getSelectionPos();
        int o = this.line * 10 - this.messages.length * 5;
        Matrix4f matrix4f = poseStack.last().pose();

        int p;
        String string2;
        int v;
        int w;
        for(p = 0; p < this.messages.length; ++p) {
            string2 = this.messages[p];
            if (string2 != null) {
                if (this.font.isBidirectional()) {
                    string2 = this.font.bidirectionalShaping(string2);
                }

                float q = (float)(-this.minecraft.font.width(string2) / 2);
                this.minecraft.font.drawInBatch(string2, q, (float)(p * 10 - this.messages.length * 5), l, false, matrix4f, bufferSource, false, 0, 15728880, false);
                if (p == this.line && m >= 0 && bl2) {
                    v = this.minecraft.font.width(string2.substring(0, Math.max(Math.min(m, string2.length()), 0)));
                    w = v - this.minecraft.font.width(string2) / 2;
                    if (m >= string2.length()) {
                        this.minecraft.font.drawInBatch("_", (float)w, (float)o, l, false, matrix4f, bufferSource, false, 0, 15728880, false);
                    }
                }
            }
        }

        bufferSource.endBatch();

        for(p = 0; p < this.messages.length; ++p) {
            string2 = this.messages[p];
            if (string2 != null && p == this.line && m >= 0) {
                int u = this.minecraft.font.width(string2.substring(0, Math.max(Math.min(m, string2.length()), 0)));
                v = u - this.minecraft.font.width(string2) / 2;
                if (bl2 && m < string2.length()) {
                    int var31 = o - 1;
                    int var10003 = v + 1;
                    Objects.requireNonNull(this.minecraft.font);
                    fill(poseStack, v, var31, var10003, o + 9, -16777216 | l);
                }

                if (n != m) {
                    w = Math.min(m, n);
                    int x = Math.max(m, n);
                    int y = this.minecraft.font.width(string2.substring(0, w)) - this.minecraft.font.width(string2) / 2;
                    int z = this.minecraft.font.width(string2.substring(0, x)) - this.minecraft.font.width(string2) / 2;
                    int ab = Math.min(y, z);
                    int bb = Math.max(y, z);
                    Tesselator tesselator = Tesselator.getInstance();
                    BufferBuilder bufferBuilder = tesselator.getBuilder();
                    RenderSystem.setShader(GameRenderer::getPositionColorShader);
                    RenderSystem.disableTexture();
                    RenderSystem.enableColorLogicOp();
                    RenderSystem.logicOp(GlStateManager.LogicOp.OR_REVERSE);
                    bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
                    float var32 = (float)ab;
                    Objects.requireNonNull(this.minecraft.font);
                    bufferBuilder.vertex(matrix4f, var32, (float)(o + 9), 0.0F).color(0, 0, 255, 255).endVertex();
                    var32 = (float)bb;
                    Objects.requireNonNull(this.minecraft.font);
                    bufferBuilder.vertex(matrix4f, var32, (float)(o + 9), 0.0F).color(0, 0, 255, 255).endVertex();
                    bufferBuilder.vertex(matrix4f, (float)bb, (float)o, 0.0F).color(0, 0, 255, 255).endVertex();
                    bufferBuilder.vertex(matrix4f, (float)ab, (float)o, 0.0F).color(0, 0, 255, 255).endVertex();
                    bufferBuilder.end();
                    BufferUploader.end(bufferBuilder);
                    RenderSystem.disableColorLogicOp();
                    RenderSystem.enableTexture();
                }
            }
        }

        poseStack.popPose();
        Lighting.setupFor3DItems();
        super.render(poseStack, i, j, f);
    }
}

