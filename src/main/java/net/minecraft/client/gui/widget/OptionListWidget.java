package net.minecraft.client.gui.widget;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.GameOptions;

@Environment(EnvType.CLIENT)
public class OptionListWidget extends EntryListWidget {
    private final List<OptionListWidget.Entry> entries = Lists.newArrayList();

    public OptionListWidget(Minecraft minecraft, int i, int j, int k, int l, int m, GameOptions.Option... options) {
        super(minecraft, i, j, k, l, m);
        this.centerAlongY = false;

        for (int n = 0; n < options.length; n += 2) {
            GameOptions.Option option = options[n];
            GameOptions.Option option2 = n < options.length - 1 ? options[n + 1] : null;
            ButtonWidget buttonWidget = this.createWidget(minecraft, i / 2 - 155, 0, option);
            ButtonWidget buttonWidget2 = this.createWidget(minecraft, i / 2 - 155 + 160, 0, option2);
            this.entries.add(new OptionListWidget.Entry(buttonWidget, buttonWidget2));
        }
    }

    private ButtonWidget createWidget(Minecraft minecraft, int i, int j, GameOptions.Option option) {
        if (option == null) {
            return null;
        }

        int k = option.getId();
        return option.isFloat() ? new OptionSliderWidget(k, i, j, option) : new OptionButtonWidget(k, i, j, option, minecraft.options.getAsString(option));
    }

    public OptionListWidget.Entry getEntry(int i) {
        return this.entries.get(i);
    }

    @Override
    protected int size() {
        return this.entries.size();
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
    public static class Entry implements EntryListWidget.Entry {
        private final Minecraft minecraft = Minecraft.getInstance();
        private final ButtonWidget left;
        private final ButtonWidget right;

        public Entry(ButtonWidget buttonWidget, ButtonWidget buttonWidget2) {
            this.left = buttonWidget;
            this.right = buttonWidget2;
        }

        @Override
        public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            if (this.left != null) {
                this.left.y = k;
                this.left.render(this.minecraft, n, o, f);
            }

            if (this.right != null) {
                this.right.y = k;
                this.right.render(this.minecraft, n, o, f);
            }
        }

        @Override
        public boolean mouseClicked(int i, int j, int k, int l, int m, int n) {
            if (this.left.mouseClicked(this.minecraft, j, k)) {
                if (this.left instanceof OptionButtonWidget) {
                    this.minecraft.options.set(((OptionButtonWidget)this.left).getOption(), 1);
                    this.left.message = this.minecraft.options.getAsString(GameOptions.Option.byId(this.left.id));
                }

                return true;
            } else if (this.right != null && this.right.mouseClicked(this.minecraft, j, k)) {
                if (this.right instanceof OptionButtonWidget) {
                    this.minecraft.options.set(((OptionButtonWidget)this.right).getOption(), 1);
                    this.right.message = this.minecraft.options.getAsString(GameOptions.Option.byId(this.right.id));
                }

                return true;
            } else {
                return false;
            }
        }

        @Override
        public void mouseReleased(int i, int j, int k, int l, int m, int n) {
            if (this.left != null) {
                this.left.mouseReleased(j, k);
            }

            if (this.right != null) {
                this.right.mouseReleased(j, k);
            }
        }

        @Override
        public void renderOutOfBounds(int i, int j, int k, float f) {
        }
    }
}

