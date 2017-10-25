package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.GameOptions;

@Environment(EnvType.CLIENT)
public class OptionListWidget extends EntryListWidget<OptionListWidget.Entry> {
    public OptionListWidget(Minecraft minecraft, int i, int j, int k, int l, int m, GameOptions.Option... options) {
        super(minecraft, i, j, k, l, m);
        this.centerAlongY = false;

        for (int n = 0; n < options.length; n += 2) {
            GameOptions.Option option = options[n];
            GameOptions.Option option2 = n < options.length - 1 ? options[n + 1] : null;
            ButtonWidget buttonWidget = this.createWidget(minecraft, i / 2 - 155, 0, option);
            ButtonWidget buttonWidget2 = this.createWidget(minecraft, i / 2 - 155 + 160, 0, option2);
            this.add(new OptionListWidget.Entry(buttonWidget, buttonWidget2));
        }
    }

    private ButtonWidget createWidget(final Minecraft minecraft, int i, int j, GameOptions.Option option) {
        if (option == null) {
            return null;
        }

        int k = option.getId();
        return option.isFloat() ? new OptionSliderWidget(k, i, j, option) : new OptionButtonWidget(k, i, j, option, minecraft.options.getAsString(option)) {
            @Override
            public void click(double d, double e) {
                minecraft.options.set(this.getOption(), 1);
                this.message = minecraft.options.getAsString(GameOptions.Option.byId(this.id));
            }
        };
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
    public final class Entry extends EntryListWidget.Entry<OptionListWidget.Entry> {
        private final ButtonWidget left;
        private final ButtonWidget right;

        public Entry(ButtonWidget buttonWidget, ButtonWidget buttonWidget2) {
            this.left = buttonWidget;
            this.right = buttonWidget2;
        }

        @Override
        public void render(int i, int j, int k, int l, boolean bl, float f) {
            if (this.left != null) {
                this.left.y = this.getY();
                this.left.render(k, l, f);
            }

            if (this.right != null) {
                this.right.y = this.getY();
                this.right.render(k, l, f);
            }
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            return this.left.mouseClicked(d, e, i) ? true : this.right != null && this.right.mouseClicked(d, e, i);
        }

        @Override
        public boolean mouseReleased(double d, double e, int i) {
            boolean bl = this.left != null && this.left.mouseReleased(d, e, i);
            boolean bl2 = this.right != null && this.right.mouseReleased(d, e, i);
            return bl || bl2;
        }

        @Override
        public void renderOutOfBounds(float f) {
        }
    }
}

