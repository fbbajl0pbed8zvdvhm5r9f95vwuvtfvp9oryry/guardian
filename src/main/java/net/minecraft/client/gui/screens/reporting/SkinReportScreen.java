package net.minecraft.client.gui.screens.reporting;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Optionull;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.PlayerSkinWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.chat.report.Report;
import net.minecraft.client.multiplayer.chat.report.ReportReason;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.client.multiplayer.chat.report.SkinReport;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class SkinReportScreen extends AbstractReportScreen<SkinReport.Builder> {
    private static final int BUTTON_WIDTH = 120;
    private static final int SKIN_WIDTH = 85;
    private static final int FORM_WIDTH = 178;
    private static final Component TITLE = Component.translatable("gui.abuseReport.skin.title");
    private final LinearLayout layout;
    private MultiLineEditBox commentBox;
    private Button sendButton;
    private Button selectReasonButton;

    private SkinReportScreen(Screen screen, ReportingContext reportingContext, SkinReport.Builder builder) {
        super(TITLE, screen, reportingContext, builder);
        this.layout = LinearLayout.vertical().spacing(8);
    }

    public SkinReportScreen(Screen screen, ReportingContext reportingContext, UUID uUID, Supplier<PlayerSkin> supplier) {
        this(screen, reportingContext, new SkinReport.Builder(uUID, supplier, reportingContext.sender().reportLimits()));
    }

    public SkinReportScreen(Screen screen, ReportingContext reportingContext, SkinReport skinReport) {
        this(screen, reportingContext, new SkinReport.Builder(skinReport, reportingContext.sender().reportLimits()));
    }

    protected void init() {
        this.layout.defaultCellSetting().alignHorizontallyCenter();
        this.layout.addChild(new StringWidget(this.title, this.font));
        LinearLayout linearLayout = (LinearLayout)this.layout.addChild(LinearLayout.horizontal().spacing(8));
        linearLayout.defaultCellSetting().alignVerticallyMiddle();
        linearLayout.addChild(new PlayerSkinWidget(85, 120, this.minecraft.getEntityModels(), ((SkinReport)((SkinReport.Builder)this.reportBuilder).report()).getSkinGetter()));
        LinearLayout linearLayout2 = (LinearLayout)linearLayout.addChild(LinearLayout.vertical().spacing(8));
        this.selectReasonButton = Button.builder(SELECT_REASON, (button) -> {
            this.minecraft.setScreen(new ReportReasonSelectionScreen(this, ((SkinReport.Builder)this.reportBuilder).reason(), (reportReason) -> {
                ((SkinReport.Builder)this.reportBuilder).setReason(reportReason);
                this.onReportChanged();
            }));
        }).width(178).build();
        linearLayout2.addChild(CommonLayouts.labeledElement(this.font, this.selectReasonButton, OBSERVED_WHAT_LABEL));
        Objects.requireNonNull(this.font);
        this.commentBox = this.createCommentBox(178, 9 * 8, (string) -> {
            ((SkinReport.Builder)this.reportBuilder).setComments(string);
            this.onReportChanged();
        });
        linearLayout2.addChild(CommonLayouts.labeledElement(this.font, this.commentBox, MORE_COMMENTS_LABEL, (layoutSettings) -> {
            layoutSettings.paddingBottom(12);
        }));
        LinearLayout linearLayout3 = (LinearLayout)this.layout.addChild(LinearLayout.horizontal().spacing(8));
        linearLayout3.addChild(Button.builder(CommonComponents.GUI_BACK, (button) -> {
            this.onClose();
        }).width(120).build());
        this.sendButton = (Button)linearLayout3.addChild(Button.builder(SEND_REPORT, (button) -> {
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
        ReportReason reportReason = ((SkinReport.Builder)this.reportBuilder).reason();
        if (reportReason != null) {
            this.selectReasonButton.setMessage(reportReason.title());
        } else {
            this.selectReasonButton.setMessage(SELECT_REASON);
        }

        Report.CannotBuildReason cannotBuildReason = ((SkinReport.Builder)this.reportBuilder).checkBuildable();
        this.sendButton.active = cannotBuildReason == null;
        this.sendButton.setTooltip((Tooltip)Optionull.map(cannotBuildReason, Report.CannotBuildReason::tooltip));
    }

    public boolean mouseReleased(double d, double e, int i) {
        return super.mouseReleased(d, e, i) ? true : this.commentBox.mouseReleased(d, e, i);
    }
}

