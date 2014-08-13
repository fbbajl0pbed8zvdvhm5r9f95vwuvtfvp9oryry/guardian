package net.minecraft.server.command;

import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.source.CommandResults__Type;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

class ExecuteCommand__42526553 implements CommandSource {
    ExecuteCommand__42526553(ExecuteCommand var1, Entity var2, CommandSource var3, BlockPos var4, double var5, double var7, double var9) {
        this.f_84527056 = var1;
        this.f_24412466 = var2;
        this.f_09065165 = var3;
        this.f_36187840 = var4;
        this.f_72947221 = var5;
        this.f_89877202 = var7;
        this.f_01186936 = var9;
    }

    @Override
    public String getName() {
        return this.f_24412466.getName();
    }

    @Override
    public Text getDisplayName() {
        return this.f_24412466.getDisplayName();
    }

    @Override
    public void sendMessage(Text var1) {
        this.f_09065165.sendMessage(var1);
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return this.f_09065165.canUseCommand(var1, var2);
    }

    @Override
    public BlockPos getCommandSourceBlockPos() {
        return this.f_36187840;
    }

    @Override
    public Vec3d getCommandSourcePos() {
        return new Vec3d(this.f_72947221, this.f_89877202, this.f_01186936);
    }

    @Override
    public World getCommandSourceWorld() {
        return this.f_24412466.world;
    }

    @Override
    public Entity asEntity() {
        return this.f_24412466;
    }

    @Override
    public boolean sendCommandSuccessToOps() {
        MinecraftServer var1 = MinecraftServer.getInstance();
        return var1 == null || var1.worlds[0].getGameRules().getBoolean("commandBlockOutput");
    }

    @Override
    public void addResult(CommandResults__Type var1, int var2) {
        this.f_24412466.addResult(var1, var2);
    }
}

