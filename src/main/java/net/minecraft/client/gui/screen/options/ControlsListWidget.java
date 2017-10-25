package net.minecraft.client.gui.screen.options;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Formatting;
import org.apache.commons.lang3.ArrayUtils;

@Environment(EnvType.CLIENT)
public class ControlsListWidget extends EntryListWidget<ControlsListWidget.C_73990869> {
    private final ControlsOptionsScreen parent;
    private final Minecraft minecraft;
    private int maxKeyNameLength;

    public ControlsListWidget(ControlsOptionsScreen controlsOptionsScreen, Minecraft minecraft) {
        super(minecraft, controlsOptionsScreen.width + 45, controlsOptionsScreen.height, 63, controlsOptionsScreen.height - 32, 20);
        this.parent = controlsOptionsScreen;
        this.minecraft = minecraft;
        KeyBinding[] keyBindings = ArrayUtils.clone(minecraft.options.keyBindings);
        Arrays.sort(keyBindings);
        String string = null;

        for (KeyBinding keyBinding : keyBindings) {
            String string2 = keyBinding.getCategory();
            if (!string2.equals(string)) {
                string = string2;
                this.add(new ControlsListWidget.CategoryEntry(string2));
            }

            int i = minecraft.textRenderer.getWidth(I18n.translate(keyBinding.getName()));
            if (i > this.maxKeyNameLength) {
                this.maxKeyNameLength = i;
            }

            this.add(new ControlsListWidget.KeyBindingEntry(keyBinding));
        }
    }

    @Override
    protected int getScrollbarPosition() {
        return super.getScrollbarPosition() + 15;
    }

    @Override
    public int getRowWidth() {
        return super.getRowWidth() + 32;
    }

    @Environment(EnvType.CLIENT)
    public abstract static class C_73990869 extends EntryListWidget.Entry<ControlsListWidget.C_73990869> {
    }

    @Environment(EnvType.CLIENT)
    public class CategoryEntry extends ControlsListWidget.C_73990869 {
        private final String name;
        private final int nameWidth;

        public CategoryEntry(String string) {
            this.name = I18n.translate(string);
            this.nameWidth = ControlsListWidget.this.minecraft.textRenderer.getWidth(this.name);
        }

        @Override
        public void render(int i, int j, int k, int l, boolean bl, float f) {
            ControlsListWidget.this.minecraft
                .textRenderer
                .draw(
                    this.name,
                    ControlsListWidget.this.minecraft.screen.width / 2 - this.nameWidth / 2,
                    this.getY() + j - ControlsListWidget.this.minecraft.textRenderer.fontHeight - 1,
                    16777215
                );
        }
    }

    @Environment(EnvType.CLIENT)
    public class KeyBindingEntry extends ControlsListWidget.C_73990869 {
        private final KeyBinding keyBinding;
        private final String name;
        private final ButtonWidget keyBindingButton;
        private final ButtonWidget resetButton;

        private KeyBindingEntry(final KeyBinding keyBinding) {
            this.keyBinding = keyBinding;
            this.name = I18n.translate(keyBinding.getName());
            this.keyBindingButton = new ButtonWidget(0, 0, 0, 75, 20, I18n.translate(keyBinding.getName())) {
                @Override
                public void click(double d, double e) {
                    ControlsListWidget.this.parent.selectedKeyBinding = keyBinding;
                }
            };
            this.resetButton = new ButtonWidget(0, 0, 0, 50, 20, I18n.translate("controls.reset")) {
                @Override
                public void click(double d, double e) {
                    ControlsListWidget.this.minecraft.options.setKeyCode(keyBinding, keyBinding.getDefaultKey());
                    KeyBinding.resetMapping();
                }
            };
        }

        @Override
        public void render(int i, int j, int k, int l, boolean bl, float f) {
            int m = this.getY();
            int n = this.getX();
            boolean bl2 = ControlsListWidget.this.parent.selectedKeyBinding == this.keyBinding;
            ControlsListWidget.this.minecraft
                .textRenderer
                .draw(
                    this.name,
                    n + 90 - ControlsListWidget.this.maxKeyNameLength,
                    m + j / 2 - ControlsListWidget.this.minecraft.textRenderer.fontHeight / 2,
                    16777215
                );
            this.resetButton.x = n + 190;
            this.resetButton.y = m;
            this.resetButton.active = !this.keyBinding.isDefault();
            this.resetButton.render(k, l, f);
            this.keyBindingButton.x = n + 105;
            this.keyBindingButton.y = m;
            this.keyBindingButton.message = this.keyBinding.getDisplayName();
            boolean bl3 = false;
            if (!this.keyBinding.isUnbound()) {
                for (KeyBinding keyBinding : ControlsListWidget.this.minecraft.options.keyBindings) {
                    if (keyBinding != this.keyBinding && this.keyBinding.same(keyBinding)) {
                        bl3 = true;
                        break;
                    }
                }
            }

            if (bl2) {
                this.keyBindingButton.message = Formatting.WHITE + "> " + Formatting.YELLOW + this.keyBindingButton.message + Formatting.WHITE + " <";
            } else if (bl3) {
                this.keyBindingButton.message = Formatting.RED + this.keyBindingButton.message;
            }

            this.keyBindingButton.render(k, l, f);
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            return this.keyBindingButton.mouseClicked(d, e, i) ? true : this.resetButton.mouseClicked(d, e, i);
        }

        @Override
        public boolean mouseReleased(double d, double e, int i) {
            return this.keyBindingButton.mouseReleased(d, e, i) || this.resetButton.mouseReleased(d, e, i);
        }
    }
}

