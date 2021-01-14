package net.minecraft.client.gui.screens.inventory;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundSetBeaconPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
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
    private static final Component PRIMARY_EFFECT_LABEL = new TranslatableComponent("block.minecraft.beacon.primary");
    private static final Component SECONDARY_EFFECT_LABEL = new TranslatableComponent("block.minecraft.beacon.secondary");
    private BeaconScreen.BeaconConfirmButton confirmButton;
    private boolean initPowerButtons;
    private MobEffect primary;
    private MobEffect secondary;

    public BeaconScreen(final BeaconMenu beaconMenu, Inventory playerInventory, Component title) {
        super(beaconMenu, playerInventory, title);
        this.imageWidth = 230;
        this.imageHeight = 219;
        beaconMenu.addSlotListener(new ContainerListener() {
            @Override
            public void refreshContainer(AbstractContainerMenu containerToSend, NonNullList<ItemStack> itemsList) {
            }

            /**
             * Sends the contents of an inventory slot to the client-side Container. This doesn't have to match the actual contents of that slot.
             */
            @Override
            public void slotChanged(AbstractContainerMenu containerToSend, int slotInd, ItemStack stack) {
            }

            @Override
            public void setContainerData(AbstractContainerMenu container, int varToUpdate, int newValue) {
                BeaconScreen.this.primary = beaconMenu.getPrimaryEffect();
                BeaconScreen.this.secondary = beaconMenu.getSecondaryEffect();
                BeaconScreen.this.initPowerButtons = true;
            }
        });
    }

    @Override
    protected void init() {
        super.init();
        this.confirmButton = this.addButton(new BeaconScreen.BeaconConfirmButton(this.leftPos + 164, this.topPos + 107));
        this.addButton(new BeaconScreen.BeaconCancelButton(this.leftPos + 190, this.topPos + 107));
        this.initPowerButtons = true;
        this.confirmButton.active = false;
    }

    @Override
    public void tick() {
        super.tick();
        int i = this.menu.getLevels();
        if (this.initPowerButtons && i >= 0) {
            this.initPowerButtons = false;

            for (int j = 0; j <= 2; j++) {
                int k = BeaconBlockEntity.BEACON_EFFECTS[j].length;
                int l = k * 22 + (k - 1) * 2;

                for (int m = 0; m < k; m++) {
                    MobEffect mobEffect = BeaconBlockEntity.BEACON_EFFECTS[j][m];
                    BeaconScreen.BeaconPowerButton beaconPowerButton = new BeaconScreen.BeaconPowerButton(
                        this.leftPos + 76 + m * 24 - l / 2, this.topPos + 22 + j * 25, mobEffect, true
                    );
                    this.addButton(beaconPowerButton);
                    if (j >= i) {
                        beaconPowerButton.active = false;
                    } else if (mobEffect == this.primary) {
                        beaconPowerButton.setSelected(true);
                    }
                }
            }

            int n = 3;
            int o = BeaconBlockEntity.BEACON_EFFECTS[3].length + 1;
            int p = o * 22 + (o - 1) * 2;

            for (int q = 0; q < o - 1; q++) {
                MobEffect mobEffect2 = BeaconBlockEntity.BEACON_EFFECTS[3][q];
                BeaconScreen.BeaconPowerButton beaconPowerButton2 = new BeaconScreen.BeaconPowerButton(
                    this.leftPos + 167 + q * 24 - p / 2, this.topPos + 47, mobEffect2, false
                );
                this.addButton(beaconPowerButton2);
                if (3 >= i) {
                    beaconPowerButton2.active = false;
                } else if (mobEffect2 == this.secondary) {
                    beaconPowerButton2.setSelected(true);
                }
            }

            if (this.primary != null) {
                BeaconScreen.BeaconPowerButton beaconPowerButton3 = new BeaconScreen.BeaconPowerButton(
                    this.leftPos + 167 + (o - 1) * 24 - p / 2, this.topPos + 47, this.primary, false
                );
                this.addButton(beaconPowerButton3);
                if (3 >= i) {
                    beaconPowerButton3.active = false;
                } else if (this.primary == this.secondary) {
                    beaconPowerButton3.setSelected(true);
                }
            }
        }

        this.confirmButton.active = this.menu.hasPayment() && this.primary != null;
    }

    @Override
    protected void renderLabels(PoseStack matrixStack, int x, int y) {
        drawCenteredString(matrixStack, this.font, PRIMARY_EFFECT_LABEL, 62, 10, 14737632);
        drawCenteredString(matrixStack, this.font, SECONDARY_EFFECT_LABEL, 169, 10, 14737632);

        for (AbstractWidget abstractWidget : this.buttons) {
            if (abstractWidget.isHovered()) {
                abstractWidget.renderToolTip(matrixStack, x - this.leftPos, y - this.topPos);
                break;
            }
        }
    }

    @Override
    protected void renderBg(PoseStack matrixStack, float partialTicks, int x, int y) {
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(BEACON_LOCATION);
        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;
        this.blit(matrixStack, i, j, 0, 0, this.imageWidth, this.imageHeight);
        this.itemRenderer.blitOffset = 100.0F;
        this.itemRenderer.renderAndDecorateItem(new ItemStack(Items.NETHERITE_INGOT), i + 20, j + 109);
        this.itemRenderer.renderAndDecorateItem(new ItemStack(Items.EMERALD), i + 41, j + 109);
        this.itemRenderer.renderAndDecorateItem(new ItemStack(Items.DIAMOND), i + 41 + 22, j + 109);
        this.itemRenderer.renderAndDecorateItem(new ItemStack(Items.GOLD_INGOT), i + 42 + 44, j + 109);
        this.itemRenderer.renderAndDecorateItem(new ItemStack(Items.IRON_INGOT), i + 42 + 66, j + 109);
        this.itemRenderer.blitOffset = 0.0F;
    }

    @Override
    public void render(PoseStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(matrixStack);
        super.render(matrixStack, mouseX, mouseY, partialTicks);
        this.renderTooltip(matrixStack, mouseX, mouseY);
    }

    @Environment(EnvType.CLIENT)
    class BeaconCancelButton extends BeaconScreen.BeaconSpriteScreenButton {
        public BeaconCancelButton(int x, int y) {
            super(x, y, 112, 220);
        }

        @Override
        public void onPress() {
            BeaconScreen.this.minecraft
                .player
                .connection
                .send(new ServerboundContainerClosePacket(BeaconScreen.this.minecraft.player.containerMenu.containerId));
            BeaconScreen.this.minecraft.setScreen(null);
        }

        @Override
        public void renderToolTip(PoseStack poseStack, int mouseX, int mouseY) {
            BeaconScreen.this.renderTooltip(poseStack, CommonComponents.GUI_CANCEL, mouseX, mouseY);
        }
    }

    @Environment(EnvType.CLIENT)
    class BeaconConfirmButton extends BeaconScreen.BeaconSpriteScreenButton {
        public BeaconConfirmButton(int x, int y) {
            super(x, y, 90, 220);
        }

        @Override
        public void onPress() {
            BeaconScreen.this.minecraft
                .getConnection()
                .send(new ServerboundSetBeaconPacket(MobEffect.getId(BeaconScreen.this.primary), MobEffect.getId(BeaconScreen.this.secondary)));
            BeaconScreen.this.minecraft
                .player
                .connection
                .send(new ServerboundContainerClosePacket(BeaconScreen.this.minecraft.player.containerMenu.containerId));
            BeaconScreen.this.minecraft.setScreen(null);
        }

        @Override
        public void renderToolTip(PoseStack poseStack, int mouseX, int mouseY) {
            BeaconScreen.this.renderTooltip(poseStack, CommonComponents.GUI_DONE, mouseX, mouseY);
        }
    }

    @Environment(EnvType.CLIENT)
    class BeaconPowerButton extends BeaconScreen.BeaconScreenButton {
        private final MobEffect effect;
        private final TextureAtlasSprite sprite;
        private final boolean isPrimary;
        private final Component tooltip;

        public BeaconPowerButton(int i, int j, MobEffect mobEffect, boolean bl) {
            super(i, j);
            this.effect = mobEffect;
            this.sprite = Minecraft.getInstance().getMobEffectTextures().get(mobEffect);
            this.isPrimary = bl;
            this.tooltip = this.createTooltip(mobEffect, bl);
        }

        private Component createTooltip(MobEffect mobEffect, boolean bl) {
            MutableComponent mutableComponent = new TranslatableComponent(mobEffect.getDescriptionId());
            if (!bl && mobEffect != MobEffects.REGENERATION) {
                mutableComponent.append(" II");
            }

            return mutableComponent;
        }

        @Override
        public void onPress() {
            if (!this.isSelected()) {
                if (this.isPrimary) {
                    BeaconScreen.this.primary = this.effect;
                } else {
                    BeaconScreen.this.secondary = this.effect;
                }

                BeaconScreen.this.buttons.clear();
                BeaconScreen.this.children.clear();
                BeaconScreen.this.init();
                BeaconScreen.this.tick();
            }
        }

        @Override
        public void renderToolTip(PoseStack matrixStack, int mouseX, int mouseY) {
            BeaconScreen.this.renderTooltip(matrixStack, this.tooltip, mouseX, mouseY);
        }

        @Override
        protected void renderIcon(PoseStack poseStack) {
            Minecraft.getInstance().getTextureManager().bind(this.sprite.atlas().location());
            blit(poseStack, this.x + 2, this.y + 2, this.getBlitOffset(), 18, 18, this.sprite);
        }
    }

    @Environment(EnvType.CLIENT)
    abstract static class BeaconScreenButton extends AbstractButton {
        private boolean selected;

        protected BeaconScreenButton(int x, int y) {
            super(x, y, 22, 22, TextComponent.EMPTY);
        }

        @Override
        public void renderButton(PoseStack matrixStack, int mouseX, int mouseY, float partialTicks) {
            Minecraft.getInstance().getTextureManager().bind(BeaconScreen.BEACON_LOCATION);
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            int i = 219;
            int j = 0;
            if (!this.active) {
                j += this.width * 2;
            } else if (this.selected) {
                j += this.width * 1;
            } else if (this.isHovered()) {
                j += this.width * 3;
            }

            this.blit(matrixStack, this.x, this.y, j, 219, this.width, this.height);
            this.renderIcon(matrixStack);
        }

        protected abstract void renderIcon(PoseStack poseStack);

        public boolean isSelected() {
            return this.selected;
        }

        public void setSelected(boolean selected) {
            this.selected = selected;
        }
    }

    @Environment(EnvType.CLIENT)
    abstract static class BeaconSpriteScreenButton extends BeaconScreen.BeaconScreenButton {
        private final int iconX;
        private final int iconY;

        protected BeaconSpriteScreenButton(int i, int j, int k, int l) {
            super(i, j);
            this.iconX = k;
            this.iconY = l;
        }

        @Override
        protected void renderIcon(PoseStack poseStack) {
            this.blit(poseStack, this.x + 2, this.y + 2, this.iconX, this.iconY, 18, 18);
        }
    }
}

