package net.minecraft.server;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.GameEventS2CPacket;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.World;

public class DemoServerPlayerInteractionManager extends ServerPlayerInteractionManager {
    private boolean sentHelp;
    private boolean demoEnded;
    private int reminderTicks;
    private int ticks;

    public DemoServerPlayerInteractionManager(World var1) {
        super(var1);
    }

    @Override
    public void tick() {
        super.tick();
        this.ticks++;
        long var1 = this.world.getTime();
        long var3 = var1 / 24000L + 1L;
        if (!this.sentHelp && this.ticks > 20) {
            this.sentHelp = true;
            this.player.networkHandler.sendPacket(new GameEventS2CPacket(5, 0.0F));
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
                this.player.networkHandler.sendPacket(new GameEventS2CPacket(5, 101.0F));
            } else if (var1 == 175L) {
                this.player.networkHandler.sendPacket(new GameEventS2CPacket(5, 102.0F));
            } else if (var1 == 250L) {
                this.player.networkHandler.sendPacket(new GameEventS2CPacket(5, 103.0F));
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
    public void startMiningBlock(int var1, int var2, int var3, int var4) {
        if (this.demoEnded) {
            this.sendDemoReminder();
        } else {
            super.startMiningBlock(var1, var2, var3, var4);
        }
    }

    @Override
    public void finishMiningBlock(int var1, int var2, int var3) {
        if (!this.demoEnded) {
            super.finishMiningBlock(var1, var2, var3);
        }
    }

    @Override
    public boolean tryMineBlock(int var1, int var2, int var3) {
        return this.demoEnded ? false : super.tryMineBlock(var1, var2, var3);
    }

    @Override
    public boolean useItem(PlayerEntity var1, World var2, ItemStack var3) {
        if (this.demoEnded) {
            this.sendDemoReminder();
            return false;
        } else {
            return super.useItem(var1, var2, var3);
        }
    }

    @Override
    public boolean useBlock(PlayerEntity var1, World var2, ItemStack var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (this.demoEnded) {
            this.sendDemoReminder();
            return false;
        } else {
            return super.useBlock(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10);
        }
    }
}

