package net.minecraft.client.gui.screen.inventory.menu;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.TraderMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.SelectTradeC2SPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_0818095;
import net.minecraft.unmapped.C_8673367;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.TradeOffers;

@Environment(EnvType.CLIENT)
public class VillagerScreen extends InventoryMenuScreen<TraderMenu> {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/villager2.png");
    private int f_8046816;
    private final VillagerScreen.PaginationButton[] f_7233237 = new VillagerScreen.PaginationButton[7];
    private int f_0577155;
    private boolean f_3285053;

    public VillagerScreen(TraderMenu traderMenu, PlayerInventory playerInventory, Text text) {
        super(traderMenu, playerInventory, text);
        this.backgroundWidth = 276;
    }

    private void m_8591688() {
        this.menu.setRecipeIndex(this.f_8046816);
        this.menu.m_7147090(this.f_8046816);
        this.minecraft.getNetworkHandler().sendPacket(new SelectTradeC2SPacket(this.f_8046816));
    }

    @Override
    protected void init() {
        super.init();
        int i = (this.width - this.backgroundWidth) / 2;
        int j = (this.height - this.backgroundHeight) / 2;
        int k = j + 16 + 2;

        for (int l = 0; l < 7; l++) {
            this.f_7233237[l] = this.addButton(new VillagerScreen.PaginationButton(i + 5, k, l, c_0818095 -> {
                if (c_0818095 instanceof VillagerScreen.PaginationButton) {
                    this.f_8046816 = ((VillagerScreen.PaginationButton)c_0818095).m_9130270() + this.f_0577155;
                    this.m_8591688();
                }
            }));
            k += 20;
        }
    }

    @Override
    protected void renderLabels(int i, int j) {
        int k = this.menu.m_0666496();
        int l = this.backgroundHeight - 94;
        if (k > 0 && k <= 5 && this.menu.m_5484774()) {
            String string = this.title.getFormattedString();
            String string2 = "- " + I18n.translate("merchant.level." + k);
            int m = this.font.getWidth(string);
            int n = this.font.getWidth(string2);
            int o = m + n + 3;
            int p = 49 + this.backgroundWidth / 2 - o / 2;
            this.font.draw(string, p, 6.0F, 4210752);
            this.font.draw(this.f_0748300.getDisplayName().getFormattedString(), 107.0F, l, 4210752);
            this.font.draw(string2, p + m + 3, 6.0F, 4210752);
        } else {
            String string3 = this.title.getFormattedString();
            this.font.draw(string3, 49 + this.backgroundWidth / 2 - this.font.getWidth(string3) / 2, 6.0F, 4210752);
            this.font.draw(this.f_0748300.getDisplayName().getFormattedString(), 107.0F, l, 4210752);
        }

        String string4 = I18n.translate("merchant.trades");
        int q = this.font.getWidth(string4);
        this.font.draw(string4, 5 - q / 2 + 48, 6.0F, 4210752);
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int k = (this.width - this.backgroundWidth) / 2;
        int l = (this.height - this.backgroundHeight) / 2;
        blit(k, l, this.blitOffset, 0.0F, 0.0F, this.backgroundWidth, this.backgroundHeight, 256, 512);
        TradeOffers tradeOffers = this.menu.m_5281913();
        if (!tradeOffers.isEmpty()) {
            int m = this.f_8046816;
            if (m < 0 || m >= tradeOffers.size()) {
                return;
            }

            TradeOffer tradeOffer = tradeOffers.get(m);
            if (tradeOffer.isDisabled()) {
                this.minecraft.getTextureManager().bind(MENU_LOCATION);
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.disableLighting();
                blit(this.x + 83 + 99, this.y + 35, this.blitOffset, 311.0F, 0.0F, 28, 21, 256, 512);
            }
        }
    }

    private void m_8152385(int i, int j, TradeOffer tradeOffer) {
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int k = this.menu.m_0666496();
        int l = this.menu.m_8884954();
        if (k < 5) {
            blit(i + 136, j + 16, this.blitOffset, 0.0F, 186.0F, 102, 5, 256, 512);
            int m = C_8673367.m_0421968(k);
            if (l >= m && C_8673367.m_3986103(k)) {
                int n = 100;
                float f = 100 / (C_8673367.m_1284589(k) - m);
                int o = MathHelper.floor(f * (l - m));
                blit(i + 136, j + 16, this.blitOffset, 0.0F, 191.0F, o + 1, 5, 256, 512);
                int p = this.menu.m_4264702();
                if (p > 0) {
                    int q = Math.min(MathHelper.floor(p * f), 100 - o);
                    blit(i + 136 + o + 1, j + 16 + 1, this.blitOffset, 2.0F, 182.0F, q, 3, 256, 512);
                }
            }
        }
    }

    private void m_1250719(int i, int j, TradeOffers tradeOffers) {
        Lighting.turnOff();
        int k = tradeOffers.size() + 1 - 7;
        if (k > 1) {
            int l = 139 - (27 + (k - 1) * 139 / k);
            int m = 1 + l / k + 139 / k;
            int n = 113;
            int o = Math.min(113, this.f_0577155 * m);
            if (this.f_0577155 == k - 1) {
                o = 113;
            }

            blit(i + 94, j + 18 + o, this.blitOffset, 0.0F, 199.0F, 6, 27, 256, 512);
        } else {
            blit(i + 94, j + 18, this.blitOffset, 6.0F, 199.0F, 6, 27, 256, 512);
        }

        Lighting.turnOnGui();
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        super.render(i, j, f);
        TradeOffers tradeOffers = this.menu.m_5281913();
        if (!tradeOffers.isEmpty()) {
            int k = (this.width - this.backgroundWidth) / 2;
            int l = (this.height - this.backgroundHeight) / 2;
            int m = l + 16 + 1;
            int n = k + 5 + 5;
            GlStateManager.pushMatrix();
            Lighting.turnOnGui();
            GlStateManager.enableRescaleNormal();
            GlStateManager.enableColorMaterial();
            GlStateManager.enableLighting();
            this.minecraft.getTextureManager().bind(MENU_LOCATION);
            this.m_1250719(k, l, tradeOffers);
            int o = 0;

            for (TradeOffer tradeOffer : tradeOffers) {
                if (!this.m_4625427(tradeOffers.size()) || o >= this.f_0577155 && o < 7 + this.f_0577155) {
                    ItemStack itemStack = tradeOffer.getPrimaryPayment();
                    ItemStack itemStack2 = tradeOffer.m_3311100();
                    ItemStack itemStack3 = tradeOffer.getSecondaryPayment();
                    ItemStack itemStack4 = tradeOffer.getResult();
                    this.itemRenderer.zOffset = 100.0F;
                    int p = m + 2;
                    this.m_9263348(itemStack2, itemStack, n, p);
                    if (!itemStack3.isEmpty()) {
                        this.itemRenderer.renderGuiItem(itemStack3, k + 5 + 35, p);
                        this.itemRenderer.renderGuiItemDecoration(this.font, itemStack3, k + 5 + 35, p);
                    }

                    this.m_6375600(tradeOffer, k, p);
                    this.itemRenderer.renderGuiItem(itemStack4, k + 5 + 68, p);
                    this.itemRenderer.renderGuiItemDecoration(this.font, itemStack4, k + 5 + 68, p);
                    this.itemRenderer.zOffset = 0.0F;
                    m += 20;
                    o++;
                } else {
                    o++;
                }
            }

            int q = this.f_8046816;
            TradeOffer tradeOffer2 = tradeOffers.get(q);
            GlStateManager.disableLighting();
            if (this.menu.m_5484774()) {
                this.m_8152385(k, l, tradeOffer2);
            }

            if (tradeOffer2.isDisabled() && this.isMouseInRegion(186, 35, 22, 21, i, j) && this.menu.m_2134084()) {
                this.renderTooltip(I18n.translate("merchant.deprecated"), i, j);
            }

            for (VillagerScreen.PaginationButton paginationButton : this.f_7233237) {
                if (paginationButton.isHovered()) {
                    paginationButton.renderToolTip(i, j);
                }

                paginationButton.visible = paginationButton.f_7848591 < this.menu.m_5281913().size();
            }

            GlStateManager.popMatrix();
            GlStateManager.enableLighting();
            GlStateManager.enableDepthTest();
            Lighting.turnOn();
        }

        this.renderTooltip(i, j);
    }

    private void m_6375600(TradeOffer tradeOffer, int i, int j) {
        Lighting.turnOff();
        GlStateManager.enableBlend();
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        if (tradeOffer.isDisabled()) {
            blit(i + 5 + 35 + 20, j + 3, this.blitOffset, 25.0F, 171.0F, 10, 9, 256, 512);
        } else {
            blit(i + 5 + 35 + 20, j + 3, this.blitOffset, 15.0F, 171.0F, 10, 9, 256, 512);
        }

        Lighting.turnOnGui();
    }

    private void m_9263348(ItemStack itemStack, ItemStack itemStack2, int i, int j) {
        this.itemRenderer.renderGuiItem(itemStack, i, j);
        if (itemStack2.getSize() == itemStack.getSize()) {
            this.itemRenderer.renderGuiItemDecoration(this.font, itemStack, i, j);
        } else {
            this.itemRenderer.renderGuiItemDecorations(this.font, itemStack2, i, j, itemStack2.getSize() == 1 ? "1" : null);
            this.itemRenderer.renderGuiItemDecorations(this.font, itemStack, i + 14, j, itemStack.getSize() == 1 ? "1" : null);
            this.minecraft.getTextureManager().bind(MENU_LOCATION);
            this.blitOffset += 300;
            Lighting.turnOff();
            blit(i + 7, j + 12, this.blitOffset, 0.0F, 176.0F, 9, 2, 256, 512);
            Lighting.turnOnGui();
            this.blitOffset -= 300;
        }
    }

    private boolean m_4625427(int i) {
        return i > 7;
    }

    @Override
    public boolean mouseScrolled(double d, double e, double f) {
        int i = this.menu.m_5281913().size();
        if (this.m_4625427(i)) {
            int j = i - 7;
            this.f_0577155 = (int)(this.f_0577155 - f);
            this.f_0577155 = MathHelper.clamp(this.f_0577155, 0, j);
        }

        return true;
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        int j = this.menu.m_5281913().size();
        if (this.f_3285053) {
            int k = this.y + 18;
            int l = k + 139;
            int m = j - 7;
            float h = ((float)e - k - 13.5F) / (l - k - 27.0F);
            h = h * m + 0.5F;
            this.f_0577155 = MathHelper.clamp((int)h, 0, m);
            return true;
        } else {
            return super.mouseDragged(d, e, i, f, g);
        }
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        this.f_3285053 = false;
        int j = (this.width - this.backgroundWidth) / 2;
        int k = (this.height - this.backgroundHeight) / 2;
        if (this.m_4625427(this.menu.m_5281913().size()) && d > j + 94 && d < j + 94 + 6 && e > k + 18 && e <= k + 18 + 139 + 1) {
            this.f_3285053 = true;
        }

        return super.mouseClicked(d, e, i);
    }

    @Environment(EnvType.CLIENT)
    class PaginationButton extends C_0818095 {
        final int f_7848591;

        public PaginationButton(int i, int j, int k, C_0818095.C_6298894 c_6298894) {
            super(i, j, 89, 20, "", c_6298894);
            this.f_7848591 = k;
            this.visible = false;
        }

        public int m_9130270() {
            return this.f_7848591;
        }

        @Override
        public void renderToolTip(int i, int j) {
            if (this.isHovered && VillagerScreen.this.menu.m_5281913().size() > this.f_7848591 + VillagerScreen.this.f_0577155) {
                if (i < this.x + 20) {
                    ItemStack itemStack = VillagerScreen.this.menu.m_5281913().get(this.f_7848591 + VillagerScreen.this.f_0577155).m_3311100();
                    VillagerScreen.this.renderTooltip(itemStack, i, j);
                } else if (i < this.x + 50 && i > this.x + 30) {
                    ItemStack itemStack2 = VillagerScreen.this.menu.m_5281913().get(this.f_7848591 + VillagerScreen.this.f_0577155).getSecondaryPayment();
                    if (!itemStack2.isEmpty()) {
                        VillagerScreen.this.renderTooltip(itemStack2, i, j);
                    }
                } else if (i > this.x + 65) {
                    ItemStack itemStack3 = VillagerScreen.this.menu.m_5281913().get(this.f_7848591 + VillagerScreen.this.f_0577155).getResult();
                    VillagerScreen.this.renderTooltip(itemStack3, i, j);
                }
            }
        }
    }
}

