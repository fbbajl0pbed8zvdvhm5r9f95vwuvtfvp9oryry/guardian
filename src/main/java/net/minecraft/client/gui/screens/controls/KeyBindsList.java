package net.minecraft.client.gui.screens.controls;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import org.apache.commons.lang3.ArrayUtils;

@Environment(EnvType.CLIENT)
public class KeyBindsList extends ContainerObjectSelectionList<KeyBindsList.Entry> {
    final KeyBindsScreen keyBindsScreen;
    int maxNameWidth;

    public KeyBindsList(KeyBindsScreen keyBindsScreen, Minecraft minecraft) {
        super(minecraft, keyBindsScreen.width + 45, keyBindsScreen.height, 20, keyBindsScreen.height - 32, 20);
        this.keyBindsScreen = keyBindsScreen;
        KeyMapping[] keyMappings = ArrayUtils.clone(minecraft.options.keyMappings);
        Arrays.sort(keyMappings);
        String string = null;

        for (KeyMapping keyMapping : keyMappings) {
            String string2 = keyMapping.getCategory();
            if (!string2.equals(string)) {
                string = string2;
                this.addEntry(new KeyBindsList.CategoryEntry(new TranslatableComponent(string2)));
            }

            Component component = new TranslatableComponent(keyMapping.getName());
            int i = minecraft.font.width(component);
            if (i > this.maxNameWidth) {
                this.maxNameWidth = i;
            }

            this.addEntry(new KeyBindsList.KeyEntry(keyMapping, component));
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
    public class CategoryEntry extends KeyBindsList.Entry {
        final Component name;
        private final int width;

        public CategoryEntry(Component name) {
            this.name = name;
            this.width = KeyBindsList.this.minecraft.font.width(this.name);
        }

        @Override
        public void render(
            PoseStack poseStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick
        ) {
            KeyBindsList.this.minecraft
                .font
                .draw(poseStack, this.name, KeyBindsList.this.minecraft.screen.width / 2 - this.width / 2, top + height - 9 - 1, 16777215);
        }

        @Override
        public boolean changeFocus(boolean focus) {
            return false;
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return Collections.emptyList();
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return ImmutableList.of(new NarratableEntry() {
                @Override
                public NarratableEntry.NarrationPriority narrationPriority() {
                    return NarratableEntry.NarrationPriority.HOVERED;
                }

                @Override
                public void updateNarration(NarrationElementOutput narrationElementOutput) {
                    narrationElementOutput.add(NarratedElementType.TITLE, CategoryEntry.this.name);
                }
            });
        }
    }

    @Environment(EnvType.CLIENT)
    public abstract static class Entry extends ContainerObjectSelectionList.Entry<KeyBindsList.Entry> {
    }

    @Environment(EnvType.CLIENT)
    public class KeyEntry extends KeyBindsList.Entry {
        /**
         * The keybinding specified for this KeyEntry
         */
        private final KeyMapping key;
        /**
         * The localized key description for this KeyEntry
         */
        private final Component name;
        private final Button changeButton;
        private final Button resetButton;

        KeyEntry(final KeyMapping key, final Component name) {
            this.key = key;
            this.name = name;
            this.changeButton = new Button(0, 0, 75, 20, name, button -> KeyBindsList.this.keyBindsScreen.selectedKey = key) {
                @Override
                protected MutableComponent createNarrationMessage() {
                    return key.isUnbound()
                        ? new TranslatableComponent("narrator.controls.unbound", name)
                        : new TranslatableComponent("narrator.controls.bound", name, super.createNarrationMessage());
                }
            };
            this.resetButton = new Button(0, 0, 50, 20, new TranslatableComponent("controls.reset"), button -> {
                KeyBindsList.this.minecraft.options.setKey(key, key.getDefaultKey());
                KeyMapping.resetMapping();
            }) {
                @Override
                protected MutableComponent createNarrationMessage() {
                    return new TranslatableComponent("narrator.controls.reset", name);
                }
            };
        }

        @Override
        public void render(
            PoseStack poseStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick
        ) {
            boolean bl = KeyBindsList.this.keyBindsScreen.selectedKey == this.key;
            float var10003 = left + 90 - KeyBindsList.this.maxNameWidth;
            KeyBindsList.this.minecraft.font.draw(poseStack, this.name, var10003, top + height / 2 - 9 / 2, 16777215);
            this.resetButton.x = left + 190;
            this.resetButton.y = top;
            this.resetButton.active = !this.key.isDefault();
            this.resetButton.render(poseStack, mouseX, mouseY, partialTick);
            this.changeButton.x = left + 105;
            this.changeButton.y = top;
            this.changeButton.setMessage(this.key.getTranslatedKeyMessage());
            boolean bl2 = false;
            if (!this.key.isUnbound()) {
                for (KeyMapping keyMapping : KeyBindsList.this.minecraft.options.keyMappings) {
                    if (keyMapping != this.key && this.key.same(keyMapping)) {
                        bl2 = true;
                        break;
                    }
                }
            }

            if (bl) {
                this.changeButton
                    .setMessage(
                        new TextComponent("> ")
                            .append(this.changeButton.getMessage().copy().withStyle(ChatFormatting.YELLOW))
                            .append(" <")
                            .withStyle(ChatFormatting.YELLOW)
                    );
            } else if (bl2) {
                this.changeButton.setMessage(this.changeButton.getMessage().copy().withStyle(ChatFormatting.RED));
            }

            this.changeButton.render(poseStack, mouseX, mouseY, partialTick);
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return ImmutableList.of(this.changeButton, this.resetButton);
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return ImmutableList.of(this.changeButton, this.resetButton);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            return this.changeButton.mouseClicked(mouseX, mouseY, button) ? true : this.resetButton.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        public boolean mouseReleased(double mouseX, double mouseY, int button) {
            return this.changeButton.mouseReleased(mouseX, mouseY, button) || this.resetButton.mouseReleased(mouseX, mouseY, button);
        }
    }
}

