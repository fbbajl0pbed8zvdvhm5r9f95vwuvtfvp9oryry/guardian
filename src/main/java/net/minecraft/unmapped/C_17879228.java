package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.inventory.menu.InventoryMenuScreen;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.crafting.recipe.StonecutterRecipe;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_17879228 extends InventoryMenuScreen<C_98375408> {
    private static final Identifier f_23595925 = new Identifier("textures/gui/container/stonecutter.png");
    private float f_35362067;
    private boolean f_23499637;
    private int f_49990028;
    private boolean f_66549981;

    public C_17879228(C_98375408 c_98375408, PlayerInventory playerInventory, Text text) {
        super(c_98375408, playerInventory, text);
        c_98375408.m_77070010(this::m_17433226);
    }

    @Override
    public void render(int i, int j, float f) {
        super.render(i, j, f);
        this.renderTooltip(i, j);
    }

    @Override
    protected void renderLabels(int i, int j) {
        this.textRenderer.draw(this.f_89436361.getFormattedString(), 8.0F, 4.0F, 4210752);
        this.textRenderer.draw(this.f_62286912.getDisplayName().getFormattedString(), 8.0F, this.backgroundHeight - 94, 4210752);
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        this.renderBackground();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(f_23595925);
        int k = this.x;
        int l = this.y;
        this.drawTexture(k, l, 0, 0, this.backgroundWidth, this.backgroundHeight);
        int m = (int)(41.0F * this.f_35362067);
        this.drawTexture(k + 119, l + 15 + m, 176 + (this.m_54955825() ? 0 : 12), 0, 12, 15);
        int n = this.x + 52;
        int o = this.y + 14;
        int p = this.f_49990028 + 12;
        this.m_00066294(i, j, n, o, p);
        this.m_95679278(n, o, p);
    }

    private void m_00066294(int i, int j, int k, int l, int m) {
        for (int n = this.f_49990028; n < m && n < this.menu.m_70812808(); n++) {
            int o = n - this.f_49990028;
            int p = k + o % 4 * 16;
            int q = o / 4;
            int r = l + q * 18 + 2;
            int s = this.backgroundHeight;
            if (n == this.menu.m_32434488()) {
                s += 18;
            } else if (i >= p && j >= r && i < p + 16 && j < r + 18) {
                s += 36;
            }

            this.drawTexture(p, r - 1, 0, s, 16, 18);
        }
    }

    private void m_95679278(int i, int j, int k) {
        Lighting.turnOnGui();
        List<StonecutterRecipe> list = this.menu.m_99354586();

        for (int l = this.f_49990028; l < k && l < this.menu.m_70812808(); l++) {
            int m = l - this.f_49990028;
            int n = i + m % 4 * 16;
            int o = m / 4;
            int p = j + o * 18 + 2;
            this.minecraft.getItemRenderer().renderGuiItem(list.get(l).getResult(), n, p);
        }

        Lighting.turnOff();
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        this.f_23499637 = false;
        if (this.f_66549981) {
            int j = this.x + 52;
            int k = this.y + 14;
            int l = this.f_49990028 + 12;

            for (int m = this.f_49990028; m < l; m++) {
                int n = m - this.f_49990028;
                double f = d - (j + n % 4 * 16);
                double g = e - (k + n / 4 * 18);
                if (f >= 0.0 && g >= 0.0 && f < 16.0 && g < 18.0 && this.menu.onButtonClick(this.minecraft.player, m)) {
                    Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.of(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0F));
                    this.minecraft.interactionManager.clickMenuButton(this.menu.networkId, m);
                    return true;
                }
            }

            j = this.x + 119;
            k = this.y + 9;
            if (d >= j && d < j + 12 && e >= k && e < k + 54) {
                this.f_23499637 = true;
            }
        }

        return super.mouseClicked(d, e, i);
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        if (this.f_23499637 && this.m_54955825()) {
            int j = this.y + 14;
            int k = j + 54;
            this.f_35362067 = ((float)e - j - 7.5F) / (k - j - 15.0F);
            this.f_35362067 = MathHelper.clamp(this.f_35362067, 0.0F, 1.0F);
            this.f_49990028 = (int)(this.f_35362067 * this.m_52035051() + 0.5) * 4;
            return true;
        } else {
            return super.mouseDragged(d, e, i, f, g);
        }
    }

    @Override
    public boolean mouseScrolled(double d, double e, double f) {
        if (this.m_54955825()) {
            int i = this.m_52035051();
            this.f_35362067 = (float)(this.f_35362067 - f / i);
            this.f_35362067 = MathHelper.clamp(this.f_35362067, 0.0F, 1.0F);
            this.f_49990028 = (int)(this.f_35362067 * i + 0.5) * 4;
        }

        return true;
    }

    private boolean m_54955825() {
        return this.f_66549981 && this.menu.m_70812808() > 12;
    }

    protected int m_52035051() {
        return (this.menu.m_70812808() + 4 - 1) / 4 - 3;
    }

    private void m_17433226() {
        this.f_66549981 = this.menu.m_19830447();
        if (!this.f_66549981) {
            this.f_35362067 = 0.0F;
            this.f_49990028 = 0;
        }
    }
}

