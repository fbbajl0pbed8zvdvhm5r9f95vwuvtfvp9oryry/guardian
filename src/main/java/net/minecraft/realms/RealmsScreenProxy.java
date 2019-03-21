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
    private final RealmsScreen screen;
    private static final Logger LOGGER = LogManager.getLogger();

    public RealmsScreenProxy(RealmsScreen realmsScreen) {
        super(NarratorChatListener.f_9799699);
        this.screen = realmsScreen;
    }

    public RealmsScreen getScreen() {
        return this.screen;
    }

    @Override
    public void init(Minecraft minecraft, int i, int j) {
        this.screen.init(minecraft, i, j);
        super.init(minecraft, i, j);
    }

    @Override
    public void init() {
        this.screen.init();
        super.init();
    }

    public void drawCenteredString(String string, int i, int j, int k) {
        super.drawCenteredString(this.font, string, i, j, k);
    }

    public void drawString(String string, int i, int j, int k, boolean bl) {
        if (bl) {
            super.drawString(this.font, string, i, j, k);
        } else {
            this.font.draw(string, i, j, k);
        }
    }

    @Override
    public void blit(int i, int j, int k, int l, int m, int n) {
        this.screen.blit(i, j, k, l, m, n);
        super.blit(i, j, k, l, m, n);
    }

    public static void blit(int i, int j, float f, float g, int k, int l, int m, int n, float h, float o) {
        GuiElement.blit(i, j, f, g, k, l, m, n, h, o);
    }

    public static void blit(int i, int j, float f, float g, int k, int l, float h, float m) {
        GuiElement.blit(i, j, f, g, k, l, h, m);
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
    public boolean isPauseScreen() {
        return super.isPauseScreen();
    }

    @Override
    public void renderBackground(int i) {
        super.renderBackground(i);
    }

    @Override
    public void render(int i, int j, float f) {
        this.screen.render(i, j, f);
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

    public static void bindFace(String string) {
        Identifier identifier = ClientPlayerEntity.getSkinTextureLocation(string);
        if (identifier == null) {
            identifier = ClientPlayerEntity.getSkinTextureLocation("default");
        }

        ClientPlayerEntity.loadSkinTexture(identifier, string);
        Minecraft.getInstance().getTextureManager().bind(identifier);
    }

    public static void bind(String string) {
        Identifier identifier = new Identifier(string);
        Minecraft.getInstance().getTextureManager().bind(identifier);
    }

    @Override
    public void tick() {
        this.screen.tick();
        super.tick();
    }

    public int width() {
        return this.width;
    }

    public int height() {
        return this.height;
    }

    public int fontLineHeight() {
        return 9;
    }

    public int fontWidth(String string) {
        return this.font.getWidth(string);
    }

    public void fontDrawShadow(String string, int i, int j, int k) {
        this.font.drawWithShadow(string, i, j, k);
    }

    public List<String> fontSplit(String string, int i) {
        return this.font.split(string, i);
    }

    public void childrenClear() {
        this.children.clear();
    }

    public void addWidget(RealmsGuiEventListener realmsGuiEventListener) {
        if (this.hasWidget(realmsGuiEventListener) || !this.children.add(realmsGuiEventListener.getProxy())) {
            LOGGER.error("Tried to add the same widget multiple times: " + realmsGuiEventListener);
        }
    }

    public void removeWidget(RealmsGuiEventListener realmsGuiEventListener) {
        if (!this.hasWidget(realmsGuiEventListener) || !this.children.remove(realmsGuiEventListener.getProxy())) {
            LOGGER.error("Tried to add the same widget multiple times: " + realmsGuiEventListener);
        }
    }

    public boolean hasWidget(RealmsGuiEventListener realmsGuiEventListener) {
        return this.children.contains(realmsGuiEventListener.getProxy());
    }

    public void buttonsAdd(AbstractRealmsButton<?> abstractRealmsButton) {
        this.addButton(abstractRealmsButton.getProxy());
    }

    public List<AbstractRealmsButton<?>> buttons() {
        List<AbstractRealmsButton<?>> list = Lists.newArrayListWithExpectedSize(this.buttons.size());

        for (ButtonWidget buttonWidget : this.buttons) {
            list.add(((RealmsAbstractButtonProxy)buttonWidget).getButton());
        }

        return list;
    }

    public void buttonsClear() {
        Set<GuiEventListener> set = Sets.newHashSet(this.buttons);
        this.children.removeIf(set::contains);
        this.buttons.clear();
    }

    public void removeButton(RealmsButton realmsButton) {
        this.children.remove(realmsButton.getProxy());
        this.buttons.remove(realmsButton.getProxy());
    }

    public RealmsEditBox newEditBox(int i, int j, int k, int l, int m) {
        return new RealmsEditBox(i, j, k, l, m);
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        return this.screen.mouseClicked(d, e, i) ? true : access$001(this, d, e, i);
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        return this.screen.mouseReleased(d, e, i);
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        return this.screen.mouseDragged(d, e, i, f, g) ? true : super.mouseDragged(d, e, i, f, g);
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        return this.screen.keyPressed(i, j, k) ? true : super.keyPressed(i, j, k);
    }

    @Override
    public boolean charTyped(char c, int i) {
        return this.screen.charTyped(c, i) ? true : super.charTyped(c, i);
    }

    @Override
    public void confirmResult(boolean bl, int i) {
        this.screen.confirmResult(bl, i);
    }

    @Override
    public void removed() {
        this.screen.removed();
        super.removed();
    }

    public static String getLocalizedString(String string) {
        return I18n.translate(string);
    }

    public static String getLocalizedString(String string, Object... objects) {
        return I18n.translate(string, objects);
    }

    public RealmsAnvilLevelStorageSource getLevelStorageSource() {
        return new RealmsAnvilLevelStorageSource(Minecraft.getInstance().getWorldStorageSource());
    }

    public int draw(String string, int i, int j, int k, boolean bl) {
        return bl ? this.font.drawWithShadow(string, i, j, k) : this.font.draw(string, i, j, k);
    }
}

