package net.minecraft.realms;

import com.mojang.util.UUIDTypeAdapter;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.resource.skin.DefaultSkinUtils;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class RealmsScreen {
    public static final int f_80720757 = 8;
    public static final int f_52500820 = 8;
    public static final int f_66469893 = 8;
    public static final int f_70125551 = 8;
    public static final int f_81669858 = 40;
    public static final int f_14674525 = 8;
    public static final int f_34417974 = 8;
    public static final int f_59588174 = 8;
    public static final int f_00426880 = 64;
    public static final int f_50815646 = 64;
    protected Minecraft f_17113912;
    public int f_73900211;
    public int f_88236273;
    private RealmsScreenProxy proxy = new RealmsScreenProxy(this);

    public RealmsScreenProxy getWrapped() {
        return this.proxy;
    }

    public void init() {
    }

    public void init(Minecraft var1, int var2, int var3) {
    }

    public void drawCenteredString(String var1, int var2, int var3, int var4) {
        this.proxy.drawCenteredString(var1, var2, var3, var4);
    }

    public void drawString(String var1, int var2, int var3, int var4) {
        this.proxy.drawString(var1, var2, var3, var4);
    }

    public void drawTexture(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.proxy.drawTexture(var1, var2, var3, var4, var5, var6);
    }

    public static void drawtexture(int var0, int var1, float var2, float var3, int var4, int var5, int var6, int var7, float var8, float var9) {
        GuiElement.drawTexture(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9);
    }

    public static void drawtexture(int var0, int var1, float var2, float var3, int var4, int var5, float var6, float var7) {
        GuiElement.drawTexture(var0, var1, var2, var3, var4, var5, var6, var7);
    }

    public void fillGradient(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.proxy.fillGradient(var1, var2, var3, var4, var5, var6);
    }

    public void renderBackground() {
        this.proxy.renderBackground();
    }

    public boolean shouldPauseGame() {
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

    public static void bindPlayerSkin(String var0, String var1) {
        Identifier var2 = ClientPlayerEntity.getSkinTextureLocation(var1);
        if (var2 == null) {
            var2 = DefaultSkinUtils.getDefaultSkin(UUIDTypeAdapter.fromString(var0));
        }

        ClientPlayerEntity.loadSkinTexture(var2, var1);
        Minecraft.getInstance().getTextureManager().bind(var2);
    }

    public static void bindTexture(String var0) {
        Identifier var1 = new Identifier(var0);
        Minecraft.getInstance().getTextureManager().bind(var1);
    }

    public void tick() {
    }

    public int getWidth() {
        return this.proxy.width;
    }

    public int getHeight() {
        return this.proxy.height;
    }

    public int getFontHeight() {
        return this.proxy.getFontHeight();
    }

    public int getStringWidth(String var1) {
        return this.proxy.getStringWidth(var1);
    }

    public void drawWithShadow(String var1, int var2, int var3, int var4) {
        this.proxy.drawWithShadow(var1, var2, var3, var4);
    }

    public List wrapLines(String var1, int var2) {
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

    public void clear() {
        this.proxy.clear();
    }

    public void addButton(RealmsButton var1) {
        this.proxy.addButton(var1);
    }

    public List getButtons() {
        return this.proxy.getButtons();
    }

    public void removeButton(RealmsButton var1) {
        this.proxy.removeButton(var1);
    }

    public RealmsEditBox newEditBox(int var1, int var2, int var3, int var4, int var5) {
        return new RealmsEditBox(var1, var2, var3, var4, var5);
    }

    public void mouseClicked(int var1, int var2, int var3) {
    }

    public void handleMouse() {
    }

    public void handleKeyboard() {
    }

    public void mouseReleased(int var1, int var2, int var3) {
    }

    public void mouseDragged(int var1, int var2, int var3, long var4) {
    }

    public void keyPressed(char var1, int var2) {
    }

    public void confirmResult(boolean var1, int var2) {
    }

    public static String translate(String var0) {
        return I18n.translate(var0);
    }

    public static String translate(String var0, Object... var1) {
        return I18n.translate(var0, var1);
    }

    public RealmsAnvilLevelStorageSource newLevelStorageSource() {
        return new RealmsAnvilLevelStorageSource(Minecraft.getInstance().getWorldStorageSource());
    }

    public void removed() {
    }
}

