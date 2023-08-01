package net.minecraft.client.gui.screens.worldselection;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
class SwitchGrid {
    private static final int DEFAULT_SWITCH_BUTTON_WIDTH = 44;
    private final List<LabeledSwitch> switches;

    SwitchGrid(List<LabeledSwitch> list) {
        this.switches = list;
    }

    public void refreshStates() {
        this.switches.forEach(LabeledSwitch::refreshState);
    }

    public static Builder builder(int i) {
        return new Builder(i);
    }

    @Environment(EnvType.CLIENT)
    public static class Builder {
        final int width;
        private final List<SwitchBuilder> switchBuilders = new ArrayList();
        int paddingLeft;
        int rowSpacing = 4;
        int rowCount;
        Optional<InfoUnderneathSettings> infoUnderneath = Optional.empty();

        public Builder(int i) {
            this.width = i;
        }

        void increaseRow() {
            ++this.rowCount;
        }

        public SwitchBuilder addSwitch(Component component, BooleanSupplier booleanSupplier, Consumer<Boolean> consumer) {
            SwitchBuilder switchBuilder = new SwitchBuilder(component, booleanSupplier, consumer, 44);
            this.switchBuilders.add(switchBuilder);
            return switchBuilder;
        }

        public Builder withPaddingLeft(int i) {
            this.paddingLeft = i;
            return this;
        }

        public Builder withRowSpacing(int i) {
            this.rowSpacing = i;
            return this;
        }

        public SwitchGrid build(Consumer<LayoutElement> consumer) {
            GridLayout gridLayout = (new GridLayout()).rowSpacing(this.rowSpacing);
            gridLayout.addChild(SpacerElement.width(this.width - 44), 0, 0);
            gridLayout.addChild(SpacerElement.width(44), 0, 1);
            List<LabeledSwitch> list = new ArrayList();
            this.rowCount = 0;
            Iterator var4 = this.switchBuilders.iterator();

            while(var4.hasNext()) {
                SwitchBuilder switchBuilder = (SwitchBuilder)var4.next();
                list.add(switchBuilder.build(this, gridLayout, 0));
            }

            gridLayout.arrangeElements();
            consumer.accept(gridLayout);
            SwitchGrid switchGrid = new SwitchGrid(list);
            switchGrid.refreshStates();
            return switchGrid;
        }

        public Builder withInfoUnderneath(int i, boolean bl) {
            this.infoUnderneath = Optional.of(new InfoUnderneathSettings(i, bl));
            return this;
        }
    }

    @Environment(EnvType.CLIENT)
    private static record InfoUnderneathSettings(int maxInfoRows, boolean alwaysMaxHeight) {
        InfoUnderneathSettings(int i, boolean bl) {
            this.maxInfoRows = i;
            this.alwaysMaxHeight = bl;
        }

        public int maxInfoRows() {
            return this.maxInfoRows;
        }

        public boolean alwaysMaxHeight() {
            return this.alwaysMaxHeight;
        }
    }

    @Environment(EnvType.CLIENT)
    private static record LabeledSwitch(CycleButton<Boolean> button, BooleanSupplier stateSupplier, @Nullable BooleanSupplier isActiveCondition) {
        LabeledSwitch(CycleButton<Boolean> cycleButton, BooleanSupplier booleanSupplier, @Nullable BooleanSupplier booleanSupplier2) {
            this.button = cycleButton;
            this.stateSupplier = booleanSupplier;
            this.isActiveCondition = booleanSupplier2;
        }

        public void refreshState() {
            this.button.setValue(this.stateSupplier.getAsBoolean());
            if (this.isActiveCondition != null) {
                this.button.active = this.isActiveCondition.getAsBoolean();
            }

        }

        public CycleButton<Boolean> button() {
            return this.button;
        }

        public BooleanSupplier stateSupplier() {
            return this.stateSupplier;
        }

        @Nullable
        public BooleanSupplier isActiveCondition() {
            return this.isActiveCondition;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class SwitchBuilder {
        private final Component label;
        private final BooleanSupplier stateSupplier;
        private final Consumer<Boolean> onClicked;
        @Nullable
        private Component info;
        @Nullable
        private BooleanSupplier isActiveCondition;
        private final int buttonWidth;

        SwitchBuilder(Component component, BooleanSupplier booleanSupplier, Consumer<Boolean> consumer, int i) {
            this.label = component;
            this.stateSupplier = booleanSupplier;
            this.onClicked = consumer;
            this.buttonWidth = i;
        }

        public SwitchBuilder withIsActiveCondition(BooleanSupplier booleanSupplier) {
            this.isActiveCondition = booleanSupplier;
            return this;
        }

        public SwitchBuilder withInfo(Component component) {
            this.info = component;
            return this;
        }

        LabeledSwitch build(Builder builder, GridLayout gridLayout, int i) {
            builder.increaseRow();
            StringWidget stringWidget = (new StringWidget(this.label, Minecraft.getInstance().font)).alignLeft();
            gridLayout.addChild(stringWidget, builder.rowCount, i, (LayoutSettings)gridLayout.newCellSettings().align(0.0F, 0.5F).paddingLeft(builder.paddingLeft));
            Optional<InfoUnderneathSettings> optional = builder.infoUnderneath;
            CycleButton.Builder<Boolean> builder2 = CycleButton.onOffBuilder(this.stateSupplier.getAsBoolean());
            builder2.displayOnlyValue();
            boolean bl = this.info != null && !optional.isPresent();
            if (bl) {
                Tooltip tooltip = Tooltip.create(this.info);
                builder2.withTooltip((boolean_) -> {
                    return tooltip;
                });
            }

            if (this.info != null && !bl) {
                builder2.withCustomNarration((cycleButtonx) -> {
                    return CommonComponents.joinForNarration(this.label, cycleButtonx.createDefaultNarrationMessage(), this.info);
                });
            } else {
                builder2.withCustomNarration((cycleButtonx) -> {
                    return CommonComponents.joinForNarration(this.label, cycleButtonx.createDefaultNarrationMessage());
                });
            }

            CycleButton<Boolean> cycleButton = builder2.create(0, 0, this.buttonWidth, 20, Component.empty(), (cycleButtonx, boolean_) -> {
                this.onClicked.accept(boolean_);
            });
            if (this.isActiveCondition != null) {
                cycleButton.active = this.isActiveCondition.getAsBoolean();
            }

            gridLayout.addChild(cycleButton, builder.rowCount, i + 1, (LayoutSettings)gridLayout.newCellSettings().alignHorizontallyRight());
            if (this.info != null) {
                optional.ifPresent((infoUnderneathSettings) -> {
                    Component component = this.info.copy().withStyle(ChatFormatting.GRAY);
                    Font font = Minecraft.getInstance().font;
                    MultiLineTextWidget multiLineTextWidget = new MultiLineTextWidget(component, font);
                    multiLineTextWidget.setMaxWidth(builder.width - builder.paddingLeft - this.buttonWidth);
                    multiLineTextWidget.setMaxRows(infoUnderneathSettings.maxInfoRows());
                    builder.increaseRow();
                    int var10000;
                    if (infoUnderneathSettings.alwaysMaxHeight) {
                        Objects.requireNonNull(font);
                        var10000 = 9 * infoUnderneathSettings.maxInfoRows - multiLineTextWidget.getHeight();
                    } else {
                        var10000 = 0;
                    }

                    int j = var10000;
                    gridLayout.addChild(multiLineTextWidget, builder.rowCount, i, (LayoutSettings)gridLayout.newCellSettings().paddingTop(-builder.rowSpacing).paddingBottom(j));
                });
            }

            return new LabeledSwitch(cycleButton, this.stateSupplier, this.isActiveCondition);
        }
    }
}

