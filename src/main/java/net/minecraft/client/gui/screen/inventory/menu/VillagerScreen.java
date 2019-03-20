package net.minecraft.client.gui.screen.inventory.menu;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.TraderMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.SelectTradeC2SPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_01559903;
import net.minecraft.unmapped.C_56505508;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.TradeOffers;

@Environment(EnvType.CLIENT)
public class VillagerScreen extends InventoryMenuScreen<TraderMenu> {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/villager.png");
    private VillagerScreen.PaginationButton buttonForward;
    private VillagerScreen.PaginationButton buttonBack;
    private int currentPage;

    public VillagerScreen(TraderMenu traderMenu, PlayerInventory playerInventory, Text text) {
        super(traderMenu, playerInventory, text);
    }

    private void m_05451574() {
        this.menu.setRecipeIndex(this.currentPage);
        this.minecraft.getNetworkHandler().sendPacket(new SelectTradeC2SPacket(this.currentPage));
    }

    @Override
    protected void init() {
        super.init();
        int i = (this.width - this.backgroundWidth) / 2;
        int j = (this.height - this.backgroundHeight) / 2;
        this.buttonForward = this.addButton(new VillagerScreen.PaginationButton(i + 120 + 27, j + 24 - 1, true) {
            @Override
            public void m_83430595() {
                VillagerScreen.this.currentPage++;
                TradeOffers tradeOffers = VillagerScreen.this.menu.m_90245263();
                if (tradeOffers != null && VillagerScreen.this.currentPage >= tradeOffers.size()) {
                    VillagerScreen.this.currentPage = tradeOffers.size() - 1;
                }

                VillagerScreen.this.m_05451574();
            }
        });
        this.buttonBack = this.addButton(new VillagerScreen.PaginationButton(i + 36 - 19, j + 24 - 1, false) {
            @Override
            public void m_83430595() {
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
        int k = this.menu.m_04129758();
        if (k > 0 && k <= 5 && this.menu.m_40457464()) {
            String string = this.f_38434764.getFormattedString();
            String string2 = "- " + I18n.translate("merchant.level." + k);
            int l = this.textRenderer.getWidth(string);
            int m = this.textRenderer.getWidth(string2);
            int n = l + m + 3;
            int o = this.backgroundWidth / 2 - n / 2;
            this.textRenderer.draw(string, o, 6.0F, 4210752);
            this.textRenderer.draw(this.f_62286912.getDisplayName().getFormattedString(), 8.0F, this.backgroundHeight - 96 + 2, 4210752);
            this.textRenderer.draw(string2, o + l + 3, 6.0F, 4210752);
        } else {
            String string3 = this.f_38434764.getFormattedString();
            this.textRenderer.draw(string3, this.backgroundWidth / 2 - this.textRenderer.getWidth(string3) / 2, 6.0F, 4210752);
            this.textRenderer.draw(this.f_62286912.getDisplayName().getFormattedString(), 8.0F, this.backgroundHeight - 96 + 2, 4210752);
        }
    }

    @Override
    public void tick() {
        super.tick();
        TradeOffers tradeOffers = this.menu.m_90245263();
        this.buttonForward.active = this.currentPage < tradeOffers.size() - 1;
        this.buttonBack.active = this.currentPage > 0;
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int k = (this.width - this.backgroundWidth) / 2;
        int l = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(k, l, 0, 0, this.backgroundWidth, this.backgroundHeight);
        TradeOffers tradeOffers = this.menu.m_90245263();
        if (!tradeOffers.isEmpty()) {
            int m = this.currentPage;
            if (m < 0 || m >= tradeOffers.size()) {
                return;
            }

            TradeOffer tradeOffer = tradeOffers.get(m);
            if (tradeOffer.isDisabled()) {
                this.minecraft.getTextureManager().bind(MENU_LOCATION);
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.disableLighting();
                this.drawTexture(this.x + 83, this.y + 21, 212, 0, 28, 21);
                this.drawTexture(this.x + 83, this.y + 51, 212, 0, 28, 21);
            }
        }
    }

    private void m_74129951(int i, int j, TradeOffer tradeOffer) {
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int k = this.menu.m_04129758();
        int l = this.menu.m_93261412();
        if (k < 5) {
            this.drawTexture(i + 37, j + 16, 0, 186, 102, 5);
            int m = C_56505508.m_00832838(k);
            if (l >= m && C_56505508.m_47168661(k)) {
                int n = 100;
                float f = 100 / (C_56505508.m_24207026(k) - m);
                int o = MathHelper.floor(f * (l - m));
                this.drawTexture(i + 37, j + 16, 0, 191, o + 1, 5);
                int p = this.menu.m_63125192();
                if (p > 0) {
                    int q = Math.min(MathHelper.floor(p * f), 100 - o);
                    this.drawTexture(i + 37 + o + 1, j + 16 + 1, 2, 182, q, 3);
                }
            }
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        super.render(i, j, f);
        TradeOffers tradeOffers = this.menu.m_90245263();
        if (!tradeOffers.isEmpty()) {
            int k = (this.width - this.backgroundWidth) / 2;
            int l = (this.height - this.backgroundHeight) / 2;
            int m = this.currentPage;
            TradeOffer tradeOffer = tradeOffers.get(m);
            ItemStack itemStack = tradeOffer.getPrimaryPayment();
            ItemStack itemStack2 = tradeOffer.m_41068099();
            ItemStack itemStack3 = tradeOffer.getSecondaryPayment();
            ItemStack itemStack4 = tradeOffer.getResult();
            GlStateManager.pushMatrix();
            Lighting.turnOnGui();
            GlStateManager.disableLighting();
            GlStateManager.enableRescaleNormal();
            GlStateManager.enableColorMaterial();
            GlStateManager.enableLighting();
            this.itemRenderer.zOffset = 100.0F;
            this.itemRenderer.renderGuiItem(itemStack2, k + 36, l + 24);
            if (itemStack.getSize() == itemStack2.getSize()) {
                this.itemRenderer.renderGuiItemDecoration(this.textRenderer, itemStack2, k + 36, l + 24);
            } else {
                this.itemRenderer.renderGuiItemDecorations(this.textRenderer, itemStack, k + 36, l + 24, itemStack.getSize() == 1 ? "1" : null);
                this.itemRenderer.renderGuiItemDecorations(this.textRenderer, itemStack2, k + 36 + 14, l + 24, itemStack2.getSize() == 1 ? "1" : null);
                this.minecraft.getTextureManager().bind(MENU_LOCATION);
                this.drawOffset += 300.0F;
                this.drawTexture(k + 36 + 7, l + 24 + 13, 0, 176, 9, 2);
                this.drawOffset -= 300.0F;
            }

            if (!itemStack3.isEmpty()) {
                this.itemRenderer.renderGuiItem(itemStack3, k + 62, l + 24);
                this.itemRenderer.renderGuiItemDecoration(this.textRenderer, itemStack3, k + 62, l + 24);
            }

            this.itemRenderer.renderGuiItem(itemStack4, k + 120, l + 24);
            this.itemRenderer.renderGuiItemDecoration(this.textRenderer, itemStack4, k + 120, l + 24);
            this.itemRenderer.zOffset = 0.0F;
            GlStateManager.disableLighting();
            if (this.menu.m_40457464()) {
                this.m_74129951(k, l, tradeOffer);
            }

            if (this.isMouseInRegion(36, 24, 16, 16, i, j) && !itemStack2.isEmpty()) {
                this.renderTooltip(itemStack2, i, j);
            } else if (!itemStack3.isEmpty() && this.isMouseInRegion(62, 24, 16, 16, i, j)) {
                this.renderTooltip(itemStack3, i, j);
            } else if (!itemStack4.isEmpty() && this.isMouseInRegion(120, 24, 16, 16, i, j)) {
                this.renderTooltip(itemStack4, i, j);
            } else if (tradeOffer.isDisabled() && (this.isMouseInRegion(83, 21, 28, 21, i, j) || this.isMouseInRegion(83, 51, 28, 21, i, j))) {
                this.renderTooltip(I18n.translate("merchant.deprecated"), i, j);
            }

            GlStateManager.popMatrix();
            GlStateManager.enableLighting();
            GlStateManager.enableDepth();
            Lighting.turnOn();
        }

        this.renderTooltip(i, j);
    }

    @Environment(EnvType.CLIENT)
    abstract static class PaginationButton extends C_01559903 {
        private final boolean hasHeight;

        public PaginationButton(int i, int j, boolean bl) {
            super(i, j, 12, 19, "");
            this.hasHeight = bl;
        }

        @Override
        public void renderButton(int i, int j, float f) {
            Minecraft.getInstance().getTextureManager().bind(VillagerScreen.MENU_LOCATION);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            int k = 0;
            int l = 176;
            if (!this.active) {
                l += this.width * 2;
            } else if (this.isHovered()) {
                l += this.width;
            }

            if (!this.hasHeight) {
                k += this.height;
            }

            this.drawTexture(this.x, this.y, l, k, this.width, this.height);
        }
    }
}

