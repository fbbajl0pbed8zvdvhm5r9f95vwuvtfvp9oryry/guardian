package net.minecraft.client.gui.widget;

import com.google.common.base.Predicates;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import java.util.function.BiFunction;
import java.util.function.Consumer;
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
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class TextFieldWidget extends ButtonWidget implements Widget, GuiEventListener {
    private final TextRenderer textRenderer;
    private String text = "";
    private int maxLength = 32;
    private int focusedTicks;
    private boolean focused = true;
    private boolean focusUnlocked = true;
    private boolean editable = true;
    private boolean f_0008695;
    private int firstCharacterIndex;
    private int selectionStart;
    private int selectionEnd;
    private int editableColor = 14737632;
    private int uneditableColor = 7368816;
    private String suggestion;
    private Consumer<String> responder;
    private Predicate<String> filter = Predicates.alwaysTrue();
    private BiFunction<String, Integer, String> formatter = (stringx, integer) -> stringx;

    public TextFieldWidget(TextRenderer textRenderer, int i, int j, int k, int l, String string) {
        this(textRenderer, i, j, k, l, null, string);
    }

    public TextFieldWidget(TextRenderer textRenderer, int i, int j, int k, int l, @Nullable TextFieldWidget textFieldWidget, String string) {
        super(i, j, k, l, string);
        this.textRenderer = textRenderer;
        if (textFieldWidget != null) {
            this.setText(textFieldWidget.getText());
        }
    }

    public void setResponder(Consumer<String> consumer) {
        this.responder = consumer;
    }

    public void setFormatter(BiFunction<String, Integer, String> biFunction) {
        this.formatter = biFunction;
    }

    public void tick() {
        this.focusedTicks++;
    }

    @Override
    protected String getNarrationMessage() {
        String string = this.getMessage();
        return string.isEmpty() ? "" : I18n.translate("gui.narrate.editBox", string, this.text);
    }

    public void setText(String string) {
        if (this.filter.test(string)) {
            if (string.length() > this.maxLength) {
                this.text = string.substring(0, this.maxLength);
            } else {
                this.text = string;
            }

            this.setCursorToEnd();
            this.setSelectionEnd(this.selectionStart);
            this.onTextChanged(string);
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
            this.setSelectionStart(i + l);
            this.setSelectionEnd(this.selectionStart);
            this.onTextChanged(this.text);
        }
    }

    private void onTextChanged(String string) {
        if (this.responder != null) {
            this.responder.accept(string);
        }

        this.nextNarration = Utils.getTimeMillis() + 500L;
    }

    private void m_3825263(int i) {
        if (Screen.hasControlDown()) {
            this.eraseWords(i);
        } else {
            this.eraseCharacters(i);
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

                    this.onTextChanged(this.text);
                }
            }
        }
    }

    public int getWordSkipPosition(int i) {
        return this.getWordSkipPosition(i, this.getCursor());
    }

    private int getWordSkipPosition(int i, int j) {
        return this.getWordSkipPosition(i, j, true);
    }

    private int getWordSkipPosition(int i, int j, boolean bl) {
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
        this.setCursor(this.selectionStart + i);
    }

    public void setCursor(int i) {
        this.setSelectionStart(i);
        if (!this.f_0008695) {
            this.setSelectionEnd(this.selectionStart);
        }

        this.onTextChanged(this.text);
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
        if (!this.m_4968487()) {
            return false;
        }

        this.f_0008695 = Screen.hasShiftDown();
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
                    if (this.editable) {
                        this.f_0008695 = false;
                        this.m_3825263(-1);
                        this.f_0008695 = Screen.hasShiftDown();
                    }

                    return true;
                case 260:
                case 264:
                case 265:
                case 266:
                case 267:
                default:
                    return false;
                case 261:
                    if (this.editable) {
                        this.f_0008695 = false;
                        this.m_3825263(1);
                        this.f_0008695 = Screen.hasShiftDown();
                    }

                    return true;
                case 262:
                    if (Screen.hasControlDown()) {
                        this.setCursor(this.getWordSkipPosition(1));
                    } else {
                        this.moveCursor(1);
                    }

                    return true;
                case 263:
                    if (Screen.hasControlDown()) {
                        this.setCursor(this.getWordSkipPosition(-1));
                    } else {
                        this.moveCursor(-1);
                    }

                    return true;
                case 268:
                    this.setCursorToStart();
                    return true;
                case 269:
                    this.setCursorToEnd();
                    return true;
            }
        }
    }

    public boolean m_4968487() {
        return this.isVisible() && this.isFocused() && this.m_5049156();
    }

    @Override
    public boolean charTyped(char c, int i) {
        if (!this.m_4968487()) {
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

        if (this.isFocused() && bl && i == 0) {
            int j = MathHelper.floor(d) - this.x;
            if (this.focused) {
                j -= 4;
            }

            String string = this.textRenderer.trim(this.text.substring(this.firstCharacterIndex), this.getInnerWidth());
            this.setCursor(this.textRenderer.trim(string, j).length() + this.firstCharacterIndex);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void setFocused(boolean bl) {
        super.setFocused(bl);
    }

    @Override
    public void renderButton(int i, int j, float f) {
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
            boolean bl2 = this.isFocused() && this.focusedTicks / 6 % 2 == 0 && bl;
            int n = this.focused ? this.x + 4 : this.x;
            int o = this.focused ? this.y + (this.height - 8) / 2 : this.y;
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
                this.textRenderer.drawWithShadow(this.formatter.apply(string.substring(l), this.selectionStart), p, o, k);
            }

            if (!bl3 && this.suggestion != null) {
                this.textRenderer.drawWithShadow(this.suggestion, q - 1, o, -8355712);
            }

            if (bl2) {
                if (bl3) {
                    GuiElement.fill(q, o - 1, q + 1, o + 1 + 9, -3092272);
                } else {
                    this.textRenderer.drawWithShadow("_", q, o, k);
                }
            }

            if (m != l) {
                int r = n + this.textRenderer.getWidth(string.substring(0, m));
                this.renderSelection(q, o - 1, r - 1, o + 1 + 9);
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

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        GlStateManager.color4f(0.0F, 0.0F, 255.0F, 255.0F);
        GlStateManager.disableTexture();
        GlStateManager.enableColorLogicOp();
        GlStateManager.logicOp(GlStateManager.n.OR_REVERSE);
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION);
        bufferBuilder.vertex(i, l, 0.0).nextVertex();
        bufferBuilder.vertex(k, l, 0.0).nextVertex();
        bufferBuilder.vertex(k, j, 0.0).nextVertex();
        bufferBuilder.vertex(i, j, 0.0).nextVertex();
        tessellator.end();
        GlStateManager.disableColorLogicOp();
        GlStateManager.enableTexture();
    }

    public void setMaxLength(int i) {
        this.maxLength = i;
        if (this.text.length() > i) {
            this.text = this.text.substring(0, i);
            this.onTextChanged(this.text);
        }
    }

    private int getMaxLength() {
        return this.maxLength;
    }

    public int getCursor() {
        return this.selectionStart;
    }

    private boolean hasBorder() {
        return this.focused;
    }

    public void setHasBorder(boolean bl) {
        this.focused = bl;
    }

    public void setEditableColor(int i) {
        this.editableColor = i;
    }

    public void setUneditableColor(int i) {
        this.uneditableColor = i;
    }

    @Override
    public boolean changeFocus(boolean bl) {
        return this.visible && this.editable ? super.changeFocus(bl) : false;
    }

    @Override
    public boolean isMouseOver(double d, double e) {
        return this.visible && d >= this.x && d < this.x + this.width && e >= this.y && e < this.y + this.height;
    }

    @Override
    protected void onFocusedChanged(boolean bl) {
        if (bl) {
            this.focusedTicks = 0;
        }
    }

    private boolean m_5049156() {
        return this.editable;
    }

    public void setEditable(boolean bl) {
        this.editable = bl;
    }

    public int getInnerWidth() {
        return this.hasBorder() ? this.width - 8 : this.width;
    }

    public void setSelectionEnd(int i) {
        int j = this.text.length();
        this.selectionEnd = MathHelper.clamp(i, 0, j);
        if (this.textRenderer != null) {
            if (this.firstCharacterIndex > j) {
                this.firstCharacterIndex = j;
            }

            int k = this.getInnerWidth();
            String string = this.textRenderer.trim(this.text.substring(this.firstCharacterIndex), k);
            int l = string.length() + this.firstCharacterIndex;
            if (this.selectionEnd == this.firstCharacterIndex) {
                this.firstCharacterIndex = this.firstCharacterIndex - this.textRenderer.trim(this.text, k, true).length();
            }

            if (this.selectionEnd > l) {
                this.firstCharacterIndex = this.firstCharacterIndex + (this.selectionEnd - l);
            } else if (this.selectionEnd <= this.firstCharacterIndex) {
                this.firstCharacterIndex = this.firstCharacterIndex - (this.firstCharacterIndex - this.selectionEnd);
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

    public void m_4623095(int i) {
        this.x = i;
    }
}

