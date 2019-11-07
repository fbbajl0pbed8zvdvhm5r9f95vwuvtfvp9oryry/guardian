package net.minecraft.client.gui.screens.inventory;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ComponentRenderUtils;
import net.minecraft.client.gui.font.TextFieldHelper;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public class SignEditScreen extends Screen {
    private final SignRenderer.SignModel signModel = new SignRenderer.SignModel();
    private final SignBlockEntity sign;
    private int frame;
    private int line;
    private TextFieldHelper signField;

    public SignEditScreen(SignBlockEntity signBlockEntity) {
        super(new TranslatableComponent("sign.edit", new Object[0]));
        this.sign = signBlockEntity;
    }

    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.addButton(new Button(this.width / 2 - 100, this.height / 4 + 120, 200, 20, I18n.get("gui.done"), (button) -> {
            this.onDone();
        }));
        this.sign.setEditable(false);
        this.signField = new TextFieldHelper(this.minecraft, () -> {
            return this.sign.getMessage(this.line).getString();
        }, (string) -> {
            this.sign.setMessage(this.line, new TextComponent(string));
        }, 90);
    }

    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
        ClientPacketListener clientPacketListener = this.minecraft.getConnection();
        if (clientPacketListener != null) {
            clientPacketListener.send((Packet)(new ServerboundSignUpdatePacket(this.sign.getBlockPos(), this.sign.getMessage(0), this.sign.getMessage(1), this.sign.getMessage(2), this.sign.getMessage(3))));
        }

        this.sign.setEditable(true);
    }

    public void tick() {
        ++this.frame;
        if (!this.sign.getType().isValid(this.sign.getBlockState().getBlock())) {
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
            this.signField.setEnd();
            return true;
        } else if (i != 264 && i != 257 && i != 335) {
            return this.signField.keyPressed(i) ? true : super.keyPressed(i, j, k);
        } else {
            this.line = this.line + 1 & 3;
            this.signField.setEnd();
            return true;
        }
    }

    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.font, this.title.getColoredString(), this.width / 2, 40, 16777215);
        PoseStack poseStack = new PoseStack();
        poseStack.pushPose();
        poseStack.translate((double)(this.width / 2), 0.0, 50.0);
        float g = 93.75F;
        poseStack.scale(-93.75F, -93.75F, -93.75F);
        poseStack.mulPose(Vector3f.YP.rotationDegrees(180.0F));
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
        TextureAtlasSprite textureAtlasSprite = this.minecraft.getTextureAtlas().getSprite(SignRenderer.getTexture(blockState.getBlock()));
        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.cutout());
        this.signModel.sign.render(poseStack, vertexConsumer, 15728880, OverlayTexture.NO_OVERLAY, textureAtlasSprite);
        if (bl) {
            this.signModel.stick.render(poseStack, vertexConsumer, 15728880, OverlayTexture.NO_OVERLAY, textureAtlasSprite);
        }

        poseStack.popPose();
        float k = 0.010416667F;
        poseStack.translate(0.0, 0.3333333432674408, 0.046666666865348816);
        poseStack.scale(0.010416667F, -0.010416667F, 0.010416667F);
        int l = this.sign.getColor().getTextColor();
        String[] strings = new String[4];

        for(int m = 0; m < strings.length; ++m) {
            strings[m] = this.sign.getRenderMessage(m, (component) -> {
                List<Component> list = ComponentRenderUtils.wrapComponents(component, 90, this.minecraft.font, false, true);
                return list.isEmpty() ? "" : ((Component)list.get(0)).getColoredString();
            });
        }

        Matrix4f matrix4f = poseStack.last().pose();
        int n = this.signField.getCursorPos();
        int o = this.signField.getSelectionPos();
        int p = this.minecraft.font.isBidirectional() ? -1 : 1;
        int q = this.line * 10 - this.sign.messages.length * 5;

        int v;
        String string2;
        int x;
        int y;
        for(v = 0; v < strings.length; ++v) {
            string2 = strings[v];
            if (string2 != null) {
                float s = (float)(-this.minecraft.font.width(string2) / 2);
                this.minecraft.font.drawInBatch(string2, s, (float)(v * 10 - this.sign.messages.length * 5), l, false, matrix4f, bufferSource, false, 0, 15728880);
                if (v == this.line && n >= 0 && bl2) {
                    x = this.minecraft.font.width(string2.substring(0, Math.max(Math.min(n, string2.length()), 0)));
                    y = (x - this.minecraft.font.width(string2) / 2) * p;
                    if (n >= string2.length()) {
                        this.minecraft.font.drawInBatch("_", (float)y, (float)q, l, false, matrix4f, bufferSource, false, 0, 15728880);
                    }
                }
            }
        }

        bufferSource.endBatch();

        for(v = 0; v < strings.length; ++v) {
            string2 = strings[v];
            if (string2 != null && v == this.line && n >= 0) {
                int w = this.minecraft.font.width(string2.substring(0, Math.max(Math.min(n, string2.length()), 0)));
                x = (w - this.minecraft.font.width(string2) / 2) * p;
                if (bl2 && n < string2.length()) {
                    int var10002 = q - 1;
                    int var10003 = x + 1;
                    this.minecraft.font.getClass();
                    fill(matrix4f, x, var10002, var10003, q + 9, -16777216 | l);
                }

                if (o != n) {
                    y = Math.min(n, o);
                    int z = Math.max(n, o);
                    int ab = (this.minecraft.font.width(string2.substring(0, y)) - this.minecraft.font.width(string2) / 2) * p;
                    int bb = (this.minecraft.font.width(string2.substring(0, z)) - this.minecraft.font.width(string2) / 2) * p;
                    int cb = Math.min(ab, bb);
                    int db = Math.max(ab, bb);
                    Tesselator tesselator = Tesselator.getInstance();
                    BufferBuilder bufferBuilder = tesselator.getBuilder();
                    RenderSystem.disableTexture();
                    RenderSystem.enableColorLogicOp();
                    RenderSystem.logicOp(GlStateManager.LogicOp.OR_REVERSE);
                    bufferBuilder.begin(7, DefaultVertexFormat.POSITION_COLOR);
                    float var34 = (float)cb;
                    this.minecraft.font.getClass();
                    bufferBuilder.vertex(matrix4f, var34, (float)(q + 9), 0.0F).color(0, 0, 255, 255).endVertex();
                    var34 = (float)db;
                    this.minecraft.font.getClass();
                    bufferBuilder.vertex(matrix4f, var34, (float)(q + 9), 0.0F).color(0, 0, 255, 255).endVertex();
                    bufferBuilder.vertex(matrix4f, (float)db, (float)q, 0.0F).color(0, 0, 255, 255).endVertex();
                    bufferBuilder.vertex(matrix4f, (float)cb, (float)q, 0.0F).color(0, 0, 255, 255).endVertex();
                    bufferBuilder.end();
                    BufferUploader.end(bufferBuilder);
                    RenderSystem.disableColorLogicOp();
                    RenderSystem.enableTexture();
                }
            }
        }

        poseStack.popPose();
        super.render(i, j, f);
    }
}

