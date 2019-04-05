package net.minecraft.client.gui.screen.options;

import com.google.common.collect.ImmutableList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.widget.ObjectListWidget;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Formatting;
import net.minecraft.unmapped.C_0818095;
import org.apache.commons.lang3.ArrayUtils;

@Environment(EnvType.CLIENT)
public class ControlsListWidget extends ObjectListWidget<ControlsListWidget.C_6257154> {
    private final ControlsOptionsScreen parent;
    private int maxKeyNameLength;

    public ControlsListWidget(ControlsOptionsScreen controlsOptionsScreen, Minecraft minecraft) {
        super(minecraft, controlsOptionsScreen.width + 45, controlsOptionsScreen.height, 63, controlsOptionsScreen.height - 32, 20);
        this.parent = controlsOptionsScreen;
        KeyBinding[] keyBindings = ArrayUtils.clone(minecraft.options.keyBindings);
        Arrays.sort(keyBindings);
        String string = null;

        for (KeyBinding keyBinding : keyBindings) {
            String string2 = keyBinding.getCategory();
            if (!string2.equals(string)) {
                string = string2;
                this.addEntry(new ControlsListWidget.CategoryEntry(string2));
            }

            int i = minecraft.textRenderer.getWidth(I18n.translate(keyBinding.getName()));
            if (i > this.maxKeyNameLength) {
                this.maxKeyNameLength = i;
            }

            this.addEntry(new ControlsListWidget.KeyBindingEntry(keyBinding));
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
    public abstract static class C_6257154 extends ObjectListWidget.Entry<ControlsListWidget.C_6257154> {
    }

    @Environment(EnvType.CLIENT)
    public class CategoryEntry extends ControlsListWidget.C_6257154 {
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
                .draw(this.name, ControlsListWidget.this.minecraft.screen.width / 2 - this.nameWidth / 2, j + m - 9 - 1, 16777215);
        }

        @Override
        public boolean changeFocus(boolean bl) {
            return false;
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return Collections.emptyList();
        }
    }

    @Environment(EnvType.CLIENT)
    public class KeyBindingEntry extends ControlsListWidget.C_6257154 {
        private final KeyBinding keyBinding;
        private final String name;
        private final C_0818095 keyBindingButton;
        private final C_0818095 resetButton;

        private KeyBindingEntry(final KeyBinding keyBinding) {
            this.keyBinding = keyBinding;
            this.name = I18n.translate(keyBinding.getName());
            this.keyBindingButton = new C_0818095(0, 0, 75, 20, this.name, c_0818095 -> ControlsListWidget.this.parent.selectedKeyBinding = keyBinding) {
                @Override
                protected String getNarrationMessage() {
                    return keyBinding.isUnbound()
                        ? I18n.translate("narrator.controls.unbound", KeyBindingEntry.this.name)
                        : I18n.translate("narrator.controls.bound", KeyBindingEntry.this.name, super.getNarrationMessage());
                }
            };
            this.resetButton = new C_0818095(0, 0, 50, 20, I18n.translate("controls.reset"), c_0818095 -> {
                ControlsListWidget.this.minecraft.options.setKeyCode(keyBinding, keyBinding.getDefaultKey());
                KeyBinding.resetMapping();
            }) {
                @Override
                protected String getNarrationMessage() {
                    return I18n.translate("narrator.controls.reset", KeyBindingEntry.this.name);
                }
            };
        }

        @Override
        public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            boolean bl2 = ControlsListWidget.this.parent.selectedKeyBinding == this.keyBinding;
            ControlsListWidget.this.minecraft.textRenderer.draw(this.name, k + 90 - ControlsListWidget.this.maxKeyNameLength, j + m / 2 - 9 / 2, 16777215);
            this.resetButton.x = k + 190;
            this.resetButton.y = j;
            this.resetButton.active = !this.keyBinding.isDefault();
            this.resetButton.render(n, o, f);
            this.keyBindingButton.x = k + 105;
            this.keyBindingButton.y = j;
            this.keyBindingButton.setMessage(this.keyBinding.getDisplayName());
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
                this.keyBindingButton.setMessage(Formatting.WHITE + "> " + Formatting.YELLOW + this.keyBindingButton.getMessage() + Formatting.WHITE + " <");
            } else if (bl3) {
                this.keyBindingButton.setMessage(Formatting.RED + this.keyBindingButton.getMessage());
            }

            this.keyBindingButton.render(n, o, f);
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return ImmutableList.of(this.keyBindingButton, this.resetButton);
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

