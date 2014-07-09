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
            RealmsMainScreen.m_6732955(this.f_8503798).active = !var3.state.equals(RealmsServerState.ADMIN_LOCK.name());
            RealmsMainScreen.m_7372508(this.f_8503798).active = !var3.state.equals(RealmsServerState.ADMIN_LOCK.name());
            if (!this.m_3120080(var3)) {
                RealmsMainScreen.m_6732955(this.f_8503798).active = false;
            } else {
                RealmsMainScreen.m_7372508(this.f_8503798).active = false;
            }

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
            this.m_9884927(var1, var2, var3);
        }
    }

    private void m_9884927(int var1, int var2, int var3) {
        RealmsServer var4 = (RealmsServer)RealmsMainScreen.m_2424240(this.f_8503798).get(var1);
        if (var4.m_2655648(Minecraft.getTime())) {
            var4.f_0465224 = Minecraft.getTime();
            RealmsMainScreen.getServerPingerThreadPool().submit(new RealmsMainScreen__SelectionList__8371858(this, var4));
        }

        int var5 = -1;
        if (this.m_3120080(var4)) {
            var5 = -8388737;
        }

        this.f_8503798.drawString(RealmsMainScreen.m_9645723(this.f_8503798), var4.getName(), var2 + 2, var3 + 1, var5);
        short var6 = 207;
        byte var7 = 1;
        if (var4.expired) {
            RealmsMainScreen.m_8323426(this.f_8503798, var2 + var6, var3 + var7, this.mouseX, this.mouseY);
        } else if (var4.state.equals(RealmsServerState.CLOSED.name())) {
            RealmsMainScreen.m_9149036(this.f_8503798, var2 + var6, var3 + var7, this.mouseX, this.mouseY);
        } else if (this.m_3120080(var4) && var4.daysLeft < 7) {
            this.m_7139581(var2 - 14, var3, var4);
            RealmsMainScreen.m_1150307(this.f_8503798, var2 + var6, var3 + var7, this.mouseX, this.mouseY, var4.daysLeft);
        } else if (var4.state.equals(RealmsServerState.OPEN.name())) {
            RealmsMainScreen.m_7640052(this.f_8503798, var2 + var6, var3 + var7, this.mouseX, this.mouseY);
            this.m_7139581(var2 - 14, var3, var4);
        } else if (var4.state.equals(RealmsServerState.ADMIN_LOCK.name())) {
            RealmsMainScreen.m_8619048(this.f_8503798, var2 + var6, var3 + var7, this.mouseX, this.mouseY);
        }

        this.f_8503798
            .drawString(
                RealmsMainScreen.m_4250226(this.f_8503798),
                var4.playerCount,
                var2 + 200 - RealmsMainScreen.m_4302436(this.f_8503798).getWidth(var4.playerCount),
                var3 + 1,
                8421504
            );
        this.f_8503798.drawString(RealmsMainScreen.m_3110354(this.f_8503798), var4.getMotd(), var2 + 2, var3 + 12, 7105644);
        this.f_8503798.drawString(RealmsMainScreen.m_2961949(this.f_8503798), var4.owner, var2 + 2, var3 + 12 + 11, 5000268);
        Identifier var8 = ClientPlayerEntity.getSkinTextureLocation(var4.owner);
        ClientPlayerEntity.loadSkinTexture(var8, var4.owner);
        RealmsMainScreen.m_5497668(this.f_8503798).getTextureManager().bind(var8);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GuiElement.drawTexture(var2 - 36, var3, 8.0F, 8.0F, 8, 8, 32, 32, 64.0F, 64.0F);
    }

    private void m_7139581(int var1, int var2, RealmsServer var3) {
        if (var3.ip != null) {
            if (var3.serverName != null) {
                this.f_8503798
                    .drawString(
                        RealmsMainScreen.m_3163177(this.f_8503798),
                        var3.serverName,
                        var1 + 215 - RealmsMainScreen.m_5121958(this.f_8503798).getWidth(var3.serverName),
                        var2 + 1,
                        8421504
                    );
            }

            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RealmsMainScreen.m_0722096(this.f_8503798).getTextureManager().bind(GuiElement.ICONS_LOCATION);
        }
    }

    private boolean m_3120080(RealmsServer var1) {
        return var1.owner.equals(RealmsMainScreen.m_4011746(this.f_8503798).getSession().getUsername());
    }
}

