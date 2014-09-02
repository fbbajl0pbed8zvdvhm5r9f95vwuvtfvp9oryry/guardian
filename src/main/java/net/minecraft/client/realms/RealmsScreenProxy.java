package net.minecraft.client.realms;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.DelegatingRealmsButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class RealmsScreenProxy extends Screen {
    private RealmsScreen realmsScreen;

    public RealmsScreenProxy(RealmsScreen var1) {
        this.realmsScreen = var1;
        super.buttons = Collections.synchronizedList(Lists.newArrayList());
    }

    public RealmsScreen getRealmsScreen() {
        return this.realmsScreen;
    }

    @Override
    public void init() {
        this.realmsScreen.init();
        super.init();
    }

    public void drawCenteredString(String var1, int var2, int var3, int var4) {
        super.drawCenteredString(this.textRenderer, var1, var2, var3, var4);
    }

    public void method_9544(String var1, int var2, int var3, int var4) {
        super.drawWithShadow(this.textRenderer, var1, var2, var3, var4);
    }

    @Override
    public void drawTexture(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.realmsScreen.blit(var1, var2, var3, var4, var5, var6);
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
        this.realmsScreen.render(var1, var2, var3);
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
        this.realmsScreen.tick();
        super.tick();
    }

    public int getFontHeight() {
        return this.textRenderer.fontHeight;
    }

    public int getStringWidth(String var1) {
        return this.textRenderer.getStringWidth(var1);
    }

    public void drawWithShadow(String var1, int var2, int var3, int var4) {
        this.textRenderer.drawWithShadow(var1, var2, var3, var4);
    }

    public List wrapLines(String var1, int var2) {
        return this.textRenderer.wrapLines(var1, var2);
    }

    @Override
    public final void buttonClicked(ButtonWidget var1) {
        this.realmsScreen.buttonClicked(((DelegatingRealmsButtonWidget)var1).getDelegate());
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
            var1.add(((DelegatingRealmsButtonWidget)var3).getDelegate());
        }

        return var1;
    }

    public void removeButton(RealmsButton var1) {
        super.buttons.remove(var1);
    }

    @Override
    public void mouseClicked(int var1, int var2, int var3) {
        this.realmsScreen.mouseClicked(var1, var2, var3);
        super.mouseClicked(var1, var2, var3);
    }

    @Override
    public void handleMouse() {
        this.realmsScreen.mouseEvent();
        super.handleMouse();
    }

    @Override
    public void handleKeyboard() {
        this.realmsScreen.keyboardEvent();
        super.handleKeyboard();
    }

    @Override
    public void mouseReleased(int var1, int var2, int var3) {
        this.realmsScreen.mouseReleased(var1, var2, var3);
    }

    @Override
    public void mouseDragged(int var1, int var2, int var3, long var4) {
        this.realmsScreen.mouseDragged(var1, var2, var3, var4);
    }

    @Override
    public void keyPressed(char var1, int var2) {
        this.realmsScreen.keyPressed(var1, var2);
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        this.realmsScreen.confirmResult(var1, var2);
    }

    @Override
    public void removed() {
        this.realmsScreen.removed();
        super.removed();
    }
}

