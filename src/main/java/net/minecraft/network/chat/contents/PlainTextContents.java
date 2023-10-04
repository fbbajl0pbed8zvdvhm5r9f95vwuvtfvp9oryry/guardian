package net.minecraft.network.chat.contents;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;

public interface PlainTextContents extends ComponentContents {
    MapCodec<PlainTextContents> CODEC = RecordCodecBuilder.mapCodec((instance) -> {
        return instance.group(Codec.STRING.fieldOf("text").forGetter(PlainTextContents::text)).apply(instance, (Function)(PlainTextContents::create));
    });
    ComponentContents.Type<PlainTextContents> TYPE = new ComponentContents.Type(CODEC, "text");
    PlainTextContents EMPTY = new PlainTextContents() {
        public String toString() {
            return "empty";
        }

        public String text() {
            return "";
        }
    };

    static PlainTextContents create(String string) {
        return (PlainTextContents)(string.isEmpty() ? EMPTY : new LiteralContents(string));
    }

    String text();

    default ComponentContents.Type<?> type() {
        return TYPE;
    }

    public static record LiteralContents(String text) implements PlainTextContents {
        public LiteralContents(String string) {
            this.text = string;
        }

        public <T> Optional<T> visit(FormattedText.ContentConsumer<T> contentConsumer) {
            return contentConsumer.accept(this.text);
        }

        public <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> styledContentConsumer, Style style) {
            return styledContentConsumer.accept(style, this.text);
        }

        public String toString() {
            return "literal{" + this.text + "}";
        }

        public String text() {
            return this.text;
        }
    }
}

