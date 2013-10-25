package net.minecraft.client.gui.screen.ingame;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_424;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.data.Trader;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.screen.VillagerScreenHandler;
import net.minecraft.util.Identifier;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TraderOfferList;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class VillagerTradingScreen extends HandledScreen {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier TEXTURE = new Identifier("textures/gui/container/villager.png");
    private Trader trader;
    private class_424 field_1406;
    private class_424 field_1407;
    private int page;
    private String field_5731;

    public VillagerTradingScreen(PlayerInventory var1, Trader var2, World var3, String var4) {
        super(new VillagerScreenHandler(var1, var2, var3));
        this.trader = var2;
        this.field_5731 = var4 != null && var4.length() >= 1 ? var4 : I18n.translate("entity.Villager.name");
    }

    @Override
    public void method_21947() {
        super.method_21947();
        int var1 = (this.field_22535 - this.backgroundWidth) / 2;
        int var2 = (this.field_22536 - this.backgroundHeight) / 2;
        this.field_22537.add(this.field_1406 = new class_424(1, var1 + 120 + 27, var2 + 24 - 1, true));
        this.field_22537.add(this.field_1407 = new class_424(2, var1 + 36 - 19, var2 + 24 - 1, false));
        this.field_1406.field_22511 = false;
        this.field_1407.field_22511 = false;
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        this.field_22540.draw(this.field_5731, this.backgroundWidth / 2 - this.field_22540.getStringWidth(this.field_5731) / 2, 6, 4210752);
        this.field_22540.draw(I18n.translate("container.inventory"), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    public void method_21936() {
        super.method_21936();
        TraderOfferList var1 = this.trader.getOffers(this.field_22534.field_3805);
        if (var1 != null) {
            this.field_1406.field_22511 = this.page < var1.size() - 1;
            this.field_1407.field_22511 = this.page > 0;
        }
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        boolean var2 = false;
        if (var1 == this.field_1406) {
            this.page++;
            var2 = true;
        } else if (var1 == this.field_1407) {
            this.page--;
            var2 = true;
        }

        if (var2) {
            ((VillagerScreenHandler)this.screenHandler).setRecipeIndex(this.page);
            ByteBuf var3 = Unpooled.buffer();

            try {
                var3.writeInt(this.page);
                this.field_22534.getNetworkHandler().sendPacket(new CustomPayloadC2SPacket("MC|TrSel", var3));
            } catch (Exception var8) {
                LOGGER.error("Couldn't send trade info", var8);
            } finally {
                var3.release();
            }
        }
    }

    @Override
    protected void drawBackground(float var1, int var2, int var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.field_22534.getTextureManager().bindTexture(TEXTURE);
        int var4 = (this.field_22535 - this.backgroundWidth) / 2;
        int var5 = (this.field_22536 - this.backgroundHeight) / 2;
        this.method_21883(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
        TraderOfferList var6 = this.trader.getOffers(this.field_22534.field_3805);
        if (var6 != null && !var6.isEmpty()) {
            int var7 = this.page;
            TradeOffer var8 = (TradeOffer)var6.get(var7);
            if (var8.isDisabled()) {
                this.field_22534.getTextureManager().bindTexture(TEXTURE);
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                GL11.glDisable(2896);
                this.method_21883(this.x + 83, this.y + 21, 212, 0, 28, 21);
                this.method_21883(this.x + 83, this.y + 51, 212, 0, 28, 21);
            }
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        super.method_21925(var1, var2, var3);
        TraderOfferList var4 = this.trader.getOffers(this.field_22534.field_3805);
        if (var4 != null && !var4.isEmpty()) {
            int var5 = (this.field_22535 - this.backgroundWidth) / 2;
            int var6 = (this.field_22536 - this.backgroundHeight) / 2;
            int var7 = this.page;
            TradeOffer var8 = (TradeOffer)var4.get(var7);
            GL11.glPushMatrix();
            ItemStack var9 = var8.getFirstStack();
            ItemStack var10 = var8.getSecondStack();
            ItemStack var11 = var8.getResult();
            DiffuseLighting.enable();
            GL11.glDisable(2896);
            GL11.glEnable(32826);
            GL11.glEnable(2903);
            GL11.glEnable(2896);
            field_22533.zOffset = 100.0F;
            field_22533.method_6920(this.field_22540, this.field_22534.getTextureManager(), var9, var5 + 36, var6 + 24);
            field_22533.method_1549(this.field_22540, this.field_22534.getTextureManager(), var9, var5 + 36, var6 + 24);
            if (var10 != null) {
                field_22533.method_6920(this.field_22540, this.field_22534.getTextureManager(), var10, var5 + 62, var6 + 24);
                field_22533.method_1549(this.field_22540, this.field_22534.getTextureManager(), var10, var5 + 62, var6 + 24);
            }

            field_22533.method_6920(this.field_22540, this.field_22534.getTextureManager(), var11, var5 + 120, var6 + 24);
            field_22533.method_1549(this.field_22540, this.field_22534.getTextureManager(), var11, var5 + 120, var6 + 24);
            field_22533.zOffset = 0.0F;
            GL11.glDisable(2896);
            if (this.isPointWithinBounds(36, 24, 16, 16, var1, var2)) {
                this.method_21928(var9, var1, var2);
            } else if (var10 != null && this.isPointWithinBounds(62, 24, 16, 16, var1, var2)) {
                this.method_21928(var10, var1, var2);
            } else if (this.isPointWithinBounds(120, 24, 16, 16, var1, var2)) {
                this.method_21928(var11, var1, var2);
            }

            GL11.glPopMatrix();
            GL11.glEnable(2896);
            GL11.glEnable(2929);
            DiffuseLighting.enableNormally();
        }
    }

    public Trader getTrader() {
        return this.trader;
    }
}

