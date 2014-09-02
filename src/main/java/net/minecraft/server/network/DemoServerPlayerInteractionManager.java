package net.minecraft.server.network;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class DemoServerPlayerInteractionManager extends ServerPlayerInteractionManager {
    private boolean sentHelp;
    private boolean demoEnded;
    private int reminderTicks;
    private int tick;

    public DemoServerPlayerInteractionManager(World var1) {
        super(var1);
    }

    @Override
    public void tick() {
        super.tick();
        this.tick++;
        long var1 = this.world.getLastUpdateTime();
        long var3 = var1 / 24000L + 1L;
        if (!this.sentHelp && this.tick > 20) {
            this.sentHelp = true;
            this.player.networkHandler.sendPacket(new GameStateChangeS2CPacket(5, 0.0F));
        }

        this.demoEnded = var1 > 120500L;
        if (this.demoEnded) {
            this.reminderTicks++;
        }

        if (var1 % 24000L == 500L) {
            if (var3 <= 6L) {
                this.player.sendMessage(new TranslatableText("demo.day." + var3));
            }
        } else if (var3 == 1L) {
            if (var1 == 100L) {
                this.player.networkHandler.sendPacket(new GameStateChangeS2CPacket(5, 101.0F));
            } else if (var1 == 175L) {
                this.player.networkHandler.sendPacket(new GameStateChangeS2CPacket(5, 102.0F));
            } else if (var1 == 250L) {
                this.player.networkHandler.sendPacket(new GameStateChangeS2CPacket(5, 103.0F));
            }
        } else if (var3 == 5L && var1 % 24000L == 22000L) {
            this.player.sendMessage(new TranslatableText("demo.day.warning"));
        }
    }

    private void sendDemoReminder() {
        if (this.reminderTicks > 100) {
            this.player.sendMessage(new TranslatableText("demo.reminder"));
            this.reminderTicks = 0;
        }
    }

    @Override
    public void processBlockBreakingAction(BlockPos var1, Direction var2) {
        if (this.demoEnded) {
            this.sendDemoReminder();
        } else {
            super.processBlockBreakingAction(var1, var2);
        }
    }

    @Override
    public void method_10764(BlockPos var1) {
        if (!this.demoEnded) {
            super.method_10764(var1);
        }
    }

    @Override
    public boolean method_10766(BlockPos var1) {
        return this.demoEnded ? false : super.method_10766(var1);
    }

    @Override
    public boolean interactItem(PlayerEntity var1, World var2, ItemStack var3) {
        if (this.demoEnded) {
            this.sendDemoReminder();
            return false;
        } else {
            return super.interactItem(var1, var2, var3);
        }
    }

    @Override
    public boolean interactBlock(PlayerEntity var1, World var2, ItemStack var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (this.demoEnded) {
            this.sendDemoReminder();
            return false;
        } else {
            return super.interactBlock(var1, var2, var3, var4, var5, var6, var7, var8);
        }
    }
}

