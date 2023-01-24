package net.minecraft.client.gui.screens.inventory;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundRenameItemPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public class AnvilScreen extends ItemCombinerScreen<AnvilMenu> {
    private static final ResourceLocation ANVIL_LOCATION = new ResourceLocation("textures/gui/container/anvil.png");
    private static final Component TOO_EXPENSIVE_TEXT = Component.translatable("container.repair.expensive");
    private EditBox name;
    private final Player player;

    public AnvilScreen(AnvilMenu anvilMenu, Inventory inventory, Component component) {
        super(anvilMenu, inventory, component, ANVIL_LOCATION);
        this.player = inventory.player;
        this.titleLabelX = 60;
    }

    public void containerTick() {
        super.containerTick();
        this.name.tick();
    }

    protected void subInit() {
        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;
        this.name = new EditBox(this.font, i + 62, j + 24, 103, 12, Component.translatable("container.repair"));
        this.name.setCanLoseFocus(false);
        this.name.setTextColor(-1);
        this.name.setTextColorUneditable(-1);
        this.name.setBordered(false);
        this.name.setMaxLength(50);
        this.name.setResponder(this::onNameChanged);
        this.name.setValue("");
        this.addWidget(this.name);
        this.setInitialFocus(this.name);
        this.name.setEditable(false);
    }

    public void resize(Minecraft minecraft, int i, int j) {
        String string = this.name.getValue();
        this.init(minecraft, i, j);
        this.name.setValue(string);
    }

    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            this.minecraft.player.closeContainer();
        }

        return !this.name.keyPressed(i, j, k) && !this.name.canConsumeInput() ? super.keyPressed(i, j, k) : true;
    }

    private void onNameChanged(String string) {
        if (!string.isEmpty()) {
            String string2 = string;
            Slot slot = ((AnvilMenu)this.menu).getSlot(0);
            if (slot != null && slot.hasItem() && !slot.getItem().hasCustomHoverName() && string.equals(slot.getItem().getHoverName().getString())) {
                string2 = "";
            }

            ((AnvilMenu)this.menu).setItemName(string2);
            this.minecraft.player.connection.send((Packet)(new ServerboundRenameItemPacket(string2)));
        }
    }

    protected void renderLabels(PoseStack poseStack, int i, int j) {
        RenderSystem.disableBlend();
        super.renderLabels(poseStack, i, j);
        int k = ((AnvilMenu)this.menu).getCost();
        if (k > 0) {
            int l = 8453920;
            Object component3;
            if (k >= 40 && !this.minecraft.player.getAbilities().instabuild) {
                component3 = TOO_EXPENSIVE_TEXT;
                l = 16736352;
            } else if (!((AnvilMenu)this.menu).getSlot(2).hasItem()) {
                component3 = null;
            } else {
                component3 = Component.translatable("container.repair.cost", k);
                if (!((AnvilMenu)this.menu).getSlot(2).mayPickup(this.player)) {
                    l = 16736352;
                }
            }

            if (component3 != null) {
                int m = this.imageWidth - 8 - this.font.width((FormattedText)component3) - 2;
                int n = true;
                fill(poseStack, m - 2, 67, this.imageWidth - 8, 79, 1325400064);
                this.font.drawShadow(poseStack, (Component)component3, (float)m, 69.0F, l);
            }
        }

    }

    protected void renderBg(PoseStack poseStack, float f, int i, int j) {
        super.renderBg(poseStack, f, i, j);
        this.blit(poseStack, this.leftPos + 59, this.topPos + 20, 0, this.imageHeight + (((AnvilMenu)this.menu).getSlot(0).hasItem() ? 0 : 16), 110, 16);
    }

    public void renderFg(PoseStack poseStack, int i, int j, float f) {
        this.name.render(poseStack, i, j, f);
    }

    protected void renderErrorIcon(PoseStack poseStack, int i, int j) {
        if ((((AnvilMenu)this.menu).getSlot(0).hasItem() || ((AnvilMenu)this.menu).getSlot(1).hasItem()) && !((AnvilMenu)this.menu).getSlot(((AnvilMenu)this.menu).getResultSlot()).hasItem()) {
            this.blit(poseStack, i + 99, j + 45, this.imageWidth, 0, 28, 21);
        }

    }

    public void slotChanged(AbstractContainerMenu abstractContainerMenu, int i, ItemStack itemStack) {
        if (i == 0) {
            this.name.setValue(itemStack.isEmpty() ? "" : itemStack.getHoverName().getString());
            this.name.setEditable(!itemStack.isEmpty());
            this.setFocused(this.name);
        }

    }
}

