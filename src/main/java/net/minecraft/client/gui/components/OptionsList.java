package net.minecraft.client.gui.components;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public class OptionsList extends ContainerObjectSelectionList<OptionsList.AbstractEntry> {
    private static final int BIG_BUTTON_WIDTH = 310;
    private static final int DEFAULT_ITEM_HEIGHT = 25;
    private final OptionsSubScreen screen;

    public OptionsList(Minecraft minecraft, int i, OptionsSubScreen optionsSubScreen) {
        super(minecraft, i, optionsSubScreen.layout.getContentHeight(), optionsSubScreen.layout.getHeaderHeight(), 25);
        this.centerListVertically = false;
        this.screen = optionsSubScreen;
    }

    public void addBig(OptionInstance<?> optionInstance) {
        this.addEntry(OptionsList.OptionEntry.big(this.minecraft.options, optionInstance, this.screen));
    }

    public void addSmall(OptionInstance<?>... optionInstances) {
        for (int i = 0; i < optionInstances.length; i += 2) {
            OptionInstance<?> optionInstance = i < optionInstances.length - 1 ? optionInstances[i + 1] : null;
            this.addEntry(OptionsList.OptionEntry.small(this.minecraft.options, optionInstances[i], optionInstance, this.screen));
        }
    }

    public void addSmall(List<AbstractWidget> list) {
        for (int i = 0; i < list.size(); i += 2) {
            this.addSmall(list.get(i), i < list.size() - 1 ? list.get(i + 1) : null);
        }
    }

    public void addSmall(AbstractWidget abstractWidget, @Nullable AbstractWidget abstractWidget2) {
        this.addEntry(OptionsList.Entry.small(abstractWidget, abstractWidget2, this.screen));
    }

    public void addHeader(Component component) {
        int i = 9;
        int j = this.children().isEmpty() ? 0 : i * 2;
        this.addEntry(new OptionsList.HeaderEntry(this.screen, component, j), j + i + 4);
    }

    @Override
    public int getRowWidth() {
        return 310;
    }

    @Nullable
    public AbstractWidget findOption(OptionInstance<?> optionInstance) {
        for (OptionsList.AbstractEntry abstractEntry : this.children()) {
            if (abstractEntry instanceof OptionsList.OptionEntry optionEntry) {
                AbstractWidget abstractWidget = optionEntry.options.get(optionInstance);
                if (abstractWidget != null) {
                    return abstractWidget;
                }
            }
        }

        return null;
    }

    public void applyUnsavedChanges() {
        for (OptionsList.AbstractEntry abstractEntry : this.children()) {
            if (abstractEntry instanceof OptionsList.OptionEntry optionEntry) {
                for (AbstractWidget abstractWidget : optionEntry.options.values()) {
                    if (abstractWidget instanceof OptionInstance.OptionInstanceSliderButton<?> optionInstanceSliderButton) {
                        optionInstanceSliderButton.applyUnsavedValue();
                    }
                }
            }
        }
    }

    public void resetOption(OptionInstance<?> optionInstance) {
        for (OptionsList.AbstractEntry abstractEntry : this.children()) {
            if (abstractEntry instanceof OptionsList.OptionEntry optionEntry) {
                AbstractWidget abstractWidget = optionEntry.options.get(optionInstance);
                if (abstractWidget instanceof ResettableOptionWidget resettableOptionWidget) {
                    resettableOptionWidget.resetValue();
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    protected abstract static class AbstractEntry extends ContainerObjectSelectionList.Entry<OptionsList.AbstractEntry> {
    }

    @Environment(EnvType.CLIENT)
    protected static class Entry extends OptionsList.AbstractEntry {
        private final List<AbstractWidget> children;
        private final Screen screen;
        private static final int X_OFFSET = 160;

        Entry(List<AbstractWidget> list, Screen screen) {
            this.children = ImmutableList.copyOf(list);
            this.screen = screen;
        }

        public static OptionsList.Entry big(List<AbstractWidget> list, Screen screen) {
            return new OptionsList.Entry(list, screen);
        }

        public static OptionsList.Entry small(AbstractWidget abstractWidget, @Nullable AbstractWidget abstractWidget2, Screen screen) {
            return abstractWidget2 == null
                ? new OptionsList.Entry(ImmutableList.of(abstractWidget), screen)
                : new OptionsList.Entry(ImmutableList.of(abstractWidget, abstractWidget2), screen);
        }

        @Override
        public void renderContent(GuiGraphics guiGraphics, int i, int j, boolean bl, float f) {
            int k = 0;
            int l = this.screen.width / 2 - 155;

            for (AbstractWidget abstractWidget : this.children) {
                abstractWidget.setPosition(l + k, this.getContentY());
                abstractWidget.render(guiGraphics, i, j, f);
                k += 160;
            }
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return this.children;
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return this.children;
        }
    }

    @Environment(EnvType.CLIENT)
    protected static class HeaderEntry extends OptionsList.AbstractEntry {
        private final Screen screen;
        private final int paddingTop;
        private final StringWidget widget;

        protected HeaderEntry(Screen screen, Component component, int i) {
            this.screen = screen;
            this.paddingTop = i;
            this.widget = new StringWidget(component, screen.getFont());
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return List.of(this.widget);
        }

        @Override
        public void renderContent(GuiGraphics guiGraphics, int i, int j, boolean bl, float f) {
            this.widget.setPosition(this.screen.width / 2 - 155, this.getContentY() + this.paddingTop);
            this.widget.render(guiGraphics, i, j, f);
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return List.of(this.widget);
        }
    }

    @Environment(EnvType.CLIENT)
    protected static class OptionEntry extends OptionsList.Entry {
        final Map<OptionInstance<?>, AbstractWidget> options;

        private OptionEntry(Map<OptionInstance<?>, AbstractWidget> map, OptionsSubScreen optionsSubScreen) {
            super(ImmutableList.copyOf(map.values()), optionsSubScreen);
            this.options = map;
        }

        public static OptionsList.OptionEntry big(Options options, OptionInstance<?> optionInstance, OptionsSubScreen optionsSubScreen) {
            return new OptionsList.OptionEntry(ImmutableMap.of(optionInstance, optionInstance.createButton(options, 0, 0, 310)), optionsSubScreen);
        }

        public static OptionsList.OptionEntry small(
            Options options, OptionInstance<?> optionInstance, @Nullable OptionInstance<?> optionInstance2, OptionsSubScreen optionsSubScreen
        ) {
            AbstractWidget abstractWidget = optionInstance.createButton(options);
            return optionInstance2 == null
                ? new OptionsList.OptionEntry(ImmutableMap.of(optionInstance, abstractWidget), optionsSubScreen)
                : new OptionsList.OptionEntry(
                    ImmutableMap.of(optionInstance, abstractWidget, optionInstance2, optionInstance2.createButton(options)), optionsSubScreen
                );
        }
    }
}

