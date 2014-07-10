package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.vertex.Tesselator;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class RealmsEditBox {
    public static final int f_48056401 = -1;
    public static final int f_95927108 = 1;
    private static final int f_61086338 = 1;
    private static final int f_20573945 = -3092272;
    private static final String f_74669073 = "_";
    private final TextRenderer f_65854139;
    private final int f_32637036;
    private final int f_32790090;
    private final int f_79373551;
    private final int f_46391305;
    private String f_17618642 = "";
    private int f_62435500 = 32;
    private int f_65510292;
    private boolean f_15072280 = true;
    private boolean f_28401294 = true;
    private boolean f_77875799;
    private boolean f_80003981 = true;
    private int f_78335241;
    private int f_86356568;
    private int f_45213071;
    private int f_30402150 = 14737632;
    private int f_53024709 = 7368816;
    private boolean f_60315687 = true;

    public RealmsEditBox(int var1, int var2, int var3, int var4) {
        this(Minecraft.getInstance().textRenderer, var1, var2, var3, var4);
    }

    public RealmsEditBox(TextRenderer var1, int var2, int var3, int var4, int var5) {
        this.f_65854139 = var1;
        this.f_32637036 = var2;
        this.f_32790090 = var3;
        this.f_79373551 = var4;
        this.f_46391305 = var5;
    }

    public void tick() {
        this.f_65510292++;
    }

    public void setText(String var1) {
        if (var1.length() > this.f_62435500) {
            this.f_17618642 = var1.substring(0, this.f_62435500);
        } else {
            this.f_17618642 = var1;
        }

        this.m_00041180();
    }

    public String getText() {
        return this.f_17618642;
    }

    public String m_93772934() {
        int var1 = this.f_86356568 < this.f_45213071 ? this.f_86356568 : this.f_45213071;
        int var2 = this.f_86356568 < this.f_45213071 ? this.f_45213071 : this.f_86356568;
        return this.f_17618642.substring(var1, var2);
    }

    public void m_73618394(String var1) {
        String var2 = "";
        String var3 = SharedConstants.stripInvalidChars(var1);
        int var4 = this.f_86356568 < this.f_45213071 ? this.f_86356568 : this.f_45213071;
        int var5 = this.f_86356568 < this.f_45213071 ? this.f_45213071 : this.f_86356568;
        int var6 = this.f_62435500 - this.f_17618642.length() - (var4 - this.f_45213071);
        int var7 = 0;
        if (this.f_17618642.length() > 0) {
            var2 = var2 + this.f_17618642.substring(0, var4);
        }

        if (var6 < var3.length()) {
            var2 = var2 + var3.substring(0, var6);
            var7 = var6;
        } else {
            var2 = var2 + var3;
            var7 = var3.length();
        }

        if (this.f_17618642.length() > 0 && var5 < this.f_17618642.length()) {
            var2 = var2 + this.f_17618642.substring(var5);
        }

        this.f_17618642 = var2;
        this.m_05630357(var4 - this.f_45213071 + var7);
    }

    public void m_46390371(int var1) {
        if (this.f_17618642.length() != 0) {
            if (this.f_45213071 != this.f_86356568) {
                this.m_73618394("");
            } else {
                this.m_66846231(this.m_56555615(var1) - this.f_86356568);
            }
        }
    }

    public void m_66846231(int var1) {
        if (this.f_17618642.length() != 0) {
            if (this.f_45213071 != this.f_86356568) {
                this.m_73618394("");
            } else {
                boolean var2 = var1 < 0;
                int var3 = var2 ? this.f_86356568 + var1 : this.f_86356568;
                int var4 = var2 ? this.f_86356568 : this.f_86356568 + var1;
                String var5 = "";
                if (var3 >= 0) {
                    var5 = this.f_17618642.substring(0, var3);
                }

                if (var4 < this.f_17618642.length()) {
                    var5 = var5 + this.f_17618642.substring(var4);
                }

                this.f_17618642 = var5;
                if (var2) {
                    this.m_05630357(var1);
                }
            }
        }
    }

    public int m_56555615(int var1) {
        return this.m_72047551(var1, this.m_81853170());
    }

    public int m_72047551(int var1, int var2) {
        return this.m_61652431(var1, this.m_81853170(), true);
    }

    public int m_61652431(int var1, int var2, boolean var3) {
        int var4 = var2;
        boolean var5 = var1 < 0;
        int var6 = Math.abs(var1);

        for (int var7 = 0; var7 < var6; var7++) {
            if (!var5) {
                int var8 = this.f_17618642.length();
                var4 = this.f_17618642.indexOf(32, var4);
                if (var4 == -1) {
                    var4 = var8;
                } else {
                    while (var3 && var4 < var8 && this.f_17618642.charAt(var4) == ' ') {
                        var4++;
                    }
                }
            } else {
                while (var3 && var4 > 0 && this.f_17618642.charAt(var4 - 1) == ' ') {
                    var4--;
                }

                while (var4 > 0 && this.f_17618642.charAt(var4 - 1) != ' ') {
                    var4--;
                }
            }
        }

        return var4;
    }

    public void m_05630357(int var1) {
        this.m_59141019(this.f_45213071 + var1);
    }

    public void m_59141019(int var1) {
        this.f_86356568 = var1;
        int var2 = this.f_17618642.length();
        if (this.f_86356568 < 0) {
            this.f_86356568 = 0;
        }

        if (this.f_86356568 > var2) {
            this.f_86356568 = var2;
        }

        this.m_45099209(this.f_86356568);
    }

    public void m_89941123() {
        this.m_59141019(0);
    }

    public void m_00041180() {
        this.m_59141019(this.f_17618642.length());
    }

    public boolean keyPressed(char var1, int var2) {
        if (!this.f_77875799) {
            return false;
        }

        switch (var1) {
            case '\u0001':
                this.m_00041180();
                this.m_45099209(0);
                return true;
            case '\u0003':
                Screen.setClipboard(this.m_93772934());
                return true;
            case '\u0016':
                if (this.f_80003981) {
                    this.m_73618394(Screen.getClipboard());
                }

                return true;
            case '\u0018':
                Screen.setClipboard(this.m_93772934());
                if (this.f_80003981) {
                    this.m_73618394("");
                }

                return true;
            default:
                switch (var2) {
                    case 14:
                        if (Screen.isControlDown()) {
                            if (this.f_80003981) {
                                this.m_46390371(-1);
                            }
                        } else if (this.f_80003981) {
                            this.m_66846231(-1);
                        }

                        return true;
                    case 199:
                        if (Screen.isShiftDown()) {
                            this.m_45099209(0);
                        } else {
                            this.m_89941123();
                        }

                        return true;
                    case 203:
                        if (Screen.isShiftDown()) {
                            if (Screen.isControlDown()) {
                                this.m_45099209(this.m_72047551(-1, this.m_23915270()));
                            } else {
                                this.m_45099209(this.m_23915270() - 1);
                            }
                        } else if (Screen.isControlDown()) {
                            this.m_59141019(this.m_56555615(-1));
                        } else {
                            this.m_05630357(-1);
                        }

                        return true;
                    case 205:
                        if (Screen.isShiftDown()) {
                            if (Screen.isControlDown()) {
                                this.m_45099209(this.m_72047551(1, this.m_23915270()));
                            } else {
                                this.m_45099209(this.m_23915270() + 1);
                            }
                        } else if (Screen.isControlDown()) {
                            this.m_59141019(this.m_56555615(1));
                        } else {
                            this.m_05630357(1);
                        }

                        return true;
                    case 207:
                        if (Screen.isShiftDown()) {
                            this.m_45099209(this.f_17618642.length());
                        } else {
                            this.m_00041180();
                        }

                        return true;
                    case 211:
                        if (Screen.isControlDown()) {
                            if (this.f_80003981) {
                                this.m_46390371(1);
                            }
                        } else if (this.f_80003981) {
                            this.m_66846231(1);
                        }

                        return true;
                    default:
                        if (SharedConstants.isValidChatChar(var1)) {
                            if (this.f_80003981) {
                                this.m_73618394(Character.toString(var1));
                            }

                            return true;
                        } else {
                            return false;
                        }
                }
        }
    }

    public void mouseClicked(int var1, int var2, int var3) {
        boolean var4 = var1 >= this.f_32637036
            && var1 < this.f_32637036 + this.f_79373551
            && var2 >= this.f_32790090
            && var2 < this.f_32790090 + this.f_46391305;
        if (this.f_28401294) {
            this.setFocused(var4);
        }

        if (this.f_77875799 && var3 == 0) {
            int var5 = var1 - this.f_32637036;
            if (this.f_15072280) {
                var5 -= 4;
            }

            String var6 = this.f_65854139.trim(this.f_17618642.substring(this.f_78335241), this.m_15272680());
            this.m_59141019(this.f_65854139.trim(var6, var5).length() + this.f_78335241);
        }
    }

    public void render() {
        if (this.m_73726136()) {
            if (this.m_19745011()) {
                GuiElement.fill(
                    this.f_32637036 - 1, this.f_32790090 - 1, this.f_32637036 + this.f_79373551 + 1, this.f_32790090 + this.f_46391305 + 1, -6250336
                );
                GuiElement.fill(this.f_32637036, this.f_32790090, this.f_32637036 + this.f_79373551, this.f_32790090 + this.f_46391305, -16777216);
            }

            int var1 = this.f_80003981 ? this.f_30402150 : this.f_53024709;
            int var2 = this.f_86356568 - this.f_78335241;
            int var3 = this.f_45213071 - this.f_78335241;
            String var4 = this.f_65854139.trim(this.f_17618642.substring(this.f_78335241), this.m_15272680());
            boolean var5 = var2 >= 0 && var2 <= var4.length();
            boolean var6 = this.f_77875799 && this.f_65510292 / 6 % 2 == 0 && var5;
            int var7 = this.f_15072280 ? this.f_32637036 + 4 : this.f_32637036;
            int var8 = this.f_15072280 ? this.f_32790090 + (this.f_46391305 - 8) / 2 : this.f_32790090;
            int var9 = var7;
            if (var3 > var4.length()) {
                var3 = var4.length();
            }

            if (var4.length() > 0) {
                String var10 = var5 ? var4.substring(0, var2) : var4;
                var9 = this.f_65854139.drawWithShadow(var10, var9, var8, var1);
            }

            boolean var14 = this.f_86356568 < this.f_17618642.length() || this.f_17618642.length() >= this.m_81689374();
            int var11 = var9;
            if (!var5) {
                var11 = var2 > 0 ? var7 + this.f_79373551 : var7;
            } else if (var14) {
                var11--;
                var9--;
            }

            if (var4.length() > 0 && var5 && var2 < var4.length()) {
                var9 = this.f_65854139.drawWithShadow(var4.substring(var2), var9, var8, var1);
            }

            if (var6) {
                if (var14) {
                    GuiElement.fill(var11, var8 - 1, var11 + 1, var8 + 1 + this.f_65854139.fontHeight, -3092272);
                } else {
                    this.f_65854139.drawWithShadow("_", var11, var8, var1);
                }
            }

            if (var3 != var2) {
                int var12 = var7 + this.f_65854139.getWidth(var4.substring(0, var3));
                this.m_40173794(var11, var8 - 1, var12 - 1, var8 + 1 + this.f_65854139.fontHeight);
            }
        }
    }

    private void m_40173794(int var1, int var2, int var3, int var4) {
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

        if (var3 > this.f_32637036 + this.f_79373551) {
            var3 = this.f_32637036 + this.f_79373551;
        }

        if (var1 > this.f_32637036 + this.f_79373551) {
            var1 = this.f_32637036 + this.f_79373551;
        }

        Tesselator var7 = Tesselator.getInstance();
        GL11.glColor4f(0.0F, 0.0F, 255.0F, 255.0F);
        GL11.glDisable(3553);
        GL11.glEnable(3058);
        GL11.glLogicOp(5387);
        var7.getBuffer().begin();
        var7.getBuffer().vertex(var1, var4, 0.0);
        var7.getBuffer().vertex(var3, var4, 0.0);
        var7.getBuffer().vertex(var3, var2, 0.0);
        var7.getBuffer().vertex(var1, var2, 0.0);
        var7.end();
        GL11.glDisable(3058);
        GL11.glEnable(3553);
    }

    public void setMaxLength(int var1) {
        this.f_62435500 = var1;
        if (this.f_17618642.length() > var1) {
            this.f_17618642 = this.f_17618642.substring(0, var1);
        }
    }

    public int m_81689374() {
        return this.f_62435500;
    }

    public int m_81853170() {
        return this.f_86356568;
    }

    public boolean m_19745011() {
        return this.f_15072280;
    }

    public void m_36820631(boolean var1) {
        this.f_15072280 = var1;
    }

    public int m_42027510() {
        return this.f_30402150;
    }

    public void m_54758107(int var1) {
        this.f_30402150 = var1;
    }

    public int m_71264993() {
        return this.f_53024709;
    }

    public void m_47592767(int var1) {
        this.f_53024709 = var1;
    }

    public void setFocused(boolean var1) {
        if (var1 && !this.f_77875799) {
            this.f_65510292 = 0;
        }

        this.f_77875799 = var1;
    }

    public boolean isFocused() {
        return this.f_77875799;
    }

    public boolean m_78353668() {
        return this.f_80003981;
    }

    public void setEditable(boolean var1) {
        this.f_80003981 = var1;
    }

    public int m_23915270() {
        return this.f_45213071;
    }

    public int m_15272680() {
        return this.m_19745011() ? this.f_79373551 - 8 : this.f_79373551;
    }

    public void m_45099209(int var1) {
        int var2 = this.f_17618642.length();
        if (var1 > var2) {
            var1 = var2;
        }

        if (var1 < 0) {
            var1 = 0;
        }

        this.f_45213071 = var1;
        if (this.f_65854139 != null) {
            if (this.f_78335241 > var2) {
                this.f_78335241 = var2;
            }

            int var3 = this.m_15272680();
            String var4 = this.f_65854139.trim(this.f_17618642.substring(this.f_78335241), var3);
            int var5 = var4.length() + this.f_78335241;
            if (var1 == this.f_78335241) {
                this.f_78335241 = this.f_78335241 - this.f_65854139.trim(this.f_17618642, var3, true).length();
            }

            if (var1 > var5) {
                this.f_78335241 += var1 - var5;
            } else if (var1 <= this.f_78335241) {
                this.f_78335241 = this.f_78335241 - (this.f_78335241 - var1);
            }

            if (this.f_78335241 < 0) {
                this.f_78335241 = 0;
            }

            if (this.f_78335241 > var2) {
                this.f_78335241 = var2;
            }
        }
    }

    public boolean m_77981917() {
        return this.f_28401294;
    }

    public void m_05634736(boolean var1) {
        this.f_28401294 = var1;
    }

    public boolean m_73726136() {
        return this.f_60315687;
    }

    public void m_66268488(boolean var1) {
        this.f_60315687 = var1;
    }
}

