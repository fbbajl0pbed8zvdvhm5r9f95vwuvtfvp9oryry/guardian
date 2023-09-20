package com.mojang.realmsclient.gui.screens;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.Ops;
import com.mojang.realmsclient.dto.PlayerInfo;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.util.RealmsUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsObjectSelectionList;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsPlayerScreen extends RealmsScreen {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation OPTIONS_BACKGROUND = new ResourceLocation("minecraft", "textures/gui/options_background.png");
    private static final Component QUESTION_TITLE = Component.translatable("mco.question");
    static final Component NORMAL_USER_TOOLTIP = Component.translatable("mco.configure.world.invites.normal.tooltip");
    static final Component OP_TOOLTIP = Component.translatable("mco.configure.world.invites.ops.tooltip");
    static final Component REMOVE_ENTRY_TOOLTIP = Component.translatable("mco.configure.world.invites.remove.tooltip");
    private static final int NO_ENTRY_SELECTED = -1;
    private final RealmsConfigureWorldScreen lastScreen;
    final RealmsServer serverData;
    RealmsPlayerScreen.InvitedObjectSelectionList invitedObjectSelectionList;
    int column1X;
    int columnWidth;
    private Button removeButton;
    private Button opdeopButton;
    int playerIndex = -1;
    private boolean stateChanged;

    public RealmsPlayerScreen(RealmsConfigureWorldScreen lastScreen, RealmsServer serverData) {
        super(Component.translatable("mco.configure.world.players.title"));
        this.lastScreen = lastScreen;
        this.serverData = serverData;
    }

    @Override
    public void init() {
        this.column1X = this.width / 2 - 160;
        this.columnWidth = 150;
        int i = this.width / 2 + 12;
        this.invitedObjectSelectionList = new RealmsPlayerScreen.InvitedObjectSelectionList();
        this.invitedObjectSelectionList.setLeftPos(this.column1X);
        this.addWidget(this.invitedObjectSelectionList);

        for (PlayerInfo playerInfo : this.serverData.players) {
            this.invitedObjectSelectionList.addEntry(playerInfo);
        }

        this.playerIndex = -1;
        this.addRenderableWidget(
            Button.builder(
                    Component.translatable("mco.configure.world.buttons.invite"),
                    button -> this.minecraft.setScreen(new RealmsInviteScreen(this.lastScreen, this, this.serverData))
                )
                .bounds(i, row(1), this.columnWidth + 10, 20)
                .build()
        );
        this.removeButton = this.addRenderableWidget(
            Button.builder(Component.translatable("mco.configure.world.invites.remove.tooltip"), button -> this.uninvite(this.playerIndex))
                .bounds(i, row(7), this.columnWidth + 10, 20)
                .build()
        );
        this.opdeopButton = this.addRenderableWidget(Button.builder(Component.translatable("mco.configure.world.invites.ops.tooltip"), button -> {
            if (this.serverData.players.get(this.playerIndex).isOperator()) {
                this.deop(this.playerIndex);
            } else {
                this.op(this.playerIndex);
            }
        }).bounds(i, row(9), this.columnWidth + 10, 20).build());
        this.addRenderableWidget(
            Button.builder(CommonComponents.GUI_BACK, button -> this.backButtonClicked())
                .bounds(i + this.columnWidth / 2 + 2, row(12), this.columnWidth / 2 + 10 - 2, 20)
                .build()
        );
        this.updateButtonStates();
    }

    void updateButtonStates() {
        this.removeButton.visible = this.shouldRemoveAndOpdeopButtonBeVisible(this.playerIndex);
        this.opdeopButton.visible = this.shouldRemoveAndOpdeopButtonBeVisible(this.playerIndex);
        this.invitedObjectSelectionList.updateButtons();
    }

    private boolean shouldRemoveAndOpdeopButtonBeVisible(int playerIndex) {
        return playerIndex != -1;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            this.backButtonClicked();
            return true;
        } else {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
    }

    private void backButtonClicked() {
        if (this.stateChanged) {
            this.minecraft.setScreen(this.lastScreen.getNewScreen());
        } else {
            this.minecraft.setScreen(this.lastScreen);
        }
    }

    void op(int index) {
        RealmsClient realmsClient = RealmsClient.create();
        UUID uUID = this.serverData.players.get(index).getUuid();

        try {
            this.updateOps(realmsClient.op(this.serverData.id, uUID));
        } catch (RealmsServiceException realmsServiceException) {
            LOGGER.error("Couldn't op the user", realmsServiceException);
        }

        this.updateButtonStates();
    }

    void deop(int index) {
        RealmsClient realmsClient = RealmsClient.create();
        UUID uUID = this.serverData.players.get(index).getUuid();

        try {
            this.updateOps(realmsClient.deop(this.serverData.id, uUID));
        } catch (RealmsServiceException realmsServiceException) {
            LOGGER.error("Couldn't deop the user", realmsServiceException);
        }

        this.updateButtonStates();
    }

    private void updateOps(Ops ops) {
        for (PlayerInfo playerInfo : this.serverData.players) {
            playerInfo.setOperator(ops.ops.contains(playerInfo.getName()));
        }
    }

    void uninvite(int index) {
        this.updateButtonStates();
        if (index >= 0 && index < this.serverData.players.size()) {
            PlayerInfo playerInfo = this.serverData.players.get(index);
            RealmsConfirmScreen realmsConfirmScreen = new RealmsConfirmScreen(bl -> {
                if (bl) {
                    RealmsClient realmsClient = RealmsClient.create();

                    try {
                        realmsClient.uninvite(this.serverData.id, playerInfo.getUuid());
                    } catch (RealmsServiceException realmsServiceException) {
                        LOGGER.error("Couldn't uninvite user", realmsServiceException);
                    }

                    this.serverData.players.remove(this.playerIndex);
                    this.playerIndex = -1;
                    this.updateButtonStates();
                }

                this.stateChanged = true;
                this.minecraft.setScreen(this);
            }, QUESTION_TITLE, Component.translatable("mco.configure.world.uninvite.player", playerInfo.getName()));
            this.minecraft.setScreen(realmsConfirmScreen);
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
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.invitedObjectSelectionList.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 17, -1);
        int i = row(12) + 20;
        guiGraphics.setColor(0.25F, 0.25F, 0.25F, 1.0F);
        guiGraphics.blit(OPTIONS_BACKGROUND, 0, i, 0.0F, 0.0F, this.width, this.height - i, 32, 32);
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        String string = this.serverData.players != null ? Integer.toString(this.serverData.players.size()) : "0";
        guiGraphics.drawString(this.font, Component.translatable("mco.configure.world.invited.number", string), this.column1X, row(0), -6250336, false);
    }

    @Environment(EnvType.CLIENT)
    class Entry extends ObjectSelectionList.Entry<RealmsPlayerScreen.Entry> {
        private static final int X_OFFSET = 3;
        private static final int Y_PADDING = 1;
        private static final int BUTTON_WIDTH = 8;
        private static final int BUTTON_HEIGHT = 7;
        private static final WidgetSprites REMOVE_BUTTON_SPRITES = new WidgetSprites(
            new ResourceLocation("player_list/remove_player"), new ResourceLocation("player_list/remove_player_highlighted")
        );
        private static final WidgetSprites MAKE_OP_BUTTON_SPRITES = new WidgetSprites(
            new ResourceLocation("player_list/make_operator"), new ResourceLocation("player_list/make_operator_highlighted")
        );
        private static final WidgetSprites REMOVE_OP_BUTTON_SPRITES = new WidgetSprites(
            new ResourceLocation("player_list/remove_operator"), new ResourceLocation("player_list/remove_operator_highlighted")
        );
        private final PlayerInfo playerInfo;
        private final List<AbstractWidget> children = new ArrayList<>();
        private final ImageButton removeButton;
        private final ImageButton makeOpButton;
        private final ImageButton removeOpButton;

        public Entry(PlayerInfo playerInfo) {
            this.playerInfo = playerInfo;
            int i = RealmsPlayerScreen.this.serverData.players.indexOf(this.playerInfo);
            int j = RealmsPlayerScreen.this.invitedObjectSelectionList.getRowRight() - 16 - 9;
            int k = RealmsPlayerScreen.this.invitedObjectSelectionList.getRowTop(i) + 1;
            this.removeButton = new ImageButton(j, k, 8, 7, REMOVE_BUTTON_SPRITES, button -> RealmsPlayerScreen.this.uninvite(i), CommonComponents.EMPTY);
            this.removeButton.setTooltip(Tooltip.create(RealmsPlayerScreen.REMOVE_ENTRY_TOOLTIP));
            this.children.add(this.removeButton);
            j += 11;
            this.makeOpButton = new ImageButton(j, k, 8, 7, MAKE_OP_BUTTON_SPRITES, button -> RealmsPlayerScreen.this.op(i), CommonComponents.EMPTY);
            this.makeOpButton.setTooltip(Tooltip.create(RealmsPlayerScreen.NORMAL_USER_TOOLTIP));
            this.children.add(this.makeOpButton);
            this.removeOpButton = new ImageButton(j, k, 8, 7, REMOVE_OP_BUTTON_SPRITES, button -> RealmsPlayerScreen.this.deop(i), CommonComponents.EMPTY);
            this.removeOpButton.setTooltip(Tooltip.create(RealmsPlayerScreen.OP_TOOLTIP));
            this.children.add(this.removeOpButton);
            this.updateButtons();
        }

        public void updateButtons() {
            this.makeOpButton.visible = !this.playerInfo.isOperator();
            this.removeOpButton.visible = !this.makeOpButton.visible;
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
            if (!this.makeOpButton.mouseClicked(mouseX, mouseY, button)) {
                this.removeOpButton.mouseClicked(mouseX, mouseY, button);
            }

            this.removeButton.mouseClicked(mouseX, mouseY, button);
            return true;
        }

        @Override
        public void render(
            GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTick
        ) {
            int i;
            if (!this.playerInfo.getAccepted()) {
                i = -6250336;
            } else if (this.playerInfo.getOnline()) {
                i = 8388479;
            } else {
                i = -1;
            }

            RealmsUtil.renderPlayerFace(guiGraphics, RealmsPlayerScreen.this.column1X + 2 + 2, top + 1, 8, this.playerInfo.getUuid());
            guiGraphics.drawString(RealmsPlayerScreen.this.font, this.playerInfo.getName(), RealmsPlayerScreen.this.column1X + 3 + 12, top + 1, i, false);
            this.children.forEach(abstractWidget -> {
                abstractWidget.setY(top + 1);
                abstractWidget.render(guiGraphics, mouseX, mouseY, partialTick);
            });
        }

        @Override
        public Component getNarration() {
            return Component.translatable("narrator.select", this.playerInfo.getName());
        }
    }

    @Environment(EnvType.CLIENT)
    class InvitedObjectSelectionList extends RealmsObjectSelectionList<RealmsPlayerScreen.Entry> {
        public InvitedObjectSelectionList() {
            super(RealmsPlayerScreen.this.columnWidth + 10, RealmsPlayerScreen.row(12) + 20, RealmsPlayerScreen.row(1), RealmsPlayerScreen.row(12) + 20, 13);
        }

        public void updateButtons() {
            if (RealmsPlayerScreen.this.playerIndex != -1) {
                this.getEntry(RealmsPlayerScreen.this.playerIndex).updateButtons();
            }
        }

        public void addEntry(PlayerInfo playerInfo) {
            this.addEntry(RealmsPlayerScreen.this.new Entry(playerInfo));
        }

        @Override
        public int getRowWidth() {
            return (int)(this.width * 1.0);
        }

        @Override
        public void selectItem(int index) {
            super.selectItem(index);
            this.selectInviteListItem(index);
        }

        public void selectInviteListItem(int index) {
            RealmsPlayerScreen.this.playerIndex = index;
            RealmsPlayerScreen.this.updateButtonStates();
        }

        public void setSelected(@Nullable RealmsPlayerScreen.Entry selected) {
            super.setSelected(selected);
            RealmsPlayerScreen.this.playerIndex = this.children().indexOf(selected);
            RealmsPlayerScreen.this.updateButtonStates();
        }

        @Override
        public int getScrollbarPosition() {
            return RealmsPlayerScreen.this.column1X + this.width - 5;
        }

        @Override
        public int getMaxPosition() {
            return this.getItemCount() * 13;
        }
    }
}

