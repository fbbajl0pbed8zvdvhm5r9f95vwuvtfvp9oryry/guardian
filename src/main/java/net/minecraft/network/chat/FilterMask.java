package net.minecraft.network.chat;

import com.mojang.serialization.Codec;
import java.util.BitSet;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import org.apache.commons.lang3.StringUtils;

public class FilterMask {
    public static final Codec<FilterMask> CODEC = StringRepresentable.fromEnum(Type::values).dispatch(FilterMask::type, Type::codec);
    public static final FilterMask FULLY_FILTERED;
    public static final FilterMask PASS_THROUGH;
    public static final Style FILTERED_STYLE;
    static final Codec<FilterMask> PASS_THROUGH_CODEC;
    static final Codec<FilterMask> FULLY_FILTERED_CODEC;
    static final Codec<FilterMask> PARTIALLY_FILTERED_CODEC;
    private static final char HASH = '#';
    private final BitSet mask;
    private final Type type;

    private FilterMask(BitSet bitSet, Type type) {
        this.mask = bitSet;
        this.type = type;
    }

    private FilterMask(BitSet bitSet) {
        this.mask = bitSet;
        this.type = FilterMask.Type.PARTIALLY_FILTERED;
    }

    public FilterMask(int i) {
        this(new BitSet(i), FilterMask.Type.PARTIALLY_FILTERED);
    }

    private Type type() {
        return this.type;
    }

    private BitSet mask() {
        return this.mask;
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
    public Component applyWithFormatting(String string) {
        MutableComponent var10000;
        switch (this.type) {
            case PASS_THROUGH:
                var10000 = Component.literal(string);
                break;
            case FULLY_FILTERED:
                var10000 = null;
                break;
            case PARTIALLY_FILTERED:
                MutableComponent mutableComponent = Component.empty();
                int i = 0;
                boolean bl = this.mask.get(0);

                while(true) {
                    int j = bl ? this.mask.nextClearBit(i) : this.mask.nextSetBit(i);
                    j = j < 0 ? string.length() : j;
                    if (j == i) {
                        var10000 = mutableComponent;
                        return var10000;
                    }

                    if (bl) {
                        mutableComponent.append((Component)Component.literal(StringUtils.repeat('#', j - i)).withStyle(FILTERED_STYLE));
                    } else {
                        mutableComponent.append(string.substring(i, j));
                    }

                    bl = !bl;
                    i = j;
                }
            default:
                throw new IncompatibleClassChangeError();
        }

        return var10000;
    }

    public boolean isEmpty() {
        return this.type == FilterMask.Type.PASS_THROUGH;
    }

    public boolean isFullyFiltered() {
        return this.type == FilterMask.Type.FULLY_FILTERED;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            FilterMask filterMask = (FilterMask)object;
            return this.mask.equals(filterMask.mask) && this.type == filterMask.type;
        } else {
            return false;
        }
    }

    public int hashCode() {
        int i = this.mask.hashCode();
        i = 31 * i + this.type.hashCode();
        return i;
    }

    static {
        FULLY_FILTERED = new FilterMask(new BitSet(0), FilterMask.Type.FULLY_FILTERED);
        PASS_THROUGH = new FilterMask(new BitSet(0), FilterMask.Type.PASS_THROUGH);
        FILTERED_STYLE = Style.EMPTY.withColor(ChatFormatting.DARK_GRAY).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable("chat.filtered")));
        PASS_THROUGH_CODEC = Codec.unit((Object)PASS_THROUGH);
        FULLY_FILTERED_CODEC = Codec.unit((Object)FULLY_FILTERED);
        PARTIALLY_FILTERED_CODEC = ExtraCodecs.BIT_SET.xmap(FilterMask::new, FilterMask::mask);
    }

    private static enum Type implements StringRepresentable {
        PASS_THROUGH("pass_through", () -> {
            return FilterMask.PASS_THROUGH_CODEC;
        }),
        FULLY_FILTERED("fully_filtered", () -> {
            return FilterMask.FULLY_FILTERED_CODEC;
        }),
        PARTIALLY_FILTERED("partially_filtered", () -> {
            return FilterMask.PARTIALLY_FILTERED_CODEC;
        });

        private final String serializedName;
        private final Supplier<Codec<FilterMask>> codec;

        private Type(String string, Supplier supplier) {
            this.serializedName = string;
            this.codec = supplier;
        }

        public String getSerializedName() {
            return this.serializedName;
        }

        private Codec<FilterMask> codec() {
            return (Codec)this.codec.get();
        }
    }
}

