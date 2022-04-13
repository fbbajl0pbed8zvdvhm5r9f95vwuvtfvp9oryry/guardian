package net.minecraft.client.gui.screens.inventory;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.Packet;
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
    static final ResourceLocation BEACON_LOCATION = new ResourceLocation("textures/gui/container/beacon.png");
    private static final Component PRIMARY_EFFECT_LABEL = new TranslatableComponent("block.minecraft.beacon.primary");
    private static final Component SECONDARY_EFFECT_LABEL = new TranslatableComponent("block.minecraft.beacon.secondary");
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

    protected void renderLabels(PoseStack poseStack, int i, int j) {
        drawCenteredString(poseStack, this.font, PRIMARY_EFFECT_LABEL, 62, 10, 14737632);
        drawCenteredString(poseStack, this.font, SECONDARY_EFFECT_LABEL, 169, 10, 14737632);
        Iterator var4 = this.beaconButtons.iterator();

        while(var4.hasNext()) {
            BeaconButton beaconButton = (BeaconButton)var4.next();
            if (beaconButton.isShowingTooltip()) {
                beaconButton.renderToolTip(poseStack, i - this.leftPos, j - this.topPos);
                break;
            }
        }

    }

    protected void renderBg(PoseStack poseStack, float f, int i, int j) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, BEACON_LOCATION);
        int k = (this.width - this.imageWidth) / 2;
        int l = (this.height - this.imageHeight) / 2;
        this.blit(poseStack, k, l, 0, 0, this.imageWidth, this.imageHeight);
        this.itemRenderer.blitOffset = 100.0F;
        this.itemRenderer.renderAndDecorateItem(new ItemStack(Items.NETHERITE_INGOT), k + 20, l + 109);
        this.itemRenderer.renderAndDecorateItem(new ItemStack(Items.EMERALD), k + 41, l + 109);
        this.itemRenderer.renderAndDecorateItem(new ItemStack(Items.DIAMOND), k + 41 + 22, l + 109);
        this.itemRenderer.renderAndDecorateItem(new ItemStack(Items.GOLD_INGOT), k + 42 + 44, l + 109);
        this.itemRenderer.renderAndDecorateItem(new ItemStack(Items.IRON_INGOT), k + 42 + 66, l + 109);
        this.itemRenderer.blitOffset = 0.0F;
    }

    public void render(PoseStack poseStack, int i, int j, float f) {
        this.renderBackground(poseStack);
        super.render(poseStack, i, j, f);
        this.renderTooltip(poseStack, i, j);
    }

    @Environment(EnvType.CLIENT)
    interface BeaconButton {
        boolean isShowingTooltip();

        void renderToolTip(PoseStack var1, int var2, int var3);

        void updateStatus(int var1);
    }

    @Environment(EnvType.CLIENT)
    private class BeaconConfirmButton extends BeaconSpriteScreenButton {
        public BeaconConfirmButton(int i, int j) {
            super(i, j, 90, 220, CommonComponents.GUI_DONE);
        }

        public void onPress() {
            BeaconScreen.this.minecraft.getConnection().send((Packet)(new ServerboundSetBeaconPacket(Optional.ofNullable(BeaconScreen.this.primary), Optional.ofNullable(BeaconScreen.this.secondary))));
            BeaconScreen.this.minecraft.player.closeContainer();
        }

        public void updateStatus(int i) {
            this.active = ((BeaconMenu)BeaconScreen.this.menu).hasPayment() && BeaconScreen.this.primary != null;
        }
    }

    @Environment(EnvType.CLIENT)
    class BeaconCancelButton extends BeaconSpriteScreenButton {
        public BeaconCancelButton(int i, int j) {
            super(i, j, 112, 220, CommonComponents.GUI_CANCEL);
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
        private Component tooltip;

        public BeaconPowerButton(int i, int j, MobEffect mobEffect, boolean bl, int k) {
            super(i, j);
            this.isPrimary = bl;
            this.tier = k;
            this.setEffect(mobEffect);
        }

        protected void setEffect(MobEffect mobEffect) {
            this.effect = mobEffect;
            this.sprite = Minecraft.getInstance().getMobEffectTextures().get(mobEffect);
            this.tooltip = this.createEffectDescription(mobEffect);
        }

        protected MutableComponent createEffectDescription(MobEffect mobEffect) {
            return new TranslatableComponent(mobEffect.getDescriptionId());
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

        public void renderToolTip(PoseStack poseStack, int i, int j) {
            BeaconScreen.this.renderTooltip(poseStack, this.tooltip, i, j);
        }

        protected void renderIcon(PoseStack poseStack) {
            RenderSystem.setShaderTexture(0, this.sprite.atlas().location());
            blit(poseStack, this.x + 2, this.y + 2, this.getBlitOffset(), 18, 18, this.sprite);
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
            return (new TranslatableComponent(mobEffect.getDescriptionId())).append(" II");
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
    private abstract class BeaconSpriteScreenButton extends BeaconScreenButton {
        private final int iconX;
        private final int iconY;

        protected BeaconSpriteScreenButton(int i, int j, int k, int l, Component component) {
            super(i, j, component);
            this.iconX = k;
            this.iconY = l;
        }

        protected void renderIcon(PoseStack poseStack) {
            this.blit(poseStack, this.x + 2, this.y + 2, this.iconX, this.iconY, 18, 18);
        }

        public void renderToolTip(PoseStack poseStack, int i, int j) {
            BeaconScreen.this.renderTooltip(poseStack, BeaconScreen.this.title, i, j);
        }
    }

    @Environment(EnvType.CLIENT)
    private abstract static class BeaconScreenButton extends AbstractButton implements BeaconButton {
        private boolean selected;

        protected BeaconScreenButton(int i, int j) {
            super(i, j, 22, 22, TextComponent.EMPTY);
        }

        protected BeaconScreenButton(int i, int j, Component component) {
            super(i, j, 22, 22, component);
        }

        public void renderButton(PoseStack poseStack, int i, int j, float f) {
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderTexture(0, BeaconScreen.BEACON_LOCATION);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            int k = true;
            int l = 0;
            if (!this.active) {
                l += this.width * 2;
            } else if (this.selected) {
                l += this.width * 1;
            } else if (this.isHoveredOrFocused()) {
                l += this.width * 3;
            }

            this.blit(poseStack, this.x, this.y, l, 219, this.width, this.height);
            this.renderIcon(poseStack);
        }

        protected abstract void renderIcon(PoseStack var1);

        public boolean isSelected() {
            return this.selected;
        }

        public void setSelected(boolean bl) {
            this.selected = bl;
        }

        public boolean isShowingTooltip() {
            return this.isHovered;
        }

        public void updateNarration(NarrationElementOutput narrationElementOutput) {
            this.defaultButtonNarrationText(narrationElementOutput);
        }
    }
}

