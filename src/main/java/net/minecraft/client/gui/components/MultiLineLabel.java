package net.minecraft.client.gui.components;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public interface MultiLineLabel {
    MultiLineLabel EMPTY = new MultiLineLabel() {
        @Override
        public int render(GuiGraphics guiGraphics, MultiLineLabel.Align align, int x, int y, int lineHeight, boolean unused, int color) {
            return y;
        }

        @Override
        public Style getStyle(MultiLineLabel.Align align, int x, int y, int height, double mouseX, double mouseY) {
            return null;
        }

        @Override
        public int getLineCount() {
            return 0;
        }

        @Override
        public int getWidth() {
            return 0;
        }
    };

    static MultiLineLabel create(Font font, Component... components) {
        return create(font, Integer.MAX_VALUE, Integer.MAX_VALUE, components);
    }

    static MultiLineLabel create(Font font, int maxWidth, Component... components) {
        return create(font, maxWidth, Integer.MAX_VALUE, components);
    }

    static MultiLineLabel create(Font font, Component component, int maxWidth) {
        return create(font, maxWidth, Integer.MAX_VALUE, component);
    }

    static MultiLineLabel create(final Font font, final int maxWidth, final int maxRows, final Component... components) {
        return components.length == 0
            ? EMPTY
            : new MultiLineLabel() {
                @Nullable
                private List<MultiLineLabel.TextAndWidth> cachedTextAndWidth;
                @Nullable
                private Language splitWithLanguage;

                @Override
                public int render(GuiGraphics guiGraphics, MultiLineLabel.Align align, int x, int y, int lineHeight, boolean unused, int color) {
                    int i = y;

                    for (MultiLineLabel.TextAndWidth textAndWidth : this.getSplitMessage()) {
                        int j = align.calculateLeft(x, textAndWidth.width);
                        guiGraphics.drawString(font, textAndWidth.text, j, i, color);
                        i += lineHeight;
                    }

                    return i;
                }

                @Nullable
                @Override
                public Style getStyle(MultiLineLabel.Align align, int x, int y, int height, double mouseX, double mouseY) {
                    List<MultiLineLabel.TextAndWidth> list = this.getSplitMessage();
                    int i = Mth.floor((mouseY - y) / height);
                    if (i >= 0 && i < list.size()) {
                        MultiLineLabel.TextAndWidth textAndWidth = list.get(i);
                        int j = align.calculateLeft(x, textAndWidth.width);
                        if (mouseX < j) {
                            return null;
                        }

                        int k = Mth.floor(mouseX - j);
                        return font.getSplitter().componentStyleAtWidth(textAndWidth.text, k);
                    } else {
                        return null;
                    }
                }

                private List<MultiLineLabel.TextAndWidth> getSplitMessage() {
                    Language language = Language.getInstance();
                    if (this.cachedTextAndWidth != null && language == this.splitWithLanguage) {
                        return this.cachedTextAndWidth;
                    }

                    this.splitWithLanguage = language;
                    List<FormattedText> list = new ArrayList<>();

                    for (Component component : components) {
                        list.addAll(font.splitIgnoringLanguage(component, maxWidth));
                    }

                    this.cachedTextAndWidth = new ArrayList<>();
                    int i = Math.min(list.size(), maxRows);
                    List<FormattedText> list2 = list.subList(0, i);

                    for (int j = 0; j < list2.size(); j++) {
                        FormattedText formattedText = list2.get(j);
                        FormattedCharSequence formattedCharSequence = Language.getInstance().getVisualOrder(formattedText);
                        if (j == list2.size() - 1 && i == maxRows && i != list.size()) {
                            FormattedText formattedText2 = font.substrByWidth(formattedText, font.width(formattedText) - font.width(CommonComponents.ELLIPSIS));
                            FormattedText formattedText3 = FormattedText.composite(formattedText2, CommonComponents.ELLIPSIS);
                            this.cachedTextAndWidth
                                .add(new MultiLineLabel.TextAndWidth(Language.getInstance().getVisualOrder(formattedText3), font.width(formattedText3)));
                        } else {
                            this.cachedTextAndWidth.add(new MultiLineLabel.TextAndWidth(formattedCharSequence, font.width(formattedCharSequence)));
                        }
                    }

                    return this.cachedTextAndWidth;
                }

                @Override
                public int getLineCount() {
                    return this.getSplitMessage().size();
                }

                @Override
                public int getWidth() {
                    return Math.min(maxWidth, this.getSplitMessage().stream().mapToInt(MultiLineLabel.TextAndWidth::width).max().orElse(0));
                }
            };
    }

    int render(GuiGraphics guiGraphics, MultiLineLabel.Align align, int x, int y, int lineHeight, boolean unused, int color);

    @Nullable
    Style getStyle(MultiLineLabel.Align align, int x, int y, int height, double mouseX, double mouseY);

    int getLineCount();

    int getWidth();

    @Environment(EnvType.CLIENT)
    enum Align {
        LEFT {
            @Override
            int calculateLeft(int x, int width) {
                return x;
            }
        },
        CENTER {
            @Override
            int calculateLeft(int x, int width) {
                return x - width / 2;
            }
        },
        RIGHT {
            @Override
            int calculateLeft(int x, int width) {
                return x - width;
            }
        };

        abstract int calculateLeft(int x, int width);
    }

    @Environment(EnvType.CLIENT)
    record TextAndWidth(FormattedCharSequence text, int width) {
    }
}

