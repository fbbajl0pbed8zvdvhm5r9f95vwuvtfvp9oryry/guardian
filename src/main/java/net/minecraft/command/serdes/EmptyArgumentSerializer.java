package net.minecraft.command.serdes;

import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.ArgumentType;
import java.util.function.Supplier;
import net.minecraft.network.PacketByteBuf;

public class EmptyArgumentSerializer<T extends ArgumentType<?>> implements ArgumentSerializer<T> {
    private final Supplier<T> constructor;

    public EmptyArgumentSerializer(Supplier<T> supplier) {
        this.constructor = supplier;
    }

    @Override
    public void serialize(T argumentType, PacketByteBuf packetByteBuf) {
    }

    @Override
    public T deserialize(PacketByteBuf packetByteBuf) {
        return this.constructor.get();
    }

    @Override
    public void serialize(T argumentType, JsonObject jsonObject) {
    }
}

