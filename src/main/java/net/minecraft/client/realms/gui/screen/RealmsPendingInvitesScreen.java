package net.minecraft.client.realms.gui.screen;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.screen.ButtonTextures;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.ElementListWidget;
import net.minecraft.client.gui.widget.TextIconButtonWidget;
import net.minecraft.client.gui.widget.TextWidget;
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsPeriodicCheckers;
import net.minecraft.client.realms.dto.PendingInvite;
import net.minecraft.client.realms.exception.RealmsServiceException;
import net.minecraft.client.realms.util.RealmsUtil;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsPendingInvitesScreen extends RealmsScreen {
    static final Logger LOGGER = LogUtils.getLogger();
    private static final Text NO_PENDING_TEXT = Text.translatable("mco.invites.nopending");
    private final Screen parent;
    private final CompletableFuture<List<PendingInvite>> pendingInvites = CompletableFuture.supplyAsync(() -> {
        try {
            return RealmsClient.create().pendingInvites().pendingInvites;
        } catch (RealmsServiceException realmsServiceException) {
            LOGGER.error("Couldn't list invites", realmsServiceException);
            return List.of();
        }
    }, Util.getIoWorkerExecutor());
    final ThreePartsLayoutWidget field_62085 = new ThreePartsLayoutWidget(this);
    @Nullable
    RealmsPendingInvitesScreen.PendingInvitationSelectionList pendingInvitationSelectionList;

    public RealmsPendingInvitesScreen(Screen screen, Text title) {
        super(title);
        this.parent = screen;
    }

    @Override
    public void init() {
        RealmsMainScreen.resetPendingInvitesCount();
        this.field_62085.addHeader(this.title, this.textRenderer);
        this.pendingInvitationSelectionList = this.field_62085.addBody(new RealmsPendingInvitesScreen.PendingInvitationSelectionList(this.client));
        this.pendingInvites
            .thenAcceptAsync(
                pendingInvites -> {
                    List<RealmsPendingInvitesScreen.PendingInvitationSelectionListEntry> list = pendingInvites.stream()
                        .map(invite -> new RealmsPendingInvitesScreen.PendingInvitationSelectionListEntry(invite))
                        .toList();
                    this.pendingInvitationSelectionList.replaceEntries(list);
                    if (list.isEmpty()) {
                        this.client.getNarratorManager().narrateSystemMessage(NO_PENDING_TEXT);
                    }
                },
                this.executor
            );
        this.field_62085.addFooter(ButtonWidget.builder(ScreenTexts.DONE, buttonWidget -> this.close()).width(200).build());
        this.field_62085.forEachChild(element -> {
            ClickableWidget var10000 = this.addDrawableChild(element);
        });
        this.refreshWidgetPositions();
    }

    @Override
    protected void refreshWidgetPositions() {
        this.field_62085.refreshPositions();
        if (this.pendingInvitationSelectionList != null) {
            this.pendingInvitationSelectionList.position(this.width, this.field_62085);
        }
    }

    @Override
    public void close() {
        this.client.setScreen(this.parent);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        super.render(context, mouseX, mouseY, deltaTicks);
        if (this.pendingInvites.isDone() && this.pendingInvitationSelectionList.isEmpty()) {
            context.drawCenteredTextWithShadow(this.textRenderer, NO_PENDING_TEXT, this.width / 2, this.height / 2 - 20, Colors.WHITE);
        }
    }

    @Environment(EnvType.CLIENT)
    class PendingInvitationSelectionList extends ElementListWidget<RealmsPendingInvitesScreen.PendingInvitationSelectionListEntry> {
        public static final int field_62098 = 36;

        public PendingInvitationSelectionList(final MinecraftClient minecraftClient) {
            super(
                minecraftClient,
                RealmsPendingInvitesScreen.this.width,
                RealmsPendingInvitesScreen.this.field_62085.getContentHeight(),
                RealmsPendingInvitesScreen.this.field_62085.getHeaderHeight(),
                36
            );
        }

        @Override
        public int getRowWidth() {
            return 280;
        }

        public boolean isEmpty() {
            return this.getEntryCount() == 0;
        }

        public void remove(RealmsPendingInvitesScreen.PendingInvitationSelectionListEntry invitation) {
            this.removeEntry(invitation);
        }
    }

    @Environment(EnvType.CLIENT)
    class PendingInvitationSelectionListEntry extends ElementListWidget.Entry<RealmsPendingInvitesScreen.PendingInvitationSelectionListEntry> {
        private static final Text field_62086 = Text.translatable("mco.invites.button.accept");
        private static final Text field_62087 = Text.translatable("mco.invites.button.reject");
        private static final ButtonTextures field_62088 = new ButtonTextures(
            Identifier.ofVanilla("pending_invite/accept"), Identifier.ofVanilla("pending_invite/accept_highlighted")
        );
        private static final ButtonTextures field_62089 = new ButtonTextures(
            Identifier.ofVanilla("pending_invite/reject"), Identifier.ofVanilla("pending_invite/reject_highlighted")
        );
        private static final int field_62090 = 18;
        private static final int field_62091 = 21;
        private static final int field_32123 = 38;
        private final PendingInvite mPendingInvite;
        private final List<ClickableWidget> field_62092 = new ArrayList<>();
        private final TextIconButtonWidget field_62093;
        private final TextIconButtonWidget field_62094;
        private final TextWidget field_62095;
        private final TextWidget field_62096;
        private final TextWidget field_62097;

        PendingInvitationSelectionListEntry(final PendingInvite pendingInvite) {
            this.mPendingInvite = pendingInvite;
            int i = RealmsPendingInvitesScreen.this.pendingInvitationSelectionList.getRowWidth() - 32 - 32 - 42;
            this.field_62095 = new TextWidget(Text.literal(pendingInvite.worldName), RealmsPendingInvitesScreen.this.textRenderer)
                .method_73396(i)
                .setTextColor(-1);
            this.field_62096 = new TextWidget(Text.literal(pendingInvite.worldOwnerName), RealmsPendingInvitesScreen.this.textRenderer)
                .method_73396(i)
                .setTextColor(-6250336);
            this.field_62097 = new TextWidget(RealmsUtil.convertToAgePresentation(pendingInvite.date), RealmsPendingInvitesScreen.this.textRenderer)
                .method_73396(i)
                .setTextColor(-6250336);
            ButtonWidget.NarrationSupplier narrationSupplier = this.method_73344(pendingInvite);
            this.field_62093 = TextIconButtonWidget.builder(field_62086, buttonWidget -> this.method_73350(true), false)
                .method_73394(field_62088, 18, 18)
                .dimension(21, 21)
                .narration(narrationSupplier)
                .method_73393()
                .build();
            this.field_62094 = TextIconButtonWidget.builder(field_62087, buttonWidget -> this.method_73350(false), false)
                .method_73394(field_62089, 18, 18)
                .dimension(21, 21)
                .narration(narrationSupplier)
                .method_73393()
                .build();
            this.field_62092.addAll(List.of(this.field_62093, this.field_62094));
        }

        private ButtonWidget.NarrationSupplier method_73344(PendingInvite pendingInvite) {
            return supplier -> {
                MutableText mutableText = ScreenTexts.joinSentences(
                    supplier.get(),
                    Text.literal(pendingInvite.worldName),
                    Text.literal(pendingInvite.worldOwnerName),
                    RealmsUtil.convertToAgePresentation(pendingInvite.date)
                );
                return Text.translatable("narrator.select", mutableText);
            };
        }

        @Override
        public List<? extends Element> children() {
            return this.field_62092;
        }

        @Override
        public List<? extends Selectable> selectableChildren() {
            return this.field_62092;
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, boolean hovered, float deltaTicks) {
            int i = this.getContentX();
            int j = this.getContentY();
            int k = i + 38;
            RealmsUtil.drawPlayerHead(context, i, j, 32, this.mPendingInvite.worldOwnerUuid);
            this.field_62095.setPosition(k, j + 1);
            this.field_62095.renderWidget(context, mouseX, mouseY, i);
            this.field_62096.setPosition(k, j + 12);
            this.field_62096.renderWidget(context, mouseX, mouseY, i);
            this.field_62097.setPosition(k, j + 24);
            this.field_62097.renderWidget(context, mouseX, mouseY, i);
            int l = j + this.getContentHeight() / 2 - 10;
            this.field_62093.setPosition(i + this.getContentWidth() - 16 - 42, l);
            this.field_62093.render(context, mouseX, mouseY, deltaTicks);
            this.field_62094.setPosition(i + this.getContentWidth() - 8 - 21, l);
            this.field_62094.render(context, mouseX, mouseY, deltaTicks);
        }

        private void method_73350(boolean bl) {
            String string = this.mPendingInvite.invitationId;
            CompletableFuture.<Boolean>supplyAsync(() -> {
                try {
                    RealmsClient realmsClient = RealmsClient.create();
                    if (bl) {
                        realmsClient.acceptInvitation(string);
                    } else {
                        realmsClient.rejectInvitation(string);
                    }

                    return true;
                } catch (RealmsServiceException realmsServiceException) {
                    RealmsPendingInvitesScreen.LOGGER.error("Couldn't handle invite", realmsServiceException);
                    return false;
                }
            }, Util.getIoWorkerExecutor()).thenAcceptAsync(boolean_ -> {
                if (boolean_) {
                    RealmsPendingInvitesScreen.this.pendingInvitationSelectionList.remove(this);
                    RealmsPeriodicCheckers realmsPeriodicCheckers = RealmsPendingInvitesScreen.this.client.getRealmsPeriodicCheckers();
                    if (bl) {
                        realmsPeriodicCheckers.serverList.reset();
                    }

                    realmsPeriodicCheckers.pendingInvitesCount.reset();
                }
            }, RealmsPendingInvitesScreen.this.executor);
        }
    }
}

