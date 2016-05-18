package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.packet.c2s.play.SignUpdateC2SPacket;
import net.minecraft.text.LiteralText;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class SignEditScreen extends Screen {
    private final SignBlockEntity sign;
    private int ticks;
    private int row;
    private ButtonWidget doneButton;

    public SignEditScreen(SignBlockEntity signBlockEntity) {
        this.sign = signBlockEntity;
    }

    @Override
    public void init() {
        this.buttons.clear();
        Keyboard.enableRepeatEvents(true);
        this.doneButton = this.addButton(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 120, I18n.translate("gui.done")));
        this.sign.setEditable(false);
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
        ClientPlayNetworkHandler clientPlayNetworkHandler = this.minecraft.getNetworkHandler();
        if (clientPlayNetworkHandler != null) {
            clientPlayNetworkHandler.sendPacket(new SignUpdateC2SPacket(this.sign.getPos(), this.sign.lines));
        }

        this.sign.setEditable(true);
    }

    @Override
    public void tick() {
        this.ticks++;
    }

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        if (buttonWidget.active) {
            if (buttonWidget.id == 0) {
                this.sign.markDirty();
                this.minecraft.openScreen(null);
            }
        }
    }

    @Override
    protected void keyPressed(char c, int i) {
        if (i == 200) {
            this.row = this.row - 1 & 3;
        }

        if (i == 208 || i == 28 || i == 156) {
            this.row = this.row + 1 & 3;
        }

        String string = this.sign.lines[this.row].getString();
        if (i == 14 && !string.isEmpty()) {
            string = string.substring(0, string.length() - 1);
        }

        if (SharedConstants.isValidChatChar(c) && this.textRenderer.getWidth(string + c) <= 90) {
            string = string + c;
        }

        this.sign.lines[this.row] = new LiteralText(string);
        if (i == 1) {
            this.buttonClicked(this.doneButton);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.translate("sign.edit"), this.width / 2, 40, 16777215);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        GlStateManager.translatef(this.width / 2, 0.0F, 50.0F);
        float g = 93.75F;
        GlStateManager.scalef(-93.75F, -93.75F, -93.75F);
        GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
        Block block = this.sign.getBlock();
        if (block == Blocks.STANDING_SIGN) {
            float h = this.sign.getBlockMetadata() * 360 / 16.0F;
            GlStateManager.rotatef(h, 0.0F, 1.0F, 0.0F);
            GlStateManager.translatef(0.0F, -1.0625F, 0.0F);
        } else {
            int k = this.sign.getBlockMetadata();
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

            GlStateManager.rotatef(l, 0.0F, 1.0F, 0.0F);
            GlStateManager.translatef(0.0F, -1.0625F, 0.0F);
        }

        if (this.ticks / 6 % 2 == 0) {
            this.sign.currentRow = this.row;
        }

        BlockEntityRenderDispatcher.INSTANCE.render(this.sign, -0.5, -0.75, -0.5, 0.0F);
        this.sign.currentRow = -1;
        GlStateManager.popMatrix();
        super.render(i, j, f);
    }
}

