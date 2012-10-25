package net.minecraft.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.command.CommandSource;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandRegistryProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class CommandBlockBlockEntity extends BlockEntity implements CommandSource {
    private String field_5025 = "";

    public void method_4207(String var1) {
        this.field_5025 = var1;
        this.markDirty();
    }

    @Environment(EnvType.CLIENT)
    public String method_4208() {
        return this.field_5025;
    }

    public void method_4206(World var1) {
        if (!var1.isClient) {
            MinecraftServer var2 = MinecraftServer.getServer();
            if (var2 != null && var2.areCommandBlocksEnabled()) {
                CommandRegistryProvider var3 = var2.getCommandManager();
                var3.executeCommand(this, this.field_5025);
            }
        }
    }

    @Override
    public String getUsername() {
        return "@";
    }

    @Override
    public void method_3331(String var1) {
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return var1 <= 2;
    }

    @Override
    public String translate(String var1, Object... var2) {
        return var1;
    }

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        var1.putString("Command", this.field_5025);
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        this.field_5025 = var1.getString("Command");
    }

    @Override
    public BlockPos getPosition() {
        return new BlockPos(this.x, this.y, this.z);
    }

    @Override
    public Packet getPacket() {
        NbtCompound var1 = new NbtCompound();
        this.toNbt(var1);
        return new BlockEntityUpdateS2CPacket(this.x, this.y, this.z, 2, var1);
    }
}

