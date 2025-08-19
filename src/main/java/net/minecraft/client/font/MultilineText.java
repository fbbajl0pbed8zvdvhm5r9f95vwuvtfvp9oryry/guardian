package net.minecraft.client.font;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Language;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public interface MultilineText {
    MultilineText EMPTY = new MultilineText() {
        @Override
        public int draw(DrawContext context, MultilineText.Alignment alignment, int x, int y, int lineHeight, boolean bl, int color) {
            return y;
        }

        @Override
        public Style getStyleAt(MultilineText.Alignment alignment, int baseX, int baseY, int lineHeight, double mouseX, double mouseY) {
            return null;
        }

        @Override
        public int getLineCount() {
            return 0;
        }

        @Override
        public int getMaxWidth() {
            return 0;
        }
    };

    static MultilineText create(TextRenderer renderer, Text... texts) {
        return create(renderer, Integer.MAX_VALUE, Integer.MAX_VALUE, texts);
    }

    static MultilineText create(TextRenderer renderer, int maxWidth, Text... texts) {
        return create(renderer, maxWidth, Integer.MAX_VALUE, texts);
    }

    static MultilineText create(TextRenderer renderer, Text text, int maxWidth) {
        return create(renderer, maxWidth, Integer.MAX_VALUE, text);
    }

    static MultilineText create(final TextRenderer renderer, final int maxWidth, final int maxLines, final Text... texts) {
        return texts.length == 0
            ? EMPTY
            : new MultilineText() {
                @Nullable
                private List<MultilineText.Line> lines;
                @Nullable
                private Language language;

                @Override
                public int draw(DrawContext context, MultilineText.Alignment alignment, int x, int y, int lineHeight, boolean bl, int color) {
                    int i = y;

                    for (MultilineText.Line line : this.getLines()) {
                        int j = alignment.getAdjustedX(x, line.width);
                        context.drawTextWithShadow(renderer, line.text, j, i, color);
                        i += lineHeight;
                    }

                    return i;
                }

                @Nullable
                @Override
                public Style getStyleAt(MultilineText.Alignment alignment, int baseX, int baseY, int lineHeight, double mouseX, double mouseY) {
                    List<MultilineText.Line> list = this.getLines();
                    int i = MathHelper.floor((mouseY - baseY) / lineHeight);
                    if (i >= 0 && i < list.size()) {
                        MultilineText.Line line = list.get(i);
                        int j = alignment.getAdjustedX(baseX, line.width);
                        if (mouseX < j) {
                            return null;
                        }

                        int k = MathHelper.floor(mouseX - j);
                        return renderer.getTextHandler().getStyleAt(line.text, k);
                    } else {
                        return null;
                    }
                }

                private List<MultilineText.Line> getLines() {
                    Language language = Language.getInstance();
                    if (this.lines != null && language == this.language) {
                        return this.lines;
                    }

                    this.language = language;
                    List<StringVisitable> list = new ArrayList<>();

                    for (Text text : texts) {
                        list.addAll(renderer.wrapLinesWithoutLanguage(text, maxWidth));
                    }

                    this.lines = new ArrayList<>();
                    int i = Math.min(list.size(), maxLines);
                    List<StringVisitable> list2 = list.subList(0, i);

                    for (int j = 0; j < list2.size(); j++) {
                        StringVisitable stringVisitable = list2.get(j);
                        OrderedText orderedText = Language.getInstance().reorder(stringVisitable);
                        if (j == list2.size() - 1 && i == maxLines && i != list.size()) {
                            StringVisitable stringVisitable2 = renderer.trimToWidth(
                                stringVisitable, renderer.getWidth(stringVisitable) - renderer.getWidth(ScreenTexts.ELLIPSIS)
                            );
                            StringVisitable stringVisitable3 = StringVisitable.concat(stringVisitable2, ScreenTexts.ELLIPSIS);
                            this.lines.add(new MultilineText.Line(Language.getInstance().reorder(stringVisitable3), renderer.getWidth(stringVisitable3)));
                        } else {
                            this.lines.add(new MultilineText.Line(orderedText, renderer.getWidth(orderedText)));
                        }
                    }

                    return this.lines;
                }

                @Override
                public int getLineCount() {
                    return this.getLines().size();
                }

                @Override
                public int getMaxWidth() {
                    return Math.min(maxWidth, this.getLines().stream().mapToInt(MultilineText.Line::width).max().orElse(0));
                }
            };
    }

    int draw(DrawContext context, MultilineText.Alignment alignment, int x, int y, int lineHeight, boolean bl, int color);

    @Nullable
    Style getStyleAt(MultilineText.Alignment alignment, int baseX, int baseY, int lineHeight, double mouseX, double mouseY);

    int getLineCount();

    int getMaxWidth();

    @Environment(EnvType.CLIENT)
    enum Alignment {
        LEFT {
            @Override
            int getAdjustedX(int x, int width) {
                return x;
            }
        },
        CENTER {
            @Override
            int getAdjustedX(int x, int width) {
                return x - width / 2;
            }
        },
        RIGHT {
            @Override
            int getAdjustedX(int x, int width) {
                return x - width;
            }
        };

        abstract int getAdjustedX(int x, int width);
    }

    @Environment(EnvType.CLIENT)
    record Line(OrderedText text, int width) {
    }
}

