package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.resource.Identifier;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class RecipeBookUpdateC2SPacket implements Packet<ServerPlayPacketHandler> {
    public static int f_9098059 = -1;
    private int f_6087173;
    private Identifier recipe;

    public RecipeBookUpdateC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public RecipeBookUpdateC2SPacket(Identifier identifier, int i) {
        this.recipe = identifier;
        this.f_6087173 = i;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.recipe = packetByteBuf.readIdentifier();
        this.f_6087173 = packetByteBuf.readInt();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeIdentifier(this.recipe);
        packetByteBuf.writeInt(this.f_6087173);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleRecipeBookUpdate(this);
    }

    public int getPurpose() {
        return this.f_6087173;
    }

    public Identifier getRecipe() {
        return this.recipe;
    }
}

