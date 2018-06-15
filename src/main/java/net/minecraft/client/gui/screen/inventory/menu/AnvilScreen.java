package net.minecraft.client.gui.screen.inventory.menu;

import io.netty.buffer.Unpooled;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiEventListener;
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
import net.minecraft.util.DefaultedList;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class AnvilScreen extends InventoryMenuScreen implements InventoryMenuListener {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/anvil.png");
    private final AnvilMenu menu;
    private TextFieldWidget renameTextField;
    private final PlayerInventory playerInventory;

    public AnvilScreen(PlayerInventory playerInventory, World world) {
        super(new AnvilMenu(playerInventory, world, Minecraft.getInstance().player));
        this.playerInventory = playerInventory;
        this.menu = (AnvilMenu)this.menu;
    }

    @Override
    public GuiEventListener getFocused() {
        return this.renameTextField.isFocused() ? this.renameTextField : null;
    }

    @Override
    protected void init() {
        super.init();
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        int i = (this.width - this.backgroundWidth) / 2;
        int j = (this.height - this.backgroundHeight) / 2;
        this.renameTextField = new TextFieldWidget(0, this.textRenderer, i + 62, j + 24, 103, 12);
        this.renameTextField.setEditableColor(-1);
        this.renameTextField.setUneditableColor(-1);
        this.renameTextField.setHasBorder(false);
        this.renameTextField.setMaxLength(35);
        this.renameTextField.setResponder(this::m_00929504);
        this.children.add(this.renameTextField);
        this.menu.removeListener(this);
        this.menu.addListener(this);
    }

    @Override
    public void resize(Minecraft minecraft, int i, int j) {
        String string = this.renameTextField.getText();
        this.init(minecraft, i, j);
        this.renameTextField.setText(string);
    }

    @Override
    public void removed() {
        super.removed();
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
        this.menu.removeListener(this);
    }

    @Override
    protected void renderLabels(int i, int j) {
        GlStateManager.disableLighting();
        GlStateManager.disableBlend();
        this.textRenderer.draw(I18n.translate("container.repair"), 60, 6, 4210752);
        if (this.menu.repairCost > 0) {
            int k = 8453920;
            boolean bl = true;
            String string = I18n.translate("container.repair.cost", this.menu.repairCost);
            if (this.menu.repairCost >= 40 && !this.minecraft.player.abilities.creativeMode) {
                string = I18n.translate("container.repair.expensive");
                k = 16736352;
            } else if (!this.menu.getSlot(2).hasItem()) {
                bl = false;
            } else if (!this.menu.getSlot(2).canPickUp(this.playerInventory.player)) {
                k = 16736352;
            }

            if (bl) {
                int l = 0xFF000000 | (k & 16579836) >> 2 | k & 0xFF000000;
                int m = this.backgroundWidth - 8 - this.textRenderer.getWidth(string);
                int n = 67;
                if (this.textRenderer.getUnicode()) {
                    fill(m - 3, 65, this.backgroundWidth - 7, 77, -16777216);
                    fill(m - 2, 66, this.backgroundWidth - 8, 76, -12895429);
                } else {
                    this.textRenderer.draw(string, m, 68, l);
                    this.textRenderer.draw(string, m + 1, 67, l);
                    this.textRenderer.draw(string, m + 1, 68, l);
                }

                this.textRenderer.draw(string, m, 67, k);
            }
        }

        GlStateManager.enableLighting();
    }

    private void m_00929504(int i, String string) {
        if (!string.isEmpty()) {
            String string2 = string;
            InventorySlot inventorySlot = this.menu.getSlot(0);
            if (inventorySlot != null
                && inventorySlot.hasItem()
                && !inventorySlot.getItem().hasCustomHoverName()
                && string2.equals(inventorySlot.getItem().getHoverName().getString())) {
                string2 = "";
            }

            this.menu.setItemName(string2);
            this.minecraft
                .player
                .networkHandler
                .sendPacket(new CustomPayloadC2SPacket("MC|ItemName", new PacketByteBuf(Unpooled.buffer()).writeString(string2)));
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        super.render(i, j, f);
        this.renderTooltip(i, j);
        GlStateManager.disableLighting();
        GlStateManager.disableBlend();
        this.renameTextField.render(i, j, f);
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int k = (this.width - this.backgroundWidth) / 2;
        int l = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(k, l, 0, 0, this.backgroundWidth, this.backgroundHeight);
        this.drawTexture(k + 59, l + 20, 0, this.backgroundHeight + (this.menu.getSlot(0).hasItem() ? 0 : 16), 110, 16);
        if ((this.menu.getSlot(0).hasItem() || this.menu.getSlot(1).hasItem()) && !this.menu.getSlot(2).hasItem()) {
            this.drawTexture(k + 99, l + 45, this.backgroundWidth, 0, 28, 21);
        }
    }

    @Override
    public void onMenuChanged(InventoryMenu inventoryMenu, DefaultedList<ItemStack> defaultedList) {
        this.onSlotChanged(inventoryMenu, 0, inventoryMenu.getSlot(0).getItem());
    }

    @Override
    public void onSlotChanged(InventoryMenu inventoryMenu, int i, ItemStack itemStack) {
        if (i == 0) {
            this.renameTextField.setText(itemStack.isEmpty() ? "" : itemStack.getHoverName().getString());
            this.renameTextField.setEditable(!itemStack.isEmpty());
        }
    }

    @Override
    public void onDataChanged(InventoryMenu inventoryMenu, int i, int j) {
    }

    @Override
    public void updateData(InventoryMenu inventoryMenu, Inventory inventory) {
    }
}

