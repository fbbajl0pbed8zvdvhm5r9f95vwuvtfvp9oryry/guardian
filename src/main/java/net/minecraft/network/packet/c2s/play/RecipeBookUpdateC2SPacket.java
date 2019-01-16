package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.resource.Identifier;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class RecipeBookUpdateC2SPacket implements Packet<ServerPlayPacketHandler> {
    private RecipeBookUpdateC2SPacket.Purpose purpose;
    private Identifier recipe;
    private boolean guiOpen;
    private boolean filteringCraftable;
    private boolean furnaceGuiOpen;
    private boolean furnaceFilteringCraftable;
    private boolean f_9253190;
    private boolean f_9560421;
    private boolean f_1704387;
    private boolean f_2485903;

    public RecipeBookUpdateC2SPacket() {
    }

    public RecipeBookUpdateC2SPacket(Recipe<?> recipe) {
        this.purpose = RecipeBookUpdateC2SPacket.Purpose.SHOWN;
        this.recipe = recipe.getId();
    }

    @Environment(EnvType.CLIENT)
    public RecipeBookUpdateC2SPacket(boolean bl, boolean bl2, boolean bl3, boolean bl4, boolean bl5, boolean bl6) {
        this.purpose = RecipeBookUpdateC2SPacket.Purpose.SETTINGS;
        this.guiOpen = bl;
        this.filteringCraftable = bl2;
        this.furnaceGuiOpen = bl3;
        this.furnaceFilteringCraftable = bl4;
        this.f_9253190 = bl5;
        this.f_9560421 = bl6;
        this.f_1704387 = bl5;
        this.f_2485903 = bl6;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.purpose = packetByteBuf.readEnum(RecipeBookUpdateC2SPacket.Purpose.class);
        if (this.purpose == RecipeBookUpdateC2SPacket.Purpose.SHOWN) {
            this.recipe = packetByteBuf.readIdentifier();
        } else if (this.purpose == RecipeBookUpdateC2SPacket.Purpose.SETTINGS) {
            this.guiOpen = packetByteBuf.readBoolean();
            this.filteringCraftable = packetByteBuf.readBoolean();
            this.furnaceGuiOpen = packetByteBuf.readBoolean();
            this.furnaceFilteringCraftable = packetByteBuf.readBoolean();
            this.f_9253190 = packetByteBuf.readBoolean();
            this.f_9560421 = packetByteBuf.readBoolean();
            this.f_1704387 = packetByteBuf.readBoolean();
            this.f_2485903 = packetByteBuf.readBoolean();
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeEnum(this.purpose);
        if (this.purpose == RecipeBookUpdateC2SPacket.Purpose.SHOWN) {
            packetByteBuf.writeIdentifier(this.recipe);
        } else if (this.purpose == RecipeBookUpdateC2SPacket.Purpose.SETTINGS) {
            packetByteBuf.writeBoolean(this.guiOpen);
            packetByteBuf.writeBoolean(this.filteringCraftable);
            packetByteBuf.writeBoolean(this.furnaceGuiOpen);
            packetByteBuf.writeBoolean(this.furnaceFilteringCraftable);
            packetByteBuf.writeBoolean(this.f_9253190);
            packetByteBuf.writeBoolean(this.f_9560421);
            packetByteBuf.writeBoolean(this.f_1704387);
            packetByteBuf.writeBoolean(this.f_2485903);
        }
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleRecipeBookUpdate(this);
    }

    public RecipeBookUpdateC2SPacket.Purpose getPurpose() {
        return this.purpose;
    }

    public Identifier getRecipe() {
        return this.recipe;
    }

    public boolean isGuiOpen() {
        return this.guiOpen;
    }

    public boolean isFilteringCraftable() {
        return this.filteringCraftable;
    }

    public boolean isFurnaceGuiOpen() {
        return this.furnaceGuiOpen;
    }

    public boolean isFurnaceFilteringCraftable() {
        return this.furnaceFilteringCraftable;
    }

    public boolean m_5381862() {
        return this.f_9253190;
    }

    public boolean m_7611388() {
        return this.f_9560421;
    }

    public boolean m_6580952() {
        return this.f_1704387;
    }

    public boolean m_6341094() {
        return this.f_2485903;
    }

    public enum Purpose {
        SHOWN,
        SETTINGS;
    }
}

