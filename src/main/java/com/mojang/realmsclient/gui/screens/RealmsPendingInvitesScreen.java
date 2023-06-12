package com.mojang.realmsclient.gui.screens;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.PendingInvite;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.RowButton;
import com.mojang.realmsclient.util.RealmsUtil;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsObjectSelectionList;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsPendingInvitesScreen extends RealmsScreen {
    static final Logger LOGGER = LogUtils.getLogger();
    static final ResourceLocation ACCEPT_ICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/accept_icon.png");
    static final ResourceLocation REJECT_ICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/reject_icon.png");
    private static final Component NO_PENDING_INVITES_TEXT = Component.translatable("mco.invites.nopending");
    static final Component ACCEPT_INVITE_TOOLTIP = Component.translatable("mco.invites.button.accept");
    static final Component REJECT_INVITE_TOOLTIP = Component.translatable("mco.invites.button.reject");
    private final Screen lastScreen;
    @Nullable
    Component toolTip;
    boolean loaded;
    RealmsPendingInvitesScreen.PendingInvitationSelectionList pendingInvitationSelectionList;
    int selectedInvite = -1;
    private Button acceptButton;
    private Button rejectButton;

    public RealmsPendingInvitesScreen(Screen lastScreen, Component title) {
        super(title);
        this.lastScreen = lastScreen;
    }

    @Override
    public void init() {
        this.pendingInvitationSelectionList = new RealmsPendingInvitesScreen.PendingInvitationSelectionList();
        (new Thread("Realms-pending-invitations-fetcher") {
                @Override
                public void run() {
                    RealmsClient realmsClient = RealmsClient.create();

                    try {
                        List<PendingInvite> list = realmsClient.pendingInvites().pendingInvites;
                        List<RealmsPendingInvitesScreen.Entry> list2 = list.stream()
                            .map(pendingInvite -> RealmsPendingInvitesScreen.this.new Entry(pendingInvite))
                            .collect(Collectors.toList());
                        RealmsPendingInvitesScreen.this.minecraft
                            .execute(() -> RealmsPendingInvitesScreen.this.pendingInvitationSelectionList.replaceEntries(list2));
                    } catch (RealmsServiceException realmsServiceException) {
                        RealmsPendingInvitesScreen.LOGGER.error("Couldn't list invites");
                    } finally {
                        RealmsPendingInvitesScreen.this.loaded = true;
                    }
                }
            })
            .start();
        this.addWidget(this.pendingInvitationSelectionList);
        this.acceptButton = this.addRenderableWidget(Button.builder(Component.translatable("mco.invites.button.accept"), button -> {
            this.accept(this.selectedInvite);
            this.selectedInvite = -1;
            this.updateButtonStates();
        }).bounds(this.width / 2 - 174, this.height - 32, 100, 20).build());
        this.addRenderableWidget(
            Button.builder(CommonComponents.GUI_DONE, button -> this.minecraft.setScreen(new RealmsMainScreen(this.lastScreen)))
                .bounds(this.width / 2 - 50, this.height - 32, 100, 20)
                .build()
        );
        this.rejectButton = this.addRenderableWidget(Button.builder(Component.translatable("mco.invites.button.reject"), button -> {
            this.reject(this.selectedInvite);
            this.selectedInvite = -1;
            this.updateButtonStates();
        }).bounds(this.width / 2 + 74, this.height - 32, 100, 20).build());
        this.updateButtonStates();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            this.minecraft.setScreen(new RealmsMainScreen(this.lastScreen));
            return true;
        } else {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
    }

    void updateList(int index) {
        this.pendingInvitationSelectionList.removeAtIndex(index);
    }

    void reject(final int index) {
        if (index < this.pendingInvitationSelectionList.getItemCount()) {
            (new Thread("Realms-reject-invitation") {
                    @Override
                    public void run() {
                        try {
                            RealmsClient realmsClient = RealmsClient.create();
                            realmsClient.rejectInvitation(
                                RealmsPendingInvitesScreen.this.pendingInvitationSelectionList.children().get(index).pendingInvite.invitationId
                            );
                            RealmsPendingInvitesScreen.this.minecraft.execute(() -> RealmsPendingInvitesScreen.this.updateList(index));
                        } catch (RealmsServiceException realmsServiceException) {
                            RealmsPendingInvitesScreen.LOGGER.error("Couldn't reject invite");
                        }
                    }
                })
                .start();
        }
    }

    void accept(final int index) {
        if (index < this.pendingInvitationSelectionList.getItemCount()) {
            (new Thread("Realms-accept-invitation") {
                    @Override
                    public void run() {
                        try {
                            RealmsClient realmsClient = RealmsClient.create();
                            realmsClient.acceptInvitation(
                                RealmsPendingInvitesScreen.this.pendingInvitationSelectionList.children().get(index).pendingInvite.invitationId
                            );
                            RealmsPendingInvitesScreen.this.minecraft.execute(() -> RealmsPendingInvitesScreen.this.updateList(index));
                        } catch (RealmsServiceException realmsServiceException) {
                            RealmsPendingInvitesScreen.LOGGER.error("Couldn't accept invite");
                        }
                    }
                })
                .start();
        }
    }

    /**
     * Renders the graphical user interface (GUI) element.
     * 
     * @param guiGraphics the GuiGraphics object used for rendering.
     * @param mouseX the x-coordinate of the mouse cursor.
     * @param mouseY the y-coordinate of the mouse cursor.
     * @param partialTick the partial tick time.
     */
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.toolTip = null;
        this.renderBackground(guiGraphics);
        this.pendingInvitationSelectionList.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 12, 16777215);
        if (this.toolTip != null) {
            this.renderMousehoverTooltip(guiGraphics, this.toolTip, mouseX, mouseY);
        }

        if (this.pendingInvitationSelectionList.getItemCount() == 0 && this.loaded) {
            guiGraphics.drawCenteredString(this.font, NO_PENDING_INVITES_TEXT, this.width / 2, this.height / 2 - 20, 16777215);
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    protected void renderMousehoverTooltip(GuiGraphics guiGraphics, @Nullable Component tooltip, int mouseX, int mouseY) {
        if (tooltip != null) {
            int i = mouseX + 12;
            int j = mouseY - 12;
            int k = this.font.width(tooltip);
            guiGraphics.fillGradient(i - 3, j - 3, i + k + 3, j + 8 + 3, -1073741824, -1073741824);
            guiGraphics.drawString(this.font, tooltip, i, j, 16777215);
        }
    }

    void updateButtonStates() {
        this.acceptButton.visible = this.shouldAcceptAndRejectButtonBeVisible(this.selectedInvite);
        this.rejectButton.visible = this.shouldAcceptAndRejectButtonBeVisible(this.selectedInvite);
    }

    private boolean shouldAcceptAndRejectButtonBeVisible(int selectedInvite) {
        return selectedInvite != -1;
    }

    @Environment(EnvType.CLIENT)
    class Entry extends ObjectSelectionList.Entry<RealmsPendingInvitesScreen.Entry> {
        private static final int TEXT_LEFT = 38;
        final PendingInvite pendingInvite;
        private final List<RowButton> rowButtons;

        Entry(PendingInvite pendingInvite) {
            this.pendingInvite = pendingInvite;
            this.rowButtons = Arrays.asList(new RealmsPendingInvitesScreen.Entry.AcceptRowButton(), new RealmsPendingInvitesScreen.Entry.RejectRowButton());
        }

        @Override
        public void render(
            GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTick
        ) {
            this.renderPendingInvitationItem(guiGraphics, this.pendingInvite, left, top, mouseX, mouseY);
        }

        /**
         * Called when a mouse button is clicked within the GUI element.
         * <p>
         * @return {@code true} if the event is consumed, {@code false} otherwise.
         * 
         * @param mouseX the X coordinate of the mouse.
         * @param mouseY the Y coordinate of the mouse.
         * @param button the button that was clicked.
         */
        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            RowButton.rowButtonMouseClicked(RealmsPendingInvitesScreen.this.pendingInvitationSelectionList, this, this.rowButtons, button, mouseX, mouseY);
            return true;
        }

        private void renderPendingInvitationItem(GuiGraphics guiGraphics, PendingInvite pendingInvite, int x, int y, int mouseX, int mouseY) {
            guiGraphics.drawString(RealmsPendingInvitesScreen.this.font, pendingInvite.worldName, x + 38, y + 1, 16777215, false);
            guiGraphics.drawString(RealmsPendingInvitesScreen.this.font, pendingInvite.worldOwnerName, x + 38, y + 12, 7105644, false);
            guiGraphics.drawString(
                RealmsPendingInvitesScreen.this.font, RealmsUtil.convertToAgePresentationFromInstant(pendingInvite.date), x + 38, y + 24, 7105644, false
            );
            RowButton.drawButtonsInRow(guiGraphics, this.rowButtons, RealmsPendingInvitesScreen.this.pendingInvitationSelectionList, x, y, mouseX, mouseY);
            RealmsUtil.renderPlayerFace(guiGraphics, x, y, 32, pendingInvite.worldOwnerUuid);
        }

        @Override
        public Component getNarration() {
            Component component = CommonComponents.joinLines(
                Component.literal(this.pendingInvite.worldName),
                Component.literal(this.pendingInvite.worldOwnerName),
                RealmsUtil.convertToAgePresentationFromInstant(this.pendingInvite.date)
            );
            return Component.translatable("narrator.select", component);
        }

        @Environment(EnvType.CLIENT)
        class AcceptRowButton extends RowButton {
            AcceptRowButton() {
                super(15, 15, 215, 5);
            }

            @Override
            protected void draw(GuiGraphics guiGraphics, int x, int y, boolean showTooltip) {
                float f = showTooltip ? 19.0F : 0.0F;
                guiGraphics.blit(RealmsPendingInvitesScreen.ACCEPT_ICON_LOCATION, x, y, f, 0.0F, 18, 18, 37, 18);
                if (showTooltip) {
                    RealmsPendingInvitesScreen.this.toolTip = RealmsPendingInvitesScreen.ACCEPT_INVITE_TOOLTIP;
                }
            }

            @Override
            public void onClick(int index) {
                RealmsPendingInvitesScreen.this.accept(index);
            }
        }

        @Environment(EnvType.CLIENT)
        class RejectRowButton extends RowButton {
            RejectRowButton() {
                super(15, 15, 235, 5);
            }

            @Override
            protected void draw(GuiGraphics guiGraphics, int x, int y, boolean showTooltip) {
                float f = showTooltip ? 19.0F : 0.0F;
                guiGraphics.blit(RealmsPendingInvitesScreen.REJECT_ICON_LOCATION, x, y, f, 0.0F, 18, 18, 37, 18);
                if (showTooltip) {
                    RealmsPendingInvitesScreen.this.toolTip = RealmsPendingInvitesScreen.REJECT_INVITE_TOOLTIP;
                }
            }

            @Override
            public void onClick(int index) {
                RealmsPendingInvitesScreen.this.reject(index);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class PendingInvitationSelectionList extends RealmsObjectSelectionList<RealmsPendingInvitesScreen.Entry> {
        public PendingInvitationSelectionList() {
            super(RealmsPendingInvitesScreen.this.width, RealmsPendingInvitesScreen.this.height, 32, RealmsPendingInvitesScreen.this.height - 40, 36);
        }

        public void removeAtIndex(int index) {
            this.remove(index);
        }

        @Override
        public int getMaxPosition() {
            return this.getItemCount() * 36;
        }

        @Override
        public int getRowWidth() {
            return 260;
        }

        @Override
        public void renderBackground(GuiGraphics guiGraphics) {
            RealmsPendingInvitesScreen.this.renderBackground(guiGraphics);
        }

        @Override
        public void selectItem(int index) {
            super.selectItem(index);
            this.selectInviteListItem(index);
        }

        public void selectInviteListItem(int index) {
            RealmsPendingInvitesScreen.this.selectedInvite = index;
            RealmsPendingInvitesScreen.this.updateButtonStates();
        }

        public void setSelected(@Nullable RealmsPendingInvitesScreen.Entry selected) {
            super.setSelected(selected);
            RealmsPendingInvitesScreen.this.selectedInvite = this.children().indexOf(selected);
            RealmsPendingInvitesScreen.this.updateButtonStates();
        }
    }
}

