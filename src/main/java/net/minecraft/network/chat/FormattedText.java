package net.minecraft.network.chat;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Unit;

public interface FormattedText {
    Optional<Unit> STOP_ITERATION = Optional.of(Unit.INSTANCE);
    FormattedText EMPTY = new FormattedText() {
        @Override
        public <T> Optional<T> visit(FormattedText.ContentConsumer<T> acceptor) {
            return Optional.empty();
        }

        @Environment(EnvType.CLIENT)
        @Override
        public <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> acceptor, Style style) {
            return Optional.empty();
        }
    };

    <T> Optional<T> visit(FormattedText.ContentConsumer<T> acceptor);

    @Environment(EnvType.CLIENT)
    <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> acceptor, Style style);

    static FormattedText of(final String string) {
        return new FormattedText() {
            @Override
            public <T> Optional<T> visit(FormattedText.ContentConsumer<T> acceptor) {
                return acceptor.accept(string);
            }

            @Environment(EnvType.CLIENT)
            @Override
            public <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> acceptor, Style style) {
                return acceptor.accept(style, string);
            }
        };
    }

    /**
     * Get the plain text of this FormattedText, without any styling or formatting codes.
     */
    default String getString() {
        StringBuilder stringBuilder = new StringBuilder();
        this.visit(string -> {
            stringBuilder.append(string);
            return Optional.empty();
        });
        return stringBuilder.toString();
    }

    @Environment(EnvType.CLIENT)
    static FormattedText of(final String string, final Style style) {
        return new FormattedText() {
            @Override
            public <T> Optional<T> visit(FormattedText.ContentConsumer<T> acceptor) {
                return acceptor.accept(string);
            }

            @Override
            public <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> acceptor, Style stylex) {
                return acceptor.accept(style.applyTo(style), string);
            }
        };
    }

    @Environment(EnvType.CLIENT)
    static FormattedText composite(FormattedText... elements) {
        return composite(ImmutableList.copyOf(elements));
    }

    @Environment(EnvType.CLIENT)
    static FormattedText composite(final List<FormattedText> elements) {
        return new FormattedText() {
            @Override
            public <T> Optional<T> visit(FormattedText.ContentConsumer<T> acceptor) {
                for (FormattedText formattedText : elements) {
                    Optional<T> optional = formattedText.visit(acceptor);
                    if (optional.isPresent()) {
                        return optional;
                    }
                }

                return Optional.empty();
            }

            @Override
            public <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> acceptor, Style style) {
                for (FormattedText formattedText : elements) {
                    Optional<T> optional = formattedText.visit(acceptor, style);
                    if (optional.isPresent()) {
                        return optional;
                    }
                }

                return Optional.empty();
            }
        };
    }

    interface ContentConsumer<T> {
        Optional<T> accept(String content);
    }

    @Environment(EnvType.CLIENT)
    interface StyledContentConsumer<T> {
        Optional<T> accept(Style style, String content);
    }
}

