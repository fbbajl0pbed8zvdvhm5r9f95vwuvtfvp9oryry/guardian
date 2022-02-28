package com.mojang.realmsclient.gui.screens;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.Ops;
import com.mojang.realmsclient.dto.PlayerInfo;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.util.RealmsTextureManager;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.realms.RealmsObjectSelectionList;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsPlayerScreen extends RealmsScreen {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation OP_ICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/op_icon.png");
    private static final ResourceLocation USER_ICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/user_icon.png");
    private static final ResourceLocation CROSS_ICON_LOCATION = new ResourceLocation("realms", "textures/gui/realms/cross_player_icon.png");
    private static final ResourceLocation OPTIONS_BACKGROUND = new ResourceLocation("minecraft", "textures/gui/options_background.png");
    private static final Component NORMAL_USER_TOOLTIP = new TranslatableComponent("mco.configure.world.invites.normal.tooltip");
    private static final Component OP_TOOLTIP = new TranslatableComponent("mco.configure.world.invites.ops.tooltip");
    private static final Component REMOVE_ENTRY_TOOLTIP = new TranslatableComponent("mco.configure.world.invites.remove.tooltip");
    private static final Component INVITED_LABEL = new TranslatableComponent("mco.configure.world.invited");
    @Nullable
    private Component toolTip;
    private final RealmsConfigureWorldScreen lastScreen;
    final RealmsServer serverData;
    private RealmsPlayerScreen.InvitedObjectSelectionList invitedObjectSelectionList;
    int column1X;
    int columnWidth;
    private int column2X;
    private Button removeButton;
    private Button opdeopButton;
    private int selectedInvitedIndex = -1;
    private String selectedInvited;
    int player = -1;
    private boolean stateChanged;
    RealmsPlayerScreen.UserAction hoveredUserAction = RealmsPlayerScreen.UserAction.NONE;

    public RealmsPlayerScreen(RealmsConfigureWorldScreen lastScreen, RealmsServer serverData) {
        super(new TranslatableComponent("mco.configure.world.players.title"));
        this.lastScreen = lastScreen;
        this.serverData = serverData;
    }

    @Override
    public void init() {
        this.column1X = this.width / 2 - 160;
        this.columnWidth = 150;
        this.column2X = this.width / 2 + 12;
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.invitedObjectSelectionList = new RealmsPlayerScreen.InvitedObjectSelectionList();
        this.invitedObjectSelectionList.setLeftPos(this.column1X);
        this.addWidget(this.invitedObjectSelectionList);

        for (PlayerInfo playerInfo : this.serverData.players) {
            this.invitedObjectSelectionList.addEntry(playerInfo);
        }

        this.addRenderableWidget(
            new Button(
                this.column2X,
                row(1),
                this.columnWidth + 10,
                20,
                new TranslatableComponent("mco.configure.world.buttons.invite"),
                button -> this.minecraft.setScreen(new RealmsInviteScreen(this.lastScreen, this, this.serverData))
            )
        );
        this.removeButton = this.addRenderableWidget(
            new Button(
                this.column2X,
                row(7),
                this.columnWidth + 10,
                20,
                new TranslatableComponent("mco.configure.world.invites.remove.tooltip"),
                button -> this.uninvite(this.player)
            )
        );
        this.opdeopButton = this.addRenderableWidget(
            new Button(this.column2X, row(9), this.columnWidth + 10, 20, new TranslatableComponent("mco.configure.world.invites.ops.tooltip"), button -> {
                if (this.serverData.players.get(this.player).isOperator()) {
                    this.deop(this.player);
                } else {
                    this.op(this.player);
                }
            })
        );
        this.addRenderableWidget(
            new Button(
                this.column2X + this.columnWidth / 2 + 2,
                row(12),
                this.columnWidth / 2 + 10 - 2,
                20,
                CommonComponents.GUI_BACK,
                button -> this.backButtonClicked()
            )
        );
        this.updateButtonStates();
    }

    void updateButtonStates() {
        this.removeButton.visible = this.shouldRemoveAndOpdeopButtonBeVisible(this.player);
        this.opdeopButton.visible = this.shouldRemoveAndOpdeopButtonBeVisible(this.player);
    }

    private boolean shouldRemoveAndOpdeopButtonBeVisible(int i) {
        return i != -1;
    }

    @Override
    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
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
        this.updateButtonStates();
        RealmsClient realmsClient = RealmsClient.create();
        String string = this.serverData.players.get(index).getUuid();

        try {
            this.updateOps(realmsClient.op(this.serverData.id, string));
        } catch (RealmsServiceException realmsServiceException) {
            LOGGER.error("Couldn't op the user");
        }
    }

    void deop(int index) {
        this.updateButtonStates();
        RealmsClient realmsClient = RealmsClient.create();
        String string = this.serverData.players.get(index).getUuid();

        try {
            this.updateOps(realmsClient.deop(this.serverData.id, string));
        } catch (RealmsServiceException realmsServiceException) {
            LOGGER.error("Couldn't deop the user");
        }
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
            this.selectedInvited = playerInfo.getUuid();
            this.selectedInvitedIndex = index;
            RealmsConfirmScreen realmsConfirmScreen = new RealmsConfirmScreen(
                bl -> {
                    if (bl) {
                        RealmsClient realmsClient = RealmsClient.create();

                        try {
                            realmsClient.uninvite(this.serverData.id, this.selectedInvited);
                        } catch (RealmsServiceException realmsServiceException) {
                            LOGGER.error("Couldn't uninvite user");
                        }

                        this.deleteFromInvitedList(this.selectedInvitedIndex);
                        this.player = -1;
                        this.updateButtonStates();
                    }

                    this.stateChanged = true;
                    this.minecraft.setScreen(this);
                },
                new TextComponent("Question"),
                new TranslatableComponent("mco.configure.world.uninvite.question").append(" '").append(playerInfo.getName()).append("' ?")
            );
            this.minecraft.setScreen(realmsConfirmScreen);
        }
    }

    private void deleteFromInvitedList(int index) {
        this.serverData.players.remove(index);
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.toolTip = null;
        this.hoveredUserAction = RealmsPlayerScreen.UserAction.NONE;
        this.renderBackground(poseStack);
        if (this.invitedObjectSelectionList != null) {
            this.invitedObjectSelectionList.render(poseStack, mouseX, mouseY, partialTick);
        }

        drawCenteredString(poseStack, this.font, this.title, this.width / 2, 17, 16777215);
        int i = row(12) + 20;
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, OPTIONS_BACKGROUND);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        float f = 32.0F;
        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        bufferBuilder.vertex(0.0, this.height, 0.0).uv(0.0F, (this.height - i) / 32.0F + 0.0F).color(64, 64, 64, 255).endVertex();
        bufferBuilder.vertex(this.width, this.height, 0.0).uv(this.width / 32.0F, (this.height - i) / 32.0F + 0.0F).color(64, 64, 64, 255).endVertex();
        bufferBuilder.vertex(this.width, i, 0.0).uv(this.width / 32.0F, 0.0F).color(64, 64, 64, 255).endVertex();
        bufferBuilder.vertex(0.0, i, 0.0).uv(0.0F, 0.0F).color(64, 64, 64, 255).endVertex();
        tesselator.end();
        if (this.serverData != null && this.serverData.players != null) {
            this.font
                .draw(
                    poseStack,
                    new TextComponent("").append(INVITED_LABEL).append(" (").append(Integer.toString(this.serverData.players.size())).append(")"),
                    this.column1X,
                    row(0),
                    10526880
                );
        } else {
            this.font.draw(poseStack, INVITED_LABEL, this.column1X, row(0), 10526880);
        }

        super.render(poseStack, mouseX, mouseY, partialTick);
        if (this.serverData != null) {
            this.renderMousehoverTooltip(poseStack, this.toolTip, mouseX, mouseY);
        }
    }

    protected void renderMousehoverTooltip(PoseStack poseStack, @Nullable Component tooltip, int mouseX, int mouseY) {
        if (tooltip != null) {
            int i = mouseX + 12;
            int j = mouseY - 12;
            int k = this.font.width(tooltip);
            this.fillGradient(poseStack, i - 3, j - 3, i + k + 3, j + 8 + 3, -1073741824, -1073741824);
            this.font.drawShadow(poseStack, tooltip, i, j, 16777215);
        }
    }

    void drawRemoveIcon(PoseStack poseStack, int x, int y, int i, int j) {
        boolean bl = i >= x && i <= x + 9 && j >= y && j <= y + 9 && j < row(12) + 20 && j > row(1);
        RenderSystem.setShaderTexture(0, CROSS_ICON_LOCATION);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        float f = bl ? 7.0F : 0.0F;
        GuiComponent.blit(poseStack, x, y, 0.0F, f, 8, 7, 8, 14);
        if (bl) {
            this.toolTip = REMOVE_ENTRY_TOOLTIP;
            this.hoveredUserAction = RealmsPlayerScreen.UserAction.REMOVE;
        }
    }

    void drawOpped(PoseStack poseStack, int x, int y, int i, int j) {
        boolean bl = i >= x && i <= x + 9 && j >= y && j <= y + 9 && j < row(12) + 20 && j > row(1);
        RenderSystem.setShaderTexture(0, OP_ICON_LOCATION);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        float f = bl ? 8.0F : 0.0F;
        GuiComponent.blit(poseStack, x, y, 0.0F, f, 8, 8, 8, 16);
        if (bl) {
            this.toolTip = OP_TOOLTIP;
            this.hoveredUserAction = RealmsPlayerScreen.UserAction.TOGGLE_OP;
        }
    }

    void drawNormal(PoseStack poseStack, int x, int y, int i, int j) {
        boolean bl = i >= x && i <= x + 9 && j >= y && j <= y + 9 && j < row(12) + 20 && j > row(1);
        RenderSystem.setShaderTexture(0, USER_ICON_LOCATION);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        float f = bl ? 8.0F : 0.0F;
        GuiComponent.blit(poseStack, x, y, 0.0F, f, 8, 8, 8, 16);
        if (bl) {
            this.toolTip = NORMAL_USER_TOOLTIP;
            this.hoveredUserAction = RealmsPlayerScreen.UserAction.TOGGLE_OP;
        }
    }

    @Environment(EnvType.CLIENT)
    class Entry extends ObjectSelectionList.Entry<RealmsPlayerScreen.Entry> {
        private final PlayerInfo playerInfo;

        public Entry(PlayerInfo playerInfo) {
            this.playerInfo = playerInfo;
        }

        @Override
        public void render(
            PoseStack poseStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick
        ) {
            this.renderInvitedItem(poseStack, this.playerInfo, left, top, mouseX, mouseY);
        }

        private void renderInvitedItem(PoseStack poseStack, PlayerInfo playerInfo, int left, int top, int mouseX, int mouseY) {
            int i;
            if (!playerInfo.getAccepted()) {
                i = 10526880;
            } else if (playerInfo.getOnline()) {
                i = 8388479;
            } else {
                i = 16777215;
            }

            RealmsPlayerScreen.this.font.draw(poseStack, playerInfo.getName(), RealmsPlayerScreen.this.column1X + 3 + 12, top + 1, i);
            if (playerInfo.isOperator()) {
                RealmsPlayerScreen.this.drawOpped(
                    poseStack, RealmsPlayerScreen.this.column1X + RealmsPlayerScreen.this.columnWidth - 10, top + 1, mouseX, mouseY
                );
            } else {
                RealmsPlayerScreen.this.drawNormal(
                    poseStack, RealmsPlayerScreen.this.column1X + RealmsPlayerScreen.this.columnWidth - 10, top + 1, mouseX, mouseY
                );
            }

            RealmsPlayerScreen.this.drawRemoveIcon(
                poseStack, RealmsPlayerScreen.this.column1X + RealmsPlayerScreen.this.columnWidth - 22, top + 2, mouseX, mouseY
            );
            RealmsTextureManager.withBoundFace(playerInfo.getUuid(), () -> {
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                GuiComponent.blit(poseStack, RealmsPlayerScreen.this.column1X + 2 + 2, top + 1, 8, 8, 8.0F, 8.0F, 8, 8, 64, 64);
                GuiComponent.blit(poseStack, RealmsPlayerScreen.this.column1X + 2 + 2, top + 1, 8, 8, 40.0F, 8.0F, 8, 8, 64, 64);
            });
        }

        @Override
        public Component getNarration() {
            return new TranslatableComponent("narrator.select", this.playerInfo.getName());
        }
    }

    @Environment(EnvType.CLIENT)
    class InvitedObjectSelectionList extends RealmsObjectSelectionList<RealmsPlayerScreen.Entry> {
        public InvitedObjectSelectionList() {
            super(RealmsPlayerScreen.this.columnWidth + 10, RealmsPlayerScreen.row(12) + 20, RealmsPlayerScreen.row(1), RealmsPlayerScreen.row(12) + 20, 13);
        }

        public void addEntry(PlayerInfo playerInfo) {
            this.addEntry(RealmsPlayerScreen.this.new Entry(playerInfo));
        }

        @Override
        public int getRowWidth() {
            return (int)(this.width * 1.0);
        }

        @Override
        public boolean isFocused() {
            return RealmsPlayerScreen.this.getFocused() == this;
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (button == 0 && mouseX < this.getScrollbarPosition() && mouseY >= this.y0 && mouseY <= this.y1) {
                int i = RealmsPlayerScreen.this.column1X;
                int j = RealmsPlayerScreen.this.column1X + RealmsPlayerScreen.this.columnWidth;
                int k = (int)Math.floor(mouseY - this.y0) - this.headerHeight + (int)this.getScrollAmount() - 4;
                int l = k / this.itemHeight;
                if (mouseX >= i && mouseX <= j && l >= 0 && k >= 0 && l < this.getItemCount()) {
                    this.selectItem(l);
                    this.itemClicked(k, l, mouseX, mouseY, this.width);
                }

                return true;
            } else {
                return super.mouseClicked(mouseX, mouseY, button);
            }
        }

        @Override
        public void itemClicked(int i, int j, double d, double e, int k) {
            if (j >= 0
                && j <= RealmsPlayerScreen.this.serverData.players.size()
                && RealmsPlayerScreen.this.hoveredUserAction != RealmsPlayerScreen.UserAction.NONE) {
                if (RealmsPlayerScreen.this.hoveredUserAction == RealmsPlayerScreen.UserAction.TOGGLE_OP) {
                    if (RealmsPlayerScreen.this.serverData.players.get(j).isOperator()) {
                        RealmsPlayerScreen.this.deop(j);
                    } else {
                        RealmsPlayerScreen.this.op(j);
                    }
                } else if (RealmsPlayerScreen.this.hoveredUserAction == RealmsPlayerScreen.UserAction.REMOVE) {
                    RealmsPlayerScreen.this.uninvite(j);
                }
            }
        }

        @Override
        public void selectItem(int index) {
            super.selectItem(index);
            this.selectInviteListItem(index);
        }

        public void selectInviteListItem(int index) {
            RealmsPlayerScreen.this.player = index;
            RealmsPlayerScreen.this.updateButtonStates();
        }

        public void setSelected(@Nullable RealmsPlayerScreen.Entry selected) {
            super.setSelected(selected);
            RealmsPlayerScreen.this.player = this.children().indexOf(selected);
            RealmsPlayerScreen.this.updateButtonStates();
        }

        @Override
        public void renderBackground(PoseStack poseStack) {
            RealmsPlayerScreen.this.renderBackground(poseStack);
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

    @Environment(EnvType.CLIENT)
    enum UserAction {
        TOGGLE_OP,
        REMOVE,
        NONE;
    }
}

