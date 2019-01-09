package net.minecraft.client.gui.screen.inventory.menu;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.BeaconMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.InventoryMenuListener;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.BeaconC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseInventoryMenuC2SPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;
import net.minecraft.util.DefaultedList;

@Environment(EnvType.CLIENT)
public class BeaconScreen extends InventoryMenuScreen<BeaconMenu> {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/beacon.png");
    private BeaconScreen.DoneButtonWidget doneButton;
    private boolean acceptsPayment;
    private StatusEffect f_12441074;
    private StatusEffect f_45836808;

    public BeaconScreen(final BeaconMenu beaconMenu, PlayerInventory playerInventory, Text text) {
        super(beaconMenu, playerInventory, text);
        this.backgroundWidth = 230;
        this.backgroundHeight = 219;
        beaconMenu.addListener(new InventoryMenuListener() {
            @Override
            public void onMenuChanged(InventoryMenu inventoryMenu, DefaultedList<ItemStack> defaultedList) {
            }

            @Override
            public void onSlotChanged(InventoryMenu inventoryMenu, int i, ItemStack itemStack) {
            }

            @Override
            public void onDataChanged(InventoryMenu inventoryMenu, int i, int j) {
                BeaconScreen.this.f_12441074 = beaconMenu.m_75052976();
                BeaconScreen.this.f_45836808 = beaconMenu.m_07851094();
                BeaconScreen.this.acceptsPayment = true;
            }
        });
    }

    @Override
    protected void init() {
        super.init();
        this.doneButton = new BeaconScreen.DoneButtonWidget(-1, this.x + 164, this.y + 107);
        this.addButton(this.doneButton);
        this.addButton(new BeaconScreen.CancelButtonWidget(-2, this.x + 190, this.y + 107));
        this.acceptsPayment = true;
        this.doneButton.active = false;
    }

    @Override
    public void tick() {
        super.tick();
        int i = this.menu.m_72984128();
        if (this.acceptsPayment && i >= 0) {
            this.acceptsPayment = false;
            int j = 100;

            for (int k = 0; k <= 2; k++) {
                int l = BeaconBlockEntity.EFFECTS[k].length;
                int m = l * 22 + (l - 1) * 2;

                for (int n = 0; n < l; n++) {
                    StatusEffect statusEffect = BeaconBlockEntity.EFFECTS[k][n];
                    BeaconScreen.EffectButtonWidget effectButtonWidget = new BeaconScreen.EffectButtonWidget(
                        j++, this.x + 76 + n * 24 - m / 2, this.y + 22 + k * 25, statusEffect, true
                    );
                    this.addButton(effectButtonWidget);
                    if (k >= i) {
                        effectButtonWidget.active = false;
                    } else if (statusEffect == this.f_12441074) {
                        effectButtonWidget.setDisabled(true);
                    }
                }
            }

            int o = 3;
            int p = BeaconBlockEntity.EFFECTS[3].length + 1;
            int q = p * 22 + (p - 1) * 2;

            for (int r = 0; r < p - 1; r++) {
                StatusEffect statusEffect2 = BeaconBlockEntity.EFFECTS[3][r];
                BeaconScreen.EffectButtonWidget effectButtonWidget2 = new BeaconScreen.EffectButtonWidget(
                    j++, this.x + 167 + r * 24 - q / 2, this.y + 47, statusEffect2, false
                );
                this.addButton(effectButtonWidget2);
                if (3 >= i) {
                    effectButtonWidget2.active = false;
                } else if (statusEffect2 == this.f_45836808) {
                    effectButtonWidget2.setDisabled(true);
                }
            }

            if (this.f_12441074 != null) {
                BeaconScreen.EffectButtonWidget effectButtonWidget3 = new BeaconScreen.EffectButtonWidget(
                    j++, this.x + 167 + (p - 1) * 24 - q / 2, this.y + 47, this.f_12441074, false
                );
                this.addButton(effectButtonWidget3);
                if (3 >= i) {
                    effectButtonWidget3.active = false;
                } else if (this.f_12441074 == this.f_45836808) {
                    effectButtonWidget3.setDisabled(true);
                }
            }
        }

        this.doneButton.active = this.menu.m_78296968() && this.f_12441074 != null;
    }

    @Override
    protected void renderLabels(int i, int j) {
        Lighting.turnOff();
        this.drawCenteredString(this.textRenderer, I18n.translate("block.minecraft.beacon.primary"), 62, 10, 14737632);
        this.drawCenteredString(this.textRenderer, I18n.translate("block.minecraft.beacon.secondary"), 169, 10, 14737632);

        for (ButtonWidget buttonWidget : this.buttons) {
            if (buttonWidget.isHovered()) {
                buttonWidget.renderTooltip(i - this.x, j - this.y);
                break;
            }
        }

        Lighting.turnOnGui();
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int k = (this.width - this.backgroundWidth) / 2;
        int l = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(k, l, 0, 0, this.backgroundWidth, this.backgroundHeight);
        this.itemRenderer.zOffset = 100.0F;
        this.itemRenderer.renderGuiItem(new ItemStack(Items.EMERALD), k + 42, l + 109);
        this.itemRenderer.renderGuiItem(new ItemStack(Items.DIAMOND), k + 42 + 22, l + 109);
        this.itemRenderer.renderGuiItem(new ItemStack(Items.GOLD_INGOT), k + 42 + 44, l + 109);
        this.itemRenderer.renderGuiItem(new ItemStack(Items.IRON_INGOT), k + 42 + 66, l + 109);
        this.itemRenderer.zOffset = 0.0F;
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        super.render(i, j, f);
        this.renderTooltip(i, j);
    }

    @Environment(EnvType.CLIENT)
    abstract static class BeaconButtonWidget extends ButtonWidget {
        private final Identifier textureLocation;
        private final int u;
        private final int v;
        private boolean disabled;

        protected BeaconButtonWidget(int i, int j, int k, Identifier identifier, int l, int m) {
            super(i, j, k, 22, 22, "");
            this.textureLocation = identifier;
            this.u = l;
            this.v = m;
        }

        @Override
        public void render(int i, int j, float f) {
            if (this.visible) {
                Minecraft.getInstance().getTextureManager().bind(BeaconScreen.MENU_LOCATION);
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                this.hovered = i >= this.x && j >= this.y && i < this.x + this.width && j < this.y + this.height;
                int k = 219;
                int l = 0;
                if (!this.active) {
                    l += this.width * 2;
                } else if (this.disabled) {
                    l += this.width * 1;
                } else if (this.hovered) {
                    l += this.width * 3;
                }

                this.drawTexture(this.x, this.y, l, 219, this.width, this.height);
                if (!BeaconScreen.MENU_LOCATION.equals(this.textureLocation)) {
                    Minecraft.getInstance().getTextureManager().bind(this.textureLocation);
                }

                this.drawTexture(this.x + 2, this.y + 2, this.u, this.v, 18, 18);
            }
        }

        public boolean isDisabled() {
            return this.disabled;
        }

        public void setDisabled(boolean bl) {
            this.disabled = bl;
        }
    }

    @Environment(EnvType.CLIENT)
    class CancelButtonWidget extends BeaconScreen.BeaconButtonWidget {
        public CancelButtonWidget(int i, int j, int k) {
            super(i, j, k, BeaconScreen.MENU_LOCATION, 112, 220);
        }

        @Override
        public void click(double d, double e) {
            BeaconScreen.this.minecraft.player.networkHandler.sendPacket(new CloseInventoryMenuC2SPacket(BeaconScreen.this.minecraft.player.menu.networkId));
            BeaconScreen.this.minecraft.openScreen(null);
        }

        @Override
        public void renderTooltip(int i, int j) {
            BeaconScreen.this.renderTooltip(I18n.translate("gui.cancel"), i, j);
        }
    }

    @Environment(EnvType.CLIENT)
    class DoneButtonWidget extends BeaconScreen.BeaconButtonWidget {
        public DoneButtonWidget(int i, int j, int k) {
            super(i, j, k, BeaconScreen.MENU_LOCATION, 90, 220);
        }

        @Override
        public void click(double d, double e) {
            BeaconScreen.this.minecraft
                .getNetworkHandler()
                .sendPacket(new BeaconC2SPacket(StatusEffect.getId(BeaconScreen.this.f_12441074), StatusEffect.getId(BeaconScreen.this.f_45836808)));
            BeaconScreen.this.minecraft.player.networkHandler.sendPacket(new CloseInventoryMenuC2SPacket(BeaconScreen.this.minecraft.player.menu.networkId));
            BeaconScreen.this.minecraft.openScreen(null);
        }

        @Override
        public void renderTooltip(int i, int j) {
            BeaconScreen.this.renderTooltip(I18n.translate("gui.done"), i, j);
        }
    }

    @Environment(EnvType.CLIENT)
    class EffectButtonWidget extends BeaconScreen.BeaconButtonWidget {
        private final StatusEffect effectId;
        private final boolean f_77319924;

        public EffectButtonWidget(int i, int j, int k, StatusEffect statusEffect, boolean bl) {
            super(i, j, k, InventoryMenuScreen.MENU_LOCATION, statusEffect.getIconIndex() % 12 * 18, 198 + statusEffect.getIconIndex() / 12 * 18);
            this.effectId = statusEffect;
            this.f_77319924 = bl;
        }

        @Override
        public void click(double d, double e) {
            if (!this.isDisabled()) {
                if (this.f_77319924) {
                    BeaconScreen.this.f_12441074 = this.effectId;
                } else {
                    BeaconScreen.this.f_45836808 = this.effectId;
                }

                BeaconScreen.this.buttons.clear();
                BeaconScreen.this.children.clear();
                BeaconScreen.this.init();
                BeaconScreen.this.tick();
            }
        }

        @Override
        public void renderTooltip(int i, int j) {
            String string = I18n.translate(this.effectId.getTranslationKey());
            if (!this.f_77319924 && this.effectId != StatusEffects.REGENERATION) {
                string = string + " II";
            }

            BeaconScreen.this.renderTooltip(string, i, j);
        }
    }
}

