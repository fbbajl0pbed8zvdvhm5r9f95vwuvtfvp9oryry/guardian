package net.minecraft.text;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.client.texture.atlas.Atlases;
import net.minecraft.util.Identifier;

public record ObjectTextContent(ObjectTextContent.Contents contents) implements TextContent {
    private static final String REPLACEMENT = Character.toString('￼');
    public static final MapCodec<ObjectTextContent> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(ObjectTextContent.Contents.SPRITE_CODEC.forGetter(ObjectTextContent::contents)).apply(instance, ObjectTextContent::new)
    );
    public static final TextContent.Type<ObjectTextContent> TYPE = new TextContent.Type<>(CODEC, "object");

    @Override
    public TextContent.Type<?> getType() {
        return TYPE;
    }

    @Override
    public <T> Optional<T> visit(StringVisitable.Visitor<T> visitor) {
        return visitor.accept(this.contents.asText());
    }

    @Override
    public <T> Optional<T> visit(StringVisitable.StyledVisitor<T> visitor, Style style) {
        return visitor.accept(style.withFont(this.contents.spriteSource()), REPLACEMENT);
    }

    public interface Contents {
        MapCodec<ObjectTextContent.Contents> SPRITE_CODEC = ObjectTextContent.SpriteContents.CODEC
            .flatXmap(
                DataResult::success,
                contents -> contents instanceof ObjectTextContent.SpriteContents spriteContents
                    ? DataResult.success(spriteContents)
                    : DataResult.error(() -> "Unknown object contents: " + contents)
            );

        StyleSpriteSource spriteSource();

        String asText();
    }

    public record SpriteContents(Identifier atlas, Identifier sprite) implements ObjectTextContent.Contents {
        public static final Identifier DEFAULT_ATLAS = Atlases.BLOCKS;
        public static final MapCodec<ObjectTextContent.SpriteContents> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Identifier.CODEC.optionalFieldOf("atlas", DEFAULT_ATLAS).forGetter(ObjectTextContent.SpriteContents::atlas),
                    Identifier.CODEC.fieldOf("sprite").forGetter(ObjectTextContent.SpriteContents::sprite)
                )
                .apply(instance, ObjectTextContent.SpriteContents::new)
        );

        @Override
        public StyleSpriteSource spriteSource() {
            return new StyleSpriteSource.Sprite(this.atlas, this.sprite);
        }

        private static String getShortIdString(Identifier id) {
            return id.getNamespace().equals("minecraft") ? id.getPath() : id.toString();
        }

        @Override
        public String asText() {
            String string = getShortIdString(this.sprite);
            return this.atlas.equals(DEFAULT_ATLAS) ? "[" + string + "]" : "[" + string + "@" + getShortIdString(this.atlas) + "]";
        }
    }
}

