package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.cursor.StandardCursors;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/**
 * A widget that can be focused and vertically scrolled.
 */
@Environment(EnvType.CLIENT)
public abstract class ScrollableWidget extends ClickableWidget {
    public static final int SCROLLBAR_WIDTH = 6;
    private double scrollY;
    private static final Identifier SCROLLER_TEXTURE = Identifier.ofVanilla("widget/scroller");
    private static final Identifier SCROLLER_BACKGROUND_TEXTURE = Identifier.ofVanilla("widget/scroller_background");
    private boolean scrollbarDragged;

    public ScrollableWidget(int i, int j, int k, int l, Text text) {
        super(i, j, k, l, text);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (!this.visible) {
            return false;
        }

        this.setScrollY(this.getScrollY() - verticalAmount * this.getDeltaYPerScroll());
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (this.scrollbarDragged) {
            if (mouseY < this.getY()) {
                this.setScrollY(0.0);
            } else if (mouseY > this.getBottom()) {
                this.setScrollY(this.getMaxScrollY());
            } else {
                double d = Math.max(1, this.getMaxScrollY());
                int i = this.getScrollbarThumbHeight();
                double e = Math.max(1.0, d / (this.height - i));
                this.setScrollY(this.getScrollY() + deltaY * e);
            }

            return true;
        } else {
            return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        }
    }

    @Override
    public void onRelease(double mouseX, double mouseY) {
        this.scrollbarDragged = false;
    }

    public double getScrollY() {
        return this.scrollY;
    }

    public void setScrollY(double scrollY) {
        this.scrollY = MathHelper.clamp(scrollY, 0.0, this.getMaxScrollY());
    }

    public boolean checkScrollbarDragged(double mouseX, double mouseY, int button) {
        this.scrollbarDragged = this.overflows() && this.isValidClickButton(button) && this.method_74038(mouseX, mouseY);
        return this.scrollbarDragged;
    }

    protected boolean method_74038(double d, double e) {
        return d >= this.getScrollbarX() && d <= this.getScrollbarX() + 6 && e >= this.getY() && e < this.getBottom();
    }

    public void refreshScroll() {
        this.setScrollY(this.scrollY);
    }

    public int getMaxScrollY() {
        return Math.max(0, this.getContentsHeightWithPadding() - this.height);
    }

    /**
     * {@return whether the contents overflow and needs a scrollbar}
     */
    protected boolean overflows() {
        return this.getMaxScrollY() > 0;
    }

    protected int getScrollbarThumbHeight() {
        return MathHelper.clamp((int)((float)(this.height * this.height) / this.getContentsHeightWithPadding()), 32, this.height - 8);
    }

    protected int getScrollbarX() {
        return this.getRight() - 6;
    }

    protected int getScrollbarThumbY() {
        return Math.max(this.getY(), (int)this.scrollY * (this.height - this.getScrollbarThumbHeight()) / this.getMaxScrollY() + this.getY());
    }

    protected void drawScrollbar(DrawContext context, int i, int j) {
        if (this.overflows()) {
            int k = this.getScrollbarX();
            int l = this.getScrollbarThumbHeight();
            int m = this.getScrollbarThumbY();
            context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, SCROLLER_BACKGROUND_TEXTURE, k, this.getY(), 6, this.getHeight());
            context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, SCROLLER_TEXTURE, k, m, 6, l);
            if (this.method_74038(i, j)) {
                context.setCursor(this.scrollbarDragged ? StandardCursors.RESIZE_NS : StandardCursors.POINTING_HAND);
            }
        }
    }

    protected abstract int getContentsHeightWithPadding();

    protected abstract double getDeltaYPerScroll();
}

