package net.minecraft.client.gui.screen.ingame;

import com.mojang.blaze3d.platform.GlStateManager;
import io.netty.buffer.Unpooled;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.client.class_1324;
import net.minecraft.client.class_1325;
import net.minecraft.client.class_1326;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.screen.BeaconScreenHandler;
import net.minecraft.util.Identifier;
import net.minecraft.util.PacketByteBuf;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class BeaconScreen extends HandledScreen {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier TEXTURE = new Identifier("textures/gui/container/beacon.png");
    private Inventory beaconInventory;
    private class_1325 field_5107;
    private boolean consumeGem;

    public BeaconScreen(PlayerInventory var1, Inventory var2) {
        super(new BeaconScreenHandler(var1, var2));
        this.beaconInventory = var2;
        this.backgroundWidth = 230;
        this.backgroundHeight = 219;
    }

    @Override
    public void init() {
        super.init();
        this.buttons.add(this.field_5107 = new class_1325(this, -1, this.x + 164, this.y + 107));
        this.buttons.add(new class_1324(this, -2, this.x + 190, this.y + 107));
        this.consumeGem = true;
        this.field_5107.active = false;
    }

    @Override
    public void tick() {
        super.tick();
        int var1 = this.beaconInventory.getProperty(0);
        int var2 = this.beaconInventory.getProperty(1);
        int var3 = this.beaconInventory.getProperty(2);
        if (this.consumeGem && var1 >= 0) {
            this.consumeGem = false;

            for (int var4 = 0; var4 <= 2; var4++) {
                int var5 = BeaconBlockEntity.EFFECTS[var4].length;
                int var6 = var5 * 22 + (var5 - 1) * 2;

                for (int var7 = 0; var7 < var5; var7++) {
                    int var8 = BeaconBlockEntity.EFFECTS[var4][var7].id;
                    class_1326 var9 = new class_1326(this, var4 << 8 | var8, this.x + 76 + var7 * 24 - var6 / 2, this.y + 22 + var4 * 25, var8, var4);
                    this.buttons.add(var9);
                    if (var4 >= var1) {
                        var9.active = false;
                    } else if (var8 == var2) {
                        var9.method_4266(true);
                    }
                }
            }

            byte var10 = 3;
            int var11 = BeaconBlockEntity.EFFECTS[var10].length + 1;
            int var12 = var11 * 22 + (var11 - 1) * 2;

            for (int var13 = 0; var13 < var11 - 1; var13++) {
                int var15 = BeaconBlockEntity.EFFECTS[var10][var13].id;
                class_1326 var16 = new class_1326(this, var10 << 8 | var15, this.x + 167 + var13 * 24 - var12 / 2, this.y + 47, var15, var10);
                this.buttons.add(var16);
                if (var10 >= var1) {
                    var16.active = false;
                } else if (var15 == var3) {
                    var16.method_4266(true);
                }
            }

            if (var2 > 0) {
                class_1326 var14 = new class_1326(this, var10 << 8 | var2, this.x + 167 + (var11 - 1) * 24 - var12 / 2, this.y + 47, var2, var10);
                this.buttons.add(var14);
                if (var10 >= var1) {
                    var14.active = false;
                } else if (var2 == var3) {
                    var14.method_4266(true);
                }
            }
        }

        this.field_5107.active = this.beaconInventory.getInvStack(0) != null && var2 > 0;
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == -2) {
            this.client.setScreen(null);
        } else if (var1.id == -1) {
            String var2 = "MC|Beacon";
            PacketByteBuf var3 = new PacketByteBuf(Unpooled.buffer());
            var3.writeInt(this.beaconInventory.getProperty(1));
            var3.writeInt(this.beaconInventory.getProperty(2));
            this.client.getNetworkHandler().sendPacket(new CustomPayloadC2SPacket(var2, var3));
            this.client.setScreen(null);
        } else if (var1 instanceof class_1326) {
            if (((class_1326)var1).method_4265()) {
                return;
            }

            int var5 = var1.id;
            int var6 = var5 & 0xFF;
            int var4 = var5 >> 8;
            if (var4 < 3) {
                this.beaconInventory.setProperty(1, var6);
            } else {
                this.beaconInventory.setProperty(2, var6);
            }

            this.buttons.clear();
            this.init();
            this.tick();
        }
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        DiffuseLighting.disable();
        this.drawCenteredString(this.textRenderer, I18n.translate("tile.beacon.primary"), 62, 10, 14737632);
        this.drawCenteredString(this.textRenderer, I18n.translate("tile.beacon.secondary"), 169, 10, 14737632);

        for (ButtonWidget var4 : this.buttons) {
            if (var4.isHovered()) {
                var4.renderToolTip(var1 - this.x, var2 - this.y);
                break;
            }
        }

        DiffuseLighting.enable();
    }

    @Override
    protected void drawBackground(float var1, int var2, int var3) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.client.getTextureManager().bindTexture(TEXTURE);
        int var4 = (this.width - this.backgroundWidth) / 2;
        int var5 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
        this.itemRenderer.zOffset = 100.0F;
        this.itemRenderer.renderInGuiWithOverrides(new ItemStack(Items.EMERALD), var4 + 42, var5 + 109);
        this.itemRenderer.renderInGuiWithOverrides(new ItemStack(Items.DIAMOND), var4 + 42 + 22, var5 + 109);
        this.itemRenderer.renderInGuiWithOverrides(new ItemStack(Items.GOLD_INGOT), var4 + 42 + 44, var5 + 109);
        this.itemRenderer.renderInGuiWithOverrides(new ItemStack(Items.IRON_INGOT), var4 + 42 + 66, var5 + 109);
        this.itemRenderer.zOffset = 0.0F;
    }
}

