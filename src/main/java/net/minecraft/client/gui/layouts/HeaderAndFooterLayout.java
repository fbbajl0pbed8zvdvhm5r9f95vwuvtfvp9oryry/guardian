package net.minecraft.client.gui.layouts;

import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.Screen;

@Environment(EnvType.CLIENT)
public class HeaderAndFooterLayout implements Layout {
    private static final int DEFAULT_HEADER_AND_FOOTER_HEIGHT = 36;
    private static final int DEFAULT_CONTENT_MARGIN_TOP = 30;
    private final FrameLayout headerFrame = new FrameLayout();
    private final FrameLayout footerFrame = new FrameLayout();
    private final FrameLayout contentsFrame = new FrameLayout();
    private final Screen screen;
    private int headerHeight;
    private int footerHeight;

    public HeaderAndFooterLayout(Screen screen) {
        this(screen, 36);
    }

    public HeaderAndFooterLayout(Screen screen, int height) {
        this(screen, height, height);
    }

    public HeaderAndFooterLayout(Screen screen, int headerHeight, int footerHeight) {
        this.screen = screen;
        this.headerHeight = headerHeight;
        this.footerHeight = footerHeight;
        this.headerFrame.defaultChildLayoutSetting().align(0.5F, 0.5F);
        this.footerFrame.defaultChildLayoutSetting().align(0.5F, 0.5F);
        this.contentsFrame.defaultChildLayoutSetting().align(0.5F, 0.0F).paddingTop(30);
    }

    @Override
    public void setX(int x) {
    }

    @Override
    public void setY(int y) {
    }

    @Override
    public int getX() {
        return 0;
    }

    @Override
    public int getY() {
        return 0;
    }

    @Override
    public int getWidth() {
        return this.screen.width;
    }

    @Override
    public int getHeight() {
        return this.screen.height;
    }

    public int getFooterHeight() {
        return this.footerHeight;
    }

    public void setFooterHeight(int footerHeight) {
        this.footerHeight = footerHeight;
    }

    public void setHeaderHeight(int headerHeight) {
        this.headerHeight = headerHeight;
    }

    public int getHeaderHeight() {
        return this.headerHeight;
    }

    @Override
    public void visitChildren(Consumer<LayoutElement> consumer) {
        this.headerFrame.visitChildren(consumer);
        this.contentsFrame.visitChildren(consumer);
        this.footerFrame.visitChildren(consumer);
    }

    @Override
    public void arrangeElements() {
        int i = this.getHeaderHeight();
        int j = this.getFooterHeight();
        this.headerFrame.setMinWidth(this.screen.width);
        this.headerFrame.setMinHeight(i);
        this.headerFrame.setPosition(0, 0);
        this.headerFrame.arrangeElements();
        this.footerFrame.setMinWidth(this.screen.width);
        this.footerFrame.setMinHeight(j);
        this.footerFrame.arrangeElements();
        this.footerFrame.setY(this.screen.height - j);
        this.contentsFrame.setMinWidth(this.screen.width);
        this.contentsFrame.setMinHeight(this.screen.height - i - j);
        this.contentsFrame.setPosition(0, i);
        this.contentsFrame.arrangeElements();
    }

    public <T extends LayoutElement> T addToHeader(T child) {
        return this.headerFrame.addChild(child);
    }

    public <T extends LayoutElement> T addToHeader(T child, LayoutSettings settings) {
        return this.headerFrame.addChild(child, settings);
    }

    public <T extends LayoutElement> T addToFooter(T child) {
        return this.footerFrame.addChild(child);
    }

    public <T extends LayoutElement> T addToFooter(T child, LayoutSettings settings) {
        return this.footerFrame.addChild(child, settings);
    }

    public <T extends LayoutElement> T addToContents(T child) {
        return this.contentsFrame.addChild(child);
    }

    public <T extends LayoutElement> T addToContents(T child, LayoutSettings settings) {
        return this.contentsFrame.addChild(child, settings);
    }

    public LayoutSettings newHeaderLayoutSettings() {
        return this.headerFrame.newChildLayoutSettings();
    }

    public LayoutSettings newContentLayoutSettings() {
        return this.contentsFrame.newChildLayoutSettings();
    }

    public LayoutSettings newFooterLayoutSettings() {
        return this.footerFrame.newChildLayoutSettings();
    }
}

