package net.minecraft.client.gui.screen.inventory.menu;

import io.netty.buffer.Unpooled;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.AnvilMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.InventoryMenuListener;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.world.World;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class AnvilScreen extends InventoryMenuScreen implements InventoryMenuListener {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/anvil.png");
    private AnvilMenu menu;
    private TextFieldWidget renameTextField;
    private PlayerInventory playerInventory;

    public AnvilScreen(PlayerInventory var1, World var2) {
        super(new AnvilMenu(var1, var2, Minecraft.getInstance().player));
        this.playerInventory = var1;
        this.menu = (AnvilMenu)this.menu;
    }

    @Override
    public void init() {
        super.init();
        Keyboard.enableRepeatEvents(true);
        int var1 = (this.width - this.backgroundWidth) / 2;
        int var2 = (this.height - this.backgroundHeight) / 2;
        this.renameTextField = new TextFieldWidget(0, this.textRenderer, var1 + 62, var2 + 24, 103, 12);
        this.renameTextField.setEditableColor(-1);
        this.renameTextField.setUneditableColor(-1);
        this.renameTextField.setHasBorder(false);
        this.renameTextField.setMaxLength(30);
        this.menu.removeListener(this);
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
        GlStateManager.disableLighting();
        GlStateManager.disableBlend();
        this.textRenderer.draw(I18n.translate("container.repair"), 60, 6, 4210752);
        if (this.menu.repairCost > 0) {
            int var3 = 8453920;
            boolean var4 = true;
            String var5 = I18n.translate("container.repair.cost", this.menu.repairCost);
            if (this.menu.repairCost >= 40 && !this.minecraft.player.abilities.creativeMode) {
                var5 = I18n.translate("container.repair.expensive");
                var3 = 16736352;
            } else if (!this.menu.getSlot(2).hasItem()) {
                var4 = false;
            } else if (!this.menu.getSlot(2).canPickUp(this.playerInventory.player)) {
                var3 = 16736352;
            }

            if (var4) {
                int var6 = 0xFF000000 | (var3 & 16579836) >> 2 | var3 & 0xFF000000;
                int var7 = this.backgroundWidth - 8 - this.textRenderer.getWidth(var5);
                byte var8 = 67;
                if (this.textRenderer.getUnicode()) {
                    fill(var7 - 3, var8 - 2, this.backgroundWidth - 7, var8 + 10, -16777216);
                    fill(var7 - 2, var8 - 1, this.backgroundWidth - 8, var8 + 9, -12895429);
                } else {
                    this.textRenderer.draw(var5, var7, var8 + 1, var6);
                    this.textRenderer.draw(var5, var7 + 1, var8, var6);
                    this.textRenderer.draw(var5, var7 + 1, var8 + 1, var6);
                }

                this.textRenderer.draw(var5, var7, var8, var3);
            }
        }

        GlStateManager.enableLighting();
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (this.renameTextField.keyPressed(var1, var2)) {
            this.sendRenameUpdates();
        } else {
            super.keyPressed(var1, var2);
        }
    }

    private void sendRenameUpdates() {
        String var1 = this.renameTextField.getText();
        InventorySlot var2 = this.menu.getSlot(0);
        if (var2 != null && var2.hasItem() && !var2.getItem().hasCustomHoverName() && var1.equals(var2.getItem().getHoverName())) {
            var1 = "";
        }

        this.menu.setItemName(var1);
        this.minecraft.player.networkHandler.sendPacket(new CustomPayloadC2SPacket("MC|ItemName", new PacketByteBuf(Unpooled.buffer()).writeString(var1)));
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        this.renameTextField.mouseClicked(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        super.render(var1, var2, var3);
        GlStateManager.disableLighting();
        GlStateManager.disableBlend();
        this.renameTextField.render();
    }

    @Override
    protected void renderMenuBackground(float var1, int var2, int var3) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int var4 = (this.width - this.backgroundWidth) / 2;
        int var5 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
        this.drawTexture(var4 + 59, var5 + 20, 0, this.backgroundHeight + (this.menu.getSlot(0).hasItem() ? 0 : 16), 110, 16);
        if ((this.menu.getSlot(0).hasItem() || this.menu.getSlot(1).hasItem()) && !this.menu.getSlot(2).hasItem()) {
            this.drawTexture(var4 + 99, var5 + 45, this.backgroundWidth, 0, 28, 21);
        }
    }

    @Override
    public void onMenuChanged(InventoryMenu var1, List var2) {
        this.onSlotChanged(var1, 0, var1.getSlot(0).getItem());
    }

    @Override
    public void onSlotChanged(InventoryMenu var1, int var2, ItemStack var3) {
        if (var2 == 0) {
            this.renameTextField.setText(var3 == null ? "" : var3.getHoverName());
            this.renameTextField.setEditable(var3 != null);
            if (var3 != null) {
                this.sendRenameUpdates();
            }
        }
    }

    @Override
    public void onDataChanged(InventoryMenu var1, int var2, int var3) {
    }

    @Override
    public void updateData(InventoryMenu var1, Inventory var2) {
    }
}

