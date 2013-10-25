package net.minecraft.entity.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2055;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.sound.MinecartSoundInstance;
import net.minecraft.client.util.Session;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.GuiCloseC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerLookC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerPositionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerPositionLookC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdatePlayerAbilitiesC2SPacket;
import net.minecraft.stat.Stat;
import net.minecraft.stat.StatHandler;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ControllablePlayerEntity extends ClientPlayerEntity {
    public final ClientPlayNetworkHandler field_1667;
    private final StatHandler field_7925;
    private double field_1678;
    private double field_1668;
    private double field_1669;
    private double field_1670;
    private float field_1671;
    private float field_1672;
    private boolean field_1673;
    private boolean field_1674;
    private boolean field_1675;
    private int field_1676;
    private boolean field_1677;
    private String field_6437;

    public ControllablePlayerEntity(MinecraftClient var1, World var2, Session var3, ClientPlayNetworkHandler var4, StatHandler var5) {
        super(var1, var2, var3, 0);
        this.field_1667 = var4;
        this.field_7925 = var5;
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        return false;
    }

    @Override
    public void heal(float var1) {
    }

    @Override
    public void startRiding(Entity var1) {
        super.startRiding(var1);
        if (var1 instanceof AbstractMinecartEntity) {
            this.client.getSoundManager().play(new MinecartSoundInstance(this, (AbstractMinecartEntity)var1));
        }
    }

    @Override
    public void tick() {
        if (this.world.isPosLoaded(MathHelper.floor(this.x), 0, MathHelper.floor(this.z))) {
            super.tick();
            if (this.hasVehicle()) {
                this.field_1667.sendPacket(new PlayerLookC2SPacket(this.yaw, this.pitch, this.onGround));
                this.field_1667.sendPacket(new PlayerInputC2SPacket(this.sidewaysSpeed, this.forwardSpeed, this.input.jumping, this.input.sneaking));
            } else {
                this.method_1260();
            }
        }
    }

    public void method_1260() {
        boolean var1 = this.isSprinting();
        if (var1 != this.field_1675) {
            if (var1) {
                this.field_1667.sendPacket(new ClientCommandC2SPacket(this, 4));
            } else {
                this.field_1667.sendPacket(new ClientCommandC2SPacket(this, 5));
            }

            this.field_1675 = var1;
        }

        boolean var2 = this.isSneaking();
        if (var2 != this.field_1674) {
            if (var2) {
                this.field_1667.sendPacket(new ClientCommandC2SPacket(this, 1));
            } else {
                this.field_1667.sendPacket(new ClientCommandC2SPacket(this, 2));
            }

            this.field_1674 = var2;
        }

        double var3 = this.x - this.field_1678;
        double var5 = this.boundingBox.minY - this.field_1668;
        double var7 = this.z - this.field_1670;
        double var9 = this.yaw - this.field_1671;
        double var11 = this.pitch - this.field_1672;
        boolean var13 = var3 * var3 + var5 * var5 + var7 * var7 > 9.0E-4 || this.field_1676 >= 20;
        boolean var14 = var9 != 0.0 || var11 != 0.0;
        if (this.vehicle != null) {
            this.field_1667.sendPacket(new PlayerPositionLookC2SPacket(this.velocityX, -999.0, -999.0, this.velocityZ, this.yaw, this.pitch, this.onGround));
            var13 = false;
        } else if (var13 && var14) {
            this.field_1667.sendPacket(new PlayerPositionLookC2SPacket(this.x, this.boundingBox.minY, this.y, this.z, this.yaw, this.pitch, this.onGround));
        } else if (var13) {
            this.field_1667.sendPacket(new PlayerPositionC2SPacket(this.x, this.boundingBox.minY, this.y, this.z, this.onGround));
        } else if (var14) {
            this.field_1667.sendPacket(new PlayerLookC2SPacket(this.yaw, this.pitch, this.onGround));
        } else {
            this.field_1667.sendPacket(new PlayerMoveC2SPacket(this.onGround));
        }

        this.field_1676++;
        this.field_1673 = this.onGround;
        if (var13) {
            this.field_1678 = this.x;
            this.field_1668 = this.boundingBox.minY;
            this.field_1669 = this.y;
            this.field_1670 = this.z;
            this.field_1676 = 0;
        }

        if (var14) {
            this.field_1671 = this.yaw;
            this.field_1672 = this.pitch;
        }
    }

    @Override
    public ItemEntity dropSelectedItem(boolean var1) {
        int var2 = var1 ? 3 : 4;
        this.field_1667.sendPacket(new PlayerActionC2SPacket(var2, 0, 0, 0, 0));
        return null;
    }

    @Override
    protected void spawnItemEntity(ItemEntity var1) {
    }

    public void method_1262(String var1) {
        this.field_1667.sendPacket(new ChatMessageC2SPacket(var1));
    }

    @Override
    public void swingHand() {
        super.swingHand();
        this.field_1667.sendPacket(new HandSwingC2SPacket(this, 1));
    }

    @Override
    public void requestRespawn() {
        this.field_1667.sendPacket(new ClientStatusC2SPacket(class_2055.PERFORM_RESPAWN));
    }

    @Override
    protected void applyDamage(DamageSource var1, float var2) {
        if (!this.method_4447()) {
            this.setHealth(this.getHealth() - var2);
        }
    }

    @Override
    public void closeHandledScreen() {
        this.field_1667.sendPacket(new GuiCloseC2SPacket(this.openScreenHandler.syncId));
        this.method_4279();
    }

    public void method_4279() {
        this.inventory.setCursorStack(null);
        super.closeHandledScreen();
    }

    @Override
    public void updateHealth(float var1) {
        if (this.field_1677) {
            super.updateHealth(var1);
        } else {
            this.setHealth(var1);
            this.field_1677 = true;
        }
    }

    @Override
    public void incrementStat(Stat var1, int var2) {
        if (var1 != null) {
            if (var1.localOnly) {
                super.incrementStat(var1, var2);
            }
        }
    }

    @Override
    public void sendAbilitiesUpdate() {
        this.field_1667.sendPacket(new UpdatePlayerAbilitiesC2SPacket(this.abilities));
    }

    @Override
    protected void startRidingJump() {
        this.field_1667.sendPacket(new ClientCommandC2SPacket(this, 6, (int)(this.getMountJumpStrength() * 100.0F)));
    }

    public void method_5712() {
        this.field_1667.sendPacket(new ClientCommandC2SPacket(this, 7));
    }

    public void method_5711(String var1) {
        this.field_6437 = var1;
    }

    public String method_5713() {
        return this.field_6437;
    }

    public StatHandler method_6844() {
        return this.field_7925;
    }
}

