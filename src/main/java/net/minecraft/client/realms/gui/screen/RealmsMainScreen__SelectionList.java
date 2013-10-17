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

            RealmsMainScreen.m_6732955(this.f_8503798).active = !var3.state.equals(RealmsServerState.ADMIN_LOCK.name());
            RealmsMainScreen.m_8930105(this.f_8503798).active = var3.state.equals(RealmsServerState.OPEN.name()) && !var3.expired;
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
        try {
            return var1 >= 0
                && var1 < RealmsMainScreen.m_2424240(this.f_8503798).size()
                && ((RealmsServer)RealmsMainScreen.m_2424240(this.f_8503798).get(var1))
                    .owner
                    .toLowerCase()
                    .equals(RealmsMainScreen.m_8516262(this.f_8503798).getSession().getUsername());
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
        if (!var6.pinged) {
            var6.pinged = true;
            RealmsMainScreen.getServerPingerThreadPool().submit(new RealmsMainScreen__SelectionList__8371858(this, var6));
        }

        this.f_8503798.drawString(RealmsMainScreen.m_9645723(this.f_8503798), var6.getName(), var2 + 2, var3 + 1, 16777215);
        short var7 = 207;
        byte var8 = 1;
        if (var6.expired) {
            RealmsMainScreen.m_8323426(this.f_8503798, var2 + var7, var3 + var8, this.mouseX, this.mouseY);
        } else if (var6.state.equals(RealmsServerState.CLOSED.name())) {
            RealmsMainScreen.m_9149036(this.f_8503798, var2 + var7, var3 + var8, this.mouseX, this.mouseY);
        } else if (var6.owner.equals(RealmsMainScreen.m_5497668(this.f_8503798).getSession().getUsername()) && var6.daysLeft < 7) {
            this.m_7139581(var1, var2 - 14, var3, var6);
            RealmsMainScreen.m_1150307(this.f_8503798, var2 + var7, var3 + var8, this.mouseX, this.mouseY, var6.daysLeft);
        } else if (var6.state.equals(RealmsServerState.OPEN.name())) {
            RealmsMainScreen.m_7640052(this.f_8503798, var2 + var7, var3 + var8, this.mouseX, this.mouseY);
            this.m_7139581(var1, var2 - 14, var3, var6);
        } else if (var6.state.equals(RealmsServerState.ADMIN_LOCK.name())) {
            RealmsMainScreen.m_8619048(this.f_8503798, var2 + var7, var3 + var8, this.mouseX, this.mouseY);
        }

        this.f_8503798
            .drawString(
                RealmsMainScreen.m_4250226(this.f_8503798),
                var6.playerCount,
                var2 + 200 - RealmsMainScreen.m_4302436(this.f_8503798).getWidth(var6.playerCount),
                var3 + 1,
                8421504
            );
        this.f_8503798.drawString(RealmsMainScreen.m_3110354(this.f_8503798), var6.getMotd(), var2 + 2, var3 + 12, 7105644);
        this.f_8503798.drawString(RealmsMainScreen.m_2961949(this.f_8503798), var6.owner, var2 + 2, var3 + 12 + 11, 5000268);
    }

    private void m_7139581(int var1, int var2, int var3, RealmsServer var4) {
        if (var4.ip != null) {
            if (var4.serverName != null) {
                this.f_8503798
                    .drawString(
                        RealmsMainScreen.m_3163177(this.f_8503798),
                        var4.serverName,
                        var2 + 215 - RealmsMainScreen.m_5121958(this.f_8503798).getWidth(var4.serverName),
                        var3 + 1,
                        8421504
                    );
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            RealmsMainScreen.m_0722096(this.f_8503798).getTextureManager().bind(GuiElement.ICONS_LOCATION);
        }
    }
}

