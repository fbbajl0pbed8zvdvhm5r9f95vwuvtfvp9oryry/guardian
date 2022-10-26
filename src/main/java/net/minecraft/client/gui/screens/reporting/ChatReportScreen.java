package net.minecraft.client.gui.screens.reporting;

import com.mojang.authlib.minecraft.report.AbuseReportLimits;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.GenericWaitingScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.WarningScreen;
import net.minecraft.client.multiplayer.chat.report.ChatReportBuilder;
import net.minecraft.client.multiplayer.chat.report.ReportReason;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ThrowingComponent;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class ChatReportScreen extends Screen {
    private static final int BUTTON_WIDTH = 120;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_MARGIN = 20;
    private static final int BUTTON_MARGIN_HALF = 10;
    private static final int LABEL_HEIGHT = 25;
    private static final int SCREEN_WIDTH = 280;
    private static final int SCREEN_HEIGHT = 300;
    private static final Component OBSERVED_WHAT_LABEL = Component.translatable("gui.chatReport.observed_what");
    private static final Component SELECT_REASON = Component.translatable("gui.chatReport.select_reason");
    private static final Component MORE_COMMENTS_LABEL = Component.translatable("gui.chatReport.more_comments");
    private static final Component DESCRIBE_PLACEHOLDER = Component.translatable("gui.chatReport.describe");
    private static final Component REPORT_SENT_MESSAGE = Component.translatable("gui.chatReport.report_sent_msg");
    private static final Component SELECT_CHAT_MESSAGE = Component.translatable("gui.chatReport.select_chat");
    private static final Component REPORT_SENDING_TITLE;
    private static final Component REPORT_SENT_TITLE;
    private static final Component REPORT_ERROR_TITLE;
    private static final Component REPORT_SEND_GENERIC_ERROR;
    private static final Logger LOGGER;
    @Nullable
    final Screen lastScreen;
    private final ReportingContext reportingContext;
    @Nullable
    private MultiLineLabel reasonDescriptionLabel;
    @Nullable
    private MultiLineEditBox commentBox;
    private Button sendButton;
    private ChatReportBuilder reportBuilder;
    @Nullable
    ChatReportBuilder.CannotBuildReason cannotBuildReason;

    private ChatReportScreen(@Nullable Screen screen, ReportingContext reportingContext, ChatReportBuilder chatReportBuilder) {
        super(Component.translatable("gui.chatReport.title"));
        this.lastScreen = screen;
        this.reportingContext = reportingContext;
        this.reportBuilder = chatReportBuilder;
    }

    public ChatReportScreen(@Nullable Screen screen, ReportingContext reportingContext, UUID uUID) {
        this(screen, reportingContext, new ChatReportBuilder(uUID, reportingContext.sender().reportLimits()));
    }

    public ChatReportScreen(@Nullable Screen screen, ReportingContext reportingContext, ChatReportBuilder.ChatReport chatReport) {
        this(screen, reportingContext, new ChatReportBuilder(chatReport, reportingContext.sender().reportLimits()));
    }

    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        AbuseReportLimits abuseReportLimits = this.reportingContext.sender().reportLimits();
        int i = this.width / 2;
        ReportReason reportReason = this.reportBuilder.reason();
        if (reportReason != null) {
            this.reasonDescriptionLabel = MultiLineLabel.create(this.font, reportReason.description(), 280);
        } else {
            this.reasonDescriptionLabel = null;
        }

        IntSet intSet = this.reportBuilder.reportedMessages();
        Object component2;
        if (intSet.isEmpty()) {
            component2 = SELECT_CHAT_MESSAGE;
        } else {
            component2 = Component.translatable("gui.chatReport.selected_chat", intSet.size());
        }

        this.addRenderableWidget(Button.builder((Component)component2, (button) -> {
            this.minecraft.setScreen(new ChatSelectionScreen(this, this.reportingContext, this.reportBuilder, (chatReportBuilder) -> {
                this.reportBuilder = chatReportBuilder;
                this.onReportChanged();
            }));
        }).bounds(this.contentLeft(), this.selectChatTop(), 280, 20).build());
        Component component3 = (Component)Util.mapNullable(reportReason, ReportReason::title, SELECT_REASON);
        this.addRenderableWidget(Button.builder(component3, (button) -> {
            this.minecraft.setScreen(new ReportReasonSelectionScreen(this, this.reportBuilder.reason(), (reportReason) -> {
                this.reportBuilder.setReason(reportReason);
                this.onReportChanged();
            }));
        }).bounds(this.contentLeft(), this.selectInfoTop(), 280, 20).build());
        this.commentBox = (MultiLineEditBox)this.addRenderableWidget(new MultiLineEditBox(this.minecraft.font, this.contentLeft(), this.commentBoxTop(), 280, this.commentBoxBottom() - this.commentBoxTop(), DESCRIBE_PLACEHOLDER, Component.translatable("gui.chatReport.comments")));
        this.commentBox.setValue(this.reportBuilder.comments());
        this.commentBox.setCharacterLimit(abuseReportLimits.maxOpinionCommentsLength());
        this.commentBox.setValueListener((string) -> {
            this.reportBuilder.setComments(string);
            this.onReportChanged();
        });
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_BACK, (button) -> {
            this.onClose();
        }).bounds(i - 120, this.completeButtonTop(), 120, 20).build());
        this.sendButton = (Button)this.addRenderableWidget(Button.builder(Component.translatable("gui.chatReport.send"), (button) -> {
            this.sendReport();
        }).bounds(i + 10, this.completeButtonTop(), 120, 20).tooltip(new SubmitButtonTooltip()).build());
        this.onReportChanged();
    }

    private void onReportChanged() {
        this.cannotBuildReason = this.reportBuilder.checkBuildable();
        this.sendButton.active = this.cannotBuildReason == null;
    }

    private void sendReport() {
        this.reportBuilder.build(this.reportingContext).ifLeft((result) -> {
            CompletableFuture<?> completableFuture = this.reportingContext.sender().send(result.id(), result.report());
            this.minecraft.setScreen(GenericWaitingScreen.createWaiting(REPORT_SENDING_TITLE, CommonComponents.GUI_CANCEL, () -> {
                this.minecraft.setScreen(this);
                completableFuture.cancel(true);
            }));
            completableFuture.handleAsync((object, throwable) -> {
                if (throwable == null) {
                    this.onReportSendSuccess();
                } else {
                    if (throwable instanceof CancellationException) {
                        return null;
                    }

                    this.onReportSendError(throwable);
                }

                return null;
            }, this.minecraft);
        }).ifRight((cannotBuildReason) -> {
            this.displayReportSendError(cannotBuildReason.message());
        });
    }

    private void onReportSendSuccess() {
        this.clearDraft();
        this.minecraft.setScreen(GenericWaitingScreen.createCompleted(REPORT_SENT_TITLE, REPORT_SENT_MESSAGE, CommonComponents.GUI_DONE, () -> {
            this.minecraft.setScreen((Screen)null);
        }));
    }

    private void onReportSendError(Throwable throwable) {
        LOGGER.error("Encountered error while sending abuse report", throwable);
        Throwable var4 = throwable.getCause();
        Component component2;
        if (var4 instanceof ThrowingComponent throwingComponent) {
            component2 = throwingComponent.getComponent();
        } else {
            component2 = REPORT_SEND_GENERIC_ERROR;
        }

        this.displayReportSendError(component2);
    }

    private void displayReportSendError(Component component) {
        Component component2 = component.copy().withStyle(ChatFormatting.RED);
        this.minecraft.setScreen(GenericWaitingScreen.createCompleted(REPORT_ERROR_TITLE, component2, CommonComponents.GUI_BACK, () -> {
            this.minecraft.setScreen(this);
        }));
    }

    void saveDraft() {
        if (this.reportBuilder.hasContent()) {
            this.reportingContext.setChatReportDraft(this.reportBuilder.report().copy());
        }

    }

    void clearDraft() {
        this.reportingContext.setChatReportDraft((ChatReportBuilder.ChatReport)null);
    }

    public void render(PoseStack poseStack, int i, int j, float f) {
        int k = this.width / 2;
        RenderSystem.disableDepthTest();
        this.renderBackground(poseStack);
        drawCenteredString(poseStack, this.font, this.title, k, 10, 16777215);
        Font var10001 = this.font;
        Component var10002 = OBSERVED_WHAT_LABEL;
        int var10004 = this.selectChatTop();
        Objects.requireNonNull(this.font);
        drawCenteredString(poseStack, var10001, var10002, k, var10004 - 9 - 6, 16777215);
        int var10003;
        if (this.reasonDescriptionLabel != null) {
            MultiLineLabel var10000 = this.reasonDescriptionLabel;
            int var6 = this.contentLeft();
            var10003 = this.selectInfoTop() + 20 + 5;
            Objects.requireNonNull(this.font);
            var10000.renderLeftAligned(poseStack, var6, var10003, 9, 16777215);
        }

        var10001 = this.font;
        var10002 = MORE_COMMENTS_LABEL;
        var10003 = this.contentLeft();
        var10004 = this.commentBoxTop();
        Objects.requireNonNull(this.font);
        drawString(poseStack, var10001, var10002, var10003, var10004 - 9 - 6, 16777215);
        super.render(poseStack, i, j, f);
        RenderSystem.enableDepthTest();
    }

    public void tick() {
        this.commentBox.tick();
        super.tick();
    }

    public void onClose() {
        if (this.reportBuilder.hasContent()) {
            this.minecraft.setScreen(new DiscardReportWarningScreen());
        } else {
            this.minecraft.setScreen(this.lastScreen);
        }

    }

    public void removed() {
        this.saveDraft();
        super.removed();
    }

    public boolean mouseReleased(double d, double e, int i) {
        return super.mouseReleased(d, e, i) ? true : this.commentBox.mouseReleased(d, e, i);
    }

    private int contentLeft() {
        return this.width / 2 - 140;
    }

    private int contentRight() {
        return this.width / 2 + 140;
    }

    private int contentTop() {
        return Math.max((this.height - 300) / 2, 0);
    }

    private int contentBottom() {
        return Math.min((this.height + 300) / 2, this.height);
    }

    private int selectChatTop() {
        return this.contentTop() + 40;
    }

    private int selectInfoTop() {
        return this.selectChatTop() + 10 + 20;
    }

    private int commentBoxTop() {
        int i = this.selectInfoTop() + 20 + 25;
        if (this.reasonDescriptionLabel != null) {
            int var10001 = this.reasonDescriptionLabel.getLineCount() + 1;
            Objects.requireNonNull(this.font);
            i += var10001 * 9;
        }

        return i;
    }

    private int commentBoxBottom() {
        return this.completeButtonTop() - 20;
    }

    private int completeButtonTop() {
        return this.contentBottom() - 20 - 10;
    }

    static {
        REPORT_SENDING_TITLE = Component.translatable("gui.abuseReport.sending.title").withStyle(ChatFormatting.BOLD);
        REPORT_SENT_TITLE = Component.translatable("gui.abuseReport.sent.title").withStyle(ChatFormatting.BOLD);
        REPORT_ERROR_TITLE = Component.translatable("gui.abuseReport.error.title").withStyle(ChatFormatting.BOLD);
        REPORT_SEND_GENERIC_ERROR = Component.translatable("gui.abuseReport.send.generic_error");
        LOGGER = LogUtils.getLogger();
    }

    @Environment(EnvType.CLIENT)
    private class SubmitButtonTooltip implements Button.OnTooltip {
        SubmitButtonTooltip() {
        }

        public void onTooltip(Button button, PoseStack poseStack, int i, int j) {
            if (ChatReportScreen.this.cannotBuildReason != null) {
                Component component = ChatReportScreen.this.cannotBuildReason.message();
                ChatReportScreen.this.renderTooltip(poseStack, ChatReportScreen.this.font.split(component, Math.max(ChatReportScreen.this.width / 2 - 43, 170)), i, j);
            }

        }
    }

    @Environment(EnvType.CLIENT)
    private class DiscardReportWarningScreen extends WarningScreen {
        private static final Component TITLE;
        private static final Component MESSAGE;
        private static final Component RETURN;
        private static final Component DRAFT;
        private static final Component DISCARD;

        protected DiscardReportWarningScreen() {
            super(TITLE, MESSAGE, MESSAGE);
        }

        protected void initButtons(int i) {
            int j = true;
            this.addRenderableWidget(Button.builder(RETURN, (button) -> {
                this.onClose();
            }).bounds(this.width / 2 - 245, 100 + i, 150, 20).build());
            this.addRenderableWidget(Button.builder(DRAFT, (button) -> {
                ChatReportScreen.this.saveDraft();
                this.minecraft.setScreen(ChatReportScreen.this.lastScreen);
            }).bounds(this.width / 2 - 75, 100 + i, 150, 20).build());
            this.addRenderableWidget(Button.builder(DISCARD, (button) -> {
                ChatReportScreen.this.clearDraft();
                this.minecraft.setScreen(ChatReportScreen.this.lastScreen);
            }).bounds(this.width / 2 + 95, 100 + i, 150, 20).build());
        }

        public void onClose() {
            this.minecraft.setScreen(ChatReportScreen.this);
        }

        public boolean shouldCloseOnEsc() {
            return false;
        }

        protected void renderTitle(PoseStack poseStack) {
            drawString(poseStack, this.font, this.title, this.width / 2 - 155, 30, 16777215);
        }

        static {
            TITLE = Component.translatable("gui.chatReport.discard.title").withStyle(ChatFormatting.BOLD);
            MESSAGE = Component.translatable("gui.chatReport.discard.content");
            RETURN = Component.translatable("gui.chatReport.discard.return");
            DRAFT = Component.translatable("gui.chatReport.discard.draft");
            DISCARD = Component.translatable("gui.chatReport.discard.discard");
        }
    }
}

