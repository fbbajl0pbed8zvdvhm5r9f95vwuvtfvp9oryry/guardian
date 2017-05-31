package net.minecraft.server.network.handler;

import com.google.common.collect.Lists;
import com.google.common.primitives.Doubles;
import com.google.common.primitives.Floats;
import com.google.common.util.concurrent.Futures;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import net.minecraft.SharedConstants;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.block.CommandBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.StructureBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.JumpingMount;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.CommandBlockMinecartEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.AnvilMenu;
import net.minecraft.inventory.menu.BeaconMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.TraderMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.BookAndQuillItem;
import net.minecraft.item.ElytraItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.WrittenBookItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.PacketUtils;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.AcceptTeleportC2SPacket;
import net.minecraft.network.packet.c2s.play.ArmSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.BoatPaddleC2SPacket;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientSettingsC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseInventoryMenuC2SPacket;
import net.minecraft.network.packet.c2s.play.CommandSuggestionsC2SPacket;
import net.minecraft.network.packet.c2s.play.CreativeMenuSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.play.InventoryMenuClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.InventoryMenuConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.MenuClickButtonC2SPacket;
import net.minecraft.network.packet.c2s.play.PlaceRecipeC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerAbilitiesC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerSpectateC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerUseBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerUseItemC2SPacket;
import net.minecraft.network.packet.c2s.play.RecipeBookUpdateC2SPacket;
import net.minecraft.network.packet.c2s.play.ResourcePackC2SPacket;
import net.minecraft.network.packet.c2s.play.SeenAdvancementsC2SPacket;
import net.minecraft.network.packet.c2s.play.SelectSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.SignUpdateC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.CommandSuggestionsS2CPacket;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuConfirmS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuSlotContentS2CPacket;
import net.minecraft.network.packet.s2c.play.KeepAliveS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.SelectSlotS2CPacket;
import net.minecraft.network.packet.s2c.play.VehicleMoveS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.MessageType;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.Int2ObjectHashMap;
import net.minecraft.util.Tickable;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.crash.CrashReportDetail;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.dimension.DimensionType;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerPlayNetworkHandler implements ServerPlayPacketHandler, Tickable {
    private static final Logger LOGGER = LogManager.getLogger();
    public final Connection connection;
    private final MinecraftServer server;
    public ServerPlayerEntity player;
    private int ticks;
    private int savedKeepAliveTime;
    private long keepAliveTime;
    private long lastKeepAliveUpdateTime;
    private int messageCooldown;
    private int dropItemCooldown;
    private final Int2ObjectHashMap<Short> transactions = new Int2ObjectHashMap<>();
    private double firstGoodX;
    private double firstGoodY;
    private double firstGoodZ;
    private double lastGoodX;
    private double lastGoodY;
    private double lastGoodZ;
    private Entity lastVehicle;
    private double vehicleFirstGoodX;
    private double vehicleFirstGoodY;
    private double vehicleFirstGoodZ;
    private double vehicleLastGoodX;
    private double vehicleLastGoodY;
    private double vehicleLastGoodZ;
    private Vec3d requestedTeleportPosition;
    private int requestedTeleportId;
    private int requestedTeleportTime;
    private boolean floating;
    private int floatingTicks;
    private boolean vehicleFloating;
    private int vehicleFloatingTicks;
    private int receivedMovePacketCount;
    private int lastReceivedMovePacketCount;

    public ServerPlayNetworkHandler(MinecraftServer minecraftServer, Connection connection, ServerPlayerEntity serverPlayerEntity) {
        this.server = minecraftServer;
        this.connection = connection;
        connection.setListener(this);
        this.player = serverPlayerEntity;
        serverPlayerEntity.networkHandler = this;
    }

    @Override
    public void tick() {
        this.resetPosition();
        this.player.tickPlayer();
        this.player.updatePositionAndAngles(this.firstGoodX, this.firstGoodY, this.firstGoodZ, this.player.yaw, this.player.pitch);
        this.ticks++;
        this.lastReceivedMovePacketCount = this.receivedMovePacketCount;
        if (this.floating) {
            if (++this.floatingTicks > 80) {
                LOGGER.warn("{} was kicked for floating too long!", this.player.getName());
                this.sendDisconnect(new TranslatableText("multiplayer.disconnect.flying"));
                return;
            }
        } else {
            this.floating = false;
            this.floatingTicks = 0;
        }

        this.lastVehicle = this.player.getVehicle();
        if (this.lastVehicle != this.player && this.lastVehicle.getControllingPassenger() == this.player) {
            this.vehicleFirstGoodX = this.lastVehicle.x;
            this.vehicleFirstGoodY = this.lastVehicle.y;
            this.vehicleFirstGoodZ = this.lastVehicle.z;
            this.vehicleLastGoodX = this.lastVehicle.x;
            this.vehicleLastGoodY = this.lastVehicle.y;
            this.vehicleLastGoodZ = this.lastVehicle.z;
            if (this.vehicleFloating && this.player.getVehicle().getControllingPassenger() == this.player) {
                if (++this.vehicleFloatingTicks > 80) {
                    LOGGER.warn("{} was kicked for floating a vehicle too long!", this.player.getName());
                    this.sendDisconnect(new TranslatableText("multiplayer.disconnect.flying"));
                    return;
                }
            } else {
                this.vehicleFloating = false;
                this.vehicleFloatingTicks = 0;
            }
        } else {
            this.lastVehicle = null;
            this.vehicleFloating = false;
            this.vehicleFloatingTicks = 0;
        }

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
            this.sendDisconnect(new TranslatableText("multiplayer.disconnect.idling"));
        }
    }

    private void resetPosition() {
        this.firstGoodX = this.player.x;
        this.firstGoodY = this.player.y;
        this.firstGoodZ = this.player.z;
        this.lastGoodX = this.player.x;
        this.lastGoodY = this.player.y;
        this.lastGoodZ = this.player.z;
    }

    public Connection getConnection() {
        return this.connection;
    }

    public void sendDisconnect(final Text text) {
        this.connection.send(new DisconnectS2CPacket(text), new GenericFutureListener<Future<? super Void>>() {
            @Override
            public void operationComplete(Future<? super Void> future) throws Exception {
                ServerPlayNetworkHandler.this.connection.disconnect(text);
            }
        });
        this.connection.disableAutoRead();
        Futures.getUnchecked(this.server.executeTask(new Runnable() {
            @Override
            public void run() {
                ServerPlayNetworkHandler.this.connection.handleDisconnection();
            }
        }));
    }

    @Override
    public void handlePlayerInput(PlayerInputC2SPacket playerInputC2SPacket) {
        PacketUtils.ensureOnSameThread(playerInputC2SPacket, this, this.player.getServerWorld());
        this.player
            .setPlayerInput(
                playerInputC2SPacket.getSidewaysSpeed(),
                playerInputC2SPacket.getForwardSpeed(),
                playerInputC2SPacket.getJumping(),
                playerInputC2SPacket.getSneaking()
            );
    }

    private static boolean isInvalidMove(PlayerMoveC2SPacket playerMoveC2SPacket) {
        return Doubles.isFinite(playerMoveC2SPacket.getX(0.0))
                && Doubles.isFinite(playerMoveC2SPacket.getMinY(0.0))
                && Doubles.isFinite(playerMoveC2SPacket.getZ(0.0))
                && Floats.isFinite(playerMoveC2SPacket.getPitch(0.0F))
                && Floats.isFinite(playerMoveC2SPacket.getYaw(0.0F))
            ? Math.abs(playerMoveC2SPacket.getX(0.0)) > 3.0E7
                || Math.abs(playerMoveC2SPacket.getMinY(0.0)) > 3.0E7
                || Math.abs(playerMoveC2SPacket.getZ(0.0)) > 3.0E7
            : true;
    }

    private static boolean isInvalidMove(VehicleMoveC2SPacket vehicleMoveC2SPacket) {
        return !Doubles.isFinite(vehicleMoveC2SPacket.getX())
            || !Doubles.isFinite(vehicleMoveC2SPacket.getY())
            || !Doubles.isFinite(vehicleMoveC2SPacket.getZ())
            || !Floats.isFinite(vehicleMoveC2SPacket.getPitch())
            || !Floats.isFinite(vehicleMoveC2SPacket.getYaw());
    }

    @Override
    public void handleVehicleMove(VehicleMoveC2SPacket vehicleMoveC2SPacket) {
        PacketUtils.ensureOnSameThread(vehicleMoveC2SPacket, this, this.player.getServerWorld());
        if (isInvalidMove(vehicleMoveC2SPacket)) {
            this.sendDisconnect(new TranslatableText("multiplayer.disconnect.invalid_vehicle_movement"));
        } else {
            Entity entity = this.player.getVehicle();
            if (entity != this.player && entity.getControllingPassenger() == this.player && entity == this.lastVehicle) {
                ServerWorld serverWorld = this.player.getServerWorld();
                double d = entity.x;
                double e = entity.y;
                double f = entity.z;
                double g = vehicleMoveC2SPacket.getX();
                double h = vehicleMoveC2SPacket.getY();
                double i = vehicleMoveC2SPacket.getZ();
                float j = vehicleMoveC2SPacket.getYaw();
                float k = vehicleMoveC2SPacket.getPitch();
                double l = g - this.vehicleFirstGoodX;
                double m = h - this.vehicleFirstGoodY;
                double n = i - this.vehicleFirstGoodZ;
                double o = entity.velocityX * entity.velocityX + entity.velocityY * entity.velocityY + entity.velocityZ * entity.velocityZ;
                double p = l * l + m * m + n * n;
                if (p - o > 100.0 && (!this.server.isSingleplayer() || !this.server.getUsername().equals(entity.getName()))) {
                    LOGGER.warn("{} (vehicle of {}) moved too quickly! {},{},{}", entity.getName(), this.player.getName(), l, m, n);
                    this.connection.send(new VehicleMoveS2CPacket(entity));
                    return;
                }

                boolean bl = serverWorld.getCollisions(entity, entity.getShape().contract(0.0625)).isEmpty();
                l = g - this.vehicleLastGoodX;
                m = h - this.vehicleLastGoodY - 1.0E-6;
                n = i - this.vehicleLastGoodZ;
                entity.move(MoverType.PLAYER, l, m, n);
                double q = m;
                l = g - entity.x;
                m = h - entity.y;
                if (m > -0.5 || m < 0.5) {
                    m = 0.0;
                }

                n = i - entity.z;
                p = l * l + m * m + n * n;
                boolean bl2 = false;
                if (p > 0.0625) {
                    bl2 = true;
                    LOGGER.warn("{} moved wrongly!", entity.getName());
                }

                entity.updatePositionAndAngles(g, h, i, j, k);
                boolean bl3 = serverWorld.getCollisions(entity, entity.getShape().contract(0.0625)).isEmpty();
                if (bl && (bl2 || !bl3)) {
                    entity.updatePositionAndAngles(d, e, f, j, k);
                    this.connection.send(new VehicleMoveS2CPacket(entity));
                    return;
                }

                this.server.getPlayerManager().move(this.player);
                this.player.tickNonRidingMovementRelatedStats(this.player.x - d, this.player.y - e, this.player.z - f);
                this.vehicleFloating = q >= -0.03125
                    && !this.server.isFlightEnabled()
                    && !serverWorld.containsNonAir(entity.getShape().expand(0.0625).expanded(0.0, -0.55, 0.0));
                this.vehicleLastGoodX = entity.x;
                this.vehicleLastGoodY = entity.y;
                this.vehicleLastGoodZ = entity.z;
            }
        }
    }

    @Override
    public void handleAcceptTeleport(AcceptTeleportC2SPacket acceptTeleportC2SPacket) {
        PacketUtils.ensureOnSameThread(acceptTeleportC2SPacket, this, this.player.getServerWorld());
        if (acceptTeleportC2SPacket.getId() == this.requestedTeleportId) {
            this.player
                .updatePositionAndAngles(
                    this.requestedTeleportPosition.x, this.requestedTeleportPosition.y, this.requestedTeleportPosition.z, this.player.yaw, this.player.pitch
                );
            if (this.player.isInTeleportationState()) {
                this.lastGoodX = this.requestedTeleportPosition.x;
                this.lastGoodY = this.requestedTeleportPosition.y;
                this.lastGoodZ = this.requestedTeleportPosition.z;
                this.player.onTeleportationDone();
            }

            this.requestedTeleportPosition = null;
        }
    }

    @Override
    public void handleRecipeBookUpdate(RecipeBookUpdateC2SPacket recipeBookUpdateC2SPacket) {
        PacketUtils.ensureOnSameThread(recipeBookUpdateC2SPacket, this, this.player.getServerWorld());
        if (recipeBookUpdateC2SPacket.getPurpose() == RecipeBookUpdateC2SPacket.Purpose.SHOWN) {
            this.player.getRecipeBook().removeHighlight(recipeBookUpdateC2SPacket.getRecipe());
        } else if (recipeBookUpdateC2SPacket.getPurpose() == RecipeBookUpdateC2SPacket.Purpose.SETTINGS) {
            this.player.getRecipeBook().setGuiOpen(recipeBookUpdateC2SPacket.isGuiOpen());
            this.player.getRecipeBook().setFilteringCraftable(recipeBookUpdateC2SPacket.isFilteringCraftable());
        }
    }

    @Override
    public void handleSeenAdvancements(SeenAdvancementsC2SPacket seenAdvancementsC2SPacket) {
        PacketUtils.ensureOnSameThread(seenAdvancementsC2SPacket, this, this.player.getServerWorld());
        if (seenAdvancementsC2SPacket.getAction() == SeenAdvancementsC2SPacket.Action.OPENED_TAB) {
            Identifier identifier = seenAdvancementsC2SPacket.getTab();
            Advancement advancement = this.server.getAdvancements().get(identifier);
            if (advancement != null) {
                this.player.getAdvancements().setSelectedTab(advancement);
            }
        }
    }

    @Override
    public void handlePlayerMove(PlayerMoveC2SPacket playerMoveC2SPacket) {
        PacketUtils.ensureOnSameThread(playerMoveC2SPacket, this, this.player.getServerWorld());
        if (isInvalidMove(playerMoveC2SPacket)) {
            this.sendDisconnect(new TranslatableText("multiplayer.disconnect.invalid_player_movement"));
        } else {
            ServerWorld serverWorld = this.server.getWorld(this.player.dimension);
            if (!this.player.leavingTheEnd) {
                if (this.ticks == 0) {
                    this.resetPosition();
                }

                if (this.requestedTeleportPosition != null) {
                    if (this.ticks - this.requestedTeleportTime > 20) {
                        this.requestedTeleportTime = this.ticks;
                        this.teleport(
                            this.requestedTeleportPosition.x,
                            this.requestedTeleportPosition.y,
                            this.requestedTeleportPosition.z,
                            this.player.yaw,
                            this.player.pitch
                        );
                    }
                } else {
                    this.requestedTeleportTime = this.ticks;
                    if (this.player.isRiding()) {
                        this.player
                            .updatePositionAndAngles(
                                this.player.x,
                                this.player.y,
                                this.player.z,
                                playerMoveC2SPacket.getYaw(this.player.yaw),
                                playerMoveC2SPacket.getPitch(this.player.pitch)
                            );
                        this.server.getPlayerManager().move(this.player);
                    } else {
                        double d = this.player.x;
                        double e = this.player.y;
                        double f = this.player.z;
                        double g = this.player.y;
                        double h = playerMoveC2SPacket.getX(this.player.x);
                        double i = playerMoveC2SPacket.getMinY(this.player.y);
                        double j = playerMoveC2SPacket.getZ(this.player.z);
                        float k = playerMoveC2SPacket.getYaw(this.player.yaw);
                        float l = playerMoveC2SPacket.getPitch(this.player.pitch);
                        double m = h - this.firstGoodX;
                        double n = i - this.firstGoodY;
                        double o = j - this.firstGoodZ;
                        double p = this.player.velocityX * this.player.velocityX
                            + this.player.velocityY * this.player.velocityY
                            + this.player.velocityZ * this.player.velocityZ;
                        double q = m * m + n * n + o * o;
                        if (this.player.isSleeping()) {
                            if (q > 1.0) {
                                this.teleport(
                                    this.player.x,
                                    this.player.y,
                                    this.player.z,
                                    playerMoveC2SPacket.getYaw(this.player.yaw),
                                    playerMoveC2SPacket.getPitch(this.player.pitch)
                                );
                            }
                        } else {
                            this.receivedMovePacketCount++;
                            int r = this.receivedMovePacketCount - this.lastReceivedMovePacketCount;
                            if (r > 5) {
                                LOGGER.debug("{} is sending move packets too frequently ({} packets since last tick)", this.player.getName(), r);
                                r = 1;
                            }

                            if (!this.player.isInTeleportationState()
                                && (!this.player.getServerWorld().getGameRules().getBoolean("disableElytraMovementCheck") || !this.player.isFallFlying())) {
                                float s = this.player.isFallFlying() ? 300.0F : 100.0F;
                                if (q - p > s * r && (!this.server.isSingleplayer() || !this.server.getUsername().equals(this.player.getName()))) {
                                    LOGGER.warn("{} moved too quickly! {},{},{}", this.player.getName(), m, n, o);
                                    this.teleport(this.player.x, this.player.y, this.player.z, this.player.yaw, this.player.pitch);
                                    return;
                                }
                            }

                            boolean bl = serverWorld.getCollisions(this.player, this.player.getShape().contract(0.0625)).isEmpty();
                            m = h - this.lastGoodX;
                            n = i - this.lastGoodY;
                            o = j - this.lastGoodZ;
                            if (this.player.onGround && !playerMoveC2SPacket.getOnGround() && n > 0.0) {
                                this.player.jump();
                            }

                            this.player.move(MoverType.PLAYER, m, n, o);
                            this.player.onGround = playerMoveC2SPacket.getOnGround();
                            double t = n;
                            m = h - this.player.x;
                            n = i - this.player.y;
                            if (n > -0.5 || n < 0.5) {
                                n = 0.0;
                            }

                            o = j - this.player.z;
                            q = m * m + n * n + o * o;
                            boolean bl2 = false;
                            if (!this.player.isInTeleportationState()
                                && q > 0.0625
                                && !this.player.isSleeping()
                                && !this.player.interactionManager.isCreative()
                                && this.player.interactionManager.getGameMode() != GameMode.SPECTATOR) {
                                bl2 = true;
                                LOGGER.warn("{} moved wrongly!", this.player.getName());
                            }

                            this.player.updatePositionAndAngles(h, i, j, k, l);
                            this.player.tickNonRidingMovementRelatedStats(this.player.x - d, this.player.y - e, this.player.z - f);
                            if (!this.player.noClip && !this.player.isSleeping()) {
                                boolean bl3 = serverWorld.getCollisions(this.player, this.player.getShape().contract(0.0625)).isEmpty();
                                if (bl && (bl2 || !bl3)) {
                                    this.teleport(d, e, f, k, l);
                                    return;
                                }
                            }

                            this.floating = t >= -0.03125;
                            this.floating = this.floating & (!this.server.isFlightEnabled() && !this.player.abilities.canFly);
                            this.floating = this.floating
                                & (
                                    !this.player.hasStatusEffect(StatusEffects.LEVITATION)
                                        && !this.player.isFallFlying()
                                        && !serverWorld.containsNonAir(this.player.getShape().expand(0.0625).expanded(0.0, -0.55, 0.0))
                                );
                            this.player.onGround = playerMoveC2SPacket.getOnGround();
                            this.server.getPlayerManager().move(this.player);
                            this.player.handleFall(this.player.y - g, playerMoveC2SPacket.getOnGround());
                            this.lastGoodX = this.player.x;
                            this.lastGoodY = this.player.y;
                            this.lastGoodZ = this.player.z;
                        }
                    }
                }
            }
        }
    }

    public void teleport(double d, double e, double f, float g, float h) {
        this.teleport(d, e, f, g, h, Collections.emptySet());
    }

    public void teleport(double d, double e, double f, float g, float h, Set<PlayerMoveS2CPacket.Argument> set) {
        double i = set.contains(PlayerMoveS2CPacket.Argument.X) ? this.player.x : 0.0;
        double j = set.contains(PlayerMoveS2CPacket.Argument.Y) ? this.player.y : 0.0;
        double k = set.contains(PlayerMoveS2CPacket.Argument.Z) ? this.player.z : 0.0;
        this.requestedTeleportPosition = new Vec3d(d + i, e + j, f + k);
        float l = g;
        float m = h;
        if (set.contains(PlayerMoveS2CPacket.Argument.YAW)) {
            l += this.player.yaw;
        }

        if (set.contains(PlayerMoveS2CPacket.Argument.PITCH)) {
            m += this.player.pitch;
        }

        if (++this.requestedTeleportId == Integer.MAX_VALUE) {
            this.requestedTeleportId = 0;
        }

        this.requestedTeleportTime = this.ticks;
        this.player.updatePositionAndAngles(this.requestedTeleportPosition.x, this.requestedTeleportPosition.y, this.requestedTeleportPosition.z, l, m);
        this.player.networkHandler.sendPacket(new PlayerMoveS2CPacket(d, e, f, g, h, set, this.requestedTeleportId));
    }

    @Override
    public void handlePlayerHandAction(PlayerHandActionC2SPacket playerHandActionC2SPacket) {
        PacketUtils.ensureOnSameThread(playerHandActionC2SPacket, this, this.player.getServerWorld());
        ServerWorld serverWorld = this.server.getWorld(this.player.dimension);
        BlockPos blockPos = playerHandActionC2SPacket.getPos();
        this.player.updateLastActionTime();
        switch (playerHandActionC2SPacket.getAction()) {
            case SWAP_HELD_ITEMS:
                if (!this.player.isSpectator()) {
                    ItemStack itemStack = this.player.getItemInHand(InteractionHand.OFF_HAND);
                    this.player.setItemInHand(InteractionHand.OFF_HAND, this.player.getItemInHand(InteractionHand.MAIN_HAND));
                    this.player.setItemInHand(InteractionHand.MAIN_HAND, itemStack);
                }

                return;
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
                double d = this.player.x - (blockPos.getX() + 0.5);
                double e = this.player.y - (blockPos.getY() + 0.5) + 1.5;
                double f = this.player.z - (blockPos.getZ() + 0.5);
                double g = d * d + e * e + f * f;
                if (g > 36.0) {
                    return;
                } else if (blockPos.getY() >= this.server.getWorldHeight()) {
                    return;
                } else {
                    if (playerHandActionC2SPacket.getAction() == PlayerHandActionC2SPacket.Action.START_DESTROY_BLOCK) {
                        if (!this.server.isSpawnProtected(serverWorld, blockPos, this.player) && serverWorld.getWorldBorder().contains(blockPos)) {
                            this.player.interactionManager.startMiningBlock(blockPos, playerHandActionC2SPacket.getFace());
                        } else {
                            this.player.networkHandler.sendPacket(new BlockUpdateS2CPacket(serverWorld, blockPos));
                        }
                    } else {
                        if (playerHandActionC2SPacket.getAction() == PlayerHandActionC2SPacket.Action.STOP_DESTROY_BLOCK) {
                            this.player.interactionManager.finishMiningBlock(blockPos);
                        } else if (playerHandActionC2SPacket.getAction() == PlayerHandActionC2SPacket.Action.ABORT_DESTROY_BLOCK) {
                            this.player.interactionManager.stopMiningBlock();
                        }

                        if (serverWorld.getBlockState(blockPos).getMaterial() != Material.AIR) {
                            this.player.networkHandler.sendPacket(new BlockUpdateS2CPacket(serverWorld, blockPos));
                        }
                    }

                    return;
                }
            default:
                throw new IllegalArgumentException("Invalid player action");
        }
    }

    @Override
    public void handlePlayerUseBlock(PlayerUseBlockC2SPacket playerUseBlockC2SPacket) {
        PacketUtils.ensureOnSameThread(playerUseBlockC2SPacket, this, this.player.getServerWorld());
        ServerWorld serverWorld = this.server.getWorld(this.player.dimension);
        InteractionHand interactionHand = playerUseBlockC2SPacket.getHand();
        ItemStack itemStack = this.player.getItemInHand(interactionHand);
        BlockPos blockPos = playerUseBlockC2SPacket.getPos();
        Direction direction = playerUseBlockC2SPacket.getFace();
        this.player.updateLastActionTime();
        if (blockPos.getY() < this.server.getWorldHeight() - 1 || direction != Direction.UP && blockPos.getY() < this.server.getWorldHeight()) {
            if (this.requestedTeleportPosition == null
                && this.player.squaredDistanceTo(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5) < 64.0
                && !this.server.isSpawnProtected(serverWorld, blockPos, this.player)
                && serverWorld.getWorldBorder().contains(blockPos)) {
                this.player
                    .interactionManager
                    .useBlock(
                        this.player,
                        serverWorld,
                        itemStack,
                        interactionHand,
                        blockPos,
                        direction,
                        playerUseBlockC2SPacket.getFaceX(),
                        playerUseBlockC2SPacket.getFaceY(),
                        playerUseBlockC2SPacket.getFaceZ()
                    );
            }
        } else {
            TranslatableText translatableText = new TranslatableText("build.tooHigh", this.server.getWorldHeight());
            translatableText.getStyle().setColor(Formatting.RED);
            this.player.networkHandler.sendPacket(new ChatMessageS2CPacket(translatableText, MessageType.GAME_INFO));
        }

        this.player.networkHandler.sendPacket(new BlockUpdateS2CPacket(serverWorld, blockPos));
        this.player.networkHandler.sendPacket(new BlockUpdateS2CPacket(serverWorld, blockPos.offset(direction)));
    }

    @Override
    public void handlePlayerUseItem(PlayerUseItemC2SPacket playerUseItemC2SPacket) {
        PacketUtils.ensureOnSameThread(playerUseItemC2SPacket, this, this.player.getServerWorld());
        ServerWorld serverWorld = this.server.getWorld(this.player.dimension);
        InteractionHand interactionHand = playerUseItemC2SPacket.getHand();
        ItemStack itemStack = this.player.getItemInHand(interactionHand);
        this.player.updateLastActionTime();
        if (!itemStack.isEmpty()) {
            this.player.interactionManager.useItem(this.player, serverWorld, itemStack, interactionHand);
        }
    }

    @Override
    public void handlePlayerSpectate(PlayerSpectateC2SPacket playerSpectateC2SPacket) {
        PacketUtils.ensureOnSameThread(playerSpectateC2SPacket, this, this.player.getServerWorld());
        if (this.player.isSpectator()) {
            Entity entity = null;

            for (ServerWorld serverWorld : this.server.worlds) {
                if (serverWorld != null) {
                    entity = playerSpectateC2SPacket.getSpectateTarget(serverWorld);
                    if (entity != null) {
                        break;
                    }
                }
            }

            if (entity != null) {
                this.player.setCamera(this.player);
                this.player.stopRiding();
                if (entity.world == this.player.world) {
                    this.player.teleport(entity.x, entity.y, entity.z);
                } else {
                    ServerWorld serverWorld2 = this.player.getServerWorld();
                    ServerWorld serverWorld3 = (ServerWorld)entity.world;
                    this.player.dimension = entity.dimension;
                    this.sendPacket(
                        new PlayerRespawnS2CPacket(
                            this.player.dimension,
                            serverWorld2.getDifficulty(),
                            serverWorld2.getData().getGeneratorType(),
                            this.player.interactionManager.getGameMode()
                        )
                    );
                    this.server.getPlayerManager().updatePermissions(this.player);
                    serverWorld2.removeEntityNow(this.player);
                    this.player.removed = false;
                    this.player.setPositionAndAngles(entity.x, entity.y, entity.z, entity.yaw, entity.pitch);
                    if (this.player.isAlive()) {
                        serverWorld2.tickEntity(this.player, false);
                        serverWorld3.addEntity(this.player);
                        serverWorld3.tickEntity(this.player, false);
                    }

                    this.player.setWorld(serverWorld3);
                    this.server.getPlayerManager().onChangedDimension(this.player, serverWorld2);
                    this.player.teleport(entity.x, entity.y, entity.z);
                    this.player.interactionManager.setWorld(serverWorld3);
                    this.server.getPlayerManager().sendWorldInfo(this.player, serverWorld3);
                    this.server.getPlayerManager().sendPlayerInfo(this.player);
                }
            }
        }
    }

    @Override
    public void handleResourcePackResponse(ResourcePackC2SPacket resourcePackC2SPacket) {
    }

    @Override
    public void handleBoatPaddle(BoatPaddleC2SPacket boatPaddleC2SPacket) {
        PacketUtils.ensureOnSameThread(boatPaddleC2SPacket, this, this.player.getServerWorld());
        Entity entity = this.player.getMount();
        if (entity instanceof BoatEntity) {
            ((BoatEntity)entity).setPaddleMovings(boatPaddleC2SPacket.getLeft(), boatPaddleC2SPacket.getRight());
        }
    }

    @Override
    public void onDisconnect(Text text) {
        LOGGER.info("{} lost connection: {}", this.player.getName(), text.getContent());
        this.server.forcePlayerSampleUpdate();
        TranslatableText translatableText = new TranslatableText("multiplayer.player.left", this.player.getDisplayName());
        translatableText.getStyle().setColor(Formatting.YELLOW);
        this.server.getPlayerManager().sendSystemMessage(translatableText);
        this.player.onDisconnect();
        this.server.getPlayerManager().remove(this.player);
        if (this.server.isSingleplayer() && this.player.getName().equals(this.server.getUsername())) {
            LOGGER.info("Stopping singleplayer server as player logged out");
            this.server.stop();
        }
    }

    public void sendPacket(final Packet<?> packet) {
        if (packet instanceof ChatMessageS2CPacket) {
            ChatMessageS2CPacket chatMessageS2CPacket = (ChatMessageS2CPacket)packet;
            PlayerEntity.ChatVisibility chatVisibility = this.player.getChatVisibility();
            if (chatVisibility == PlayerEntity.ChatVisibility.HIDDEN && chatMessageS2CPacket.getType() != MessageType.GAME_INFO) {
                return;
            }

            if (chatVisibility == PlayerEntity.ChatVisibility.SYSTEM && !chatMessageS2CPacket.isSystemMessage()) {
                return;
            }
        }

        try {
            this.connection.send(packet);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Sending packet");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Packet being sent");
            crashReportCategory.add("Packet class", new CrashReportDetail<String>() {
                public String call() throws Exception {
                    return packet.getClass().getCanonicalName();
                }
            });
            throw new CrashException(crashReport);
        }
    }

    @Override
    public void handleSelectSlot(SelectSlotC2SPacket selectSlotC2SPacket) {
        PacketUtils.ensureOnSameThread(selectSlotC2SPacket, this, this.player.getServerWorld());
        if (selectSlotC2SPacket.getSlot() >= 0 && selectSlotC2SPacket.getSlot() < PlayerInventory.getHotbarSize()) {
            this.player.inventory.selectedSlot = selectSlotC2SPacket.getSlot();
            this.player.updateLastActionTime();
        } else {
            LOGGER.warn("{} tried to set an invalid carried item", this.player.getName());
        }
    }

    @Override
    public void handleChatMessage(ChatMessageC2SPacket chatMessageC2SPacket) {
        PacketUtils.ensureOnSameThread(chatMessageC2SPacket, this, this.player.getServerWorld());
        if (this.player.getChatVisibility() == PlayerEntity.ChatVisibility.HIDDEN) {
            TranslatableText translatableText = new TranslatableText("chat.cannotSend");
            translatableText.getStyle().setColor(Formatting.RED);
            this.sendPacket(new ChatMessageS2CPacket(translatableText));
        } else {
            this.player.updateLastActionTime();
            String string = chatMessageC2SPacket.getMessage();
            string = StringUtils.normalizeSpace(string);

            for (int i = 0; i < string.length(); i++) {
                if (!SharedConstants.isValidChatChar(string.charAt(i))) {
                    this.sendDisconnect(new TranslatableText("multiplayer.disconnect.illegal_characters"));
                    return;
                }
            }

            if (string.startsWith("/")) {
                this.runCommand(string);
            } else {
                Text text = new TranslatableText("chat.type.text", this.player.getDisplayName(), string);
                this.server.getPlayerManager().sendMessage(text, false);
            }

            this.messageCooldown += 20;
            if (this.messageCooldown > 200 && !this.server.getPlayerManager().isOp(this.player.getGameProfile())) {
                this.sendDisconnect(new TranslatableText("disconnect.spam"));
            }
        }
    }

    private void runCommand(String string) {
        this.server.getCommandHandler().run(this.player, string);
    }

    @Override
    public void handleArmSwing(ArmSwingC2SPacket armSwingC2SPacket) {
        PacketUtils.ensureOnSameThread(armSwingC2SPacket, this, this.player.getServerWorld());
        this.player.updateLastActionTime();
        this.player.swingArm(armSwingC2SPacket.getHand());
    }

    @Override
    public void handlePlayerMovementAction(PlayerMovementActionC2SPacket playerMovementActionC2SPacket) {
        PacketUtils.ensureOnSameThread(playerMovementActionC2SPacket, this, this.player.getServerWorld());
        this.player.updateLastActionTime();
        switch (playerMovementActionC2SPacket.getAction()) {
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
                if (this.player.isSleeping()) {
                    this.player.wakeUp(false, true, true);
                    this.requestedTeleportPosition = new Vec3d(this.player.x, this.player.y, this.player.z);
                }
                break;
            case START_RIDING_JUMP:
                if (this.player.getMount() instanceof JumpingMount) {
                    JumpingMount jumpingMount = (JumpingMount)this.player.getMount();
                    int i = playerMovementActionC2SPacket.getData();
                    if (jumpingMount.canJump() && i > 0) {
                        jumpingMount.startJumping(i);
                    }
                }
                break;
            case STOP_RIDING_JUMP:
                if (this.player.getMount() instanceof JumpingMount) {
                    JumpingMount jumpingMount2 = (JumpingMount)this.player.getMount();
                    jumpingMount2.stopJumping();
                }
                break;
            case OPEN_HORSE_INVENTORY:
                if (this.player.getMount() instanceof HorseBaseEntity) {
                    ((HorseBaseEntity)this.player.getMount()).openInventory(this.player);
                }
                break;
            case START_FALL_FLYING:
                if (!this.player.onGround && this.player.velocityY < 0.0 && !this.player.isFallFlying() && !this.player.isInWater()) {
                    ItemStack itemStack = this.player.getEquipment(EquipmentSlot.CHEST);
                    if (itemStack.getItem() == Items.ELYTRA && ElytraItem.canFly(itemStack)) {
                        this.player.setFlying();
                    }
                } else {
                    this.player.clearFlying();
                }
                break;
            default:
                throw new IllegalArgumentException("Invalid client command!");
        }
    }

    @Override
    public void handleInteractEntity(PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket) {
        PacketUtils.ensureOnSameThread(playerInteractEntityC2SPacket, this, this.player.getServerWorld());
        ServerWorld serverWorld = this.server.getWorld(this.player.dimension);
        Entity entity = playerInteractEntityC2SPacket.getInteractTarget(serverWorld);
        this.player.updateLastActionTime();
        if (entity != null) {
            boolean bl = this.player.canSee(entity);
            double d = 36.0;
            if (!bl) {
                d = 9.0;
            }

            if (this.player.squaredDistanceTo(entity) < d) {
                if (playerInteractEntityC2SPacket.getAction() == PlayerInteractEntityC2SPacket.Action.INTERACT) {
                    InteractionHand interactionHand = playerInteractEntityC2SPacket.getHand();
                    this.player.interact((Entity)entity, interactionHand);
                } else if (playerInteractEntityC2SPacket.getAction() == PlayerInteractEntityC2SPacket.Action.INTERACT_AT) {
                    InteractionHand interactionHand2 = playerInteractEntityC2SPacket.getHand();
                    entity.interactAt(this.player, playerInteractEntityC2SPacket.getOffset(), interactionHand2);
                } else if (playerInteractEntityC2SPacket.getAction() == PlayerInteractEntityC2SPacket.Action.ATTACK) {
                    if (entity instanceof ItemEntity || entity instanceof ExperienceOrbEntity || entity instanceof AbstractArrowEntity || entity == this.player
                        )
                     {
                        this.sendDisconnect(new TranslatableText("multiplayer.disconnect.invalid_entity_attacked"));
                        this.server.warn("Player " + this.player.getName() + " tried to attack an invalid entity");
                        return;
                    }

                    this.player.attack(entity);
                }
            }
        }
    }

    @Override
    public void handleClientStatus(ClientStatusC2SPacket clientStatusC2SPacket) {
        PacketUtils.ensureOnSameThread(clientStatusC2SPacket, this, this.player.getServerWorld());
        this.player.updateLastActionTime();
        ClientStatusC2SPacket.Status status = clientStatusC2SPacket.getStatus();
        switch (status) {
            case PERFORM_RESPAWN:
                if (this.player.leavingTheEnd) {
                    this.player.leavingTheEnd = false;
                    this.player = this.server.getPlayerManager().respawn(this.player, 0, true);
                    CriterionTriggers.CHANGED_DIMENSION.run(this.player, DimensionType.THE_END, DimensionType.OVERWORLD);
                } else {
                    if (this.player.getHealth() > 0.0F) {
                        return;
                    }

                    this.player = this.server.getPlayerManager().respawn(this.player, 0, false);
                    if (this.server.isHardcore()) {
                        this.player.setGameMode(GameMode.SPECTATOR);
                        this.player.getServerWorld().getGameRules().set("spectatorsGenerateChunks", "false");
                    }
                }
                break;
            case REQUEST_STATS:
                this.player.getStats().sendStats(this.player);
        }
    }

    @Override
    public void handleCloseInventoryMenu(CloseInventoryMenuC2SPacket closeInventoryMenuC2SPacket) {
        PacketUtils.ensureOnSameThread(closeInventoryMenuC2SPacket, this, this.player.getServerWorld());
        this.player.doCloseMenu();
    }

    @Override
    public void handleInventoryMenuClickSlot(InventoryMenuClickSlotC2SPacket inventoryMenuClickSlotC2SPacket) {
        PacketUtils.ensureOnSameThread(inventoryMenuClickSlotC2SPacket, this, this.player.getServerWorld());
        this.player.updateLastActionTime();
        if (this.player.menu.networkId == inventoryMenuClickSlotC2SPacket.getMenuId() && this.player.menu.isSynced(this.player)) {
            if (this.player.isSpectator()) {
                DefaultedList<ItemStack> defaultedList = DefaultedList.ofNull();

                for (int i = 0; i < this.player.menu.slots.size(); i++) {
                    defaultedList.add(this.player.menu.slots.get(i).getItem());
                }

                this.player.onMenuChanged(this.player.menu, defaultedList);
            } else {
                ItemStack itemStack = this.player
                    .menu
                    .onClickSlot(
                        inventoryMenuClickSlotC2SPacket.getSlot(),
                        inventoryMenuClickSlotC2SPacket.getClickData(),
                        inventoryMenuClickSlotC2SPacket.getAction(),
                        this.player
                    );
                if (ItemStack.matches(inventoryMenuClickSlotC2SPacket.getItem(), itemStack)) {
                    this.player
                        .networkHandler
                        .sendPacket(
                            new InventoryMenuConfirmS2CPacket(inventoryMenuClickSlotC2SPacket.getMenuId(), inventoryMenuClickSlotC2SPacket.getActionId(), true)
                        );
                    this.player.useItemCooldown = true;
                    this.player.menu.updateListeners();
                    this.player.use();
                    this.player.useItemCooldown = false;
                } else {
                    this.transactions.put(this.player.menu.networkId, inventoryMenuClickSlotC2SPacket.getActionId());
                    this.player
                        .networkHandler
                        .sendPacket(
                            new InventoryMenuConfirmS2CPacket(inventoryMenuClickSlotC2SPacket.getMenuId(), inventoryMenuClickSlotC2SPacket.getActionId(), false)
                        );
                    this.player.menu.setSynced(this.player, false);
                    DefaultedList<ItemStack> defaultedList2 = DefaultedList.ofNull();

                    for (int j = 0; j < this.player.menu.slots.size(); j++) {
                        ItemStack itemStack2 = this.player.menu.slots.get(j).getItem();
                        ItemStack itemStack3 = itemStack2.isEmpty() ? ItemStack.EMPTY : itemStack2;
                        defaultedList2.add(itemStack3);
                    }

                    this.player.onMenuChanged(this.player.menu, defaultedList2);
                }
            }
        }
    }

    @Override
    public void handlePlaceRecipe(PlaceRecipeC2SPacket placeRecipeC2SPacket) {
        PacketUtils.ensureOnSameThread(placeRecipeC2SPacket, this, this.player.getServerWorld());
        this.player.updateLastActionTime();
        if (this.player.menu.networkId == placeRecipeC2SPacket.getMenuId() && this.player.menu.isSynced(this.player)) {
            this.player.networkHandler.sendPacket(new InventoryMenuConfirmS2CPacket(placeRecipeC2SPacket.getMenuId(), placeRecipeC2SPacket.m_22862438(), true));
            if (!placeRecipeC2SPacket.m_12034906().isEmpty()) {
                for (PlaceRecipeC2SPacket.C_29068163 c_29068163 : placeRecipeC2SPacket.m_12034906()) {
                    ItemStack itemStack = this.player.menu.getSlot(c_29068163.f_34911092).getItem();
                    if (this.m_91087859(c_29068163.f_55916840, itemStack)) {
                        int i = c_29068163.f_55916840.getSize();
                        if (c_29068163.f_00841849 == -1) {
                            this.player.dropItem(c_29068163.f_55916840, true);
                        } else {
                            ItemStack itemStack2 = this.player.inventory.getItem(c_29068163.f_00841849);
                            if (itemStack2.isEmpty()) {
                                this.player.inventory.setItem(c_29068163.f_00841849, c_29068163.f_55916840);
                            } else {
                                itemStack2.increase(i);
                            }
                        }

                        if (itemStack.getSize() == i) {
                            this.player.menu.setItem(c_29068163.f_34911092, ItemStack.EMPTY);
                        } else {
                            itemStack.decrease(i);
                        }
                    }
                }
            }

            if (!placeRecipeC2SPacket.m_20015955().isEmpty()) {
                for (PlaceRecipeC2SPacket.C_29068163 c_290681632 : placeRecipeC2SPacket.m_20015955()) {
                    ItemStack itemStack3 = this.player.inventory.getItem(c_290681632.f_00841849);
                    if (this.m_91087859(c_290681632.f_55916840, itemStack3)) {
                        int j = c_290681632.f_55916840.getSize();
                        if (itemStack3.getSize() == j) {
                            this.player.inventory.removeItemQuietly(c_290681632.f_00841849);
                        } else {
                            itemStack3.decrease(j);
                        }

                        this.player.menu.m_68760478(c_290681632.f_34911092, c_290681632.f_55916840);
                    }
                }
            }

            this.player.menu.updateListeners();
        }
    }

    private boolean m_91087859(ItemStack itemStack, ItemStack itemStack2) {
        ItemStack itemStack3 = itemStack2.copy();
        if (itemStack3.getSize() < itemStack.getSize()) {
            return false;
        }

        itemStack3.setSize(itemStack.getSize());
        return ItemStack.matches(itemStack, itemStack3);
    }

    @Override
    public void handleMenuClickButton(MenuClickButtonC2SPacket menuClickButtonC2SPacket) {
        PacketUtils.ensureOnSameThread(menuClickButtonC2SPacket, this, this.player.getServerWorld());
        this.player.updateLastActionTime();
        if (this.player.menu.networkId == menuClickButtonC2SPacket.getMenuId() && this.player.menu.isSynced(this.player) && !this.player.isSpectator()) {
            this.player.menu.onButtonClick(this.player, menuClickButtonC2SPacket.getButtonId());
            this.player.menu.updateListeners();
        }
    }

    @Override
    public void handleCreativeMenuSlot(CreativeMenuSlotC2SPacket creativeMenuSlotC2SPacket) {
        PacketUtils.ensureOnSameThread(creativeMenuSlotC2SPacket, this, this.player.getServerWorld());
        if (this.player.interactionManager.isCreative()) {
            boolean bl = creativeMenuSlotC2SPacket.getSlotId() < 0;
            ItemStack itemStack = creativeMenuSlotC2SPacket.getItem();
            if (!itemStack.isEmpty() && itemStack.hasNbt() && itemStack.getNbt().contains("BlockEntityTag", 10)) {
                NbtCompound nbtCompound = itemStack.getNbt().getCompound("BlockEntityTag");
                if (nbtCompound.contains("x") && nbtCompound.contains("y") && nbtCompound.contains("z")) {
                    BlockPos blockPos = new BlockPos(nbtCompound.getInt("x"), nbtCompound.getInt("y"), nbtCompound.getInt("z"));
                    BlockEntity blockEntity = this.player.world.getBlockEntity(blockPos);
                    if (blockEntity != null) {
                        NbtCompound nbtCompound2 = blockEntity.writeNbt(new NbtCompound());
                        nbtCompound2.remove("x");
                        nbtCompound2.remove("y");
                        nbtCompound2.remove("z");
                        itemStack.addToNbt("BlockEntityTag", nbtCompound2);
                    }
                }
            }

            boolean bl2 = creativeMenuSlotC2SPacket.getSlotId() >= 1 && creativeMenuSlotC2SPacket.getSlotId() <= 45;
            boolean bl3 = itemStack.isEmpty() || itemStack.getMetadata() >= 0 && itemStack.getSize() <= 64 && !itemStack.isEmpty();
            if (bl2 && bl3) {
                if (itemStack.isEmpty()) {
                    this.player.playerMenu.setItem(creativeMenuSlotC2SPacket.getSlotId(), ItemStack.EMPTY);
                } else {
                    this.player.playerMenu.setItem(creativeMenuSlotC2SPacket.getSlotId(), itemStack);
                }

                this.player.playerMenu.setSynced(this.player, true);
            } else if (bl && bl3 && this.dropItemCooldown < 200) {
                this.dropItemCooldown += 20;
                ItemEntity itemEntity = this.player.dropItem(itemStack, true);
                if (itemEntity != null) {
                    itemEntity.resetAge();
                }
            }
        }
    }

    @Override
    public void handleInventoryMenuConfirm(InventoryMenuConfirmC2SPacket inventoryMenuConfirmC2SPacket) {
        PacketUtils.ensureOnSameThread(inventoryMenuConfirmC2SPacket, this, this.player.getServerWorld());
        Short short_ = this.transactions.get(this.player.menu.networkId);
        if (short_ != null
            && inventoryMenuConfirmC2SPacket.getActionId() == short_
            && this.player.menu.networkId == inventoryMenuConfirmC2SPacket.getMenuId()
            && !this.player.menu.isSynced(this.player)
            && !this.player.isSpectator()) {
            this.player.menu.setSynced(this.player, true);
        }
    }

    @Override
    public void handleSignUpdate(SignUpdateC2SPacket signUpdateC2SPacket) {
        PacketUtils.ensureOnSameThread(signUpdateC2SPacket, this, this.player.getServerWorld());
        this.player.updateLastActionTime();
        ServerWorld serverWorld = this.server.getWorld(this.player.dimension);
        BlockPos blockPos = signUpdateC2SPacket.getPos();
        if (serverWorld.isChunkLoaded(blockPos)) {
            BlockState blockState = serverWorld.getBlockState(blockPos);
            BlockEntity blockEntity = serverWorld.getBlockEntity(blockPos);
            if (!(blockEntity instanceof SignBlockEntity)) {
                return;
            }

            SignBlockEntity signBlockEntity = (SignBlockEntity)blockEntity;
            if (!signBlockEntity.isEditable() || signBlockEntity.getPlayer() != this.player) {
                this.server.warn("Player " + this.player.getName() + " just tried to change non-editable sign");
                return;
            }

            String[] strings = signUpdateC2SPacket.getLines();

            for (int i = 0; i < strings.length; i++) {
                signBlockEntity.lines[i] = new LiteralText(Formatting.strip(strings[i]));
            }

            signBlockEntity.markDirty();
            serverWorld.notifyBlockChanged(blockPos, blockState, blockState, 3);
        }
    }

    @Override
    public void handleKeepAlive(KeepAliveC2SPacket keepAliveC2SPacket) {
        if (keepAliveC2SPacket.getTimeMillis() == this.savedKeepAliveTime) {
            int i = (int)(this.getTimeMillis() - this.keepAliveTime);
            this.player.ping = (this.player.ping * 3 + i) / 4;
        }
    }

    private long getTimeMillis() {
        return System.nanoTime() / 1000000L;
    }

    @Override
    public void handlePlayerAbilities(PlayerAbilitiesC2SPacket playerAbilitiesC2SPacket) {
        PacketUtils.ensureOnSameThread(playerAbilitiesC2SPacket, this, this.player.getServerWorld());
        this.player.abilities.flying = playerAbilitiesC2SPacket.isFlying() && this.player.abilities.canFly;
    }

    @Override
    public void handleCommandSuggestions(CommandSuggestionsC2SPacket commandSuggestionsC2SPacket) {
        PacketUtils.ensureOnSameThread(commandSuggestionsC2SPacket, this, this.player.getServerWorld());
        List<String> list = Lists.newArrayList();

        for (String string : this.server
            .getCommandSuggestions(
                this.player, commandSuggestionsC2SPacket.getCommand(), commandSuggestionsC2SPacket.getPos(), commandSuggestionsC2SPacket.requireLeadingSlash()
            )) {
            list.add(string);
        }

        this.player.networkHandler.sendPacket(new CommandSuggestionsS2CPacket(list.toArray(new String[list.size()])));
    }

    @Override
    public void handleClientSettings(ClientSettingsC2SPacket clientSettingsC2SPacket) {
        PacketUtils.ensureOnSameThread(clientSettingsC2SPacket, this, this.player.getServerWorld());
        this.player.updateSettings(clientSettingsC2SPacket);
    }

    @Override
    public void handleCustomPayload(CustomPayloadC2SPacket customPayloadC2SPacket) {
        PacketUtils.ensureOnSameThread(customPayloadC2SPacket, this, this.player.getServerWorld());
        String string = customPayloadC2SPacket.getChannel();
        if ("MC|BEdit".equals(string)) {
            PacketByteBuf packetByteBuf = customPayloadC2SPacket.getData();

            try {
                ItemStack itemStack = packetByteBuf.readItem();
                if (itemStack.isEmpty()) {
                    return;
                }

                if (!BookAndQuillItem.isValid(itemStack.getNbt())) {
                    throw new IOException("Invalid book tag!");
                }

                ItemStack itemStack2 = this.player.getItemInMainHand();
                if (itemStack2.isEmpty()) {
                    return;
                }

                if (itemStack.getItem() == Items.WRITABLE_BOOK && itemStack.getItem() == itemStack2.getItem()) {
                    itemStack2.addToNbt("pages", itemStack.getNbt().getList("pages", 8));
                }
            } catch (Exception exception) {
                LOGGER.error("Couldn't handle book info", exception);
            }
        } else if ("MC|BSign".equals(string)) {
            PacketByteBuf packetByteBuf2 = customPayloadC2SPacket.getData();

            try {
                ItemStack itemStack3 = packetByteBuf2.readItem();
                if (itemStack3.isEmpty()) {
                    return;
                }

                if (!WrittenBookItem.isValid(itemStack3.getNbt())) {
                    throw new IOException("Invalid book tag!");
                }

                ItemStack itemStack4 = this.player.getItemInMainHand();
                if (itemStack4.isEmpty()) {
                    return;
                }

                if (itemStack3.getItem() == Items.WRITABLE_BOOK && itemStack4.getItem() == Items.WRITABLE_BOOK) {
                    ItemStack itemStack5 = new ItemStack(Items.WRITTEN_BOOK);
                    itemStack5.addToNbt("author", new NbtString(this.player.getName()));
                    itemStack5.addToNbt("title", new NbtString(itemStack3.getNbt().getString("title")));
                    NbtList nbtList = itemStack3.getNbt().getList("pages", 8);

                    for (int i = 0; i < nbtList.size(); i++) {
                        String string2 = nbtList.getString(i);
                        Text text = new LiteralText(string2);
                        string2 = Text.Serializer.toJson(text);
                        nbtList.setElement(i, new NbtString(string2));
                    }

                    itemStack5.addToNbt("pages", nbtList);
                    this.player.setEquipment(EquipmentSlot.MAIN_HAND, itemStack5);
                }
            } catch (Exception exception2) {
                LOGGER.error("Couldn't sign book", exception2);
            }
        } else if ("MC|TrSel".equals(string)) {
            try {
                int j = customPayloadC2SPacket.getData().readInt();
                InventoryMenu inventoryMenu = this.player.menu;
                if (inventoryMenu instanceof TraderMenu) {
                    ((TraderMenu)inventoryMenu).setRecipeIndex(j);
                }
            } catch (Exception exception3) {
                LOGGER.error("Couldn't select trade", exception3);
            }
        } else if ("MC|AdvCmd".equals(string)) {
            if (!this.server.areCommandBlocksEnabled()) {
                this.player.sendMessage(new TranslatableText("advMode.notEnabled"));
                return;
            }

            if (!this.player.canUseMasterBlocks()) {
                this.player.sendMessage(new TranslatableText("advMode.notAllowed"));
                return;
            }

            PacketByteBuf packetByteBuf3 = customPayloadC2SPacket.getData();

            try {
                int k = packetByteBuf3.readByte();
                CommandExecutor commandExecutor = null;
                if (k == 0) {
                    BlockEntity blockEntity = this.player
                        .world
                        .getBlockEntity(new BlockPos(packetByteBuf3.readInt(), packetByteBuf3.readInt(), packetByteBuf3.readInt()));
                    if (blockEntity instanceof CommandBlockBlockEntity) {
                        commandExecutor = ((CommandBlockBlockEntity)blockEntity).getCommandExecutor();
                    }
                } else if (k == 1) {
                    Entity entity = this.player.world.getEntity(packetByteBuf3.readInt());
                    if (entity instanceof CommandBlockMinecartEntity) {
                        commandExecutor = ((CommandBlockMinecartEntity)entity).getCommandExecutor();
                    }
                }

                String string3 = packetByteBuf3.readString(packetByteBuf3.readableBytes());
                boolean bl = packetByteBuf3.readBoolean();
                if (commandExecutor != null) {
                    commandExecutor.setCommand(string3);
                    commandExecutor.setTrackOutput(bl);
                    if (!bl) {
                        commandExecutor.setLastOutput(null);
                    }

                    commandExecutor.markDirty();
                    this.player.sendMessage(new TranslatableText("advMode.setCommand.success", string3));
                }
            } catch (Exception exception4) {
                LOGGER.error("Couldn't set command block", exception4);
            }
        } else if ("MC|AutoCmd".equals(string)) {
            if (!this.server.areCommandBlocksEnabled()) {
                this.player.sendMessage(new TranslatableText("advMode.notEnabled"));
                return;
            }

            if (!this.player.canUseMasterBlocks()) {
                this.player.sendMessage(new TranslatableText("advMode.notAllowed"));
                return;
            }

            PacketByteBuf packetByteBuf4 = customPayloadC2SPacket.getData();

            try {
                CommandExecutor commandExecutor2 = null;
                CommandBlockBlockEntity commandBlockBlockEntity = null;
                BlockPos blockPos = new BlockPos(packetByteBuf4.readInt(), packetByteBuf4.readInt(), packetByteBuf4.readInt());
                BlockEntity blockEntity2 = this.player.world.getBlockEntity(blockPos);
                if (blockEntity2 instanceof CommandBlockBlockEntity) {
                    commandBlockBlockEntity = (CommandBlockBlockEntity)blockEntity2;
                    commandExecutor2 = commandBlockBlockEntity.getCommandExecutor();
                }

                String string4 = packetByteBuf4.readString(packetByteBuf4.readableBytes());
                boolean bl2 = packetByteBuf4.readBoolean();
                CommandBlockBlockEntity.Mode mode = CommandBlockBlockEntity.Mode.valueOf(packetByteBuf4.readString(16));
                boolean bl3 = packetByteBuf4.readBoolean();
                boolean bl4 = packetByteBuf4.readBoolean();
                if (commandExecutor2 != null) {
                    Direction direction = this.player.world.getBlockState(blockPos).get(CommandBlock.FACING);
                    switch (mode) {
                        case SEQUENCE:
                            BlockState blockState = Blocks.CHAIN_COMMAND_BLOCK.defaultState();
                            this.player.world.setBlockState(blockPos, blockState.set(CommandBlock.FACING, direction).set(CommandBlock.CONDITIONAL, bl3), 2);
                            break;
                        case AUTO:
                            BlockState blockState2 = Blocks.REPEATING_COMMAND_BLOCK.defaultState();
                            this.player.world.setBlockState(blockPos, blockState2.set(CommandBlock.FACING, direction).set(CommandBlock.CONDITIONAL, bl3), 2);
                            break;
                        case REDSTONE:
                            BlockState blockState3 = Blocks.COMMAND_BLOCK.defaultState();
                            this.player.world.setBlockState(blockPos, blockState3.set(CommandBlock.FACING, direction).set(CommandBlock.CONDITIONAL, bl3), 2);
                    }

                    blockEntity2.cancelRemoval();
                    this.player.world.setBlockEntity(blockPos, blockEntity2);
                    commandExecutor2.setCommand(string4);
                    commandExecutor2.setTrackOutput(bl2);
                    if (!bl2) {
                        commandExecutor2.setLastOutput(null);
                    }

                    commandBlockBlockEntity.setAuto(bl4);
                    commandExecutor2.markDirty();
                    if (!net.minecraft.text.StringUtils.isStringEmpty(string4)) {
                        this.player.sendMessage(new TranslatableText("advMode.setCommand.success", string4));
                    }
                }
            } catch (Exception exception5) {
                LOGGER.error("Couldn't set command block", exception5);
            }
        } else if ("MC|Beacon".equals(string)) {
            if (this.player.menu instanceof BeaconMenu) {
                try {
                    PacketByteBuf packetByteBuf5 = customPayloadC2SPacket.getData();
                    int l = packetByteBuf5.readInt();
                    int m = packetByteBuf5.readInt();
                    BeaconMenu beaconMenu = (BeaconMenu)this.player.menu;
                    InventorySlot inventorySlot = beaconMenu.getSlot(0);
                    if (inventorySlot.hasItem()) {
                        inventorySlot.removeItem(1);
                        Inventory inventory = beaconMenu.getBeacon();
                        inventory.setData(1, l);
                        inventory.setData(2, m);
                        inventory.markDirty();
                    }
                } catch (Exception exception6) {
                    LOGGER.error("Couldn't set beacon", exception6);
                }
            }
        } else if ("MC|ItemName".equals(string)) {
            if (this.player.menu instanceof AnvilMenu) {
                AnvilMenu anvilMenu = (AnvilMenu)this.player.menu;
                if (customPayloadC2SPacket.getData() != null && customPayloadC2SPacket.getData().readableBytes() >= 1) {
                    String string5 = SharedConstants.stripInvalidChars(customPayloadC2SPacket.getData().readString(32767));
                    if (string5.length() <= 35) {
                        anvilMenu.setItemName(string5);
                    }
                } else {
                    anvilMenu.setItemName("");
                }
            }
        } else if ("MC|Struct".equals(string)) {
            if (!this.player.canUseMasterBlocks()) {
                return;
            }

            PacketByteBuf packetByteBuf6 = customPayloadC2SPacket.getData();

            try {
                BlockPos blockPos2 = new BlockPos(packetByteBuf6.readInt(), packetByteBuf6.readInt(), packetByteBuf6.readInt());
                BlockState blockState4 = this.player.world.getBlockState(blockPos2);
                BlockEntity blockEntity3 = this.player.world.getBlockEntity(blockPos2);
                if (blockEntity3 instanceof StructureBlockEntity) {
                    StructureBlockEntity structureBlockEntity = (StructureBlockEntity)blockEntity3;
                    int n = packetByteBuf6.readByte();
                    String string6 = packetByteBuf6.readString(32);
                    structureBlockEntity.setMode(StructureBlockEntity.Mode.valueOf(string6));
                    structureBlockEntity.setStructureName(packetByteBuf6.readString(64));
                    int o = MathHelper.clamp(packetByteBuf6.readInt(), -32, 32);
                    int p = MathHelper.clamp(packetByteBuf6.readInt(), -32, 32);
                    int q = MathHelper.clamp(packetByteBuf6.readInt(), -32, 32);
                    structureBlockEntity.setStructurePos(new BlockPos(o, p, q));
                    int r = MathHelper.clamp(packetByteBuf6.readInt(), 0, 32);
                    int s = MathHelper.clamp(packetByteBuf6.readInt(), 0, 32);
                    int t = MathHelper.clamp(packetByteBuf6.readInt(), 0, 32);
                    structureBlockEntity.setSize(new BlockPos(r, s, t));
                    String string7 = packetByteBuf6.readString(32);
                    structureBlockEntity.setMirror(BlockMirror.valueOf(string7));
                    String string8 = packetByteBuf6.readString(32);
                    structureBlockEntity.setRotation(BlockRotation.valueOf(string8));
                    structureBlockEntity.setStructureMetadata(packetByteBuf6.readString(128));
                    structureBlockEntity.setIgnoreEntities(packetByteBuf6.readBoolean());
                    structureBlockEntity.setShowAir(packetByteBuf6.readBoolean());
                    structureBlockEntity.setShowBoundingBox(packetByteBuf6.readBoolean());
                    structureBlockEntity.setIntegrity(MathHelper.clamp(packetByteBuf6.readFloat(), 0.0F, 1.0F));
                    structureBlockEntity.setSeed(packetByteBuf6.readVarLong());
                    String string9 = structureBlockEntity.getName();
                    if (n == 2) {
                        if (structureBlockEntity.saveStructure()) {
                            this.player.addMessage(new TranslatableText("structure_block.save_success", string9), false);
                        } else {
                            this.player.addMessage(new TranslatableText("structure_block.save_failure", string9), false);
                        }
                    } else if (n == 3) {
                        if (!structureBlockEntity.isStructureAvailable()) {
                            this.player.addMessage(new TranslatableText("structure_block.load_not_found", string9), false);
                        } else if (structureBlockEntity.loadStructure()) {
                            this.player.addMessage(new TranslatableText("structure_block.load_success", string9), false);
                        } else {
                            this.player.addMessage(new TranslatableText("structure_block.load_prepare", string9), false);
                        }
                    } else if (n == 4) {
                        if (structureBlockEntity.findSize()) {
                            this.player.addMessage(new TranslatableText("structure_block.size_success", string9), false);
                        } else {
                            this.player.addMessage(new TranslatableText("structure_block.size_failure"), false);
                        }
                    }

                    structureBlockEntity.markDirty();
                    this.player.world.notifyBlockChanged(blockPos2, blockState4, blockState4, 3);
                }
            } catch (Exception exception7) {
                LOGGER.error("Couldn't set structure block", exception7);
            }
        } else if ("MC|PickItem".equals(string)) {
            PacketByteBuf packetByteBuf7 = customPayloadC2SPacket.getData();

            try {
                int u = packetByteBuf7.readVarInt();
                this.player.inventory.swapSlotWithHotbar(u);
                this.player
                    .networkHandler
                    .sendPacket(
                        new InventoryMenuSlotContentS2CPacket(
                            -2, this.player.inventory.selectedSlot, this.player.inventory.getItem(this.player.inventory.selectedSlot)
                        )
                    );
                this.player.networkHandler.sendPacket(new InventoryMenuSlotContentS2CPacket(-2, u, this.player.inventory.getItem(u)));
                this.player.networkHandler.sendPacket(new SelectSlotS2CPacket(this.player.inventory.selectedSlot));
            } catch (Exception exception8) {
                LOGGER.error("Couldn't pick item", exception8);
            }
        }
    }
}

