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
    private final RealmsScreenProxy proxy = new RealmsScreenProxy(this);

    public RealmsScreenProxy getWrapped() {
        return this.proxy;
    }

    public void init() {
    }

    public void init(Minecraft minecraft, int i, int j) {
    }

    public void drawCenteredString(String string, int i, int j, int k) {
        this.proxy.drawCenteredString(string, i, j, k);
    }

    public void drawString(String string, int i, int j, int k) {
        this.drawString(string, i, j, k, true);
    }

    public void drawString(String string, int i, int j, int k, boolean bl) {
        this.proxy.drawString(string, i, j, k, false);
    }

    public void drawTexture(int i, int j, int k, int l, int m, int n) {
        this.proxy.drawTexture(i, j, k, l, m, n);
    }

    public static void drawtexture(int i, int j, float f, float g, int k, int l, int m, int n, float h, float o) {
        GuiElement.drawTexture(i, j, f, g, k, l, m, n, h, o);
    }

    public static void drawtexture(int i, int j, float f, float g, int k, int l, float h, float m) {
        GuiElement.drawTexture(i, j, f, g, k, l, h, m);
    }

    public void fillGradient(int i, int j, int k, int l, int m, int n) {
        this.proxy.fillGradient(i, j, k, l, m, n);
    }

    public void renderBackground() {
        this.proxy.renderBackground();
    }

    public boolean shouldPauseGame() {
        return this.proxy.shouldPauseGame();
    }

    public void renderBackground(int i) {
        this.proxy.renderBackground(i);
    }

    public void render(int i, int j, float f) {
        for (int k = 0; k < this.proxy.getButtons().size(); k++) {
            this.proxy.getButtons().get(k).render(i, j, f);
        }
    }

    public void renderTooltip(ItemStack itemStack, int i, int j) {
        this.proxy.renderTooltip(itemStack, i, j);
    }

    public void renderTooltip(String string, int i, int j) {
        this.proxy.renderTooltip(string, i, j);
    }

    public void renderTooltip(List<String> list, int i, int j) {
        this.proxy.renderTooltip(list, i, j);
    }

    public static void bindPlayerSkin(String string, String string2) {
        Identifier identifier = ClientPlayerEntity.getSkinTextureLocation(string2);
        if (identifier == null) {
            identifier = DefaultSkinUtils.getDefaultSkin(UUIDTypeAdapter.fromString(string));
        }

        ClientPlayerEntity.loadSkinTexture(identifier, string2);
        Minecraft.getInstance().getTextureManager().bind(identifier);
    }

    public static void bindTexture(String string) {
        Identifier identifier = new Identifier(string);
        Minecraft.getInstance().getTextureManager().bind(identifier);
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

    public int getStringWidth(String string) {
        return this.proxy.getStringWidth(string);
    }

    public void drawWithShadow(String string, int i, int j, int k) {
        this.proxy.drawWithShadow(string, i, j, k);
    }

    public List<String> wrapLines(String string, int i) {
        return this.proxy.wrapLines(string, i);
    }

    public void buttonClicked(RealmsButton realmsButton) {
    }

    public static RealmsButton newButton(int i, int j, int k, String string) {
        return new RealmsButton(i, j, k, string);
    }

    public static RealmsButton newButton(int i, int j, int k, int l, int m, String string) {
        return new RealmsButton(i, j, k, l, m, string);
    }

    public void clear() {
        this.proxy.clear();
    }

    public void addButton(RealmsButton realmsButton) {
        this.proxy.addButton(realmsButton);
    }

    public List<RealmsButton> getButtons() {
        return this.proxy.getButtons();
    }

    public void removeButton(RealmsButton realmsButton) {
        this.proxy.removeButton(realmsButton);
    }

    public RealmsEditBox newEditBox(int i, int j, int k, int l, int m) {
        return new RealmsEditBox(i, j, k, l, m);
    }

    public void mouseClicked(int i, int j, int k) {
    }

    public void handleMouse() {
    }

    public void handleKeyboard() {
    }

    public void mouseReleased(int i, int j, int k) {
    }

    public void mouseDragged(int i, int j, int k, long l) {
    }

    public void keyPressed(char c, int i) {
    }

    public void confirmResult(boolean bl, int i) {
    }

    public static String translate(String string) {
        return I18n.translate(string);
    }

    public static String translate(String string, Object... objects) {
        return I18n.translate(string, objects);
    }

    public RealmsAnvilLevelStorageSource newLevelStorageSource() {
        return new RealmsAnvilLevelStorageSource(Minecraft.getInstance().getWorldStorageSource());
    }

    public void removed() {
    }
}

