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
import net.minecraft.unmapped.C_4446418;
import net.minecraft.unmapped.C_5708222;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsScreenProxy extends Screen {
    private final RealmsScreen delegate;
    private static final Logger f_2051766 = LogManager.getLogger();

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

    public void m_2736672(String string, int i, int j, int k, boolean bl) {
        if (bl) {
            super.drawString(this.textRenderer, string, i, j, k);
        } else {
            this.textRenderer.draw(string, i, j, k);
        }
    }

    @Override
    public void drawTexture(int i, int j, int k, int l, int m, int n) {
        this.delegate.blit(i, j, k, l, m, n);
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

    public int m_9389924(String string) {
        return this.textRenderer.getWidth(string);
    }

    public void m_3012027(String string, int i, int j, int k) {
        this.textRenderer.drawWithShadow(string, i, j, k);
    }

    public List<String> wrapLines(String string, int i) {
        return this.textRenderer.split(string, i);
    }

    public void m_3196148() {
        this.children.clear();
    }

    public void m_5349413(RealmsGuiEventListener realmsGuiEventListener) {
        if (this.m_0783198(realmsGuiEventListener) || !this.children.add(realmsGuiEventListener.getProxy())) {
            f_2051766.error("Tried to add the same widget multiple times: " + realmsGuiEventListener);
        }
    }

    public void m_3806739(RealmsGuiEventListener realmsGuiEventListener) {
        if (!this.m_0783198(realmsGuiEventListener) || !this.children.remove(realmsGuiEventListener.getProxy())) {
            f_2051766.error("Tried to add the same widget multiple times: " + realmsGuiEventListener);
        }
    }

    public boolean m_0783198(RealmsGuiEventListener realmsGuiEventListener) {
        return this.children.contains(realmsGuiEventListener.getProxy());
    }

    public void removeButton(C_5708222<?> c_5708222) {
        this.addButton(c_5708222.getProxy());
    }

    public List<C_5708222<?>> getButtons() {
        List<C_5708222<?>> list = Lists.newArrayListWithExpectedSize(this.buttons.size());

        for (ButtonWidget buttonWidget : this.buttons) {
            list.add(((C_4446418)buttonWidget).get());
        }

        return list;
    }

    public void m_0149242() {
        Set<GuiEventListener> set = Sets.newHashSet(this.buttons);
        this.children.removeIf(set::contains);
        this.buttons.clear();
    }

    public void m_1281256(RealmsButton realmsButton) {
        this.children.remove(realmsButton.getProxy());
        this.buttons.remove(realmsButton.getProxy());
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        return this.delegate.mouseClicked(d, e, i) ? true : m_7690805(this, d, e, i);
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        return this.delegate.mouseReleased(d, e, i);
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        return this.delegate.mouseDragged(d, e, i, f, g) ? true : super.mouseDragged(d, e, i, f, g);
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        return this.delegate.keyPressed(i, j, k) ? true : super.keyPressed(i, j, k);
    }

    @Override
    public boolean charTyped(char c, int i) {
        return this.delegate.charTyped(c, i) ? true : super.charTyped(c, i);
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

    public int m_6114989(String string, int i, int j, int k, boolean bl) {
        return bl ? this.textRenderer.drawWithShadow(string, i, j, k) : this.textRenderer.draw(string, i, j, k);
    }
}

