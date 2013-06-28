package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.locale.I18n;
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
            RealmsServer var3 = (RealmsServer)RealmsMainScreen.m_91919171(this.f_38363588).get(var1);
            RealmsMainScreen.m_79204045(this.f_38363588, var3.id);
            if (!RealmsMainScreen.m_53435499(this.f_38363588).getSession().getUsername().equals(var3.owner)) {
                RealmsMainScreen.m_06504508(this.f_38363588).message = I18n.translate("mco.selectServer.leave");
            } else {
                RealmsMainScreen.m_06504508(this.f_38363588).message = I18n.translate("mco.selectServer.configure");
            }

            RealmsMainScreen.m_30502980(this.f_38363588).active = var3.state.equals("OPEN") && !var3.expired;
            if (var2 && RealmsMainScreen.m_30502980(this.f_38363588).active) {
                RealmsMainScreen.m_75579579(this.f_38363588, RealmsMainScreen.m_32962775(this.f_38363588));
            }
        }
    }

    @Override
    protected boolean m_09550648(int var1) {
        return var1 == RealmsMainScreen.m_95408352(this.f_38363588, RealmsMainScreen.m_32962775(this.f_38363588));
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

            boolean var5 = var4.serverId > 73;
            boolean var6 = var4.serverId < 73;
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

            String var8 = null;
            if (var7) {
                String var9 = Formatting.DARK_RED + var4.f_66795962;
                int var10 = var2 + 230 - RealmsMainScreen.m_51698431(this.f_38363588).getWidth(var9);
                int var11 = var10 + RealmsMainScreen.m_52021408(this.f_38363588).getWidth(var9);
                int var12 = var3 + 12;
                int var13 = var12 + 10;
                this.f_38363588.drawString(RealmsMainScreen.m_64502939(this.f_38363588), var9, var10, var3 + 12, 8421504);
                var8 = var5 ? "Client out of date!" : "Server out of date!";
                byte var14 = 1;
                if (this.mouseX >= var10 - var14 && this.mouseY >= var12 - var14 && this.mouseX <= var11 + var14 && this.mouseY <= var13 + var14) {
                    RealmsMainScreen.m_74668015(this.f_38363588, var8);
                }
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            RealmsMainScreen.m_26841820(this.f_38363588).getTextureManager().bind(GuiElement.ICONS_LOCATION);
        }
    }
}

