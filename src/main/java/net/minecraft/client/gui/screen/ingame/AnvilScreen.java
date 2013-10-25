package net.minecraft.client.gui.screen.ingame;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerListener;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.apache.commons.io.Charsets;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class AnvilScreen extends HandledScreen implements ScreenHandlerListener {
    private static final Identifier TEXTURE = new Identifier("textures/gui/container/anvil.png");
    private AnvilScreenHandler anvilScreenHandler;
    private TextFieldWidget renameTextField;
    private PlayerInventory playerInventory;

    public AnvilScreen(PlayerInventory var1, World var2, int var3, int var4, int var5) {
        super(new AnvilScreenHandler(var1, var2, var3, var4, var5, MinecraftClient.getInstance().field_3805));
        this.playerInventory = var1;
        this.anvilScreenHandler = (AnvilScreenHandler)this.screenHandler;
    }

    @Override
    public void method_21947() {
        super.method_21947();
        Keyboard.enableRepeatEvents(true);
        int var1 = (this.field_22535 - this.backgroundWidth) / 2;
        int var2 = (this.field_22536 - this.backgroundHeight) / 2;
        this.renameTextField = new TextFieldWidget(this.field_22540, var1 + 62, var2 + 24, 103, 12);
        this.renameTextField.setEditableColor(-1);
        this.renameTextField.setUneditableColor(-1);
        this.renameTextField.setHasBorder(false);
        this.renameTextField.setMaxLength(40);
        this.screenHandler.removeListener(this);
        this.screenHandler.addListener(this);
    }

    @Override
    public void method_21933() {
        super.method_21933();
        Keyboard.enableRepeatEvents(false);
        this.screenHandler.removeListener(this);
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        GL11.glDisable(2896);
        GL11.glDisable(3042);
        this.field_22540.draw(I18n.translate("container.repair"), 60, 6, 4210752);
        if (this.anvilScreenHandler.repairCost > 0) {
            int var3 = 8453920;
            boolean var4 = true;
            String var5 = I18n.translate("container.repair.cost", this.anvilScreenHandler.repairCost);
            if (this.anvilScreenHandler.repairCost >= 40 && !this.field_22534.field_3805.abilities.creativeMode) {
                var5 = I18n.translate("container.repair.expensive");
                var3 = 16736352;
            } else if (!this.anvilScreenHandler.getSlot(2).hasStack()) {
                var4 = false;
            } else if (!this.anvilScreenHandler.getSlot(2).canTakeItems(this.playerInventory.player)) {
                var3 = 16736352;
            }

            if (var4) {
                int var6 = 0xFF000000 | (var3 & 16579836) >> 2 | var3 & 0xFF000000;
                int var7 = this.backgroundWidth - 8 - this.field_22540.getStringWidth(var5);
                byte var8 = 67;
                if (this.field_22540.isUnicode()) {
                    method_21878(var7 - 3, var8 - 2, this.backgroundWidth - 7, var8 + 10, -16777216);
                    method_21878(var7 - 2, var8 - 1, this.backgroundWidth - 8, var8 + 9, -12895429);
                } else {
                    this.field_22540.draw(var5, var7, var8 + 1, var6);
                    this.field_22540.draw(var5, var7 + 1, var8, var6);
                    this.field_22540.draw(var5, var7 + 1, var8 + 1, var6);
                }

                this.field_22540.draw(var5, var7, var8, var3);
            }
        }

        GL11.glEnable(2896);
    }

    @Override
    protected void method_21924(char var1, int var2) {
        if (this.renameTextField.keyPressed(var1, var2)) {
            this.sendRenameUpdates();
        } else {
            super.method_21924(var1, var2);
        }
    }

    private void sendRenameUpdates() {
        String var1 = this.renameTextField.getText();
        Slot var2 = this.anvilScreenHandler.getSlot(0);
        if (var2 != null && var2.hasStack() && !var2.getStack().hasCustomName() && var1.equals(var2.getStack().getCustomName())) {
            var1 = "";
        }

        this.anvilScreenHandler.rename(var1);
        this.field_22534.field_3805.field_1667.sendPacket(new CustomPayloadC2SPacket("MC|ItemName", var1.getBytes(Charsets.UTF_8)));
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        super.method_21926(var1, var2, var3);
        this.renameTextField.mouseClicked(var1, var2, var3);
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        super.method_21925(var1, var2, var3);
        GL11.glDisable(2896);
        GL11.glDisable(3042);
        this.renameTextField.render();
    }

    @Override
    protected void drawBackground(float var1, int var2, int var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.field_22534.getTextureManager().bindTexture(TEXTURE);
        int var4 = (this.field_22535 - this.backgroundWidth) / 2;
        int var5 = (this.field_22536 - this.backgroundHeight) / 2;
        this.method_21883(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
        this.method_21883(var4 + 59, var5 + 20, 0, this.backgroundHeight + (this.anvilScreenHandler.getSlot(0).hasStack() ? 0 : 16), 110, 16);
        if ((this.anvilScreenHandler.getSlot(0).hasStack() || this.anvilScreenHandler.getSlot(1).hasStack()) && !this.anvilScreenHandler.getSlot(2).hasStack()) {
            this.method_21883(var4 + 99, var5 + 45, this.backgroundWidth, 0, 28, 21);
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
                this.sendRenameUpdates();
            }
        }
    }

    @Override
    public void onScreenHandlerPropertyUpdate(ScreenHandler var1, int var2, int var3) {
    }
}

