package net.minecraft.realms;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.unmapped.C_13865880;
import net.minecraft.unmapped.C_40362503;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsScreenProxy extends Screen {
    private final RealmsScreen delegate;
    private static final Logger f_37798251 = LogManager.getLogger();

    public RealmsScreenProxy(RealmsScreen realmsScreen) {
        this.delegate = realmsScreen;
    }

    public RealmsScreen getDelegate() {
        return this.delegate;
    }

    @Override
    public void init(Minecraft minecraft, int i, int j) {
        this.delegate.init(minecraft, i, j);
        super.init(minecraft, i, j);
    }

    @Override
    protected void init() {
        this.delegate.init();
        super.init();
    }

    public void drawCenteredString(String string, int i, int j, int k) {
        super.drawCenteredString(this.textRenderer, string, i, j, k);
    }

    public void m_05581791(String string, int i, int j, int k, boolean bl) {
        if (bl) {
            super.drawString(this.textRenderer, string, i, j, k);
        } else {
            this.textRenderer.draw(string, i, j, k);
        }
    }

    @Override
    public void drawTexture(int i, int j, int k, int l, int m, int n) {
        this.delegate.drawTexture(i, j, k, l, m, n);
        super.drawTexture(i, j, k, l, m, n);
    }

    @Override
    public void fillGradient(int i, int j, int k, int l, int m, int n) {
        super.fillGradient(i, j, k, l, m, n);
    }

    @Override
    public void renderBackground() {
        super.renderBackground();
    }

    @Override
    public boolean shouldPauseGame() {
        return super.shouldPauseGame();
    }

    @Override
    public void renderBackground(int i) {
        super.renderBackground(i);
    }

    @Override
    public void render(int i, int j, float f) {
        this.delegate.render(i, j, f);
    }

    @Override
    public void renderTooltip(ItemStack itemStack, int i, int j) {
        super.renderTooltip(itemStack, i, j);
    }

    @Override
    public void renderTooltip(String string, int i, int j) {
        super.renderTooltip(string, i, j);
    }

    @Override
    public void renderTooltip(List<String> list, int i, int j) {
        super.renderTooltip(list, i, j);
    }

    @Override
    public void tick() {
        this.delegate.tick();
        super.tick();
    }

    public int getFontHeight() {
        return 9;
    }

    public int m_36863195(String string) {
        return this.textRenderer.getWidth(string);
    }

    public void m_30672230(String string, int i, int j, int k) {
        this.textRenderer.drawWithShadow(string, i, j, k);
    }

    public List<String> wrapLines(String string, int i) {
        return this.textRenderer.split(string, i);
    }

    public void m_38037816() {
        this.children.clear();
    }

    public void m_63970678(RealmsGuiEventListener realmsGuiEventListener) {
        if (this.m_69629986(realmsGuiEventListener) || !this.children.add(realmsGuiEventListener.m_32960168())) {
            f_37798251.error("Tried to add the same widget multiple times: " + realmsGuiEventListener);
        }
    }

    public void m_31192194(RealmsGuiEventListener realmsGuiEventListener) {
        if (!this.m_69629986(realmsGuiEventListener) || !this.children.remove(realmsGuiEventListener.m_32960168())) {
            f_37798251.error("Tried to add the same widget multiple times: " + realmsGuiEventListener);
        }
    }

    public boolean m_69629986(RealmsGuiEventListener realmsGuiEventListener) {
        return this.children.contains(realmsGuiEventListener.m_32960168());
    }

    public void removeButton(C_13865880<?> c_13865880) {
        this.addButton(c_13865880.m_56503723());
    }

    public List<C_13865880<?>> getButtons() {
        List<C_13865880<?>> list = Lists.newArrayListWithExpectedSize(this.buttons.size());

        for (ButtonWidget buttonWidget : this.buttons) {
            list.add(((C_40362503)buttonWidget).get());
        }

        return list;
    }

    public void m_18247863() {
        Set<GuiEventListener> set = Sets.newHashSet(this.buttons);
        this.children.removeIf(set::contains);
        this.buttons.clear();
    }

    public void m_00966700(RealmsButton realmsButton) {
        this.children.remove(realmsButton.getProxy());
        this.buttons.remove(realmsButton.getProxy());
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        return this.delegate.m_10802945(d, e, i) ? true : m_61340052(this, d, e, i);
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        return this.delegate.m_73025846(d, e, i);
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        return this.delegate.m_00867218(d, e, i, f, g) ? true : super.mouseDragged(d, e, i, f, g);
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        return this.delegate.m_56852870(i, j, k) ? true : super.keyPressed(i, j, k);
    }

    @Override
    public boolean charTyped(char c, int i) {
        return this.delegate.m_19448828(c, i) ? true : super.charTyped(c, i);
    }

    @Override
    public void confirmResult(boolean bl, int i) {
        this.delegate.confirmResult(bl, i);
    }

    @Override
    public void removed() {
        this.delegate.removed();
        super.removed();
    }

    public int m_39891405(String string, int i, int j, int k, boolean bl) {
        return bl ? this.textRenderer.drawWithShadow(string, i, j, k) : this.textRenderer.draw(string, i, j, k);
    }
}

