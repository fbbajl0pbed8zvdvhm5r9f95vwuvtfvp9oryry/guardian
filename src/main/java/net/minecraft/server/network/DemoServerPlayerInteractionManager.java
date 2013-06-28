package net.minecraft.server.network;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.text.ChatMessage;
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
            this.player.field_2823.sendPacket(new GameStateChangeS2CPacket(5, 0));
        }

        this.demoEnded = var1 > 120500L;
        if (this.demoEnded) {
            this.reminderTicks++;
        }

        if (var1 % 24000L == 500L) {
            if (var3 <= 6L) {
                this.player.method_5505(ChatMessage.createTranslateMessage("demo.day." + var3));
            }
        } else if (var3 == 1L) {
            if (var1 == 100L) {
                this.player.field_2823.sendPacket(new GameStateChangeS2CPacket(5, 101));
            } else if (var1 == 175L) {
                this.player.field_2823.sendPacket(new GameStateChangeS2CPacket(5, 102));
            } else if (var1 == 250L) {
                this.player.field_2823.sendPacket(new GameStateChangeS2CPacket(5, 103));
            }
        } else if (var3 == 5L && var1 % 24000L == 22000L) {
            this.player.method_5505(ChatMessage.createTranslateMessage("demo.day.warning"));
        }
    }

    private void sendDemoReminder() {
        if (this.reminderTicks > 100) {
            this.player.method_5505(ChatMessage.createTranslateMessage("demo.reminder"));
            this.reminderTicks = 0;
        }
    }

    @Override
    public void method_2167(int var1, int var2, int var3, int var4) {
        if (this.demoEnded) {
            this.sendDemoReminder();
        } else {
            super.method_2167(var1, var2, var3, var4);
        }
    }

    @Override
    public void method_2166(int var1, int var2, int var3) {
        if (!this.demoEnded) {
            super.method_2166(var1, var2, var3);
        }
    }

    @Override
    public boolean method_2173(int var1, int var2, int var3) {
        return this.demoEnded ? false : super.method_2173(var1, var2, var3);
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
    public boolean method_2170(PlayerEntity var1, World var2, ItemStack var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (this.demoEnded) {
            this.sendDemoReminder();
            return false;
        } else {
            return super.method_2170(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10);
        }
    }
}

