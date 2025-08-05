package net.minecraft.network.chat.contents;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;

public record ObjectContents(ObjectContents.ObjectInfo contents) implements ComponentContents {
    private static final String PLACEHOLDER = Character.toString('￼');
    public static final MapCodec<ObjectContents> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(ObjectContents.ObjectInfo.MAP_CODEC.forGetter(ObjectContents::contents)).apply(instance, ObjectContents::new)
    );
    public static final ComponentContents.Type<ObjectContents> TYPE = new ComponentContents.Type<>(CODEC, "object");

    @Override
    public ComponentContents.Type<?> type() {
        return TYPE;
    }

    @Override
    public <T> Optional<T> visit(FormattedText.ContentConsumer<T> contentConsumer) {
        return contentConsumer.accept(this.contents.description());
    }

    @Override
    public <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> styledContentConsumer, Style style) {
        return styledContentConsumer.accept(style.withFont(this.contents.updatedFont()), PLACEHOLDER);
    }

    public record AtlasSprite(ResourceLocation atlas, ResourceLocation sprite) implements ObjectContents.ObjectInfo {
        public static final ResourceLocation DEFAULT_ATLAS = AtlasIds.BLOCKS;
        public static final MapCodec<ObjectContents.AtlasSprite> MAP_CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    ResourceLocation.CODEC.optionalFieldOf("atlas", DEFAULT_ATLAS).forGetter(ObjectContents.AtlasSprite::atlas),
                    ResourceLocation.CODEC.fieldOf("sprite").forGetter(ObjectContents.AtlasSprite::sprite)
                )
                .apply(instance, ObjectContents.AtlasSprite::new)
        );

        @Override
        public FontDescription updatedFont() {
            return new FontDescription.AtlasSprite(this.atlas, this.sprite);
        }

        private static String toShortName(ResourceLocation resourceLocation) {
            return resourceLocation.getNamespace().equals("minecraft") ? resourceLocation.getPath() : resourceLocation.toString();
        }

        @Override
        public String description() {
            String string = toShortName(this.sprite);
            return this.atlas.equals(DEFAULT_ATLAS) ? "[" + string + "]" : "[" + string + "@" + toShortName(this.atlas) + "]";
        }
    }

    public interface ObjectInfo {
        MapCodec<ObjectContents.ObjectInfo> MAP_CODEC = ObjectContents.AtlasSprite.MAP_CODEC
            .flatXmap(
                DataResult::success,
                objectInfo -> objectInfo instanceof ObjectContents.AtlasSprite atlasSprite
                    ? DataResult.success(atlasSprite)
                    : DataResult.error(() -> "Unknown object contents: " + objectInfo)
            );

        FontDescription updatedFont();

        String description();
    }
}

