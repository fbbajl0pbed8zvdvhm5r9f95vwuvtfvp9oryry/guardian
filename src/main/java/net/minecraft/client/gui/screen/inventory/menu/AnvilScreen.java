package net.minecraft.client.gui.screen.inventory.menu;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.mob.player.PlayerInventory;
import net.minecraft.inventory.menu.AnvilMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.InventoryMenuListener;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.network.packet.CustomPayloadPacket;
import net.minecraft.world.World;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class AnvilScreen extends InventoryMenuScreen implements InventoryMenuListener {
    private AnvilMenu menu;
    private TextFieldWidget renameTextField;
    private boolean f_38277443 = false;

    public AnvilScreen(PlayerInventory var1, World var2, int var3, int var4, int var5) {
        super(new AnvilMenu(var1, var2, var3, var4, var5));
        this.menu = (AnvilMenu)this.menu;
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
        this.menu.addListener(this);
    }

    @Override
    public void removed() {
        super.removed();
        Keyboard.enableRepeatEvents(false);
        this.menu.removeListener(this);
    }

    @Override
    protected void renderLabels(int var1, int var2) {
        this.textRenderer.draw(I18n.translate("container.repair"), 60, 6, 4210752);
        this.textRenderer.draw(I18n.translate("container.inventory"), 8, this.backgroundHeight - 96 + 2, 4210752);
        if (this.menu.repairCost > 0) {
            String var3 = this.menu.repairCost + " levels";
            if (this.menu.repairCost >= 40) {
                var3 = I18n.translate("container.repair.expensive");
            }

            this.textRenderer.draw(var3, this.backgroundWidth - 5 - this.textRenderer.getWidth(var3), 67, 6307904);
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (this.renameTextField.keyPressed(var1, var2)) {
            this.f_38277443 = true;
            this.menu.setItemName(this.renameTextField.getText());
            this.minecraft.player.networkHandler.sendPacket(new CustomPayloadPacket("MC|ItemName", this.renameTextField.getText().getBytes()));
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
        this.renameTextField.render();
    }

    @Override
    protected void renderMenuBackground(float var1, int var2, int var3) {
        int var4 = this.minecraft.textureManager.load("/gui/repair.png");
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.textureManager.bind(var4);
        int var5 = (this.width - this.backgroundWidth) / 2;
        int var6 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var5, var6, 0, 0, this.backgroundWidth, this.backgroundHeight);
        this.drawTexture(var5 + 59, var6 + 20, 0, this.backgroundHeight + (this.menu.getSlot(0).hasItem() ? 0 : 16), 110, 16);
    }

    @Override
    public void onMenuChanged(InventoryMenu var1, List var2) {
        this.onSlotChanged(var1, 2, var1.getSlot(0).getItem());
    }

    @Override
    public void onSlotChanged(InventoryMenu var1, int var2, ItemStack var3) {
        if (var2 == 2) {
            if (!this.f_38277443) {
                this.renameTextField.setText(var3 == null ? "" : var3.getHoverName());
            }

            this.renameTextField.setEditable(var3 != null);
        }
    }

    @Override
    public void onDataChanged(InventoryMenu var1, int var2, int var3) {
    }
}

