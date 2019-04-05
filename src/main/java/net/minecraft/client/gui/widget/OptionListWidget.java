package net.minecraft.client.gui.widget;

import com.google.common.collect.ImmutableList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.Option;

@Environment(EnvType.CLIENT)
public class OptionListWidget extends ObjectListWidget<OptionListWidget.Entry> {
    public OptionListWidget(Minecraft minecraft, int i, int j, int k, int l, int m, Option... options) {
        super(minecraft, i, j, k, l, m);
        this.centerListVertically = false;
        this.addEntry(new OptionListWidget.Entry(minecraft.options, i, Option.f_5179422));

        for (int n = 0; n < options.length; n += 2) {
            Option option = options[n];
            if (n < options.length - 1) {
                this.addEntry(new OptionListWidget.Entry(minecraft.options, i, option, options[n + 1]));
            } else {
                this.addEntry(new OptionListWidget.Entry(minecraft.options, i, option));
            }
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

    @Environment(EnvType.CLIENT)
    public static class Entry extends ObjectListWidget.Entry<OptionListWidget.Entry> {
        private final List<ButtonWidget> buttons;

        private Entry(List<ButtonWidget> list) {
            this.buttons = list;
        }

        public Entry(GameOptions gameOptions, int i, Option option) {
            this(ImmutableList.of(option.createButton(gameOptions, i / 2 - 155, 0, 310)));
        }

        public Entry(GameOptions gameOptions, int i, Option option, Option option2) {
            this(ImmutableList.of(option.createButton(gameOptions, i / 2 - 155, 0, 150), option2.createButton(gameOptions, i / 2 - 155 + 160, 0, 150)));
        }

        @Override
        public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.buttons.forEach(buttonWidget -> {
                buttonWidget.y = j;
                buttonWidget.render(n, o, f);
            });
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return this.buttons;
        }
    }
}

