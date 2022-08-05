package net.minecraft.network.chat;

import java.util.BitSet;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.network.FriendlyByteBuf;

public class FilterMask {
    public static final FilterMask FULLY_FILTERED = new FilterMask(new BitSet(0), FilterMask.Type.FULLY_FILTERED);
    public static final FilterMask PASS_THROUGH = new FilterMask(new BitSet(0), FilterMask.Type.PASS_THROUGH);
    private static final char HASH = '#';
    private final BitSet mask;
    private final FilterMask.Type type;

    private FilterMask(BitSet mask, FilterMask.Type type) {
        this.mask = mask;
        this.type = type;
    }

    public FilterMask(int size) {
        this(new BitSet(size), FilterMask.Type.PARTIALLY_FILTERED);
    }

    public static FilterMask read(FriendlyByteBuf buffer) {
        FilterMask.Type type = buffer.readEnum(FilterMask.Type.class);

        return switch (type) {
            case PASS_THROUGH -> PASS_THROUGH;
            case FULLY_FILTERED -> FULLY_FILTERED;
            case PARTIALLY_FILTERED -> new FilterMask(buffer.readBitSet(), FilterMask.Type.PARTIALLY_FILTERED);
        };
    }

    public static void write(FriendlyByteBuf buffer, FilterMask mask) {
        buffer.writeEnum(mask.type);
        if (mask.type == FilterMask.Type.PARTIALLY_FILTERED) {
            buffer.writeBitSet(mask.mask);
        }
    }

    public void setFiltered(int bitIndex) {
        this.mask.set(bitIndex);
    }

    @Nullable
    public String apply(String text) {
        return switch (this.type) {
            case PASS_THROUGH -> text;
            case FULLY_FILTERED -> null;
            case PARTIALLY_FILTERED -> {
                char[] cs = text.toCharArray();

                for (int i = 0; i < cs.length && i < this.mask.length(); i++) {
                    if (this.mask.get(i)) {
                        cs[i] = '#';
                    }
                }

                yield new String(cs);
            }
        };
    }

    @Nullable
    public Component apply(ChatMessageContent content) {
        String string = content.plain();
        return Util.mapNullable(this.apply(string), Component::literal);
    }

    public boolean isEmpty() {
        return this.type == FilterMask.Type.PASS_THROUGH;
    }

    public boolean isFullyFiltered() {
        return this.type == FilterMask.Type.FULLY_FILTERED;
    }

    enum Type {
        PASS_THROUGH,
        FULLY_FILTERED,
        PARTIALLY_FILTERED;
    }
}

