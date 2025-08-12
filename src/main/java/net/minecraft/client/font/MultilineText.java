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
        public int method_73212(DrawContext drawContext, MultilineText.class_11735 enum_, int i, int j, int k, boolean bl, int l) {
            return j;
        }

        @Override
        public Style getStyleAtCentered(MultilineText.class_11735 enum_, int y, int i, int j, double d, double e) {
            return null;
        }

        @Override
        public int count() {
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
                public int method_73212(DrawContext drawContext, MultilineText.class_11735 enum_, int i, int j, int k, boolean bl, int l) {
                    int m = j;

                    for (MultilineText.Line line : this.getLines()) {
                        int n = enum_.method_73214(i, line.width);
                        drawContext.drawTextWithShadow(renderer, line.text, n, m, l);
                        m += k;
                    }

                    return m;
                }

                @Nullable
                @Override
                public Style getStyleAtCentered(MultilineText.class_11735 enum_, int y, int i, int j, double d, double e) {
                    List<MultilineText.Line> list = this.getLines();
                    int k = MathHelper.floor((e - i) / j);
                    if (k >= 0 && k < list.size()) {
                        MultilineText.Line line = list.get(k);
                        int l = enum_.method_73214(y, line.width);
                        if (d < l) {
                            return null;
                        }

                        int m = MathHelper.floor(d - l);
                        return renderer.getTextHandler().getStyleAt(line.text, m);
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
                public int count() {
                    return this.getLines().size();
                }

                @Override
                public int getMaxWidth() {
                    return Math.min(maxWidth, this.getLines().stream().mapToInt(MultilineText.Line::width).max().orElse(0));
                }
            };
    }

    int method_73212(DrawContext drawContext, MultilineText.class_11735 enum_, int i, int j, int k, boolean bl, int l);

    @Nullable
    Style getStyleAtCentered(MultilineText.class_11735 enum_, int y, int i, int j, double d, double e);

    int count();

    int getMaxWidth();

    @Environment(EnvType.CLIENT)
    record Line(OrderedText text, int width) {
    }

    @Environment(EnvType.CLIENT)
    enum class_11735 {
        LEFT {
            @Override
            int method_73214(int i, int j) {
                return i;
            }
        },
        CENTER {
            @Override
            int method_73214(int i, int j) {
                return i - j / 2;
            }
        },
        RIGHT {
            @Override
            int method_73214(int i, int j) {
                return i - j;
            }
        };

        abstract int method_73214(int i, int j);
    }
}

