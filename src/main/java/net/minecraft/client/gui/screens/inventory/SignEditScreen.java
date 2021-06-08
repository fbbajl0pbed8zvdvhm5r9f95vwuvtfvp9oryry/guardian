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
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;

@Environment(EnvType.CLIENT)
public class SignEditScreen extends Screen {
    /**
     * Reference to the sign object.
     */
    private final SignBlockEntity sign;
    /**
     * Counts the number of screen updates.
     */
    private int frame;
    /**
     * The index of the line that is being edited.
     */
    private int line;
    private TextFieldHelper signField;
    private WoodType woodType;
    private SignRenderer.SignModel signModel;
    private final String[] messages;

    public SignEditScreen(SignBlockEntity signBlockEntity, boolean isTextFilteringEnabled) {
        super(new TranslatableComponent("sign.edit"));
        this.messages = IntStream.range(0, 4)
            .mapToObj(i -> signBlockEntity.getMessage(i, isTextFilteringEnabled))
            .map(Component::getString)
            .toArray(String[]::new);
        this.sign = signBlockEntity;
    }

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.addRenderableWidget(new Button(this.width / 2 - 100, this.height / 4 + 120, 200, 20, CommonComponents.GUI_DONE, button -> this.onDone()));
        this.sign.setEditable(false);
        this.signField = new TextFieldHelper(
            () -> this.messages[this.line],
            string -> {
                this.messages[this.line] = string;
                this.sign.setMessage(this.line, new TextComponent(string));
            },
            TextFieldHelper.createClipboardGetter(this.minecraft),
            TextFieldHelper.createClipboardSetter(this.minecraft),
            string -> this.minecraft.font.width(string) <= 90
        );
        BlockState blockState = this.sign.getBlockState();
        this.woodType = SignRenderer.getWoodType(blockState.getBlock());
        this.signModel = SignRenderer.createSignModel(this.minecraft.getEntityModels(), this.woodType);
    }

    @Override
    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
        ClientPacketListener clientPacketListener = this.minecraft.getConnection();
        if (clientPacketListener != null) {
            clientPacketListener.send(
                new ServerboundSignUpdatePacket(this.sign.getBlockPos(), this.messages[0], this.messages[1], this.messages[2], this.messages[3])
            );
        }

        this.sign.setEditable(true);
    }

    @Override
    public void tick() {
        this.frame++;
        if (!this.sign.getType().isValid(this.sign.getBlockState())) {
            this.onDone();
        }
    }

    private void onDone() {
        this.sign.setChanged();
        this.minecraft.setScreen(null);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        this.signField.charTyped(codePoint);
        return true;
    }

    @Override
    public void onClose() {
        this.onDone();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 265) {
            this.line = this.line - 1 & 3;
            this.signField.setCursorToEnd();
            return true;
        } else if (keyCode == 264 || keyCode == 257 || keyCode == 335) {
            this.line = this.line + 1 & 3;
            this.signField.setCursorToEnd();
            return true;
        } else {
            return this.signField.keyPressed(keyCode) ? true : super.keyPressed(keyCode, scanCode, modifiers);
        }
    }

    @Override
    public void render(PoseStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        Lighting.setupForFlatItems();
        this.renderBackground(matrixStack);
        drawCenteredString(matrixStack, this.font, this.title, this.width / 2, 40, 16777215);
        matrixStack.pushPose();
        matrixStack.translate(this.width / 2, 0.0, 50.0);
        float f = 93.75F;
        matrixStack.scale(93.75F, -93.75F, 93.75F);
        matrixStack.translate(0.0, -1.3125, 0.0);
        BlockState blockState = this.sign.getBlockState();
        boolean bl = blockState.getBlock() instanceof StandingSignBlock;
        if (!bl) {
            matrixStack.translate(0.0, -0.3125, 0.0);
        }

        boolean bl2 = this.frame / 6 % 2 == 0;
        float g = 0.6666667F;
        matrixStack.pushPose();
        matrixStack.scale(0.6666667F, -0.6666667F, -0.6666667F);
        MultiBufferSource.BufferSource bufferSource = this.minecraft.renderBuffers().bufferSource();
        Material material = Sheets.getSignMaterial(this.woodType);
        VertexConsumer vertexConsumer = material.buffer(bufferSource, this.signModel::renderType);
        this.signModel.stick.visible = bl;
        this.signModel.root.render(matrixStack, vertexConsumer, 15728880, OverlayTexture.NO_OVERLAY);
        matrixStack.popPose();
        float h = 0.010416667F;
        matrixStack.translate(0.0, 0.33333334F, 0.046666667F);
        matrixStack.scale(0.010416667F, -0.010416667F, 0.010416667F);
        int i = this.sign.getColor().getTextColor();
        int j = this.signField.getCursorPos();
        int k = this.signField.getSelectionPos();
        int l = this.line * 10 - this.messages.length * 5;
        Matrix4f matrix4f = matrixStack.last().pose();

        for (int m = 0; m < this.messages.length; m++) {
            String string = this.messages[m];
            if (string != null) {
                if (this.font.isBidirectional()) {
                    string = this.font.bidirectionalShaping(string);
                }

                float n = -this.minecraft.font.width(string) / 2;
                this.minecraft.font.drawInBatch(string, n, m * 10 - this.messages.length * 5, i, false, matrix4f, bufferSource, false, 0, 15728880, false);
                if (m == this.line && j >= 0 && bl2) {
                    int o = this.minecraft.font.width(string.substring(0, Math.max(Math.min(j, string.length()), 0)));
                    int p = o - this.minecraft.font.width(string) / 2;
                    if (j >= string.length()) {
                        this.minecraft.font.drawInBatch("_", p, l, i, false, matrix4f, bufferSource, false, 0, 15728880, false);
                    }
                }
            }
        }

        bufferSource.endBatch();

        for (int q = 0; q < this.messages.length; q++) {
            String string2 = this.messages[q];
            if (string2 != null && q == this.line && j >= 0) {
                int r = this.minecraft.font.width(string2.substring(0, Math.max(Math.min(j, string2.length()), 0)));
                int s = r - this.minecraft.font.width(string2) / 2;
                if (bl2 && j < string2.length()) {
                    fill(matrixStack, s, l - 1, s + 1, l + 9, 0xFF000000 | i);
                }

                if (k != j) {
                    int t = Math.min(j, k);
                    int u = Math.max(j, k);
                    int v = this.minecraft.font.width(string2.substring(0, t)) - this.minecraft.font.width(string2) / 2;
                    int w = this.minecraft.font.width(string2.substring(0, u)) - this.minecraft.font.width(string2) / 2;
                    int x = Math.min(v, w);
                    int y = Math.max(v, w);
                    Tesselator tesselator = Tesselator.getInstance();
                    BufferBuilder bufferBuilder = tesselator.getBuilder();
                    RenderSystem.setShader(GameRenderer::getPositionColorShader);
                    RenderSystem.disableTexture();
                    RenderSystem.enableColorLogicOp();
                    RenderSystem.logicOp(GlStateManager.LogicOp.OR_REVERSE);
                    bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
                    bufferBuilder.vertex(matrix4f, x, l + 9, 0.0F).color(0, 0, 255, 255).endVertex();
                    bufferBuilder.vertex(matrix4f, y, l + 9, 0.0F).color(0, 0, 255, 255).endVertex();
                    bufferBuilder.vertex(matrix4f, y, l, 0.0F).color(0, 0, 255, 255).endVertex();
                    bufferBuilder.vertex(matrix4f, x, l, 0.0F).color(0, 0, 255, 255).endVertex();
                    bufferBuilder.end();
                    BufferUploader.end(bufferBuilder);
                    RenderSystem.disableColorLogicOp();
                    RenderSystem.enableTexture();
                }
            }
        }

        matrixStack.popPose();
        Lighting.setupFor3DItems();
        super.render(matrixStack, mouseX, mouseY, partialTicks);
    }
}

