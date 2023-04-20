package net.minecraft.client.gui.components;

import com.google.common.collect.ImmutableList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

@Environment(EnvType.CLIENT)
public interface MultiLineLabel {
    MultiLineLabel EMPTY = new MultiLineLabel() {
        public int renderCentered(GuiGraphics guiGraphics, int i, int j) {
            return j;
        }

        public int renderCentered(GuiGraphics guiGraphics, int i, int j, int k, int l) {
            return j;
        }

        public int renderLeftAligned(GuiGraphics guiGraphics, int i, int j, int k, int l) {
            return j;
        }

        public int renderLeftAlignedNoShadow(GuiGraphics guiGraphics, int i, int j, int k, int l) {
            return j;
        }

        public void renderBackgroundCentered(GuiGraphics guiGraphics, int i, int j, int k, int l, int m) {
        }

        public int getLineCount() {
            return 0;
        }

        public int getWidth() {
            return 0;
        }
    };

    static MultiLineLabel create(Font font, FormattedText formattedText, int i) {
        return createFixed(font, (List)font.split(formattedText, i).stream().map((formattedCharSequence) -> {
            return new TextWithWidth(formattedCharSequence, font.width(formattedCharSequence));
        }).collect(ImmutableList.toImmutableList()));
    }

    static MultiLineLabel create(Font font, FormattedText formattedText, int i, int j) {
        return createFixed(font, (List)font.split(formattedText, i).stream().limit((long)j).map((formattedCharSequence) -> {
            return new TextWithWidth(formattedCharSequence, font.width(formattedCharSequence));
        }).collect(ImmutableList.toImmutableList()));
    }

    static MultiLineLabel create(Font font, Component... components) {
        return createFixed(font, (List)Arrays.stream(components).map(Component::getVisualOrderText).map((formattedCharSequence) -> {
            return new TextWithWidth(formattedCharSequence, font.width(formattedCharSequence));
        }).collect(ImmutableList.toImmutableList()));
    }

    static MultiLineLabel create(Font font, List<Component> list) {
        return createFixed(font, (List)list.stream().map(Component::getVisualOrderText).map((formattedCharSequence) -> {
            return new TextWithWidth(formattedCharSequence, font.width(formattedCharSequence));
        }).collect(ImmutableList.toImmutableList()));
    }

    static MultiLineLabel createFixed(final Font font, final List<TextWithWidth> list) {
        return list.isEmpty() ? EMPTY : new MultiLineLabel() {
            private final int width = list.stream().mapToInt((textWithWidth) -> {
                return textWithWidth.width;
            }).max().orElse(0);

            public int renderCentered(GuiGraphics guiGraphics, int i, int j) {
                Objects.requireNonNull(font);
                return this.renderCentered(guiGraphics, i, j, 9, 16777215);
            }

            public int renderCentered(GuiGraphics guiGraphics, int i, int j, int k, int l) {
                int m = j;

                for(Iterator var7 = list.iterator(); var7.hasNext(); m += k) {
                    TextWithWidth textWithWidth = (TextWithWidth)var7.next();
                    guiGraphics.drawString(font, textWithWidth.text, i - textWithWidth.width / 2, m, l);
                }

                return m;
            }

            public int renderLeftAligned(GuiGraphics guiGraphics, int i, int j, int k, int l) {
                int m = j;

                for(Iterator var7 = list.iterator(); var7.hasNext(); m += k) {
                    TextWithWidth textWithWidth = (TextWithWidth)var7.next();
                    guiGraphics.drawString(font, textWithWidth.text, i, m, l);
                }

                return m;
            }

            public int renderLeftAlignedNoShadow(GuiGraphics guiGraphics, int i, int j, int k, int l) {
                int m = j;

                for(Iterator var7 = list.iterator(); var7.hasNext(); m += k) {
                    TextWithWidth textWithWidth = (TextWithWidth)var7.next();
                    guiGraphics.drawString(font, textWithWidth.text, i, m, l, false);
                }

                return m;
            }

            public void renderBackgroundCentered(GuiGraphics guiGraphics, int i, int j, int k, int l, int m) {
                int n = list.stream().mapToInt((textWithWidth) -> {
                    return textWithWidth.width;
                }).max().orElse(0);
                if (n > 0) {
                    guiGraphics.fill(i - n / 2 - l, j - l, i + n / 2 + l, j + list.size() * k + l, m);
                }

            }

            public int getLineCount() {
                return list.size();
            }

            public int getWidth() {
                return this.width;
            }
        };
    }

    int renderCentered(GuiGraphics var1, int var2, int var3);

    int renderCentered(GuiGraphics var1, int var2, int var3, int var4, int var5);

    int renderLeftAligned(GuiGraphics var1, int var2, int var3, int var4, int var5);

    int renderLeftAlignedNoShadow(GuiGraphics var1, int var2, int var3, int var4, int var5);

    void renderBackgroundCentered(GuiGraphics var1, int var2, int var3, int var4, int var5, int var6);

    int getLineCount();

    int getWidth();

    @Environment(EnvType.CLIENT)
    public static class TextWithWidth {
        final FormattedCharSequence text;
        final int width;

        TextWithWidth(FormattedCharSequence formattedCharSequence, int i) {
            this.text = formattedCharSequence;
            this.width = i;
        }
    }
}

