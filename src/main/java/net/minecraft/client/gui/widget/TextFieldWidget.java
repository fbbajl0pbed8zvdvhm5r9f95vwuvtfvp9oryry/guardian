package net.minecraft.client.gui.widget;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.OverworldGeneratorOptionsWidget__Controller;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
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
    private OverworldGeneratorOptionsWidget__Controller controller;
    private Predicate filter = Predicates.alwaysTrue();

    public TextFieldWidget(int var1, TextRenderer var2, int var3, int var4, int var5, int var6) {
        this.id = var1;
        this.textRenderer = var2;
        this.x = var3;
        this.y = var4;
        this.width = var5;
        this.height = var6;
    }

    public void setController(OverworldGeneratorOptionsWidget__Controller var1) {
        this.controller = var1;
    }

    public void tick() {
        this.focusedTicks++;
    }

    public void setText(String var1) {
        if (this.filter.apply(var1)) {
            if (var1.length() > this.maxLength) {
                this.text = var1.substring(0, this.maxLength);
            } else {
                this.text = var1;
            }

            this.setCursorToEnd();
        }
    }

    public String getText() {
        return this.text;
    }

    public String getSelectedText() {
        int var1 = this.selectionStart < this.selectionEnd ? this.selectionStart : this.selectionEnd;
        int var2 = this.selectionStart < this.selectionEnd ? this.selectionEnd : this.selectionStart;
        return this.text.substring(var1, var2);
    }

    public void setFilter(Predicate var1) {
        this.filter = var1;
    }

    public void write(String var1) {
        String var2 = "";
        String var3 = SharedConstants.stripInvalidChars(var1);
        int var4 = this.selectionStart < this.selectionEnd ? this.selectionStart : this.selectionEnd;
        int var5 = this.selectionStart < this.selectionEnd ? this.selectionEnd : this.selectionStart;
        int var6 = this.maxLength - this.text.length() - (var4 - var5);
        int var7 = 0;
        if (this.text.length() > 0) {
            var2 = var2 + this.text.substring(0, var4);
        }

        if (var6 < var3.length()) {
            var2 = var2 + var3.substring(0, var6);
            var7 = var6;
        } else {
            var2 = var2 + var3;
            var7 = var3.length();
        }

        if (this.text.length() > 0 && var5 < this.text.length()) {
            var2 = var2 + this.text.substring(var5);
        }

        if (this.filter.apply(var2)) {
            this.text = var2;
            this.moveCursor(var4 - this.selectionEnd + var7);
            if (this.controller != null) {
                this.controller.setValue(this.id, this.text);
            }
        }
    }

    public void eraseWords(int var1) {
        if (this.text.length() != 0) {
            if (this.selectionEnd != this.selectionStart) {
                this.write("");
            } else {
                this.eraseCharacters(this.getWordSkipPosition(var1) - this.selectionStart);
            }
        }
    }

    public void eraseCharacters(int var1) {
        if (this.text.length() != 0) {
            if (this.selectionEnd != this.selectionStart) {
                this.write("");
            } else {
                boolean var2 = var1 < 0;
                int var3 = var2 ? this.selectionStart + var1 : this.selectionStart;
                int var4 = var2 ? this.selectionStart : this.selectionStart + var1;
                String var5 = "";
                if (var3 >= 0) {
                    var5 = this.text.substring(0, var3);
                }

                if (var4 < this.text.length()) {
                    var5 = var5 + this.text.substring(var4);
                }

                this.text = var5;
                if (var2) {
                    this.moveCursor(var1);
                }

                if (this.controller != null) {
                    this.controller.setValue(this.id, this.text);
                }
            }
        }
    }

    public int getId() {
        return this.id;
    }

    public int getWordSkipPosition(int var1) {
        return this.getWordSkipPosition(var1, this.getCursor());
    }

    public int getWordSkipPosition(int var1, int var2) {
        return this.getWordSkipPosition(var1, var2, true);
    }

    public int getWordSkipPosition(int var1, int var2, boolean var3) {
        int var4 = var2;
        boolean var5 = var1 < 0;
        int var6 = Math.abs(var1);

        for (int var7 = 0; var7 < var6; var7++) {
            if (!var5) {
                int var8 = this.text.length();
                var4 = this.text.indexOf(32, var4);
                if (var4 == -1) {
                    var4 = var8;
                } else {
                    while (var3 && var4 < var8 && this.text.charAt(var4) == ' ') {
                        var4++;
                    }
                }
            } else {
                while (var3 && var4 > 0 && this.text.charAt(var4 - 1) == ' ') {
                    var4--;
                }

                while (var4 > 0 && this.text.charAt(var4 - 1) != ' ') {
                    var4--;
                }
            }
        }

        return var4;
    }

    public void moveCursor(int var1) {
        this.setCursor(this.selectionEnd + var1);
    }

    public void setCursor(int var1) {
        this.selectionStart = var1;
        int var2 = this.text.length();
        this.selectionStart = MathHelper.clamp(this.selectionStart, 0, var2);
        this.setSelectionEnd(this.selectionStart);
    }

    public void setCursorToStart() {
        this.setCursor(0);
    }

    public void setCursorToEnd() {
        this.setCursor(this.text.length());
    }

    public boolean keyPressed(char var1, int var2) {
        if (!this.focused) {
            return false;
        }

        switch (var1) {
            case '\u0001':
                this.setCursorToEnd();
                this.setSelectionEnd(0);
                return true;
            case '\u0003':
                Screen.setClipboard(this.getSelectedText());
                return true;
            case '\u0016':
                if (this.editable) {
                    this.write(Screen.getClipboard());
                }

                return true;
            case '\u0018':
                Screen.setClipboard(this.getSelectedText());
                if (this.editable) {
                    this.write("");
                }

                return true;
            default:
                switch (var2) {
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
                        if (SharedConstants.isValidChatChar(var1)) {
                            if (this.editable) {
                                this.write(Character.toString(var1));
                            }

                            return true;
                        } else {
                            return false;
                        }
                }
        }
    }

    public void mouseClicked(int var1, int var2, int var3) {
        boolean var4 = var1 >= this.x && var1 < this.x + this.width && var2 >= this.y && var2 < this.y + this.height;
        if (this.focusUnlocked) {
            this.setFocused(var4);
        }

        if (this.focused && var4 && var3 == 0) {
            int var5 = var1 - this.x;
            if (this.hasBorder) {
                var5 -= 4;
            }

            String var6 = this.textRenderer.trim(this.text.substring(this.firstCharacterIndex), this.getInnerWidth());
            this.setCursor(this.textRenderer.trim(var6, var5).length() + this.firstCharacterIndex);
        }
    }

    public void render() {
        if (this.isVisible()) {
            if (this.hasBorder()) {
                fill(this.x - 1, this.y - 1, this.x + this.width + 1, this.y + this.height + 1, -6250336);
                fill(this.x, this.y, this.x + this.width, this.y + this.height, -16777216);
            }

            int var1 = this.editable ? this.editableColor : this.uneditableColor;
            int var2 = this.selectionStart - this.firstCharacterIndex;
            int var3 = this.selectionEnd - this.firstCharacterIndex;
            String var4 = this.textRenderer.trim(this.text.substring(this.firstCharacterIndex), this.getInnerWidth());
            boolean var5 = var2 >= 0 && var2 <= var4.length();
            boolean var6 = this.focused && this.focusedTicks / 6 % 2 == 0 && var5;
            int var7 = this.hasBorder ? this.x + 4 : this.x;
            int var8 = this.hasBorder ? this.y + (this.height - 8) / 2 : this.y;
            int var9 = var7;
            if (var3 > var4.length()) {
                var3 = var4.length();
            }

            if (var4.length() > 0) {
                String var10 = var5 ? var4.substring(0, var2) : var4;
                var9 = this.textRenderer.drawWithShadow(var10, var9, var8, var1);
            }

            boolean var14 = this.selectionStart < this.text.length() || this.text.length() >= this.getMaxLength();
            int var11 = var9;
            if (!var5) {
                var11 = var2 > 0 ? var7 + this.width : var7;
            } else if (var14) {
                var11--;
                var9--;
            }

            if (var4.length() > 0 && var5 && var2 < var4.length()) {
                var9 = this.textRenderer.drawWithShadow(var4.substring(var2), var9, var8, var1);
            }

            if (var6) {
                if (var14) {
                    GuiElement.fill(var11, var8 - 1, var11 + 1, var8 + 1 + this.textRenderer.fontHeight, -3092272);
                } else {
                    this.textRenderer.drawWithShadow("_", var11, var8, var1);
                }
            }

            if (var3 != var2) {
                int var12 = var7 + this.textRenderer.getWidth(var4.substring(0, var3));
                this.renderSelection(var11, var8 - 1, var12 - 1, var8 + 1 + this.textRenderer.fontHeight);
            }
        }
    }

    private void renderSelection(int var1, int var2, int var3, int var4) {
        if (var1 < var3) {
            int var5 = var1;
            var1 = var3;
            var3 = var5;
        }

        if (var2 < var4) {
            int var7 = var2;
            var2 = var4;
            var4 = var7;
        }

        if (var3 > this.x + this.width) {
            var3 = this.x + this.width;
        }

        if (var1 > this.x + this.width) {
            var1 = this.x + this.width;
        }

        Tesselator var8 = Tesselator.getInstance();
        BufferBuilder var6 = var8.getBuffer();
        GlStateManager.color4f(0.0F, 0.0F, 255.0F, 255.0F);
        GlStateManager.disableTexture();
        GlStateManager.enableColorLogicOp();
        GlStateManager.logicOp(5387);
        var6.begin();
        var6.vertex(var1, var4, 0.0);
        var6.vertex(var3, var4, 0.0);
        var6.vertex(var3, var2, 0.0);
        var6.vertex(var1, var2, 0.0);
        var8.end();
        GlStateManager.disableColorLogicOp();
        GlStateManager.enableTexture();
    }

    public void setMaxLength(int var1) {
        this.maxLength = var1;
        if (this.text.length() > var1) {
            this.text = this.text.substring(0, var1);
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

    public void setHasBorder(boolean var1) {
        this.hasBorder = var1;
    }

    public void setEditableColor(int var1) {
        this.editableColor = var1;
    }

    public void setUneditableColor(int var1) {
        this.uneditableColor = var1;
    }

    public void setFocused(boolean var1) {
        if (var1 && !this.focused) {
            this.focusedTicks = 0;
        }

        this.focused = var1;
    }

    public boolean isFocused() {
        return this.focused;
    }

    public void setEditable(boolean var1) {
        this.editable = var1;
    }

    public int getSelectionEnd() {
        return this.selectionEnd;
    }

    public int getInnerWidth() {
        return this.hasBorder() ? this.width - 8 : this.width;
    }

    public void setSelectionEnd(int var1) {
        int var2 = this.text.length();
        if (var1 > var2) {
            var1 = var2;
        }

        if (var1 < 0) {
            var1 = 0;
        }

        this.selectionEnd = var1;
        if (this.textRenderer != null) {
            if (this.firstCharacterIndex > var2) {
                this.firstCharacterIndex = var2;
            }

            int var3 = this.getInnerWidth();
            String var4 = this.textRenderer.trim(this.text.substring(this.firstCharacterIndex), var3);
            int var5 = var4.length() + this.firstCharacterIndex;
            if (var1 == this.firstCharacterIndex) {
                this.firstCharacterIndex = this.firstCharacterIndex - this.textRenderer.trim(this.text, var3, true).length();
            }

            if (var1 > var5) {
                this.firstCharacterIndex += var1 - var5;
            } else if (var1 <= this.firstCharacterIndex) {
                this.firstCharacterIndex = this.firstCharacterIndex - (this.firstCharacterIndex - var1);
            }

            this.firstCharacterIndex = MathHelper.clamp(this.firstCharacterIndex, 0, var2);
        }
    }

    public void setFocusUnlocked(boolean var1) {
        this.focusUnlocked = var1;
    }

    public boolean isVisible() {
        return this.visible;
    }

    public void setVisible(boolean var1) {
        this.visible = var1;
    }
}

