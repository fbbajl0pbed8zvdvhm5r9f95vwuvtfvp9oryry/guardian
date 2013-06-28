package net.minecraft.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.command.CommandSource;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandRegistryProvider;
import net.minecraft.text.ChatMessage;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class CommandBlockBlockEntity extends BlockEntity implements CommandSource {
    private int field_5651;
    private String field_5025 = "";
    private String field_5652 = "@";

    public void method_4207(String var1) {
        this.field_5025 = var1;
        this.markDirty();
    }

    @Environment(EnvType.CLIENT)
    public String method_4208() {
        return this.field_5025;
    }

    public int method_4206(World var1) {
        if (var1.isClient) {
            return 0;
        } else {
            MinecraftServer var2 = MinecraftServer.getServer();
            if (var2 != null && var2.areCommandBlocksEnabled()) {
                CommandRegistryProvider var3 = var2.getCommandManager();
                return var3.execute(this, this.field_5025);
            } else {
                return 0;
            }
        }
    }

    @Override
    public String getUsername() {
        return this.field_5652;
    }

    public void method_4808(String var1) {
        this.field_5652 = var1;
    }

    @Override
    public void method_5505(ChatMessage var1) {
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return var1 <= 2;
    }

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        var1.putString("Command", this.field_5025);
        var1.putInt("SuccessCount", this.field_5651);
        var1.putString("CustomName", this.field_5652);
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        this.field_5025 = var1.getString("Command");
        this.field_5651 = var1.getInt("SuccessCount");
        if (var1.contains("CustomName")) {
            this.field_5652 = var1.getString("CustomName");
        }
    }

    @Override
    public BlockPos getPosition() {
        return new BlockPos(this.x, this.y, this.z);
    }

    @Override
    public World getWorld() {
        return this.getEntityWorld();
    }

    @Override
    public Packet getPacket() {
        NbtCompound var1 = new NbtCompound();
        this.toNbt(var1);
        return new BlockEntityUpdateS2CPacket(this.x, this.y, this.z, 2, var1);
    }

    public int method_4809() {
        return this.field_5651;
    }

    public void method_4807(int var1) {
        this.field_5651 = var1;
    }
}

