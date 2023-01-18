package net.minecraft.client.gui.screens.controls;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import org.apache.commons.lang3.ArrayUtils;

@Environment(EnvType.CLIENT)
public class KeyBindsList extends ContainerObjectSelectionList<Entry> {
    final KeyBindsScreen keyBindsScreen;
    int maxNameWidth;

    public KeyBindsList(KeyBindsScreen keyBindsScreen, Minecraft minecraft) {
        super(minecraft, keyBindsScreen.width + 45, keyBindsScreen.height, 20, keyBindsScreen.height - 32, 20);
        this.keyBindsScreen = keyBindsScreen;
        KeyMapping[] keyMappings = (KeyMapping[])ArrayUtils.clone((Object[])minecraft.options.keyMappings);
        Arrays.sort(keyMappings);
        String string = null;
        KeyMapping[] var5 = keyMappings;
        int var6 = keyMappings.length;

        for(int var7 = 0; var7 < var6; ++var7) {
            KeyMapping keyMapping = var5[var7];
            String string2 = keyMapping.getCategory();
            if (!string2.equals(string)) {
                string = string2;
                this.addEntry(new CategoryEntry(Component.translatable(string2)));
            }

            Component component = Component.translatable(keyMapping.getName());
            int i = minecraft.font.width((FormattedText)component);
            if (i > this.maxNameWidth) {
                this.maxNameWidth = i;
            }

            this.addEntry(new KeyEntry(keyMapping, component));
        }

    }

    protected int getScrollbarPosition() {
        return super.getScrollbarPosition() + 15;
    }

    public int getRowWidth() {
        return super.getRowWidth() + 32;
    }

    @Environment(EnvType.CLIENT)
    public class CategoryEntry extends Entry {
        final Component name;
        private final int width;

        public CategoryEntry(Component component) {
            this.name = component;
            this.width = KeyBindsList.this.minecraft.font.width((FormattedText)this.name);
        }

        public void render(PoseStack poseStack, int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            Font var10000 = KeyBindsList.this.minecraft.font;
            Component var10002 = this.name;
            float var10003 = (float)(KeyBindsList.this.minecraft.screen.width / 2 - this.width / 2);
            int var10004 = j + m;
            Objects.requireNonNull(KeyBindsList.this.minecraft.font);
            var10000.draw(poseStack, var10002, var10003, (float)(var10004 - 9 - 1), 16777215);
        }

        @Nullable
        public ComponentPath nextFocusPath(FocusNavigationEvent focusNavigationEvent) {
            return null;
        }

        public List<? extends GuiEventListener> children() {
            return Collections.emptyList();
        }

        public List<? extends NarratableEntry> narratables() {
            return ImmutableList.of(new NarratableEntry() {
                public NarratableEntry.NarrationPriority narrationPriority() {
                    return NarratableEntry.NarrationPriority.HOVERED;
                }

                public void updateNarration(NarrationElementOutput narrationElementOutput) {
                    narrationElementOutput.add(NarratedElementType.TITLE, CategoryEntry.this.name);
                }
            });
        }

        void onMappingChanged() {
        }
    }

    @Environment(EnvType.CLIENT)
    public class KeyEntry extends Entry {
        private final KeyMapping key;
        private final Component name;
        private final Button changeButton;
        private final Button resetButton;

        KeyEntry(KeyMapping keyMapping, Component component) {
            this.key = keyMapping;
            this.name = component;
            this.changeButton = Button.builder(component, (button) -> {
                KeyBindsList.this.keyBindsScreen.selectedKey = keyMapping;
            }).bounds(0, 0, 75, 20).createNarration((supplier) -> {
                return keyMapping.isUnbound() ? Component.translatable("narrator.controls.unbound", component) : Component.translatable("narrator.controls.bound", component, supplier.get());
            }).build();
            this.resetButton = Button.builder(Component.translatable("controls.reset"), (button) -> {
                KeyBindsList.this.minecraft.options.setKey(keyMapping, keyMapping.getDefaultKey());
                KeyMapping.resetMapping();
                this.onMappingChanged();
            }).bounds(0, 0, 50, 20).createNarration((supplier) -> {
                return Component.translatable("narrator.controls.reset", component);
            }).build();
            this.onMappingChanged();
        }

        public void render(PoseStack poseStack, int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            boolean bl2 = KeyBindsList.this.keyBindsScreen.selectedKey == this.key;
            Font var10000 = KeyBindsList.this.minecraft.font;
            Component var10002 = this.name;
            float var10003 = (float)(k + 90 - KeyBindsList.this.maxNameWidth);
            int var10004 = j + m / 2;
            Objects.requireNonNull(KeyBindsList.this.minecraft.font);
            var10000.draw(poseStack, var10002, var10003, (float)(var10004 - 9 / 2), 16777215);
            this.resetButton.setX(k + 190);
            this.resetButton.setY(j);
            this.resetButton.render(poseStack, n, o, f);
            this.changeButton.setX(k + 105);
            this.changeButton.setY(j);
            this.changeButton.setMessage(this.key.getTranslatedKeyMessage());
            boolean bl3 = false;
            int q;
            if (!this.key.isUnbound()) {
                KeyMapping[] var13 = KeyBindsList.this.minecraft.options.keyMappings;
                q = var13.length;

                for(int var15 = 0; var15 < q; ++var15) {
                    KeyMapping keyMapping = var13[var15];
                    if (keyMapping != this.key && this.key.same(keyMapping)) {
                        bl3 = true;
                        break;
                    }
                }
            }

            if (bl2) {
                this.changeButton.setMessage(Component.literal("> ").append((Component)this.changeButton.getMessage().copy().withStyle(ChatFormatting.WHITE, ChatFormatting.UNDERLINE)).append(" <").withStyle(ChatFormatting.YELLOW));
            } else if (bl3) {
                this.changeButton.setMessage(Component.literal("[ ").append((Component)this.changeButton.getMessage().copy().withStyle(ChatFormatting.WHITE)).append(" ]").withStyle(ChatFormatting.RED));
            }

            if (bl3) {
                int p = true;
                q = this.changeButton.getX() - 6;
                GuiComponent.fill(poseStack, q, j + 2, q + 3, j + m + 2, ChatFormatting.RED.getColor() | -16777216);
            }

            this.changeButton.render(poseStack, n, o, f);
        }

        public List<? extends GuiEventListener> children() {
            return ImmutableList.of(this.changeButton, this.resetButton);
        }

        public List<? extends NarratableEntry> narratables() {
            return ImmutableList.of(this.changeButton, this.resetButton);
        }

        public boolean mouseClicked(double d, double e, int i) {
            if (this.changeButton.mouseClicked(d, e, i)) {
                return true;
            } else {
                return this.resetButton.mouseClicked(d, e, i);
            }
        }

        public boolean mouseReleased(double d, double e, int i) {
            return this.changeButton.mouseReleased(d, e, i) || this.resetButton.mouseReleased(d, e, i);
        }

        void onMappingChanged() {
            this.resetButton.active = !this.key.isDefault();
        }
    }

    @Environment(EnvType.CLIENT)
    public abstract static class Entry extends ContainerObjectSelectionList.Entry<Entry> {
        abstract void onMappingChanged();
    }
}

