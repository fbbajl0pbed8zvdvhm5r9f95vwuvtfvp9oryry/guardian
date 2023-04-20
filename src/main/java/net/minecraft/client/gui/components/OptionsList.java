package net.minecraft.client.gui.components;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;

@Environment(EnvType.CLIENT)
public class OptionsList extends ContainerObjectSelectionList<Entry> {
    public OptionsList(Minecraft minecraft, int i, int j, int k, int l, int m) {
        super(minecraft, i, j, k, l, m);
        this.centerListVertically = false;
    }

    public int addBig(OptionInstance<?> optionInstance) {
        return this.addEntry(OptionsList.Entry.big(this.minecraft.options, this.width, optionInstance));
    }

    public void addSmall(OptionInstance<?> optionInstance, @Nullable OptionInstance<?> optionInstance2) {
        this.addEntry(OptionsList.Entry.small(this.minecraft.options, this.width, optionInstance, optionInstance2));
    }

    public void addSmall(OptionInstance<?>[] optionInstances) {
        for(int i = 0; i < optionInstances.length; i += 2) {
            this.addSmall(optionInstances[i], i < optionInstances.length - 1 ? optionInstances[i + 1] : null);
        }

    }

    public int getRowWidth() {
        return 400;
    }

    protected int getScrollbarPosition() {
        return super.getScrollbarPosition() + 32;
    }

    @Nullable
    public AbstractWidget findOption(OptionInstance<?> optionInstance) {
        Iterator var2 = this.children().iterator();

        AbstractWidget abstractWidget;
        do {
            if (!var2.hasNext()) {
                return null;
            }

            Entry entry = (Entry)var2.next();
            abstractWidget = (AbstractWidget)entry.options.get(optionInstance);
        } while(abstractWidget == null);

        return abstractWidget;
    }

    public Optional<AbstractWidget> getMouseOver(double d, double e) {
        Iterator var5 = this.children().iterator();

        while(var5.hasNext()) {
            Entry entry = (Entry)var5.next();
            Iterator var7 = entry.children.iterator();

            while(var7.hasNext()) {
                AbstractWidget abstractWidget = (AbstractWidget)var7.next();
                if (abstractWidget.isMouseOver(d, e)) {
                    return Optional.of(abstractWidget);
                }
            }
        }

        return Optional.empty();
    }

    @Environment(EnvType.CLIENT)
    protected static class Entry extends ContainerObjectSelectionList.Entry<Entry> {
        final Map<OptionInstance<?>, AbstractWidget> options;
        final List<AbstractWidget> children;

        private Entry(Map<OptionInstance<?>, AbstractWidget> map) {
            this.options = map;
            this.children = ImmutableList.copyOf(map.values());
        }

        public static Entry big(Options options, int i, OptionInstance<?> optionInstance) {
            return new Entry(ImmutableMap.of(optionInstance, optionInstance.createButton(options, i / 2 - 155, 0, 310)));
        }

        public static Entry small(Options options, int i, OptionInstance<?> optionInstance, @Nullable OptionInstance<?> optionInstance2) {
            AbstractWidget abstractWidget = optionInstance.createButton(options, i / 2 - 155, 0, 150);
            return optionInstance2 == null ? new Entry(ImmutableMap.of(optionInstance, abstractWidget)) : new Entry(ImmutableMap.of(optionInstance, abstractWidget, optionInstance2, optionInstance2.createButton(options, i / 2 - 155 + 160, 0, 150)));
        }

        public void render(GuiGraphics guiGraphics, int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.children.forEach((abstractWidget) -> {
                abstractWidget.setY(j);
                abstractWidget.render(guiGraphics, n, o, f);
            });
        }

        public List<? extends GuiEventListener> children() {
            return this.children;
        }

        public List<? extends NarratableEntry> narratables() {
            return this.children;
        }
    }
}

