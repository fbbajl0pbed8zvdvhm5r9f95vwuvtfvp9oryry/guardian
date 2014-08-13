package net.minecraft.server.command;

import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.source.CommandResults__Type;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

class ExecuteCommand__9697597 implements CommandSource {
    ExecuteCommand__9697597(ExecuteCommand var1, Entity var2, CommandSource var3, BlockPos var4, double var5, double var7, double var9) {
        this.f_2344733 = var1;
        this.f_1201508 = var2;
        this.f_0123421 = var3;
        this.f_2416844 = var4;
        this.f_6012721 = var5;
        this.f_6246918 = var7;
        this.f_3201799 = var9;
    }

    @Override
    public String getName() {
        return this.f_1201508.getName();
    }

    @Override
    public Text getDisplayName() {
        return this.f_1201508.getDisplayName();
    }

    @Override
    public void sendMessage(Text var1) {
        this.f_0123421.sendMessage(var1);
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return this.f_0123421.canUseCommand(var1, var2);
    }

    @Override
    public BlockPos getCommandSourceBlockPos() {
        return this.f_2416844;
    }

    @Override
    public Vec3d getCommandSourcePos() {
        return new Vec3d(this.f_6012721, this.f_6246918, this.f_3201799);
    }

    @Override
    public World getCommandSourceWorld() {
        return this.f_1201508.world;
    }

    @Override
    public Entity asEntity() {
        return this.f_1201508;
    }

    @Override
    public boolean sendCommandSuccessToOps() {
        MinecraftServer var1 = MinecraftServer.getInstance();
        return var1 == null || var1.worlds[0].getGameRules().getBoolean("commandBlockOutput");
    }

    @Override
    public void addResult(CommandResults__Type var1, int var2) {
        this.f_1201508.addResult(var1, var2);
    }
}

