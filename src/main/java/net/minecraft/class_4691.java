package net.minecraft;

import net.minecraft.command.CommandSource;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ExecuteCommand;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

class class_4691 implements CommandSource {
    class_4691(ExecuteCommand var1, Entity var2, CommandSource var3, BlockPos var4, double var5, double var7, double var9) {
        this.field_9195 = var1;
        this.field_9189 = var2;
        this.field_9190 = var3;
        this.field_9191 = var4;
        this.field_9192 = var5;
        this.field_9193 = var7;
        this.field_9194 = var9;
    }

    @Override
    public String getTranslationKey() {
        return this.field_9189.getTranslationKey();
    }

    @Override
    public Text getName() {
        return this.field_9189.getName();
    }

    @Override
    public void sendMessage(Text var1) {
        this.field_9190.sendMessage(var1);
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return this.field_9190.canUseCommand(var1, var2);
    }

    @Override
    public BlockPos getBlockPos() {
        return this.field_9191;
    }

    @Override
    public Vec3d getPos() {
        return new Vec3d(this.field_9192, this.field_9193, this.field_9194);
    }

    @Override
    public World getWorld() {
        return this.field_9189.world;
    }

    @Override
    public Entity getEntity() {
        return this.field_9189;
    }

    @Override
    public boolean sendCommandFeedback() {
        MinecraftServer var1 = MinecraftServer.getServer();
        return var1 == null || var1.worlds[0].getGameRules().getBoolean("commandBlockOutput");
    }

    @Override
    public void method_10786(class_2599 var1, int var2) {
        this.field_9189.method_10786(var1, var2);
    }
}

