package net.minecraft.client.gui.screen.options;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Formatting;
import org.apache.commons.lang3.ArrayUtils;

@Environment(EnvType.CLIENT)
public class ControlsListWidget extends EntryListWidget {
    private final ControlsOptionsScreen parent;
    private final Minecraft minecraft;
    private final EntryListWidget.Entry[] entries;
    private int maxKeyNameLength;

    public ControlsListWidget(ControlsOptionsScreen controlsOptionsScreen, Minecraft minecraft) {
        super(minecraft, controlsOptionsScreen.width + 45, controlsOptionsScreen.height, 63, controlsOptionsScreen.height - 32, 20);
        this.parent = controlsOptionsScreen;
        this.minecraft = minecraft;
        KeyBinding[] keyBindings = ArrayUtils.clone(minecraft.options.keyBindings);
        this.entries = new EntryListWidget.Entry[keyBindings.length + KeyBinding.getCategories().size()];
        Arrays.sort(keyBindings);
        int i = 0;
        String string = null;

        for (KeyBinding keyBinding : keyBindings) {
            String string2 = keyBinding.getCategory();
            if (!string2.equals(string)) {
                string = string2;
                this.entries[i++] = new ControlsListWidget.CategoryEntry(string2);
            }

            int j = minecraft.textRenderer.getWidth(I18n.translate(keyBinding.getName()));
            if (j > this.maxKeyNameLength) {
                this.maxKeyNameLength = j;
            }

            this.entries[i++] = new ControlsListWidget.KeyBindingEntry(keyBinding);
        }
    }

    @Override
    protected int size() {
        return this.entries.length;
    }

    @Override
    public EntryListWidget.Entry getEntry(int i) {
        return this.entries[i];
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
    public class CategoryEntry implements EntryListWidget.Entry {
        private final String name;
        private final int nameWidth;

        public CategoryEntry(String string) {
            this.name = I18n.translate(string);
            this.nameWidth = ControlsListWidget.this.minecraft.textRenderer.getWidth(this.name);
        }

        @Override
        public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            ControlsListWidget.this.minecraft
                .textRenderer
                .draw(
                    this.name,
                    ControlsListWidget.this.minecraft.screen.width / 2 - this.nameWidth / 2,
                    k + m - ControlsListWidget.this.minecraft.textRenderer.fontHeight - 1,
                    16777215
                );
        }

        @Override
        public boolean mouseClicked(int i, int j, int k, int l, int m, int n) {
            return false;
        }

        @Override
        public void mouseReleased(int i, int j, int k, int l, int m, int n) {
        }

        @Override
        public void renderOutOfBounds(int i, int j, int k, float f) {
        }
    }

    @Environment(EnvType.CLIENT)
    public class KeyBindingEntry implements EntryListWidget.Entry {
        private final KeyBinding keyBinding;
        private final String name;
        private final ButtonWidget keyBindingButton;
        private final ButtonWidget resetButton;

        private KeyBindingEntry(KeyBinding keyBinding) {
            this.keyBinding = keyBinding;
            this.name = I18n.translate(keyBinding.getName());
            this.keyBindingButton = new ButtonWidget(0, 0, 0, 75, 20, I18n.translate(keyBinding.getName()));
            this.resetButton = new ButtonWidget(0, 0, 0, 50, 20, I18n.translate("controls.reset"));
        }

        @Override
        public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            boolean bl2 = ControlsListWidget.this.parent.selectedKeyBinding == this.keyBinding;
            ControlsListWidget.this.minecraft
                .textRenderer
                .draw(
                    this.name,
                    j + 90 - ControlsListWidget.this.maxKeyNameLength,
                    k + m / 2 - ControlsListWidget.this.minecraft.textRenderer.fontHeight / 2,
                    16777215
                );
            this.resetButton.x = j + 190;
            this.resetButton.y = k;
            this.resetButton.active = this.keyBinding.getKeyCode() != this.keyBinding.getDefaultKeyCode();
            this.resetButton.render(ControlsListWidget.this.minecraft, n, o, f);
            this.keyBindingButton.x = j + 105;
            this.keyBindingButton.y = k;
            this.keyBindingButton.message = GameOptions.getKeyName(this.keyBinding.getKeyCode());
            boolean bl3 = false;
            if (this.keyBinding.getKeyCode() != 0) {
                for (KeyBinding keyBinding : ControlsListWidget.this.minecraft.options.keyBindings) {
                    if (keyBinding != this.keyBinding && keyBinding.getKeyCode() == this.keyBinding.getKeyCode()) {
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

            this.keyBindingButton.render(ControlsListWidget.this.minecraft, n, o, f);
        }

        @Override
        public boolean mouseClicked(int i, int j, int k, int l, int m, int n) {
            if (this.keyBindingButton.mouseClicked(ControlsListWidget.this.minecraft, j, k)) {
                ControlsListWidget.this.parent.selectedKeyBinding = this.keyBinding;
                return true;
            } else if (this.resetButton.mouseClicked(ControlsListWidget.this.minecraft, j, k)) {
                ControlsListWidget.this.minecraft.options.setKeyCode(this.keyBinding, this.keyBinding.getDefaultKeyCode());
                KeyBinding.resetMapping();
                return true;
            } else {
                return false;
            }
        }

        @Override
        public void mouseReleased(int i, int j, int k, int l, int m, int n) {
            this.keyBindingButton.mouseReleased(j, k);
            this.resetButton.mouseReleased(j, k);
        }

        @Override
        public void renderOutOfBounds(int i, int j, int k, float f) {
        }
    }
}

