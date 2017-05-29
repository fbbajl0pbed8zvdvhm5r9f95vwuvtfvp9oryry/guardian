package net.minecraft.client.gui.widget;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.OverworldGeneratorOptionsWidget;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class TextFieldWidget extends GuiElement {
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
    private OverworldGeneratorOptionsWidget.Controller controller;
    private Predicate<String> filter = Predicates.alwaysTrue();

    public TextFieldWidget(int i, TextRenderer textRenderer, int j, int k, int l, int m) {
        this.id = i;
        this.textRenderer = textRenderer;
        this.x = j;
        this.y = k;
        this.width = l;
        this.height = m;
    }

    public void setController(OverworldGeneratorOptionsWidget.Controller controller) {
        this.controller = controller;
    }

    public void tick() {
        this.focusedTicks++;
    }

    public void setText(String string) {
        if (this.filter.apply(string)) {
            if (string.length() > this.maxLength) {
                this.text = string.substring(0, this.maxLength);
            } else {
                this.text = string;
            }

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

        if (this.filter.apply(string2)) {
            this.text = string2;
            this.moveCursor(i - this.selectionEnd + l);
            this.onTextChanged(this.id, this.text);
        }
    }

    public void onTextChanged(int i, String string) {
        if (this.controller != null) {
            this.controller.setValue(i, string);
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

                if (this.filter.apply(string)) {
                    this.text = string;
                    if (bl) {
                        this.moveCursor(i);
                    }

                    this.onTextChanged(this.id, this.text);
                }
            }
        }
    }

    public int getId() {
        return this.id;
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
        this.selectionStart = i;
        int j = this.text.length();
        this.selectionStart = MathHelper.clamp(this.selectionStart, 0, j);
        this.setSelectionEnd(this.selectionStart);
    }

    public void setCursorToStart() {
        this.setCursor(0);
    }

    public void setCursorToEnd() {
        this.setCursor(this.text.length());
    }

    public boolean keyPressed(char c, int i) {
        if (!this.focused) {
            return false;
        }

        if (Screen.isSelectAll(i)) {
            this.setCursorToEnd();
            this.setSelectionEnd(0);
            return true;
        }

        if (Screen.isCopy(i)) {
            Screen.setClipboard(this.getSelectedText());
            return true;
        }

        if (Screen.isPaste(i)) {
            if (this.editable) {
                this.write(Screen.getClipboard());
            }

            return true;
        } else if (Screen.isCut(i)) {
            Screen.setClipboard(this.getSelectedText());
            if (this.editable) {
                this.write("");
            }

            return true;
        } else {
            switch (i) {
                case 14:
                    if (Screen.isControlDown()) {
                        if (this.editable) {
                            this.eraseWords(-1);
                        }
                    } else if (this.editable) {
                        this.eraseCharacters(-1);
                    }

                    return true;
                case 199:
                    if (Screen.isShiftDown()) {
                        this.setSelectionEnd(0);
                    } else {
                        this.setCursorToStart();
                    }

                    return true;
                case 203:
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
                case 205:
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
                case 207:
                    if (Screen.isShiftDown()) {
                        this.setSelectionEnd(this.text.length());
                    } else {
                        this.setCursorToEnd();
                    }

                    return true;
                case 211:
                    if (Screen.isControlDown()) {
                        if (this.editable) {
                            this.eraseWords(1);
                        }
                    } else if (this.editable) {
                        this.eraseCharacters(1);
                    }

                    return true;
                default:
                    if (SharedConstants.isValidChatChar(c)) {
                        if (this.editable) {
                            this.write(Character.toString(c));
                        }

                        return true;
                    } else {
                        return false;
                    }
            }
        }
    }

    public boolean mouseClicked(int i, int j, int k) {
        boolean bl = i >= this.x && i < this.x + this.width && j >= this.y && j < this.y + this.height;
        if (this.focusUnlocked) {
            this.setFocused(bl);
        }

        if (this.focused && bl && k == 0) {
            int l = i - this.x;
            if (this.hasBorder) {
                l -= 4;
            }

            String string = this.textRenderer.trim(this.text.substring(this.firstCharacterIndex), this.getInnerWidth());
            this.setCursor(this.textRenderer.trim(string, l).length() + this.firstCharacterIndex);
            return true;
        } else {
            return false;
        }
    }

    public void render() {
        if (this.isVisible()) {
            if (this.hasBorder()) {
                fill(this.x - 1, this.y - 1, this.x + this.width + 1, this.y + this.height + 1, -6250336);
                fill(this.x, this.y, this.x + this.width, this.y + this.height, -16777216);
            }

            int i = this.editable ? this.editableColor : this.uneditableColor;
            int j = this.selectionStart - this.firstCharacterIndex;
            int k = this.selectionEnd - this.firstCharacterIndex;
            String string = this.textRenderer.trim(this.text.substring(this.firstCharacterIndex), this.getInnerWidth());
            boolean bl = j >= 0 && j <= string.length();
            boolean bl2 = this.focused && this.focusedTicks / 6 % 2 == 0 && bl;
            int l = this.hasBorder ? this.x + 4 : this.x;
            int m = this.hasBorder ? this.y + (this.height - 8) / 2 : this.y;
            int n = l;
            if (k > string.length()) {
                k = string.length();
            }

            if (!string.isEmpty()) {
                String string2 = bl ? string.substring(0, j) : string;
                n = this.textRenderer.drawWithShadow(string2, n, m, i);
            }

            boolean bl3 = this.selectionStart < this.text.length() || this.text.length() >= this.getMaxLength();
            int o = n;
            if (!bl) {
                o = j > 0 ? l + this.width : l;
            } else if (bl3) {
                o--;
                n--;
            }

            if (!string.isEmpty() && bl && j < string.length()) {
                n = this.textRenderer.drawWithShadow(string.substring(j), n, m, i);
            }

            if (bl2) {
                if (bl3) {
                    GuiElement.fill(o, m - 1, o + 1, m + 1 + this.textRenderer.fontHeight, -3092272);
                } else {
                    this.textRenderer.drawWithShadow("_", o, m, i);
                }
            }

            if (k != j) {
                int p = l + this.textRenderer.getWidth(string.substring(0, k));
                this.renderSelection(o, m - 1, p - 1, m + 1 + this.textRenderer.fontHeight);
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
        GlStateManager.color4f(0.0F, 0.0F, 255.0F, 255.0F);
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

    public void setFocused(boolean bl) {
        if (bl && !this.focused) {
            this.focusedTicks = 0;
        }

        this.focused = bl;
        if (Minecraft.getInstance().screen != null) {
            Minecraft.getInstance().screen.setFocused(bl);
        }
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
}

