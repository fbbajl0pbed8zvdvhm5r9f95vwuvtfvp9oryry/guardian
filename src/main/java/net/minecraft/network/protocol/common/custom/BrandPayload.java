package net.minecraft.network.protocol.common.custom;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record BrandPayload(String brand) implements CustomPacketPayload {
    public static final ResourceLocation ID = new ResourceLocation("brand");

    public BrandPayload(FriendlyByteBuf buffer) {
        this(buffer.readUtf());
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(this.brand);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }
}

