package net.minecraft.server.network.handler;

import com.google.common.base.Charsets;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.SharedConstants;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.vehicle.CommandBlockMinecartEntity;
import net.minecraft.inventory.menu.AnvilMenu;
import net.minecraft.inventory.menu.BeaconMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.TraderMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.BookAndQuillItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.WrittenBookItem;
import net.minecraft.nbt.NbtString;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketHandler;
import net.minecraft.network.packet.BlockUpdatePacket;
import net.minecraft.network.packet.ChatMessagePacket;
import net.minecraft.network.packet.ClientSettingsPacket;
import net.minecraft.network.packet.ClientStatusPacket;
import net.minecraft.network.packet.CloseInventoryMenuPacket;
import net.minecraft.network.packet.CommandSuggestionsPacket;
import net.minecraft.network.packet.CreativeMenuSlotPacket;
import net.minecraft.network.packet.CustomPayloadPacket;
import net.minecraft.network.packet.DisconnectPacket;
import net.minecraft.network.packet.EntityAnimationPacket;
import net.minecraft.network.packet.InventoryMenuClickSlotPacket;
import net.minecraft.network.packet.InventoryMenuConfirmPacket;
import net.minecraft.network.packet.InventoryMenuSlotContentPacket;
import net.minecraft.network.packet.KeepAlivePacket;
import net.minecraft.network.packet.MenuClickButtonPacket;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.PlayerAbilitiesPacket;
import net.minecraft.network.packet.PlayerHandActionPacket;
import net.minecraft.network.packet.PlayerInputPacket;
import net.minecraft.network.packet.PlayerInteractEntityPacket;
import net.minecraft.network.packet.PlayerMovePacket;
import net.minecraft.network.packet.PlayerMovePacket__PositionAndAngles;
import net.minecraft.network.packet.PlayerMovementActionPacket;
import net.minecraft.network.packet.PlayerRespawnPacket;
import net.minecraft.network.packet.PlayerUsePacket;
import net.minecraft.network.packet.SelectSlotPacket;
import net.minecraft.network.packet.SignUpdatePacket;
import net.minecraft.server.BanEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.text.Formatting;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Int2ObjectHashMap;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.Box;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerPlayNetworkHandler extends PacketHandler {
    private static final Logger LOGGER = LogManager.getLogger();
    public final Connection connection;
    private final MinecraftServer server;
    public boolean disconnected;
    public ServerPlayerEntity player;
    private int ticks;
    private int floatingTime;
    private boolean moved;
    private int savedKeepAliveTime;
    private long keepAliveTime;
    private static Random random = new Random();
    private long lastKeepAliveUpdateTime;
    private int messageCooldown;
    private int dropItemCooldown;
    private double teleportTargetX;
    private double teleportTargetY;
    private double teleportTargetZ;
    private boolean teleported = true;
    private Int2ObjectHashMap transactions = new Int2ObjectHashMap();

    public ServerPlayNetworkHandler(MinecraftServer var1, Connection var2, ServerPlayerEntity var3) {
        this.server = var1;
        this.connection = var2;
        var2.setListener(this);
        this.player = var3;
        var3.networkHandler = this;
    }

    public void tick() {
        this.moved = false;
        this.ticks++;
        this.server.profiler.push("packetflow");
        this.connection.tick();
        this.server.profiler.swap("keepAlive");
        if (this.ticks - this.lastKeepAliveUpdateTime > 20L) {
            this.lastKeepAliveUpdateTime = this.ticks;
            this.keepAliveTime = System.nanoTime() / 1000000L;
            this.savedKeepAliveTime = random.nextInt();
            this.sendPacket(new KeepAlivePacket(this.savedKeepAliveTime));
        }

        if (this.messageCooldown > 0) {
            this.messageCooldown--;
        }

        if (this.dropItemCooldown > 0) {
            this.dropItemCooldown--;
        }

        this.server.profiler.swap("playerTick");
        this.server.profiler.pop();
    }

    public void disconnect(String var1) {
        if (!this.disconnected) {
            this.player.onDisconnect();
            this.sendPacket(new DisconnectPacket(var1));
            this.connection.close();
            TranslatableText var2 = new TranslatableText("multiplayer.player.left", this.player.getDisplayName());
            var2.getStyle().setColor(Formatting.YELLOW);
            this.server.getPlayerManager().sendSystemMessage(var2);
            this.server.getPlayerManager().remove(this.player);
            this.disconnected = true;
        }
    }

    @Override
    public void handlePlayerInput(PlayerInputPacket var1) {
        this.player.setPlayerInput(var1.getSidewaysSpeed(), var1.getForwardSpeed(), var1.getJumping(), var1.getSneaking());
    }

    @Override
    public void handlePlayerMove(PlayerMovePacket var1) {
        ServerWorld var2 = this.server.getWorld(this.player.dimension);
        this.moved = true;
        if (!this.player.leavingTheEnd) {
            if (!this.teleported) {
                double var3 = var1.minY - this.teleportTargetY;
                if (var1.x == this.teleportTargetX && var3 * var3 < 0.01 && var1.z == this.teleportTargetZ) {
                    this.teleported = true;
                }
            }

            if (this.teleported) {
                if (this.player.vehicle != null) {
                    float var35 = this.player.yaw;
                    float var4 = this.player.pitch;
                    this.player.vehicle.updateRiderPositon();
                    double var36 = this.player.x;
                    double var37 = this.player.y;
                    double var38 = this.player.z;
                    if (var1.hasAngles) {
                        var35 = var1.yaw;
                        var4 = var1.pitch;
                    }

                    this.player.onGround = var1.onGround;
                    this.player.tickPlayer();
                    this.player.eyeHeightSneakOffset = 0.0F;
                    this.player.updatePositionAndAngles(var36, var37, var38, var35, var4);
                    if (this.player.vehicle != null) {
                        this.player.vehicle.updateRiderPositon();
                    }

                    this.server.getPlayerManager().move(this.player);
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

                double var34 = this.player.y;
                this.teleportTargetX = this.player.x;
                this.teleportTargetY = this.player.y;
                this.teleportTargetZ = this.player.z;
                double var5 = this.player.x;
                double var7 = this.player.y;
                double var9 = this.player.z;
                float var11 = this.player.yaw;
                float var12 = this.player.pitch;
                if (var1.hasPos && var1.minY == -999.0 && var1.y == -999.0) {
                    var1.hasPos = false;
                }

                if (var1.hasPos) {
                    var5 = var1.x;
                    var7 = var1.minY;
                    var9 = var1.z;
                    double var13 = var1.y - var1.minY;
                    if (!this.player.isSleeping() && (var13 > 1.65 || var13 < 0.1)) {
                        this.disconnect("Illegal stance");
                        LOGGER.warn(this.player.getName() + " had an illegal stance: " + var13);
                        return;
                    }

                    if (Math.abs(var1.x) > 3.2E7 || Math.abs(var1.z) > 3.2E7) {
                        this.disconnect("Illegal position");
                        return;
                    }
                }

                if (var1.hasAngles) {
                    var11 = var1.yaw;
                    var12 = var1.pitch;
                }

                this.player.tickPlayer();
                this.player.eyeHeightSneakOffset = 0.0F;
                this.player.updatePositionAndAngles(this.teleportTargetX, this.teleportTargetY, this.teleportTargetZ, var11, var12);
                if (!this.teleported) {
                    return;
                }

                double var39 = var5 - this.player.x;
                double var15 = var7 - this.player.y;
                double var17 = var9 - this.player.z;
                double var19 = Math.min(Math.abs(var39), Math.abs(this.player.velocityX));
                double var21 = Math.min(Math.abs(var15), Math.abs(this.player.velocityY));
                double var23 = Math.min(Math.abs(var17), Math.abs(this.player.velocityZ));
                double var25 = var19 * var19 + var21 * var21 + var23 * var23;
                if (var25 > 100.0 && (!this.server.isSingleplayer() || !this.server.getUsername().equals(this.player.getName()))) {
                    LOGGER.warn(
                        this.player.getName() + " moved too quickly! " + var39 + "," + var15 + "," + var17 + " (" + var19 + ", " + var21 + ", " + var23 + ")"
                    );
                    this.teleport(this.teleportTargetX, this.teleportTargetY, this.teleportTargetZ, this.player.yaw, this.player.pitch);
                    return;
                }

                float var27 = 0.0625F;
                boolean var28 = var2.getCollisions(this.player, this.player.shape.copy().contract(var27, var27, var27)).isEmpty();
                if (this.player.onGround && !var1.onGround && var15 > 0.0) {
                    this.player.jump();
                }

                this.player.move(var39, var15, var17);
                this.player.onGround = var1.onGround;
                this.player.tickNonRidingMovementRelatedStats(var39, var15, var17);
                double var29 = var15;
                var39 = var5 - this.player.x;
                var15 = var7 - this.player.y;
                if (var15 > -0.5 || var15 < 0.5) {
                    var15 = 0.0;
                }

                var17 = var9 - this.player.z;
                var25 = var39 * var39 + var15 * var15 + var17 * var17;
                boolean var31 = false;
                if (var25 > 0.0625 && !this.player.isSleeping() && !this.player.interactionManager.isCreative()) {
                    var31 = true;
                    LOGGER.warn(this.player.getName() + " moved wrongly!");
                }

                this.player.updatePositionAndAngles(var5, var7, var9, var11, var12);
                boolean var32 = var2.getCollisions(this.player, this.player.shape.copy().contract(var27, var27, var27)).isEmpty();
                if (var28 && (var31 || !var32) && !this.player.isSleeping()) {
                    this.teleport(this.teleportTargetX, this.teleportTargetY, this.teleportTargetZ, var11, var12);
                    return;
                }

                Box var33 = this.player.shape.copy().grown(var27, var27, var27).expanded(0.0, -0.55, 0.0);
                if (this.server.isFlightEnabled() || this.player.interactionManager.isCreative() || var2.containsNonAir(var33)) {
                    this.floatingTime = 0;
                } else if (var29 >= -0.03125) {
                    this.floatingTime++;
                    if (this.floatingTime > 80) {
                        LOGGER.warn(this.player.getName() + " was kicked for floating too long!");
                        this.disconnect("Flying is not enabled on this server");
                        return;
                    }
                }

                this.player.onGround = var1.onGround;
                this.server.getPlayerManager().move(this.player);
                this.player.handleFall(this.player.y - var34, var1.onGround);
            } else if (this.ticks % 20 == 0) {
                this.teleport(this.teleportTargetX, this.teleportTargetY, this.teleportTargetZ, this.player.yaw, this.player.pitch);
            }
        }
    }

    public void teleport(double var1, double var3, double var5, float var7, float var8) {
        this.teleported = false;
        this.teleportTargetX = var1;
        this.teleportTargetY = var3;
        this.teleportTargetZ = var5;
        this.player.updatePositionAndAngles(var1, var3, var5, var7, var8);
        this.player.networkHandler.sendPacket(new PlayerMovePacket__PositionAndAngles(var1, var3 + 1.62F, var3, var5, var7, var8, false));
    }

    @Override
    public void handlePlayerHandAction(PlayerHandActionPacket var1) {
        ServerWorld var2 = this.server.getWorld(this.player.dimension);
        this.player.updateLastActionTime();
        if (var1.action == 4) {
            this.player.dropItem(false);
        } else if (var1.action == 3) {
            this.player.dropItem(true);
        } else if (var1.action == 5) {
            this.player.stopUsingItem();
        } else {
            boolean var3 = false;
            if (var1.action == 0) {
                var3 = true;
            }

            if (var1.action == 1) {
                var3 = true;
            }

            if (var1.action == 2) {
                var3 = true;
            }

            int var4 = var1.x;
            int var5 = var1.y;
            int var6 = var1.z;
            if (var3) {
                double var7 = this.player.x - (var4 + 0.5);
                double var9 = this.player.y - (var5 + 0.5) + 1.5;
                double var11 = this.player.z - (var6 + 0.5);
                double var13 = var7 * var7 + var9 * var9 + var11 * var11;
                if (var13 > 36.0) {
                    return;
                }

                if (var5 >= this.server.getWorldHeight()) {
                    return;
                }
            }

            if (var1.action == 0) {
                if (!this.server.isSpawnProtected(var2, var4, var5, var6, this.player)) {
                    this.player.interactionManager.startMiningBlock(var4, var5, var6, var1.face);
                } else {
                    this.player.networkHandler.sendPacket(new BlockUpdatePacket(var4, var5, var6, var2));
                }
            } else if (var1.action == 2) {
                this.player.interactionManager.finishMiningBlock(var4, var5, var6);
                if (var2.getBlock(var4, var5, var6).getMaterial() != Material.AIR) {
                    this.player.networkHandler.sendPacket(new BlockUpdatePacket(var4, var5, var6, var2));
                }
            } else if (var1.action == 1) {
                this.player.interactionManager.stopMiningBlock(var4, var5, var6);
                if (var2.getBlock(var4, var5, var6).getMaterial() != Material.AIR) {
                    this.player.networkHandler.sendPacket(new BlockUpdatePacket(var4, var5, var6, var2));
                }
            }
        }
    }

    @Override
    public void handlePlayerUse(PlayerUsePacket var1) {
        ServerWorld var2 = this.server.getWorld(this.player.dimension);
        ItemStack var3 = this.player.inventory.getSelectedItem();
        boolean var4 = false;
        int var5 = var1.getX();
        int var6 = var1.getY();
        int var7 = var1.getZ();
        int var8 = var1.getFace();
        this.player.updateLastActionTime();
        if (var1.getFace() == 255) {
            if (var3 == null) {
                return;
            }

            this.player.interactionManager.useItem(this.player, var2, var3);
        } else if (var1.getY() < this.server.getWorldHeight() - 1 || var1.getFace() != 1 && var1.getY() < this.server.getWorldHeight()) {
            if (this.teleported
                && this.player.squaredDistanceTo(var5 + 0.5, var6 + 0.5, var7 + 0.5) < 64.0
                && !this.server.isSpawnProtected(var2, var5, var6, var7, this.player)) {
                this.player.interactionManager.useBlock(this.player, var2, var3, var5, var6, var7, var8, var1.getFaceX(), var1.getFaceY(), var1.getFaceZ());
            }

            var4 = true;
        } else {
            TranslatableText var9 = new TranslatableText("build.tooHigh", this.server.getWorldHeight());
            var9.getStyle().setColor(Formatting.RED);
            this.player.networkHandler.sendPacket(new ChatMessagePacket(var9));
            var4 = true;
        }

        if (var4) {
            this.player.networkHandler.sendPacket(new BlockUpdatePacket(var5, var6, var7, var2));
            if (var8 == 0) {
                var6--;
            }

            if (var8 == 1) {
                var6++;
            }

            if (var8 == 2) {
                var7--;
            }

            if (var8 == 3) {
                var7++;
            }

            if (var8 == 4) {
                var5--;
            }

            if (var8 == 5) {
                var5++;
            }

            this.player.networkHandler.sendPacket(new BlockUpdatePacket(var5, var6, var7, var2));
        }

        var3 = this.player.inventory.getSelectedItem();
        if (var3 != null && var3.size == 0) {
            this.player.inventory.items[this.player.inventory.selectedSlot] = null;
            var3 = null;
        }

        if (var3 == null || var3.getUseDuration() == 0) {
            this.player.useItemCooldown = true;
            this.player.inventory.items[this.player.inventory.selectedSlot] = ItemStack.copyOf(this.player.inventory.items[this.player.inventory.selectedSlot]);
            InventorySlot var11 = this.player.menu.getSlot(this.player.inventory, this.player.inventory.selectedSlot);
            this.player.menu.updateListeners();
            this.player.useItemCooldown = false;
            if (!ItemStack.matches(this.player.inventory.getSelectedItem(), var1.getItemInHand())) {
                this.sendPacket(new InventoryMenuSlotContentPacket(this.player.menu.networkId, var11.index, this.player.inventory.getSelectedItem()));
            }
        }
    }

    @Override
    public void onDisconnect(String var1, Object[] var2) {
        LOGGER.info(this.player.getName() + " lost connection: " + var1);
        TranslatableText var3 = new TranslatableText("multiplayer.player.left", this.player.getDisplayName());
        var3.getStyle().setColor(Formatting.YELLOW);
        this.server.getPlayerManager().sendSystemMessage(var3);
        this.server.getPlayerManager().remove(this.player);
        this.disconnected = true;
        if (this.server.isSingleplayer() && this.player.getName().equals(this.server.getUsername())) {
            LOGGER.info("Stopping singleplayer server as player logged out");
            this.server.stop();
        }
    }

    @Override
    public void handleUnknownPacket(Packet var1) {
        LOGGER.warn(this.getClass() + " wasn't prepared to deal with a " + var1.getClass());
        this.disconnect("Protocol error, unexpected packet");
    }

    public void sendPacket(Packet var1) {
        if (var1 instanceof ChatMessagePacket) {
            ChatMessagePacket var2 = (ChatMessagePacket)var1;
            int var3 = this.player.getChatVisibility();
            if (var3 == 2) {
                return;
            }

            if (var3 == 1 && !var2.isSystemMessage()) {
                return;
            }
        }

        try {
            this.connection.send(var1);
        } catch (Throwable var5) {
            CrashReport var6 = CrashReport.of(var5, "Sending packet");
            CrashReportCategory var4 = var6.addCategory("Packet being sent");
            var4.add("Packet ID", new ServerPlayNetworkHandler__67711341(this, var1));
            var4.add("Packet class", new ServerPlayNetworkHandler__25303311(this, var1));
            throw new CrashException(var6);
        }
    }

    @Override
    public void handleSelectSlot(SelectSlotPacket var1) {
        if (var1.slot >= 0 && var1.slot < PlayerInventory.getHotbarSize()) {
            this.player.inventory.selectedSlot = var1.slot;
            this.player.updateLastActionTime();
        } else {
            LOGGER.warn(this.player.getName() + " tried to set an invalid carried item");
        }
    }

    @Override
    public void handleChatMessage(ChatMessagePacket var1) {
        if (this.player.getChatVisibility() == 2) {
            TranslatableText var5 = new TranslatableText("chat.cannotSend");
            var5.getStyle().setColor(Formatting.RED);
            this.sendPacket(new ChatMessagePacket(var5));
        } else {
            this.player.updateLastActionTime();
            String var2 = var1.message;
            if (var2.length() > 100) {
                this.disconnect("Chat message too long");
            } else {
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
                if (this.messageCooldown > 200 && !this.server.getPlayerManager().isOp(this.player.getName())) {
                    this.disconnect("disconnect.spam");
                }
            }
        }
    }

    private void runCommand(String var1) {
        this.server.getCommandHandler().run(this.player, var1);
    }

    @Override
    public void handleEntityAnimation(EntityAnimationPacket var1) {
        this.player.updateLastActionTime();
        if (var1.action == 1) {
            this.player.swingArm();
        }
    }

    @Override
    public void handlePlayerMovementAction(PlayerMovementActionPacket var1) {
        this.player.updateLastActionTime();
        if (var1.action == 1) {
            this.player.setSneaking(true);
        } else if (var1.action == 2) {
            this.player.setSneaking(false);
        } else if (var1.action == 4) {
            this.player.setSprinting(true);
        } else if (var1.action == 5) {
            this.player.setSprinting(false);
        } else if (var1.action == 3) {
            this.player.wakeUp(false, true, true);
            this.teleported = false;
        } else if (var1.action == 6) {
            if (this.player.vehicle != null && this.player.vehicle instanceof HorseBaseEntity) {
                ((HorseBaseEntity)this.player.vehicle).setJumpStrength(var1.data);
            }
        } else if (var1.action == 7 && this.player.vehicle != null && this.player.vehicle instanceof HorseBaseEntity) {
            ((HorseBaseEntity)this.player.vehicle).openInventory(this.player);
        }
    }

    @Override
    public void handleDisconnect(DisconnectPacket var1) {
        this.connection.disconnect("disconnect.quitting");
    }

    public int getBlockDataSendQueueSize() {
        return this.connection.getBlockDataSendQueueSize();
    }

    @Override
    public void handleInteractEntity(PlayerInteractEntityPacket var1) {
        ServerWorld var2 = this.server.getWorld(this.player.dimension);
        Entity var3 = var2.getEntity(var1.targetId);
        this.player.updateLastActionTime();
        if (var3 != null) {
            boolean var4 = this.player.canSee(var3);
            double var5 = 36.0;
            if (!var4) {
                var5 = 9.0;
            }

            if (this.player.squaredDistanceTo(var3) < var5) {
                if (var1.action == 0) {
                    this.player.interact(var3);
                } else if (var1.action == 1) {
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
    public void handleClientStatus(ClientStatusPacket var1) {
        this.player.updateLastActionTime();
        if (var1.status == 1) {
            if (this.player.leavingTheEnd) {
                this.player = this.server.getPlayerManager().respawn(this.player, 0, true);
            } else if (this.player.getServerWorld().getData().isHardcore()) {
                if (this.server.isSingleplayer() && this.player.getName().equals(this.server.getUsername())) {
                    this.player.networkHandler.disconnect("You have died. Game over, man, it's game over!");
                    this.server.deleteWorldAndStop();
                } else {
                    BanEntry var2 = new BanEntry(this.player.getName());
                    var2.setReason("Death in Hardcore");
                    this.server.getPlayerManager().getBans().add(var2);
                    this.player.networkHandler.disconnect("You have died. Game over, man, it's game over!");
                }
            } else {
                if (this.player.getHealth() > 0.0F) {
                    return;
                }

                this.player = this.server.getPlayerManager().respawn(this.player, 0, false);
            }
        } else if (var1.status == 2) {
            this.player.getStats().sendStats(this.player);
        } else if (var1.status == 3) {
            this.player.incrementStat(Achievements.OPEN_INVENTORY);
        }
    }

    @Override
    public boolean canRunOffMainThread() {
        return true;
    }

    @Override
    public void handlePlayerRespawn(PlayerRespawnPacket var1) {
    }

    @Override
    public void handleCloseInventoryMenu(CloseInventoryMenuPacket var1) {
        this.player.doCloseMenu();
    }

    @Override
    public void handleInventoryMenuClickSlot(InventoryMenuClickSlotPacket var1) {
        this.player.updateLastActionTime();
        if (this.player.menu.networkId == var1.menuId && this.player.menu.isSynced(this.player)) {
            ItemStack var2 = this.player.menu.onClickSlot(var1.slot, var1.clickData, var1.action, this.player);
            if (ItemStack.matches(var1.item, var2)) {
                this.player.networkHandler.sendPacket(new InventoryMenuConfirmPacket(var1.menuId, var1.interactionId, true));
                this.player.useItemCooldown = true;
                this.player.menu.updateListeners();
                this.player.use();
                this.player.useItemCooldown = false;
            } else {
                this.transactions.put(this.player.menu.networkId, var1.interactionId);
                this.player.networkHandler.sendPacket(new InventoryMenuConfirmPacket(var1.menuId, var1.interactionId, false));
                this.player.menu.setSynced(this.player, false);
                ArrayList var3 = new ArrayList();

                for (int var4 = 0; var4 < this.player.menu.slots.size(); var4++) {
                    var3.add(((InventorySlot)this.player.menu.slots.get(var4)).getItem());
                }

                this.player.onMenuChanged(this.player.menu, var3);
            }
        }
    }

    @Override
    public void handleMenuClickButton(MenuClickButtonPacket var1) {
        this.player.updateLastActionTime();
        if (this.player.menu.networkId == var1.menuId && this.player.menu.isSynced(this.player)) {
            this.player.menu.onButtonClick(this.player, var1.buttonId);
            this.player.menu.updateListeners();
        }
    }

    @Override
    public void handleCreativeMenuSlot(CreativeMenuSlotPacket var1) {
        if (this.player.interactionManager.isCreative()) {
            boolean var2 = var1.slot < 0;
            ItemStack var3 = var1.item;
            boolean var4 = var1.slot >= 1 && var1.slot < 36 + PlayerInventory.getHotbarSize();
            boolean var5 = var3 == null || var3.getItem() != null;
            boolean var6 = var3 == null || var3.getMetadata() >= 0 && var3.getMetadata() >= 0 && var3.size <= 64 && var3.size > 0;
            if (var4 && var5 && var6) {
                if (var3 == null) {
                    this.player.playerMenu.setItem(var1.slot, null);
                } else {
                    this.player.playerMenu.setItem(var1.slot, var3);
                }

                this.player.playerMenu.setSynced(this.player, true);
            } else if (var2 && var5 && var6 && this.dropItemCooldown < 200) {
                this.dropItemCooldown += 20;
                ItemEntity var7 = this.player.dropItem(var3, true);
                if (var7 != null) {
                    var7.resetAge();
                }
            }
        }
    }

    @Override
    public void handleInventoryMenuConfirm(InventoryMenuConfirmPacket var1) {
        Short var2 = (Short)this.transactions.get(this.player.menu.networkId);
        if (var2 != null && var1.interactionId == var2 && this.player.menu.networkId == var1.menuId && !this.player.menu.isSynced(this.player)) {
            this.player.menu.setSynced(this.player, true);
        }
    }

    @Override
    public void handleSignBlockEntityUpdate(SignUpdatePacket var1) {
        this.player.updateLastActionTime();
        ServerWorld var2 = this.server.getWorld(this.player.dimension);
        if (var2.isChunkLoaded(var1.x, var1.y, var1.z)) {
            BlockEntity var3 = var2.getBlockEntity(var1.x, var1.y, var1.z);
            if (var3 instanceof SignBlockEntity) {
                SignBlockEntity var4 = (SignBlockEntity)var3;
                if (!var4.isEditable() || var4.getPlayer() != this.player) {
                    this.server.warn("Player " + this.player.getName() + " just tried to change non-editable sign");
                    return;
                }
            }

            for (int var8 = 0; var8 < 4; var8++) {
                boolean var5 = true;
                if (var1.lines[var8].length() > 15) {
                    var5 = false;
                } else {
                    for (int var6 = 0; var6 < var1.lines[var8].length(); var6++) {
                        if (SharedConstants.VALID_CHAT_CHARACTERS.indexOf(var1.lines[var8].charAt(var6)) < 0) {
                            var5 = false;
                        }
                    }
                }

                if (!var5) {
                    var1.lines[var8] = "!?";
                }
            }

            if (var3 instanceof SignBlockEntity) {
                int var9 = var1.x;
                int var10 = var1.y;
                int var11 = var1.z;
                SignBlockEntity var7 = (SignBlockEntity)var3;
                System.arraycopy(var1.lines, 0, var7.lines, 0, 4);
                var7.markDirty();
                var2.notifyBlockChanged(var9, var10, var11);
            }
        }
    }

    @Override
    public void handleKeepAlive(KeepAlivePacket var1) {
        if (var1.timeMillis == this.savedKeepAliveTime) {
            int var2 = (int)(System.nanoTime() / 1000000L - this.keepAliveTime);
            this.player.ping = (this.player.ping * 3 + var2) / 4;
        }
    }

    @Override
    public boolean isServer() {
        return true;
    }

    @Override
    public void handlePlayerAbilities(PlayerAbilitiesPacket var1) {
        this.player.abilities.flying = var1.isFlying() && this.player.abilities.canFly;
    }

    @Override
    public void handleCommandSuggestions(CommandSuggestionsPacket var1) {
        StringBuilder var2 = new StringBuilder();

        for (String var4 : this.server.getCommandSuggestions(this.player, var1.getCommand())) {
            if (var2.length() > 0) {
                var2.append("\u0000");
            }

            var2.append(var4);
        }

        this.player.networkHandler.sendPacket(new CommandSuggestionsPacket(var2.toString()));
    }

    @Override
    public void handleClientSettings(ClientSettingsPacket var1) {
        this.player.updateSettings(var1);
    }

    @Override
    public void handleCustomPayload(CustomPayloadPacket var1) {
        if ("MC|BEdit".equals(var1.channel)) {
            try {
                DataInputStream var2 = new DataInputStream(new ByteArrayInputStream(var1.data));
                ItemStack var3 = Packet.readItem(var2);
                if (!BookAndQuillItem.isValid(var3.getNbt())) {
                    throw new IOException("Invalid book tag!");
                }

                ItemStack var4 = this.player.inventory.getSelectedItem();
                if (var3.getItem() == Items.WRITABLE_BOOK && var3.getItem() == var4.getItem()) {
                    var4.addToNbt("pages", var3.getNbt().getList("pages", 8));
                }
            } catch (Exception var12) {
                LOGGER.error("Couldn't handle book info", var12);
            }
        } else if ("MC|BSign".equals(var1.channel)) {
            try {
                DataInputStream var13 = new DataInputStream(new ByteArrayInputStream(var1.data));
                ItemStack var18 = Packet.readItem(var13);
                if (!WrittenBookItem.isValid(var18.getNbt())) {
                    throw new IOException("Invalid book tag!");
                }

                ItemStack var23 = this.player.inventory.getSelectedItem();
                if (var18.getItem() == Items.WRITTEN_BOOK && var23.getItem() == Items.WRITABLE_BOOK) {
                    var23.addToNbt("author", new NbtString(this.player.getName()));
                    var23.addToNbt("title", new NbtString(var18.getNbt().getString("title")));
                    var23.addToNbt("pages", var18.getNbt().getList("pages", 8));
                    var23.setItem(Items.WRITTEN_BOOK);
                }
            } catch (Exception var11) {
                LOGGER.error("Couldn't sign book", var11);
            }
        } else if ("MC|TrSel".equals(var1.channel)) {
            try {
                DataInputStream var14 = new DataInputStream(new ByteArrayInputStream(var1.data));
                int var19 = var14.readInt();
                InventoryMenu var24 = this.player.menu;
                if (var24 instanceof TraderMenu) {
                    ((TraderMenu)var24).setRecipeIndex(var19);
                }
            } catch (Exception var10) {
                LOGGER.error("Couldn't select trade", var10);
            }
        } else if ("MC|AdvCdm".equals(var1.channel)) {
            if (!this.server.areCommandBlocksEnabled()) {
                this.player.sendMessage(new TranslatableText("advMode.notEnabled"));
            } else if (this.player.canUseCommand(2, "") && this.player.abilities.creativeMode) {
                try {
                    DataInputStream var15 = new DataInputStream(new ByteArrayInputStream(var1.data));
                    byte var20 = var15.readByte();
                    CommandExecutor var25 = null;
                    if (var20 == 0) {
                        BlockEntity var5 = this.player.world.getBlockEntity(var15.readInt(), var15.readInt(), var15.readInt());
                        if (var5 instanceof CommandBlockBlockEntity) {
                            var25 = ((CommandBlockBlockEntity)var5).getCommandExecutor();
                        }
                    } else if (var20 == 1) {
                        Entity var27 = this.player.world.getEntity(var15.readInt());
                        if (var27 instanceof CommandBlockMinecartEntity) {
                            var25 = ((CommandBlockMinecartEntity)var27).getCommandExecutor();
                        }
                    }

                    String var28 = Packet.readString(var15, var15.available());
                    if (var25 != null) {
                        var25.setCommand(var28);
                        var25.markDirty();
                        this.player.sendMessage(new TranslatableText("advMode.setCommand.success", var28));
                    }
                } catch (Exception var9) {
                    LOGGER.error("Couldn't set command block", var9);
                }
            } else {
                this.player.sendMessage(new TranslatableText("advMode.notAllowed"));
            }
        } else if ("MC|Beacon".equals(var1.channel)) {
            if (this.player.menu instanceof BeaconMenu) {
                try {
                    DataInputStream var16 = new DataInputStream(new ByteArrayInputStream(var1.data));
                    int var21 = var16.readInt();
                    int var26 = var16.readInt();
                    BeaconMenu var29 = (BeaconMenu)this.player.menu;
                    InventorySlot var6 = var29.getSlot(0);
                    if (var6.hasItem()) {
                        var6.removeItem(1);
                        BeaconBlockEntity var7 = var29.getBeacon();
                        var7.setPrimaryEffect(var21);
                        var7.setSecondaryEffect(var26);
                        var7.markDirty();
                    }
                } catch (Exception var8) {
                    LOGGER.error("Couldn't set beacon", var8);
                }
            }
        } else if ("MC|ItemName".equals(var1.channel) && this.player.menu instanceof AnvilMenu) {
            AnvilMenu var17 = (AnvilMenu)this.player.menu;
            if (var1.data != null && var1.data.length >= 1) {
                String var22 = SharedConstants.stripInvalidChars(new String(var1.data, Charsets.UTF_8));
                if (var22.length() <= 30) {
                    var17.setItemName(var22);
                }
            } else {
                var17.setItemName("");
            }
        }
    }

    @Override
    public boolean isDisconnected() {
        return this.disconnected;
    }
}

