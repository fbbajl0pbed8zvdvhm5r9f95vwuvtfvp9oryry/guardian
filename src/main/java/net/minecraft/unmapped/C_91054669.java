package net.minecraft.unmapped;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.text.Formatting;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_91054669 {
    private final Minecraft f_84355399;
    private final TextRenderer f_74934711;
    private final Supplier<String> f_68928212;
    private final Consumer<String> f_21451405;
    private final int f_82842368;
    private int f_50815270;
    private int f_45002105;

    public C_91054669(Minecraft minecraft, Supplier<String> supplier, Consumer<String> consumer, int i) {
        this.f_84355399 = minecraft;
        this.f_74934711 = minecraft.textRenderer;
        this.f_68928212 = supplier;
        this.f_21451405 = consumer;
        this.f_82842368 = i;
        this.m_06925207();
    }

    public boolean m_93094211(char c) {
        if (SharedConstants.isValidChatChar(c)) {
            this.m_09972633(Character.toString(c));
        }

        return true;
    }

    private void m_09972633(String string) {
        if (this.f_45002105 != this.f_50815270) {
            this.m_78603072();
        }

        String string2 = this.f_68928212.get();
        this.f_50815270 = MathHelper.clamp(this.f_50815270, 0, string2.length());
        String string3 = new StringBuilder(string2).insert(this.f_50815270, string).toString();
        if (this.f_74934711.getWidth(string3) <= this.f_82842368) {
            this.f_21451405.accept(string3);
            this.f_45002105 = this.f_50815270 = Math.min(string3.length(), this.f_50815270 + string.length());
        }
    }

    public boolean m_12727781(int i) {
        String string = this.f_68928212.get();
        if (Screen.isSelectAll(i)) {
            this.f_45002105 = 0;
            this.f_50815270 = string.length();
            return true;
        }

        if (Screen.isCopy(i)) {
            this.f_84355399.keyboardHandler.setClipboard(this.m_23336690());
            return true;
        }

        if (Screen.isPaste(i)) {
            this.m_09972633(SharedConstants.stripInvalidChars(Formatting.strip(this.f_84355399.keyboardHandler.getClipboard().replaceAll("\\r", ""))));
            this.f_45002105 = this.f_50815270;
            return true;
        }

        if (Screen.isCut(i)) {
            this.f_84355399.keyboardHandler.setClipboard(this.m_23336690());
            this.m_78603072();
            return true;
        }

        if (i == 259) {
            if (!string.isEmpty()) {
                if (this.f_45002105 != this.f_50815270) {
                    this.m_78603072();
                } else if (this.f_50815270 > 0) {
                    string = new StringBuilder(string).deleteCharAt(Math.max(0, this.f_50815270 - 1)).toString();
                    this.f_45002105 = this.f_50815270 = Math.max(0, this.f_50815270 - 1);
                    this.f_21451405.accept(string);
                }
            }

            return true;
        } else if (i == 261) {
            if (!string.isEmpty()) {
                if (this.f_45002105 != this.f_50815270) {
                    this.m_78603072();
                } else if (this.f_50815270 < string.length()) {
                    string = new StringBuilder(string).deleteCharAt(Math.max(0, this.f_50815270)).toString();
                    this.f_21451405.accept(string);
                }
            }

            return true;
        } else if (i == 263) {
            int j = this.f_74934711.isBidirectional() ? 1 : -1;
            if (Screen.isControlDown()) {
                this.f_50815270 = this.f_74934711.m_54558083(string, j, this.f_50815270, true);
            } else {
                this.f_50815270 = Math.max(0, Math.min(string.length(), this.f_50815270 + j));
            }

            if (!Screen.isShiftDown()) {
                this.f_45002105 = this.f_50815270;
            }

            return true;
        } else if (i == 262) {
            int k = this.f_74934711.isBidirectional() ? -1 : 1;
            if (Screen.isControlDown()) {
                this.f_50815270 = this.f_74934711.m_54558083(string, k, this.f_50815270, true);
            } else {
                this.f_50815270 = Math.max(0, Math.min(string.length(), this.f_50815270 + k));
            }

            if (!Screen.isShiftDown()) {
                this.f_45002105 = this.f_50815270;
            }

            return true;
        } else if (i == 268) {
            this.f_50815270 = 0;
            if (!Screen.isShiftDown()) {
                this.f_45002105 = this.f_50815270;
            }

            return true;
        } else if (i == 269) {
            this.f_50815270 = this.f_68928212.get().length();
            if (!Screen.isShiftDown()) {
                this.f_45002105 = this.f_50815270;
            }

            return true;
        } else {
            return false;
        }
    }

    private String m_23336690() {
        String string = this.f_68928212.get();
        int i = Math.min(this.f_50815270, this.f_45002105);
        int j = Math.max(this.f_50815270, this.f_45002105);
        return string.substring(i, j);
    }

    private void m_78603072() {
        if (this.f_45002105 != this.f_50815270) {
            String string = this.f_68928212.get();
            int i = Math.min(this.f_50815270, this.f_45002105);
            int j = Math.max(this.f_50815270, this.f_45002105);
            String string2 = string.substring(0, i) + string.substring(j);
            this.f_50815270 = i;
            this.f_45002105 = this.f_50815270;
            this.f_21451405.accept(string2);
        }
    }

    public void m_06925207() {
        this.f_45002105 = this.f_50815270 = this.f_68928212.get().length();
    }

    public int m_55709172() {
        return this.f_50815270;
    }

    public int m_28015880() {
        return this.f_45002105;
    }
}

