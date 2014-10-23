package net.minecraft.realms;

import com.mojang.util.UUIDTypeAdapter;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.realms.RealmsScreenProxy;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class RealmsScreen {
    public static final int SKIN_HEAD_U = 8;
    public static final int SKIN_HEAD_V = 8;
    public static final int SKIN_HEAD_WIDTH = 8;
    public static final int SKIN_HEAD_HEIGHT = 8;
    public static final int SKIN_HAT_U = 40;
    public static final int SKIN_HAT_V = 8;
    public static final int SKIN_HAT_WIDTH = 8;
    public static final int SKIN_HAT_HEIGHT = 8;
    public static final int SKIN_TEX_WIDTH = 64;
    public static final int SKIN_TEX_HEIGHT = 64;
    protected MinecraftClient minecraft;
    public int width;
    public int height;
    private RealmsScreenProxy proxy = new RealmsScreenProxy(this);

    public RealmsScreenProxy getProxy() {
        return this.proxy;
    }

    public void init() {
    }

    public void init(MinecraftClient var1, int var2, int var3) {
    }

    public void drawCenteredString(String var1, int var2, int var3, int var4) {
        this.proxy.drawCenteredString(var1, var2, var3, var4);
    }

    public void drawString(String var1, int var2, int var3, int var4) {
        this.proxy.method_9544(var1, var2, var3, var4);
    }

    public void blit(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.proxy.drawTexture(var1, var2, var3, var4, var5, var6);
    }

    public static void blit(int var0, int var1, float var2, float var3, int var4, int var5, int var6, int var7, float var8, float var9) {
        DrawableHelper.drawTexture(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9);
    }

    public static void blit(int var0, int var1, float var2, float var3, int var4, int var5, float var6, float var7) {
        DrawableHelper.drawTexture(var0, var1, var2, var3, var4, var5, var6, var7);
    }

    public void fillGradient(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.proxy.fillGradient(var1, var2, var3, var4, var5, var6);
    }

    public void renderBackground() {
        this.proxy.renderBackground();
    }

    public boolean isPauseScreen() {
        return this.proxy.shouldPauseGame();
    }

    public void renderBackground(int var1) {
        this.proxy.renderBackground(var1);
    }

    public void render(int var1, int var2, float var3) {
        for (int var4 = 0; var4 < this.proxy.getButtons().size(); var4++) {
            ((RealmsButton)this.proxy.getButtons().get(var4)).render(var1, var2);
        }
    }

    public void renderTooltip(ItemStack var1, int var2, int var3) {
        this.proxy.renderTooltip(var1, var2, var3);
    }

    public void renderTooltip(String var1, int var2, int var3) {
        this.proxy.renderTooltip(var1, var2, var3);
    }

    public void renderTooltip(List var1, int var2, int var3) {
        this.proxy.renderTooltip(var1, var2, var3);
    }

    public static void bindFace(String var0, String var1) {
        Identifier var2 = AbstractClientPlayerEntity.getSkinId(var1);
        if (var2 == null) {
            var2 = DefaultSkinHelper.getTexture(UUIDTypeAdapter.fromString(var0));
        }

        AbstractClientPlayerEntity.loadSkin(var2, var1);
        MinecraftClient.getInstance().getTextureManager().bindTexture(var2);
    }

    public static void bind(String var0) {
        Identifier var1 = new Identifier(var0);
        MinecraftClient.getInstance().getTextureManager().bindTexture(var1);
    }

    public void tick() {
    }

    public int width() {
        return this.proxy.width;
    }

    public int height() {
        return this.proxy.height;
    }

    public int fontLineHeight() {
        return this.proxy.getFontHeight();
    }

    public int fontWidth(String var1) {
        return this.proxy.getStringWidth(var1);
    }

    public void fontDrawShadow(String var1, int var2, int var3, int var4) {
        this.proxy.drawWithShadow(var1, var2, var3, var4);
    }

    public List fontSplit(String var1, int var2) {
        return this.proxy.wrapLines(var1, var2);
    }

    public void buttonClicked(RealmsButton var1) {
    }

    public static RealmsButton newButton(int var0, int var1, int var2, String var3) {
        return new RealmsButton(var0, var1, var2, var3);
    }

    public static RealmsButton newButton(int var0, int var1, int var2, int var3, int var4, String var5) {
        return new RealmsButton(var0, var1, var2, var3, var4, var5);
    }

    public void buttonsClear() {
        this.proxy.clear();
    }

    public void buttonsAdd(RealmsButton var1) {
        this.proxy.addButton(var1);
    }

    public List buttons() {
        return this.proxy.getButtons();
    }

    public void buttonsRemove(RealmsButton var1) {
        this.proxy.removeButton(var1);
    }

    public RealmsEditBox newEditBox(int var1, int var2, int var3, int var4, int var5) {
        return new RealmsEditBox(var1, var2, var3, var4, var5);
    }

    public void mouseClicked(int var1, int var2, int var3) {
    }

    public void mouseEvent() {
    }

    public void keyboardEvent() {
    }

    public void mouseReleased(int var1, int var2, int var3) {
    }

    public void mouseDragged(int var1, int var2, int var3, long var4) {
    }

    public void keyPressed(char var1, int var2) {
    }

    public void confirmResult(boolean var1, int var2) {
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

    public void removed() {
    }
}

