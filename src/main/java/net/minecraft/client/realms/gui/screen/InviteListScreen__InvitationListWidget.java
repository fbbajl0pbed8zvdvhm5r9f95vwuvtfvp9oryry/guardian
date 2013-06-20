package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.dto.ServerInvitationValueObject;
import net.minecraft.client.render.vertex.Tesselator;

@Environment(EnvType.CLIENT)
class InviteListScreen__InvitationListWidget extends RealmsListWidget {
    public InviteListScreen__InvitationListWidget(InviteListScreen var1) {
        super(InviteListScreen.m_37039549(var1), var1.width, var1.height, 32, var1.height - 64, 36);
        this.f_18049414 = var1;
    }

    @Override
    protected int getInviteListSize() {
        return InviteListScreen.m_40784752(this.f_18049414).size() + 1;
    }

    @Override
    protected void m_63499157(int var1, boolean var2) {
        if (var1 < InviteListScreen.m_40784752(this.f_18049414).size()) {
            InviteListScreen.m_14421622(this.f_18049414, var1);
        }
    }

    @Override
    protected boolean m_09550648(int var1) {
        return var1 == InviteListScreen.m_61101991(this.f_18049414);
    }

    @Override
    protected boolean m_09495885(int var1) {
        return false;
    }

    @Override
    protected int getListSize() {
        return this.getInviteListSize() * 36;
    }

    @Override
    protected void renderBackground() {
        this.f_18049414.renderBackground();
    }

    @Override
    protected void m_50169803(int var1, int var2, int var3, int var4, Tesselator var5) {
        if (var1 < InviteListScreen.m_40784752(this.f_18049414).size()) {
            this.m_01448915(var1, var2, var3, var4, var5);
        }
    }

    private void m_01448915(int var1, int var2, int var3, int var4, Tesselator var5) {
        ServerInvitationValueObject var6 = (ServerInvitationValueObject)InviteListScreen.m_40784752(this.f_18049414).get(var1);
        this.f_18049414.drawString(InviteListScreen.m_14078536(this.f_18049414), var6.worldName, var2 + 2, var3 + 1, 16777215);
        this.f_18049414.drawString(InviteListScreen.m_67667511(this.f_18049414), var6.worldOwnerName, var2 + 2, var3 + 12, 7105644);
    }
}

