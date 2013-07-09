package net.minecraft.client.entity.living.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.network.handler.ClientNetworkHandler;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.network.packet.ChatMessagePacket;
import net.minecraft.network.packet.ClientStatusPacket;
import net.minecraft.network.packet.CloseInventoryMenuPacket;
import net.minecraft.network.packet.EntityAnimationPacket;
import net.minecraft.network.packet.PlayerAbilitiesPacket;
import net.minecraft.network.packet.PlayerHandActionPacket;
import net.minecraft.network.packet.PlayerInputPacket;
import net.minecraft.network.packet.PlayerMovePacket;
import net.minecraft.network.packet.PlayerMovePacket__Angles;
import net.minecraft.network.packet.PlayerMovePacket__Position;
import net.minecraft.network.packet.PlayerMovePacket__PositionAndAngles;
import net.minecraft.network.packet.PlayerMovementActionPacket;
import net.minecraft.stat.Stat;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class LocalClientPlayerEntity extends InputClientPlayerEntity {
    public ClientNetworkHandler networkHandler;
    private double sentX;
    private double sentMinY;
    private double sentY;
    private double sentZ;
    private float sentYaw;
    private float sentPitch;
    private boolean sentOnGround;
    private boolean sentSneaking;
    private boolean sentSprinting;
    private int ticksSinceSentPosition;
    private boolean healthInitialized;
    private String serverBrand;

    public LocalClientPlayerEntity(Minecraft var1, World var2, Session var3, ClientNetworkHandler var4) {
        super(var1, var2, var3, 0);
        this.networkHandler = var4;
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        return false;
    }

    @Override
    public void heal(float var1) {
    }

    @Override
    public void tick() {
        if (this.world.isChunkLoaded(MathHelper.floor(this.x), 0, MathHelper.floor(this.z))) {
            super.tick();
            if (this.isRiding()) {
                this.networkHandler.sendPacket(new PlayerMovePacket__Angles(this.yaw, this.pitch, this.onGround));
                this.networkHandler.sendPacket(new PlayerInputPacket(this.sidewaysSpeed, this.forwardSpeed, this.input.jumping, this.input.sneaking));
            } else {
                this.sendMovement();
            }
        }
    }

    public void sendMovement() {
        boolean var1 = this.isSprinting();
        if (var1 != this.sentSprinting) {
            if (var1) {
                this.networkHandler.sendPacket(new PlayerMovementActionPacket(this, 4));
            } else {
                this.networkHandler.sendPacket(new PlayerMovementActionPacket(this, 5));
            }

            this.sentSprinting = var1;
        }

        boolean var2 = this.isSneaking();
        if (var2 != this.sentSneaking) {
            if (var2) {
                this.networkHandler.sendPacket(new PlayerMovementActionPacket(this, 1));
            } else {
                this.networkHandler.sendPacket(new PlayerMovementActionPacket(this, 2));
            }

            this.sentSneaking = var2;
        }

        double var3 = this.x - this.sentX;
        double var5 = this.shape.minY - this.sentMinY;
        double var7 = this.z - this.sentZ;
        double var9 = this.yaw - this.sentYaw;
        double var11 = this.pitch - this.sentPitch;
        boolean var13 = var3 * var3 + var5 * var5 + var7 * var7 > 9.0E-4 || this.ticksSinceSentPosition >= 20;
        boolean var14 = var9 != 0.0 || var11 != 0.0;
        if (this.vehicle != null) {
            this.networkHandler
                .sendPacket(new PlayerMovePacket__PositionAndAngles(this.velocityX, -999.0, -999.0, this.velocityZ, this.yaw, this.pitch, this.onGround));
            var13 = false;
        } else if (var13 && var14) {
            this.networkHandler
                .sendPacket(new PlayerMovePacket__PositionAndAngles(this.x, this.shape.minY, this.y, this.z, this.yaw, this.pitch, this.onGround));
        } else if (var13) {
            this.networkHandler.sendPacket(new PlayerMovePacket__Position(this.x, this.shape.minY, this.y, this.z, this.onGround));
        } else if (var14) {
            this.networkHandler.sendPacket(new PlayerMovePacket__Angles(this.yaw, this.pitch, this.onGround));
        } else {
            this.networkHandler.sendPacket(new PlayerMovePacket(this.onGround));
        }

        this.ticksSinceSentPosition++;
        this.sentOnGround = this.onGround;
        if (var13) {
            this.sentX = this.x;
            this.sentMinY = this.shape.minY;
            this.sentY = this.y;
            this.sentZ = this.z;
            this.ticksSinceSentPosition = 0;
        }

        if (var14) {
            this.sentYaw = this.yaw;
            this.sentPitch = this.pitch;
        }
    }

    @Override
    public ItemEntity dropItem(boolean var1) {
        int var2 = var1 ? 3 : 4;
        this.networkHandler.sendPacket(new PlayerHandActionPacket(var2, 0, 0, 0, 0));
        return null;
    }

    @Override
    protected void spawnItem(ItemEntity var1) {
    }

    public void sendChat(String var1) {
        this.networkHandler.sendPacket(new ChatMessagePacket(var1));
    }

    @Override
    public void swingArm() {
        super.swingArm();
        this.networkHandler.sendPacket(new EntityAnimationPacket(this, 1));
    }

    @Override
    public void respawn() {
        this.networkHandler.sendPacket(new ClientStatusPacket(1));
    }

    @Override
    protected void applyDamage(DamageSource var1, float var2) {
        if (!this.isInvulnerable()) {
            this.setHealth(this.getHealth() - var2);
        }
    }

    @Override
    public void closeMenu() {
        this.networkHandler.sendPacket(new CloseInventoryMenuPacket(this.menu.networkId));
        this.doCloseMenu();
    }

    public void doCloseMenu() {
        this.inventory.setCursorItem(null);
        super.closeMenu();
    }

    @Override
    public void damageTo(float var1) {
        if (this.healthInitialized) {
            super.damageTo(var1);
        } else {
            this.setHealth(var1);
            this.healthInitialized = true;
        }
    }

    @Override
    public void incrementStat(Stat var1, int var2) {
        if (var1 != null) {
            if (var1.local) {
                super.incrementStat(var1, var2);
            }
        }
    }

    public void incrementRemoteStat(Stat var1, int var2) {
        if (var1 != null) {
            if (!var1.local) {
                super.incrementStat(var1, var2);
            }
        }
    }

    @Override
    public void syncAbilities() {
        this.networkHandler.sendPacket(new PlayerAbilitiesPacket(this.abilities));
    }

    @Override
    protected void startRidingJump() {
        this.networkHandler.sendPacket(new PlayerMovementActionPacket(this, 6, (int)(this.getRidingJumpProgress() * 100.0F)));
    }

    public void openRidingInventory() {
        this.networkHandler.sendPacket(new PlayerMovementActionPacket(this, 7));
    }

    public void setServerBrand(String var1) {
        this.serverBrand = var1;
    }

    public String getServerBrand() {
        return this.serverBrand;
    }
}

