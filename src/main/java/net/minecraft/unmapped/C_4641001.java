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
public class C_4641001 {
    private final Minecraft f_8818333;
    private final TextRenderer f_6944201;
    private final Supplier<String> f_4563578;
    private final Consumer<String> f_5544093;
    private final int f_5892617;
    private int f_3575006;
    private int f_5575907;

    public C_4641001(Minecraft minecraft, Supplier<String> supplier, Consumer<String> consumer, int i) {
        this.f_8818333 = minecraft;
        this.f_6944201 = minecraft.textRenderer;
        this.f_4563578 = supplier;
        this.f_5544093 = consumer;
        this.f_5892617 = i;
        this.m_8691106();
    }

    public boolean m_0733593(char c) {
        if (SharedConstants.isValidChatChar(c)) {
            this.m_8075379(Character.toString(c));
        }

        return true;
    }

    private void m_8075379(String string) {
        if (this.f_5575907 != this.f_3575006) {
            this.m_5045616();
        }

        String string2 = this.f_4563578.get();
        this.f_3575006 = MathHelper.clamp(this.f_3575006, 0, string2.length());
        String string3 = new StringBuilder(string2).insert(this.f_3575006, string).toString();
        if (this.f_6944201.getWidth(string3) <= this.f_5892617) {
            this.f_5544093.accept(string3);
            this.f_5575907 = this.f_3575006 = Math.min(string3.length(), this.f_3575006 + string.length());
        }
    }

    public boolean m_4408824(int i) {
        String string = this.f_4563578.get();
        if (Screen.isSelectAll(i)) {
            this.f_5575907 = 0;
            this.f_3575006 = string.length();
            return true;
        }

        if (Screen.isCopy(i)) {
            this.f_8818333.keyboardHandler.setClipboard(this.m_4885568());
            return true;
        }

        if (Screen.isPaste(i)) {
            this.m_8075379(SharedConstants.stripInvalidChars(Formatting.strip(this.f_8818333.keyboardHandler.getClipboard().replaceAll("\\r", ""))));
            this.f_5575907 = this.f_3575006;
            return true;
        }

        if (Screen.isCut(i)) {
            this.f_8818333.keyboardHandler.setClipboard(this.m_4885568());
            this.m_5045616();
            return true;
        }

        if (i == 259) {
            if (!string.isEmpty()) {
                if (this.f_5575907 != this.f_3575006) {
                    this.m_5045616();
                } else if (this.f_3575006 > 0) {
                    string = new StringBuilder(string).deleteCharAt(Math.max(0, this.f_3575006 - 1)).toString();
                    this.f_5575907 = this.f_3575006 = Math.max(0, this.f_3575006 - 1);
                    this.f_5544093.accept(string);
                }
            }

            return true;
        } else if (i == 261) {
            if (!string.isEmpty()) {
                if (this.f_5575907 != this.f_3575006) {
                    this.m_5045616();
                } else if (this.f_3575006 < string.length()) {
                    string = new StringBuilder(string).deleteCharAt(Math.max(0, this.f_3575006)).toString();
                    this.f_5544093.accept(string);
                }
            }

            return true;
        } else if (i == 263) {
            int j = this.f_6944201.isBidirectional() ? 1 : -1;
            if (Screen.hasControlDown()) {
                this.f_3575006 = this.f_6944201.m_8461406(string, j, this.f_3575006, true);
            } else {
                this.f_3575006 = Math.max(0, Math.min(string.length(), this.f_3575006 + j));
            }

            if (!Screen.hasShiftDown()) {
                this.f_5575907 = this.f_3575006;
            }

            return true;
        } else if (i == 262) {
            int k = this.f_6944201.isBidirectional() ? -1 : 1;
            if (Screen.hasControlDown()) {
                this.f_3575006 = this.f_6944201.m_8461406(string, k, this.f_3575006, true);
            } else {
                this.f_3575006 = Math.max(0, Math.min(string.length(), this.f_3575006 + k));
            }

            if (!Screen.hasShiftDown()) {
                this.f_5575907 = this.f_3575006;
            }

            return true;
        } else if (i == 268) {
            this.f_3575006 = 0;
            if (!Screen.hasShiftDown()) {
                this.f_5575907 = this.f_3575006;
            }

            return true;
        } else if (i == 269) {
            this.f_3575006 = this.f_4563578.get().length();
            if (!Screen.hasShiftDown()) {
                this.f_5575907 = this.f_3575006;
            }

            return true;
        } else {
            return false;
        }
    }

    private String m_4885568() {
        String string = this.f_4563578.get();
        int i = Math.min(this.f_3575006, this.f_5575907);
        int j = Math.max(this.f_3575006, this.f_5575907);
        return string.substring(i, j);
    }

    private void m_5045616() {
        if (this.f_5575907 != this.f_3575006) {
            String string = this.f_4563578.get();
            int i = Math.min(this.f_3575006, this.f_5575907);
            int j = Math.max(this.f_3575006, this.f_5575907);
            String string2 = string.substring(0, i) + string.substring(j);
            this.f_3575006 = i;
            this.f_5575907 = this.f_3575006;
            this.f_5544093.accept(string2);
        }
    }

    public void m_8691106() {
        this.f_5575907 = this.f_3575006 = this.f_4563578.get().length();
    }

    public int m_6534675() {
        return this.f_3575006;
    }

    public int m_2524530() {
        return this.f_5575907;
    }
}

