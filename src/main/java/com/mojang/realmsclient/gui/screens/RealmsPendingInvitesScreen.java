package com.mojang.realmsclient.gui.screens;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.PendingInvite;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.RowButton;
import com.mojang.realmsclient.util.RealmsTextureManager;
import com.mojang.realmsclient.util.RealmsUtil;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.realms.RealmsObjectSelectionList;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsPendingInvitesScreen extends RealmsScreen {
    static final Logger LOGGER = LogUtils.getLogger();
    static final ResourceLocation ACCEPT_ICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/accept_icon.png");
    static final ResourceLocation REJECT_ICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/reject_icon.png");
    private static final Component NO_PENDING_INVITES_TEXT = new TranslatableComponent("mco.invites.nopending");
    static final Component ACCEPT_INVITE_TOOLTIP = new TranslatableComponent("mco.invites.button.accept");
    static final Component REJECT_INVITE_TOOLTIP = new TranslatableComponent("mco.invites.button.reject");
    private final Screen lastScreen;
    @Nullable
    Component toolTip;
    boolean loaded;
    RealmsPendingInvitesScreen.PendingInvitationSelectionList pendingInvitationSelectionList;
    int selectedInvite = -1;
    private Button acceptButton;
    private Button rejectButton;

    public RealmsPendingInvitesScreen(Screen lastScreen) {
        super(new TranslatableComponent("mco.invites.title"));
        this.lastScreen = lastScreen;
    }

    @Override
    public void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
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
        this.acceptButton = this.addRenderableWidget(
            new Button(this.width / 2 - 174, this.height - 32, 100, 20, new TranslatableComponent("mco.invites.button.accept"), button -> {
                this.accept(this.selectedInvite);
                this.selectedInvite = -1;
                this.updateButtonStates();
            })
        );
        this.addRenderableWidget(
            new Button(
                this.width / 2 - 50,
                this.height - 32,
                100,
                20,
                CommonComponents.GUI_DONE,
                button -> this.minecraft.setScreen(new RealmsMainScreen(this.lastScreen))
            )
        );
        this.rejectButton = this.addRenderableWidget(
            new Button(this.width / 2 + 74, this.height - 32, 100, 20, new TranslatableComponent("mco.invites.button.reject"), button -> {
                this.reject(this.selectedInvite);
                this.selectedInvite = -1;
                this.updateButtonStates();
            })
        );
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

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.toolTip = null;
        this.renderBackground(poseStack);
        this.pendingInvitationSelectionList.render(poseStack, mouseX, mouseY, partialTick);
        drawCenteredString(poseStack, this.font, this.title, this.width / 2, 12, 16777215);
        if (this.toolTip != null) {
            this.renderMousehoverTooltip(poseStack, this.toolTip, mouseX, mouseY);
        }

        if (this.pendingInvitationSelectionList.getItemCount() == 0 && this.loaded) {
            drawCenteredString(poseStack, this.font, NO_PENDING_INVITES_TEXT, this.width / 2, this.height / 2 - 20, 16777215);
        }

        super.render(poseStack, mouseX, mouseY, partialTick);
    }

    protected void renderMousehoverTooltip(PoseStack poseStack, @Nullable Component toolTip, int mouseX, int mouseY) {
        if (toolTip != null) {
            int i = mouseX + 12;
            int j = mouseY - 12;
            int k = this.font.width(toolTip);
            this.fillGradient(poseStack, i - 3, j - 3, i + k + 3, j + 8 + 3, -1073741824, -1073741824);
            this.font.drawShadow(poseStack, toolTip, i, j, 16777215);
        }
    }

    void updateButtonStates() {
        this.acceptButton.visible = this.shouldAcceptAndRejectButtonBeVisible(this.selectedInvite);
        this.rejectButton.visible = this.shouldAcceptAndRejectButtonBeVisible(this.selectedInvite);
    }

    private boolean shouldAcceptAndRejectButtonBeVisible(int i) {
        return i != -1;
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
            PoseStack poseStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick
        ) {
            this.renderPendingInvitationItem(poseStack, this.pendingInvite, left, top, mouseX, mouseY);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            RowButton.rowButtonMouseClicked(RealmsPendingInvitesScreen.this.pendingInvitationSelectionList, this, this.rowButtons, button, mouseX, mouseY);
            return true;
        }

        private void renderPendingInvitationItem(PoseStack poseStack, PendingInvite pendingInvite, int x, int y, int i, int j) {
            RealmsPendingInvitesScreen.this.font.draw(poseStack, pendingInvite.worldName, x + 38, y + 1, 16777215);
            RealmsPendingInvitesScreen.this.font.draw(poseStack, pendingInvite.worldOwnerName, x + 38, y + 12, 7105644);
            RealmsPendingInvitesScreen.this.font.draw(poseStack, RealmsUtil.convertToAgePresentationFromInstant(pendingInvite.date), x + 38, y + 24, 7105644);
            RowButton.drawButtonsInRow(poseStack, this.rowButtons, RealmsPendingInvitesScreen.this.pendingInvitationSelectionList, x, y, i, j);
            RealmsTextureManager.withBoundFace(pendingInvite.worldOwnerUuid, () -> {
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                GuiComponent.blit(poseStack, x, y, 32, 32, 8.0F, 8.0F, 8, 8, 64, 64);
                GuiComponent.blit(poseStack, x, y, 32, 32, 40.0F, 8.0F, 8, 8, 64, 64);
            });
        }

        @Override
        public Component getNarration() {
            Component component = CommonComponents.joinLines(
                new TextComponent(this.pendingInvite.worldName),
                new TextComponent(this.pendingInvite.worldOwnerName),
                new TextComponent(RealmsUtil.convertToAgePresentationFromInstant(this.pendingInvite.date))
            );
            return new TranslatableComponent("narrator.select", component);
        }

        @Environment(EnvType.CLIENT)
        class AcceptRowButton extends RowButton {
            AcceptRowButton() {
                super(15, 15, 215, 5);
            }

            @Override
            protected void draw(PoseStack poseStack, int x, int y, boolean showTooltip) {
                RenderSystem.setShaderTexture(0, RealmsPendingInvitesScreen.ACCEPT_ICON_LOCATION);
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                float f = showTooltip ? 19.0F : 0.0F;
                GuiComponent.blit(poseStack, x, y, f, 0.0F, 18, 18, 37, 18);
                if (showTooltip) {
                    RealmsPendingInvitesScreen.this.toolTip = RealmsPendingInvitesScreen.ACCEPT_INVITE_TOOLTIP;
                }
            }

            @Override
            public void onClick(int i) {
                RealmsPendingInvitesScreen.this.accept(i);
            }
        }

        @Environment(EnvType.CLIENT)
        class RejectRowButton extends RowButton {
            RejectRowButton() {
                super(15, 15, 235, 5);
            }

            @Override
            protected void draw(PoseStack poseStack, int x, int y, boolean showTooltip) {
                RenderSystem.setShaderTexture(0, RealmsPendingInvitesScreen.REJECT_ICON_LOCATION);
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                float f = showTooltip ? 19.0F : 0.0F;
                GuiComponent.blit(poseStack, x, y, f, 0.0F, 18, 18, 37, 18);
                if (showTooltip) {
                    RealmsPendingInvitesScreen.this.toolTip = RealmsPendingInvitesScreen.REJECT_INVITE_TOOLTIP;
                }
            }

            @Override
            public void onClick(int i) {
                RealmsPendingInvitesScreen.this.reject(i);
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
        public boolean isFocused() {
            return RealmsPendingInvitesScreen.this.getFocused() == this;
        }

        @Override
        public void renderBackground(PoseStack poseStack) {
            RealmsPendingInvitesScreen.this.renderBackground(poseStack);
        }

        @Override
        public void selectItem(int index) {
            super.selectItem(index);
            this.selectInviteListItem(index);
        }

        public void selectInviteListItem(int i) {
            RealmsPendingInvitesScreen.this.selectedInvite = i;
            RealmsPendingInvitesScreen.this.updateButtonStates();
        }

        public void setSelected(@Nullable RealmsPendingInvitesScreen.Entry selected) {
            super.setSelected(selected);
            RealmsPendingInvitesScreen.this.selectedInvite = this.children().indexOf(selected);
            RealmsPendingInvitesScreen.this.updateButtonStates();
        }
    }
}

