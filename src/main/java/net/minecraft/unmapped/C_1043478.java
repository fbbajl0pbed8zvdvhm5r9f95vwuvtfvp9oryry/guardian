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
public class C_1043478 extends InventoryMenuScreen<C_2284157> {
    private static final Identifier f_2353411 = new Identifier("textures/gui/container/stonecutter.png");
    private float f_0710702;
    private boolean f_6100563;
    private int f_9650213;
    private boolean f_2151891;

    public C_1043478(C_2284157 c_2284157, PlayerInventory playerInventory, Text text) {
        super(c_2284157, playerInventory, text);
        c_2284157.m_8028676(this::m_0739935);
    }

    @Override
    public void render(int i, int j, float f) {
        super.render(i, j, f);
        this.renderTooltip(i, j);
    }

    @Override
    protected void renderLabels(int i, int j) {
        this.textRenderer.draw(this.f_5314249.getFormattedString(), 8.0F, 4.0F, 4210752);
        this.textRenderer.draw(this.f_0748300.getDisplayName().getFormattedString(), 8.0F, this.backgroundHeight - 94, 4210752);
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        this.renderBackground();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(f_2353411);
        int k = this.x;
        int l = this.y;
        this.drawTexture(k, l, 0, 0, this.backgroundWidth, this.backgroundHeight);
        int m = (int)(41.0F * this.f_0710702);
        this.drawTexture(k + 119, l + 15 + m, 176 + (this.m_4027356() ? 0 : 12), 0, 12, 15);
        int n = this.x + 52;
        int o = this.y + 14;
        int p = this.f_9650213 + 12;
        this.m_4037806(i, j, n, o, p);
        this.m_6934014(n, o, p);
    }

    private void m_4037806(int i, int j, int k, int l, int m) {
        for (int n = this.f_9650213; n < m && n < this.menu.m_7370321(); n++) {
            int o = n - this.f_9650213;
            int p = k + o % 4 * 16;
            int q = o / 4;
            int r = l + q * 18 + 2;
            int s = this.backgroundHeight;
            if (n == this.menu.m_2969396()) {
                s += 18;
            } else if (i >= p && j >= r && i < p + 16 && j < r + 18) {
                s += 36;
            }

            this.drawTexture(p, r - 1, 0, s, 16, 18);
        }
    }

    private void m_6934014(int i, int j, int k) {
        Lighting.turnOnGui();
        List<StonecutterRecipe> list = this.menu.m_8340928();

        for (int l = this.f_9650213; l < k && l < this.menu.m_7370321(); l++) {
            int m = l - this.f_9650213;
            int n = i + m % 4 * 16;
            int o = m / 4;
            int p = j + o * 18 + 2;
            this.minecraft.getItemRenderer().renderGuiItem(list.get(l).getResult(), n, p);
        }

        Lighting.turnOff();
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        this.f_6100563 = false;
        if (this.f_2151891) {
            int j = this.x + 52;
            int k = this.y + 14;
            int l = this.f_9650213 + 12;

            for (int m = this.f_9650213; m < l; m++) {
                int n = m - this.f_9650213;
                double f = d - (j + n % 4 * 16);
                double g = e - (k + n / 4 * 18);
                if (f >= 0.0 && g >= 0.0 && f < 16.0 && g < 18.0 && this.menu.onButtonClick(this.minecraft.player, m)) {
                    Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.of(SoundEvents.f_0551816, 1.0F));
                    this.minecraft.interactionManager.clickMenuButton(this.menu.networkId, m);
                    return true;
                }
            }

            j = this.x + 119;
            k = this.y + 9;
            if (d >= j && d < j + 12 && e >= k && e < k + 54) {
                this.f_6100563 = true;
            }
        }

        return super.mouseClicked(d, e, i);
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        if (this.f_6100563 && this.m_4027356()) {
            int j = this.y + 14;
            int k = j + 54;
            this.f_0710702 = ((float)e - j - 7.5F) / (k - j - 15.0F);
            this.f_0710702 = MathHelper.clamp(this.f_0710702, 0.0F, 1.0F);
            this.f_9650213 = (int)(this.f_0710702 * this.m_8013675() + 0.5) * 4;
            return true;
        } else {
            return super.mouseDragged(d, e, i, f, g);
        }
    }

    @Override
    public boolean mouseScrolled(double d, double e, double f) {
        if (this.m_4027356()) {
            int i = this.m_8013675();
            this.f_0710702 = (float)(this.f_0710702 - f / i);
            this.f_0710702 = MathHelper.clamp(this.f_0710702, 0.0F, 1.0F);
            this.f_9650213 = (int)(this.f_0710702 * i + 0.5) * 4;
        }

        return true;
    }

    private boolean m_4027356() {
        return this.f_2151891 && this.menu.m_7370321() > 12;
    }

    protected int m_8013675() {
        return (this.menu.m_7370321() + 4 - 1) / 4 - 3;
    }

    private void m_0739935() {
        this.f_2151891 = this.menu.m_2966042();
        if (!this.f_2151891) {
            this.f_0710702 = 0.0F;
            this.f_9650213 = 0;
        }
    }
}

