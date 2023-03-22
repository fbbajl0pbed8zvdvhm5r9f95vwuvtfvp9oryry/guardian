package net.minecraft.client.gui.screen.ingame;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractSignBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.WoodType;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SignText;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.SelectionManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.network.packet.c2s.play.UpdateSignC2SPacket;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public abstract class AbstractSignEditScreen extends Screen {
    private final SignBlockEntity blockEntity;
    private SignText text;
    private final String[] messages;
    private final boolean front;
    protected final WoodType signType;
    private int ticksSinceOpened;
    private int currentRow;
    @Nullable
    private SelectionManager selectionManager;

    public AbstractSignEditScreen(SignBlockEntity blockEntity, boolean front, boolean filtered) {
        this(blockEntity, front, filtered, Text.translatable("sign.edit"));
    }

    public AbstractSignEditScreen(SignBlockEntity blockEntity, boolean front, boolean filtered, Text title) {
        super(title);
        this.blockEntity = blockEntity;
        this.text = blockEntity.getText(front);
        this.front = front;
        this.signType = AbstractSignBlock.getWoodType(blockEntity.getCachedState().getBlock());
        this.messages = IntStream.range(0, 4).mapToObj(line -> this.text.getMessage(line, filtered)).map(Text::getString).toArray(String[]::new);
    }

    @Override
    protected void init() {
        this.addDrawableChild(
            ButtonWidget.builder(ScreenTexts.DONE, button -> this.finishEditing()).dimensions(this.width / 2 - 100, this.height / 4 + 144, 200, 20).build()
        );
        this.selectionManager = new SelectionManager(
            () -> this.messages[this.currentRow],
            this::setCurrentRowMessage,
            SelectionManager.makeClipboardGetter(this.client),
            SelectionManager.makeClipboardSetter(this.client),
            string -> this.client.textRenderer.getWidth(string) <= this.blockEntity.getMaxTextWidth()
        );
    }

    @Override
    public void tick() {
        this.ticksSinceOpened++;
        if (!this.canEdit()) {
            this.finishEditing();
        }
    }

    private boolean canEdit() {
        return this.client == null
            || this.client.player == null
            || !this.blockEntity.getType().supports(this.blockEntity.getCachedState())
            || !this.blockEntity.isPlayerTooFarToEdit(this.client.player.getUuid());
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_UP) {
            this.currentRow = this.currentRow - 1 & 3;
            this.selectionManager.putCursorAtEnd();
            return true;
        } else if (keyCode == GLFW.GLFW_KEY_DOWN || keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            this.currentRow = this.currentRow + 1 & 3;
            this.selectionManager.putCursorAtEnd();
            return true;
        } else {
            return this.selectionManager.handleSpecialKey(keyCode) ? true : super.keyPressed(keyCode, scanCode, modifiers);
        }
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        this.selectionManager.insert(chr);
        return true;
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        DiffuseLighting.disableGuiDepthLighting();
        this.renderBackground(matrices);
        drawCenteredTextWithShadow(matrices, this.textRenderer, this.title, this.width / 2, 40, 16777215);
        this.renderSign(matrices);
        DiffuseLighting.enableGuiDepthLighting();
        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        this.finishEditing();
    }

    @Override
    public void removed() {
        ClientPlayNetworkHandler clientPlayNetworkHandler = this.client.getNetworkHandler();
        if (clientPlayNetworkHandler != null) {
            clientPlayNetworkHandler.sendPacket(
                new UpdateSignC2SPacket(this.blockEntity.getPos(), this.front, this.messages[0], this.messages[1], this.messages[2], this.messages[3])
            );
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    protected abstract void renderSignBackground(MatrixStack matrices, VertexConsumerProvider.Immediate vertexConsumers, BlockState state);

    protected abstract Vector3f getTextScale();

    protected void translateForRender(MatrixStack matrices, BlockState state) {
        matrices.translate(this.width / 2.0F, 90.0F, 50.0F);
    }

    private void renderSign(MatrixStack matrices) {
        VertexConsumerProvider.Immediate immediate = this.client.getBufferBuilders().getEntityVertexConsumers();
        BlockState blockState = this.blockEntity.getCachedState();
        matrices.push();
        this.translateForRender(matrices, blockState);
        matrices.push();
        this.renderSignBackground(matrices, immediate, blockState);
        matrices.pop();
        this.renderSignText(matrices, immediate);
        matrices.pop();
    }

    private void renderSignText(MatrixStack matrices, VertexConsumerProvider.Immediate vertexConsumers) {
        matrices.translate(0.0F, 0.0F, 4.0F);
        Vector3f vector3f = this.getTextScale();
        matrices.scale(vector3f.x(), vector3f.y(), vector3f.z());
        int i = this.text.getColor().getSignColor();
        boolean bl = this.ticksSinceOpened / 6 % 2 == 0;
        int j = this.selectionManager.getSelectionStart();
        int k = this.selectionManager.getSelectionEnd();
        int l = 4 * this.blockEntity.getTextLineHeight() / 2;
        int m = this.currentRow * this.blockEntity.getTextLineHeight() - l;
        Matrix4f matrix4f = matrices.peek().getPositionMatrix();

        for (int n = 0; n < this.messages.length; n++) {
            String string = this.messages[n];
            if (string != null) {
                if (this.textRenderer.isRightToLeft()) {
                    string = this.textRenderer.mirror(string);
                }

                float f = -this.client.textRenderer.getWidth(string) / 2;
                this.client
                    .textRenderer
                    .draw(
                        string,
                        f,
                        n * this.blockEntity.getTextLineHeight() - l,
                        i,
                        false,
                        matrix4f,
                        vertexConsumers,
                        TextRenderer.TextLayerType.NORMAL,
                        0,
                        15728880,
                        false
                    );
                if (n == this.currentRow && j >= 0 && bl) {
                    int o = this.client.textRenderer.getWidth(string.substring(0, Math.max(Math.min(j, string.length()), 0)));
                    int p = o - this.client.textRenderer.getWidth(string) / 2;
                    if (j >= string.length()) {
                        this.client.textRenderer.draw("_", p, m, i, false, matrix4f, vertexConsumers, TextRenderer.TextLayerType.NORMAL, 0, 15728880, false);
                    }
                }
            }
        }

        vertexConsumers.draw();

        for (int q = 0; q < this.messages.length; q++) {
            String string2 = this.messages[q];
            if (string2 != null && q == this.currentRow && j >= 0) {
                int r = this.client.textRenderer.getWidth(string2.substring(0, Math.max(Math.min(j, string2.length()), 0)));
                int s = r - this.client.textRenderer.getWidth(string2) / 2;
                if (bl && j < string2.length()) {
                    fill(matrices, s, m - 1, s + 1, m + this.blockEntity.getTextLineHeight(), 0xFF000000 | i);
                }

                if (k != j) {
                    int t = Math.min(j, k);
                    int u = Math.max(j, k);
                    int v = this.client.textRenderer.getWidth(string2.substring(0, t)) - this.client.textRenderer.getWidth(string2) / 2;
                    int w = this.client.textRenderer.getWidth(string2.substring(0, u)) - this.client.textRenderer.getWidth(string2) / 2;
                    int x = Math.min(v, w);
                    int y = Math.max(v, w);
                    RenderSystem.enableColorLogicOp();
                    RenderSystem.logicOp(GlStateManager.LogicOp.OR_REVERSE);
                    fill(matrices, x, m, y, m + this.blockEntity.getTextLineHeight(), -16776961);
                    RenderSystem.disableColorLogicOp();
                }
            }
        }
    }

    private void setCurrentRowMessage(String message) {
        this.messages[this.currentRow] = message;
        this.text = this.text.withMessage(this.currentRow, Text.literal(message));
        this.blockEntity.setText(this.text, this.front);
    }

    private void finishEditing() {
        this.client.setScreen(null);
    }
}

