package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.text.Formatting;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class RealmsMainScreen__SelectionList extends RealmsListWidget {
    public RealmsMainScreen__SelectionList(RealmsMainScreen var1) {
        super(RealmsMainScreen.m_9327436(var1), var1.width, var1.height, 32, var1.height - 64, 36);
        this.f_8503798 = var1;
    }

    @Override
    protected int getInviteListSize() {
        return RealmsMainScreen.m_2424240(this.f_8503798).size() + 1;
    }

    @Override
    protected void m_8363668(int var1, boolean var2) {
        if (var1 < RealmsMainScreen.m_2424240(this.f_8503798).size()) {
            RealmsMainScreen.m_2144305(this.f_8503798, var1);
            RealmsServer var3 = (RealmsServer)RealmsMainScreen.m_2424240(this.f_8503798).get(RealmsMainScreen.m_2254088(this.f_8503798));
            RealmsMainScreen.m_6732955(this.f_8503798).active = RealmsMainScreen.m_1652139(this.f_8503798).getSession().getUsername().equals(var3.owner);
            RealmsMainScreen.m_8930105(this.f_8503798).active = var3.state.equals("OPEN") && !var3.expired;
            if (var2 && RealmsMainScreen.m_8930105(this.f_8503798).active) {
                RealmsMainScreen.m_7078237(this.f_8503798, RealmsMainScreen.m_2254088(this.f_8503798));
            }
        }
    }

    @Override
    protected boolean m_8048603(int var1) {
        return var1 == RealmsMainScreen.m_2254088(this.f_8503798);
    }

    @Override
    protected boolean m_9702198(int var1) {
        return var1 < RealmsMainScreen.m_2424240(this.f_8503798).size()
            && ((RealmsServer)RealmsMainScreen.m_2424240(this.f_8503798).get(var1))
                .owner
                .toLowerCase()
                .equals(RealmsMainScreen.m_8516262(this.f_8503798).getSession().getUsername());
    }

    @Override
    protected int getListSize() {
        return this.getInviteListSize() * 36;
    }

    @Override
    protected void renderBackground() {
        this.f_8503798.renderBackground();
    }

    @Override
    protected void m_6859405(int var1, int var2, int var3, int var4, Tesselator var5) {
        if (var1 < RealmsMainScreen.m_2424240(this.f_8503798).size()) {
            this.m_9884927(var1, var2, var3, var4, var5);
        }
    }

    private void m_9884927(int var1, int var2, int var3, int var4, Tesselator var5) {
        RealmsServer var6 = (RealmsServer)RealmsMainScreen.m_2424240(this.f_8503798).get(var1);
        this.f_8503798.drawString(RealmsMainScreen.m_9645723(this.f_8503798), var6.getName(), var2 + 2, var3 + 1, 16777215);
        short var7 = 207;
        byte var8 = 1;
        if (var6.expired) {
            RealmsMainScreen.m_8323426(this.f_8503798, var2 + var7, var3 + var8, this.mouseX, this.mouseY);
        } else if (var6.state.equals("CLOSED")) {
            RealmsMainScreen.m_9149036(this.f_8503798, var2 + var7, var3 + var8, this.mouseX, this.mouseY);
        } else if (var6.owner.equals(RealmsMainScreen.m_5497668(this.f_8503798).getSession().getUsername()) && var6.daysLeft < 7) {
            this.m_7139581(var1, var2 - 14, var3, var6);
            RealmsMainScreen.m_1150307(this.f_8503798, var2 + var7, var3 + var8, this.mouseX, this.mouseY, var6.daysLeft);
        } else if (var6.state.equals("OPEN")) {
            RealmsMainScreen.m_7640052(this.f_8503798, var2 + var7, var3 + var8, this.mouseX, this.mouseY);
            this.m_7139581(var1, var2 - 14, var3, var6);
        }

        this.f_8503798.drawString(RealmsMainScreen.m_4250226(this.f_8503798), var6.getMotd(), var2 + 2, var3 + 12, 7105644);
        this.f_8503798.drawString(RealmsMainScreen.m_2961949(this.f_8503798), var6.owner, var2 + 2, var3 + 12 + 11, 5000268);
    }

    private void m_7139581(int var1, int var2, int var3, RealmsServer var4) {
        if (var4.ip != null) {
            synchronized (RealmsMainScreen.m_8056579()) {
                if (RealmsMainScreen.m_3875465() < 5 && (!var4.f_4974212 || var4.f_7797365)) {
                    new RealmsMainScreen__SelectionList__8982047(this, var4).start();
                }
            }

            boolean var5 = var4.serverId > 62;
            boolean var6 = var4.serverId < 62;
            boolean var7 = var5 || var6;
            if (var4.serverName != null) {
                this.f_8503798
                    .drawString(
                        RealmsMainScreen.m_4305609(this.f_8503798),
                        var4.serverName,
                        var2 + 215 - RealmsMainScreen.m_9524003(this.f_8503798).getWidth(var4.serverName),
                        var3 + 12,
                        8421504
                    );
            }

            if (var7) {
                String var8 = Formatting.DARK_RED + var4.f_7995000;
                this.f_8503798
                    .drawString(
                        RealmsMainScreen.m_9960539(this.f_8503798),
                        var8,
                        var2 + 200 - RealmsMainScreen.m_7739577(this.f_8503798).getWidth(var8),
                        var3 + 1,
                        8421504
                    );
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            RealmsMainScreen.m_0722096(this.f_8503798).textureManager.bind("/gui/icons.png");
            byte var13 = 0;
            int var9 = 0;
            String var10 = "";
            if (var7) {
                var10 = var5 ? "Client out of date!" : "Server out of date!";
                var9 = 5;
            } else if (var4.f_4974212 && var4.f_8809800 != -2L) {
                if (var4.f_8809800 < 0L) {
                    var9 = 5;
                } else if (var4.f_8809800 < 150L) {
                    var9 = 0;
                } else if (var4.f_8809800 < 300L) {
                    var9 = 1;
                } else if (var4.f_8809800 < 600L) {
                    var9 = 2;
                } else if (var4.f_8809800 < 1000L) {
                    var9 = 3;
                } else {
                    var9 = 4;
                }

                if (var4.f_8809800 < 0L) {
                    var10 = "(no connection)";
                    var4.f_4974212 = false;
                } else {
                    var10 = var4.f_8809800 + "ms";
                }
            } else {
                var13 = 1;
                var9 = (int)(Minecraft.getTime() / 100L + var1 * 2 & 7L);
                if (var9 > 4) {
                    var9 = 8 - var9;
                }

                var10 = "Polling..";
            }

            this.f_8503798.drawTexture(var2 + 205, var3, var13 * 10, 176 + var9 * 8, 10, 8);
            byte var11 = 4;
            if (this.mouseX >= var2 + 205 - var11 && this.mouseY >= var3 - var11 && this.mouseX <= var2 + 205 + 10 + var11 && this.mouseY <= var3 + 8 + var11) {
                RealmsMainScreen.m_4513109(this.f_8503798, var10);
            }
        }
    }
}

