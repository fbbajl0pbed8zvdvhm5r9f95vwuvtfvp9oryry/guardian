package net.minecraft.network.protocol.common.custom;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record BrandPayload(String brand) implements CustomPacketPayload {
    public static final ResourceLocation ID = new ResourceLocation("brand");

    public BrandPayload(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readUtf());
    }

    public BrandPayload(String string) {
        this.brand = string;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeUtf(this.brand);
    }

    public ResourceLocation id() {
        return ID;
    }

    public String brand() {
        return this.brand;
    }
}

