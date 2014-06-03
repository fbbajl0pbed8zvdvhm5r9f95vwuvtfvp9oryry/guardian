package net.minecraft.realms;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public abstract class RealmsScreen extends Screen {
    public static final int SKIN_HEAD_U = 8;
    public static final int SKIN_HEAD_V = 8;
    public static final int SKIN_HEAD_WIDTH = 8;
    public static final int SKIN_HEAD_HEIGHT = 8;
    public static final int SKIN_TEX_WIDTH = 64;
    public static final int SKIN_TEX_HEIGHT = 32;
    public static final int SKIN_HAT_U = 40;
    public static final int SKIN_HAT_V = 8;
    public static final int SKIN_HAT_WIDTH = 8;
    public static final int SKIN_HAT_HEIGHT = 8;

    public RealmsScreen() {
        super.buttons = Collections.synchronizedList(new ArrayList());
    }

    @Override
    public void init() {
        super.init();
    }

    public void drawCenteredString(String var1, int var2, int var3, int var4) {
        super.drawCenteredString(this.font, var1, var2, var3, var4);
    }

    public void drawString(String var1, int var2, int var3, int var4) {
        super.drawString(this.font, var1, var2, var3, var4);
    }

    @Override
    public void blit(int var1, int var2, int var3, int var4, int var5, int var6) {
        super.blit(var1, var2, var3, var4, var5, var6);
    }

    public static void blit(int var0, int var1, float var2, float var3, int var4, int var5, int var6, int var7, float var8, float var9) {
        DrawableHelper.blit(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9);
    }

    public static void blit(int var0, int var1, float var2, float var3, int var4, int var5, float var6, float var7) {
        DrawableHelper.blit(var0, var1, var2, var3, var4, var5, var6, var7);
    }

    @Override
    protected void fillGradient(int var1, int var2, int var3, int var4, int var5, int var6) {
        super.fillGradient(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void renderBackground() {
        super.renderBackground();
    }

    @Override
    public boolean isPauseScreen() {
        return super.isPauseScreen();
    }

    @Override
    public void renderBackground(int var1) {
        super.renderBackground(var1);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        super.render(var1, var2, var3);
    }

    @Override
    protected void renderTooltip(ItemStack var1, int var2, int var3) {
        super.renderTooltip(var1, var2, var3);
    }

    @Override
    protected void renderTooltip(String var1, int var2, int var3) {
        super.renderTooltip(var1, var2, var3);
    }

    @Override
    protected void renderTooltip(List var1, int var2, int var3) {
        super.renderTooltip(var1, var2, var3);
    }

    public static void bindFace(String var0) {
        Identifier var1 = AbstractClientPlayerEntity.getSkinId(var0);
        if (var1 == null) {
            var1 = AbstractClientPlayerEntity.getSkinId("default");
        }

        AbstractClientPlayerEntity.loadSkin(var1, var0);
        MinecraftClient.getInstance().getTextureManager().bindTexture(var1);
    }

    public static void bind(String var0) {
        Identifier var1 = new Identifier(var0);
        MinecraftClient.getInstance().getTextureManager().bindTexture(var1);
    }

    @Override
    public void tick() {
        super.tick();
    }

    public int width() {
        return super.width;
    }

    public int height() {
        return super.height;
    }

    public int fontLineHeight() {
        return this.font.fontHeight;
    }

    public int fontWidth(String var1) {
        return this.font.getStringWidth(var1);
    }

    public void fontDrawShadow(String var1, int var2, int var3, int var4) {
        this.font.method_956(var1, var2, var3, -1);
    }

    public List fontSplit(String var1, int var2) {
        return this.font.wrapLines(var1, var2);
    }

    protected abstract void buttonClicked(RealmsButton realmsButton);

    @Override
    protected final void buttonClicked(ButtonWidget var1) {
        this.buttonClicked((RealmsButton)var1);
    }

    public static RealmsButton newButton(int var0, int var1, int var2, String var3) {
        return new RealmsButton(var0, var1, var2, var3);
    }

    public static RealmsButton newButton(int var0, int var1, int var2, int var3, int var4, String var5) {
        return new RealmsButton(var0, var1, var2, var3, var4, var5);
    }

    public void buttonsClear() {
        super.buttons.clear();
    }

    public void buttonsAdd(RealmsButton var1) {
        super.buttons.add(var1);
    }

    public List buttons() {
        ArrayList var1 = new ArrayList(super.buttons.size());

        for (ButtonWidget var3 : super.buttons) {
            var1.add((RealmsButton)var3);
        }

        return var1;
    }

    public void buttonsRemove(RealmsButton var1) {
        super.buttons.remove(var1);
    }

    public RealmsEditBox newEditBox(int var1, int var2, int var3, int var4) {
        return new RealmsEditBox(this.font, var1, var2, var3, var4);
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
    }

    @Override
    public void mouseEvent() {
        super.mouseEvent();
    }

    @Override
    public void keyboardEvent() {
        super.keyboardEvent();
    }

    @Override
    protected void mouseReleased(int var1, int var2, int var3) {
        super.mouseReleased(var1, var2, var3);
    }

    @Override
    protected void mouseDragged(int var1, int var2, int var3, long var4) {
        super.mouseDragged(var1, var2, var3, var4);
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        super.keyPressed(var1, var2);
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        super.confirmResult(var1, var2);
    }

    public static String getLocalizedString(String var0) {
        return I18n.translate(var0);
    }

    public static String getLocalizedString(String var0, Object... var1) {
        return I18n.translate(var0, var1);
    }

    public RealmsAnvilLevelStorageSource getLevelStorageSource() {
        return new RealmsAnvilLevelStorageSource(MinecraftClient.getInstance().getCurrentSave());
    }
}

