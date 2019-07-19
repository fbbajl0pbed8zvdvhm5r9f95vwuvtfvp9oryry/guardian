package net.minecraft.realms;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsScreenProxy extends Screen {
    private final RealmsScreen screen;
    private static final Logger LOGGER = LogManager.getLogger();

    public RealmsScreenProxy(RealmsScreen realmsScreen) {
        super(NarratorChatListener.NO_TITLE);
        this.screen = realmsScreen;
    }

    public RealmsScreen getScreen() {
        return this.screen;
    }

    public void init(Minecraft minecraft, int i, int j) {
        this.screen.init(minecraft, i, j);
        super.init(minecraft, i, j);
    }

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
            this.font.draw(string, (float)i, (float)j, k);
        }

    }

    public void blit(int i, int j, int k, int l, int m, int n) {
        this.screen.blit(i, j, k, l, m, n);
        super.blit(i, j, k, l, m, n);
    }

    public static void blit(int i, int j, float f, float g, int k, int l, int m, int n, int o, int p) {
        GuiComponent.blit(i, j, m, n, f, g, k, l, o, p);
    }

    public static void blit(int i, int j, float f, float g, int k, int l, int m, int n) {
        GuiComponent.blit(i, j, f, g, k, l, m, n);
    }

    public void fillGradient(int i, int j, int k, int l, int m, int n) {
        super.fillGradient(i, j, k, l, m, n);
    }

    public void renderBackground() {
        super.renderBackground();
    }

    public boolean isPauseScreen() {
        return super.isPauseScreen();
    }

    public void renderBackground(int i) {
        super.renderBackground(i);
    }

    public void render(int i, int j, float f) {
        this.screen.render(i, j, f);
    }

    public void renderTooltip(ItemStack itemStack, int i, int j) {
        super.renderTooltip(itemStack, i, j);
    }

    public void renderTooltip(String string, int i, int j) {
        super.renderTooltip(string, i, j);
    }

    public void renderTooltip(List<String> list, int i, int j) {
        super.renderTooltip(list, i, j);
    }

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
        this.font.getClass();
        return 9;
    }

    public int fontWidth(String string) {
        return this.font.width(string);
    }

    public void fontDrawShadow(String string, int i, int j, int k) {
        this.font.drawShadow(string, (float)i, (float)j, k);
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

    public void narrateLabels() {
        List<String> list = (List)this.children.stream().filter((guiEventListener) -> {
            return guiEventListener instanceof RealmsLabelProxy;
        }).map((guiEventListener) -> {
            return ((RealmsLabelProxy)guiEventListener).getLabel().getText();
        }).collect(Collectors.toList());
        Realms.narrateNow((Iterable)list);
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
        Iterator var2 = this.buttons.iterator();

        while(var2.hasNext()) {
            AbstractWidget abstractWidget = (AbstractWidget)var2.next();
            list.add(((RealmsAbstractButtonProxy)abstractWidget).getButton());
        }

        return list;
    }

    public void buttonsClear() {
        Set<GuiEventListener> set = Sets.newHashSet((Iterable)this.buttons);
        this.children.removeIf(set::contains);
        this.buttons.clear();
    }

    public void removeButton(RealmsButton realmsButton) {
        this.children.remove(realmsButton.getProxy());
        this.buttons.remove(realmsButton.getProxy());
    }

    public boolean mouseClicked(double d, double e, int i) {
        return this.screen.mouseClicked(d, e, i) ? true : super.mouseClicked(d, e, i);
    }

    public boolean mouseReleased(double d, double e, int i) {
        return this.screen.mouseReleased(d, e, i);
    }

    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        return this.screen.mouseDragged(d, e, i, f, g) ? true : super.mouseDragged(d, e, i, f, g);
    }

    public boolean keyPressed(int i, int j, int k) {
        return this.screen.keyPressed(i, j, k) ? true : super.keyPressed(i, j, k);
    }

    public boolean charTyped(char c, int i) {
        return this.screen.charTyped(c, i) ? true : super.charTyped(c, i);
    }

    public void removed() {
        this.screen.removed();
        super.removed();
    }

    public int draw(String string, int i, int j, int k, boolean bl) {
        return bl ? this.font.drawShadow(string, (float)i, (float)j, k) : this.font.draw(string, (float)i, (float)j, k);
    }

    public Font getFont() {
        return this.font;
    }
}

