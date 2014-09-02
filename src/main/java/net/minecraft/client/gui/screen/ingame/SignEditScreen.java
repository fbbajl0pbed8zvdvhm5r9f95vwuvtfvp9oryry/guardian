package net.minecraft.client.gui.screen.ingame;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.network.packet.c2s.play.UpdateSignC2SPacket;
import net.minecraft.text.LiteralText;
import net.minecraft.util.SharedConstants;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class SignEditScreen extends Screen {
    private SignBlockEntity sign;
    private int ticksSinceOpened;
    private int currentRow;
    private ButtonWidget doneButton;

    public SignEditScreen(SignBlockEntity var1) {
        this.sign = var1;
    }

    @Override
    public void init() {
        this.buttons.clear();
        Keyboard.enableRepeatEvents(true);
        this.buttons.add(this.doneButton = new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 120, I18n.translate("gui.done")));
        this.sign.setEditable(false);
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
        ClientPlayNetworkHandler var1 = this.client.getNetworkHandler();
        if (var1 != null) {
            var1.sendPacket(new UpdateSignC2SPacket(this.sign.getPos(), this.sign.text));
        }

        this.sign.setEditable(true);
    }

    @Override
    public void tick() {
        this.ticksSinceOpened++;
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 0) {
                this.sign.markDirty();
                this.client.setScreen(null);
            }
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (var2 == 200) {
            this.currentRow = this.currentRow - 1 & 3;
        }

        if (var2 == 208 || var2 == 28 || var2 == 156) {
            this.currentRow = this.currentRow + 1 & 3;
        }

        String var3 = this.sign.text[this.currentRow].asUnformattedString();
        if (var2 == 14 && var3.length() > 0) {
            var3 = var3.substring(0, var3.length() - 1);
        }

        if (SharedConstants.isValidChar(var1) && this.textRenderer.getStringWidth(var3 + var1) <= 90) {
            var3 = var3 + var1;
        }

        this.sign.text[this.currentRow] = new LiteralText(var3);
        if (var2 == 1) {
            this.buttonClicked(this.doneButton);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.translate("sign.edit"), this.width / 2, 40, 16777215);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        GlStateManager.translate(this.width / 2, 0.0F, 50.0F);
        float var4 = 93.75F;
        GlStateManager.scale(-var4, -var4, -var4);
        GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
        Block var5 = this.sign.getBlock();
        if (var5 == Blocks.STANDING_SIGN) {
            float var6 = this.sign.getDataValue() * 360 / 16.0F;
            GlStateManager.rotate(var6, 0.0F, 1.0F, 0.0F);
            GlStateManager.translate(0.0F, -1.0625F, 0.0F);
        } else {
            int var8 = this.sign.getDataValue();
            float var7 = 0.0F;
            if (var8 == 2) {
                var7 = 180.0F;
            }

            if (var8 == 4) {
                var7 = 90.0F;
            }

            if (var8 == 5) {
                var7 = -90.0F;
            }

            GlStateManager.rotate(var7, 0.0F, 1.0F, 0.0F);
            GlStateManager.translate(0.0F, -1.0625F, 0.0F);
        }

        if (this.ticksSinceOpened / 6 % 2 == 0) {
            this.sign.lineBeingEdited = this.currentRow;
        }

        BlockEntityRenderDispatcher.INSTANCE.renderBlockEntity(this.sign, -0.5, -0.75, -0.5, 0.0F);
        this.sign.lineBeingEdited = -1;
        GlStateManager.popMatrix();
        super.render(var1, var2, var3);
    }
}

