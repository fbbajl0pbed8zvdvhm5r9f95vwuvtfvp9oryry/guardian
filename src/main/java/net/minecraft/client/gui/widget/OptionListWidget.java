package net.minecraft.client.gui.widget;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.Updatable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.GameOptionsScreen;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class OptionListWidget extends ElementListWidget<OptionListWidget.Component> {
    private static final int field_49481 = 310;
    private static final int field_49482 = 25;
    private final GameOptionsScreen optionsScreen;

    public OptionListWidget(MinecraftClient client, int width, GameOptionsScreen optionsScreen) {
        super(client, width, optionsScreen.layout.getContentHeight(), optionsScreen.layout.getHeaderHeight(), 25);
        this.centerListVertically = false;
        this.optionsScreen = optionsScreen;
    }

    public void addSingleOptionEntry(SimpleOption<?> option) {
        this.addEntry(OptionListWidget.OptionWidgetEntry.create(this.client.options, option, this.optionsScreen));
    }

    public void addAll(SimpleOption<?>... options) {
        for (int i = 0; i < options.length; i += 2) {
            SimpleOption<?> simpleOption = i < options.length - 1 ? options[i + 1] : null;
            this.addEntry(OptionListWidget.OptionWidgetEntry.create(this.client.options, options[i], simpleOption, this.optionsScreen));
        }
    }

    public void addAll(List<ClickableWidget> widgets) {
        for (int i = 0; i < widgets.size(); i += 2) {
            this.addWidgetEntry(widgets.get(i), i < widgets.size() - 1 ? widgets.get(i + 1) : null);
        }
    }

    public void addWidgetEntry(ClickableWidget firstWidget, @Nullable ClickableWidget secondWidget) {
        this.addEntry(OptionListWidget.WidgetEntry.create(firstWidget, secondWidget, this.optionsScreen));
    }

    public void addHeader(Text title) {
        int i = 9;
        int j = this.children().isEmpty() ? 0 : i * 2;
        this.addEntry(new OptionListWidget.Header(this.optionsScreen, title, j), j + i + 4);
    }

    @Override
    public int getRowWidth() {
        return 310;
    }

    @Nullable
    public ClickableWidget getWidgetFor(SimpleOption<?> option) {
        for (OptionListWidget.Component component : this.children()) {
            if (component instanceof OptionListWidget.OptionWidgetEntry optionWidgetEntry) {
                ClickableWidget clickableWidget = optionWidgetEntry.optionWidgets.get(option);
                if (clickableWidget != null) {
                    return clickableWidget;
                }
            }
        }

        return null;
    }

    public void applyAllPendingValues() {
        for (OptionListWidget.Component component : this.children()) {
            if (component instanceof OptionListWidget.OptionWidgetEntry optionWidgetEntry) {
                for (ClickableWidget clickableWidget : optionWidgetEntry.optionWidgets.values()) {
                    if (clickableWidget instanceof SimpleOption.OptionSliderWidgetImpl<?> optionSliderWidgetImpl) {
                        optionSliderWidgetImpl.applyPendingValue();
                    }
                }
            }
        }
    }

    public void update(SimpleOption<?> option) {
        for (OptionListWidget.Component component : this.children()) {
            if (component instanceof OptionListWidget.OptionWidgetEntry optionWidgetEntry) {
                ClickableWidget clickableWidget = optionWidgetEntry.optionWidgets.get(option);
                if (clickableWidget instanceof Updatable updatable) {
                    updatable.update();
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    protected abstract static class Component extends ElementListWidget.Entry<OptionListWidget.Component> {
    }

    @Environment(EnvType.CLIENT)
    protected static class Header extends OptionListWidget.Component {
        private final Screen parent;
        private final int yOffset;
        private final TextWidget title;

        protected Header(Screen parent, Text title, int yOffset) {
            this.parent = parent;
            this.yOffset = yOffset;
            this.title = new TextWidget(title, parent.getTextRenderer());
        }

        @Override
        public List<? extends Selectable> selectableChildren() {
            return List.of(this.title);
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, boolean hovered, float deltaTicks) {
            this.title.setPosition(this.parent.width / 2 - 155, this.getContentY() + this.yOffset);
            this.title.render(context, mouseX, mouseY, deltaTicks);
        }

        @Override
        public List<? extends Element> children() {
            return List.of(this.title);
        }
    }

    @Environment(EnvType.CLIENT)
    protected static class OptionWidgetEntry extends OptionListWidget.WidgetEntry {
        final Map<SimpleOption<?>, ClickableWidget> optionWidgets;

        private OptionWidgetEntry(Map<SimpleOption<?>, ClickableWidget> widgets, GameOptionsScreen optionsScreen) {
            super(ImmutableList.copyOf(widgets.values()), optionsScreen);
            this.optionWidgets = widgets;
        }

        public static OptionListWidget.OptionWidgetEntry create(GameOptions gameOptions, SimpleOption<?> option, GameOptionsScreen optionsScreen) {
            return new OptionListWidget.OptionWidgetEntry(ImmutableMap.of(option, option.createWidget(gameOptions, 0, 0, 310)), optionsScreen);
        }

        public static OptionListWidget.OptionWidgetEntry create(
            GameOptions gameOptions, SimpleOption<?> firstOption, @Nullable SimpleOption<?> secondOption, GameOptionsScreen optionsScreen
        ) {
            ClickableWidget clickableWidget = firstOption.createWidget(gameOptions);
            return secondOption == null
                ? new OptionListWidget.OptionWidgetEntry(ImmutableMap.of(firstOption, clickableWidget), optionsScreen)
                : new OptionListWidget.OptionWidgetEntry(
                    ImmutableMap.of(firstOption, clickableWidget, secondOption, secondOption.createWidget(gameOptions)), optionsScreen
                );
        }
    }

    @Environment(EnvType.CLIENT)
    protected static class WidgetEntry extends OptionListWidget.Component {
        private final List<ClickableWidget> widgets;
        private final Screen screen;
        private static final int WIDGET_X_SPACING = 160;

        WidgetEntry(List<ClickableWidget> widgets, Screen screen) {
            this.widgets = ImmutableList.copyOf(widgets);
            this.screen = screen;
        }

        public static OptionListWidget.WidgetEntry create(List<ClickableWidget> widgets, Screen screen) {
            return new OptionListWidget.WidgetEntry(widgets, screen);
        }

        public static OptionListWidget.WidgetEntry create(ClickableWidget firstWidget, @Nullable ClickableWidget secondWidget, Screen screen) {
            return secondWidget == null
                ? new OptionListWidget.WidgetEntry(ImmutableList.of(firstWidget), screen)
                : new OptionListWidget.WidgetEntry(ImmutableList.of(firstWidget, secondWidget), screen);
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, boolean hovered, float deltaTicks) {
            int i = 0;
            int j = this.screen.width / 2 - 155;

            for (ClickableWidget clickableWidget : this.widgets) {
                clickableWidget.setPosition(j + i, this.getContentY());
                clickableWidget.render(context, mouseX, mouseY, deltaTicks);
                i += 160;
            }
        }

        @Override
        public List<? extends Element> children() {
            return this.widgets;
        }

        @Override
        public List<? extends Selectable> selectableChildren() {
            return this.widgets;
        }
    }
}

