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
            RealmsServer var3 = (RealmsServer)RealmsMainScreen.m_2424240(this.f_8503798).get(var1);
            RealmsMainScreen.m_6104930(this.f_8503798, var3.id);
            if (!RealmsMainScreen.m_1652139(this.f_8503798).getSession().getUsername().equals(var3.owner)) {
                RealmsMainScreen.m_6732955(this.f_8503798).message = I18n.translate("mco.selectServer.leave");
            } else {
                RealmsMainScreen.m_6732955(this.f_8503798).message = I18n.translate("mco.selectServer.configure");
            }

            RealmsMainScreen.m_8930105(this.f_8503798).active = var3.state.equals("OPEN") && !var3.expired;
            if (var2 && RealmsMainScreen.m_8930105(this.f_8503798).active) {
                RealmsMainScreen.m_7078237(this.f_8503798, RealmsMainScreen.m_4915413(this.f_8503798));
            }
        }
    }

    @Override
    protected boolean m_8048603(int var1) {
        return var1 == RealmsMainScreen.m_9358557(this.f_8503798, RealmsMainScreen.m_4915413(this.f_8503798));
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

            boolean var5 = var4.serverId > 73;
            boolean var6 = var4.serverId < 73;
            boolean var7 = var5 || var6;
            if (var4.serverName != null) {
                this.f_8503798
                    .drawString(
                        RealmsMainScreen.m_4305609(this.f_8503798),
                        var4.serverName,
                        var2 + 215 - RealmsMainScreen.m_9524003(this.f_8503798).getWidth(var4.serverName),
                        var3 + 1,
                        8421504
                    );
            }

            String var8 = null;
            if (var7) {
                String var9 = Formatting.DARK_RED + var4.f_7995000;
                int var10 = var2 + 230 - RealmsMainScreen.m_9960539(this.f_8503798).getWidth(var9);
                int var11 = var10 + RealmsMainScreen.m_7739577(this.f_8503798).getWidth(var9);
                int var12 = var3 + 12;
                int var13 = var12 + 10;
                this.f_8503798.drawString(RealmsMainScreen.m_7488527(this.f_8503798), var9, var10, var3 + 12, 8421504);
                var8 = var5 ? "Client out of date!" : "Server out of date!";
                byte var14 = 1;
                if (this.mouseX >= var10 - var14 && this.mouseY >= var12 - var14 && this.mouseX <= var11 + var14 && this.mouseY <= var13 + var14) {
                    RealmsMainScreen.m_4513109(this.f_8503798, var8);
                }
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            RealmsMainScreen.m_0722096(this.f_8503798).getTextureManager().bind(GuiElement.ICONS_LOCATION);
        }
    }
}

