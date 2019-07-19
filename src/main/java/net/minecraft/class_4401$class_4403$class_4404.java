package net.minecraft;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.realmsclient.gui.screens.RealmsAcceptRejectButton;
import com.mojang.realmsclient.gui.screens.RealmsPendingInvitesScreen;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
class class_4401$class_4403$class_4404 extends RealmsAcceptRejectButton {
    class_4401$class_4403$class_4404(RealmsPendingInvitesScreen.PendingInvitationSelectionListEntry pendingInvitationSelectionListEntry) {
        super(15, 15, 215, 5);
        this.field_19956 = pendingInvitationSelectionListEntry;
    }

    @Override
    protected void render(int x, int y, boolean hovered) {
        RealmsScreen.bind("realms:textures/gui/realms/accept_icon.png");
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.blit(x, y, hovered ? 19.0F : 0.0F, 0.0F, 18, 18, 37, 18);
        GlStateManager.popMatrix();
        if (hovered) {
            RealmsPendingInvitesScreen.method_21304(this.field_19956.field_19954, RealmsScreen.getLocalizedString("mco.invites.button.accept"));
        }
    }

    @Override
    public void handleClick(int index) {
        RealmsPendingInvitesScreen.method_21303(this.field_19956.field_19954, index);
    }
}

