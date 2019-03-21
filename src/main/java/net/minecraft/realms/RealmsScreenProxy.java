package net.minecraft.realms;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsScreenProxy extends Screen {
    private final RealmsScreen f_55154828;
    private static final Logger f_37798251 = LogManager.getLogger();

    public RealmsScreenProxy(RealmsScreen realmsScreen) {
        super(NarratorChatListener.f_24725610);
        this.f_55154828 = realmsScreen;
    }

    public RealmsScreen m_23473308() {
        return this.f_55154828;
    }

    @Override
    public void init(Minecraft minecraft, int i, int j) {
        this.f_55154828.init(minecraft, i, j);
        super.init(minecraft, i, j);
    }

    @Override
    public void init() {
        this.f_55154828.init();
        super.init();
    }

    public void m_57171079(String string, int i, int j, int k) {
        super.drawCenteredString(this.textRenderer, string, i, j, k);
    }

    public void m_05581791(String string, int i, int j, int k, boolean bl) {
        if (bl) {
            super.drawString(this.textRenderer, string, i, j, k);
        } else {
            this.textRenderer.draw(string, i, j, k);
        }
    }

    @Override
    public void drawTexture(int i, int j, int k, int l, int m, int n) {
        this.f_55154828.drawTexture(i, j, k, l, m, n);
        super.drawTexture(i, j, k, l, m, n);
    }

    public static void m_07225680(int i, int j, float f, float g, int k, int l, int m, int n, float h, float o) {
        GuiElement.drawTexture(i, j, f, g, k, l, m, n, h, o);
    }

    public static void m_78336236(int i, int j, float f, float g, int k, int l, float h, float m) {
        GuiElement.drawTexture(i, j, f, g, k, l, h, m);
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
        this.f_55154828.render(i, j, f);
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

    public static void m_32540499(String string) {
        Identifier identifier = ClientPlayerEntity.getSkinTextureLocation(string);
        if (identifier == null) {
            identifier = ClientPlayerEntity.getSkinTextureLocation("default");
        }

        ClientPlayerEntity.loadSkinTexture(identifier, string);
        Minecraft.getInstance().getTextureManager().bind(identifier);
    }

    public static void m_44188794(String string) {
        Identifier identifier = new Identifier(string);
        Minecraft.getInstance().getTextureManager().bind(identifier);
    }

    @Override
    public void tick() {
        this.f_55154828.tick();
        super.tick();
    }

    public int m_83239400() {
        return this.width;
    }

    public int m_95778365() {
        return this.height;
    }

    public int m_52018898() {
        return 9;
    }

    public int m_36863195(String string) {
        return this.textRenderer.getWidth(string);
    }

    public void m_30672230(String string, int i, int j, int k) {
        this.textRenderer.drawWithShadow(string, i, j, k);
    }

    public List<String> m_42084856(String string, int i) {
        return this.textRenderer.split(string, i);
    }

    public void m_38037816() {
        this.children.clear();
    }

    public void m_63970678(RealmsGuiEventListener realmsGuiEventListener) {
        if (this.m_69629986(realmsGuiEventListener) || !this.children.add(realmsGuiEventListener.m_32960168())) {
            f_37798251.error("Tried to add the same widget multiple times: " + realmsGuiEventListener);
        }
    }

    public void m_31192194(RealmsGuiEventListener realmsGuiEventListener) {
        if (!this.m_69629986(realmsGuiEventListener) || !this.children.remove(realmsGuiEventListener.m_32960168())) {
            f_37798251.error("Tried to add the same widget multiple times: " + realmsGuiEventListener);
        }
    }

    public boolean m_69629986(RealmsGuiEventListener realmsGuiEventListener) {
        return this.children.contains(realmsGuiEventListener.m_32960168());
    }

    public void m_60002116(AbstractRealmsButton<?> abstractRealmsButton) {
        this.addButton(abstractRealmsButton.m_56503723());
    }

    public List<AbstractRealmsButton<?>> m_98177321() {
        List<AbstractRealmsButton<?>> list = Lists.newArrayListWithExpectedSize(this.buttons.size());

        for (ButtonWidget buttonWidget : this.buttons) {
            list.add(((RealmsAbstractButtonProxy)buttonWidget).m_54664459());
        }

        return list;
    }

    public void m_18247863() {
        Set<GuiEventListener> set = Sets.newHashSet(this.buttons);
        this.children.removeIf(set::contains);
        this.buttons.clear();
    }

    public void m_00966700(RealmsButton realmsButton) {
        this.children.remove(realmsButton.getProxy());
        this.buttons.remove(realmsButton.getProxy());
    }

    public RealmsEditBox m_01097242(int i, int j, int k, int l, int m) {
        return new RealmsEditBox(i, j, k, l, m);
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        return this.f_55154828.m_10802945(d, e, i) ? true : m_61340052(this, d, e, i);
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        return this.f_55154828.m_73025846(d, e, i);
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        return this.f_55154828.m_00867218(d, e, i, f, g) ? true : super.mouseDragged(d, e, i, f, g);
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        return this.f_55154828.m_56852870(i, j, k) ? true : super.keyPressed(i, j, k);
    }

    @Override
    public boolean charTyped(char c, int i) {
        return this.f_55154828.m_19448828(c, i) ? true : super.charTyped(c, i);
    }

    @Override
    public void confirmResult(boolean bl, int i) {
        this.f_55154828.confirmResult(bl, i);
    }

    @Override
    public void removed() {
        this.f_55154828.removed();
        super.removed();
    }

    public static String m_46414681(String string) {
        return I18n.translate(string);
    }

    public static String m_35783510(String string, Object... objects) {
        return I18n.translate(string, objects);
    }

    public RealmsAnvilLevelStorageSource m_95030782() {
        return new RealmsAnvilLevelStorageSource(Minecraft.getInstance().getWorldStorageSource());
    }

    public int m_39891405(String string, int i, int j, int k, boolean bl) {
        return bl ? this.textRenderer.drawWithShadow(string, i, j, k) : this.textRenderer.draw(string, i, j, k);
    }
}

