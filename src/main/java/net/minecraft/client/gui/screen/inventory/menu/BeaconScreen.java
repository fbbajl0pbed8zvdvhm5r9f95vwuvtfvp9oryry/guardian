package net.minecraft.client.gui.screen.inventory.menu;

import io.netty.buffer.Unpooled;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.BeaconMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CloseInventoryMenuC2SPacket;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.resource.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class BeaconScreen extends InventoryMenuScreen {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/beacon.png");
    private final Inventory inventory;
    private BeaconScreen.DoneButtonWidget doneButton;
    private boolean acceptsPayment;

    public BeaconScreen(PlayerInventory playerInventory, Inventory inventory) {
        super(new BeaconMenu(playerInventory, inventory));
        this.inventory = inventory;
        this.backgroundWidth = 230;
        this.backgroundHeight = 219;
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
        int i = this.inventory.getData(0);
        StatusEffect statusEffect = StatusEffect.byId(this.inventory.getData(1));
        StatusEffect statusEffect2 = StatusEffect.byId(this.inventory.getData(2));
        if (this.acceptsPayment && i >= 0) {
            this.acceptsPayment = false;
            int j = 100;

            for (int k = 0; k <= 2; k++) {
                int l = BeaconBlockEntity.EFFECTS[k].length;
                int m = l * 22 + (l - 1) * 2;

                for (int n = 0; n < l; n++) {
                    StatusEffect statusEffect3 = BeaconBlockEntity.EFFECTS[k][n];
                    BeaconScreen.EffectButtonWidget effectButtonWidget = new BeaconScreen.EffectButtonWidget(
                        j++, this.x + 76 + n * 24 - m / 2, this.y + 22 + k * 25, statusEffect3, k
                    );
                    this.addButton(effectButtonWidget);
                    if (k >= i) {
                        effectButtonWidget.active = false;
                    } else if (statusEffect3 == statusEffect) {
                        effectButtonWidget.setDisabled(true);
                    }
                }
            }

            int o = 3;
            int p = BeaconBlockEntity.EFFECTS[3].length + 1;
            int q = p * 22 + (p - 1) * 2;

            for (int r = 0; r < p - 1; r++) {
                StatusEffect statusEffect4 = BeaconBlockEntity.EFFECTS[3][r];
                BeaconScreen.EffectButtonWidget effectButtonWidget2 = new BeaconScreen.EffectButtonWidget(
                    j++, this.x + 167 + r * 24 - q / 2, this.y + 47, statusEffect4, 3
                );
                this.addButton(effectButtonWidget2);
                if (3 >= i) {
                    effectButtonWidget2.active = false;
                } else if (statusEffect4 == statusEffect2) {
                    effectButtonWidget2.setDisabled(true);
                }
            }

            if (statusEffect != null) {
                BeaconScreen.EffectButtonWidget effectButtonWidget3 = new BeaconScreen.EffectButtonWidget(
                    j++, this.x + 167 + (p - 1) * 24 - q / 2, this.y + 47, statusEffect, 3
                );
                this.addButton(effectButtonWidget3);
                if (3 >= i) {
                    effectButtonWidget3.active = false;
                } else if (statusEffect == statusEffect2) {
                    effectButtonWidget3.setDisabled(true);
                }
            }
        }

        this.doneButton.active = !this.inventory.getItem(0).isEmpty() && statusEffect != null;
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
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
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
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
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
            String string = "MC|Beacon";
            PacketByteBuf packetByteBuf = new PacketByteBuf(Unpooled.buffer());
            packetByteBuf.writeInt(BeaconScreen.this.inventory.getData(1));
            packetByteBuf.writeInt(BeaconScreen.this.inventory.getData(2));
            BeaconScreen.this.minecraft.getNetworkHandler().sendPacket(new CustomPayloadC2SPacket("MC|Beacon", packetByteBuf));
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
        private final int effectStrength;

        public EffectButtonWidget(int i, int j, int k, StatusEffect statusEffect, int l) {
            super(i, j, k, InventoryMenuScreen.MENU_LOCATION, statusEffect.getIconIndex() % 12 * 18, 198 + statusEffect.getIconIndex() / 12 * 18);
            this.effectId = statusEffect;
            this.effectStrength = l;
        }

        @Override
        public void click(double d, double e) {
            if (!this.isDisabled()) {
                int i = StatusEffect.getId(this.effectId);
                if (this.effectStrength < 3) {
                    BeaconScreen.this.inventory.setData(1, i);
                } else {
                    BeaconScreen.this.inventory.setData(2, i);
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
            if (this.effectStrength >= 3 && this.effectId != StatusEffects.REGENERATION) {
                string = string + " II";
            }

            BeaconScreen.this.renderTooltip(string, i, j);
        }
    }
}

