package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.Tessellator;
import net.minecraft.util.SharedConstants;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class RealmsEditBox {
    public static final int BACKWARDS = -1;
    public static final int FORWARDS = 1;
    private static final int CURSOR_INSERT_WIDTH = 1;
    private static final int CURSOR_INSERT_COLOR = -3092272;
    private static final String CURSOR_APPEND_CHARACTER = "_";
    private final TextRenderer font;
    private final int field_8911;
    private final int field_8912;
    private final int width;
    private final int height;
    private String value = "";
    private int maxLength = 32;
    private int frame;
    private boolean bordered = true;
    private boolean canLoseFocus = true;
    private boolean inFocus;
    private boolean isEditable = true;
    private int displayPos;
    private int cursorPos;
    private int highlightPos;
    private int textColor = 14737632;
    private int textColorUneditable = 7368816;
    private boolean visible = true;

    public RealmsEditBox(int var1, int var2, int var3, int var4) {
        this(MinecraftClient.getInstance().textRenderer, var1, var2, var3, var4);
    }

    public RealmsEditBox(TextRenderer var1, int var2, int var3, int var4, int var5) {
        this.font = var1;
        this.field_8911 = var2;
        this.field_8912 = var3;
        this.width = var4;
        this.height = var5;
    }

    public void tick() {
        this.frame++;
    }

    public void setValue(String var1) {
        if (var1.length() > this.maxLength) {
            this.value = var1.substring(0, this.maxLength);
        } else {
            this.value = var1;
        }

        this.moveCursorToEnd();
    }

    public String getValue() {
        return this.value;
    }

    public String getHighlighted() {
        int var1 = this.cursorPos < this.highlightPos ? this.cursorPos : this.highlightPos;
        int var2 = this.cursorPos < this.highlightPos ? this.highlightPos : this.cursorPos;
        return this.value.substring(var1, var2);
    }

    public void insertText(String var1) {
        String var2 = "";
        String var3 = SharedConstants.stripInvalidChars(var1);
        int var4 = this.cursorPos < this.highlightPos ? this.cursorPos : this.highlightPos;
        int var5 = this.cursorPos < this.highlightPos ? this.highlightPos : this.cursorPos;
        int var6 = this.maxLength - this.value.length() - (var4 - this.highlightPos);
        int var7 = 0;
        if (this.value.length() > 0) {
            var2 = var2 + this.value.substring(0, var4);
        }

        if (var6 < var3.length()) {
            var2 = var2 + var3.substring(0, var6);
            var7 = var6;
        } else {
            var2 = var2 + var3;
            var7 = var3.length();
        }

        if (this.value.length() > 0 && var5 < this.value.length()) {
            var2 = var2 + this.value.substring(var5);
        }

        this.value = var2;
        this.moveCursor(var4 - this.highlightPos + var7);
    }

    public void deleteWords(int var1) {
        if (this.value.length() != 0) {
            if (this.highlightPos != this.cursorPos) {
                this.insertText("");
            } else {
                this.deleteChars(this.getWordPosition(var1) - this.cursorPos);
            }
        }
    }

    public void deleteChars(int var1) {
        if (this.value.length() != 0) {
            if (this.highlightPos != this.cursorPos) {
                this.insertText("");
            } else {
                boolean var2 = var1 < 0;
                int var3 = var2 ? this.cursorPos + var1 : this.cursorPos;
                int var4 = var2 ? this.cursorPos : this.cursorPos + var1;
                String var5 = "";
                if (var3 >= 0) {
                    var5 = this.value.substring(0, var3);
                }

                if (var4 < this.value.length()) {
                    var5 = var5 + this.value.substring(var4);
                }

                this.value = var5;
                if (var2) {
                    this.moveCursor(var1);
                }
            }
        }
    }

    public int getWordPosition(int var1) {
        return this.getWordPosition(var1, this.getCursorPosition());
    }

    public int getWordPosition(int var1, int var2) {
        return this.getWordPosition(var1, this.getCursorPosition(), true);
    }

    public int getWordPosition(int var1, int var2, boolean var3) {
        int var4 = var2;
        boolean var5 = var1 < 0;
        int var6 = Math.abs(var1);

        for (int var7 = 0; var7 < var6; var7++) {
            if (!var5) {
                int var8 = this.value.length();
                var4 = this.value.indexOf(32, var4);
                if (var4 == -1) {
                    var4 = var8;
                } else {
                    while (var3 && var4 < var8 && this.value.charAt(var4) == ' ') {
                        var4++;
                    }
                }
            } else {
                while (var3 && var4 > 0 && this.value.charAt(var4 - 1) == ' ') {
                    var4--;
                }

                while (var4 > 0 && this.value.charAt(var4 - 1) != ' ') {
                    var4--;
                }
            }
        }

        return var4;
    }

    public void moveCursor(int var1) {
        this.moveCursorTo(this.highlightPos + var1);
    }

    public void moveCursorTo(int var1) {
        this.cursorPos = var1;
        int var2 = this.value.length();
        if (this.cursorPos < 0) {
            this.cursorPos = 0;
        }

        if (this.cursorPos > var2) {
            this.cursorPos = var2;
        }

        this.setHighlightPos(this.cursorPos);
    }

    public void moveCursorToStart() {
        this.moveCursorTo(0);
    }

    public void moveCursorToEnd() {
        this.moveCursorTo(this.value.length());
    }

    public boolean keyPressed(char var1, int var2) {
        if (!this.inFocus) {
            return false;
        }

        switch (var1) {
            case '\u0001':
                this.moveCursorToEnd();
                this.setHighlightPos(0);
                return true;
            case '\u0003':
                Screen.setClipboard(this.getHighlighted());
                return true;
            case '\u0016':
                if (this.isEditable) {
                    this.insertText(Screen.getClipboard());
                }

                return true;
            case '\u0018':
                Screen.setClipboard(this.getHighlighted());
                if (this.isEditable) {
                    this.insertText("");
                }

                return true;
            default:
                switch (var2) {
                    case 14:
                        if (Screen.hasControlDown()) {
                            if (this.isEditable) {
                                this.deleteWords(-1);
                            }
                        } else if (this.isEditable) {
                            this.deleteChars(-1);
                        }

                        return true;
                    case 199:
                        if (Screen.hasShiftDown()) {
                            this.setHighlightPos(0);
                        } else {
                            this.moveCursorToStart();
                        }

                        return true;
                    case 203:
                        if (Screen.hasShiftDown()) {
                            if (Screen.hasControlDown()) {
                                this.setHighlightPos(this.getWordPosition(-1, this.getHighlightPos()));
                            } else {
                                this.setHighlightPos(this.getHighlightPos() - 1);
                            }
                        } else if (Screen.hasControlDown()) {
                            this.moveCursorTo(this.getWordPosition(-1));
                        } else {
                            this.moveCursor(-1);
                        }

                        return true;
                    case 205:
                        if (Screen.hasShiftDown()) {
                            if (Screen.hasControlDown()) {
                                this.setHighlightPos(this.getWordPosition(1, this.getHighlightPos()));
                            } else {
                                this.setHighlightPos(this.getHighlightPos() + 1);
                            }
                        } else if (Screen.hasControlDown()) {
                            this.moveCursorTo(this.getWordPosition(1));
                        } else {
                            this.moveCursor(1);
                        }

                        return true;
                    case 207:
                        if (Screen.hasShiftDown()) {
                            this.setHighlightPos(this.value.length());
                        } else {
                            this.moveCursorToEnd();
                        }

                        return true;
                    case 211:
                        if (Screen.hasControlDown()) {
                            if (this.isEditable) {
                                this.deleteWords(1);
                            }
                        } else if (this.isEditable) {
                            this.deleteChars(1);
                        }

                        return true;
                    default:
                        if (SharedConstants.isValidChar(var1)) {
                            if (this.isEditable) {
                                this.insertText(Character.toString(var1));
                            }

                            return true;
                        } else {
                            return false;
                        }
                }
        }
    }

    public void mouseClicked(int var1, int var2, int var3) {
        boolean var4 = var1 >= this.field_8911 && var1 < this.field_8911 + this.width && var2 >= this.field_8912 && var2 < this.field_8912 + this.height;
        if (this.canLoseFocus) {
            this.setFocus(var4);
        }

        if (this.inFocus && var3 == 0) {
            int var5 = var1 - this.field_8911;
            if (this.bordered) {
                var5 -= 4;
            }

            String var6 = this.font.trimToWidth(this.value.substring(this.displayPos), this.getInnerWidth());
            this.moveCursorTo(this.font.trimToWidth(var6, var5).length() + this.displayPos);
        }
    }

    public void render() {
        if (this.isVisible()) {
            if (this.isBordered()) {
                DrawableHelper.fill(this.field_8911 - 1, this.field_8912 - 1, this.field_8911 + this.width + 1, this.field_8912 + this.height + 1, -6250336);
                DrawableHelper.fill(this.field_8911, this.field_8912, this.field_8911 + this.width, this.field_8912 + this.height, -16777216);
            }

            int var1 = this.isEditable ? this.textColor : this.textColorUneditable;
            int var2 = this.cursorPos - this.displayPos;
            int var3 = this.highlightPos - this.displayPos;
            String var4 = this.font.trimToWidth(this.value.substring(this.displayPos), this.getInnerWidth());
            boolean var5 = var2 >= 0 && var2 <= var4.length();
            boolean var6 = this.inFocus && this.frame / 6 % 2 == 0 && var5;
            int var7 = this.bordered ? this.field_8911 + 4 : this.field_8911;
            int var8 = this.bordered ? this.field_8912 + (this.height - 8) / 2 : this.field_8912;
            int var9 = var7;
            if (var3 > var4.length()) {
                var3 = var4.length();
            }

            if (var4.length() > 0) {
                String var10 = var5 ? var4.substring(0, var2) : var4;
                var9 = this.font.method_956(var10, var9, var8, var1);
            }

            boolean var14 = this.cursorPos < this.value.length() || this.value.length() >= this.getMaxLength();
            int var11 = var9;
            if (!var5) {
                var11 = var2 > 0 ? var7 + this.width : var7;
            } else if (var14) {
                var11--;
                var9--;
            }

            if (var4.length() > 0 && var5 && var2 < var4.length()) {
                var9 = this.font.method_956(var4.substring(var2), var9, var8, var1);
            }

            if (var6) {
                if (var14) {
                    DrawableHelper.fill(var11, var8 - 1, var11 + 1, var8 + 1 + this.font.fontHeight, -3092272);
                } else {
                    this.font.method_956("_", var11, var8, var1);
                }
            }

            if (var3 != var2) {
                int var12 = var7 + this.font.getStringWidth(var4.substring(0, var3));
                this.renderHighlight(var11, var8 - 1, var12 - 1, var8 + 1 + this.font.fontHeight);
            }
        }
    }

    private void renderHighlight(int var1, int var2, int var3, int var4) {
        if (var1 < var3) {
            int var5 = var1;
            var1 = var3;
            var3 = var5;
        }

        if (var2 < var4) {
            int var6 = var2;
            var2 = var4;
            var4 = var6;
        }

        if (var3 > this.field_8911 + this.width) {
            var3 = this.field_8911 + this.width;
        }

        if (var1 > this.field_8911 + this.width) {
            var1 = this.field_8911 + this.width;
        }

        Tessellator var7 = Tessellator.INSTANCE;
        GL11.glColor4f(0.0F, 0.0F, 255.0F, 255.0F);
        GL11.glDisable(3553);
        GL11.glEnable(3058);
        GL11.glLogicOp(5387);
        var7.begin();
        var7.vertex(var1, var4, 0.0);
        var7.vertex(var3, var4, 0.0);
        var7.vertex(var3, var2, 0.0);
        var7.vertex(var1, var2, 0.0);
        var7.end();
        GL11.glDisable(3058);
        GL11.glEnable(3553);
    }

    public void setMaxLength(int var1) {
        this.maxLength = var1;
        if (this.value.length() > var1) {
            this.value = this.value.substring(0, var1);
        }
    }

    public int getMaxLength() {
        return this.maxLength;
    }

    public int getCursorPosition() {
        return this.cursorPos;
    }

    public boolean isBordered() {
        return this.bordered;
    }

    public void setBordered(boolean var1) {
        this.bordered = var1;
    }

    public int getTextColor() {
        return this.textColor;
    }

    public void setTextColor(int var1) {
        this.textColor = var1;
    }

    public int getTextColorUneditable() {
        return this.textColorUneditable;
    }

    public void setTextColorUneditable(int var1) {
        this.textColorUneditable = var1;
    }

    public void setFocus(boolean var1) {
        if (var1 && !this.inFocus) {
            this.frame = 0;
        }

        this.inFocus = var1;
    }

    public boolean isFocused() {
        return this.inFocus;
    }

    public boolean isIsEditable() {
        return this.isEditable;
    }

    public void setIsEditable(boolean var1) {
        this.isEditable = var1;
    }

    public int getHighlightPos() {
        return this.highlightPos;
    }

    public int getInnerWidth() {
        return this.isBordered() ? this.width - 8 : this.width;
    }

    public void setHighlightPos(int var1) {
        int var2 = this.value.length();
        if (var1 > var2) {
            var1 = var2;
        }

        if (var1 < 0) {
            var1 = 0;
        }

        this.highlightPos = var1;
        if (this.font != null) {
            if (this.displayPos > var2) {
                this.displayPos = var2;
            }

            int var3 = this.getInnerWidth();
            String var4 = this.font.trimToWidth(this.value.substring(this.displayPos), var3);
            int var5 = var4.length() + this.displayPos;
            if (var1 == this.displayPos) {
                this.displayPos = this.displayPos - this.font.trimToWidth(this.value, var3, true).length();
            }

            if (var1 > var5) {
                this.displayPos += var1 - var5;
            } else if (var1 <= this.displayPos) {
                this.displayPos = this.displayPos - (this.displayPos - var1);
            }

            if (this.displayPos < 0) {
                this.displayPos = 0;
            }

            if (this.displayPos > var2) {
                this.displayPos = var2;
            }
        }
    }

    public boolean isCanLoseFocus() {
        return this.canLoseFocus;
    }

    public void setCanLoseFocus(boolean var1) {
        this.canLoseFocus = var1;
    }

    public boolean isVisible() {
        return this.visible;
    }

    public void setVisible(boolean var1) {
        this.visible = var1;
    }
}

