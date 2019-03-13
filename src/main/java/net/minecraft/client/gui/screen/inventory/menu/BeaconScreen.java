package net.minecraft.client.gui.screen.inventory.menu;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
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
import net.minecraft.unmapped.C_01559903;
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
        this.doneButton = new BeaconScreen.DoneButtonWidget(this.x + 164, this.y + 107);
        this.addButton(this.doneButton);
        this.addButton(new BeaconScreen.CancelButtonWidget(this.x + 190, this.y + 107));
        this.acceptsPayment = true;
        this.doneButton.active = false;
    }

    @Override
    public void tick() {
        super.tick();
        int i = this.menu.m_72984128();
        if (this.acceptsPayment && i >= 0) {
            this.acceptsPayment = false;

            for (int j = 0; j <= 2; j++) {
                int k = BeaconBlockEntity.EFFECTS[j].length;
                int l = k * 22 + (k - 1) * 2;

                for (int m = 0; m < k; m++) {
                    StatusEffect statusEffect = BeaconBlockEntity.EFFECTS[j][m];
                    BeaconScreen.EffectButtonWidget effectButtonWidget = new BeaconScreen.EffectButtonWidget(
                        this.x + 76 + m * 24 - l / 2, this.y + 22 + j * 25, statusEffect, true
                    );
                    this.addButton(effectButtonWidget);
                    if (j >= i) {
                        effectButtonWidget.active = false;
                    } else if (statusEffect == this.f_12441074) {
                        effectButtonWidget.setDisabled(true);
                    }
                }
            }

            int n = 3;
            int o = BeaconBlockEntity.EFFECTS[3].length + 1;
            int p = o * 22 + (o - 1) * 2;

            for (int q = 0; q < o - 1; q++) {
                StatusEffect statusEffect2 = BeaconBlockEntity.EFFECTS[3][q];
                BeaconScreen.EffectButtonWidget effectButtonWidget2 = new BeaconScreen.EffectButtonWidget(
                    this.x + 167 + q * 24 - p / 2, this.y + 47, statusEffect2, false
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
                    this.x + 167 + (o - 1) * 24 - p / 2, this.y + 47, this.f_12441074, false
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
    abstract static class BeaconButtonWidget extends C_01559903 {
        private boolean disabled;

        protected BeaconButtonWidget(int i, int j) {
            super(i, j, 22, 22, "");
        }

        @Override
        public void renderButton(int i, int j, float f) {
            Minecraft.getInstance().getTextureManager().bind(BeaconScreen.MENU_LOCATION);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            int k = 219;
            int l = 0;
            if (!this.active) {
                l += this.width * 2;
            } else if (this.disabled) {
                l += this.width * 1;
            } else if (this.isHovered()) {
                l += this.width * 3;
            }

            this.drawTexture(this.x, this.y, l, 219, this.width, this.height);
            this.m_46570779();
        }

        protected abstract void m_46570779();

        public boolean isDisabled() {
            return this.disabled;
        }

        public void setDisabled(boolean bl) {
            this.disabled = bl;
        }
    }

    @Environment(EnvType.CLIENT)
    abstract static class C_10906873 extends BeaconScreen.BeaconButtonWidget {
        private final int f_99665351;
        private final int f_95302417;

        protected C_10906873(int i, int j, int k, int l) {
            super(i, j);
            this.f_99665351 = k;
            this.f_95302417 = l;
        }

        @Override
        protected void m_46570779() {
            this.drawTexture(this.x + 2, this.y + 2, this.f_99665351, this.f_95302417, 18, 18);
        }
    }

    @Environment(EnvType.CLIENT)
    class CancelButtonWidget extends BeaconScreen.C_10906873 {
        public CancelButtonWidget(int i, int j) {
            super(i, j, 112, 220);
        }

        @Override
        public void m_83430595() {
            BeaconScreen.this.minecraft.player.networkHandler.sendPacket(new CloseInventoryMenuC2SPacket(BeaconScreen.this.minecraft.player.menu.networkId));
            BeaconScreen.this.minecraft.openScreen(null);
        }

        @Override
        public void renderTooltip(int i, int j) {
            BeaconScreen.this.renderTooltip(I18n.translate("gui.cancel"), i, j);
        }
    }

    @Environment(EnvType.CLIENT)
    class DoneButtonWidget extends BeaconScreen.C_10906873 {
        public DoneButtonWidget(int i, int j) {
            super(i, j, 90, 220);
        }

        @Override
        public void m_83430595() {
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
        private final TextureAtlasSprite f_45111504;
        private final boolean f_77319924;

        public EffectButtonWidget(int i, int j, StatusEffect statusEffect, boolean bl) {
            super(i, j);
            this.effectId = statusEffect;
            this.f_45111504 = Minecraft.getInstance().m_02092862().m_16495231(statusEffect);
            this.f_77319924 = bl;
        }

        @Override
        public void m_83430595() {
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

        @Override
        protected void m_46570779() {
            Minecraft.getInstance().getTextureManager().bind(TextureAtlas.f_90616538);
            this.drawSprite(this.x + 2, this.y + 2, this.f_45111504, 18, 18);
        }
    }
}

