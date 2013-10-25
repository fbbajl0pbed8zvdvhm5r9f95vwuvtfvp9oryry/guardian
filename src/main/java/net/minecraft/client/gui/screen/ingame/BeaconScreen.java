package net.minecraft.client.gui.screen.ingame;

import io.netty.buffer.ByteBuf;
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
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.screen.BeaconScreenHandler;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BeaconScreen extends HandledScreen {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier TEXTURE = new Identifier("textures/gui/container/beacon.png");
    private BeaconBlockEntity field_5106;
    private class_1325 field_5107;
    private boolean consumeGem;

    public BeaconScreen(PlayerInventory var1, BeaconBlockEntity var2) {
        super(new BeaconScreenHandler(var1, var2));
        this.field_5106 = var2;
        this.backgroundWidth = 230;
        this.backgroundHeight = 219;
    }

    @Override
    public void method_21947() {
        super.method_21947();
        this.field_22537.add(this.field_5107 = new class_1325(this, -1, this.x + 164, this.y + 107));
        this.field_22537.add(new class_1324(this, -2, this.x + 190, this.y + 107));
        this.consumeGem = true;
        this.field_5107.field_22511 = false;
    }

    @Override
    public void method_21936() {
        super.method_21936();
        if (this.consumeGem && this.field_5106.getLevels() >= 0) {
            this.consumeGem = false;

            for (int var1 = 0; var1 <= 2; var1++) {
                int var2 = BeaconBlockEntity.EFFECTS[var1].length;
                int var3 = var2 * 22 + (var2 - 1) * 2;

                for (int var4 = 0; var4 < var2; var4++) {
                    int var5 = BeaconBlockEntity.EFFECTS[var1][var4].id;
                    class_1326 var6 = new class_1326(this, var1 << 8 | var5, this.x + 76 + var4 * 24 - var3 / 2, this.y + 22 + var1 * 25, var5, var1);
                    this.field_22537.add(var6);
                    if (var1 >= this.field_5106.getLevels()) {
                        var6.field_22511 = false;
                    } else if (var5 == this.field_5106.getPrimary()) {
                        var6.method_4266(true);
                    }
                }
            }

            byte var7 = 3;
            int var8 = BeaconBlockEntity.EFFECTS[var7].length + 1;
            int var9 = var8 * 22 + (var8 - 1) * 2;

            for (int var10 = 0; var10 < var8 - 1; var10++) {
                int var12 = BeaconBlockEntity.EFFECTS[var7][var10].id;
                class_1326 var13 = new class_1326(this, var7 << 8 | var12, this.x + 167 + var10 * 24 - var9 / 2, this.y + 47, var12, var7);
                this.field_22537.add(var13);
                if (var7 >= this.field_5106.getLevels()) {
                    var13.field_22511 = false;
                } else if (var12 == this.field_5106.getSecondary()) {
                    var13.method_4266(true);
                }
            }

            if (this.field_5106.getPrimary() > 0) {
                class_1326 var11 = new class_1326(
                    this, var7 << 8 | this.field_5106.getPrimary(), this.x + 167 + (var8 - 1) * 24 - var9 / 2, this.y + 47, this.field_5106.getPrimary(), var7
                );
                this.field_22537.add(var11);
                if (var7 >= this.field_5106.getLevels()) {
                    var11.field_22511 = false;
                } else if (this.field_5106.getPrimary() == this.field_5106.getSecondary()) {
                    var11.method_4266(true);
                }
            }
        }

        this.field_5107.field_22511 = this.field_5106.getInvStack(0) != null && this.field_5106.getPrimary() > 0;
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.id == -2) {
            this.field_22534.setScreen(null);
        } else if (var1.id == -1) {
            String var2 = "MC|Beacon";
            ByteBuf var3 = Unpooled.buffer();

            try {
                var3.writeInt(this.field_5106.getPrimary());
                var3.writeInt(this.field_5106.getSecondary());
                this.field_22534.getNetworkHandler().sendPacket(new CustomPayloadC2SPacket(var2, var3));
            } catch (Exception var8) {
                LOGGER.error("Couldn't send beacon info", var8);
            } finally {
                var3.release();
            }

            this.field_22534.setScreen(null);
        } else if (var1 instanceof class_1326) {
            if (((class_1326)var1).method_4265()) {
                return;
            }

            int var10 = var1.id;
            int var11 = var10 & 0xFF;
            int var4 = var10 >> 8;
            if (var4 < 3) {
                this.field_5106.setPrimary(var11);
            } else {
                this.field_5106.setSecondary(var11);
            }

            this.field_22537.clear();
            this.method_21947();
            this.method_21936();
        }
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        DiffuseLighting.disable();
        this.method_21881(this.field_22540, I18n.translate("tile.beacon.primary"), 62, 10, 14737632);
        this.method_21881(this.field_22540, I18n.translate("tile.beacon.secondary"), 169, 10, 14737632);

        for (ButtonWidget var4 : this.field_22537) {
            if (var4.method_21885()) {
                var4.method_21891(var1 - this.x, var2 - this.y);
                break;
            }
        }

        DiffuseLighting.enable();
    }

    @Override
    protected void drawBackground(float var1, int var2, int var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.field_22534.getTextureManager().bindTexture(TEXTURE);
        int var4 = (this.field_22535 - this.backgroundWidth) / 2;
        int var5 = (this.field_22536 - this.backgroundHeight) / 2;
        this.method_21883(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
        field_22533.zOffset = 100.0F;
        field_22533.method_6920(this.field_22540, this.field_22534.getTextureManager(), new ItemStack(Items.EMERALD), var4 + 42, var5 + 109);
        field_22533.method_6920(this.field_22540, this.field_22534.getTextureManager(), new ItemStack(Items.DIAMOND), var4 + 42 + 22, var5 + 109);
        field_22533.method_6920(this.field_22540, this.field_22534.getTextureManager(), new ItemStack(Items.GOLD_INGOT), var4 + 42 + 44, var5 + 109);
        field_22533.method_6920(this.field_22540, this.field_22534.getTextureManager(), new ItemStack(Items.IRON_INGOT), var4 + 42 + 66, var5 + 109);
        field_22533.zOffset = 0.0F;
    }
}

