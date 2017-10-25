package net.minecraft.client.gui.screen.inventory.menu;

import io.netty.buffer.Unpooled;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.TraderMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.TradeOffers;
import net.minecraft.world.village.trade.Trader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class VillagerScreen extends InventoryMenuScreen {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/villager.png");
    private final Trader trader;
    private VillagerScreen.PaginationButton buttonForward;
    private VillagerScreen.PaginationButton buttonBack;
    private int currentPage;
    private final Text name;

    public VillagerScreen(PlayerInventory playerInventory, Trader trader, World world) {
        super(new TraderMenu(playerInventory, trader, world));
        this.trader = trader;
        this.name = trader.getDisplayName();
    }

    private void m_05451574() {
        ((TraderMenu)this.menu).setRecipeIndex(this.currentPage);
        PacketByteBuf packetByteBuf = new PacketByteBuf(Unpooled.buffer());
        packetByteBuf.writeInt(this.currentPage);
        this.minecraft.getNetworkHandler().sendPacket(new CustomPayloadC2SPacket("MC|TrSel", packetByteBuf));
    }

    @Override
    protected void init() {
        super.init();
        int i = (this.width - this.backgroundWidth) / 2;
        int j = (this.height - this.backgroundHeight) / 2;
        this.buttonForward = this.addButton(new VillagerScreen.PaginationButton(1, i + 120 + 27, j + 24 - 1, true) {
            @Override
            public void click(double d, double e) {
                VillagerScreen.this.currentPage++;
                TradeOffers tradeOffers = VillagerScreen.this.trader.getOffers(VillagerScreen.this.minecraft.player);
                if (tradeOffers != null && VillagerScreen.this.currentPage >= tradeOffers.size()) {
                    VillagerScreen.this.currentPage = tradeOffers.size() - 1;
                }

                VillagerScreen.this.m_05451574();
            }
        });
        this.buttonBack = this.addButton(new VillagerScreen.PaginationButton(2, i + 36 - 19, j + 24 - 1, false) {
            @Override
            public void click(double d, double e) {
                VillagerScreen.this.currentPage--;
                if (VillagerScreen.this.currentPage < 0) {
                    VillagerScreen.this.currentPage = 0;
                }

                VillagerScreen.this.m_05451574();
            }
        });
        this.buttonForward.active = false;
        this.buttonBack.active = false;
    }

    @Override
    protected void renderLabels(int i, int j) {
        String string = this.name.getString();
        this.textRenderer.draw(string, this.backgroundWidth / 2 - this.textRenderer.getWidth(string) / 2, 6, 4210752);
        this.textRenderer.draw(I18n.translate("container.inventory"), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    public void tick() {
        super.tick();
        TradeOffers tradeOffers = this.trader.getOffers(this.minecraft.player);
        if (tradeOffers != null) {
            this.buttonForward.active = this.currentPage < tradeOffers.size() - 1;
            this.buttonBack.active = this.currentPage > 0;
        }
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int k = (this.width - this.backgroundWidth) / 2;
        int l = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(k, l, 0, 0, this.backgroundWidth, this.backgroundHeight);
        TradeOffers tradeOffers = this.trader.getOffers(this.minecraft.player);
        if (tradeOffers != null && !tradeOffers.isEmpty()) {
            int m = this.currentPage;
            if (m < 0 || m >= tradeOffers.size()) {
                return;
            }

            TradeOffer tradeOffer = tradeOffers.get(m);
            if (tradeOffer.isDisabled()) {
                this.minecraft.getTextureManager().bind(MENU_LOCATION);
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.disableLighting();
                this.drawTexture(this.x + 83, this.y + 21, 212, 0, 28, 21);
                this.drawTexture(this.x + 83, this.y + 51, 212, 0, 28, 21);
            }
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        super.render(i, j, f);
        TradeOffers tradeOffers = this.trader.getOffers(this.minecraft.player);
        if (tradeOffers != null && !tradeOffers.isEmpty()) {
            int k = (this.width - this.backgroundWidth) / 2;
            int l = (this.height - this.backgroundHeight) / 2;
            int m = this.currentPage;
            TradeOffer tradeOffer = tradeOffers.get(m);
            ItemStack itemStack = tradeOffer.getPrimaryPayment();
            ItemStack itemStack2 = tradeOffer.getSecondaryPayment();
            ItemStack itemStack3 = tradeOffer.getResult();
            GlStateManager.pushMatrix();
            Lighting.turnOnGui();
            GlStateManager.disableLighting();
            GlStateManager.enableRescaleNormal();
            GlStateManager.enableColorMaterial();
            GlStateManager.enableLighting();
            this.itemRenderer.zOffset = 100.0F;
            this.itemRenderer.renderGuiItem(itemStack, k + 36, l + 24);
            this.itemRenderer.renderGuiItemDecoration(this.textRenderer, itemStack, k + 36, l + 24);
            if (!itemStack2.isEmpty()) {
                this.itemRenderer.renderGuiItem(itemStack2, k + 62, l + 24);
                this.itemRenderer.renderGuiItemDecoration(this.textRenderer, itemStack2, k + 62, l + 24);
            }

            this.itemRenderer.renderGuiItem(itemStack3, k + 120, l + 24);
            this.itemRenderer.renderGuiItemDecoration(this.textRenderer, itemStack3, k + 120, l + 24);
            this.itemRenderer.zOffset = 0.0F;
            GlStateManager.disableLighting();
            if (this.isMouseInRegion(36, 24, 16, 16, i, j) && !itemStack.isEmpty()) {
                this.renderTooltip(itemStack, i, j);
            } else if (!itemStack2.isEmpty() && this.isMouseInRegion(62, 24, 16, 16, i, j) && !itemStack2.isEmpty()) {
                this.renderTooltip(itemStack2, i, j);
            } else if (!itemStack3.isEmpty() && this.isMouseInRegion(120, 24, 16, 16, i, j) && !itemStack3.isEmpty()) {
                this.renderTooltip(itemStack3, i, j);
            } else if (tradeOffer.isDisabled() && (this.isMouseInRegion(83, 21, 28, 21, i, j) || this.isMouseInRegion(83, 51, 28, 21, i, j))) {
                this.renderTooltip(I18n.translate("merchant.deprecated"), i, j);
            }

            GlStateManager.popMatrix();
            GlStateManager.enableLighting();
            GlStateManager.enableDepthTest();
            Lighting.turnOn();
        }

        this.renderTooltip(i, j);
    }

    public Trader getTrader() {
        return this.trader;
    }

    @Environment(EnvType.CLIENT)
    abstract static class PaginationButton extends ButtonWidget {
        private final boolean hasHeight;

        public PaginationButton(int i, int j, int k, boolean bl) {
            super(i, j, k, 12, 19, "");
            this.hasHeight = bl;
        }

        @Override
        public void render(int i, int j, float f) {
            if (this.visible) {
                Minecraft.getInstance().getTextureManager().bind(VillagerScreen.MENU_LOCATION);
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                boolean bl = i >= this.x && j >= this.y && i < this.x + this.width && j < this.y + this.height;
                int k = 0;
                int l = 176;
                if (!this.active) {
                    l += this.width * 2;
                } else if (bl) {
                    l += this.width;
                }

                if (!this.hasHeight) {
                    k += this.height;
                }

                this.drawTexture(this.x, this.y, l, k, this.width, this.height);
            }
        }
    }
}

