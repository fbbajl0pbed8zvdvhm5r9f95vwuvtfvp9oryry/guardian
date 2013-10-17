package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.client.realms.dto.RealmsServerState;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.language.I18n;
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

            RealmsMainScreen.m_06504508(this.f_38363588).active = !var3.state.equals(RealmsServerState.ADMIN_LOCK.name());
            RealmsMainScreen.m_30502980(this.f_38363588).active = var3.state.equals(RealmsServerState.OPEN.name()) && !var3.expired;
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
        try {
            return var1 >= 0
                && var1 < RealmsMainScreen.m_91919171(this.f_38363588).size()
                && ((RealmsServer)RealmsMainScreen.m_91919171(this.f_38363588).get(var1))
                    .owner
                    .toLowerCase()
                    .equals(RealmsMainScreen.m_35926362(this.f_38363588).getSession().getUsername());
        } catch (Exception var3) {
            return false;
        }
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
        if (!var6.pinged) {
            var6.pinged = true;
            RealmsMainScreen.getServerPingerThreadPool().submit(new RealmsMainScreen__SelectionList__68121158(this, var6));
        }

        this.f_38363588.drawString(RealmsMainScreen.m_08644823(this.f_38363588), var6.getName(), var2 + 2, var3 + 1, 16777215);
        short var7 = 207;
        byte var8 = 1;
        if (var6.expired) {
            RealmsMainScreen.m_70180069(this.f_38363588, var2 + var7, var3 + var8, this.mouseX, this.mouseY);
        } else if (var6.state.equals(RealmsServerState.CLOSED.name())) {
            RealmsMainScreen.m_98956178(this.f_38363588, var2 + var7, var3 + var8, this.mouseX, this.mouseY);
        } else if (var6.owner.equals(RealmsMainScreen.m_31149645(this.f_38363588).getSession().getUsername()) && var6.daysLeft < 7) {
            this.m_27729058(var1, var2 - 14, var3, var6);
            RealmsMainScreen.m_64165999(this.f_38363588, var2 + var7, var3 + var8, this.mouseX, this.mouseY, var6.daysLeft);
        } else if (var6.state.equals(RealmsServerState.OPEN.name())) {
            RealmsMainScreen.m_13195279(this.f_38363588, var2 + var7, var3 + var8, this.mouseX, this.mouseY);
            this.m_27729058(var1, var2 - 14, var3, var6);
        } else if (var6.state.equals(RealmsServerState.ADMIN_LOCK.name())) {
            RealmsMainScreen.m_77156164(this.f_38363588, var2 + var7, var3 + var8, this.mouseX, this.mouseY);
        }

        this.f_38363588
            .drawString(
                RealmsMainScreen.m_55871877(this.f_38363588),
                var6.playerCount,
                var2 + 200 - RealmsMainScreen.m_92467092(this.f_38363588).getWidth(var6.playerCount),
                var3 + 1,
                8421504
            );
        this.f_38363588.drawString(RealmsMainScreen.m_83522927(this.f_38363588), var6.getMotd(), var2 + 2, var3 + 12, 7105644);
        this.f_38363588.drawString(RealmsMainScreen.m_35592485(this.f_38363588), var6.owner, var2 + 2, var3 + 12 + 11, 5000268);
    }

    private void m_27729058(int var1, int var2, int var3, RealmsServer var4) {
        if (var4.ip != null) {
            if (var4.serverName != null) {
                this.f_38363588
                    .drawString(
                        RealmsMainScreen.m_68996392(this.f_38363588),
                        var4.serverName,
                        var2 + 215 - RealmsMainScreen.m_45523721(this.f_38363588).getWidth(var4.serverName),
                        var3 + 1,
                        8421504
                    );
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            RealmsMainScreen.m_26841820(this.f_38363588).getTextureManager().bind(GuiElement.ICONS_LOCATION);
        }
    }
}

