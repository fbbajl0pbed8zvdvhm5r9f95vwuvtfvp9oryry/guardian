package net.minecraft.server;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.GameEventS2CPacket;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class DemoServerPlayerInteractionManager extends ServerPlayerInteractionManager {
    private boolean sentHelp;
    private boolean demoEnded;
    private int reminderTicks;
    private int ticks;

    public DemoServerPlayerInteractionManager(World world) {
        super(world);
    }

    @Override
    public void tick() {
        super.tick();
        this.ticks++;
        long l = this.world.getTime();
        long m = l / 24000L + 1L;
        if (!this.sentHelp && this.ticks > 20) {
            this.sentHelp = true;
            this.player.networkHandler.sendPacket(new GameEventS2CPacket(5, 0.0F));
        }

        this.demoEnded = l > 120500L;
        if (this.demoEnded) {
            this.reminderTicks++;
        }

        if (l % 24000L == 500L) {
            if (m <= 6L) {
                if (m == 6L) {
                    this.player.networkHandler.sendPacket(new GameEventS2CPacket(5, 104.0F));
                } else {
                    this.player.sendMessage(new TranslatableText("demo.day." + m));
                }
            }
        } else if (m == 1L) {
            if (l == 100L) {
                this.player.networkHandler.sendPacket(new GameEventS2CPacket(5, 101.0F));
            } else if (l == 175L) {
                this.player.networkHandler.sendPacket(new GameEventS2CPacket(5, 102.0F));
            } else if (l == 250L) {
                this.player.networkHandler.sendPacket(new GameEventS2CPacket(5, 103.0F));
            }
        } else if (m == 5L && l % 24000L == 22000L) {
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
    public void startMiningBlock(BlockPos blockPos, Direction direction) {
        if (this.demoEnded) {
            this.sendDemoReminder();
        } else {
            super.startMiningBlock(blockPos, direction);
        }
    }

    @Override
    public void finishMiningBlock(BlockPos blockPos) {
        if (!this.demoEnded) {
            super.finishMiningBlock(blockPos);
        }
    }

    @Override
    public boolean tryMineBlock(BlockPos blockPos) {
        return this.demoEnded ? false : super.tryMineBlock(blockPos);
    }

    @Override
    public InteractionResult useItem(PlayerEntity playerEntity, World world, ItemStack itemStack, InteractionHand interactionHand) {
        if (this.demoEnded) {
            this.sendDemoReminder();
            return InteractionResult.PASS;
        } else {
            return super.useItem(playerEntity, world, itemStack, interactionHand);
        }
    }

    @Override
    public InteractionResult useBlock(
        PlayerEntity playerEntity,
        World world,
        ItemStack itemStack,
        InteractionHand interactionHand,
        BlockPos blockPos,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (this.demoEnded) {
            this.sendDemoReminder();
            return InteractionResult.PASS;
        } else {
            return super.useBlock(playerEntity, world, itemStack, interactionHand, blockPos, direction, f, g, h);
        }
    }
}

