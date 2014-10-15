package net.minecraft.server.network.handler;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.Futures;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import net.minecraft.SharedConstants;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.player.PlayerEntity__ChatVisibility;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.vehicle.CommandBlockMinecartEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.AnvilMenu;
import net.minecraft.inventory.menu.BeaconMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.TraderMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.BookAndQuillItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.WrittenBookItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtString;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.PacketUtils;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ArmSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientSettingsC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket__Status;
import net.minecraft.network.packet.c2s.play.CloseInventoryMenuC2SPacket;
import net.minecraft.network.packet.c2s.play.CommandSuggestionsC2SPacket;
import net.minecraft.network.packet.c2s.play.CreativeMenuSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.play.InventoryMenuClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.InventoryMenuConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.MenuClickButtonC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerAbilitiesC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket__Action;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket__Action;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerSpectateC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerUseC2SPacket;
import net.minecraft.network.packet.c2s.play.ResourcePackC2SPacket;
import net.minecraft.network.packet.c2s.play.SelectSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.SignUpdateC2SPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.CommandSuggestionsS2CPacket;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTeleportS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuConfirmS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuSlotContentS2CPacket;
import net.minecraft.network.packet.s2c.play.KeepAliveS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket__Argument;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerBanEntry;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Int2ObjectHashMap;
import net.minecraft.util.Tickable;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerPlayNetworkHandler implements ServerPlayPacketHandler, Tickable {
    private static final Logger LOGGER = LogManager.getLogger();
    public final Connection connection;
    private final MinecraftServer server;
    public ServerPlayerEntity player;
    private int ticks;
    private int requestedTeleportTime;
    private int floatingTime;
    private boolean moved;
    private int savedKeepAliveTime;
    private long keepAliveTime;
    private long lastKeepAliveUpdateTime;
    private int messageCooldown;
    private int dropItemCooldown;
    private Int2ObjectHashMap transactions = new Int2ObjectHashMap();
    private double teleportTargetX;
    private double teleportTargetY;
    private double teleportTargetZ;
    private boolean teleported = true;

    public ServerPlayNetworkHandler(MinecraftServer var1, Connection var2, ServerPlayerEntity var3) {
        this.server = var1;
        this.connection = var2;
        var2.setListener(this);
        this.player = var3;
        var3.networkHandler = this;
    }

    @Override
    public void tick() {
        this.moved = false;
        this.ticks++;
        this.server.profiler.push("keepAlive");
        if (this.ticks - this.lastKeepAliveUpdateTime > 40L) {
            this.lastKeepAliveUpdateTime = this.ticks;
            this.keepAliveTime = this.getTimeMillis();
            this.savedKeepAliveTime = (int)this.keepAliveTime;
            this.sendPacket(new KeepAliveS2CPacket(this.savedKeepAliveTime));
        }

        this.server.profiler.pop();
        if (this.messageCooldown > 0) {
            this.messageCooldown--;
        }

        if (this.dropItemCooldown > 0) {
            this.dropItemCooldown--;
        }

        if (this.player.getLastActionTime() > 0L
            && this.server.getPlayerIdleTimeout() > 0
            && MinecraftServer.getTimeMillis() - this.player.getLastActionTime() > this.server.getPlayerIdleTimeout() * 1000 * 60) {
            this.disconnect("You have been idle for too long!");
        }
    }

    public Connection getConnection() {
        return this.connection;
    }

    public void disconnect(String var1) {
        LiteralText var2 = new LiteralText(var1);
        this.connection.send(new DisconnectS2CPacket(var2), new ServerPlayNetworkHandler__61012337(this, var2));
        this.connection.disableAutoRead();
        Futures.getUnchecked(this.server.executeTask(new ServerPlayNetworkHandler__67720234(this)));
    }

    @Override
    public void handlePlayerInput(PlayerInputC2SPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.player.getServerWorld());
        this.player.setPlayerInput(var1.getSidewaysSpeed(), var1.getForwardSpeed(), var1.getJumping(), var1.getSneaking());
    }

    @Override
    public void handlePlayerMove(PlayerMoveC2SPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.player.getServerWorld());
        ServerWorld var2 = this.server.getWorld(this.player.dimension);
        this.moved = true;
        if (!this.player.leavingTheEnd) {
            double var3 = this.player.x;
            double var5 = this.player.y;
            double var7 = this.player.z;
            double var9 = 0.0;
            double var11 = var1.getX() - this.teleportTargetX;
            double var13 = var1.getMinY() - this.teleportTargetY;
            double var15 = var1.getZ() - this.teleportTargetZ;
            if (var1.hasPos()) {
                var9 = var11 * var11 + var13 * var13 + var15 * var15;
                if (!this.teleported && var9 < 0.25) {
                    this.teleported = true;
                }
            }

            if (this.teleported) {
                this.requestedTeleportTime = this.ticks;
                if (this.player.vehicle != null) {
                    float var47 = this.player.yaw;
                    float var18 = this.player.pitch;
                    this.player.vehicle.updateRiderPositon();
                    double var48 = this.player.x;
                    double var49 = this.player.y;
                    double var50 = this.player.z;
                    if (var1.hasAngles()) {
                        var47 = var1.getYaw();
                        var18 = var1.getPitch();
                    }

                    this.player.onGround = var1.getOnGround();
                    this.player.tickPlayer();
                    this.player.updatePositionAndAngles(var48, var49, var50, var47, var18);
                    if (this.player.vehicle != null) {
                        this.player.vehicle.updateRiderPositon();
                    }

                    this.server.getPlayerManager().move(this.player);
                    if (this.player.vehicle != null) {
                        if (var9 > 4.0) {
                            Entity var51 = this.player.vehicle;
                            this.player.networkHandler.sendPacket(new EntityTeleportS2CPacket(var51));
                            this.teleport(this.player.x, this.player.y, this.player.z, this.player.yaw, this.player.pitch);
                        }

                        this.player.vehicle.velocityDirty = true;
                    }

                    if (this.teleported) {
                        this.teleportTargetX = this.player.x;
                        this.teleportTargetY = this.player.y;
                        this.teleportTargetZ = this.player.z;
                    }

                    var2.tickEntity(this.player);
                    return;
                }

                if (this.player.isSleeping()) {
                    this.player.tickPlayer();
                    this.player.updatePositionAndAngles(this.teleportTargetX, this.teleportTargetY, this.teleportTargetZ, this.player.yaw, this.player.pitch);
                    var2.tickEntity(this.player);
                    return;
                }

                double var17 = this.player.y;
                this.teleportTargetX = this.player.x;
                this.teleportTargetY = this.player.y;
                this.teleportTargetZ = this.player.z;
                double var19 = this.player.x;
                double var21 = this.player.y;
                double var23 = this.player.z;
                float var25 = this.player.yaw;
                float var26 = this.player.pitch;
                if (var1.hasPos() && var1.getMinY() == -999.0) {
                    var1.setHasPos(false);
                }

                if (var1.hasPos()) {
                    var19 = var1.getX();
                    var21 = var1.getMinY();
                    var23 = var1.getZ();
                    if (Math.abs(var1.getX()) > 3.0E7 || Math.abs(var1.getZ()) > 3.0E7) {
                        this.disconnect("Illegal position");
                        return;
                    }
                }

                if (var1.hasAngles()) {
                    var25 = var1.getYaw();
                    var26 = var1.getPitch();
                }

                this.player.tickPlayer();
                this.player.updatePositionAndAngles(this.teleportTargetX, this.teleportTargetY, this.teleportTargetZ, var25, var26);
                if (!this.teleported) {
                    return;
                }

                double var27 = var19 - this.player.x;
                double var29 = var21 - this.player.y;
                double var31 = var23 - this.player.z;
                double var33 = Math.min(Math.abs(var27), Math.abs(this.player.velocityX));
                double var35 = Math.min(Math.abs(var29), Math.abs(this.player.velocityY));
                double var37 = Math.min(Math.abs(var31), Math.abs(this.player.velocityZ));
                double var39 = var33 * var33 + var35 * var35 + var37 * var37;
                if (var39 > 100.0 && (!this.server.isSingleplayer() || !this.server.getUsername().equals(this.player.getName()))) {
                    LOGGER.warn(
                        this.player.getName() + " moved too quickly! " + var27 + "," + var29 + "," + var31 + " (" + var33 + ", " + var35 + ", " + var37 + ")"
                    );
                    this.teleport(this.teleportTargetX, this.teleportTargetY, this.teleportTargetZ, this.player.yaw, this.player.pitch);
                    return;
                }

                float var41 = 0.0625F;
                boolean var42 = var2.getCollisions(this.player, this.player.getShape().contract(var41, var41, var41)).isEmpty();
                if (this.player.onGround && !var1.getOnGround() && var29 > 0.0) {
                    this.player.jump();
                }

                this.player.move(var27, var29, var31);
                this.player.onGround = var1.getOnGround();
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
                    LOGGER.warn(this.player.getName() + " moved wrongly!");
                }

                this.player.updatePositionAndAngles(var19, var21, var23, var25, var26);
                this.player.tickNonRidingMovementRelatedStats(this.player.x - var3, this.player.y - var5, this.player.z - var7);
                if (!this.player.noClip) {
                    boolean var46 = var2.getCollisions(this.player, this.player.getShape().contract(var41, var41, var41)).isEmpty();
                    if (var42 && (var45 || !var46) && !this.player.isSleeping()) {
                        this.teleport(this.teleportTargetX, this.teleportTargetY, this.teleportTargetZ, var25, var26);
                        return;
                    }
                }

                Box var56 = this.player.getShape().grown(var41, var41, var41).expanded(0.0, -0.55, 0.0);
                if (this.server.isFlightEnabled() || this.player.abilities.canFly || var2.containsNonAir(var56)) {
                    this.floatingTime = 0;
                } else if (var43 >= -0.03125) {
                    this.floatingTime++;
                    if (this.floatingTime > 80) {
                        LOGGER.warn(this.player.getName() + " was kicked for floating too long!");
                        this.disconnect("Flying is not enabled on this server");
                        return;
                    }
                }

                this.player.onGround = var1.getOnGround();
                this.server.getPlayerManager().move(this.player);
                this.player.handleFall(this.player.y - var17, var1.getOnGround());
            } else if (this.ticks - this.requestedTeleportTime > 20) {
                this.teleport(this.teleportTargetX, this.teleportTargetY, this.teleportTargetZ, this.player.yaw, this.player.pitch);
            }
        }
    }

    public void teleport(double var1, double var3, double var5, float var7, float var8) {
        this.teleport(var1, var3, var5, var7, var8, Collections.emptySet());
    }

    public void teleport(double var1, double var3, double var5, float var7, float var8, Set var9) {
        this.teleported = false;
        this.teleportTargetX = var1;
        this.teleportTargetY = var3;
        this.teleportTargetZ = var5;
        if (var9.contains(PlayerMoveS2CPacket__Argument.X)) {
            this.teleportTargetX = this.teleportTargetX + this.player.x;
        }

        if (var9.contains(PlayerMoveS2CPacket__Argument.Y)) {
            this.teleportTargetY = this.teleportTargetY + this.player.y;
        }

        if (var9.contains(PlayerMoveS2CPacket__Argument.Z)) {
            this.teleportTargetZ = this.teleportTargetZ + this.player.z;
        }

        float var10 = var7;
        float var11 = var8;
        if (var9.contains(PlayerMoveS2CPacket__Argument.YAW)) {
            var10 += this.player.yaw;
        }

        if (var9.contains(PlayerMoveS2CPacket__Argument.PITCH)) {
            var11 += this.player.pitch;
        }

        this.player.updatePositionAndAngles(this.teleportTargetX, this.teleportTargetY, this.teleportTargetZ, var10, var11);
        this.player.networkHandler.sendPacket(new PlayerMoveS2CPacket(var1, var3, var5, var7, var8, var9));
    }

    @Override
    public void handlePlayerHandAction(PlayerHandActionC2SPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.player.getServerWorld());
        ServerWorld var2 = this.server.getWorld(this.player.dimension);
        BlockPos var3 = var1.getPos();
        this.player.updateLastActionTime();
        switch (var1.getAction()) {
            case DROP_ITEM:
                if (!this.player.isSpectator()) {
                    this.player.dropItem(false);
                }

                return;
            case DROP_ALL_ITEMS:
                if (!this.player.isSpectator()) {
                    this.player.dropItem(true);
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
                    if (var1.getAction() == PlayerHandActionC2SPacket__Action.START_DESTROY_BLOCK) {
                        if (!this.server.isSpawnProtected(var2, var3, this.player) && var2.getWorldBorder().contains(var3)) {
                            this.player.interactionManager.startMiningBlock(var3, var1.getFace());
                        } else {
                            this.player.networkHandler.sendPacket(new BlockUpdateS2CPacket(var2, var3));
                        }
                    } else {
                        if (var1.getAction() == PlayerHandActionC2SPacket__Action.STOP_DESTROY_BLOCK) {
                            this.player.interactionManager.finishMiningBlock(var3);
                        } else if (var1.getAction() == PlayerHandActionC2SPacket__Action.ABORT_DESTROY_BLOCK) {
                            this.player.interactionManager.stopMiningBlock();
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
    public void handlePlayerUse(PlayerUseC2SPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.player.getServerWorld());
        ServerWorld var2 = this.server.getWorld(this.player.dimension);
        ItemStack var3 = this.player.inventory.getSelectedItem();
        boolean var4 = false;
        BlockPos var5 = var1.getPos();
        Direction var6 = Direction.byId(var1.getFace());
        this.player.updateLastActionTime();
        if (var1.getFace() == 255) {
            if (var3 == null) {
                return;
            }

            this.player.interactionManager.useItem(this.player, var2, var3);
        } else if (var5.getY() < this.server.getWorldHeight() - 1 || var6 != Direction.UP && var5.getY() < this.server.getWorldHeight()) {
            if (this.teleported
                && this.player.squaredDistanceTo(var5.getX() + 0.5, var5.getY() + 0.5, var5.getZ() + 0.5) < 64.0
                && !this.server.isSpawnProtected(var2, var5, this.player)
                && var2.getWorldBorder().contains(var5)) {
                this.player.interactionManager.useBlock(this.player, var2, var3, var5, var6, var1.getFaceX(), var1.getFaceY(), var1.getFaceZ());
            }

            var4 = true;
        } else {
            TranslatableText var7 = new TranslatableText("build.tooHigh", this.server.getWorldHeight());
            var7.getStyle().setColor(Formatting.RED);
            this.player.networkHandler.sendPacket(new ChatMessageS2CPacket(var7));
            var4 = true;
        }

        if (var4) {
            this.player.networkHandler.sendPacket(new BlockUpdateS2CPacket(var2, var5));
            this.player.networkHandler.sendPacket(new BlockUpdateS2CPacket(var2, var5.offset(var6)));
        }

        var3 = this.player.inventory.getSelectedItem();
        if (var3 != null && var3.size == 0) {
            this.player.inventory.items[this.player.inventory.selectedSlot] = null;
            var3 = null;
        }

        if (var3 == null || var3.getUseDuration() == 0) {
            this.player.useItemCooldown = true;
            this.player.inventory.items[this.player.inventory.selectedSlot] = ItemStack.copyOf(this.player.inventory.items[this.player.inventory.selectedSlot]);
            InventorySlot var9 = this.player.menu.getSlot(this.player.inventory, this.player.inventory.selectedSlot);
            this.player.menu.updateListeners();
            this.player.useItemCooldown = false;
            if (!ItemStack.matches(this.player.inventory.getSelectedItem(), var1.getItemInHand())) {
                this.sendPacket(new InventoryMenuSlotContentS2CPacket(this.player.menu.networkId, var9.index, this.player.inventory.getSelectedItem()));
            }
        }
    }

    @Override
    public void handlePlayerSpectate(PlayerSpectateC2SPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.player.getServerWorld());
        if (this.player.isSpectator()) {
            Entity var2 = null;

            for (ServerWorld var6 : this.server.worlds) {
                if (var6 != null) {
                    var2 = var1.getSpectateTarget(var6);
                    if (var2 != null) {
                        break;
                    }
                }
            }

            if (var2 != null) {
                this.player.setCamera(this.player);
                this.player.startRiding(null);
                if (var2.world != this.player.world) {
                    ServerWorld var7 = this.player.getServerWorld();
                    ServerWorld var8 = (ServerWorld)var2.world;
                    this.player.dimension = var2.dimension;
                    this.sendPacket(
                        new PlayerRespawnS2CPacket(
                            this.player.dimension, var7.getDifficulty(), var7.getData().getGeneratorType(), this.player.interactionManager.getGameMode()
                        )
                    );
                    var7.removeEntityNow(this.player);
                    this.player.removed = false;
                    this.player.setPositionAndAngles(var2.x, var2.y, var2.z, var2.yaw, var2.pitch);
                    if (this.player.isAlive()) {
                        var7.tickEntity(this.player, false);
                        var8.addEntity(this.player);
                        var8.tickEntity(this.player, false);
                    }

                    this.player.setWorld(var8);
                    this.server.getPlayerManager().onChangedDimension(this.player, var7);
                    this.player.teleport(var2.x, var2.y, var2.z);
                    this.player.interactionManager.setWorld(var8);
                    this.server.getPlayerManager().sendWorldInfo(this.player, var8);
                    this.server.getPlayerManager().sendPlayerInfo(this.player);
                } else {
                    this.player.teleport(var2.x, var2.y, var2.z);
                }
            }
        }
    }

    @Override
    public void handleResourcePackResponse(ResourcePackC2SPacket var1) {
    }

    @Override
    public void onDisconnect(Text var1) {
        LOGGER.info(this.player.getName() + " lost connection: " + var1);
        this.server.forcePlayerSampleUpdate();
        TranslatableText var2 = new TranslatableText("multiplayer.player.left", this.player.getDisplayName());
        var2.getStyle().setColor(Formatting.YELLOW);
        this.server.getPlayerManager().sendSystemMessage(var2);
        this.player.onDisconnect();
        this.server.getPlayerManager().remove(this.player);
        if (this.server.isSingleplayer() && this.player.getName().equals(this.server.getUsername())) {
            LOGGER.info("Stopping singleplayer server as player logged out");
            this.server.stop();
        }
    }

    public void sendPacket(Packet var1) {
        if (var1 instanceof ChatMessageS2CPacket) {
            ChatMessageS2CPacket var2 = (ChatMessageS2CPacket)var1;
            PlayerEntity__ChatVisibility var3 = this.player.getChatVisibility();
            if (var3 == PlayerEntity__ChatVisibility.HIDDEN) {
                return;
            }

            if (var3 == PlayerEntity__ChatVisibility.SYSTEM && !var2.isSystemMessage()) {
                return;
            }
        }

        try {
            this.connection.send(var1);
        } catch (Throwable var5) {
            CrashReport var6 = CrashReport.of(var5, "Sending packet");
            CrashReportCategory var4 = var6.addCategory("Packet being sent");
            var4.add("Packet class", new ServerPlayNetworkHandler__25303311(this, var1));
            throw new CrashException(var6);
        }
    }

    @Override
    public void handleSelectSlot(SelectSlotC2SPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.player.getServerWorld());
        if (var1.getSlot() >= 0 && var1.getSlot() < PlayerInventory.getHotbarSize()) {
            this.player.inventory.selectedSlot = var1.getSlot();
            this.player.updateLastActionTime();
        } else {
            LOGGER.warn(this.player.getName() + " tried to set an invalid carried item");
        }
    }

    @Override
    public void handleChatMessage(ChatMessageC2SPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.player.getServerWorld());
        if (this.player.getChatVisibility() == PlayerEntity__ChatVisibility.HIDDEN) {
            TranslatableText var5 = new TranslatableText("chat.cannotSend");
            var5.getStyle().setColor(Formatting.RED);
            this.sendPacket(new ChatMessageS2CPacket(var5));
        } else {
            this.player.updateLastActionTime();
            String var2 = var1.getMessage();
            var2 = StringUtils.normalizeSpace(var2);

            for (int var3 = 0; var3 < var2.length(); var3++) {
                if (!SharedConstants.isValidChatChar(var2.charAt(var3))) {
                    this.disconnect("Illegal characters in chat");
                    return;
                }
            }

            if (var2.startsWith("/")) {
                this.runCommand(var2);
            } else {
                TranslatableText var6 = new TranslatableText("chat.type.text", this.player.getDisplayName(), var2);
                this.server.getPlayerManager().sendMessage(var6, false);
            }

            this.messageCooldown += 20;
            if (this.messageCooldown > 200 && !this.server.getPlayerManager().isOp(this.player.getGameProfile())) {
                this.disconnect("disconnect.spam");
            }
        }
    }

    private void runCommand(String var1) {
        this.server.getCommandHandler().run(this.player, var1);
    }

    @Override
    public void handleArmSwing(ArmSwingC2SPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.player.getServerWorld());
        this.player.updateLastActionTime();
        this.player.swingArm();
    }

    @Override
    public void handlePlayerMovementAction(PlayerMovementActionC2SPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.player.getServerWorld());
        this.player.updateLastActionTime();
        switch (var1.getAction()) {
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
                this.player.wakeUp(false, true, true);
                this.teleported = false;
                break;
            case RIDING_JUMP:
                if (this.player.vehicle instanceof HorseBaseEntity) {
                    ((HorseBaseEntity)this.player.vehicle).setJumpStrength(var1.getData());
                }
                break;
            case OPEN_HORSE_INVENTORY:
                if (this.player.vehicle instanceof HorseBaseEntity) {
                    ((HorseBaseEntity)this.player.vehicle).openInventory(this.player);
                }
                break;
            default:
                throw new IllegalArgumentException("Invalid client command!");
        }
    }

    @Override
    public void handleInteractEntity(PlayerInteractEntityC2SPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.player.getServerWorld());
        ServerWorld var2 = this.server.getWorld(this.player.dimension);
        Entity var3 = var1.getInteractTarget(var2);
        this.player.updateLastActionTime();
        if (var3 != null) {
            boolean var4 = this.player.canSee(var3);
            double var5 = 36.0;
            if (!var4) {
                var5 = 9.0;
            }

            if (this.player.squaredDistanceTo(var3) < var5) {
                if (var1.getAction() == PlayerInteractEntityC2SPacket__Action.INTERACT) {
                    this.player.interact(var3);
                } else if (var1.getAction() == PlayerInteractEntityC2SPacket__Action.INTERACT_AT) {
                    var3.interactAt(this.player, var1.getOffset());
                } else if (var1.getAction() == PlayerInteractEntityC2SPacket__Action.ATTACK) {
                    if (var3 instanceof ItemEntity || var3 instanceof ExperienceOrbEntity || var3 instanceof ArrowEntity || var3 == this.player) {
                        this.disconnect("Attempting to attack an invalid entity");
                        this.server.warn("Player " + this.player.getName() + " tried to attack an invalid entity");
                        return;
                    }

                    this.player.attack(var3);
                }
            }
        }
    }

    @Override
    public void handleClientStatus(ClientStatusC2SPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.player.getServerWorld());
        this.player.updateLastActionTime();
        ClientStatusC2SPacket__Status var2 = var1.getStatus();
        switch (var2) {
            case PERFORM_RESPAWN:
                if (this.player.leavingTheEnd) {
                    this.player = this.server.getPlayerManager().respawn(this.player, 0, true);
                } else if (this.player.getServerWorld().getData().isHardcore()) {
                    if (this.server.isSingleplayer() && this.player.getName().equals(this.server.getUsername())) {
                        this.player.networkHandler.disconnect("You have died. Game over, man, it's game over!");
                        this.server.deleteWorldAndStop();
                    } else {
                        PlayerBanEntry var3 = new PlayerBanEntry(this.player.getGameProfile(), null, "(You just lost the game)", null, "Death in Hardcore");
                        this.server.getPlayerManager().getBans().add(var3);
                        this.player.networkHandler.disconnect("You have died. Game over, man, it's game over!");
                    }
                } else {
                    if (this.player.getHealth() > 0.0F) {
                        return;
                    }

                    this.player = this.server.getPlayerManager().respawn(this.player, 0, false);
                }
                break;
            case REQUEST_STATS:
                this.player.getStats().sendStats(this.player);
                break;
            case OPEN_INVENTORY_ACHIEVEMENT:
                this.player.incrementStat(Achievements.OPEN_INVENTORY);
        }
    }

    @Override
    public void handleCloseInventoryMenu(CloseInventoryMenuC2SPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.player.getServerWorld());
        this.player.doCloseMenu();
    }

    @Override
    public void handleInventoryMenuClickSlot(InventoryMenuClickSlotC2SPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.player.getServerWorld());
        this.player.updateLastActionTime();
        if (this.player.menu.networkId == var1.getMenuId() && this.player.menu.isSynced(this.player)) {
            if (this.player.isSpectator()) {
                ArrayList var2 = Lists.newArrayList();

                for (int var3 = 0; var3 < this.player.menu.slots.size(); var3++) {
                    var2.add(((InventorySlot)this.player.menu.slots.get(var3)).getItem());
                }

                this.player.onMenuChanged(this.player.menu, var2);
            } else {
                ItemStack var5 = this.player.menu.onClickSlot(var1.getSlot(), var1.getClickData(), var1.getAction(), this.player);
                if (ItemStack.matches(var1.getItem(), var5)) {
                    this.player.networkHandler.sendPacket(new InventoryMenuConfirmS2CPacket(var1.getMenuId(), var1.getActionId(), true));
                    this.player.useItemCooldown = true;
                    this.player.menu.updateListeners();
                    this.player.use();
                    this.player.useItemCooldown = false;
                } else {
                    this.transactions.put(this.player.menu.networkId, var1.getActionId());
                    this.player.networkHandler.sendPacket(new InventoryMenuConfirmS2CPacket(var1.getMenuId(), var1.getActionId(), false));
                    this.player.menu.setSynced(this.player, false);
                    ArrayList var6 = Lists.newArrayList();

                    for (int var4 = 0; var4 < this.player.menu.slots.size(); var4++) {
                        var6.add(((InventorySlot)this.player.menu.slots.get(var4)).getItem());
                    }

                    this.player.onMenuChanged(this.player.menu, var6);
                }
            }
        }
    }

    @Override
    public void handleMenuClickButton(MenuClickButtonC2SPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.player.getServerWorld());
        this.player.updateLastActionTime();
        if (this.player.menu.networkId == var1.getMenuId() && this.player.menu.isSynced(this.player) && !this.player.isSpectator()) {
            this.player.menu.onButtonClick(this.player, var1.getButtonId());
            this.player.menu.updateListeners();
        }
    }

    @Override
    public void handleCreativeMenuSlot(CreativeMenuSlotC2SPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.player.getServerWorld());
        if (this.player.interactionManager.isCreative()) {
            boolean var2 = var1.getSlotId() < 0;
            ItemStack var3 = var1.getItem();
            if (var3 != null && var3.hasNbt() && var3.getNbt().contains("BlockEntityTag", 10)) {
                NbtCompound var4 = var3.getNbt().getCompound("BlockEntityTag");
                if (var4.contains("x") && var4.contains("y") && var4.contains("z")) {
                    BlockPos var5 = new BlockPos(var4.getInt("x"), var4.getInt("y"), var4.getInt("z"));
                    BlockEntity var6 = this.player.world.getBlockEntity(var5);
                    if (var6 != null) {
                        NbtCompound var7 = new NbtCompound();
                        var6.writeNbt(var7);
                        var7.remove("x");
                        var7.remove("y");
                        var7.remove("z");
                        var3.addToNbt("BlockEntityTag", var7);
                    }
                }
            }

            boolean var8 = var1.getSlotId() >= 1 && var1.getSlotId() < 36 + PlayerInventory.getHotbarSize();
            boolean var9 = var3 == null || var3.getItem() != null;
            boolean var10 = var3 == null || var3.getMetadata() >= 0 && var3.size <= 64 && var3.size > 0;
            if (var8 && var9 && var10) {
                if (var3 == null) {
                    this.player.playerMenu.setItem(var1.getSlotId(), null);
                } else {
                    this.player.playerMenu.setItem(var1.getSlotId(), var3);
                }

                this.player.playerMenu.setSynced(this.player, true);
            } else if (var2 && var9 && var10 && this.dropItemCooldown < 200) {
                this.dropItemCooldown += 20;
                ItemEntity var11 = this.player.dropItem(var3, true);
                if (var11 != null) {
                    var11.resetAge();
                }
            }
        }
    }

    @Override
    public void handleInventoryMenuConfirm(InventoryMenuConfirmC2SPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.player.getServerWorld());
        Short var2 = (Short)this.transactions.get(this.player.menu.networkId);
        if (var2 != null
            && var1.getActionId() == var2
            && this.player.menu.networkId == var1.getMenuId()
            && !this.player.menu.isSynced(this.player)
            && !this.player.isSpectator()) {
            this.player.menu.setSynced(this.player, true);
        }
    }

    @Override
    public void handleSignUpdate(SignUpdateC2SPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.player.getServerWorld());
        this.player.updateLastActionTime();
        ServerWorld var2 = this.server.getWorld(this.player.dimension);
        BlockPos var3 = var1.getPos();
        if (var2.isChunkLoaded(var3)) {
            BlockEntity var4 = var2.getBlockEntity(var3);
            if (!(var4 instanceof SignBlockEntity)) {
                return;
            }

            SignBlockEntity var5 = (SignBlockEntity)var4;
            if (!var5.isEditable() || var5.getPlayer() != this.player) {
                this.server.warn("Player " + this.player.getName() + " just tried to change non-editable sign");
                return;
            }

            Text[] var6 = var1.getLines();

            for (int var7 = 0; var7 < var6.length; var7++) {
                var5.lines[var7] = new LiteralText(var6[var7].getString());
            }

            var5.markDirty();
            var2.notifyBlockChanged(var3);
        }
    }

    @Override
    public void handleKeepAlive(KeepAliveC2SPacket var1) {
        if (var1.getTimeMillis() == this.savedKeepAliveTime) {
            int var2 = (int)(this.getTimeMillis() - this.keepAliveTime);
            this.player.ping = (this.player.ping * 3 + var2) / 4;
        }
    }

    private long getTimeMillis() {
        return System.nanoTime() / 1000000L;
    }

    @Override
    public void handlePlayerAbilities(PlayerAbilitiesC2SPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.player.getServerWorld());
        this.player.abilities.flying = var1.isFlying() && this.player.abilities.canFly;
    }

    @Override
    public void handleCommandSuggestions(CommandSuggestionsC2SPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.player.getServerWorld());
        ArrayList var2 = Lists.newArrayList();

        for (String var4 : this.server.getCommandSuggestions(this.player, var1.getCommand(), var1.getPos())) {
            var2.add(var4);
        }

        this.player.networkHandler.sendPacket(new CommandSuggestionsS2CPacket(var2.toArray(new String[var2.size()])));
    }

    @Override
    public void handleClientSettings(ClientSettingsC2SPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.player.getServerWorld());
        this.player.updateSettings(var1);
    }

    @Override
    public void handleCustomPayload(CustomPayloadC2SPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.player.getServerWorld());
        if ("MC|BEdit".equals(var1.getChannel())) {
            PacketByteBuf var44 = new PacketByteBuf(Unpooled.wrappedBuffer(var1.getData()));

            try {
                ItemStack var49 = var44.readItem();
                if (var49 == null) {
                    return;
                }

                if (!BookAndQuillItem.isValid(var49.getNbt())) {
                    throw new IOException("Invalid book tag!");
                }

                ItemStack var52 = this.player.inventory.getSelectedItem();
                if (var52 != null) {
                    if (var49.getItem() == Items.WRITABLE_BOOK && var49.getItem() == var52.getItem()) {
                        var52.addToNbt("pages", var49.getNbt().getList("pages", 8));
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
            PacketByteBuf var43 = new PacketByteBuf(Unpooled.wrappedBuffer(var1.getData()));

            try {
                ItemStack var48 = var43.readItem();
                if (var48 == null) {
                    return;
                }

                if (!WrittenBookItem.isValid(var48.getNbt())) {
                    throw new IOException("Invalid book tag!");
                }

                ItemStack var51 = this.player.inventory.getSelectedItem();
                if (var51 != null) {
                    if (var48.getItem() == Items.WRITTEN_BOOK && var51.getItem() == Items.WRITABLE_BOOK) {
                        var51.addToNbt("author", new NbtString(this.player.getName()));
                        var51.addToNbt("title", new NbtString(var48.getNbt().getString("title")));
                        var51.addToNbt("pages", var48.getNbt().getList("pages", 8));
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
                int var2 = var1.getData().readInt();
                InventoryMenu var3 = this.player.menu;
                if (var3 instanceof TraderMenu) {
                    ((TraderMenu)var3).setRecipeIndex(var2);
                }
            } catch (Exception var35) {
                LOGGER.error("Couldn't select trade", var35);
            }
        } else if ("MC|AdvCdm".equals(var1.getChannel())) {
            if (!this.server.areCommandBlocksEnabled()) {
                this.player.sendMessage(new TranslatableText("advMode.notEnabled"));
            } else if (this.player.canUseCommand(2, "") && this.player.abilities.creativeMode) {
                PacketByteBuf var40 = var1.getData();

                try {
                    byte var45 = var40.readByte();
                    CommandExecutor var4 = null;
                    if (var45 == 0) {
                        BlockEntity var5 = this.player.world.getBlockEntity(new BlockPos(var40.readInt(), var40.readInt(), var40.readInt()));
                        if (var5 instanceof CommandBlockBlockEntity) {
                            var4 = ((CommandBlockBlockEntity)var5).getCommandExecutor();
                        }
                    } else if (var45 == 1) {
                        Entity var53 = this.player.world.getEntity(var40.readInt());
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
            if (this.player.menu instanceof BeaconMenu) {
                try {
                    PacketByteBuf var41 = var1.getData();
                    int var46 = var41.readInt();
                    int var50 = var41.readInt();
                    BeaconMenu var55 = (BeaconMenu)this.player.menu;
                    InventorySlot var56 = var55.getSlot(0);
                    if (var56.hasItem()) {
                        var56.removeItem(1);
                        Inventory var7 = var55.getBeacon();
                        var7.setData(1, var46);
                        var7.setData(2, var50);
                        var7.markDirty();
                    }
                } catch (Exception var32) {
                    LOGGER.error("Couldn't set beacon", var32);
                }
            }
        } else if ("MC|ItemName".equals(var1.getChannel()) && this.player.menu instanceof AnvilMenu) {
            AnvilMenu var42 = (AnvilMenu)this.player.menu;
            if (var1.getData() != null && var1.getData().readableBytes() >= 1) {
                String var47 = SharedConstants.stripInvalidChars(var1.getData().readString(32767));
                if (var47.length() <= 30) {
                    var42.setItemName(var47);
                }
            } else {
                var42.setItemName("");
            }
        }
    }
}

