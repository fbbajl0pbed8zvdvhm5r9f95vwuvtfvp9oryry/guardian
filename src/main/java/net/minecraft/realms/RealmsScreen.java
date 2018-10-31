package net.minecraft.realms;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.util.UUIDTypeAdapter;
import java.util.List;
import java.util.concurrent.CompletableFuture;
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
public abstract class RealmsScreen extends RealmsGuiEventListener {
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
    private Minecraft minecraft;
    public int width;
    public int height;
    private final RealmsScreenProxy proxy = new RealmsScreenProxy(this);

    public RealmsScreenProxy getProxy() {
        return this.proxy;
    }

    public void init() {
    }

    public void init(Minecraft minecraft, int i, int j) {
        this.minecraft = minecraft;
    }

    public void drawCenteredString(String string, int i, int j, int k) {
        this.proxy.drawCenteredString(string, i, j, k);
    }

    public int draw(String string, int i, int j, int k, boolean bl) {
        return this.proxy.m_6114989(string, i, j, k, bl);
    }

    public void drawString(String string, int i, int j, int k) {
        this.drawString(string, i, j, k, true);
    }

    public void drawString(String string, int i, int j, int k, boolean bl) {
        this.proxy.m_2736672(string, i, j, k, false);
    }

    public void blit(int i, int j, int k, int l, int m, int n) {
        this.proxy.drawTexture(i, j, k, l, m, n);
    }

    public static void blit(int i, int j, float f, float g, int k, int l, int m, int n, float h, float o) {
        GuiElement.drawTexture(i, j, f, g, k, l, m, n, h, o);
    }

    public static void blit(int i, int j, float f, float g, int k, int l, float h, float m) {
        GuiElement.drawTexture(i, j, f, g, k, l, h, m);
    }

    public void fillGradient(int i, int j, int k, int l, int m, int n) {
        this.proxy.fillGradient(i, j, k, l, m, n);
    }

    public void renderBackground() {
        this.proxy.renderBackground();
    }

    public boolean isPauseScreen() {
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

    public static void bindFace(String string, String string2) {
        Identifier identifier = ClientPlayerEntity.getSkinTextureLocation(string2);
        if (identifier == null) {
            identifier = DefaultSkinUtils.getDefaultSkin(UUIDTypeAdapter.fromString(string));
        }

        ClientPlayerEntity.loadSkinTexture(identifier, string2);
        Minecraft.getInstance().getTextureManager().bind(identifier);
    }

    public static void bind(String string) {
        Identifier identifier = new Identifier(string);
        Minecraft.getInstance().getTextureManager().bind(identifier);
    }

    public void tick() {
    }

    public int width() {
        return this.proxy.width;
    }

    public int height() {
        return this.proxy.height;
    }

    public CompletableFuture<Object> threadSafeSetScreen(RealmsScreen realmsScreen) {
        return this.minecraft.submitAsync(() -> Realms.setScreen(realmsScreen));
    }

    public int fontLineHeight() {
        return this.proxy.getFontHeight();
    }

    public int fontWidth(String string) {
        return this.proxy.m_9389924(string);
    }

    public void fontDrawShadow(String string, int i, int j, int k) {
        this.proxy.m_3012027(string, i, j, k);
    }

    public List<String> fontSplit(String string, int i) {
        return this.proxy.wrapLines(string, i);
    }

    public void childrenClear() {
        this.proxy.m_3196148();
    }

    public void addWidget(RealmsGuiEventListener realmsGuiEventListener) {
        this.proxy.m_5349413(realmsGuiEventListener);
    }

    public void removeWidget(RealmsGuiEventListener realmsGuiEventListener) {
        this.proxy.m_3806739(realmsGuiEventListener);
    }

    public boolean hasWidget(RealmsGuiEventListener realmsGuiEventListener) {
        return this.proxy.m_0783198(realmsGuiEventListener);
    }

    public void buttonsAdd(RealmsButton realmsButton) {
        this.proxy.removeButton(realmsButton);
    }

    public List<RealmsButton> buttons() {
        return this.proxy.getButtons();
    }

    protected void buttonsClear() {
        this.proxy.m_0149242();
    }

    protected void focusOn(RealmsGuiEventListener realmsGuiEventListener) {
        this.proxy.m_3631247(realmsGuiEventListener.getProxy());
    }

    public void focusNext() {
        this.proxy.m_0866031();
    }

    public RealmsEditBox newEditBox(int i, int j, int k, int l, int m) {
        return new RealmsEditBox(i, j, k, l, m);
    }

    public void confirmResult(boolean bl, int i) {
    }

    public static String getLocalizedString(String string) {
        return I18n.translate(string);
    }

    public static String getLocalizedString(String string, Object... objects) {
        return I18n.translate(string, objects);
    }

    public List<String> getLocalizedStringWithLineWidth(String string, int i) {
        return this.minecraft.textRenderer.split(I18n.translate(string), i);
    }

    public RealmsAnvilLevelStorageSource getLevelStorageSource() {
        return new RealmsAnvilLevelStorageSource(Minecraft.getInstance().getWorldStorageSource());
    }

    public void removed() {
    }

    protected void removeButton(RealmsButton realmsButton) {
        this.proxy.m_1281256(realmsButton);
    }

    protected void setKeyboardHandlerSendRepeatsToGui(boolean bl) {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(bl);
    }

    protected boolean isKeyDown(int i) {
        return InputConstants.getKey(Minecraft.getInstance().window.getWindow(), i);
    }
}

