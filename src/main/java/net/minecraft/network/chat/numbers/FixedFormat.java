package net.minecraft.network.chat.numbers;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;

public class FixedFormat implements NumberFormat {
    public static final NumberFormatType<FixedFormat> TYPE = new NumberFormatType<FixedFormat>() {
        private static final MapCodec<FixedFormat> CODEC = ComponentSerialization.CODEC.fieldOf("value").xmap(FixedFormat::new, format -> format.value);

        @Override
        public MapCodec<FixedFormat> mapCodec() {
            return CODEC;
        }

        public void writeToStream(FriendlyByteBuf buffer, FixedFormat format) {
            buffer.writeComponent(format.value);
        }

        public FixedFormat readFromStream(FriendlyByteBuf buffer) {
            Component component = buffer.readComponentTrusted();
            return new FixedFormat(component);
        }
    };
    final Component value;

    public FixedFormat(Component value) {
        this.value = value;
    }

    @Override
    public MutableComponent format(int number) {
        return this.value.copy();
    }

    @Override
    public NumberFormatType<FixedFormat> type() {
        return TYPE;
    }
}

