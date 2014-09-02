package net.minecraft.client.gui.screen.ingame;

import com.mojang.blaze3d.platform.GlStateManager;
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
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TraderOfferList;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class VillagerTradingScreen extends HandledScreen {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier TEXTURE = new Identifier("textures/gui/container/villager.png");
    private Trader trader;
    private class_424 field_1406;
    private class_424 field_1407;
    private int page;
    private Text title;

    public VillagerTradingScreen(PlayerInventory var1, Trader var2, World var3) {
        super(new VillagerScreenHandler(var1, var2, var3));
        this.trader = var2;
        this.title = var2.getName();
    }

    @Override
    public void init() {
        super.init();
        int var1 = (this.width - this.backgroundWidth) / 2;
        int var2 = (this.height - this.backgroundHeight) / 2;
        this.buttons.add(this.field_1406 = new class_424(1, var1 + 120 + 27, var2 + 24 - 1, true));
        this.buttons.add(this.field_1407 = new class_424(2, var1 + 36 - 19, var2 + 24 - 1, false));
        this.field_1406.active = false;
        this.field_1407.active = false;
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        String var3 = this.title.asUnformattedString();
        this.textRenderer.draw(var3, this.backgroundWidth / 2 - this.textRenderer.getStringWidth(var3) / 2, 6, 4210752);
        this.textRenderer.draw(I18n.translate("container.inventory"), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    public void tick() {
        super.tick();
        TraderOfferList var1 = this.trader.getOffers(this.client.player);
        if (var1 != null) {
            this.field_1406.active = this.page < var1.size() - 1;
            this.field_1407.active = this.page > 0;
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        boolean var2 = false;
        if (var1 == this.field_1406) {
            this.page++;
            TraderOfferList var3 = this.trader.getOffers(this.client.player);
            if (var3 != null && this.page >= var3.size()) {
                this.page = var3.size() - 1;
            }

            var2 = true;
        } else if (var1 == this.field_1407) {
            this.page--;
            if (this.page < 0) {
                this.page = 0;
            }

            var2 = true;
        }

        if (var2) {
            ((VillagerScreenHandler)this.screenHandler).setRecipeIndex(this.page);
            PacketByteBuf var4 = new PacketByteBuf(Unpooled.buffer());
            var4.writeInt(this.page);
            this.client.getNetworkHandler().sendPacket(new CustomPayloadC2SPacket("MC|TrSel", var4));
        }
    }

    @Override
    protected void drawBackground(float var1, int var2, int var3) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.client.getTextureManager().bindTexture(TEXTURE);
        int var4 = (this.width - this.backgroundWidth) / 2;
        int var5 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
        TraderOfferList var6 = this.trader.getOffers(this.client.player);
        if (var6 != null && !var6.isEmpty()) {
            int var7 = this.page;
            if (var7 < 0 || var7 >= var6.size()) {
                return;
            }

            TradeOffer var8 = (TradeOffer)var6.get(var7);
            if (var8.isDisabled()) {
                this.client.getTextureManager().bindTexture(TEXTURE);
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.disableLighting();
                this.drawTexture(this.x + 83, this.y + 21, 212, 0, 28, 21);
                this.drawTexture(this.x + 83, this.y + 51, 212, 0, 28, 21);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        super.render(var1, var2, var3);
        TraderOfferList var4 = this.trader.getOffers(this.client.player);
        if (var4 != null && !var4.isEmpty()) {
            int var5 = (this.width - this.backgroundWidth) / 2;
            int var6 = (this.height - this.backgroundHeight) / 2;
            int var7 = this.page;
            TradeOffer var8 = (TradeOffer)var4.get(var7);
            ItemStack var9 = var8.getFirstStack();
            ItemStack var10 = var8.getSecondStack();
            ItemStack var11 = var8.getResult();
            GlStateManager.pushMatrix();
            DiffuseLighting.enable();
            GlStateManager.disableLighting();
            GlStateManager.enableRescaleNormal();
            GlStateManager.enableColorMaterial();
            GlStateManager.enableLighting();
            this.itemRenderer.zOffset = 100.0F;
            this.itemRenderer.renderInGuiWithOverrides(var9, var5 + 36, var6 + 24);
            this.itemRenderer.renderGuiItemOverlay(this.textRenderer, var9, var5 + 36, var6 + 24);
            if (var10 != null) {
                this.itemRenderer.renderInGuiWithOverrides(var10, var5 + 62, var6 + 24);
                this.itemRenderer.renderGuiItemOverlay(this.textRenderer, var10, var5 + 62, var6 + 24);
            }

            this.itemRenderer.renderInGuiWithOverrides(var11, var5 + 120, var6 + 24);
            this.itemRenderer.renderGuiItemOverlay(this.textRenderer, var11, var5 + 120, var6 + 24);
            this.itemRenderer.zOffset = 0.0F;
            GlStateManager.disableLighting();
            if (this.isPointWithinBounds(36, 24, 16, 16, var1, var2) && var9 != null) {
                this.renderTooltip(var9, var1, var2);
            } else if (var10 != null && this.isPointWithinBounds(62, 24, 16, 16, var1, var2) && var10 != null) {
                this.renderTooltip(var10, var1, var2);
            } else if (var11 != null && this.isPointWithinBounds(120, 24, 16, 16, var1, var2) && var11 != null) {
                this.renderTooltip(var11, var1, var2);
            } else if (var8.isDisabled() && (this.isPointWithinBounds(83, 21, 28, 21, var1, var2) || this.isPointWithinBounds(83, 51, 28, 21, var1, var2))) {
                this.renderTooltip(I18n.translate("merchant.deprecated"), var1, var2);
            }

            GlStateManager.popMatrix();
            GlStateManager.enableLighting();
            GlStateManager.enableDepthTest();
            DiffuseLighting.enableNormally();
        }
    }

    public Trader getTrader() {
        return this.trader;
    }
}

