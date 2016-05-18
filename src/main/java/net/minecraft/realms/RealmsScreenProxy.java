package net.minecraft.realms;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class RealmsScreenProxy extends Screen {
    private final RealmsScreen delegate;

    public RealmsScreenProxy(RealmsScreen realmsScreen) {
        this.delegate = realmsScreen;
        super.buttons = Collections.synchronizedList(Lists.newArrayList());
    }

    public RealmsScreen getDelegate() {
        return this.delegate;
    }

    @Override
    public void init() {
        this.delegate.init();
        super.init();
    }

    public void drawCenteredString(String string, int i, int j, int k) {
        super.drawCenteredString(this.textRenderer, string, i, j, k);
    }

    public void drawString(String string, int i, int j, int k, boolean bl) {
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
        return this.textRenderer.fontHeight;
    }

    public int getStringWidth(String string) {
        return this.textRenderer.getWidth(string);
    }

    public void drawWithShadow(String string, int i, int j, int k) {
        this.textRenderer.drawWithShadow(string, i, j, k);
    }

    public List<String> wrapLines(String string, int i) {
        return this.textRenderer.split(string, i);
    }

    @Override
    public final void buttonClicked(ButtonWidget buttonWidget) {
        this.delegate.buttonClicked(((RealmsButtonProxy)buttonWidget).get());
    }

    public void clear() {
        super.buttons.clear();
    }

    public void addButton(RealmsButton realmsButton) {
        super.buttons.add(realmsButton.getProxy());
    }

    public List<RealmsButton> getButtons() {
        List<RealmsButton> list = Lists.newArrayListWithExpectedSize(super.buttons.size());

        for (ButtonWidget buttonWidget : super.buttons) {
            list.add(((RealmsButtonProxy)buttonWidget).get());
        }

        return list;
    }

    public void removeButton(RealmsButton realmsButton) {
        super.buttons.remove(realmsButton.getProxy());
    }

    @Override
    public void mouseClicked(int i, int j, int k) {
        this.delegate.mouseClicked(i, j, k);
        super.mouseClicked(i, j, k);
    }

    @Override
    public void handleMouse() {
        this.delegate.handleMouse();
        super.handleMouse();
    }

    @Override
    public void handleKeyboard() {
        this.delegate.handleKeyboard();
        super.handleKeyboard();
    }

    @Override
    public void mouseReleased(int i, int j, int k) {
        this.delegate.mouseReleased(i, j, k);
    }

    @Override
    public void mouseDragged(int i, int j, int k, long l) {
        this.delegate.mouseDragged(i, j, k, l);
    }

    @Override
    public void keyPressed(char c, int i) {
        this.delegate.keyPressed(c, i);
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
}

