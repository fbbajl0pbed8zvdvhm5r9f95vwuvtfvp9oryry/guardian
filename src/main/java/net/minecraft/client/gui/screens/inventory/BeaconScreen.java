package net.minecraft.client.gui.screens.inventory;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Iterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.Packet;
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
    private BeaconConfirmButton confirmButton;
    private boolean initPowerButtons;
    private MobEffect primary;
    private MobEffect secondary;

    public BeaconScreen(final BeaconMenu beaconMenu, Inventory inventory, Component component) {
        super(beaconMenu, inventory, component);
        this.imageWidth = 230;
        this.imageHeight = 219;
        beaconMenu.addSlotListener(new ContainerListener() {
            public void refreshContainer(AbstractContainerMenu abstractContainerMenu, NonNullList<ItemStack> nonNullList) {
            }

            public void slotChanged(AbstractContainerMenu abstractContainerMenu, int i, ItemStack itemStack) {
            }

            public void setContainerData(AbstractContainerMenu abstractContainerMenu, int i, int j) {
                BeaconScreen.this.primary = beaconMenu.getPrimaryEffect();
                BeaconScreen.this.secondary = beaconMenu.getSecondaryEffect();
                BeaconScreen.this.initPowerButtons = true;
            }
        });
    }

    protected void init() {
        super.init();
        this.confirmButton = (BeaconConfirmButton)this.addButton(new BeaconConfirmButton(this.leftPos + 164, this.topPos + 107));
        this.addButton(new BeaconCancelButton(this.leftPos + 190, this.topPos + 107));
        this.initPowerButtons = true;
        this.confirmButton.active = false;
    }

    public void tick() {
        super.tick();
        int i = ((BeaconMenu)this.menu).getLevels();
        if (this.initPowerButtons && i >= 0) {
            this.initPowerButtons = false;

            int o;
            int p;
            int q;
            MobEffect mobEffect2;
            BeaconPowerButton beaconPowerButton2;
            for(int j = 0; j <= 2; ++j) {
                o = BeaconBlockEntity.BEACON_EFFECTS[j].length;
                p = o * 22 + (o - 1) * 2;

                for(q = 0; q < o; ++q) {
                    mobEffect2 = BeaconBlockEntity.BEACON_EFFECTS[j][q];
                    beaconPowerButton2 = new BeaconPowerButton(this.leftPos + 76 + q * 24 - p / 2, this.topPos + 22 + j * 25, mobEffect2, true);
                    this.addButton(beaconPowerButton2);
                    if (j >= i) {
                        beaconPowerButton2.active = false;
                    } else if (mobEffect2 == this.primary) {
                        beaconPowerButton2.setSelected(true);
                    }
                }
            }

            int n = true;
            o = BeaconBlockEntity.BEACON_EFFECTS[3].length + 1;
            p = o * 22 + (o - 1) * 2;

            for(q = 0; q < o - 1; ++q) {
                mobEffect2 = BeaconBlockEntity.BEACON_EFFECTS[3][q];
                beaconPowerButton2 = new BeaconPowerButton(this.leftPos + 167 + q * 24 - p / 2, this.topPos + 47, mobEffect2, false);
                this.addButton(beaconPowerButton2);
                if (3 >= i) {
                    beaconPowerButton2.active = false;
                } else if (mobEffect2 == this.secondary) {
                    beaconPowerButton2.setSelected(true);
                }
            }

            if (this.primary != null) {
                BeaconPowerButton beaconPowerButton3 = new BeaconPowerButton(this.leftPos + 167 + (o - 1) * 24 - p / 2, this.topPos + 47, this.primary, false);
                this.addButton(beaconPowerButton3);
                if (3 >= i) {
                    beaconPowerButton3.active = false;
                } else if (this.primary == this.secondary) {
                    beaconPowerButton3.setSelected(true);
                }
            }
        }

        this.confirmButton.active = ((BeaconMenu)this.menu).hasPayment() && this.primary != null;
    }

    protected void renderLabels(PoseStack poseStack, int i, int j) {
        drawCenteredString(poseStack, this.font, PRIMARY_EFFECT_LABEL, 62, 10, 14737632);
        drawCenteredString(poseStack, this.font, SECONDARY_EFFECT_LABEL, 169, 10, 14737632);
        Iterator var4 = this.buttons.iterator();

        while(var4.hasNext()) {
            AbstractWidget abstractWidget = (AbstractWidget)var4.next();
            if (abstractWidget.isHovered()) {
                abstractWidget.renderToolTip(poseStack, i - this.leftPos, j - this.topPos);
                break;
            }
        }

    }

    protected void renderBg(PoseStack poseStack, float f, int i, int j) {
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(BEACON_LOCATION);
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
    class BeaconCancelButton extends BeaconSpriteScreenButton {
        public BeaconCancelButton(int i, int j) {
            super(i, j, 112, 220);
        }

        public void onPress() {
            BeaconScreen.this.minecraft.player.connection.send((Packet)(new ServerboundContainerClosePacket(BeaconScreen.this.minecraft.player.containerMenu.containerId)));
            BeaconScreen.this.minecraft.setScreen((Screen)null);
        }

        public void renderToolTip(PoseStack poseStack, int i, int j) {
            BeaconScreen.this.renderTooltip(poseStack, CommonComponents.GUI_CANCEL, i, j);
        }
    }

    @Environment(EnvType.CLIENT)
    class BeaconConfirmButton extends BeaconSpriteScreenButton {
        public BeaconConfirmButton(int i, int j) {
            super(i, j, 90, 220);
        }

        public void onPress() {
            BeaconScreen.this.minecraft.getConnection().send((Packet)(new ServerboundSetBeaconPacket(MobEffect.getId(BeaconScreen.this.primary), MobEffect.getId(BeaconScreen.this.secondary))));
            BeaconScreen.this.minecraft.player.connection.send((Packet)(new ServerboundContainerClosePacket(BeaconScreen.this.minecraft.player.containerMenu.containerId)));
            BeaconScreen.this.minecraft.setScreen((Screen)null);
        }

        public void renderToolTip(PoseStack poseStack, int i, int j) {
            BeaconScreen.this.renderTooltip(poseStack, CommonComponents.GUI_DONE, i, j);
        }
    }

    @Environment(EnvType.CLIENT)
    abstract static class BeaconSpriteScreenButton extends BeaconScreenButton {
        private final int iconX;
        private final int iconY;

        protected BeaconSpriteScreenButton(int i, int j, int k, int l) {
            super(i, j);
            this.iconX = k;
            this.iconY = l;
        }

        protected void renderIcon(PoseStack poseStack) {
            this.blit(poseStack, this.x + 2, this.y + 2, this.iconX, this.iconY, 18, 18);
        }
    }

    @Environment(EnvType.CLIENT)
    class BeaconPowerButton extends BeaconScreenButton {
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

        public void renderToolTip(PoseStack poseStack, int i, int j) {
            BeaconScreen.this.renderTooltip(poseStack, this.tooltip, i, j);
        }

        protected void renderIcon(PoseStack poseStack) {
            Minecraft.getInstance().getTextureManager().bind(this.sprite.atlas().location());
            blit(poseStack, this.x + 2, this.y + 2, this.getBlitOffset(), 18, 18, this.sprite);
        }
    }

    @Environment(EnvType.CLIENT)
    abstract static class BeaconScreenButton extends AbstractButton {
        private boolean selected;

        protected BeaconScreenButton(int i, int j) {
            super(i, j, 22, 22, TextComponent.EMPTY);
        }

        public void renderButton(PoseStack poseStack, int i, int j, float f) {
            Minecraft.getInstance().getTextureManager().bind(BeaconScreen.BEACON_LOCATION);
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            int k = true;
            int l = 0;
            if (!this.active) {
                l += this.width * 2;
            } else if (this.selected) {
                l += this.width * 1;
            } else if (this.isHovered()) {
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
    }
}

