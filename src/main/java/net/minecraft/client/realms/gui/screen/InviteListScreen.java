package net.minecraft.client.realms.gui.screen;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class InviteListScreen extends Screen {
    private static final AtomicInteger numberOfInvites = new AtomicInteger(0);
    private static final Logger LOGGER = LogManager.getLogger();
    private final Screen parent;
    private InviteListScreen__InvitationListWidget invitationList;
    private List inviteList = Lists.newArrayList();
    private int inviteId = -1;

    public InviteListScreen(Screen var1) {
        this.parent = var1;
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.invitationList = new InviteListScreen__InvitationListWidget(this);
        new InviteListScreen__31456499(this, "MCO List Invites #" + numberOfInvites.incrementAndGet()).start();
        this.addButtons();
    }

    private void addButtons() {
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 153, 20, I18n.translate("mco.invites.button.accept")));
        this.buttons.add(new ButtonWidget(2, this.width / 2 + 6, this.height - 52, 153, 20, I18n.translate("mco.invites.button.reject")));
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 75, this.height - 28, 153, 20, I18n.translate("gui.back")));
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 1) {
                this.acceptInvite();
            } else if (var1.id == 0) {
                this.minecraft.openScreen(new RealmsMainScreen(this.parent));
            } else if (var1.id == 2) {
                this.rejectInvite();
            } else {
                this.invitationList.buttonClicked(var1);
            }
        }
    }

    private void rejectInvite() {
        if (this.inviteId >= 0 && this.inviteId < this.inviteList.size()) {
            new InviteListScreen__84367341(this, "MCO Reject Invite #" + numberOfInvites.incrementAndGet()).start();
        }
    }

    private void acceptInvite() {
        if (this.inviteId >= 0 && this.inviteId < this.inviteList.size()) {
            new InviteListScreen__26562190(this, "MCO Accept Invite #" + numberOfInvites.incrementAndGet()).start();
        }
    }

    private void addInviteEntry() {
        int var1 = this.inviteId;
        if (this.inviteList.size() - 1 == this.inviteId) {
            this.inviteId--;
        }

        this.inviteList.remove(var1);
        if (this.inviteList.size() == 0) {
            this.inviteId = -1;
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.invitationList.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, I18n.translate("mco.invites.title"), this.width / 2, 20, 16777215);
        super.render(var1, var2, var3);
    }
}

