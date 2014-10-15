package net.minecraft.server.network;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.Futures;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import net.minecraft.class_2055;
import net.minecraft.class_2062;
import net.minecraft.class_2571;
import net.minecraft.class_2589;
import net.minecraft.class_4951;
import net.minecraft.class_4952;
import net.minecraft.class_4953;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.gui.hud.ChatVisibility;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.vehicle.CommandBlockMinecartEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.WritableBookItem;
import net.minecraft.item.WrittenBookItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtString;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkThreadUtils;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.network.packet.c2s.play.ButtonClickC2SPacket;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.network.packet.c2s.play.ClickWindowC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientSettingsC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.ConfirmGuiActionC2SPacket;
import net.minecraft.network.packet.c2s.play.CreativeInventoryActionC2SPacket;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.play.GuiCloseC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.RequestCommandCompletionsC2SPacket;
import net.minecraft.network.packet.c2s.play.ResourcePackStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.SpectatorTeleportC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdatePlayerAbilitiesC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSignC2SPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.CommandSuggestionsS2CPacket;
import net.minecraft.network.packet.s2c.play.ConfirmGuiActionS2CPacket;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPositionS2CPacket;
import net.minecraft.network.packet.s2c.play.KeepAliveS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.BeaconScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.VillagerScreenHandler;
import net.minecraft.server.BannedPlayerEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.SharedConstants;
import net.minecraft.util.Tickable;
import net.minecraft.util.collection.IntObjectStorage;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.CommandBlockExecutor;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerPlayNetworkHandler implements ServerPlayPacketListener, Tickable {
    private static final Logger LOGGER = LogManager.getLogger();
    public final ClientConnection connection;
    private final MinecraftServer server;
    public ServerPlayerEntity player;
    private int lastTickMovePacketsCount;
    private int field_11776;
    private int field_8932;
    private boolean field_8933;
    private int field_8934;
    private long lastKeepAliveTime;
    private long keepAliveId;
    private int messageCooldown;
    private int creativeItemDropThreshold;
    private IntObjectStorage transactions = new IntObjectStorage();
    private double requestedTeleportPosX;
    private double requestedTeleportPosY;
    private double requestedTeleportPosZ;
    private boolean field_8944 = true;

    public ServerPlayNetworkHandler(MinecraftServer var1, ClientConnection var2, ServerPlayerEntity var3) {
        this.server = var1;
        this.connection = var2;
        var2.setPacketListener(this);
        this.player = var3;
        var3.networkHandler = this;
    }

    @Override
    public void tick() {
        this.field_8933 = false;
        this.lastTickMovePacketsCount++;
        this.server.profiler.push("keepAlive");
        if (this.lastTickMovePacketsCount - this.keepAliveId > 40L) {
            this.keepAliveId = this.lastTickMovePacketsCount;
            this.lastKeepAliveTime = this.method_8169();
            this.field_8934 = (int)this.lastKeepAliveTime;
            this.sendPacket(new KeepAliveS2CPacket(this.field_8934));
        }

        this.server.profiler.pop();
        if (this.messageCooldown > 0) {
            this.messageCooldown--;
        }

        if (this.creativeItemDropThreshold > 0) {
            this.creativeItemDropThreshold--;
        }

        if (this.player.getLastActionTime() > 0L
            && this.server.getPlayerIdleTimeout() > 0
            && MinecraftServer.getTimeMillis() - this.player.getLastActionTime() > this.server.getPlayerIdleTimeout() * 1000 * 60) {
            this.disconnect("You have been idle for too long!");
        }
    }

    public ClientConnection getConnection() {
        return this.connection;
    }

    public void disconnect(String var1) {
        LiteralText var2 = new LiteralText(var1);
        this.connection.send(new DisconnectS2CPacket(var2), new class_4951(this, var2));
        this.connection.disableAutoRead();
        Futures.getUnchecked(this.server.submit(new class_4952(this)));
    }

    @Override
    public void onPlayerInput(PlayerInputC2SPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.player.getServerWorld());
        this.player.setVehicleInput(var1.getSideways(), var1.getForward(), var1.isJumping(), var1.isSneaking());
    }

    @Override
    public void onPlayerMove(PlayerMoveC2SPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.player.getServerWorld());
        ServerWorld var2 = this.server.getWorld(this.player.dimension);
        this.field_8933 = true;
        if (!this.player.killedEnderdragon) {
            double var3 = this.player.x;
            double var5 = this.player.y;
            double var7 = this.player.z;
            double var9 = 0.0;
            double var11 = var1.getX() - this.requestedTeleportPosX;
            double var13 = var1.getY() - this.requestedTeleportPosY;
            double var15 = var1.getZ() - this.requestedTeleportPosZ;
            if (var1.isPositionChanged()) {
                var9 = var11 * var11 + var13 * var13 + var15 * var15;
                if (!this.field_8944 && var9 < 0.25) {
                    this.field_8944 = true;
                }
            }

            if (this.field_8944) {
                this.field_11776 = this.lastTickMovePacketsCount;
                if (this.player.vehicle != null) {
                    float var47 = this.player.yaw;
                    float var18 = this.player.pitch;
                    this.player.vehicle.updatePassengerPosition();
                    double var48 = this.player.x;
                    double var49 = this.player.y;
                    double var50 = this.player.z;
                    if (var1.isLookChanged()) {
                        var47 = var1.getYaw();
                        var18 = var1.getPitch();
                    }

                    this.player.onGround = var1.isOnGround();
                    this.player.tickPlayer();
                    this.player.updatePositionAndAngles(var48, var49, var50, var47, var18);
                    if (this.player.vehicle != null) {
                        this.player.vehicle.updatePassengerPosition();
                    }

                    this.server.getPlayerManager().method_2003(this.player);
                    if (this.player.vehicle != null) {
                        if (var9 > 4.0) {
                            Entity var51 = this.player.vehicle;
                            this.player.networkHandler.sendPacket(new EntityPositionS2CPacket(var51));
                            this.requestTeleport(this.player.x, this.player.y, this.player.z, this.player.yaw, this.player.pitch);
                        }

                        this.player.vehicle.velocityDirty = true;
                    }

                    if (this.field_8944) {
                        this.requestedTeleportPosX = this.player.x;
                        this.requestedTeleportPosY = this.player.y;
                        this.requestedTeleportPosZ = this.player.z;
                    }

                    var2.checkChunk(this.player);
                    return;
                }

                if (this.player.isSleeping()) {
                    this.player.tickPlayer();
                    this.player
                        .updatePositionAndAngles(
                            this.requestedTeleportPosX, this.requestedTeleportPosY, this.requestedTeleportPosZ, this.player.yaw, this.player.pitch
                        );
                    var2.checkChunk(this.player);
                    return;
                }

                double var17 = this.player.y;
                this.requestedTeleportPosX = this.player.x;
                this.requestedTeleportPosY = this.player.y;
                this.requestedTeleportPosZ = this.player.z;
                double var19 = this.player.x;
                double var21 = this.player.y;
                double var23 = this.player.z;
                float var25 = this.player.yaw;
                float var26 = this.player.pitch;
                if (var1.isPositionChanged() && var1.getY() == -999.0) {
                    var1.setPositionChanged(false);
                }

                if (var1.isPositionChanged()) {
                    var19 = var1.getX();
                    var21 = var1.getY();
                    var23 = var1.getZ();
                    if (Math.abs(var1.getX()) > 3.0E7 || Math.abs(var1.getZ()) > 3.0E7) {
                        this.disconnect("Illegal position");
                        return;
                    }
                }

                if (var1.isLookChanged()) {
                    var25 = var1.getYaw();
                    var26 = var1.getPitch();
                }

                this.player.tickPlayer();
                this.player.updatePositionAndAngles(this.requestedTeleportPosX, this.requestedTeleportPosY, this.requestedTeleportPosZ, var25, var26);
                if (!this.field_8944) {
                    return;
                }

                double var27 = var19 - this.player.x;
                double var29 = var21 - this.player.y;
                double var31 = var23 - this.player.z;
                double var33 = Math.min(Math.abs(var27), Math.abs(this.player.velocityX));
                double var35 = Math.min(Math.abs(var29), Math.abs(this.player.velocityY));
                double var37 = Math.min(Math.abs(var31), Math.abs(this.player.velocityZ));
                double var39 = var33 * var33 + var35 * var35 + var37 * var37;
                if (var39 > 100.0 && (!this.server.isSinglePlayer() || !this.server.getUserName().equals(this.player.getTranslationKey()))) {
                    LOGGER.warn(
                        this.player.getTranslationKey()
                            + " moved too quickly! "
                            + var27
                            + ","
                            + var29
                            + ","
                            + var31
                            + " ("
                            + var33
                            + ", "
                            + var35
                            + ", "
                            + var37
                            + ")"
                    );
                    this.requestTeleport(this.requestedTeleportPosX, this.requestedTeleportPosY, this.requestedTeleportPosZ, this.player.yaw, this.player.pitch);
                    return;
                }

                float var41 = 0.0625F;
                boolean var42 = var2.doesBoxCollide(this.player, this.player.getBoundingBox().increment(var41, var41, var41)).isEmpty();
                if (this.player.onGround && !var1.isOnGround() && var29 > 0.0) {
                    this.player.jump();
                }

                this.player.move(var27, var29, var31);
                this.player.onGround = var1.isOnGround();
                double var43 = var29;
                var27 = var19 - this.player.x;
                var29 = var21 - this.player.y;
                if (var29 > -0.5 || var29 < 0.5) {
                    var29 = 0.0;
                }

                var31 = var23 - this.player.z;
                var39 = var27 * var27 + var29 * var29 + var31 * var31;
                boolean var45 = false;
                if (var39 > 0.0625 && !this.player.isSleeping() && !this.player.interactionManager.isCreative()) {
                    var45 = true;
                    LOGGER.warn(this.player.getTranslationKey() + " moved wrongly!");
                }

                this.player.updatePositionAndAngles(var19, var21, var23, var25, var26);
                this.player.method_3209(this.player.x - var3, this.player.y - var5, this.player.z - var7);
                if (!this.player.noClip) {
                    boolean var46 = var2.doesBoxCollide(this.player, this.player.getBoundingBox().increment(var41, var41, var41)).isEmpty();
                    if (var42 && (var45 || !var46) && !this.player.isSleeping()) {
                        this.requestTeleport(this.requestedTeleportPosX, this.requestedTeleportPosY, this.requestedTeleportPosZ, var25, var26);
                        return;
                    }
                }

                Box var56 = this.player.getBoundingBox().expand(var41, var41, var41).stretch(0.0, -0.55, 0.0);
                if (this.server.isFlightEnabled() || this.player.abilities.allowFlying || var2.isBoxNotEmpty(var56)) {
                    this.field_8932 = 0;
                } else if (var43 >= -0.03125) {
                    this.field_8932++;
                    if (this.field_8932 > 80) {
                        LOGGER.warn(this.player.getTranslationKey() + " was kicked for floating too long!");
                        this.disconnect("Flying is not enabled on this server");
                        return;
                    }
                }

                this.player.onGround = var1.isOnGround();
                this.server.getPlayerManager().method_2003(this.player);
                this.player.handleFall(this.player.y - var17, var1.isOnGround());
            } else if (this.lastTickMovePacketsCount - this.field_11776 > 20) {
                this.requestTeleport(this.requestedTeleportPosX, this.requestedTeleportPosY, this.requestedTeleportPosZ, this.player.yaw, this.player.pitch);
            }
        }
    }

    public void requestTeleport(double var1, double var3, double var5, float var7, float var8) {
        this.teleportRequest(var1, var3, var5, var7, var8, Collections.emptySet());
    }

    public void teleportRequest(double var1, double var3, double var5, float var7, float var8, Set var9) {
        this.field_8944 = false;
        this.requestedTeleportPosX = var1;
        this.requestedTeleportPosY = var3;
        this.requestedTeleportPosZ = var5;
        if (var9.contains(class_2571.X)) {
            this.requestedTeleportPosX = this.requestedTeleportPosX + this.player.x;
        }

        if (var9.contains(class_2571.Y)) {
            this.requestedTeleportPosY = this.requestedTeleportPosY + this.player.y;
        }

        if (var9.contains(class_2571.Z)) {
            this.requestedTeleportPosZ = this.requestedTeleportPosZ + this.player.z;
        }

        float var10 = var7;
        float var11 = var8;
        if (var9.contains(class_2571.Y_ROT)) {
            var10 += this.player.yaw;
        }

        if (var9.contains(class_2571.X_ROT)) {
            var11 += this.player.pitch;
        }

        this.player.updatePositionAndAngles(this.requestedTeleportPosX, this.requestedTeleportPosY, this.requestedTeleportPosZ, var10, var11);
        this.player.networkHandler.sendPacket(new PlayerPositionLookS2CPacket(var1, var3, var5, var7, var8, var9));
    }

    @Override
    public void onPlayerAction(PlayerActionC2SPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.player.getServerWorld());
        ServerWorld var2 = this.server.getWorld(this.player.dimension);
        BlockPos var3 = var1.getPos();
        this.player.updateLastActionTime();
        switch (var1.method_10726()) {
            case DROP_ITEM:
                if (!this.player.isSpectator()) {
                    this.player.dropSelectedItem(false);
                }

                return;
            case DROP_ALL_ITEMS:
                if (!this.player.isSpectator()) {
                    this.player.dropSelectedItem(true);
                }

                return;
            case RELEASE_USE_ITEM:
                this.player.stopUsingItem();
                return;
            case START_DESTROY_BLOCK:
            case ABORT_DESTROY_BLOCK:
            case STOP_DESTROY_BLOCK:
                double var4 = this.player.x - (var3.getX() + 0.5);
                double var6 = this.player.y - (var3.getY() + 0.5) + 1.5;
                double var8 = this.player.z - (var3.getZ() + 0.5);
                double var10 = var4 * var4 + var6 * var6 + var8 * var8;
                if (var10 > 36.0) {
                    return;
                } else if (var3.getY() >= this.server.getWorldHeight()) {
                    return;
                } else {
                    if (var1.method_10726() == class_2589.START_DESTROY_BLOCK) {
                        if (!this.server.isSpawnProtected(var2, var3, this.player) && var2.getWorldBorder().contains(var3)) {
                            this.player.interactionManager.processBlockBreakingAction(var3, var1.getDirection());
                        } else {
                            this.player.networkHandler.sendPacket(new BlockUpdateS2CPacket(var2, var3));
                        }
                    } else {
                        if (var1.method_10726() == class_2589.STOP_DESTROY_BLOCK) {
                            this.player.interactionManager.method_10764(var3);
                        } else if (var1.method_10726() == class_2589.ABORT_DESTROY_BLOCK) {
                            this.player.interactionManager.method_10769();
                        }

                        if (var2.getBlockState(var3).getBlock().getMaterial() != Material.AIR) {
                            this.player.networkHandler.sendPacket(new BlockUpdateS2CPacket(var2, var3));
                        }
                    }

                    return;
                }
            default:
                throw new IllegalArgumentException("Invalid player action");
        }
    }

    @Override
    public void onPlayerInteractBlock(PlayerInteractBlockC2SPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.player.getServerWorld());
        ServerWorld var2 = this.server.getWorld(this.player.dimension);
        ItemStack var3 = this.player.inventory.getMainHandStack();
        boolean var4 = false;
        BlockPos var5 = var1.getPos();
        Direction var6 = Direction.getById(var1.getDirectionId());
        this.player.updateLastActionTime();
        if (var1.getDirectionId() == 255) {
            if (var3 == null) {
                return;
            }

            this.player.interactionManager.interactItem(this.player, var2, var3);
        } else if (var5.getY() < this.server.getWorldHeight() - 1 || var6 != Direction.UP && var5.getY() < this.server.getWorldHeight()) {
            if (this.field_8944
                && this.player.squaredDistanceTo(var5.getX() + 0.5, var5.getY() + 0.5, var5.getZ() + 0.5) < 64.0
                && !this.server.isSpawnProtected(var2, var5, this.player)
                && var2.getWorldBorder().contains(var5)) {
                this.player
                    .interactionManager
                    .interactBlock(this.player, var2, var3, var5, var6, var1.getDistanceX(), var1.getDistanceY(), var1.getDistanceZ());
            }

            var4 = true;
        } else {
            TranslatableText var7 = new TranslatableText("build.tooHigh", this.server.getWorldHeight());
            var7.getStyle().setFormatting(Formatting.RED);
            this.player.networkHandler.sendPacket(new ChatMessageS2CPacket(var7));
            var4 = true;
        }

        if (var4) {
            this.player.networkHandler.sendPacket(new BlockUpdateS2CPacket(var2, var5));
            this.player.networkHandler.sendPacket(new BlockUpdateS2CPacket(var2, var5.offset(var6)));
        }

        var3 = this.player.inventory.getMainHandStack();
        if (var3 != null && var3.count == 0) {
            this.player.inventory.main[this.player.inventory.selectedSlot] = null;
            var3 = null;
        }

        if (var3 == null || var3.getMaxUseTime() == 0) {
            this.player.skipPacketSlotUpdates = true;
            this.player.inventory.main[this.player.inventory.selectedSlot] = ItemStack.copyOf(this.player.inventory.main[this.player.inventory.selectedSlot]);
            Slot var9 = this.player.openScreenHandler.getSlot(this.player.inventory, this.player.inventory.selectedSlot);
            this.player.openScreenHandler.sendContentUpdates();
            this.player.skipPacketSlotUpdates = false;
            if (!ItemStack.equalsAll(this.player.inventory.getMainHandStack(), var1.getStack())) {
                this.sendPacket(new ScreenHandlerSlotUpdateS2CPacket(this.player.openScreenHandler.syncId, var9.id, this.player.inventory.getMainHandStack()));
            }
        }
    }

    @Override
    public void onSpectatorTeleport(SpectatorTeleportC2SPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.player.getServerWorld());
        if (this.player.isSpectator()) {
            Entity var2 = null;

            for (ServerWorld var6 : this.server.worlds) {
                if (var6 != null) {
                    var2 = var1.getTarget(var6);
                    if (var2 != null) {
                        break;
                    }
                }
            }

            if (var2 != null) {
                this.player.method_10763(this.player);
                this.player.startRiding(null);
                if (var2.world != this.player.world) {
                    ServerWorld var7 = this.player.getServerWorld();
                    ServerWorld var8 = (ServerWorld)var2.world;
                    this.player.dimension = var2.dimension;
                    this.sendPacket(
                        new PlayerRespawnS2CPacket(
                            this.player.dimension,
                            var7.getGlobalDifficulty(),
                            var7.getLevelProperties().getGeneratorType(),
                            this.player.interactionManager.getGameMode()
                        )
                    );
                    var7.method_3700(this.player);
                    this.player.removed = false;
                    this.player.refreshPositionAndAngles(var2.x, var2.y, var2.z, var2.yaw, var2.pitch);
                    if (this.player.isAlive()) {
                        var7.checkChunk(this.player, false);
                        var8.spawnEntity(this.player);
                        var8.checkChunk(this.player, false);
                    }

                    this.player.setWorld(var8);
                    this.server.getPlayerManager().method_1986(this.player, var7);
                    this.player.refreshPositionAfterTeleport(var2.x, var2.y, var2.z);
                    this.player.interactionManager.setWorld(var8);
                    this.server.getPlayerManager().sendWorldInfo(this.player, var8);
                    this.server.getPlayerManager().method_2009(this.player);
                } else {
                    this.player.refreshPositionAfterTeleport(var2.x, var2.y, var2.z);
                }
            }
        }
    }

    @Override
    public void onResourcePackStatus(ResourcePackStatusC2SPacket var1) {
    }

    @Override
    public void onDisconnected(Text var1) {
        LOGGER.info(this.player.getTranslationKey() + " lost connection: " + var1);
        this.server.forcePlayerSampleUpdate();
        TranslatableText var2 = new TranslatableText("multiplayer.player.left", this.player.getName());
        var2.getStyle().setFormatting(Formatting.YELLOW);
        this.server.getPlayerManager().sendToAll(var2);
        this.player.method_2160();
        this.server.getPlayerManager().remove(this.player);
        if (this.server.isSinglePlayer() && this.player.getTranslationKey().equals(this.server.getUserName())) {
            LOGGER.info("Stopping singleplayer server as player logged out");
            this.server.stopRunning();
        }
    }

    public void sendPacket(Packet var1) {
        if (var1 instanceof ChatMessageS2CPacket) {
            ChatMessageS2CPacket var2 = (ChatMessageS2CPacket)var1;
            ChatVisibility var3 = this.player.method_8137();
            if (var3 == ChatVisibility.HIDDEN) {
                return;
            }

            if (var3 == ChatVisibility.SYSTEM && !var2.isNonChat()) {
                return;
            }
        }

        try {
            this.connection.send(var1);
        } catch (Throwable var5) {
            CrashReport var6 = CrashReport.create(var5, "Sending packet");
            CrashReportSection var4 = var6.addElement("Packet being sent");
            var4.add("Packet class", new class_4953(this, var1));
            throw new CrashException(var6);
        }
    }

    @Override
    public void onUpdateSelectedSlot(UpdateSelectedSlotC2SPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.player.getServerWorld());
        if (var1.getSelectedSlot() >= 0 && var1.getSelectedSlot() < PlayerInventory.getHotbarSize()) {
            this.player.inventory.selectedSlot = var1.getSelectedSlot();
            this.player.updateLastActionTime();
        } else {
            LOGGER.warn(this.player.getTranslationKey() + " tried to set an invalid carried item");
        }
    }

    @Override
    public void onChatMessage(ChatMessageC2SPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.player.getServerWorld());
        if (this.player.method_8137() == ChatVisibility.HIDDEN) {
            TranslatableText var5 = new TranslatableText("chat.cannotSend");
            var5.getStyle().setFormatting(Formatting.RED);
            this.sendPacket(new ChatMessageS2CPacket(var5));
        } else {
            this.player.updateLastActionTime();
            String var2 = var1.getChatMessage();
            var2 = StringUtils.normalizeSpace(var2);

            for (int var3 = 0; var3 < var2.length(); var3++) {
                if (!SharedConstants.isValidChar(var2.charAt(var3))) {
                    this.disconnect("Illegal characters in chat");
                    return;
                }
            }

            if (var2.startsWith("/")) {
                this.executeCommand(var2);
            } else {
                TranslatableText var6 = new TranslatableText("chat.type.text", this.player.getName(), var2);
                this.server.getPlayerManager().broadcastChatMessage(var6, false);
            }

            this.messageCooldown += 20;
            if (this.messageCooldown > 200 && !this.server.getPlayerManager().isOperator(this.player.getGameProfile())) {
                this.disconnect("disconnect.spam");
            }
        }
    }

    private void executeCommand(String var1) {
        this.server.getCommandManager().execute(this.player, var1);
    }

    @Override
    public void onHandSwing(HandSwingC2SPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.player.getServerWorld());
        this.player.updateLastActionTime();
        this.player.swingHand();
    }

    @Override
    public void onClientCommand(ClientCommandC2SPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.player.getServerWorld());
        this.player.updateLastActionTime();
        switch (var1.method_8020()) {
            case START_SNEAKING:
                this.player.setSneaking(true);
                break;
            case STOP_SNEAKING:
                this.player.setSneaking(false);
                break;
            case START_SPRINTING:
                this.player.setSprinting(true);
                break;
            case STOP_SPRINTING:
                this.player.setSprinting(false);
                break;
            case STOP_SLEEPING:
                this.player.awaken(false, true, true);
                this.field_8944 = false;
                break;
            case RIDING_JUMP:
                if (this.player.vehicle instanceof HorseBaseEntity) {
                    ((HorseBaseEntity)this.player.vehicle).method_6299(var1.getMountJumpHeight());
                }
                break;
            case OPEN_INVENTORY:
                if (this.player.vehicle instanceof HorseBaseEntity) {
                    ((HorseBaseEntity)this.player.vehicle).openInventory(this.player);
                }
                break;
            default:
                throw new IllegalArgumentException("Invalid client command!");
        }
    }

    @Override
    public void onPlayerInteractEntity(PlayerInteractEntityC2SPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.player.getServerWorld());
        ServerWorld var2 = this.server.getWorld(this.player.dimension);
        Entity var3 = var1.getEntity(var2);
        this.player.updateLastActionTime();
        if (var3 != null) {
            boolean var4 = this.player.canSee(var3);
            double var5 = 36.0;
            if (!var4) {
                var5 = 9.0;
            }

            if (this.player.squaredDistanceTo(var3) < var5) {
                if (var1.method_7984() == class_2062.INTERACT) {
                    this.player.method_3215(var3);
                } else if (var1.method_7984() == class_2062.INTERACT_AT) {
                    var3.interactAt(this.player, var1.getHitPosition());
                } else if (var1.method_7984() == class_2062.ATTACK) {
                    if (var3 instanceof ItemEntity || var3 instanceof ExperienceOrbEntity || var3 instanceof AbstractArrowEntity || var3 == this.player) {
                        this.disconnect("Attempting to attack an invalid entity");
                        this.server.warn("Player " + this.player.getTranslationKey() + " tried to attack an invalid entity");
                        return;
                    }

                    this.player.attack(var3);
                }
            }
        }
    }

    @Override
    public void onClientStatus(ClientStatusC2SPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.player.getServerWorld());
        this.player.updateLastActionTime();
        class_2055 var2 = var1.method_7955();
        switch (var2) {
            case PERFORM_RESPAWN:
                if (this.player.killedEnderdragon) {
                    this.player = this.server.getPlayerManager().respawnPlayer(this.player, 0, true);
                } else if (this.player.getServerWorld().getLevelProperties().isHardcore()) {
                    if (this.server.isSinglePlayer() && this.player.getTranslationKey().equals(this.server.getUserName())) {
                        this.player.networkHandler.disconnect("You have died. Game over, man, it's game over!");
                        this.server.method_2980();
                    } else {
                        BannedPlayerEntry var3 = new BannedPlayerEntry(
                            this.player.getGameProfile(), null, "(You just lost the game)", null, "Death in Hardcore"
                        );
                        this.server.getPlayerManager().getUserBanList().add(var3);
                        this.player.networkHandler.disconnect("You have died. Game over, man, it's game over!");
                    }
                } else {
                    if (this.player.getHealth() > 0.0F) {
                        return;
                    }

                    this.player = this.server.getPlayerManager().respawnPlayer(this.player, 0, false);
                }
                break;
            case REQUEST_STATS:
                this.player.getStatHandler().method_8273(this.player);
                break;
            case OPEN_INVENTORY_ACHIEVEMENT:
                this.player.incrementStat(AchievementsAndCriterions.TAKING_INVENTORY);
        }
    }

    @Override
    public void onGuiClose(GuiCloseC2SPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.player.getServerWorld());
        this.player.closeOpenedScreenHandler();
    }

    @Override
    public void onClickWindow(ClickWindowC2SPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.player.getServerWorld());
        this.player.updateLastActionTime();
        if (this.player.openScreenHandler.syncId == var1.getSyncId() && this.player.openScreenHandler.isNotRestricted(this.player)) {
            if (this.player.isSpectator()) {
                ArrayList var2 = Lists.newArrayList();

                for (int var3 = 0; var3 < this.player.openScreenHandler.slots.size(); var3++) {
                    var2.add(((Slot)this.player.openScreenHandler.slots.get(var3)).getStack());
                }

                this.player.updateScreenHandler(this.player.openScreenHandler, var2);
            } else {
                ItemStack var5 = this.player.openScreenHandler.onSlotClick(var1.getSlot(), var1.getButton(), var1.getActionType(), this.player);
                if (ItemStack.equalsAll(var1.getSelectedStack(), var5)) {
                    this.player.networkHandler.sendPacket(new ConfirmGuiActionS2CPacket(var1.getSyncId(), var1.getTransactionId(), true));
                    this.player.skipPacketSlotUpdates = true;
                    this.player.openScreenHandler.sendContentUpdates();
                    this.player.method_2158();
                    this.player.skipPacketSlotUpdates = false;
                } else {
                    this.transactions.set(this.player.openScreenHandler.syncId, var1.getTransactionId());
                    this.player.networkHandler.sendPacket(new ConfirmGuiActionS2CPacket(var1.getSyncId(), var1.getTransactionId(), false));
                    this.player.openScreenHandler.setPlayerRestriction(this.player, false);
                    ArrayList var6 = Lists.newArrayList();

                    for (int var4 = 0; var4 < this.player.openScreenHandler.slots.size(); var4++) {
                        var6.add(((Slot)this.player.openScreenHandler.slots.get(var4)).getStack());
                    }

                    this.player.updateScreenHandler(this.player.openScreenHandler, var6);
                }
            }
        }
    }

    @Override
    public void onButtonClick(ButtonClickC2SPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.player.getServerWorld());
        this.player.updateLastActionTime();
        if (this.player.openScreenHandler.syncId == var1.getSyncId()
            && this.player.openScreenHandler.isNotRestricted(this.player)
            && !this.player.isSpectator()) {
            this.player.openScreenHandler.onButtonClick(this.player, var1.getButtonId());
            this.player.openScreenHandler.sendContentUpdates();
        }
    }

    @Override
    public void onCreativeInventoryAction(CreativeInventoryActionC2SPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.player.getServerWorld());
        if (this.player.interactionManager.isCreative()) {
            boolean var2 = var1.getSlot() < 0;
            ItemStack var3 = var1.getItemStack();
            if (var3 != null && var3.hasNbt() && var3.getNbt().contains("BlockEntityTag", 10)) {
                NbtCompound var4 = var3.getNbt().getCompound("BlockEntityTag");
                if (var4.contains("x") && var4.contains("y") && var4.contains("z")) {
                    BlockPos var5 = new BlockPos(var4.getInt("x"), var4.getInt("y"), var4.getInt("z"));
                    BlockEntity var6 = this.player.world.getBlockEntity(var5);
                    if (var6 != null) {
                        NbtCompound var7 = new NbtCompound();
                        var6.toNbt(var7);
                        var7.remove("x");
                        var7.remove("y");
                        var7.remove("z");
                        var3.putSubNbt("BlockEntityTag", var7);
                    }
                }
            }

            boolean var8 = var1.getSlot() >= 1 && var1.getSlot() < 36 + PlayerInventory.getHotbarSize();
            boolean var9 = var3 == null || var3.getItem() != null;
            boolean var10 = var3 == null || var3.getData() >= 0 && var3.count <= 64 && var3.count > 0;
            if (var8 && var9 && var10) {
                if (var3 == null) {
                    this.player.playerScreenHandler.setStackInSlot(var1.getSlot(), null);
                } else {
                    this.player.playerScreenHandler.setStackInSlot(var1.getSlot(), var3);
                }

                this.player.playerScreenHandler.setPlayerRestriction(this.player, true);
            } else if (var2 && var9 && var10 && this.creativeItemDropThreshold < 200) {
                this.creativeItemDropThreshold += 20;
                ItemEntity var11 = this.player.dropItem(var3, true);
                if (var11 != null) {
                    var11.method_3058();
                }
            }
        }
    }

    @Override
    public void onConfirmTransaction(ConfirmGuiActionC2SPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.player.getServerWorld());
        Short var2 = (Short)this.transactions.get(this.player.openScreenHandler.syncId);
        if (var2 != null
            && var1.getSyncId() == var2
            && this.player.openScreenHandler.syncId == var1.getWindowId()
            && !this.player.openScreenHandler.isNotRestricted(this.player)
            && !this.player.isSpectator()) {
            this.player.openScreenHandler.setPlayerRestriction(this.player, true);
        }
    }

    @Override
    public void onSignUpdate(UpdateSignC2SPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.player.getServerWorld());
        this.player.updateLastActionTime();
        ServerWorld var2 = this.server.getWorld(this.player.dimension);
        BlockPos var3 = var1.getSignPos();
        if (var2.blockExists(var3)) {
            BlockEntity var4 = var2.getBlockEntity(var3);
            if (!(var4 instanceof SignBlockEntity)) {
                return;
            }

            SignBlockEntity var5 = (SignBlockEntity)var4;
            if (!var5.isEditable() || var5.getEditor() != this.player) {
                this.server.warn("Player " + this.player.getTranslationKey() + " just tried to change non-editable sign");
                return;
            }

            Text[] var6 = var1.getText();

            for (int var7 = 0; var7 < var6.length; var7++) {
                var5.text[var7] = new LiteralText(var6[var7].asUnformattedString());
            }

            var5.markDirty();
            var2.onBlockUpdate(var3);
        }
    }

    @Override
    public void onKeepAlive(KeepAliveC2SPacket var1) {
        if (var1.getTime() == this.field_8934) {
            int var2 = (int)(this.method_8169() - this.lastKeepAliveTime);
            this.player.ping = (this.player.ping * 3 + var2) / 4;
        }
    }

    private long method_8169() {
        return System.nanoTime() / 1000000L;
    }

    @Override
    public void onPlayerAbilities(UpdatePlayerAbilitiesC2SPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.player.getServerWorld());
        this.player.abilities.flying = var1.isFlying() && this.player.abilities.allowFlying;
    }

    @Override
    public void onRequestCommandCompletions(RequestCommandCompletionsC2SPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.player.getServerWorld());
        ArrayList var2 = Lists.newArrayList();

        for (String var4 : this.server.getCompletions(this.player, var1.getPartialCommand(), var1.getLookingAt())) {
            var2.add(var4);
        }

        this.player.networkHandler.sendPacket(new CommandSuggestionsS2CPacket(var2.toArray(new String[var2.size()])));
    }

    @Override
    public void onClientSettings(ClientSettingsC2SPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.player.getServerWorld());
        this.player.method_2150(var1);
    }

    @Override
    public void onCustomPayload(CustomPayloadC2SPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.player.getServerWorld());
        if ("MC|BEdit".equals(var1.getChannel())) {
            PacketByteBuf var44 = new PacketByteBuf(Unpooled.wrappedBuffer(var1.getPayload()));

            try {
                ItemStack var49 = var44.readItemStack();
                if (var49 == null) {
                    return;
                }

                if (!WritableBookItem.isValid(var49.getNbt())) {
                    throw new IOException("Invalid book tag!");
                }

                ItemStack var52 = this.player.inventory.getMainHandStack();
                if (var52 != null) {
                    if (var49.getItem() == Items.WRITABLE_BOOK && var49.getItem() == var52.getItem()) {
                        var52.putSubNbt("pages", var49.getNbt().getList("pages", 8));
                    }

                    return;
                }
            } catch (Exception var36) {
                LOGGER.error("Couldn't handle book info", var36);
                return;
            } finally {
                var44.release();
            }

            return;
        } else if ("MC|BSign".equals(var1.getChannel())) {
            PacketByteBuf var43 = new PacketByteBuf(Unpooled.wrappedBuffer(var1.getPayload()));

            try {
                ItemStack var48 = var43.readItemStack();
                if (var48 == null) {
                    return;
                }

                if (!WrittenBookItem.isValid(var48.getNbt())) {
                    throw new IOException("Invalid book tag!");
                }

                ItemStack var51 = this.player.inventory.getMainHandStack();
                if (var51 != null) {
                    if (var48.getItem() == Items.WRITTEN_BOOK && var51.getItem() == Items.WRITABLE_BOOK) {
                        var51.putSubNbt("author", new NbtString(this.player.getTranslationKey()));
                        var51.putSubNbt("title", new NbtString(var48.getNbt().getString("title")));
                        var51.putSubNbt("pages", var48.getNbt().getList("pages", 8));
                        var51.setItem(Items.WRITTEN_BOOK);
                    }

                    return;
                }
            } catch (Exception var38) {
                LOGGER.error("Couldn't sign book", var38);
                return;
            } finally {
                var43.release();
            }

            return;
        } else if ("MC|TrSel".equals(var1.getChannel())) {
            try {
                int var2 = var1.getPayload().readInt();
                ScreenHandler var3 = this.player.openScreenHandler;
                if (var3 instanceof VillagerScreenHandler) {
                    ((VillagerScreenHandler)var3).setRecipeIndex(var2);
                }
            } catch (Exception var35) {
                LOGGER.error("Couldn't select trade", var35);
            }
        } else if ("MC|AdvCdm".equals(var1.getChannel())) {
            if (!this.server.areCommandBlocksEnabled()) {
                this.player.sendMessage(new TranslatableText("advMode.notEnabled"));
            } else if (this.player.canUseCommand(2, "") && this.player.abilities.creativeMode) {
                PacketByteBuf var40 = var1.getPayload();

                try {
                    byte var45 = var40.readByte();
                    CommandBlockExecutor var4 = null;
                    if (var45 == 0) {
                        BlockEntity var5 = this.player.world.getBlockEntity(new BlockPos(var40.readInt(), var40.readInt(), var40.readInt()));
                        if (var5 instanceof CommandBlockBlockEntity) {
                            var4 = ((CommandBlockBlockEntity)var5).getCommandExecutor();
                        }
                    } else if (var45 == 1) {
                        Entity var53 = this.player.world.getEntityById(var40.readInt());
                        if (var53 instanceof CommandBlockMinecartEntity) {
                            var4 = ((CommandBlockMinecartEntity)var53).getCommandExecutor();
                        }
                    }

                    String var54 = var40.readString(var40.readableBytes());
                    boolean var6 = var40.readBoolean();
                    if (var4 != null) {
                        var4.setCommand(var54);
                        var4.setTrackOutput(var6);
                        if (!var6) {
                            var4.setLastOutput(null);
                        }

                        var4.markDirty();
                        this.player.sendMessage(new TranslatableText("advMode.setCommand.success", var54));
                    }
                } catch (Exception var33) {
                    LOGGER.error("Couldn't set command block", var33);
                } finally {
                    var40.release();
                }
            } else {
                this.player.sendMessage(new TranslatableText("advMode.notAllowed"));
            }
        } else if ("MC|Beacon".equals(var1.getChannel())) {
            if (this.player.openScreenHandler instanceof BeaconScreenHandler) {
                try {
                    PacketByteBuf var41 = var1.getPayload();
                    int var46 = var41.readInt();
                    int var50 = var41.readInt();
                    BeaconScreenHandler var55 = (BeaconScreenHandler)this.player.openScreenHandler;
                    Slot var56 = var55.getSlot(0);
                    if (var56.hasStack()) {
                        var56.takeStack(1);
                        Inventory var7 = var55.getPaymentInventory();
                        var7.setProperty(1, var46);
                        var7.setProperty(2, var50);
                        var7.markDirty();
                    }
                } catch (Exception var32) {
                    LOGGER.error("Couldn't set beacon", var32);
                }
            }
        } else if ("MC|ItemName".equals(var1.getChannel()) && this.player.openScreenHandler instanceof AnvilScreenHandler) {
            AnvilScreenHandler var42 = (AnvilScreenHandler)this.player.openScreenHandler;
            if (var1.getPayload() != null && var1.getPayload().readableBytes() >= 1) {
                String var47 = SharedConstants.stripInvalidChars(var1.getPayload().readString(32767));
                if (var47.length() <= 30) {
                    var42.rename(var47);
                }
            } else {
                var42.rename("");
            }
        }
    }
}

