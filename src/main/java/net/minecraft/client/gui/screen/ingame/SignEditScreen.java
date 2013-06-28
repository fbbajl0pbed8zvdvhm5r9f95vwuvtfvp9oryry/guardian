package net.minecraft.client.gui.screen.ingame;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ClientLoopbackPlayNetworkHandler;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.network.packet.s2c.play.SignUpdateS2CPacket;
import net.minecraft.util.SharedConstants;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SignEditScreen extends Screen {
    private static final String field_1411 = SharedConstants.FONT_CHARS;
    protected String field_1410 = "Edit sign message:";
    private SignBlockEntity sign;
    private int ticksSinceOpened;
    private int currentRow;
    private ButtonWidget field_5732;

    public SignEditScreen(SignBlockEntity var1) {
        this.sign = var1;
    }

    @Override
    public void init() {
        this.buttons.clear();
        Keyboard.enableRepeatEvents(true);
        this.buttons.add(this.field_5732 = new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 120, "Done"));
        this.sign.setEditable(false);
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
        ClientLoopbackPlayNetworkHandler var1 = this.client.method_2960();
        if (var1 != null) {
            var1.sendPacket(new SignUpdateS2CPacket(this.sign.x, this.sign.y, this.sign.z, this.sign.field_560));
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

        if (var2 == 208 || var2 == 28) {
            this.currentRow = this.currentRow + 1 & 3;
        }

        if (var2 == 14 && this.sign.field_560[this.currentRow].length() > 0) {
            this.sign.field_560[this.currentRow] = this.sign.field_560[this.currentRow].substring(0, this.sign.field_560[this.currentRow].length() - 1);
        }

        if (field_1411.indexOf(var1) >= 0 && this.sign.field_560[this.currentRow].length() < 15) {
            this.sign.field_560[this.currentRow] = this.sign.field_560[this.currentRow] + var1;
        }

        if (var2 == 1) {
            this.buttonClicked(this.field_5732);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.field_1410, this.width / 2, 40, 16777215);
        GL11.glPushMatrix();
        GL11.glTranslatef(this.width / 2, 0.0F, 50.0F);
        float var4 = 93.75F;
        GL11.glScalef(-var4, -var4, -var4);
        GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
        Block var5 = this.sign.getBlock();
        if (var5 == Block.STANDING_SIGN) {
            float var6 = this.sign.getDataValue() * 360 / 16.0F;
            GL11.glRotatef(var6, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(0.0F, -1.0625F, 0.0F);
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

            GL11.glRotatef(var7, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(0.0F, -1.0625F, 0.0F);
        }

        if (this.ticksSinceOpened / 6 % 2 == 0) {
            this.sign.lineBeingEdited = this.currentRow;
        }

        BlockEntityRenderDispatcher.INSTANCE.renderBlockEntity(this.sign, -0.5, -0.75, -0.5, 0.0F);
        this.sign.lineBeingEdited = -1;
        GL11.glPopMatrix();
        super.render(var1, var2, var3);
    }
}

