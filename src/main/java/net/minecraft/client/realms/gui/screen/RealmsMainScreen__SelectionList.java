package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.text.Formatting;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class RealmsMainScreen__SelectionList extends RealmsListWidget {
    public RealmsMainScreen__SelectionList(RealmsMainScreen var1) {
        super(RealmsMainScreen.m_62455168(var1), var1.width, var1.height, 32, var1.height - 64, 36);
        this.f_38363588 = var1;
    }

    @Override
    protected int getInviteListSize() {
        return RealmsMainScreen.m_91919171(this.f_38363588).size() + 1;
    }

    @Override
    protected void m_63499157(int var1, boolean var2) {
        if (var1 < RealmsMainScreen.m_91919171(this.f_38363588).size()) {
            RealmsMainScreen.m_21527360(this.f_38363588, var1);
            RealmsServer var3 = (RealmsServer)RealmsMainScreen.m_91919171(this.f_38363588).get(RealmsMainScreen.m_10071083(this.f_38363588));
            RealmsMainScreen.m_06504508(this.f_38363588).active = RealmsMainScreen.m_53435499(this.f_38363588).getSession().getUsername().equals(var3.owner);
            RealmsMainScreen.m_30502980(this.f_38363588).active = var3.state.equals("OPEN") && !var3.expired;
            if (var2 && RealmsMainScreen.m_30502980(this.f_38363588).active) {
                RealmsMainScreen.m_75579579(this.f_38363588, RealmsMainScreen.m_10071083(this.f_38363588));
            }
        }
    }

    @Override
    protected boolean m_09550648(int var1) {
        return var1 == RealmsMainScreen.m_10071083(this.f_38363588);
    }

    @Override
    protected boolean m_09495885(int var1) {
        return var1 < RealmsMainScreen.m_91919171(this.f_38363588).size()
            && ((RealmsServer)RealmsMainScreen.m_91919171(this.f_38363588).get(var1))
                .owner
                .toLowerCase()
                .equals(RealmsMainScreen.m_35926362(this.f_38363588).getSession().getUsername());
    }

    @Override
    protected int getListSize() {
        return this.getInviteListSize() * 36;
    }

    @Override
    protected void renderBackground() {
        this.f_38363588.renderBackground();
    }

    @Override
    protected void m_50169803(int var1, int var2, int var3, int var4, Tesselator var5) {
        if (var1 < RealmsMainScreen.m_91919171(this.f_38363588).size()) {
            this.m_12539652(var1, var2, var3, var4, var5);
        }
    }

    private void m_12539652(int var1, int var2, int var3, int var4, Tesselator var5) {
        RealmsServer var6 = (RealmsServer)RealmsMainScreen.m_91919171(this.f_38363588).get(var1);
        this.f_38363588.drawString(RealmsMainScreen.m_08644823(this.f_38363588), var6.getName(), var2 + 2, var3 + 1, 16777215);
        short var7 = 207;
        byte var8 = 1;
        if (var6.expired) {
            RealmsMainScreen.m_70180069(this.f_38363588, var2 + var7, var3 + var8, this.mouseX, this.mouseY);
        } else if (var6.state.equals("CLOSED")) {
            RealmsMainScreen.m_98956178(this.f_38363588, var2 + var7, var3 + var8, this.mouseX, this.mouseY);
        } else if (var6.owner.equals(RealmsMainScreen.m_31149645(this.f_38363588).getSession().getUsername()) && var6.daysLeft < 7) {
            this.m_27729058(var1, var2 - 14, var3, var6);
            RealmsMainScreen.m_64165999(this.f_38363588, var2 + var7, var3 + var8, this.mouseX, this.mouseY, var6.daysLeft);
        } else if (var6.state.equals("OPEN")) {
            RealmsMainScreen.m_13195279(this.f_38363588, var2 + var7, var3 + var8, this.mouseX, this.mouseY);
            this.m_27729058(var1, var2 - 14, var3, var6);
        }

        this.f_38363588.drawString(RealmsMainScreen.m_55871877(this.f_38363588), var6.getMotd(), var2 + 2, var3 + 12, 7105644);
        this.f_38363588.drawString(RealmsMainScreen.m_35592485(this.f_38363588), var6.owner, var2 + 2, var3 + 12 + 11, 5000268);
    }

    private void m_27729058(int var1, int var2, int var3, RealmsServer var4) {
        if (var4.ip != null) {
            synchronized (RealmsMainScreen.m_96401847()) {
                if (RealmsMainScreen.m_90292906() < 5 && (!var4.f_59827928 || var4.f_31053852)) {
                    new RealmsMainScreen__SelectionList__19876515(this, var4).start();
                }
            }

            boolean var5 = var4.serverId > 65;
            boolean var6 = var4.serverId < 65;
            boolean var7 = var5 || var6;
            if (var4.serverName != null) {
                this.f_38363588
                    .drawString(
                        RealmsMainScreen.m_35834048(this.f_38363588),
                        var4.serverName,
                        var2 + 215 - RealmsMainScreen.m_39914737(this.f_38363588).getWidth(var4.serverName),
                        var3 + 1,
                        8421504
                    );
            }

            if (var7) {
                String var8 = Formatting.DARK_RED + var4.f_66795962;
                this.f_38363588
                    .drawString(
                        RealmsMainScreen.m_51698431(this.f_38363588),
                        var8,
                        var2 + 200 - RealmsMainScreen.m_52021408(this.f_38363588).getWidth(var8),
                        var3 + 1,
                        8421504
                    );
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            RealmsMainScreen.m_26841820(this.f_38363588).getTextureManager().bind("gui/icons.png");
            byte var13 = 0;
            byte var9 = 0;
            String var10 = null;
            if (var7) {
                var10 = var5 ? "Client out of date!" : "Server out of date!";
                var9 = 5;
                this.f_38363588.drawTexture(var2 + 205, var3, var13 * 10, 176 + var9 * 8, 10, 8);
            }

            byte var11 = 4;
            if (this.mouseX >= var2 + 205 - var11 && this.mouseY >= var3 - var11 && this.mouseX <= var2 + 205 + 10 + var11 && this.mouseY <= var3 + 8 + var11) {
                RealmsMainScreen.m_74668015(this.f_38363588, var10);
            }
        }
    }
}

