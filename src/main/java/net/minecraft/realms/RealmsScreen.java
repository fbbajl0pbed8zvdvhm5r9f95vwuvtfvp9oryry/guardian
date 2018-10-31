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
    public static final int f_68645007 = 8;
    public static final int f_76594087 = 8;
    public static final int f_52791778 = 8;
    public static final int f_59982833 = 8;
    public static final int f_08539055 = 40;
    public static final int f_02255166 = 8;
    public static final int f_46964895 = 8;
    public static final int f_70141437 = 8;
    public static final int f_26207570 = 64;
    public static final int f_62882658 = 64;
    private Minecraft f_17113912;
    public int f_72647310;
    public int f_50350344;
    private final RealmsScreenProxy proxy = new RealmsScreenProxy(this);

    public RealmsScreenProxy getWrapped() {
        return this.proxy;
    }

    public void init() {
    }

    public void init(Minecraft minecraft, int i, int j) {
        this.f_17113912 = minecraft;
    }

    public void drawCenteredString(String string, int i, int j, int k) {
        this.proxy.drawCenteredString(string, i, j, k);
    }

    public int m_25010932(String string, int i, int j, int k, boolean bl) {
        return this.proxy.m_39891405(string, i, j, k, bl);
    }

    public void m_77885516(String string, int i, int j, int k) {
        this.m_10057094(string, i, j, k, true);
    }

    public void m_10057094(String string, int i, int j, int k, boolean bl) {
        this.proxy.m_05581791(string, i, j, k, false);
    }

    public void drawTexture(int i, int j, int k, int l, int m, int n) {
        this.proxy.drawTexture(i, j, k, l, m, n);
    }

    public static void m_33853223(int i, int j, float f, float g, int k, int l, int m, int n, float h, float o) {
        GuiElement.drawTexture(i, j, f, g, k, l, m, n, h, o);
    }

    public static void m_83808953(int i, int j, float f, float g, int k, int l, float h, float m) {
        GuiElement.drawTexture(i, j, f, g, k, l, h, m);
    }

    public void m_00772877(int i, int j, int k, int l, int m, int n) {
        this.proxy.fillGradient(i, j, k, l, m, n);
    }

    public void renderBackground() {
        this.proxy.renderBackground();
    }

    public boolean m_48569282() {
        return this.proxy.shouldPauseGame();
    }

    public void m_17410792(int i) {
        this.proxy.renderBackground(i);
    }

    public void render(int i, int j, float f) {
        for (int k = 0; k < this.proxy.getButtons().size(); k++) {
            this.proxy.getButtons().get(k).render(i, j, f);
        }
    }

    public void m_25191489(ItemStack itemStack, int i, int j) {
        this.proxy.renderTooltip(itemStack, i, j);
    }

    public void m_09615190(String string, int i, int j) {
        this.proxy.renderTooltip(string, i, j);
    }

    public void m_43816335(List<String> list, int i, int j) {
        this.proxy.renderTooltip(list, i, j);
    }

    public static void m_54167847(String string, String string2) {
        Identifier identifier = ClientPlayerEntity.getSkinTextureLocation(string2);
        if (identifier == null) {
            identifier = DefaultSkinUtils.getDefaultSkin(UUIDTypeAdapter.fromString(string));
        }

        ClientPlayerEntity.loadSkinTexture(identifier, string2);
        Minecraft.getInstance().getTextureManager().bind(identifier);
    }

    public static void m_07061499(String string) {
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

    public CompletableFuture<Object> m_15035535(RealmsScreen realmsScreen) {
        return this.f_17113912.submitAsync(() -> Realms.setScreen(realmsScreen));
    }

    public int getFontHeight() {
        return this.proxy.getFontHeight();
    }

    public int m_60030915(String string) {
        return this.proxy.m_36863195(string);
    }

    public void m_87518961(String string, int i, int j, int k) {
        this.proxy.m_30672230(string, i, j, k);
    }

    public List<String> wrapLines(String string, int i) {
        return this.proxy.wrapLines(string, i);
    }

    public void m_75989416() {
        this.proxy.m_38037816();
    }

    public void m_74837724(RealmsGuiEventListener realmsGuiEventListener) {
        this.proxy.m_63970678(realmsGuiEventListener);
    }

    public void m_59023972(RealmsGuiEventListener realmsGuiEventListener) {
        this.proxy.m_31192194(realmsGuiEventListener);
    }

    public boolean m_36346153(RealmsGuiEventListener realmsGuiEventListener) {
        return this.proxy.m_69629986(realmsGuiEventListener);
    }

    public void addButton(RealmsButton realmsButton) {
        this.proxy.removeButton(realmsButton);
    }

    public List<RealmsButton> m_87325516() {
        return this.proxy.getButtons();
    }

    protected void m_40011366() {
        this.proxy.m_18247863();
    }

    protected void m_00099044(RealmsGuiEventListener realmsGuiEventListener) {
        this.proxy.m_46202380(realmsGuiEventListener.m_32960168());
    }

    public void m_58164765() {
        this.proxy.m_71047911();
    }

    public RealmsEditBox m_97368964(int i, int j, int k, int l, int m) {
        return new RealmsEditBox(i, j, k, l, m);
    }

    public void confirmResult(boolean bl, int i) {
    }

    public static String translate(String string) {
        return I18n.translate(string);
    }

    public static String m_98759190(String string, Object... objects) {
        return I18n.translate(string, objects);
    }

    public List<String> m_35979977(String string, int i) {
        return this.f_17113912.textRenderer.split(I18n.translate(string), i);
    }

    public RealmsAnvilLevelStorageSource m_26277836() {
        return new RealmsAnvilLevelStorageSource(Minecraft.getInstance().getWorldStorageSource());
    }

    public void removed() {
    }

    protected void m_53712534(RealmsButton realmsButton) {
        this.proxy.m_00966700(realmsButton);
    }

    protected void m_32307124(boolean bl) {
        this.f_17113912.keyboardHandler.setSendRepeatsToGui(bl);
    }

    protected boolean m_56341511(int i) {
        return InputConstants.getKey(Minecraft.getInstance().window.getWindow(), i);
    }
}

