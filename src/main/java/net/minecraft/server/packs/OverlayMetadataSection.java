package net.minecraft.server.packs;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.regex.Pattern;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.InclusiveRange;

public record OverlayMetadataSection(List<OverlayEntry> overlays) {
    private static final Pattern DIR_VALIDATOR = Pattern.compile("[-_a-zA-Z0-9.]+");
    private static final Codec<OverlayMetadataSection> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(OverlayMetadataSection.OverlayEntry.CODEC.listOf().fieldOf("entries").forGetter(OverlayMetadataSection::overlays)).apply(instance, (Function)(OverlayMetadataSection::new));
    });
    public static final MetadataSectionType<OverlayMetadataSection> TYPE;

    public OverlayMetadataSection(List<OverlayEntry> list) {
        this.overlays = list;
    }

    private static DataResult<String> validateOverlayDir(String string) {
        return !DIR_VALIDATOR.matcher(string).matches() ? DataResult.error(() -> {
            return string + " is not accepted directory name";
        }) : DataResult.success(string);
    }

    public List<String> overlaysForVersion(int i) {
        return this.overlays.stream().filter((overlayEntry) -> {
            return overlayEntry.isApplicable(i);
        }).map(OverlayEntry::overlay).toList();
    }

    public List<OverlayEntry> overlays() {
        return this.overlays;
    }

    static {
        TYPE = MetadataSectionType.fromCodec("overlays", CODEC);
    }

    public static record OverlayEntry(InclusiveRange<Integer> format, String overlay) {
        static final Codec<OverlayEntry> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(InclusiveRange.codec(Codec.INT).fieldOf("formats").forGetter(OverlayEntry::format), ExtraCodecs.validate((Codec)Codec.STRING, OverlayMetadataSection::validateOverlayDir).fieldOf("directory").forGetter(OverlayEntry::overlay)).apply(instance, (BiFunction)(OverlayEntry::new));
        });

        public OverlayEntry(InclusiveRange<Integer> inclusiveRange, String string) {
            this.format = inclusiveRange;
            this.overlay = string;
        }

        public boolean isApplicable(int i) {
            return this.format.isValueInRange(i);
        }

        public InclusiveRange<Integer> format() {
            return this.format;
        }

        public String overlay() {
            return this.overlay;
        }
    }
}

