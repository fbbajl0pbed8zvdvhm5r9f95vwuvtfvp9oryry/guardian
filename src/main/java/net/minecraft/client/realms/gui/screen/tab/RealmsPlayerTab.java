package net.minecraft.client.realms.gui.screen.tab;

import com.google.common.collect.ImmutableList;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.tab.GridScreenTab;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ElementListWidget;
import net.minecraft.client.gui.widget.GridWidget;
import net.minecraft.client.gui.widget.Positioner;
import net.minecraft.client.gui.widget.TextIconButtonWidget;
import net.minecraft.client.realms.dto.Ops;
import net.minecraft.client.realms.dto.PlayerInfo;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.client.realms.gui.screen.RealmsConfigureWorldScreen;
import net.minecraft.client.realms.gui.screen.RealmsConfirmScreen;
import net.minecraft.client.realms.gui.screen.RealmsInviteScreen;
import net.minecraft.client.realms.util.RealmsUtil;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
class RealmsPlayerTab extends GridScreenTab implements RealmsUpdatableTab {
    static final Logger LOGGER = LogUtils.getLogger();
    static final Text TITLE = Text.translatable("mco.configure.world.players.title");
    static final Text QUESTION_TEXT = Text.translatable("mco.question");
    private static final int field_49462 = 8;
    final RealmsConfigureWorldScreen screen;
    final MinecraftClient client;
    RealmsServer serverData;
    private final RealmsPlayerTab.InvitedObjectSelectionList playerList;

    RealmsPlayerTab(RealmsConfigureWorldScreen screen, MinecraftClient client, RealmsServer server) {
        super(TITLE);
        this.screen = screen;
        this.client = client;
        this.serverData = server;
        GridWidget.Adder adder = this.grid.setSpacing(8).createAdder(1);
        this.playerList = adder.add(
            new RealmsPlayerTab.InvitedObjectSelectionList(screen.width, this.getPlayerListHeight()), Positioner.create().alignTop().alignHorizontalCenter()
        );
        adder.add(
            ButtonWidget.builder(Text.translatable("mco.configure.world.buttons.invite"), button -> client.setScreen(new RealmsInviteScreen(screen, server)))
                .build(),
            Positioner.create().alignBottom().alignHorizontalCenter()
        );
        this.update(server);
    }

    public int getPlayerListHeight() {
        return this.screen.getContentHeight() - 20 - 16;
    }

    @Override
    public void refreshGrid(ScreenRect tabArea) {
        this.playerList.setDimensions(this.screen.width, this.getPlayerListHeight());
        super.refreshGrid(tabArea);
    }

    @Override
    public void update(RealmsServer server) {
        this.serverData = server;
        this.playerList.children().clear();

        for (PlayerInfo playerInfo : server.players) {
            this.playerList.children().add(new RealmsPlayerTab.InvitedObjectSelectionListEntry(playerInfo));
        }
    }

    @Environment(EnvType.CLIENT)
    class InvitedObjectSelectionList extends ElementListWidget<RealmsPlayerTab.InvitedObjectSelectionListEntry> {
        private static final int field_49472 = 36;

        public InvitedObjectSelectionList(final int width, final int height) {
            super(MinecraftClient.getInstance(), width, height, RealmsPlayerTab.this.screen.getHeaderHeight(), 36, (int)(9.0F * 1.5F));
        }

        @Override
        protected void renderHeader(DrawContext context, int x, int y) {
            String string = RealmsPlayerTab.this.serverData.players != null ? Integer.toString(RealmsPlayerTab.this.serverData.players.size()) : "0";
            Text text = Text.translatable("mco.configure.world.invited.number", string).formatted(Formatting.UNDERLINE);
            context.drawTextWithShadow(
                RealmsPlayerTab.this.screen.getTextRenderer(),
                text,
                x + this.getRowWidth() / 2 - RealmsPlayerTab.this.screen.getTextRenderer().getWidth(text) / 2,
                y,
                Colors.WHITE
            );
        }

        @Override
        protected void drawMenuListBackground(DrawContext context) {
        }

        @Override
        protected void drawHeaderAndFooterSeparators(DrawContext context) {
        }

        @Override
        public int getRowWidth() {
            return 300;
        }
    }

    @Environment(EnvType.CLIENT)
    class InvitedObjectSelectionListEntry extends ElementListWidget.Entry<RealmsPlayerTab.InvitedObjectSelectionListEntry> {
        protected static final int field_60252 = 32;
        private static final Text NORMAL_TOOLTIP_TEXT = Text.translatable("mco.configure.world.invites.normal.tooltip");
        private static final Text OPS_TOOLTIP_TEXT = Text.translatable("mco.configure.world.invites.ops.tooltip");
        private static final Text REMOVE_TOOLTIP_TEXT = Text.translatable("mco.configure.world.invites.remove.tooltip");
        private static final Identifier MAKE_OPERATOR_TEXTURE = Identifier.ofVanilla("player_list/make_operator");
        private static final Identifier REMOVE_OPERATOR_TEXTURE = Identifier.ofVanilla("player_list/remove_operator");
        private static final Identifier REMOVE_PLAYER_TEXTURE = Identifier.ofVanilla("player_list/remove_player");
        private static final int field_49470 = 8;
        private static final int field_49471 = 7;
        private final PlayerInfo playerInfo;
        private final ButtonWidget uninviteButton;
        private final ButtonWidget opButton;
        private final ButtonWidget deopButton;

        public InvitedObjectSelectionListEntry(final PlayerInfo playerInfo) {
            this.playerInfo = playerInfo;
            int i = RealmsPlayerTab.this.serverData.players.indexOf(this.playerInfo);
            this.opButton = TextIconButtonWidget.builder(NORMAL_TOOLTIP_TEXT, button -> this.op(i), false)
                .texture(MAKE_OPERATOR_TEXTURE, 8, 7)
                .width(16 + RealmsPlayerTab.this.screen.getTextRenderer().getWidth(NORMAL_TOOLTIP_TEXT))
                .narration(
                    textSupplier -> ScreenTexts.joinSentences(
                        Text.translatable("mco.invited.player.narration", playerInfo.getName()),
                        textSupplier.get(),
                        Text.translatable("narration.cycle_button.usage.focused", OPS_TOOLTIP_TEXT)
                    )
                )
                .build();
            this.deopButton = TextIconButtonWidget.builder(OPS_TOOLTIP_TEXT, button -> this.deop(i), false)
                .texture(REMOVE_OPERATOR_TEXTURE, 8, 7)
                .width(16 + RealmsPlayerTab.this.screen.getTextRenderer().getWidth(OPS_TOOLTIP_TEXT))
                .narration(
                    textSupplier -> ScreenTexts.joinSentences(
                        Text.translatable("mco.invited.player.narration", playerInfo.getName()),
                        textSupplier.get(),
                        Text.translatable("narration.cycle_button.usage.focused", NORMAL_TOOLTIP_TEXT)
                    )
                )
                .build();
            this.uninviteButton = TextIconButtonWidget.builder(REMOVE_TOOLTIP_TEXT, button -> this.uninvite(i), false)
                .texture(REMOVE_PLAYER_TEXTURE, 8, 7)
                .width(16 + RealmsPlayerTab.this.screen.getTextRenderer().getWidth(REMOVE_TOOLTIP_TEXT))
                .narration(
                    textSupplier -> ScreenTexts.joinSentences(Text.translatable("mco.invited.player.narration", playerInfo.getName()), textSupplier.get())
                )
                .build();
            this.refreshOpButtonsVisibility();
        }

        private void op(int index) {
            UUID uUID = RealmsPlayerTab.this.serverData.players.get(index).getUuid();
            RealmsUtil.<Ops>method_72217(
                    realmsClient -> realmsClient.op(RealmsPlayerTab.this.serverData.id, uUID),
                    realmsServiceException -> RealmsPlayerTab.LOGGER.error("Couldn't op the user", realmsServiceException)
                )
                .thenAcceptAsync(ops -> {
                    this.setOps(ops);
                    this.refreshOpButtonsVisibility();
                    this.setFocused(this.deopButton);
                }, RealmsPlayerTab.this.client);
        }

        private void deop(int index) {
            UUID uUID = RealmsPlayerTab.this.serverData.players.get(index).getUuid();
            RealmsUtil.<Ops>method_72217(
                    realmsClient -> realmsClient.deop(RealmsPlayerTab.this.serverData.id, uUID),
                    realmsServiceException -> RealmsPlayerTab.LOGGER.error("Couldn't deop the user", realmsServiceException)
                )
                .thenAcceptAsync(ops -> {
                    this.setOps(ops);
                    this.refreshOpButtonsVisibility();
                    this.setFocused(this.opButton);
                }, RealmsPlayerTab.this.client);
        }

        private void uninvite(int index) {
            if (index >= 0 && index < RealmsPlayerTab.this.serverData.players.size()) {
                PlayerInfo playerInfo = RealmsPlayerTab.this.serverData.players.get(index);
                RealmsConfirmScreen realmsConfirmScreen = new RealmsConfirmScreen(
                    confirmed -> {
                        if (confirmed) {
                            RealmsUtil.method_72216(
                                realmsClient -> realmsClient.uninvite(RealmsPlayerTab.this.serverData.id, playerInfo.getUuid()),
                                realmsServiceException -> RealmsPlayerTab.LOGGER.error("Couldn't uninvite user", realmsServiceException)
                            );
                            RealmsPlayerTab.this.serverData.players.remove(index);
                            RealmsPlayerTab.this.update(RealmsPlayerTab.this.serverData);
                        }

                        RealmsPlayerTab.this.client.setScreen(RealmsPlayerTab.this.screen);
                    },
                    RealmsPlayerTab.QUESTION_TEXT,
                    Text.translatable("mco.configure.world.uninvite.player", playerInfo.getName())
                );
                RealmsPlayerTab.this.client.setScreen(realmsConfirmScreen);
            }
        }

        private void setOps(Ops ops) {
            for (PlayerInfo playerInfo : RealmsPlayerTab.this.serverData.players) {
                playerInfo.setOperator(ops.ops.contains(playerInfo.getName()));
            }
        }

        private void refreshOpButtonsVisibility() {
            this.opButton.visible = !this.playerInfo.isOperator();
            this.deopButton.visible = !this.opButton.visible;
        }

        private ButtonWidget getOpButton() {
            return this.opButton.visible ? this.opButton : this.deopButton;
        }

        @Override
        public List<? extends Element> children() {
            return ImmutableList.of(this.getOpButton(), this.uninviteButton);
        }

        @Override
        public List<? extends Selectable> selectableChildren() {
            return ImmutableList.of(this.getOpButton(), this.uninviteButton);
        }

        @Override
        public void render(
            DrawContext context, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float tickProgress
        ) {
            int i;
            if (!this.playerInfo.isAccepted()) {
                i = -6250336;
            } else if (this.playerInfo.isOnline()) {
                i = -16711936;
            } else {
                i = Colors.WHITE;
            }

            int l = y + entryHeight / 2 - 16;
            RealmsUtil.drawPlayerHead(context, x, l, 32, this.playerInfo.getUuid());
            int m = y + entryHeight / 2 - 9 / 2;
            context.drawTextWithShadow(RealmsPlayerTab.this.screen.getTextRenderer(), this.playerInfo.getName(), x + 8 + 32, m, i);
            int n = y + entryHeight / 2 - 10;
            int o = x + entryWidth - this.uninviteButton.getWidth();
            this.uninviteButton.setPosition(o, n);
            this.uninviteButton.render(context, mouseX, mouseY, tickProgress);
            int p = o - this.getOpButton().getWidth() - 8;
            this.opButton.setPosition(p, n);
            this.opButton.render(context, mouseX, mouseY, tickProgress);
            this.deopButton.setPosition(p, n);
            this.deopButton.render(context, mouseX, mouseY, tickProgress);
        }
    }
}

