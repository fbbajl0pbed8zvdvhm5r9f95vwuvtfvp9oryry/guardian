package net.minecraft.realms;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class RealmsScreenProxy extends Screen {
    private RealmsScreen delegate;

    public RealmsScreenProxy(RealmsScreen var1) {
        this.delegate = var1;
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

    public void drawCenteredString(String var1, int var2, int var3, int var4) {
        super.drawCenteredString(this.textRenderer, var1, var2, var3, var4);
    }

    public void drawString(String var1, int var2, int var3, int var4) {
        super.drawString(this.textRenderer, var1, var2, var3, var4);
    }

    @Override
    public void drawTexture(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.delegate.drawTexture(var1, var2, var3, var4, var5, var6);
        super.drawTexture(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void fillGradient(int var1, int var2, int var3, int var4, int var5, int var6) {
        super.fillGradient(var1, var2, var3, var4, var5, var6);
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
    public void renderBackground(int var1) {
        super.renderBackground(var1);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.delegate.render(var1, var2, var3);
    }

    @Override
    public void renderTooltip(ItemStack var1, int var2, int var3) {
        super.renderTooltip(var1, var2, var3);
    }

    @Override
    public void renderTooltip(String var1, int var2, int var3) {
        super.renderTooltip(var1, var2, var3);
    }

    @Override
    public void renderTooltip(List var1, int var2, int var3) {
        super.renderTooltip(var1, var2, var3);
    }

    @Override
    public void tick() {
        this.delegate.tick();
        super.tick();
    }

    public int getFontHeight() {
        return this.textRenderer.fontHeight;
    }

    public int getStringWidth(String var1) {
        return this.textRenderer.getWidth(var1);
    }

    public void drawWithShadow(String var1, int var2, int var3, int var4) {
        this.textRenderer.drawWithShadow(var1, var2, var3, var4);
    }

    public List wrapLines(String var1, int var2) {
        return this.textRenderer.split(var1, var2);
    }

    @Override
    public final void buttonClicked(ButtonWidget var1) {
        this.delegate.buttonClicked(((RealmsButtonProxy)var1).get());
    }

    public void clear() {
        super.buttons.clear();
    }

    public void addButton(RealmsButton var1) {
        super.buttons.add(var1.getProxy());
    }

    public List getButtons() {
        ArrayList var1 = Lists.newArrayListWithExpectedSize(super.buttons.size());

        for (ButtonWidget var3 : super.buttons) {
            var1.add(((RealmsButtonProxy)var3).get());
        }

        return var1;
    }

    public void removeButton(RealmsButton var1) {
        super.buttons.remove(var1);
    }

    @Override
    public void mouseClicked(int var1, int var2, int var3) {
        this.delegate.mouseClicked(var1, var2, var3);
        super.mouseClicked(var1, var2, var3);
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
    public void mouseReleased(int var1, int var2, int var3) {
        this.delegate.mouseReleased(var1, var2, var3);
    }

    @Override
    public void mouseDragged(int var1, int var2, int var3, long var4) {
        this.delegate.mouseDragged(var1, var2, var3, var4);
    }

    @Override
    public void keyPressed(char var1, int var2) {
        this.delegate.keyPressed(var1, var2);
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        this.delegate.confirmResult(var1, var2);
    }

    @Override
    public void removed() {
        this.delegate.removed();
        super.removed();
    }
}

