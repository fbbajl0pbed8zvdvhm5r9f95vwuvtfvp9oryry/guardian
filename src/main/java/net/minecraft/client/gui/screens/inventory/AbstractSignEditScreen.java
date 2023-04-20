package net.minecraft.client.gui.screens.inventory;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.font.TextFieldHelper;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public abstract class AbstractSignEditScreen extends Screen {
    private final SignBlockEntity sign;
    private SignText text;
    private final String[] messages;
    private final boolean isFrontText;
    protected final WoodType woodType;
    private int frame;
    private int line;
    @Nullable
    private TextFieldHelper signField;

    public AbstractSignEditScreen(SignBlockEntity signBlockEntity, boolean bl, boolean bl2) {
        this(signBlockEntity, bl, bl2, Component.translatable("sign.edit"));
    }

    public AbstractSignEditScreen(SignBlockEntity signBlockEntity, boolean bl, boolean bl2, Component component) {
        super(component);
        this.sign = signBlockEntity;
        this.text = signBlockEntity.getText(bl);
        this.isFrontText = bl;
        this.woodType = SignBlock.getWoodType(signBlockEntity.getBlockState().getBlock());
        this.messages = (String[])IntStream.range(0, 4).mapToObj((i) -> {
            return this.text.getMessage(i, bl2);
        }).map(Component::getString).toArray((i) -> {
            return new String[i];
        });
    }

    protected void init() {
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, (button) -> {
            this.onDone();
        }).bounds(this.width / 2 - 100, this.height / 4 + 144, 200, 20).build());
        this.signField = new TextFieldHelper(() -> {
            return this.messages[this.line];
        }, this::setMessage, TextFieldHelper.createClipboardGetter(this.minecraft), TextFieldHelper.createClipboardSetter(this.minecraft), (string) -> {
            return this.minecraft.font.width(string) <= this.sign.getMaxTextLineWidth();
        });
    }

    public void tick() {
        ++this.frame;
        if (!this.isValid()) {
            this.onDone();
        }

    }

    private boolean isValid() {
        return this.minecraft == null || this.minecraft.player == null || !this.sign.getType().isValid(this.sign.getBlockState()) || !this.sign.playerIsTooFarAwayToEdit(this.minecraft.player.getUUID());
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

    public boolean charTyped(char c, int i) {
        this.signField.charTyped(c);
        return true;
    }

    public void render(GuiGraphics guiGraphics, int i, int j, float f) {
        Lighting.setupForFlatItems();
        this.renderBackground(guiGraphics);
        guiGraphics.drawCenteredString(this.font, (Component)this.title, this.width / 2, 40, 16777215);
        this.renderSign(guiGraphics);
        Lighting.setupFor3DItems();
        super.render(guiGraphics, i, j, f);
    }

    public void onClose() {
        this.onDone();
    }

    public void removed() {
        ClientPacketListener clientPacketListener = this.minecraft.getConnection();
        if (clientPacketListener != null) {
            clientPacketListener.send((Packet)(new ServerboundSignUpdatePacket(this.sign.getBlockPos(), this.isFrontText, this.messages[0], this.messages[1], this.messages[2], this.messages[3])));
        }

    }

    public boolean isPauseScreen() {
        return false;
    }

    protected abstract void renderSignBackground(GuiGraphics var1, BlockState var2);

    protected abstract Vector3f getSignTextScale();

    protected void offsetSign(GuiGraphics guiGraphics, BlockState blockState) {
        guiGraphics.pose().translate((float)this.width / 2.0F, 90.0F, 50.0F);
    }

    private void renderSign(GuiGraphics guiGraphics) {
        BlockState blockState = this.sign.getBlockState();
        guiGraphics.pose().pushPose();
        this.offsetSign(guiGraphics, blockState);
        guiGraphics.pose().pushPose();
        this.renderSignBackground(guiGraphics, blockState);
        guiGraphics.pose().popPose();
        this.renderSignText(guiGraphics);
        guiGraphics.pose().popPose();
    }

    private void renderSignText(GuiGraphics guiGraphics) {
        guiGraphics.pose().translate(0.0F, 0.0F, 4.0F);
        Vector3f vector3f = this.getSignTextScale();
        guiGraphics.pose().scale(vector3f.x(), vector3f.y(), vector3f.z());
        int i = this.text.getColor().getTextColor();
        boolean bl = this.frame / 6 % 2 == 0;
        int j = this.signField.getCursorPos();
        int k = this.signField.getSelectionPos();
        int l = 4 * this.sign.getTextLineHeight() / 2;
        int m = this.line * this.sign.getTextLineHeight() - l;

        int n;
        String string2;
        int s;
        int t;
        int u;
        for(n = 0; n < this.messages.length; ++n) {
            string2 = this.messages[n];
            if (string2 != null) {
                if (this.font.isBidirectional()) {
                    string2 = this.font.bidirectionalShaping(string2);
                }

                s = -this.font.width(string2) / 2;
                guiGraphics.drawString(this.font, string2, s, n * this.sign.getTextLineHeight() - l, i, false);
                if (n == this.line && j >= 0 && bl) {
                    t = this.font.width(string2.substring(0, Math.max(Math.min(j, string2.length()), 0)));
                    u = t - this.font.width(string2) / 2;
                    if (j >= string2.length()) {
                        guiGraphics.drawString(this.font, "_", u, m, i, false);
                    }
                }
            }
        }

        for(n = 0; n < this.messages.length; ++n) {
            string2 = this.messages[n];
            if (string2 != null && n == this.line && j >= 0) {
                s = this.font.width(string2.substring(0, Math.max(Math.min(j, string2.length()), 0)));
                t = s - this.font.width(string2) / 2;
                if (bl && j < string2.length()) {
                    guiGraphics.fill(t, m - 1, t + 1, m + this.sign.getTextLineHeight(), -16777216 | i);
                }

                if (k != j) {
                    u = Math.min(j, k);
                    int v = Math.max(j, k);
                    int w = this.font.width(string2.substring(0, u)) - this.font.width(string2) / 2;
                    int x = this.font.width(string2.substring(0, v)) - this.font.width(string2) / 2;
                    int y = Math.min(w, x);
                    int z = Math.max(w, x);
                    RenderSystem.enableColorLogicOp();
                    RenderSystem.logicOp(GlStateManager.LogicOp.OR_REVERSE);
                    guiGraphics.fill(y, m, z, m + this.sign.getTextLineHeight(), -16776961);
                    RenderSystem.disableColorLogicOp();
                }
            }
        }

    }

    private void setMessage(String string) {
        this.messages[this.line] = string;
        this.text = this.text.setMessage(this.line, Component.literal(string));
        this.sign.setText(this.text, this.isFrontText);
    }

    private void onDone() {
        this.minecraft.setScreen((Screen)null);
    }
}

