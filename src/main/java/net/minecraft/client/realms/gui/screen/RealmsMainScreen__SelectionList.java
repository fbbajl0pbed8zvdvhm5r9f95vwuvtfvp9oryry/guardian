package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.client.realms.dto.RealmsServerState;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.resource.Identifier;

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
            RealmsMainScreen.m_06504508(this.f_38363588).active = !var3.state.equals(RealmsServerState.ADMIN_LOCK.name());
            RealmsMainScreen.m_07179124(this.f_38363588).active = !var3.state.equals(RealmsServerState.ADMIN_LOCK.name());
            if (!this.m_96644684(var3)) {
                RealmsMainScreen.m_06504508(this.f_38363588).active = false;
            } else {
                RealmsMainScreen.m_07179124(this.f_38363588).active = false;
            }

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
            this.m_12539652(var1, var2, var3);
        }
    }

    private void m_12539652(int var1, int var2, int var3) {
        RealmsServer var4 = (RealmsServer)RealmsMainScreen.m_91919171(this.f_38363588).get(var1);
        if (var4.m_87206913(Minecraft.getTime())) {
            var4.f_93058877 = Minecraft.getTime();
            RealmsMainScreen.getServerPingerThreadPool().submit(new RealmsMainScreen__SelectionList__68121158(this, var4));
        }

        int var5 = -1;
        if (this.m_96644684(var4)) {
            var5 = -8388737;
        }

        this.f_38363588.drawString(RealmsMainScreen.m_08644823(this.f_38363588), var4.getName(), var2 + 2, var3 + 1, var5);
        short var6 = 207;
        byte var7 = 1;
        if (var4.expired) {
            RealmsMainScreen.m_70180069(this.f_38363588, var2 + var6, var3 + var7, this.mouseX, this.mouseY);
        } else if (var4.state.equals(RealmsServerState.CLOSED.name())) {
            RealmsMainScreen.m_98956178(this.f_38363588, var2 + var6, var3 + var7, this.mouseX, this.mouseY);
        } else if (this.m_96644684(var4) && var4.daysLeft < 7) {
            this.m_27729058(var2 - 14, var3, var4);
            RealmsMainScreen.m_64165999(this.f_38363588, var2 + var6, var3 + var7, this.mouseX, this.mouseY, var4.daysLeft);
        } else if (var4.state.equals(RealmsServerState.OPEN.name())) {
            RealmsMainScreen.m_13195279(this.f_38363588, var2 + var6, var3 + var7, this.mouseX, this.mouseY);
            this.m_27729058(var2 - 14, var3, var4);
        } else if (var4.state.equals(RealmsServerState.ADMIN_LOCK.name())) {
            RealmsMainScreen.m_77156164(this.f_38363588, var2 + var6, var3 + var7, this.mouseX, this.mouseY);
        }

        this.f_38363588
            .drawString(
                RealmsMainScreen.m_55871877(this.f_38363588),
                var4.playerCount,
                var2 + 200 - RealmsMainScreen.m_92467092(this.f_38363588).getWidth(var4.playerCount),
                var3 + 1,
                8421504
            );
        this.f_38363588.drawString(RealmsMainScreen.m_83522927(this.f_38363588), var4.getMotd(), var2 + 2, var3 + 12, 7105644);
        this.f_38363588.drawString(RealmsMainScreen.m_35592485(this.f_38363588), var4.owner, var2 + 2, var3 + 12 + 11, 5000268);
        Identifier var8 = ClientPlayerEntity.getSkinTextureLocation(var4.owner);
        ClientPlayerEntity.loadSkinTexture(var8, var4.owner);
        RealmsMainScreen.m_31149645(this.f_38363588).getTextureManager().bind(var8);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GuiElement.drawTexture(var2 - 36, var3, 8.0F, 8.0F, 8, 8, 32, 32, 64.0F, 64.0F);
    }

    private void m_27729058(int var1, int var2, RealmsServer var3) {
        if (var3.ip != null) {
            if (var3.serverName != null) {
                this.f_38363588
                    .drawString(
                        RealmsMainScreen.m_68996392(this.f_38363588),
                        var3.serverName,
                        var1 + 215 - RealmsMainScreen.m_45523721(this.f_38363588).getWidth(var3.serverName),
                        var2 + 1,
                        8421504
                    );
            }

            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RealmsMainScreen.m_26841820(this.f_38363588).getTextureManager().bind(GuiElement.ICONS_LOCATION);
        }
    }

    private boolean m_96644684(RealmsServer var1) {
        return var1.owner.equals(RealmsMainScreen.m_63914812(this.f_38363588).getSession().getUsername());
    }
}

