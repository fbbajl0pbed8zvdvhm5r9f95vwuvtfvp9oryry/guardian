package net.minecraft.client.gui.components;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Option;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;

@Environment(EnvType.CLIENT)
public class OptionsList extends ContainerObjectSelectionList<OptionsList.Entry> {
    public OptionsList(Minecraft minecraft, int width, int height, int y0, int y1, int itemHeight) {
        super(minecraft, width, height, y0, y1, itemHeight);
        this.centerListVertically = false;
    }

    public int addBig(Option option) {
        return this.addEntry(OptionsList.Entry.big(this.minecraft.options, this.width, option));
    }

    public void addSmall(Option leftOption, @Nullable Option rightOption) {
        this.addEntry(OptionsList.Entry.small(this.minecraft.options, this.width, leftOption, rightOption));
    }

    public void addSmall(Option[] options) {
        for (int i = 0; i < options.length; i += 2) {
            this.addSmall(options[i], i < options.length - 1 ? options[i + 1] : null);
        }
    }

    @Override
    public int getRowWidth() {
        return 400;
    }

    @Override
    protected int getScrollbarPosition() {
        return super.getScrollbarPosition() + 32;
    }

    @Nullable
    public AbstractWidget findOption(Option option) {
        for (OptionsList.Entry entry : this.children()) {
            AbstractWidget abstractWidget = entry.options.get(option);
            if (abstractWidget != null) {
                return abstractWidget;
            }
        }

        return null;
    }

    public Optional<AbstractWidget> getMouseOver(double mouseX, double mouseY) {
        for (OptionsList.Entry entry : this.children()) {
            for (AbstractWidget abstractWidget : entry.children) {
                if (abstractWidget.isMouseOver(mouseX, mouseY)) {
                    return Optional.of(abstractWidget);
                }
            }
        }

        return Optional.empty();
    }

    @Environment(EnvType.CLIENT)
    protected static class Entry extends ContainerObjectSelectionList.Entry<OptionsList.Entry> {
        final Map<Option, AbstractWidget> options;
        final List<AbstractWidget> children;

        private Entry(Map<Option, AbstractWidget> options) {
            this.options = options;
            this.children = ImmutableList.copyOf(options.values());
        }

        /**
         * Creates an options row with button for the specified option
         */
        public static OptionsList.Entry big(Options settings, int guiWidth, Option option) {
            return new OptionsList.Entry(ImmutableMap.of(option, option.createButton(settings, guiWidth / 2 - 155, 0, 310)));
        }

        /**
         * Creates an options row with 1 or 2 buttons for specified options
         */
        public static OptionsList.Entry small(Options settings, int guiWidth, Option leftOption, @Nullable Option rightOption) {
            AbstractWidget abstractWidget = leftOption.createButton(settings, guiWidth / 2 - 155, 0, 150);
            return rightOption == null
                ? new OptionsList.Entry(ImmutableMap.of(leftOption, abstractWidget))
                : new OptionsList.Entry(
                    ImmutableMap.of(leftOption, abstractWidget, rightOption, rightOption.createButton(settings, guiWidth / 2 - 155 + 160, 0, 150))
                );
        }

        @Override
        public void render(
            PoseStack poseStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick
        ) {
            this.children.forEach(widget -> {
                widget.y = top;
                widget.render(poseStack, mouseX, mouseY, partialTick);
            });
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
}

