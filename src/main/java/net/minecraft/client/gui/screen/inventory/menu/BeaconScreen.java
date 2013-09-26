package net.minecraft.client.gui.screen.inventory.menu;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.BeaconMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.CustomPayloadPacket;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BeaconScreen extends InventoryMenuScreen {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/beacon.png");
    private BeaconBlockEntity beacon;
    private BeaconScreen__DoneButtonWidget doneButton;
    private boolean acceptsPayment;

    public BeaconScreen(PlayerInventory var1, BeaconBlockEntity var2) {
        super(new BeaconMenu(var1, var2));
        this.beacon = var2;
        this.backgroundWidth = 230;
        this.backgroundHeight = 219;
    }

    @Override
    public void init() {
        super.init();
        this.buttons.add(this.doneButton = new BeaconScreen__DoneButtonWidget(this, -1, this.x + 164, this.y + 107));
        this.buttons.add(new BeaconScreen__CancelButtonWidget(this, -2, this.x + 190, this.y + 107));
        this.acceptsPayment = true;
        this.doneButton.active = false;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.acceptsPayment && this.beacon.getLevels() >= 0) {
            this.acceptsPayment = false;

            for (int var1 = 0; var1 <= 2; var1++) {
                int var2 = BeaconBlockEntity.EFFECTS[var1].length;
                int var3 = var2 * 22 + (var2 - 1) * 2;

                for (int var4 = 0; var4 < var2; var4++) {
                    int var5 = BeaconBlockEntity.EFFECTS[var1][var4].id;
                    BeaconScreen__EffectButtonWidget var6 = new BeaconScreen__EffectButtonWidget(
                        this, var1 << 8 | var5, this.x + 76 + var4 * 24 - var3 / 2, this.y + 22 + var1 * 25, var5, var1
                    );
                    this.buttons.add(var6);
                    if (var1 >= this.beacon.getLevels()) {
                        var6.active = false;
                    } else if (var5 == this.beacon.getPrimaryEffect()) {
                        var6.setDisabled(true);
                    }
                }
            }

            byte var7 = 3;
            int var8 = BeaconBlockEntity.EFFECTS[var7].length + 1;
            int var9 = var8 * 22 + (var8 - 1) * 2;

            for (int var10 = 0; var10 < var8 - 1; var10++) {
                int var12 = BeaconBlockEntity.EFFECTS[var7][var10].id;
                BeaconScreen__EffectButtonWidget var13 = new BeaconScreen__EffectButtonWidget(
                    this, var7 << 8 | var12, this.x + 167 + var10 * 24 - var9 / 2, this.y + 47, var12, var7
                );
                this.buttons.add(var13);
                if (var7 >= this.beacon.getLevels()) {
                    var13.active = false;
                } else if (var12 == this.beacon.getSecondaryEffect()) {
                    var13.setDisabled(true);
                }
            }

            if (this.beacon.getPrimaryEffect() > 0) {
                BeaconScreen__EffectButtonWidget var11 = new BeaconScreen__EffectButtonWidget(
                    this,
                    var7 << 8 | this.beacon.getPrimaryEffect(),
                    this.x + 167 + (var8 - 1) * 24 - var9 / 2,
                    this.y + 47,
                    this.beacon.getPrimaryEffect(),
                    var7
                );
                this.buttons.add(var11);
                if (var7 >= this.beacon.getLevels()) {
                    var11.active = false;
                } else if (this.beacon.getPrimaryEffect() == this.beacon.getSecondaryEffect()) {
                    var11.setDisabled(true);
                }
            }
        }

        this.doneButton.active = this.beacon.getItem(0) != null && this.beacon.getPrimaryEffect() > 0;
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == -2) {
            this.minecraft.openScreen(null);
        } else if (var1.id == -1) {
            String var2 = "MC|Beacon";
            ByteArrayOutputStream var3 = new ByteArrayOutputStream();
            DataOutputStream var4 = new DataOutputStream(var3);

            try {
                var4.writeInt(this.beacon.getPrimaryEffect());
                var4.writeInt(this.beacon.getSecondaryEffect());
                this.minecraft.getNetworkHandler().sendPacket(new CustomPayloadPacket(var2, var3.toByteArray()));
            } catch (Exception var6) {
                LOGGER.error("Couldn't send beacon info", var6);
            }

            this.minecraft.openScreen(null);
        } else if (var1 instanceof BeaconScreen__EffectButtonWidget) {
            if (((BeaconScreen__EffectButtonWidget)var1).isDisabled()) {
                return;
            }

            int var7 = var1.id;
            int var8 = var7 & 0xFF;
            int var9 = var7 >> 8;
            if (var9 < 3) {
                this.beacon.setPrimaryEffect(var8);
            } else {
                this.beacon.setSecondaryEffect(var8);
            }

            this.buttons.clear();
            this.init();
            this.tick();
        }
    }

    @Override
    protected void renderLabels(int var1, int var2) {
        Lighting.turnOff();
        this.drawCenteredString(this.textRenderer, I18n.translate("tile.beacon.primary"), 62, 10, 14737632);
        this.drawCenteredString(this.textRenderer, I18n.translate("tile.beacon.secondary"), 169, 10, 14737632);

        for (ButtonWidget var4 : this.buttons) {
            if (var4.isHovered()) {
                var4.renderTooltip(var1 - this.x, var2 - this.y);
                break;
            }
        }

        Lighting.turnOnGui();
    }

    @Override
    protected void renderMenuBackground(float var1, int var2, int var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int var4 = (this.width - this.backgroundWidth) / 2;
        int var5 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
        itemRenderer.zOffset = 100.0F;
        itemRenderer.renderGuiItemWithEnchantmentGlint(
            this.textRenderer, this.minecraft.getTextureManager(), new ItemStack(Items.EMERALD), var4 + 42, var5 + 109
        );
        itemRenderer.renderGuiItemWithEnchantmentGlint(
            this.textRenderer, this.minecraft.getTextureManager(), new ItemStack(Items.DIAMOND), var4 + 42 + 22, var5 + 109
        );
        itemRenderer.renderGuiItemWithEnchantmentGlint(
            this.textRenderer, this.minecraft.getTextureManager(), new ItemStack(Items.GOLD_INGOT), var4 + 42 + 44, var5 + 109
        );
        itemRenderer.renderGuiItemWithEnchantmentGlint(
            this.textRenderer, this.minecraft.getTextureManager(), new ItemStack(Items.IRON_INGOT), var4 + 42 + 66, var5 + 109
        );
        itemRenderer.zOffset = 0.0F;
    }
}

