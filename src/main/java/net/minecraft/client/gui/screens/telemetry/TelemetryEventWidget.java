package net.minecraft.client.gui.screens.telemetry;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.DoubleConsumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractScrollWidget;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.telemetry.TelemetryEventType;
import net.minecraft.client.telemetry.TelemetryProperty;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

@Environment(EnvType.CLIENT)
public class TelemetryEventWidget extends AbstractScrollWidget {
    private static final int HEADER_HORIZONTAL_PADDING = 32;
    private static final String TELEMETRY_REQUIRED_TRANSLATION_KEY = "telemetry.event.required";
    private static final String TELEMETRY_OPTIONAL_TRANSLATION_KEY = "telemetry.event.optional";
    private static final Component PROPERTY_TITLE = Component.translatable("telemetry_info.property_title").withStyle(ChatFormatting.UNDERLINE);
    private final Font font;
    private TelemetryEventWidget.Content content;
    @Nullable
    private DoubleConsumer onScrolledListener;

    public TelemetryEventWidget(int x, int y, int width, int height, Font font) {
        super(x, y, width, height, Component.empty());
        this.font = font;
        this.content = this.buildContent(Minecraft.getInstance().telemetryOptInExtra());
    }

    public void onOptInChanged(boolean optIn) {
        this.content = this.buildContent(optIn);
        this.setScrollAmount(this.scrollAmount());
    }

    private TelemetryEventWidget.Content buildContent(boolean optIn) {
        TelemetryEventWidget.ContentBuilder contentBuilder = new TelemetryEventWidget.ContentBuilder(this.containerWidth());
        List<TelemetryEventType> list = new ArrayList<>(TelemetryEventType.values());
        list.sort(Comparator.comparing(TelemetryEventType::isOptIn));
        if (!optIn) {
            list.removeIf(TelemetryEventType::isOptIn);
        }

        for (int i = 0; i < list.size(); i++) {
            TelemetryEventType telemetryEventType = list.get(i);
            this.addEventType(contentBuilder, telemetryEventType);
            if (i < list.size() - 1) {
                contentBuilder.addSpacer(9);
            }
        }

        return contentBuilder.build();
    }

    public void setOnScrolledListener(@Nullable DoubleConsumer onScrolledListener) {
        this.onScrolledListener = onScrolledListener;
    }

    @Override
    protected void setScrollAmount(double scrollAmount) {
        super.setScrollAmount(scrollAmount);
        if (this.onScrolledListener != null) {
            this.onScrolledListener.accept(this.scrollAmount());
        }
    }

    @Override
    protected int getInnerHeight() {
        return this.content.container().getHeight();
    }

    @Override
    protected boolean scrollbarVisible() {
        return this.getInnerHeight() > this.height;
    }

    @Override
    protected double scrollRate() {
        return 9.0;
    }

    @Override
    protected void renderContents(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        int i = this.getY() + this.innerPadding();
        int j = this.getX() + this.innerPadding();
        poseStack.pushPose();
        poseStack.translate(j, i, 0.0);
        this.content.container().visitWidgets(abstractWidget -> abstractWidget.render(poseStack, mouseX, mouseY, partialTick));
        poseStack.popPose();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        narrationElementOutput.add(NarratedElementType.TITLE, this.content.narration());
    }

    private void addEventType(TelemetryEventWidget.ContentBuilder contentBuilder, TelemetryEventType eventType) {
        String string = eventType.isOptIn() ? "telemetry.event.optional" : "telemetry.event.required";
        contentBuilder.addHeader(this.font, Component.translatable(string, eventType.title()));
        contentBuilder.addHeader(this.font, eventType.description().withStyle(ChatFormatting.GRAY));
        contentBuilder.addSpacer(9 / 2);
        contentBuilder.addLine(this.font, PROPERTY_TITLE, 2);
        this.addEventTypeProperties(eventType, contentBuilder);
    }

    private void addEventTypeProperties(TelemetryEventType eventType, TelemetryEventWidget.ContentBuilder contentBuilder) {
        for (TelemetryProperty<?> telemetryProperty : eventType.properties()) {
            contentBuilder.addLine(this.font, telemetryProperty.title());
        }
    }

    private int containerWidth() {
        return this.width - this.totalInnerPadding();
    }

    @Environment(EnvType.CLIENT)
    record Content(GridLayout container, Component narration) {
    }

    @Environment(EnvType.CLIENT)
    static class ContentBuilder {
        private final int width;
        private final GridLayout grid;
        private final GridLayout.RowHelper helper;
        private final LayoutSettings alignHeader;
        private final MutableComponent narration = Component.empty();

        public ContentBuilder(int width) {
            this.width = width;
            this.grid = new GridLayout();
            this.grid.defaultCellSetting().alignHorizontallyLeft();
            this.helper = this.grid.createRowHelper(1);
            this.helper.addChild(SpacerElement.width(width));
            this.alignHeader = this.helper.newCellSettings().alignHorizontallyCenter().paddingHorizontal(32);
        }

        public void addLine(Font font, Component message) {
            this.addLine(font, message, 0);
        }

        public void addLine(Font font, Component message, int padding) {
            this.helper.addChild(new MultiLineTextWidget(message, font).setMaxWidth(this.width), this.helper.newCellSettings().paddingBottom(padding));
            this.narration.append(message).append("\n");
        }

        public void addHeader(Font font, Component message) {
            this.helper.addChild(new MultiLineTextWidget(message, font).setMaxWidth(this.width - 64).setCentered(true), this.alignHeader);
            this.narration.append(message).append("\n");
        }

        public void addSpacer(int height) {
            this.helper.addChild(SpacerElement.height(height));
        }

        public TelemetryEventWidget.Content build() {
            this.grid.arrangeElements();
            return new TelemetryEventWidget.Content(this.grid, this.narration);
        }
    }
}

