package net.minecraft.client.gui.screen.inventory.menu;

import io.netty.buffer.Unpooled;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.BeaconMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BeaconScreen extends InventoryMenuScreen {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/beacon.png");
    private Inventory inventory;
    private BeaconScreen__DoneButtonWidget doneButton;
    private boolean acceptsPayment;

    public BeaconScreen(PlayerInventory var1, Inventory var2) {
        super(new BeaconMenu(var1, var2));
        this.inventory = var2;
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
        int var1 = this.inventory.getData(0);
        int var2 = this.inventory.getData(1);
        int var3 = this.inventory.getData(2);
        if (this.acceptsPayment && var1 >= 0) {
            this.acceptsPayment = false;

            for (int var4 = 0; var4 <= 2; var4++) {
                int var5 = BeaconBlockEntity.EFFECTS[var4].length;
                int var6 = var5 * 22 + (var5 - 1) * 2;

                for (int var7 = 0; var7 < var5; var7++) {
                    int var8 = BeaconBlockEntity.EFFECTS[var4][var7].id;
                    BeaconScreen__EffectButtonWidget var9 = new BeaconScreen__EffectButtonWidget(
                        this, var4 << 8 | var8, this.x + 76 + var7 * 24 - var6 / 2, this.y + 22 + var4 * 25, var8, var4
                    );
                    this.buttons.add(var9);
                    if (var4 >= var1) {
                        var9.active = false;
                    } else if (var8 == var2) {
                        var9.setDisabled(true);
                    }
                }
            }

            byte var10 = 3;
            int var11 = BeaconBlockEntity.EFFECTS[var10].length + 1;
            int var12 = var11 * 22 + (var11 - 1) * 2;

            for (int var13 = 0; var13 < var11 - 1; var13++) {
                int var15 = BeaconBlockEntity.EFFECTS[var10][var13].id;
                BeaconScreen__EffectButtonWidget var16 = new BeaconScreen__EffectButtonWidget(
                    this, var10 << 8 | var15, this.x + 167 + var13 * 24 - var12 / 2, this.y + 47, var15, var10
                );
                this.buttons.add(var16);
                if (var10 >= var1) {
                    var16.active = false;
                } else if (var15 == var3) {
                    var16.setDisabled(true);
                }
            }

            if (var2 > 0) {
                BeaconScreen__EffectButtonWidget var14 = new BeaconScreen__EffectButtonWidget(
                    this, var10 << 8 | var2, this.x + 167 + (var11 - 1) * 24 - var12 / 2, this.y + 47, var2, var10
                );
                this.buttons.add(var14);
                if (var10 >= var1) {
                    var14.active = false;
                } else if (var2 == var3) {
                    var14.setDisabled(true);
                }
            }
        }

        this.doneButton.active = this.inventory.getItem(0) != null && var2 > 0;
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == -2) {
            this.minecraft.openScreen(null);
        } else if (var1.id == -1) {
            String var2 = "MC|Beacon";
            PacketByteBuf var3 = new PacketByteBuf(Unpooled.buffer());

            try {
                var3.writeInt(this.inventory.getData(1));
                var3.writeInt(this.inventory.getData(2));
                this.minecraft.getNetworkHandler().sendPacket(new CustomPayloadC2SPacket(var2, var3));
            } catch (Exception var8) {
                LOGGER.error("Couldn't send beacon info", var8);
            } finally {
                var3.release();
            }

            this.minecraft.openScreen(null);
        } else if (var1 instanceof BeaconScreen__EffectButtonWidget) {
            if (((BeaconScreen__EffectButtonWidget)var1).isDisabled()) {
                return;
            }

            int var10 = var1.id;
            int var11 = var10 & 0xFF;
            int var4 = var10 >> 8;
            if (var4 < 3) {
                this.inventory.setData(1, var11);
            } else {
                this.inventory.setData(2, var11);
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

