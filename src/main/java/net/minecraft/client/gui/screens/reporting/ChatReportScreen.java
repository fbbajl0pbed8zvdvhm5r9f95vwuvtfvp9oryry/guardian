package net.minecraft.client.gui.screens.reporting;

import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.Objects;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Optionull;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.chat.report.ChatReport;
import net.minecraft.client.multiplayer.chat.report.Report;
import net.minecraft.client.multiplayer.chat.report.ReportReason;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class ChatReportScreen extends AbstractReportScreen<ChatReport.Builder> {
    private static final int BUTTON_WIDTH = 120;
    private static final Component TITLE = Component.translatable("gui.chatReport.title");
    private static final Component SELECT_CHAT_MESSAGE = Component.translatable("gui.chatReport.select_chat");
    private final LinearLayout layout;
    private MultiLineEditBox commentBox;
    private Button sendButton;
    private Button selectMessagesButton;
    private Button selectReasonButton;

    private ChatReportScreen(Screen screen, ReportingContext reportingContext, ChatReport.Builder builder) {
        super(TITLE, screen, reportingContext, builder);
        this.layout = LinearLayout.vertical().spacing(8);
    }

    public ChatReportScreen(Screen screen, ReportingContext reportingContext, UUID uUID) {
        this(screen, reportingContext, new ChatReport.Builder(uUID, reportingContext.sender().reportLimits()));
    }

    public ChatReportScreen(Screen screen, ReportingContext reportingContext, ChatReport chatReport) {
        this(screen, reportingContext, new ChatReport.Builder(chatReport, reportingContext.sender().reportLimits()));
    }

    protected void init() {
        this.layout.defaultCellSetting().alignHorizontallyCenter();
        this.layout.addChild(new StringWidget(this.title, this.font));
        this.selectMessagesButton = (Button)this.layout.addChild(Button.builder(SELECT_CHAT_MESSAGE, (button) -> {
            this.minecraft.setScreen(new ChatSelectionScreen(this, this.reportingContext, (ChatReport.Builder)this.reportBuilder, (builder) -> {
                this.reportBuilder = builder;
                this.onReportChanged();
            }));
        }).width(280).build());
        this.selectReasonButton = Button.builder(SELECT_REASON, (button) -> {
            this.minecraft.setScreen(new ReportReasonSelectionScreen(this, ((ChatReport.Builder)this.reportBuilder).reason(), (reportReason) -> {
                ((ChatReport.Builder)this.reportBuilder).setReason(reportReason);
                this.onReportChanged();
            }));
        }).width(280).build();
        this.layout.addChild(CommonLayouts.labeledElement(this.font, this.selectReasonButton, OBSERVED_WHAT_LABEL));
        Objects.requireNonNull(this.font);
        this.commentBox = this.createCommentBox(280, 9 * 8, (string) -> {
            ((ChatReport.Builder)this.reportBuilder).setComments(string);
            this.onReportChanged();
        });
        this.layout.addChild(CommonLayouts.labeledElement(this.font, this.commentBox, MORE_COMMENTS_LABEL, (layoutSettings) -> {
            layoutSettings.paddingBottom(12);
        }));
        LinearLayout linearLayout = (LinearLayout)this.layout.addChild(LinearLayout.horizontal().spacing(8));
        linearLayout.addChild(Button.builder(CommonComponents.GUI_BACK, (button) -> {
            this.onClose();
        }).width(120).build());
        this.sendButton = (Button)linearLayout.addChild(Button.builder(SEND_REPORT, (button) -> {
            this.sendReport();
        }).width(120).build());
        this.layout.visitWidgets((guiEventListener) -> {
            AbstractWidget var10000 = (AbstractWidget)this.addRenderableWidget(guiEventListener);
        });
        this.repositionElements();
        this.onReportChanged();
    }

    protected void repositionElements() {
        this.layout.arrangeElements();
        FrameLayout.centerInRectangle(this.layout, this.getRectangle());
    }

    private void onReportChanged() {
        IntSet intSet = ((ChatReport.Builder)this.reportBuilder).reportedMessages();
        if (intSet.isEmpty()) {
            this.selectMessagesButton.setMessage(SELECT_CHAT_MESSAGE);
        } else {
            this.selectMessagesButton.setMessage(Component.translatable("gui.chatReport.selected_chat", intSet.size()));
        }

        ReportReason reportReason = ((ChatReport.Builder)this.reportBuilder).reason();
        if (reportReason != null) {
            this.selectReasonButton.setMessage(reportReason.title());
        } else {
            this.selectReasonButton.setMessage(SELECT_REASON);
        }

        Report.CannotBuildReason cannotBuildReason = ((ChatReport.Builder)this.reportBuilder).checkBuildable();
        this.sendButton.active = cannotBuildReason == null;
        this.sendButton.setTooltip((Tooltip)Optionull.map(cannotBuildReason, Report.CannotBuildReason::tooltip));
    }

    public boolean mouseReleased(double d, double e, int i) {
        return super.mouseReleased(d, e, i) ? true : this.commentBox.mouseReleased(d, e, i);
    }
}

