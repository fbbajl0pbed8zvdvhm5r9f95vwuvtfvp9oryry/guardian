package net.minecraft.server.network.handler;

import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket__Status;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket__Action;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket__Action;

// $VF: synthetic class
class ServerPlayNetworkHandler__69539816 {
    static {
        try {
            f_66135065[ClientStatusC2SPacket__Status.PERFORM_RESPAWN.ordinal()] = 1;
        } catch (NoSuchFieldError var16) {
        }

        try {
            f_66135065[ClientStatusC2SPacket__Status.REQUEST_STATS.ordinal()] = 2;
        } catch (NoSuchFieldError var15) {
        }

        try {
            f_66135065[ClientStatusC2SPacket__Status.OPEN_INVENTORY_ACHIEVEMENT.ordinal()] = 3;
        } catch (NoSuchFieldError var14) {
        }

        f_27303541 = new int[PlayerMovementActionC2SPacket__Action.values().length];

        try {
            f_27303541[PlayerMovementActionC2SPacket__Action.START_SNEAKING.ordinal()] = 1;
        } catch (NoSuchFieldError var13) {
        }

        try {
            f_27303541[PlayerMovementActionC2SPacket__Action.STOP_SNEAKING.ordinal()] = 2;
        } catch (NoSuchFieldError var12) {
        }

        try {
            f_27303541[PlayerMovementActionC2SPacket__Action.START_SPRINTING.ordinal()] = 3;
        } catch (NoSuchFieldError var11) {
        }

        try {
            f_27303541[PlayerMovementActionC2SPacket__Action.STOP_SPRINTING.ordinal()] = 4;
        } catch (NoSuchFieldError var10) {
        }

        try {
            f_27303541[PlayerMovementActionC2SPacket__Action.STOP_SLEEPING.ordinal()] = 5;
        } catch (NoSuchFieldError var9) {
        }

        try {
            f_27303541[PlayerMovementActionC2SPacket__Action.RIDING_JUMP.ordinal()] = 6;
        } catch (NoSuchFieldError var8) {
        }

        try {
            f_27303541[PlayerMovementActionC2SPacket__Action.OPEN_HORSE_INVENTORY.ordinal()] = 7;
        } catch (NoSuchFieldError var7) {
        }

        f_48714491 = new int[PlayerHandActionC2SPacket__Action.values().length];

        try {
            f_48714491[PlayerHandActionC2SPacket__Action.DROP_ITEM.ordinal()] = 1;
        } catch (NoSuchFieldError var6) {
        }

        try {
            f_48714491[PlayerHandActionC2SPacket__Action.DROP_ALL_ITEMS.ordinal()] = 2;
        } catch (NoSuchFieldError var5) {
        }

        try {
            f_48714491[PlayerHandActionC2SPacket__Action.RELEASE_USE_ITEM.ordinal()] = 3;
        } catch (NoSuchFieldError var4) {
        }

        try {
            f_48714491[PlayerHandActionC2SPacket__Action.START_DESTROY_BLOCK.ordinal()] = 4;
        } catch (NoSuchFieldError var3) {
        }

        try {
            f_48714491[PlayerHandActionC2SPacket__Action.ABORT_DESTROY_BLOCK.ordinal()] = 5;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_48714491[PlayerHandActionC2SPacket__Action.STOP_DESTROY_BLOCK.ordinal()] = 6;
        } catch (NoSuchFieldError var1) {
        }
    }
}

