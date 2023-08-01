package net.minecraft.client.gui.screens.inventory;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ServerboundSetBeaconPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;

@Environment(EnvType.CLIENT)
public class BeaconScreen extends AbstractContainerScreen<BeaconMenu> {
    private static final ResourceLocation BEACON_LOCATION = new ResourceLocation("textures/gui/container/beacon.png");
    static final ResourceLocation BUTTON_DISABLED_SPRITE = new ResourceLocation("container/beacon/button_disabled");
    static final ResourceLocation BUTTON_SELECTED_SPRITE = new ResourceLocation("container/beacon/button_selected");
    static final ResourceLocation BUTTON_HIGHLIGHTED_SPRITE = new ResourceLocation("container/beacon/button_highlighted");
    static final ResourceLocation BUTTON_SPRITE = new ResourceLocation("container/beacon/button");
    static final ResourceLocation CONFIRM_SPRITE = new ResourceLocation("container/beacon/confirm");
    static final ResourceLocation CANCEL_SPRITE = new ResourceLocation("container/beacon/cancel");
    private static final Component PRIMARY_EFFECT_LABEL = Component.translatable("block.minecraft.beacon.primary");
    private static final Component SECONDARY_EFFECT_LABEL = Component.translatable("block.minecraft.beacon.secondary");
    private final List<BeaconButton> beaconButtons = Lists.newArrayList();
    @Nullable
    MobEffect primary;
    @Nullable
    MobEffect secondary;

    public BeaconScreen(final BeaconMenu beaconMenu, Inventory inventory, Component component) {
        super(beaconMenu, inventory, component);
        this.imageWidth = 230;
        this.imageHeight = 219;
        beaconMenu.addSlotListener(new ContainerListener() {
            public void slotChanged(AbstractContainerMenu abstractContainerMenu, int i, ItemStack itemStack) {
            }

            public void dataChanged(AbstractContainerMenu abstractContainerMenu, int i, int j) {
                BeaconScreen.this.primary = beaconMenu.getPrimaryEffect();
                BeaconScreen.this.secondary = beaconMenu.getSecondaryEffect();
            }
        });
    }

    private <T extends AbstractWidget & BeaconButton> void addBeaconButton(T abstractWidget) {
        this.addRenderableWidget(abstractWidget);
        this.beaconButtons.add((BeaconButton)abstractWidget);
    }

    protected void init() {
        super.init();
        this.beaconButtons.clear();
        this.addBeaconButton(new BeaconConfirmButton(this.leftPos + 164, this.topPos + 107));
        this.addBeaconButton(new BeaconCancelButton(this.leftPos + 190, this.topPos + 107));

        int n;
        int o;
        int p;
        MobEffect mobEffect2;
        BeaconPowerButton beaconPowerButton2;
        for(int i = 0; i <= 2; ++i) {
            n = BeaconBlockEntity.BEACON_EFFECTS[i].length;
            o = n * 22 + (n - 1) * 2;

            for(p = 0; p < n; ++p) {
                mobEffect2 = BeaconBlockEntity.BEACON_EFFECTS[i][p];
                beaconPowerButton2 = new BeaconPowerButton(this.leftPos + 76 + p * 24 - o / 2, this.topPos + 22 + i * 25, mobEffect2, true, i);
                beaconPowerButton2.active = false;
                this.addBeaconButton(beaconPowerButton2);
            }
        }

        int m = true;
        n = BeaconBlockEntity.BEACON_EFFECTS[3].length + 1;
        o = n * 22 + (n - 1) * 2;

        for(p = 0; p < n - 1; ++p) {
            mobEffect2 = BeaconBlockEntity.BEACON_EFFECTS[3][p];
            beaconPowerButton2 = new BeaconPowerButton(this.leftPos + 167 + p * 24 - o / 2, this.topPos + 47, mobEffect2, false, 3);
            beaconPowerButton2.active = false;
            this.addBeaconButton(beaconPowerButton2);
        }

        BeaconPowerButton beaconPowerButton3 = new BeaconUpgradePowerButton(this.leftPos + 167 + (n - 1) * 24 - o / 2, this.topPos + 47, BeaconBlockEntity.BEACON_EFFECTS[0][0]);
        beaconPowerButton3.visible = false;
        this.addBeaconButton(beaconPowerButton3);
    }

    public void containerTick() {
        super.containerTick();
        this.updateButtons();
    }

    void updateButtons() {
        int i = ((BeaconMenu)this.menu).getLevels();
        this.beaconButtons.forEach((beaconButton) -> {
            beaconButton.updateStatus(i);
        });
    }

    protected void renderLabels(GuiGraphics guiGraphics, int i, int j) {
        guiGraphics.drawCenteredString(this.font, (Component)PRIMARY_EFFECT_LABEL, 62, 10, 14737632);
        guiGraphics.drawCenteredString(this.font, (Component)SECONDARY_EFFECT_LABEL, 169, 10, 14737632);
    }

    protected void renderBg(GuiGraphics guiGraphics, float f, int i, int j) {
        int k = (this.width - this.imageWidth) / 2;
        int l = (this.height - this.imageHeight) / 2;
        guiGraphics.blit(BEACON_LOCATION, k, l, 0, 0, this.imageWidth, this.imageHeight);
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0.0F, 0.0F, 100.0F);
        guiGraphics.renderItem(new ItemStack(Items.NETHERITE_INGOT), k + 20, l + 109);
        guiGraphics.renderItem(new ItemStack(Items.EMERALD), k + 41, l + 109);
        guiGraphics.renderItem(new ItemStack(Items.DIAMOND), k + 41 + 22, l + 109);
        guiGraphics.renderItem(new ItemStack(Items.GOLD_INGOT), k + 42 + 44, l + 109);
        guiGraphics.renderItem(new ItemStack(Items.IRON_INGOT), k + 42 + 66, l + 109);
        guiGraphics.pose().popPose();
    }

    public void render(GuiGraphics guiGraphics, int i, int j, float f) {
        super.render(guiGraphics, i, j, f);
        this.renderTooltip(guiGraphics, i, j);
    }

    @Environment(EnvType.CLIENT)
    interface BeaconButton {
        void updateStatus(int var1);
    }

    @Environment(EnvType.CLIENT)
    private class BeaconConfirmButton extends BeaconSpriteScreenButton {
        public BeaconConfirmButton(int i, int j) {
            super(i, j, BeaconScreen.CONFIRM_SPRITE, CommonComponents.GUI_DONE);
        }

        public void onPress() {
            BeaconScreen.this.minecraft.getConnection().send(new ServerboundSetBeaconPacket(Optional.ofNullable(BeaconScreen.this.primary), Optional.ofNullable(BeaconScreen.this.secondary)));
            BeaconScreen.this.minecraft.player.closeContainer();
        }

        public void updateStatus(int i) {
            this.active = ((BeaconMenu)BeaconScreen.this.menu).hasPayment() && BeaconScreen.this.primary != null;
        }
    }

    @Environment(EnvType.CLIENT)
    class BeaconCancelButton extends BeaconSpriteScreenButton {
        public BeaconCancelButton(int i, int j) {
            super(i, j, BeaconScreen.CANCEL_SPRITE, CommonComponents.GUI_CANCEL);
        }

        public void onPress() {
            BeaconScreen.this.minecraft.player.closeContainer();
        }

        public void updateStatus(int i) {
        }
    }

    @Environment(EnvType.CLIENT)
    private class BeaconPowerButton extends BeaconScreenButton {
        private final boolean isPrimary;
        protected final int tier;
        private MobEffect effect;
        private TextureAtlasSprite sprite;

        public BeaconPowerButton(int i, int j, MobEffect mobEffect, boolean bl, int k) {
            super(i, j);
            this.isPrimary = bl;
            this.tier = k;
            this.setEffect(mobEffect);
        }

        protected void setEffect(MobEffect mobEffect) {
            this.effect = mobEffect;
            this.sprite = Minecraft.getInstance().getMobEffectTextures().get(mobEffect);
            this.setTooltip(Tooltip.create(this.createEffectDescription(mobEffect), (Component)null));
        }

        protected MutableComponent createEffectDescription(MobEffect mobEffect) {
            return Component.translatable(mobEffect.getDescriptionId());
        }

        public void onPress() {
            if (!this.isSelected()) {
                if (this.isPrimary) {
                    BeaconScreen.this.primary = this.effect;
                } else {
                    BeaconScreen.this.secondary = this.effect;
                }

                BeaconScreen.this.updateButtons();
            }
        }

        protected void renderIcon(GuiGraphics guiGraphics) {
            guiGraphics.blit(this.getX() + 2, this.getY() + 2, 0, 18, 18, this.sprite);
        }

        public void updateStatus(int i) {
            this.active = this.tier < i;
            this.setSelected(this.effect == (this.isPrimary ? BeaconScreen.this.primary : BeaconScreen.this.secondary));
        }

        protected MutableComponent createNarrationMessage() {
            return this.createEffectDescription(this.effect);
        }
    }

    @Environment(EnvType.CLIENT)
    class BeaconUpgradePowerButton extends BeaconPowerButton {
        public BeaconUpgradePowerButton(int i, int j, MobEffect mobEffect) {
            super(i, j, mobEffect, false, 3);
        }

        protected MutableComponent createEffectDescription(MobEffect mobEffect) {
            return Component.translatable(mobEffect.getDescriptionId()).append(" II");
        }

        public void updateStatus(int i) {
            if (BeaconScreen.this.primary != null) {
                this.visible = true;
                this.setEffect(BeaconScreen.this.primary);
                super.updateStatus(i);
            } else {
                this.visible = false;
            }

        }
    }

    @Environment(EnvType.CLIENT)
    private abstract static class BeaconSpriteScreenButton extends BeaconScreenButton {
        private final ResourceLocation sprite;

        protected BeaconSpriteScreenButton(int i, int j, ResourceLocation resourceLocation, Component component) {
            super(i, j, component);
            this.sprite = resourceLocation;
        }

        protected void renderIcon(GuiGraphics guiGraphics) {
            guiGraphics.blitSprite(this.sprite, this.getX() + 2, this.getY() + 2, 18, 18);
        }
    }

    @Environment(EnvType.CLIENT)
    private abstract static class BeaconScreenButton extends AbstractButton implements BeaconButton {
        private boolean selected;

        protected BeaconScreenButton(int i, int j) {
            super(i, j, 22, 22, CommonComponents.EMPTY);
        }

        protected BeaconScreenButton(int i, int j, Component component) {
            super(i, j, 22, 22, component);
        }

        public void renderWidget(GuiGraphics guiGraphics, int i, int j, float f) {
            ResourceLocation resourceLocation4;
            if (!this.active) {
                resourceLocation4 = BeaconScreen.BUTTON_DISABLED_SPRITE;
            } else if (this.selected) {
                resourceLocation4 = BeaconScreen.BUTTON_SELECTED_SPRITE;
            } else if (this.isHoveredOrFocused()) {
                resourceLocation4 = BeaconScreen.BUTTON_HIGHLIGHTED_SPRITE;
            } else {
                resourceLocation4 = BeaconScreen.BUTTON_SPRITE;
            }

            guiGraphics.blitSprite(resourceLocation4, this.getX(), this.getY(), this.width, this.height);
            this.renderIcon(guiGraphics);
        }

        protected abstract void renderIcon(GuiGraphics var1);

        public boolean isSelected() {
            return this.selected;
        }

        public void setSelected(boolean bl) {
            this.selected = bl;
        }

        public void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
            this.defaultButtonNarrationText(narrationElementOutput);
        }
    }
}

