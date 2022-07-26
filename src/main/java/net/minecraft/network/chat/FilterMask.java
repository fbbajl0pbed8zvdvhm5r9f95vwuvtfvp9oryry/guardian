package net.minecraft.network.chat;

import java.util.BitSet;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.network.FriendlyByteBuf;

public class FilterMask {
    public static final FilterMask FULLY_FILTERED;
    public static final FilterMask PASS_THROUGH;
    private static final char HASH = '#';
    private final BitSet mask;
    private final Type type;

    private FilterMask(BitSet bitSet, Type type) {
        this.mask = bitSet;
        this.type = type;
    }

    public FilterMask(int i) {
        this(new BitSet(i), FilterMask.Type.PARTIALLY_FILTERED);
    }

    public static FilterMask read(FriendlyByteBuf friendlyByteBuf) {
        Type type = (Type)friendlyByteBuf.readEnum(Type.class);
        FilterMask var10000;
        switch (type) {
            case PASS_THROUGH:
                var10000 = PASS_THROUGH;
                break;
            case FULLY_FILTERED:
                var10000 = FULLY_FILTERED;
                break;
            case PARTIALLY_FILTERED:
                var10000 = new FilterMask(friendlyByteBuf.readBitSet(), FilterMask.Type.PARTIALLY_FILTERED);
                break;
            default:
                throw new IncompatibleClassChangeError();
        }

        return var10000;
    }

    public static void write(FriendlyByteBuf friendlyByteBuf, FilterMask filterMask) {
        friendlyByteBuf.writeEnum(filterMask.type);
        if (filterMask.type == FilterMask.Type.PARTIALLY_FILTERED) {
            friendlyByteBuf.writeBitSet(filterMask.mask);
        }

    }

    public void setFiltered(int i) {
        this.mask.set(i);
    }

    @Nullable
    public String apply(String string) {
        String var10000;
        switch (this.type) {
            case PASS_THROUGH:
                var10000 = string;
                break;
            case FULLY_FILTERED:
                var10000 = null;
                break;
            case PARTIALLY_FILTERED:
                char[] cs = string.toCharArray();

                for(int i = 0; i < cs.length && i < this.mask.length(); ++i) {
                    if (this.mask.get(i)) {
                        cs[i] = '#';
                    }
                }

                var10000 = new String(cs);
                break;
            default:
                throw new IncompatibleClassChangeError();
        }

        return var10000;
    }

    @Nullable
    public Component apply(ChatMessageContent chatMessageContent) {
        String string = chatMessageContent.plain();
        return (Component)Util.mapNullable(this.apply(string), Component::literal);
    }

    public boolean isEmpty() {
        return this.type == FilterMask.Type.PASS_THROUGH;
    }

    public boolean isFullyFiltered() {
        return this.type == FilterMask.Type.FULLY_FILTERED;
    }

    static {
        FULLY_FILTERED = new FilterMask(new BitSet(0), FilterMask.Type.FULLY_FILTERED);
        PASS_THROUGH = new FilterMask(new BitSet(0), FilterMask.Type.PASS_THROUGH);
    }

    private static enum Type {
        PASS_THROUGH,
        FULLY_FILTERED,
        PARTIALLY_FILTERED;
    }
}

