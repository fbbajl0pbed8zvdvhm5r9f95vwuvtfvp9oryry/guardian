package net.minecraft.client.gui.screen.inventory.menu;

import io.netty.buffer.Unpooled;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.TraderMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.TradeOffers;
import net.minecraft.world.village.trade.Trader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class VillagerScreen extends InventoryMenuScreen {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/villager.png");
    private Trader trader;
    private VillagerScreen__PaginationButton buttonForward;
    private VillagerScreen__PaginationButton buttonBack;
    private int currentPage;
    private Text name;

    public VillagerScreen(PlayerInventory var1, Trader var2, World var3) {
        super(new TraderMenu(var1, var2, var3));
        this.trader = var2;
        this.name = var2.getDisplayName();
    }

    @Override
    public void init() {
        super.init();
        int var1 = (this.width - this.backgroundWidth) / 2;
        int var2 = (this.height - this.backgroundHeight) / 2;
        this.buttons.add(this.buttonForward = new VillagerScreen__PaginationButton(1, var1 + 120 + 27, var2 + 24 - 1, true));
        this.buttons.add(this.buttonBack = new VillagerScreen__PaginationButton(2, var1 + 36 - 19, var2 + 24 - 1, false));
        this.buttonForward.active = false;
        this.buttonBack.active = false;
    }

    @Override
    protected void renderLabels(int var1, int var2) {
        String var3 = this.name.getString();
        this.textRenderer.draw(var3, this.backgroundWidth / 2 - this.textRenderer.getWidth(var3) / 2, 6, 4210752);
        this.textRenderer.draw(I18n.translate("container.inventory"), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    public void tick() {
        super.tick();
        TradeOffers var1 = this.trader.getOffers(this.minecraft.player);
        if (var1 != null) {
            this.buttonForward.active = this.currentPage < var1.size() - 1;
            this.buttonBack.active = this.currentPage > 0;
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        boolean var2 = false;
        if (var1 == this.buttonForward) {
            this.currentPage++;
            TradeOffers var3 = this.trader.getOffers(this.minecraft.player);
            if (var3 != null && this.currentPage >= var3.size()) {
                this.currentPage = var3.size() - 1;
            }

            var2 = true;
        } else if (var1 == this.buttonBack) {
            this.currentPage--;
            if (this.currentPage < 0) {
                this.currentPage = 0;
            }

            var2 = true;
        }

        if (var2) {
            ((TraderMenu)this.menu).setRecipeIndex(this.currentPage);
            PacketByteBuf var10 = new PacketByteBuf(Unpooled.buffer());

            try {
                var10.writeInt(this.currentPage);
                this.minecraft.getNetworkHandler().sendPacket(new CustomPayloadC2SPacket("MC|TrSel", var10));
            } catch (Exception var8) {
                LOGGER.error("Couldn't send trade info", var8);
            } finally {
                var10.release();
            }
        }
    }

    @Override
    protected void renderMenuBackground(float var1, int var2, int var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int var4 = (this.width - this.backgroundWidth) / 2;
        int var5 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
        TradeOffers var6 = this.trader.getOffers(this.minecraft.player);
        if (var6 != null && !var6.isEmpty()) {
            int var7 = this.currentPage;
            if (var7 < 0 || var7 >= var6.size()) {
                return;
            }

            TradeOffer var8 = (TradeOffer)var6.get(var7);
            if (var8.isDisabled()) {
                this.minecraft.getTextureManager().bind(MENU_LOCATION);
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                GL11.glDisable(2896);
                this.drawTexture(this.x + 83, this.y + 21, 212, 0, 28, 21);
                this.drawTexture(this.x + 83, this.y + 51, 212, 0, 28, 21);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        super.render(var1, var2, var3);
        TradeOffers var4 = this.trader.getOffers(this.minecraft.player);
        if (var4 != null && !var4.isEmpty()) {
            int var5 = (this.width - this.backgroundWidth) / 2;
            int var6 = (this.height - this.backgroundHeight) / 2;
            int var7 = this.currentPage;
            TradeOffer var8 = (TradeOffer)var4.get(var7);
            ItemStack var9 = var8.getPrimaryPayment();
            ItemStack var10 = var8.getSecondaryPayment();
            ItemStack var11 = var8.getResult();
            GL11.glPushMatrix();
            Lighting.turnOnGui();
            GL11.glDisable(2896);
            GL11.glEnable(32826);
            GL11.glEnable(2903);
            GL11.glEnable(2896);
            itemRenderer.zOffset = 100.0F;
            itemRenderer.renderGuiItemWithEnchantmentGlint(this.textRenderer, this.minecraft.getTextureManager(), var9, var5 + 36, var6 + 24);
            itemRenderer.renderGuiItemDecoration(this.textRenderer, this.minecraft.getTextureManager(), var9, var5 + 36, var6 + 24);
            if (var10 != null) {
                itemRenderer.renderGuiItemWithEnchantmentGlint(this.textRenderer, this.minecraft.getTextureManager(), var10, var5 + 62, var6 + 24);
                itemRenderer.renderGuiItemDecoration(this.textRenderer, this.minecraft.getTextureManager(), var10, var5 + 62, var6 + 24);
            }

            itemRenderer.renderGuiItemWithEnchantmentGlint(this.textRenderer, this.minecraft.getTextureManager(), var11, var5 + 120, var6 + 24);
            itemRenderer.renderGuiItemDecoration(this.textRenderer, this.minecraft.getTextureManager(), var11, var5 + 120, var6 + 24);
            itemRenderer.zOffset = 0.0F;
            GL11.glDisable(2896);
            if (this.isMouseInRegion(36, 24, 16, 16, var1, var2) && var9 != null) {
                this.renderTooltip(var9, var1, var2);
            } else if (var10 != null && this.isMouseInRegion(62, 24, 16, 16, var1, var2) && var10 != null) {
                this.renderTooltip(var10, var1, var2);
            } else if (var11 != null && this.isMouseInRegion(120, 24, 16, 16, var1, var2) && var11 != null) {
                this.renderTooltip(var11, var1, var2);
            } else if (var8.isDisabled() && (this.isMouseInRegion(83, 21, 28, 21, var1, var2) || this.isMouseInRegion(83, 51, 28, 21, var1, var2))) {
                this.renderTooltip(I18n.translate("merchant.deprecated"), var1, var2);
            }

            GL11.glPopMatrix();
            GL11.glEnable(2896);
            GL11.glEnable(2929);
            Lighting.turnOn();
        }
    }

    public Trader getTrader() {
        return this.trader;
    }
}

