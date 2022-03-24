package net.minecraft.client.gui.screens.inventory;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Arrays;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.font.TextFieldHelper;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundEditBookPacket;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.apache.commons.lang3.mutable.MutableInt;

@Environment(EnvType.CLIENT)
public class BookEditScreen extends Screen {
    private static final int TEXT_WIDTH = 114;
    private static final int TEXT_HEIGHT = 128;
    private static final int IMAGE_WIDTH = 192;
    private static final int IMAGE_HEIGHT = 192;
    private static final Component EDIT_TITLE_LABEL = new TranslatableComponent("book.editTitle");
    private static final Component FINALIZE_WARNING_LABEL = new TranslatableComponent("book.finalizeWarning");
    private static final FormattedCharSequence BLACK_CURSOR;
    private static final FormattedCharSequence GRAY_CURSOR;
    private final Player owner;
    private final ItemStack book;
    private boolean isModified;
    private boolean isSigning;
    private int frameTick;
    private int currentPage;
    private final List<String> pages = Lists.newArrayList();
    private String title = "";
    private final TextFieldHelper pageEdit = new TextFieldHelper(this::getCurrentPageText, this::setCurrentPageText, this::getClipboard, this::setClipboard, (string) -> {
        return string.length() < 1024 && this.font.wordWrapHeight(string, 114) <= 128;
    });
    private final TextFieldHelper titleEdit = new TextFieldHelper(() -> {
        return this.title;
    }, (string) -> {
        this.title = string;
    }, this::getClipboard, this::setClipboard, (string) -> {
        return string.length() < 16;
    });
    private long lastClickTime;
    private int lastIndex = -1;
    private PageButton forwardButton;
    private PageButton backButton;
    private Button doneButton;
    private Button signButton;
    private Button finalizeButton;
    private Button cancelButton;
    private final InteractionHand hand;
    @Nullable
    private DisplayCache displayCache;
    private Component pageMsg;
    private final Component ownerText;

    public BookEditScreen(Player player, ItemStack itemStack, InteractionHand interactionHand) {
        super(NarratorChatListener.NO_TITLE);
        this.displayCache = BookEditScreen.DisplayCache.EMPTY;
        this.pageMsg = TextComponent.EMPTY;
        this.owner = player;
        this.book = itemStack;
        this.hand = interactionHand;
        CompoundTag compoundTag = itemStack.getTag();
        if (compoundTag != null) {
            List var10001 = this.pages;
            Objects.requireNonNull(var10001);
            BookViewScreen.loadPages(compoundTag, var10001::add);
        }

        if (this.pages.isEmpty()) {
            this.pages.add("");
        }

        this.ownerText = (new TranslatableComponent("book.byAuthor", new Object[]{player.getName()})).withStyle(ChatFormatting.DARK_GRAY);
    }

    private void setClipboard(String string) {
        if (this.minecraft != null) {
            TextFieldHelper.setClipboardContents(this.minecraft, string);
        }

    }

    private String getClipboard() {
        return this.minecraft != null ? TextFieldHelper.getClipboardContents(this.minecraft) : "";
    }

    private int getNumPages() {
        return this.pages.size();
    }

    public void tick() {
        super.tick();
        ++this.frameTick;
    }

    protected void init() {
        this.clearDisplayCache();
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.signButton = (Button)this.addRenderableWidget(new Button(this.width / 2 - 100, 196, 98, 20, new TranslatableComponent("book.signButton"), (button) -> {
            this.isSigning = true;
            this.updateButtonVisibility();
        }));
        this.doneButton = (Button)this.addRenderableWidget(new Button(this.width / 2 + 2, 196, 98, 20, CommonComponents.GUI_DONE, (button) -> {
            this.minecraft.setScreen((Screen)null);
            this.saveChanges(false);
        }));
        this.finalizeButton = (Button)this.addRenderableWidget(new Button(this.width / 2 - 100, 196, 98, 20, new TranslatableComponent("book.finalizeButton"), (button) -> {
            if (this.isSigning) {
                this.saveChanges(true);
                this.minecraft.setScreen((Screen)null);
            }

        }));
        this.cancelButton = (Button)this.addRenderableWidget(new Button(this.width / 2 + 2, 196, 98, 20, CommonComponents.GUI_CANCEL, (button) -> {
            if (this.isSigning) {
                this.isSigning = false;
            }

            this.updateButtonVisibility();
        }));
        int i = (this.width - 192) / 2;
        int j = true;
        this.forwardButton = (PageButton)this.addRenderableWidget(new PageButton(i + 116, 159, true, (button) -> {
            this.pageForward();
        }, true));
        this.backButton = (PageButton)this.addRenderableWidget(new PageButton(i + 43, 159, false, (button) -> {
            this.pageBack();
        }, true));
        this.updateButtonVisibility();
    }

    private void pageBack() {
        if (this.currentPage > 0) {
            --this.currentPage;
        }

        this.updateButtonVisibility();
        this.clearDisplayCacheAfterPageChange();
    }

    private void pageForward() {
        if (this.currentPage < this.getNumPages() - 1) {
            ++this.currentPage;
        } else {
            this.appendPageToBook();
            if (this.currentPage < this.getNumPages() - 1) {
                ++this.currentPage;
            }
        }

        this.updateButtonVisibility();
        this.clearDisplayCacheAfterPageChange();
    }

    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
    }

    private void updateButtonVisibility() {
        this.backButton.visible = !this.isSigning && this.currentPage > 0;
        this.forwardButton.visible = !this.isSigning;
        this.doneButton.visible = !this.isSigning;
        this.signButton.visible = !this.isSigning;
        this.cancelButton.visible = this.isSigning;
        this.finalizeButton.visible = this.isSigning;
        this.finalizeButton.active = !this.title.trim().isEmpty();
    }

    private void eraseEmptyTrailingPages() {
        ListIterator<String> listIterator = this.pages.listIterator(this.pages.size());

        while(listIterator.hasPrevious() && ((String)listIterator.previous()).isEmpty()) {
            listIterator.remove();
        }

    }

    private void saveChanges(boolean bl) {
        if (this.isModified) {
            this.eraseEmptyTrailingPages();
            this.updateLocalCopy(bl);
            int i = this.hand == InteractionHand.MAIN_HAND ? this.owner.getInventory().selected : 40;
            this.minecraft.getConnection().send((Packet)(new ServerboundEditBookPacket(i, this.pages, bl ? Optional.of(this.title.trim()) : Optional.empty())));
        }
    }

    private void updateLocalCopy(boolean bl) {
        ListTag listTag = new ListTag();
        Stream var10000 = this.pages.stream().map(StringTag::valueOf);
        Objects.requireNonNull(listTag);
        var10000.forEach(listTag::add);
        if (!this.pages.isEmpty()) {
            this.book.addTagElement("pages", listTag);
        }

        if (bl) {
            this.book.addTagElement("author", StringTag.valueOf(this.owner.getGameProfile().getName()));
            this.book.addTagElement("title", StringTag.valueOf(this.title.trim()));
        }

    }

    private void appendPageToBook() {
        if (this.getNumPages() < 100) {
            this.pages.add("");
            this.isModified = true;
        }
    }

    public boolean keyPressed(int i, int j, int k) {
        if (super.keyPressed(i, j, k)) {
            return true;
        } else if (this.isSigning) {
            return this.titleKeyPressed(i, j, k);
        } else {
            boolean bl = this.bookKeyPressed(i, j, k);
            if (bl) {
                this.clearDisplayCache();
                return true;
            } else {
                return false;
            }
        }
    }

    public boolean charTyped(char c, int i) {
        if (super.charTyped(c, i)) {
            return true;
        } else if (this.isSigning) {
            boolean bl = this.titleEdit.charTyped(c);
            if (bl) {
                this.updateButtonVisibility();
                this.isModified = true;
                return true;
            } else {
                return false;
            }
        } else if (SharedConstants.isAllowedChatCharacter(c)) {
            this.pageEdit.insertText(Character.toString(c));
            this.clearDisplayCache();
            return true;
        } else {
            return false;
        }
    }

    private boolean bookKeyPressed(int i, int j, int k) {
        if (Screen.isSelectAll(i)) {
            this.pageEdit.selectAll();
            return true;
        } else if (Screen.isCopy(i)) {
            this.pageEdit.copy();
            return true;
        } else if (Screen.isPaste(i)) {
            this.pageEdit.paste();
            return true;
        } else if (Screen.isCut(i)) {
            this.pageEdit.cut();
            return true;
        } else {
            TextFieldHelper.CursorStep cursorStep = Screen.hasControlDown() ? TextFieldHelper.CursorStep.WORD : TextFieldHelper.CursorStep.CHARACTER;
            switch (i) {
                case 257:
                case 335:
                    this.pageEdit.insertText("\n");
                    return true;
                case 259:
                    this.pageEdit.removeFromCursor(-1, cursorStep);
                    return true;
                case 261:
                    this.pageEdit.removeFromCursor(1, cursorStep);
                    return true;
                case 262:
                    this.pageEdit.moveBy(1, Screen.hasShiftDown(), cursorStep);
                    return true;
                case 263:
                    this.pageEdit.moveBy(-1, Screen.hasShiftDown(), cursorStep);
                    return true;
                case 264:
                    this.keyDown();
                    return true;
                case 265:
                    this.keyUp();
                    return true;
                case 266:
                    this.backButton.onPress();
                    return true;
                case 267:
                    this.forwardButton.onPress();
                    return true;
                case 268:
                    this.keyHome();
                    return true;
                case 269:
                    this.keyEnd();
                    return true;
                default:
                    return false;
            }
        }
    }

    private void keyUp() {
        this.changeLine(-1);
    }

    private void keyDown() {
        this.changeLine(1);
    }

    private void changeLine(int i) {
        int j = this.pageEdit.getCursorPos();
        int k = this.getDisplayCache().changeLine(j, i);
        this.pageEdit.setCursorPos(k, Screen.hasShiftDown());
    }

    private void keyHome() {
        if (Screen.hasControlDown()) {
            this.pageEdit.setCursorToStart(Screen.hasShiftDown());
        } else {
            int i = this.pageEdit.getCursorPos();
            int j = this.getDisplayCache().findLineStart(i);
            this.pageEdit.setCursorPos(j, Screen.hasShiftDown());
        }

    }

    private void keyEnd() {
        if (Screen.hasControlDown()) {
            this.pageEdit.setCursorToEnd(Screen.hasShiftDown());
        } else {
            DisplayCache displayCache = this.getDisplayCache();
            int i = this.pageEdit.getCursorPos();
            int j = displayCache.findLineEnd(i);
            this.pageEdit.setCursorPos(j, Screen.hasShiftDown());
        }

    }

    private boolean titleKeyPressed(int i, int j, int k) {
        switch (i) {
            case 257:
            case 335:
                if (!this.title.isEmpty()) {
                    this.saveChanges(true);
                    this.minecraft.setScreen((Screen)null);
                }

                return true;
            case 259:
                this.titleEdit.removeCharsFromCursor(-1);
                this.updateButtonVisibility();
                this.isModified = true;
                return true;
            default:
                return false;
        }
    }

    private String getCurrentPageText() {
        return this.currentPage >= 0 && this.currentPage < this.pages.size() ? (String)this.pages.get(this.currentPage) : "";
    }

    private void setCurrentPageText(String string) {
        if (this.currentPage >= 0 && this.currentPage < this.pages.size()) {
            this.pages.set(this.currentPage, string);
            this.isModified = true;
            this.clearDisplayCache();
        }

    }

    public void render(PoseStack poseStack, int i, int j, float f) {
        this.renderBackground(poseStack);
        this.setFocused((GuiEventListener)null);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, BookViewScreen.BOOK_LOCATION);
        int k = (this.width - 192) / 2;
        int l = true;
        this.blit(poseStack, k, 2, 0, 0, 192, 192);
        int n;
        int o;
        if (this.isSigning) {
            boolean bl = this.frameTick / 6 % 2 == 0;
            FormattedCharSequence formattedCharSequence = FormattedCharSequence.composite(FormattedCharSequence.forward(this.title, Style.EMPTY), bl ? BLACK_CURSOR : GRAY_CURSOR);
            int m = this.font.width((FormattedText)EDIT_TITLE_LABEL);
            this.font.draw(poseStack, (Component)EDIT_TITLE_LABEL, (float)(k + 36 + (114 - m) / 2), 34.0F, 0);
            n = this.font.width(formattedCharSequence);
            this.font.draw(poseStack, (FormattedCharSequence)formattedCharSequence, (float)(k + 36 + (114 - n) / 2), 50.0F, 0);
            o = this.font.width((FormattedText)this.ownerText);
            this.font.draw(poseStack, (Component)this.ownerText, (float)(k + 36 + (114 - o) / 2), 60.0F, 0);
            this.font.drawWordWrap(FINALIZE_WARNING_LABEL, k + 36, 82, 114, 0);
        } else {
            int p = this.font.width((FormattedText)this.pageMsg);
            this.font.draw(poseStack, (Component)this.pageMsg, (float)(k - p + 192 - 44), 18.0F, 0);
            DisplayCache displayCache = this.getDisplayCache();
            LineInfo[] var15 = displayCache.lines;
            n = var15.length;

            for(o = 0; o < n; ++o) {
                LineInfo lineInfo = var15[o];
                this.font.draw(poseStack, lineInfo.asComponent, (float)lineInfo.x, (float)lineInfo.y, -16777216);
            }

            this.renderHighlight(displayCache.selection);
            this.renderCursor(poseStack, displayCache.cursor, displayCache.cursorAtEnd);
        }

        super.render(poseStack, i, j, f);
    }

    private void renderCursor(PoseStack poseStack, Pos2i pos2i, boolean bl) {
        if (this.frameTick / 6 % 2 == 0) {
            pos2i = this.convertLocalToScreen(pos2i);
            if (!bl) {
                int var10001 = pos2i.x;
                int var10002 = pos2i.y - 1;
                int var10003 = pos2i.x + 1;
                int var10004 = pos2i.y;
                Objects.requireNonNull(this.font);
                GuiComponent.fill(poseStack, var10001, var10002, var10003, var10004 + 9, -16777216);
            } else {
                this.font.draw(poseStack, (String)"_", (float)pos2i.x, (float)pos2i.y, 0);
            }
        }

    }

    private void renderHighlight(Rect2i[] rect2is) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        RenderSystem.setShader(GameRenderer::getPositionShader);
        RenderSystem.setShaderColor(0.0F, 0.0F, 255.0F, 255.0F);
        RenderSystem.disableTexture();
        RenderSystem.enableColorLogicOp();
        RenderSystem.logicOp(GlStateManager.LogicOp.OR_REVERSE);
        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        Rect2i[] var4 = rect2is;
        int var5 = rect2is.length;

        for(int var6 = 0; var6 < var5; ++var6) {
            Rect2i rect2i = var4[var6];
            int i = rect2i.getX();
            int j = rect2i.getY();
            int k = i + rect2i.getWidth();
            int l = j + rect2i.getHeight();
            bufferBuilder.vertex((double)i, (double)l, 0.0).endVertex();
            bufferBuilder.vertex((double)k, (double)l, 0.0).endVertex();
            bufferBuilder.vertex((double)k, (double)j, 0.0).endVertex();
            bufferBuilder.vertex((double)i, (double)j, 0.0).endVertex();
        }

        tesselator.end();
        RenderSystem.disableColorLogicOp();
        RenderSystem.enableTexture();
    }

    private Pos2i convertScreenToLocal(Pos2i pos2i) {
        return new Pos2i(pos2i.x - (this.width - 192) / 2 - 36, pos2i.y - 32);
    }

    private Pos2i convertLocalToScreen(Pos2i pos2i) {
        return new Pos2i(pos2i.x + (this.width - 192) / 2 + 36, pos2i.y + 32);
    }

    public boolean mouseClicked(double d, double e, int i) {
        if (super.mouseClicked(d, e, i)) {
            return true;
        } else {
            if (i == 0) {
                long l = Util.getMillis();
                DisplayCache displayCache = this.getDisplayCache();
                int j = displayCache.getIndexAtPosition(this.font, this.convertScreenToLocal(new Pos2i((int)d, (int)e)));
                if (j >= 0) {
                    if (j == this.lastIndex && l - this.lastClickTime < 250L) {
                        if (!this.pageEdit.isSelecting()) {
                            this.selectWord(j);
                        } else {
                            this.pageEdit.selectAll();
                        }
                    } else {
                        this.pageEdit.setCursorPos(j, Screen.hasShiftDown());
                    }

                    this.clearDisplayCache();
                }

                this.lastIndex = j;
                this.lastClickTime = l;
            }

            return true;
        }
    }

    private void selectWord(int i) {
        String string = this.getCurrentPageText();
        this.pageEdit.setSelectionRange(StringSplitter.getWordPosition(string, -1, i, false), StringSplitter.getWordPosition(string, 1, i, false));
    }

    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        if (super.mouseDragged(d, e, i, f, g)) {
            return true;
        } else {
            if (i == 0) {
                DisplayCache displayCache = this.getDisplayCache();
                int j = displayCache.getIndexAtPosition(this.font, this.convertScreenToLocal(new Pos2i((int)d, (int)e)));
                this.pageEdit.setCursorPos(j, true);
                this.clearDisplayCache();
            }

            return true;
        }
    }

    private DisplayCache getDisplayCache() {
        if (this.displayCache == null) {
            this.displayCache = this.rebuildDisplayCache();
            this.pageMsg = new TranslatableComponent("book.pageIndicator", new Object[]{this.currentPage + 1, this.getNumPages()});
        }

        return this.displayCache;
    }

    private void clearDisplayCache() {
        this.displayCache = null;
    }

    private void clearDisplayCacheAfterPageChange() {
        this.pageEdit.setCursorToEnd();
        this.clearDisplayCache();
    }

    private DisplayCache rebuildDisplayCache() {
        String string = this.getCurrentPageText();
        if (string.isEmpty()) {
            return BookEditScreen.DisplayCache.EMPTY;
        } else {
            int i = this.pageEdit.getCursorPos();
            int j = this.pageEdit.getSelectionPos();
            IntList intList = new IntArrayList();
            List<LineInfo> list = Lists.newArrayList();
            MutableInt mutableInt = new MutableInt();
            MutableBoolean mutableBoolean = new MutableBoolean();
            StringSplitter stringSplitter = this.font.getSplitter();
            stringSplitter.splitLines(string, 114, Style.EMPTY, true, (style, ix, jx) -> {
                int k = mutableInt.getAndIncrement();
                String string2 = string.substring(ix, jx);
                mutableBoolean.setValue(string2.endsWith("\n"));
                String string3 = StringUtils.stripEnd(string2, " \n");
                Objects.requireNonNull(this.font);
                int l = k * 9;
                Pos2i pos2i = this.convertLocalToScreen(new Pos2i(0, l));
                intList.add(ix);
                list.add(new LineInfo(style, string3, pos2i.x, pos2i.y));
            });
            int[] is = intList.toIntArray();
            boolean bl = i == string.length();
            Pos2i pos2i2;
            int m;
            if (bl && mutableBoolean.isTrue()) {
                int var10003 = list.size();
                Objects.requireNonNull(this.font);
                pos2i2 = new Pos2i(0, var10003 * 9);
            } else {
                int k = findLineFromPos(is, i);
                m = this.font.width(string.substring(is[k], i));
                Objects.requireNonNull(this.font);
                pos2i2 = new Pos2i(m, k * 9);
            }

            List<Rect2i> list2 = Lists.newArrayList();
            if (i != j) {
                m = Math.min(i, j);
                int n = Math.max(i, j);
                int o = findLineFromPos(is, m);
                int p = findLineFromPos(is, n);
                int q;
                int t;
                if (o == p) {
                    Objects.requireNonNull(this.font);
                    q = o * 9;
                    t = is[o];
                    list2.add(this.createPartialLineSelection(string, stringSplitter, m, n, q, t));
                } else {
                    q = o + 1 > is.length ? string.length() : is[o + 1];
                    Objects.requireNonNull(this.font);
                    list2.add(this.createPartialLineSelection(string, stringSplitter, m, q, o * 9, is[o]));

                    for(t = o + 1; t < p; ++t) {
                        Objects.requireNonNull(this.font);
                        int u = t * 9;
                        String string2 = string.substring(is[t], is[t + 1]);
                        int v = (int)stringSplitter.stringWidth(string2);
                        Pos2i var10002 = new Pos2i(0, u);
                        Objects.requireNonNull(this.font);
                        list2.add(this.createSelection(var10002, new Pos2i(v, u + 9)));
                    }

                    int var10004 = is[p];
                    Objects.requireNonNull(this.font);
                    list2.add(this.createPartialLineSelection(string, stringSplitter, var10004, n, p * 9, is[p]));
                }
            }

            return new DisplayCache(string, pos2i2, bl, is, (LineInfo[])list.toArray(new LineInfo[0]), (Rect2i[])list2.toArray(new Rect2i[0]));
        }
    }

    static int findLineFromPos(int[] is, int i) {
        int j = Arrays.binarySearch(is, i);
        return j < 0 ? -(j + 2) : j;
    }

    private Rect2i createPartialLineSelection(String string, StringSplitter stringSplitter, int i, int j, int k, int l) {
        String string2 = string.substring(l, i);
        String string3 = string.substring(l, j);
        Pos2i pos2i = new Pos2i((int)stringSplitter.stringWidth(string2), k);
        int var10002 = (int)stringSplitter.stringWidth(string3);
        Objects.requireNonNull(this.font);
        Pos2i pos2i2 = new Pos2i(var10002, k + 9);
        return this.createSelection(pos2i, pos2i2);
    }

    private Rect2i createSelection(Pos2i pos2i, Pos2i pos2i2) {
        Pos2i pos2i3 = this.convertLocalToScreen(pos2i);
        Pos2i pos2i4 = this.convertLocalToScreen(pos2i2);
        int i = Math.min(pos2i3.x, pos2i4.x);
        int j = Math.max(pos2i3.x, pos2i4.x);
        int k = Math.min(pos2i3.y, pos2i4.y);
        int l = Math.max(pos2i3.y, pos2i4.y);
        return new Rect2i(i, k, j - i, l - k);
    }

    static {
        BLACK_CURSOR = FormattedCharSequence.forward("_", Style.EMPTY.withColor(ChatFormatting.BLACK));
        GRAY_CURSOR = FormattedCharSequence.forward("_", Style.EMPTY.withColor(ChatFormatting.GRAY));
    }

    @Environment(EnvType.CLIENT)
    private static class DisplayCache {
        static final DisplayCache EMPTY;
        private final String fullText;
        final Pos2i cursor;
        final boolean cursorAtEnd;
        private final int[] lineStarts;
        final LineInfo[] lines;
        final Rect2i[] selection;

        public DisplayCache(String string, Pos2i pos2i, boolean bl, int[] is, LineInfo[] lineInfos, Rect2i[] rect2is) {
            this.fullText = string;
            this.cursor = pos2i;
            this.cursorAtEnd = bl;
            this.lineStarts = is;
            this.lines = lineInfos;
            this.selection = rect2is;
        }

        public int getIndexAtPosition(Font font, Pos2i pos2i) {
            int var10000 = pos2i.y;
            Objects.requireNonNull(font);
            int i = var10000 / 9;
            if (i < 0) {
                return 0;
            } else if (i >= this.lines.length) {
                return this.fullText.length();
            } else {
                LineInfo lineInfo = this.lines[i];
                return this.lineStarts[i] + font.getSplitter().plainIndexAtWidth(lineInfo.contents, pos2i.x, lineInfo.style);
            }
        }

        public int changeLine(int i, int j) {
            int k = BookEditScreen.findLineFromPos(this.lineStarts, i);
            int l = k + j;
            int p;
            if (0 <= l && l < this.lineStarts.length) {
                int m = i - this.lineStarts[k];
                int n = this.lines[l].contents.length();
                p = this.lineStarts[l] + Math.min(m, n);
            } else {
                p = i;
            }

            return p;
        }

        public int findLineStart(int i) {
            int j = BookEditScreen.findLineFromPos(this.lineStarts, i);
            return this.lineStarts[j];
        }

        public int findLineEnd(int i) {
            int j = BookEditScreen.findLineFromPos(this.lineStarts, i);
            return this.lineStarts[j] + this.lines[j].contents.length();
        }

        static {
            EMPTY = new DisplayCache("", new Pos2i(0, 0), true, new int[]{0}, new LineInfo[]{new LineInfo(Style.EMPTY, "", 0, 0)}, new Rect2i[0]);
        }
    }

    @Environment(EnvType.CLIENT)
    private static class LineInfo {
        final Style style;
        final String contents;
        final Component asComponent;
        final int x;
        final int y;

        public LineInfo(Style style, String string, int i, int j) {
            this.style = style;
            this.contents = string;
            this.x = i;
            this.y = j;
            this.asComponent = (new TextComponent(string)).setStyle(style);
        }
    }

    @Environment(EnvType.CLIENT)
    static class Pos2i {
        public final int x;
        public final int y;

        Pos2i(int i, int j) {
            this.x = i;
            this.y = j;
        }
    }
}

