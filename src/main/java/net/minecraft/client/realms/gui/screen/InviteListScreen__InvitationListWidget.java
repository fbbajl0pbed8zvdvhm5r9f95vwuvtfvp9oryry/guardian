package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.dto.ServerInvitationValueObject;
import net.minecraft.client.render.vertex.Tesselator;

@Environment(EnvType.CLIENT)
class InviteListScreen__InvitationListWidget extends RealmsListWidget {
    public InviteListScreen__InvitationListWidget(InviteListScreen var1) {
        super(InviteListScreen.m_6419202(var1), var1.width, var1.height, 32, var1.height - 64, 36);
        this.f_1181656 = var1;
    }

    @Override
    protected int getInviteListSize() {
        return InviteListScreen.m_1838684(this.f_1181656).size() + 1;
    }

    @Override
    protected void m_8363668(int var1, boolean var2) {
        if (var1 < InviteListScreen.m_1838684(this.f_1181656).size()) {
            InviteListScreen.m_0977724(this.f_1181656, var1);
        }
    }

    @Override
    protected boolean m_8048603(int var1) {
        return var1 == InviteListScreen.m_1567155(this.f_1181656);
    }

    @Override
    protected boolean m_9702198(int var1) {
        return false;
    }

    @Override
    protected int getListSize() {
        return this.getInviteListSize() * 36;
    }

    @Override
    protected void renderBackground() {
        this.f_1181656.renderBackground();
    }

    @Override
    protected void m_6859405(int var1, int var2, int var3, int var4, Tesselator var5) {
        if (var1 < InviteListScreen.m_1838684(this.f_1181656).size()) {
            this.m_9043025(var1, var2, var3, var4, var5);
        }
    }

    private void m_9043025(int var1, int var2, int var3, int var4, Tesselator var5) {
        ServerInvitationValueObject var6 = (ServerInvitationValueObject)InviteListScreen.m_1838684(this.f_1181656).get(var1);
        this.f_1181656.drawString(InviteListScreen.m_7214337(this.f_1181656), var6.worldName, var2 + 2, var3 + 1, 16777215);
        this.f_1181656.drawString(InviteListScreen.m_6211451(this.f_1181656), var6.worldOwnerName, var2 + 2, var3 + 12, 7105644);
    }
}

