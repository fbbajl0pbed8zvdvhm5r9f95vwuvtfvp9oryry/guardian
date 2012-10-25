package net.minecraft.client.gui.screen.ingame;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerListener;
import net.minecraft.util.CommonI18n;
import net.minecraft.world.World;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class AnvilScreen extends HandledScreen implements ScreenHandlerListener {
    private AnvilScreenHandler anvilScreenHandler;
    private TextFieldWidget renameTextField;
    private PlayerInventory playerInventory;

    public AnvilScreen(PlayerInventory var1, World var2, int var3, int var4, int var5) {
        super(new AnvilScreenHandler(var1, var2, var3, var4, var5, Minecraft.getMinecraft().playerEntity));
        this.playerInventory = var1;
        this.anvilScreenHandler = (AnvilScreenHandler)this.screenHandler;
    }

    @Override
    public void init() {
        super.init();
        Keyboard.enableRepeatEvents(true);
        int var1 = (this.width - this.backgroundWidth) / 2;
        int var2 = (this.height - this.backgroundHeight) / 2;
        this.renameTextField = new TextFieldWidget(this.textRenderer, var1 + 62, var2 + 24, 103, 12);
        this.renameTextField.setEditableColor(-1);
        this.renameTextField.setUneditableColor(-1);
        this.renameTextField.setHasBorder(false);
        this.renameTextField.setMaxLength(30);
        this.screenHandler.removeListener(this);
        this.screenHandler.addListener(this);
    }

    @Override
    public void removed() {
        super.removed();
        Keyboard.enableRepeatEvents(false);
        this.screenHandler.removeListener(this);
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        GL11.glDisable(2896);
        this.textRenderer.method_4247(CommonI18n.translate("container.repair"), 60, 6, 4210752);
        if (this.anvilScreenHandler.repairCost > 0) {
            int var3 = 8453920;
            boolean var4 = true;
            String var5 = CommonI18n.translate("container.repair.cost", this.anvilScreenHandler.repairCost);
            if (this.anvilScreenHandler.repairCost >= 40 && !this.mc.playerEntity.abilities.creativeMode) {
                var5 = CommonI18n.translate("container.repair.expensive");
                var3 = 16736352;
            } else if (!this.anvilScreenHandler.getSlot(2).hasStack()) {
                var4 = false;
            } else if (!this.anvilScreenHandler.getSlot(2).canTakeItems(this.playerInventory.player)) {
                var3 = 16736352;
            }

            if (var4) {
                int var6 = 0xFF000000 | (var3 & 16579836) >> 2 | var3 & 0xFF000000;
                int var7 = this.backgroundWidth - 8 - this.textRenderer.getStringWidth(var5);
                byte var8 = 67;
                if (this.textRenderer.isUnicode()) {
                    fill(var7 - 3, var8 - 2, this.backgroundWidth - 7, var8 + 10, -16777216);
                    fill(var7 - 2, var8 - 1, this.backgroundWidth - 8, var8 + 9, -12895429);
                } else {
                    this.textRenderer.method_4247(var5, var7, var8 + 1, var6);
                    this.textRenderer.method_4247(var5, var7 + 1, var8, var6);
                    this.textRenderer.method_4247(var5, var7 + 1, var8 + 1, var6);
                }

                this.textRenderer.method_4247(var5, var7, var8, var3);
            }
        }

        GL11.glEnable(2896);
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (this.renameTextField.keyPressed(var1, var2)) {
            this.anvilScreenHandler.rename(this.renameTextField.getText());
            this.mc.playerEntity.field_1667.sendPacket(new CustomPayloadC2SPacket("MC|ItemName", this.renameTextField.getText().getBytes()));
        } else {
            super.keyPressed(var1, var2);
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        this.renameTextField.mouseClicked(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        super.render(var1, var2, var3);
        GL11.glDisable(2896);
        this.renameTextField.render();
    }

    @Override
    protected void drawBackground(float var1, int var2, int var3) {
        int var4 = this.mc.textureManager.getTextureFromPath("/gui/repair.png");
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.textureManager.bindTexture(var4);
        int var5 = (this.width - this.backgroundWidth) / 2;
        int var6 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var5, var6, 0, 0, this.backgroundWidth, this.backgroundHeight);
        this.drawTexture(var5 + 59, var6 + 20, 0, this.backgroundHeight + (this.anvilScreenHandler.getSlot(0).hasStack() ? 0 : 16), 110, 16);
        if ((this.anvilScreenHandler.getSlot(0).hasStack() || this.anvilScreenHandler.getSlot(1).hasStack()) && !this.anvilScreenHandler.getSlot(2).hasStack()) {
            this.drawTexture(var5 + 99, var6 + 45, this.backgroundWidth, 0, 28, 21);
        }
    }

    @Override
    public void updateScreenHandler(ScreenHandler var1, List var2) {
        this.onScreenHandlerSlotUpdate(var1, 0, var1.getSlot(0).getStack());
    }

    @Override
    public void onScreenHandlerSlotUpdate(ScreenHandler var1, int var2, ItemStack var3) {
        if (var2 == 0) {
            this.renameTextField.setText(var3 == null ? "" : var3.getCustomName());
            this.renameTextField.setEditable(var3 != null);
            if (var3 != null) {
                this.anvilScreenHandler.rename(this.renameTextField.getText());
                this.mc.playerEntity.field_1667.sendPacket(new CustomPayloadC2SPacket("MC|ItemName", this.renameTextField.getText().getBytes()));
            }
        }
    }

    @Override
    public void onScreenHandlerPropertyUpdate(ScreenHandler var1, int var2, int var3) {
    }
}

