package net.minecraft.client.gui.widget;

import com.google.common.base.Predicates;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class TextFieldWidget extends GuiElement implements GuiEventListener {
    private final int id;
    private final TextRenderer textRenderer;
    public int x;
    public int y;
    private final int width;
    private final int height;
    private String text = "";
    private int maxLength = 32;
    private int focusedTicks;
    private boolean hasBorder = true;
    private boolean focusUnlocked = true;
    private boolean focused;
    private boolean editable = true;
    private int firstCharacterIndex;
    private int selectionStart;
    private int selectionEnd;
    private int editableColor = 14737632;
    private int uneditableColor = 7368816;
    private boolean visible = true;
    private String suggestion;
    private BiConsumer<Integer, String> responder;
    private Predicate<String> filter = Predicates.alwaysTrue();
    private BiFunction<String, Integer, String> formatter = (string, integer) -> string;

    public TextFieldWidget(int i, TextRenderer textRenderer, int j, int k, int l, int m) {
        this(i, textRenderer, j, k, l, m, null);
    }

    public TextFieldWidget(int i, TextRenderer textRenderer, int j, int k, int l, int m, @Nullable TextFieldWidget textFieldWidget) {
        this.id = i;
        this.textRenderer = textRenderer;
        this.x = j;
        this.y = k;
        this.width = l;
        this.height = m;
        if (textFieldWidget != null) {
            this.setText(textFieldWidget.getText());
        }
    }

    public void setResponder(BiConsumer<Integer, String> biConsumer) {
        this.responder = biConsumer;
    }

    public void setFormatter(BiFunction<String, Integer, String> biFunction) {
        this.formatter = biFunction;
    }

    public void tick() {
        this.focusedTicks++;
    }

    public void setText(String string) {
        if (this.filter.test(string)) {
            if (string.length() > this.maxLength) {
                this.text = string.substring(0, this.maxLength);
            } else {
                this.text = string;
            }

            this.onTextChanged(this.id, string);
            this.setCursorToEnd();
        }
    }

    public String getText() {
        return this.text;
    }

    public String getSelectedText() {
        int i = this.selectionStart < this.selectionEnd ? this.selectionStart : this.selectionEnd;
        int j = this.selectionStart < this.selectionEnd ? this.selectionEnd : this.selectionStart;
        return this.text.substring(i, j);
    }

    public void setFilter(Predicate<String> predicate) {
        this.filter = predicate;
    }

    public void write(String string) {
        String string2 = "";
        String string3 = SharedConstants.stripInvalidChars(string);
        int i = this.selectionStart < this.selectionEnd ? this.selectionStart : this.selectionEnd;
        int j = this.selectionStart < this.selectionEnd ? this.selectionEnd : this.selectionStart;
        int k = this.maxLength - this.text.length() - (i - j);
        if (!this.text.isEmpty()) {
            string2 = string2 + this.text.substring(0, i);
        }

        int l;
        if (k < string3.length()) {
            string2 = string2 + string3.substring(0, k);
            l = k;
        } else {
            string2 = string2 + string3;
            l = string3.length();
        }

        if (!this.text.isEmpty() && j < this.text.length()) {
            string2 = string2 + this.text.substring(j);
        }

        if (this.filter.test(string2)) {
            this.text = string2;
            this.moveCursor(i - this.selectionEnd + l);
            this.onTextChanged(this.id, this.text);
        }
    }

    public void onTextChanged(int i, String string) {
        if (this.responder != null) {
            this.responder.accept(i, string);
        }
    }

    public void eraseWords(int i) {
        if (!this.text.isEmpty()) {
            if (this.selectionEnd != this.selectionStart) {
                this.write("");
            } else {
                this.eraseCharacters(this.getWordSkipPosition(i) - this.selectionStart);
            }
        }
    }

    public void eraseCharacters(int i) {
        if (!this.text.isEmpty()) {
            if (this.selectionEnd != this.selectionStart) {
                this.write("");
            } else {
                boolean bl = i < 0;
                int j = bl ? this.selectionStart + i : this.selectionStart;
                int k = bl ? this.selectionStart : this.selectionStart + i;
                String string = "";
                if (j >= 0) {
                    string = this.text.substring(0, j);
                }

                if (k < this.text.length()) {
                    string = string + this.text.substring(k);
                }

                if (this.filter.test(string)) {
                    this.text = string;
                    if (bl) {
                        this.moveCursor(i);
                    }

                    this.onTextChanged(this.id, this.text);
                }
            }
        }
    }

    public int getWordSkipPosition(int i) {
        return this.getWordSkipPosition(i, this.getCursor());
    }

    public int getWordSkipPosition(int i, int j) {
        return this.getWordSkipPosition(i, j, true);
    }

    public int getWordSkipPosition(int i, int j, boolean bl) {
        int k = j;
        boolean bl2 = i < 0;
        int l = Math.abs(i);

        for (int m = 0; m < l; m++) {
            if (!bl2) {
                int n = this.text.length();
                k = this.text.indexOf(32, k);
                if (k == -1) {
                    k = n;
                } else {
                    while (bl && k < n && this.text.charAt(k) == ' ') {
                        k++;
                    }
                }
            } else {
                while (bl && k > 0 && this.text.charAt(k - 1) == ' ') {
                    k--;
                }

                while (k > 0 && this.text.charAt(k - 1) != ' ') {
                    k--;
                }
            }
        }

        return k;
    }

    public void moveCursor(int i) {
        this.setCursor(this.selectionEnd + i);
    }

    public void setCursor(int i) {
        this.setSelectionStart(i);
        this.setSelectionEnd(this.selectionStart);
        this.onTextChanged(this.id, this.text);
    }

    public void setSelectionStart(int i) {
        this.selectionStart = MathHelper.clamp(i, 0, this.text.length());
    }

    public void setCursorToStart() {
        this.setCursor(0);
    }

    public void setCursorToEnd() {
        this.setCursor(this.text.length());
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (!this.isVisible() || !this.isFocused()) {
            return false;
        }

        if (Screen.isSelectAll(i)) {
            this.setCursorToEnd();
            this.setSelectionEnd(0);
            return true;
        }

        if (Screen.isCopy(i)) {
            Minecraft.getInstance().keyboardHandler.setClipboard(this.getSelectedText());
            return true;
        }

        if (Screen.isPaste(i)) {
            if (this.editable) {
                this.write(Minecraft.getInstance().keyboardHandler.getClipboard());
            }

            return true;
        } else if (Screen.isCut(i)) {
            Minecraft.getInstance().keyboardHandler.setClipboard(this.getSelectedText());
            if (this.editable) {
                this.write("");
            }

            return true;
        } else {
            switch (i) {
                case 259:
                    if (Screen.isControlDown()) {
                        if (this.editable) {
                            this.eraseWords(-1);
                        }
                    } else if (this.editable) {
                        this.eraseCharacters(-1);
                    }

                    return true;
                case 260:
                case 264:
                case 265:
                case 266:
                case 267:
                default:
                    return i != 256;
                case 261:
                    if (Screen.isControlDown()) {
                        if (this.editable) {
                            this.eraseWords(1);
                        }
                    } else if (this.editable) {
                        this.eraseCharacters(1);
                    }

                    return true;
                case 262:
                    if (Screen.isShiftDown()) {
                        if (Screen.isControlDown()) {
                            this.setSelectionEnd(this.getWordSkipPosition(1, this.getSelectionEnd()));
                        } else {
                            this.setSelectionEnd(this.getSelectionEnd() + 1);
                        }
                    } else if (Screen.isControlDown()) {
                        this.setCursor(this.getWordSkipPosition(1));
                    } else {
                        this.moveCursor(1);
                    }

                    return true;
                case 263:
                    if (Screen.isShiftDown()) {
                        if (Screen.isControlDown()) {
                            this.setSelectionEnd(this.getWordSkipPosition(-1, this.getSelectionEnd()));
                        } else {
                            this.setSelectionEnd(this.getSelectionEnd() - 1);
                        }
                    } else if (Screen.isControlDown()) {
                        this.setCursor(this.getWordSkipPosition(-1));
                    } else {
                        this.moveCursor(-1);
                    }

                    return true;
                case 268:
                    if (Screen.isShiftDown()) {
                        this.setSelectionEnd(0);
                    } else {
                        this.setCursorToStart();
                    }

                    return true;
                case 269:
                    if (Screen.isShiftDown()) {
                        this.setSelectionEnd(this.text.length());
                    } else {
                        this.setCursorToEnd();
                    }

                    return true;
            }
        }
    }

    @Override
    public boolean charTyped(char c, int i) {
        if (!this.isVisible() || !this.isFocused()) {
            return false;
        }

        if (SharedConstants.isValidChatChar(c)) {
            if (this.editable) {
                this.write(Character.toString(c));
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (!this.isVisible()) {
            return false;
        }

        boolean bl = d >= this.x && d < this.x + this.width && e >= this.y && e < this.y + this.height;
        if (this.focusUnlocked) {
            this.setFocused(bl);
        }

        if (this.focused && bl && i == 0) {
            int j = MathHelper.floor(d) - this.x;
            if (this.hasBorder) {
                j -= 4;
            }

            String string = this.textRenderer.trim(this.text.substring(this.firstCharacterIndex), this.getInnerWidth());
            this.setCursor(this.textRenderer.trim(string, j).length() + this.firstCharacterIndex);
            return true;
        } else {
            return false;
        }
    }

    public void render(int i, int j, float f) {
        if (this.isVisible()) {
            if (this.hasBorder()) {
                fill(this.x - 1, this.y - 1, this.x + this.width + 1, this.y + this.height + 1, -6250336);
                fill(this.x, this.y, this.x + this.width, this.y + this.height, -16777216);
            }

            int k = this.editable ? this.editableColor : this.uneditableColor;
            int l = this.selectionStart - this.firstCharacterIndex;
            int m = this.selectionEnd - this.firstCharacterIndex;
            String string = this.textRenderer.trim(this.text.substring(this.firstCharacterIndex), this.getInnerWidth());
            boolean bl = l >= 0 && l <= string.length();
            boolean bl2 = this.focused && this.focusedTicks / 6 % 2 == 0 && bl;
            int n = this.hasBorder ? this.x + 4 : this.x;
            int o = this.hasBorder ? this.y + (this.height - 8) / 2 : this.y;
            int p = n;
            if (m > string.length()) {
                m = string.length();
            }

            if (!string.isEmpty()) {
                String string2 = bl ? string.substring(0, l) : string;
                p = this.textRenderer.drawWithShadow(this.formatter.apply(string2, this.firstCharacterIndex), p, o, k);
            }

            boolean bl3 = this.selectionStart < this.text.length() || this.text.length() >= this.getMaxLength();
            int q = p;
            if (!bl) {
                q = l > 0 ? n + this.width : n;
            } else if (bl3) {
                q--;
                p--;
            }

            if (!string.isEmpty() && bl && l < string.length()) {
                p = this.textRenderer.drawWithShadow(this.formatter.apply(string.substring(l), this.selectionStart), p, o, k);
            }

            if (!bl3 && this.suggestion != null) {
                this.textRenderer.drawWithShadow(this.suggestion, q - 1, o, -8355712);
            }

            if (bl2) {
                if (bl3) {
                    GuiElement.fill(q, o - 1, q + 1, o + 1 + this.textRenderer.fontHeight, -3092272);
                } else {
                    this.textRenderer.drawWithShadow("_", q, o, k);
                }
            }

            if (m != l) {
                int r = n + this.textRenderer.getWidth(string.substring(0, m));
                this.renderSelection(q, o - 1, r - 1, o + 1 + this.textRenderer.fontHeight);
            }
        }
    }

    private void renderSelection(int i, int j, int k, int l) {
        if (i < k) {
            int m = i;
            i = k;
            k = m;
        }

        if (j < l) {
            int n = j;
            j = l;
            l = n;
        }

        if (k > this.x + this.width) {
            k = this.x + this.width;
        }

        if (i > this.x + this.width) {
            i = this.x + this.width;
        }

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        GlStateManager.m_64365553(0.0F, 0.0F, 255.0F, 255.0F);
        GlStateManager.disableTexture();
        GlStateManager.enableColorLogicOp();
        GlStateManager.logicOp(GlStateManager.LogicOp.OR_REVERSE);
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION);
        bufferBuilder.vertex(i, l, 0.0).nextVertex();
        bufferBuilder.vertex(k, l, 0.0).nextVertex();
        bufferBuilder.vertex(k, j, 0.0).nextVertex();
        bufferBuilder.vertex(i, j, 0.0).nextVertex();
        tesselator.end();
        GlStateManager.disableColorLogicOp();
        GlStateManager.enableTexture();
    }

    public void setMaxLength(int i) {
        this.maxLength = i;
        if (this.text.length() > i) {
            this.text = this.text.substring(0, i);
            this.onTextChanged(this.id, this.text);
        }
    }

    public int getMaxLength() {
        return this.maxLength;
    }

    public int getCursor() {
        return this.selectionStart;
    }

    public boolean hasBorder() {
        return this.hasBorder;
    }

    public void setHasBorder(boolean bl) {
        this.hasBorder = bl;
    }

    public void setEditableColor(int i) {
        this.editableColor = i;
    }

    public void setUneditableColor(int i) {
        this.uneditableColor = i;
    }

    @Override
    public void changeFocus(boolean bl) {
        this.setFocused(bl);
    }

    @Override
    public boolean m_09071144() {
        return true;
    }

    public void setFocused(boolean bl) {
        if (bl && !this.focused) {
            this.focusedTicks = 0;
        }

        this.focused = bl;
    }

    public boolean isFocused() {
        return this.focused;
    }

    public void setEditable(boolean bl) {
        this.editable = bl;
    }

    public int getSelectionEnd() {
        return this.selectionEnd;
    }

    public int getInnerWidth() {
        return this.hasBorder() ? this.width - 8 : this.width;
    }

    public void setSelectionEnd(int i) {
        int j = this.text.length();
        if (i > j) {
            i = j;
        }

        if (i < 0) {
            i = 0;
        }

        this.selectionEnd = i;
        if (this.textRenderer != null) {
            if (this.firstCharacterIndex > j) {
                this.firstCharacterIndex = j;
            }

            int k = this.getInnerWidth();
            String string = this.textRenderer.trim(this.text.substring(this.firstCharacterIndex), k);
            int l = string.length() + this.firstCharacterIndex;
            if (i == this.firstCharacterIndex) {
                this.firstCharacterIndex = this.firstCharacterIndex - this.textRenderer.trim(this.text, k, true).length();
            }

            if (i > l) {
                this.firstCharacterIndex += i - l;
            } else if (i <= this.firstCharacterIndex) {
                this.firstCharacterIndex = this.firstCharacterIndex - (this.firstCharacterIndex - i);
            }

            this.firstCharacterIndex = MathHelper.clamp(this.firstCharacterIndex, 0, j);
        }
    }

    public void setFocusUnlocked(boolean bl) {
        this.focusUnlocked = bl;
    }

    public boolean isVisible() {
        return this.visible;
    }

    public void setVisible(boolean bl) {
        this.visible = bl;
    }

    public void setSuggestion(@Nullable String string) {
        this.suggestion = string;
    }

    public int getScreenX(int i) {
        return i > this.text.length() ? this.x : this.x + this.textRenderer.getWidth(this.text.substring(0, i));
    }
}

