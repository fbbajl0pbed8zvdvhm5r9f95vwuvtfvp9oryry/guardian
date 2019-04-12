package net.minecraft.client.gui.widget;

import com.google.common.collect.ImmutableList;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.Option;

@Environment(EnvType.CLIENT)
public class OptionListWidget extends ObjectListWidget<OptionListWidget.Entry> {
    public OptionListWidget(Minecraft minecraft, int i, int j, int k, int l, int m) {
        super(minecraft, i, j, k, l, m);
        this.f_34096147 = false;
    }

    public int m_82784223(Option option) {
        return this.add(OptionListWidget.Entry.m_66167198(this.minecraft.options, this.width, option));
    }

    public void m_25846902(Option option, @Nullable Option option2) {
        this.add(OptionListWidget.Entry.m_80419579(this.minecraft.options, this.width, option, option2));
    }

    public void m_91865538(Option[] options) {
        for (int i = 0; i < options.length; i += 2) {
            this.m_25846902(options[i], i < options.length - 1 ? options[i + 1] : null);
        }
    }

    @Override
    public int getRowWidth() {
        return 400;
    }

    @Override
    protected int m_16236042() {
        return super.m_16236042() + 32;
    }

    @Environment(EnvType.CLIENT)
    public static class Entry extends ObjectListWidget.Entry<OptionListWidget.Entry> {
        private final List<ButtonWidget> buttons;

        private Entry(List<ButtonWidget> list) {
            this.buttons = list;
        }

        public static OptionListWidget.Entry m_66167198(GameOptions gameOptions, int i, Option option) {
            return new OptionListWidget.Entry(ImmutableList.of(option.createButton(gameOptions, i / 2 - 155, 0, 310)));
        }

        public static OptionListWidget.Entry m_80419579(GameOptions gameOptions, int i, Option option, @Nullable Option option2) {
            ButtonWidget buttonWidget = option.createButton(gameOptions, i / 2 - 155, 0, 150);
            return option2 == null
                ? new OptionListWidget.Entry(ImmutableList.of(buttonWidget))
                : new OptionListWidget.Entry(ImmutableList.of(buttonWidget, option2.createButton(gameOptions, i / 2 - 155 + 160, 0, 150)));
        }

        @Override
        public void m_79286027(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.buttons.forEach(buttonWidget -> {
                buttonWidget.y = j;
                buttonWidget.render(n, o, f);
            });
        }

        @Override
        public List<? extends GuiEventListener> getChildren() {
            return this.buttons;
        }
    }
}

