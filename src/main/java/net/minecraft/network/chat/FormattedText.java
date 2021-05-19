package net.minecraft.network.chat;

import com.google.common.collect.ImmutableList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.Unit;

public interface FormattedText {
    Optional<Unit> STOP_ITERATION = Optional.of(Unit.INSTANCE);
    FormattedText EMPTY = new FormattedText() {
        public <T> Optional<T> visit(ContentConsumer<T> contentConsumer) {
            return Optional.empty();
        }

        public <T> Optional<T> visit(StyledContentConsumer<T> styledContentConsumer, Style style) {
            return Optional.empty();
        }
    };

    <T> Optional<T> visit(ContentConsumer<T> var1);

    <T> Optional<T> visit(StyledContentConsumer<T> var1, Style var2);

    static FormattedText of(final String string) {
        return new FormattedText() {
            public <T> Optional<T> visit(ContentConsumer<T> contentConsumer) {
                return contentConsumer.accept(string);
            }

            public <T> Optional<T> visit(StyledContentConsumer<T> styledContentConsumer, Style style) {
                return styledContentConsumer.accept(style, string);
            }
        };
    }

    static FormattedText of(final String string, final Style style) {
        return new FormattedText() {
            public <T> Optional<T> visit(ContentConsumer<T> contentConsumer) {
                return contentConsumer.accept(string);
            }

            public <T> Optional<T> visit(StyledContentConsumer<T> styledContentConsumer, Style stylex) {
                return styledContentConsumer.accept(style.applyTo(stylex), string);
            }
        };
    }

    static FormattedText composite(FormattedText... formattedTexts) {
        return composite((List)ImmutableList.copyOf((Object[])formattedTexts));
    }

    static FormattedText composite(final List<? extends FormattedText> list) {
        return new FormattedText() {
            public <T> Optional<T> visit(ContentConsumer<T> contentConsumer) {
                Iterator var2 = list.iterator();

                Optional optional;
                do {
                    if (!var2.hasNext()) {
                        return Optional.empty();
                    }

                    FormattedText formattedText = (FormattedText)var2.next();
                    optional = formattedText.visit(contentConsumer);
                } while(!optional.isPresent());

                return optional;
            }

            public <T> Optional<T> visit(StyledContentConsumer<T> styledContentConsumer, Style style) {
                Iterator var3 = list.iterator();

                Optional optional;
                do {
                    if (!var3.hasNext()) {
                        return Optional.empty();
                    }

                    FormattedText formattedText = (FormattedText)var3.next();
                    optional = formattedText.visit(styledContentConsumer, style);
                } while(!optional.isPresent());

                return optional;
            }
        };
    }

    default String getString() {
        StringBuilder stringBuilder = new StringBuilder();
        this.visit((string) -> {
            stringBuilder.append(string);
            return Optional.empty();
        });
        return stringBuilder.toString();
    }

    public interface ContentConsumer<T> {
        Optional<T> accept(String var1);
    }

    public interface StyledContentConsumer<T> {
        Optional<T> accept(Style var1, String var2);
    }
}

