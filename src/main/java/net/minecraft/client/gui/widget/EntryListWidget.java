package net.minecraft.client.gui.widget;

import com.google.common.collect.Lists;
import java.util.AbstractList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.ParentElement;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.navigation.NavigationDirection;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.screen.narration.NarrationPart;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public abstract class EntryListWidget<E extends EntryListWidget.Entry<E>> extends ContainerWidget {
    private static final Identifier MENU_LIST_BACKGROUND_TEXTURE = Identifier.ofVanilla("textures/gui/menu_list_background.png");
    private static final Identifier INWORLD_MENU_LIST_BACKGROUND_TEXTURE = Identifier.ofVanilla("textures/gui/inworld_menu_list_background.png");
    private static final int field_62110 = 2;
    protected final MinecraftClient client;
    protected final int field_62109;
    private final List<E> children = new EntryListWidget.Entries();
    protected boolean centerListVertically = true;
    @Nullable
    private E selected;
    @Nullable
    private E hoveredEntry;

    public EntryListWidget(MinecraftClient client, int i, int j, int k, int itemHeight) {
        super(0, k, i, j, ScreenTexts.EMPTY);
        this.client = client;
        this.field_62109 = itemHeight;
    }

    /**
     * {@return the selected entry of this entry list, or {@code null} if there is none}
     */
    @Nullable
    public E getSelectedOrNull() {
        return this.selected;
    }

    public void setSelected(@Nullable E entry) {
        this.selected = entry;
        if (entry != null) {
            boolean bl = entry.method_73382() < this.getY();
            boolean bl2 = entry.method_73386() > this.getBottom();
            if (this.client.getNavigationType().isKeyboard() || bl || bl2) {
                this.method_73377(entry);
            }
        }
    }

    @Nullable
    public E getFocused() {
        return (E)super.getFocused();
    }

    @Override
    public final List<E> children() {
        return Collections.unmodifiableList(this.children);
    }

    protected void method_73372(Comparator<E> comparator) {
        this.children.sort(comparator);
        this.method_73367();
    }

    protected void method_73368(int i, int j) {
        Collections.swap(this.children, i, j);
        this.method_73367();
        this.method_73377(this.children.get(j));
    }

    protected void clearEntries() {
        this.children.clear();
        this.selected = null;
    }

    protected void method_73374(E entry) {
        this.children.removeIf(entry2 -> entry2 != entry);
        if (this.selected != entry) {
            this.setSelected(null);
        }
    }

    public void replaceEntries(Collection<E> collection) {
        this.clearEntries();

        for (E entry : collection) {
            this.addEntry(entry);
        }
    }

    private int method_73376() {
        return this.getY() + 2;
    }

    public int method_73378() {
        int i = this.method_73376() - (int)this.getScrollY();

        for (E entry : this.children) {
            i += entry.getHeight();
        }

        return i;
    }

    protected int addEntry(E entry) {
        return this.method_73370(entry, this.field_62109);
    }

    protected int method_73370(E entry, int i) {
        entry.setX(this.getRowLeft());
        entry.method_73381(this.getRowWidth());
        entry.setY(this.method_73378());
        entry.method_73383(i);
        this.children.add(entry);
        return this.children.size() - 1;
    }

    protected void addEntryToTop(E entry) {
        this.method_73375(entry, this.field_62109);
    }

    protected void method_73375(E entry, int i) {
        double d = this.getMaxScrollY() - this.getScrollY();
        entry.method_73383(i);
        this.children.addFirst(entry);
        this.method_73367();
        this.setScrollY(this.getMaxScrollY() - d);
    }

    private void method_73367() {
        int i = this.method_73376() - (int)this.getScrollY();

        for (E entry : this.children) {
            entry.setY(i);
            i += entry.getHeight();
            entry.setX(this.getRowLeft());
            entry.method_73381(this.getRowWidth());
        }
    }

    protected void removeEntryWithoutScrolling(E entry) {
        double d = this.getMaxScrollY() - this.getScrollY();
        this.removeEntry(entry);
        this.setScrollY(this.getMaxScrollY() - d);
    }

    protected int getEntryCount() {
        return this.children().size();
    }

    protected boolean method_73379() {
        return true;
    }

    @Nullable
    protected final E getEntryAtPosition(double x, double y) {
        for (E entry : this.children) {
            if (entry.isMouseOver(x, y)) {
                return entry;
            }
        }

        return null;
    }

    public void position(int width, ThreePartsLayoutWidget layout) {
        this.position(width, layout.getContentHeight(), layout.getHeaderHeight());
    }

    public void position(int width, int height, int y) {
        this.method_73369(width, height, 0, y);
    }

    public void method_73369(int i, int j, int k, int l) {
        this.setDimensions(i, j);
        this.setPosition(k, l);
        this.method_73367();
        if (this.getSelectedOrNull() != null) {
            this.method_73377(this.getSelectedOrNull());
        }

        this.refreshScroll();
    }

    @Override
    protected int getContentsHeightWithPadding() {
        int i = 0;

        for (E entry : this.children) {
            i += entry.getHeight();
        }

        return i + 4;
    }

    @Override
    public void renderWidget(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        this.hoveredEntry = this.isMouseOver(mouseX, mouseY) ? this.getEntryAtPosition(mouseX, mouseY) : null;
        this.drawMenuListBackground(context);
        this.enableScissor(context);
        this.renderList(context, mouseX, mouseY, deltaTicks);
        context.disableScissor();
        this.drawHeaderAndFooterSeparators(context);
        this.drawScrollbar(context);
    }

    protected void drawHeaderAndFooterSeparators(DrawContext context) {
        Identifier identifier = this.client.world == null ? Screen.HEADER_SEPARATOR_TEXTURE : Screen.INWORLD_HEADER_SEPARATOR_TEXTURE;
        Identifier identifier2 = this.client.world == null ? Screen.FOOTER_SEPARATOR_TEXTURE : Screen.INWORLD_FOOTER_SEPARATOR_TEXTURE;
        context.drawTexture(RenderPipelines.GUI_TEXTURED, identifier, this.getX(), this.getY() - 2, 0.0F, 0.0F, this.getWidth(), 2, 32, 2);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, identifier2, this.getX(), this.getBottom(), 0.0F, 0.0F, this.getWidth(), 2, 32, 2);
    }

    protected void drawMenuListBackground(DrawContext context) {
        Identifier identifier = this.client.world == null ? MENU_LIST_BACKGROUND_TEXTURE : INWORLD_MENU_LIST_BACKGROUND_TEXTURE;
        context.drawTexture(
            RenderPipelines.GUI_TEXTURED,
            identifier,
            this.getX(),
            this.getY(),
            this.getRight(),
            this.getBottom() + (int)this.getScrollY(),
            this.getWidth(),
            this.getHeight(),
            32,
            32
        );
    }

    protected void enableScissor(DrawContext context) {
        context.enableScissor(this.getX(), this.getY(), this.getRight(), this.getBottom());
    }

    protected void method_73377(E entry) {
        int i = entry.getY() - this.getY() - 2;
        if (i < 0) {
            this.scroll(i);
        }

        int j = this.getBottom() - entry.getY() - entry.getHeight() - 2;
        if (j < 0) {
            this.scroll(-j);
        }
    }

    protected void centerScrollOn(E entry) {
        int i = 0;

        for (E entry2 : this.children) {
            if (entry2 == entry) {
                i += entry2.getHeight() / 2;
                break;
            }

            i += entry2.getHeight();
        }

        this.setScrollY(i - this.height / 2.0);
    }

    private void scroll(int amount) {
        this.setScrollY(this.getScrollY() + amount);
    }

    @Override
    public void setScrollY(double scrollY) {
        super.setScrollY(scrollY);
        this.method_73367();
    }

    @Override
    protected double getDeltaYPerScroll() {
        return this.field_62109 / 2.0;
    }

    @Override
    protected int getScrollbarX() {
        return this.getRowRight() + 6 + 2;
    }

    @Override
    public Optional<Element> hoveredElement(double mouseX, double mouseY) {
        return Optional.ofNullable(this.getEntryAtPosition(mouseX, mouseY));
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        if (!focused) {
            this.setFocused(null);
        }
    }

    @Override
    public void setFocused(@Nullable Element focused) {
        E entry = this.getFocused();
        if (entry != focused && entry instanceof ParentElement parentElement) {
            parentElement.setFocused(null);
        }

        super.setFocused(focused);
        int i = this.children.indexOf(focused);
        if (i >= 0) {
            E entry2 = this.children.get(i);
            this.setSelected(entry2);
        }
    }

    @Nullable
    protected E getNeighboringEntry(NavigationDirection direction) {
        return this.getNeighboringEntry(direction, entry -> true);
    }

    @Nullable
    protected E getNeighboringEntry(NavigationDirection direction, Predicate<E> predicate) {
        return this.getNeighboringEntry(direction, predicate, this.getSelectedOrNull());
    }

    @Nullable
    protected E getNeighboringEntry(NavigationDirection direction, Predicate<E> predicate, @Nullable E selected) {
        int i = switch (direction) {
            case RIGHT, LEFT -> 0;
            case UP -> -1;
            case DOWN -> 1;
        };
        if (!this.children().isEmpty() && i != 0) {
            int j;
            if (selected == null) {
                j = i > 0 ? 0 : this.children().size() - 1;
            } else {
                j = this.children().indexOf(selected) + i;
            }

            for (int l = j; l >= 0 && l < this.children.size(); l += i) {
                E entry = this.children().get(l);
                if (predicate.test(entry)) {
                    return entry;
                }
            }
        }

        return null;
    }

    protected void renderList(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        for (E entry : this.children) {
            if (entry.getY() + entry.getHeight() >= this.getY() && entry.getY() <= this.getBottom()) {
                this.renderEntry(context, mouseX, mouseY, deltaTicks, entry);
            }
        }
    }

    protected void renderEntry(DrawContext context, int mouseX, int mouseY, float delta, E entry) {
        if (this.method_73379() && this.getSelectedOrNull() == entry) {
            int i = this.isFocused() ? -1 : -8355712;
            this.drawSelectionHighlight(context, entry, i);
        }

        entry.render(context, mouseX, mouseY, Objects.equals(this.hoveredEntry, entry), delta);
    }

    protected void drawSelectionHighlight(DrawContext context, EntryListWidget.Entry<?> entry, int i) {
        int j = entry.getX();
        int k = entry.getY();
        int l = j + entry.getWidth();
        int m = k + entry.getHeight();
        context.fill(j, k, l, m, i);
        context.fill(j + 1, k + 1, l - 1, m - 1, Colors.BLACK);
    }

    public int getRowLeft() {
        return this.getX() + this.width / 2 - this.getRowWidth() / 2;
    }

    public int getRowRight() {
        return this.getRowLeft() + this.getRowWidth();
    }

    public int getRowTop(int index) {
        return this.children.get(index).getY();
    }

    public int getRowBottom(int index) {
        E entry = this.children.get(index);
        return entry.getY() + entry.getHeight();
    }

    public int getRowWidth() {
        return 220;
    }

    @Override
    public Selectable.SelectionType getType() {
        if (this.isFocused()) {
            return Selectable.SelectionType.FOCUSED;
        } else {
            return this.hoveredEntry != null ? Selectable.SelectionType.HOVERED : Selectable.SelectionType.NONE;
        }
    }

    protected void method_73373(List<E> list) {
        list.forEach(this::removeEntry);
    }

    protected void removeEntry(E entry) {
        boolean bl = this.children.remove(entry);
        if (bl) {
            this.method_73367();
            if (entry == this.getSelectedOrNull()) {
                this.setSelected(null);
            }
        }
    }

    @Nullable
    protected E getHoveredEntry() {
        return this.hoveredEntry;
    }

    void setEntryParentList(EntryListWidget.Entry<E> entry) {
        entry.parentList = this;
    }

    protected void appendNarrations(NarrationMessageBuilder builder, E entry) {
        List<E> list = this.children();
        if (list.size() > 1) {
            int i = list.indexOf(entry);
            if (i != -1) {
                builder.put(NarrationPart.POSITION, Text.translatable("narrator.position.list", i + 1, list.size()));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class Entries extends AbstractList<E> {
        private final List<E> entries = Lists.newArrayList();

        public E get(int i) {
            return this.entries.get(i);
        }

        @Override
        public int size() {
            return this.entries.size();
        }

        public E set(int i, E entry) {
            E entry2 = this.entries.set(i, entry);
            EntryListWidget.this.setEntryParentList(entry);
            return entry2;
        }

        public void add(int i, E entry) {
            this.entries.add(i, entry);
            EntryListWidget.this.setEntryParentList(entry);
        }

        public E remove(int i) {
            return this.entries.remove(i);
        }
    }

    @Environment(EnvType.CLIENT)
    protected abstract static class Entry<E extends EntryListWidget.Entry<E>> implements Element, Widget {
        public static final int field_62115 = 2;
        private int field_62111 = 0;
        private int field_62112 = 0;
        private int field_62113 = 0;
        private int field_62114;
        @Deprecated
        EntryListWidget<E> parentList;

        @Override
        public void setFocused(boolean focused) {
        }

        @Override
        public boolean isFocused() {
            return this.parentList.getFocused() == this;
        }

        /**
         * Renders an entry in a list.
         * 
         * @param index the index of the entry
         * @param y the Y coordinate of the entry
         */
        public abstract void render(DrawContext context, int index, int y, boolean bl, float f);

        @Override
        public boolean isMouseOver(double mouseX, double mouseY) {
            return this.getNavigationFocus().contains((int)mouseX, (int)mouseY);
        }

        @Override
        public void setX(int x) {
            this.field_62111 = x;
        }

        @Override
        public void setY(int y) {
            this.field_62112 = y;
        }

        public void method_73381(int i) {
            this.field_62113 = i;
        }

        public void method_73383(int i) {
            this.field_62114 = i;
        }

        public int method_73380() {
            return this.getX() + 2;
        }

        public int method_73382() {
            return this.getY() + 2;
        }

        public int method_73384() {
            return this.getHeight() - 4;
        }

        public int method_73385() {
            return this.method_73382() + this.method_73384() / 2;
        }

        public int method_73386() {
            return this.method_73382() + this.method_73384();
        }

        public int method_73387() {
            return this.getWidth() - 4;
        }

        public int method_73388() {
            return this.method_73380() + this.method_73387() / 2;
        }

        public int method_73389() {
            return this.method_73380() + this.method_73387();
        }

        @Override
        public int getX() {
            return this.field_62111;
        }

        @Override
        public int getY() {
            return this.field_62112;
        }

        @Override
        public int getWidth() {
            return this.field_62113;
        }

        @Override
        public int getHeight() {
            return this.field_62114;
        }

        @Override
        public void forEachChild(Consumer<ClickableWidget> consumer) {
        }

        @Override
        public ScreenRect getNavigationFocus() {
            return Widget.super.getNavigationFocus();
        }
    }
}

