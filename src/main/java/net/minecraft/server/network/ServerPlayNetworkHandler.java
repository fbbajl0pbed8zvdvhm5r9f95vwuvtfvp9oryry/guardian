package net.minecraft.server.network;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import io.netty.buffer.Unpooled;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.class_2055;
import net.minecraft.class_2062;
import net.minecraft.class_2108;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.entity.BeaconBlockEntity;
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
import net.minecraft.inventory.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.WritableBookItem;
import net.minecraft.item.WrittenBookItem;
import net.minecraft.nbt.NbtString;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkState;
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
import net.minecraft.network.packet.c2s.play.UpdatePlayerAbilitiesC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSignC2SPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.CommandSuggestionsS2CPacket;
import net.minecraft.network.packet.s2c.play.ConfirmGuiActionS2CPacket;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.KeepAliveS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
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
import net.minecraft.util.collection.IntObjectStorage;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.crash.provider.PacketClassProvider;
import net.minecraft.util.math.Box;
import net.minecraft.world.CommandBlockExecutor;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerPlayNetworkHandler implements ServerPlayPacketListener {
    private static final Logger LOGGER = LogManager.getLogger();
    public final ClientConnection connection;
    private final MinecraftServer server;
    public ServerPlayerEntity player;
    private int lastTickMovePacketsCount;
    private int field_8932;
    private boolean field_8933;
    private int field_8934;
    private long lastKeepAliveTime;
    private static Random field_8936 = new Random();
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
        this.connection.send(new DisconnectS2CPacket(var2), new class_2108(this, var2));
        this.connection.disableAutoRead();
    }

    @Override
    public void onPlayerInput(PlayerInputC2SPacket var1) {
        this.player.setVehicleInput(var1.getSideways(), var1.getForward(), var1.isJumping(), var1.isSneaking());
    }

    @Override
    public void onPlayerMove(PlayerMoveC2SPacket var1) {
        ServerWorld var2 = this.server.getWorld(this.player.dimension);
        this.field_8933 = true;
        if (!this.player.killedEnderdragon) {
            if (!this.field_8944) {
                double var3 = var1.getY() - this.requestedTeleportPosY;
                if (var1.getX() == this.requestedTeleportPosX && var3 * var3 < 0.01 && var1.getZ() == this.requestedTeleportPosZ) {
                    this.field_8944 = true;
                }
            }

            if (this.field_8944) {
                if (this.player.vehicle != null) {
                    float var35 = this.player.yaw;
                    float var4 = this.player.pitch;
                    this.player.vehicle.updatePassengerPosition();
                    double var36 = this.player.x;
                    double var37 = this.player.y;
                    double var38 = this.player.z;
                    if (var1.isLookChanged()) {
                        var35 = var1.getYaw();
                        var4 = var1.getPitch();
                    }

                    this.player.onGround = var1.isOnGround();
                    this.player.tickPlayer();
                    this.player.field_3214 = 0.0F;
                    this.player.updatePositionAndAngles(var36, var37, var38, var35, var4);
                    if (this.player.vehicle != null) {
                        this.player.vehicle.updatePassengerPosition();
                    }

                    this.server.getPlayerManager().method_2003(this.player);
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

                double var34 = this.player.y;
                this.requestedTeleportPosX = this.player.x;
                this.requestedTeleportPosY = this.player.y;
                this.requestedTeleportPosZ = this.player.z;
                double var5 = this.player.x;
                double var7 = this.player.y;
                double var9 = this.player.z;
                float var11 = this.player.yaw;
                float var12 = this.player.pitch;
                if (var1.isPositionChanged() && var1.getY() == -999.0 && var1.method_7994() == -999.0) {
                    var1.setPositionChanged(false);
                }

                if (var1.isPositionChanged()) {
                    var5 = var1.getX();
                    var7 = var1.getY();
                    var9 = var1.getZ();
                    double var13 = var1.method_7994() - var1.getY();
                    if (!this.player.isSleeping() && (var13 > 1.65 || var13 < 0.1)) {
                        this.disconnect("Illegal stance");
                        LOGGER.warn(this.player.getTranslationKey() + " had an illegal stance: " + var13);
                        return;
                    }

                    if (Math.abs(var1.getX()) > 3.2E7 || Math.abs(var1.getZ()) > 3.2E7) {
                        this.disconnect("Illegal position");
                        return;
                    }
                }

                if (var1.isLookChanged()) {
                    var11 = var1.getYaw();
                    var12 = var1.getPitch();
                }

                this.player.tickPlayer();
                this.player.field_3214 = 0.0F;
                this.player.updatePositionAndAngles(this.requestedTeleportPosX, this.requestedTeleportPosY, this.requestedTeleportPosZ, var11, var12);
                if (!this.field_8944) {
                    return;
                }

                double var39 = var5 - this.player.x;
                double var15 = var7 - this.player.y;
                double var17 = var9 - this.player.z;
                double var19 = Math.min(Math.abs(var39), Math.abs(this.player.velocityX));
                double var21 = Math.min(Math.abs(var15), Math.abs(this.player.velocityY));
                double var23 = Math.min(Math.abs(var17), Math.abs(this.player.velocityZ));
                double var25 = var19 * var19 + var21 * var21 + var23 * var23;
                if (var25 > 100.0 && (!this.server.isSinglePlayer() || !this.server.getUserName().equals(this.player.getTranslationKey()))) {
                    LOGGER.warn(
                        this.player.getTranslationKey()
                            + " moved too quickly! "
                            + var39
                            + ","
                            + var15
                            + ","
                            + var17
                            + " ("
                            + var19
                            + ", "
                            + var21
                            + ", "
                            + var23
                            + ")"
                    );
                    this.requestTeleport(this.requestedTeleportPosX, this.requestedTeleportPosY, this.requestedTeleportPosZ, this.player.yaw, this.player.pitch);
                    return;
                }

                float var27 = 0.0625F;
                boolean var28 = var2.doesBoxCollide(this.player, this.player.boundingBox.method_591().increment(var27, var27, var27)).isEmpty();
                if (this.player.onGround && !var1.isOnGround() && var15 > 0.0) {
                    this.player.jump();
                }

                this.player.move(var39, var15, var17);
                this.player.onGround = var1.isOnGround();
                this.player.method_3209(var39, var15, var17);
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
                    LOGGER.warn(this.player.getTranslationKey() + " moved wrongly!");
                }

                this.player.updatePositionAndAngles(var5, var7, var9, var11, var12);
                boolean var32 = var2.doesBoxCollide(this.player, this.player.boundingBox.method_591().increment(var27, var27, var27)).isEmpty();
                if (var28 && (var31 || !var32) && !this.player.isSleeping()) {
                    this.requestTeleport(this.requestedTeleportPosX, this.requestedTeleportPosY, this.requestedTeleportPosZ, var11, var12);
                    return;
                }

                Box var33 = this.player.boundingBox.method_591().expand(var27, var27, var27).stretch(0.0, -0.55, 0.0);
                if (this.server.isFlightEnabled() || this.player.interactionManager.isCreative() || var2.isBoxNotEmpty(var33)) {
                    this.field_8932 = 0;
                } else if (var29 >= -0.03125) {
                    this.field_8932++;
                    if (this.field_8932 > 80) {
                        LOGGER.warn(this.player.getTranslationKey() + " was kicked for floating too long!");
                        this.disconnect("Flying is not enabled on this server");
                        return;
                    }
                }

                this.player.onGround = var1.isOnGround();
                this.server.getPlayerManager().method_2003(this.player);
                this.player.handleFall(this.player.y - var34, var1.isOnGround());
            } else if (this.lastTickMovePacketsCount % 20 == 0) {
                this.requestTeleport(this.requestedTeleportPosX, this.requestedTeleportPosY, this.requestedTeleportPosZ, this.player.yaw, this.player.pitch);
            }
        }
    }

    public void requestTeleport(double var1, double var3, double var5, float var7, float var8) {
        this.field_8944 = false;
        this.requestedTeleportPosX = var1;
        this.requestedTeleportPosY = var3;
        this.requestedTeleportPosZ = var5;
        this.player.updatePositionAndAngles(var1, var3, var5, var7, var8);
        this.player.networkHandler.sendPacket(new PlayerPositionLookS2CPacket(var1, var3 + 1.62F, var5, var7, var8, false));
    }

    @Override
    public void onPlayerAction(PlayerActionC2SPacket var1) {
        ServerWorld var2 = this.server.getWorld(this.player.dimension);
        this.player.updateLastActionTime();
        if (var1.method_8018() == 4) {
            this.player.dropSelectedItem(false);
        } else if (var1.method_8018() == 3) {
            this.player.dropSelectedItem(true);
        } else if (var1.method_8018() == 5) {
            this.player.stopUsingItem();
        } else {
            boolean var3 = false;
            if (var1.method_8018() == 0) {
                var3 = true;
            }

            if (var1.method_8018() == 1) {
                var3 = true;
            }

            if (var1.method_8018() == 2) {
                var3 = true;
            }

            int var4 = var1.method_8014();
            int var5 = var1.method_8015();
            int var6 = var1.method_8016();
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

            if (var1.method_8018() == 0) {
                if (!this.server.method_5385(var2, var4, var5, var6, this.player)) {
                    this.player.interactionManager.method_2167(var4, var5, var6, var1.method_8017());
                } else {
                    this.player.networkHandler.sendPacket(new BlockUpdateS2CPacket(var4, var5, var6, var2));
                }
            } else if (var1.method_8018() == 2) {
                this.player.interactionManager.method_2166(var4, var5, var6);
                if (var2.getBlock(var4, var5, var6).getMaterial() != Material.AIR) {
                    this.player.networkHandler.sendPacket(new BlockUpdateS2CPacket(var4, var5, var6, var2));
                }
            } else if (var1.method_8018() == 1) {
                this.player.interactionManager.method_2175(var4, var5, var6);
                if (var2.getBlock(var4, var5, var6).getMaterial() != Material.AIR) {
                    this.player.networkHandler.sendPacket(new BlockUpdateS2CPacket(var4, var5, var6, var2));
                }
            }
        }
    }

    @Override
    public void onPlayerInteractBlock(PlayerInteractBlockC2SPacket var1) {
        ServerWorld var2 = this.server.getWorld(this.player.dimension);
        ItemStack var3 = this.player.inventory.getMainHandStack();
        boolean var4 = false;
        int var5 = var1.method_8038();
        int var6 = var1.method_8039();
        int var7 = var1.method_8040();
        int var8 = var1.getDirectionId();
        this.player.updateLastActionTime();
        if (var1.getDirectionId() == 255) {
            if (var3 == null) {
                return;
            }

            this.player.interactionManager.interactItem(this.player, var2, var3);
        } else if (var1.method_8039() < this.server.getWorldHeight() - 1 || var1.getDirectionId() != 1 && var1.method_8039() < this.server.getWorldHeight()) {
            if (this.field_8944
                && this.player.squaredDistanceTo(var5 + 0.5, var6 + 0.5, var7 + 0.5) < 64.0
                && !this.server.method_5385(var2, var5, var6, var7, this.player)) {
                this.player
                    .interactionManager
                    .method_2170(this.player, var2, var3, var5, var6, var7, var8, var1.getDistanceX(), var1.getDistanceY(), var1.getDistanceZ());
            }

            var4 = true;
        } else {
            TranslatableText var9 = new TranslatableText("build.tooHigh", this.server.getWorldHeight());
            var9.getStyle().setFormatting(Formatting.RED);
            this.player.networkHandler.sendPacket(new ChatMessageS2CPacket(var9));
            var4 = true;
        }

        if (var4) {
            this.player.networkHandler.sendPacket(new BlockUpdateS2CPacket(var5, var6, var7, var2));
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

            this.player.networkHandler.sendPacket(new BlockUpdateS2CPacket(var5, var6, var7, var2));
        }

        var3 = this.player.inventory.getMainHandStack();
        if (var3 != null && var3.count == 0) {
            this.player.inventory.main[this.player.inventory.selectedSlot] = null;
            var3 = null;
        }

        if (var3 == null || var3.getMaxUseTime() == 0) {
            this.player.skipPacketSlotUpdates = true;
            this.player.inventory.main[this.player.inventory.selectedSlot] = ItemStack.copyOf(this.player.inventory.main[this.player.inventory.selectedSlot]);
            Slot var11 = this.player.openScreenHandler.getSlot(this.player.inventory, this.player.inventory.selectedSlot);
            this.player.openScreenHandler.sendContentUpdates();
            this.player.skipPacketSlotUpdates = false;
            if (!ItemStack.equalsAll(this.player.inventory.getMainHandStack(), var1.getStack())) {
                this.sendPacket(new ScreenHandlerSlotUpdateS2CPacket(this.player.openScreenHandler.syncId, var11.id, this.player.inventory.getMainHandStack()));
            }
        }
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
            var4.add("Packet class", new PacketClassProvider(this, var1));
            throw new CrashException(var6);
        }
    }

    @Override
    public void onUpdateSelectedSlot(UpdateSelectedSlotC2SPacket var1) {
        if (var1.getSelectedSlot() >= 0 && var1.getSelectedSlot() < PlayerInventory.getHotbarSize()) {
            this.player.inventory.selectedSlot = var1.getSelectedSlot();
            this.player.updateLastActionTime();
        } else {
            LOGGER.warn(this.player.getTranslationKey() + " tried to set an invalid carried item");
        }
    }

    @Override
    public void onChatMessage(ChatMessageC2SPacket var1) {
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
        this.player.updateLastActionTime();
        if (var1.method_7949() == 1) {
            this.player.swingHand();
        }
    }

    @Override
    public void onClientCommand(ClientCommandC2SPacket var1) {
        this.player.updateLastActionTime();
        if (var1.method_8020() == 1) {
            this.player.setSneaking(true);
        } else if (var1.method_8020() == 2) {
            this.player.setSneaking(false);
        } else if (var1.method_8020() == 4) {
            this.player.setSprinting(true);
        } else if (var1.method_8020() == 5) {
            this.player.setSprinting(false);
        } else if (var1.method_8020() == 3) {
            this.player.awaken(false, true, true);
            this.field_8944 = false;
        } else if (var1.method_8020() == 6) {
            if (this.player.vehicle != null && this.player.vehicle instanceof HorseBaseEntity) {
                ((HorseBaseEntity)this.player.vehicle).method_6299(var1.getMountJumpHeight());
            }
        } else if (var1.method_8020() == 7 && this.player.vehicle != null && this.player.vehicle instanceof HorseBaseEntity) {
            ((HorseBaseEntity)this.player.vehicle).openInventory(this.player);
        }
    }

    @Override
    public void onPlayerInteractEntity(PlayerInteractEntityC2SPacket var1) {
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
        this.player.closeOpenedScreenHandler();
    }

    @Override
    public void onClickWindow(ClickWindowC2SPacket var1) {
        this.player.updateLastActionTime();
        if (this.player.openScreenHandler.syncId == var1.getSyncId() && this.player.openScreenHandler.isNotRestricted(this.player)) {
            ItemStack var2 = this.player.openScreenHandler.onSlotClick(var1.getSlot(), var1.getButton(), var1.getActionType(), this.player);
            if (ItemStack.equalsAll(var1.getSelectedStack(), var2)) {
                this.player.networkHandler.sendPacket(new ConfirmGuiActionS2CPacket(var1.getSyncId(), var1.getTransactionId(), true));
                this.player.skipPacketSlotUpdates = true;
                this.player.openScreenHandler.sendContentUpdates();
                this.player.method_2158();
                this.player.skipPacketSlotUpdates = false;
            } else {
                this.transactions.set(this.player.openScreenHandler.syncId, var1.getTransactionId());
                this.player.networkHandler.sendPacket(new ConfirmGuiActionS2CPacket(var1.getSyncId(), var1.getTransactionId(), false));
                this.player.openScreenHandler.setPlayerRestriction(this.player, false);
                ArrayList var3 = new ArrayList();

                for (int var4 = 0; var4 < this.player.openScreenHandler.slots.size(); var4++) {
                    var3.add(((Slot)this.player.openScreenHandler.slots.get(var4)).getStack());
                }

                this.player.updateScreenHandler(this.player.openScreenHandler, var3);
            }
        }
    }

    @Override
    public void onButtonClick(ButtonClickC2SPacket var1) {
        this.player.updateLastActionTime();
        if (this.player.openScreenHandler.syncId == var1.getSyncId() && this.player.openScreenHandler.isNotRestricted(this.player)) {
            this.player.openScreenHandler.onButtonClick(this.player, var1.getButtonId());
            this.player.openScreenHandler.sendContentUpdates();
        }
    }

    @Override
    public void onCreativeInventoryAction(CreativeInventoryActionC2SPacket var1) {
        if (this.player.interactionManager.isCreative()) {
            boolean var2 = var1.getSlot() < 0;
            ItemStack var3 = var1.getItemStack();
            boolean var4 = var1.getSlot() >= 1 && var1.getSlot() < 36 + PlayerInventory.getHotbarSize();
            boolean var5 = var3 == null || var3.getItem() != null;
            boolean var6 = var3 == null || var3.getData() >= 0 && var3.count <= 64 && var3.count > 0;
            if (var4 && var5 && var6) {
                if (var3 == null) {
                    this.player.playerScreenHandler.setStackInSlot(var1.getSlot(), null);
                } else {
                    this.player.playerScreenHandler.setStackInSlot(var1.getSlot(), var3);
                }

                this.player.playerScreenHandler.setPlayerRestriction(this.player, true);
            } else if (var2 && var5 && var6 && this.creativeItemDropThreshold < 200) {
                this.creativeItemDropThreshold += 20;
                ItemEntity var7 = this.player.dropItem(var3, true);
                if (var7 != null) {
                    var7.method_3058();
                }
            }
        }
    }

    @Override
    public void onConfirmTransaction(ConfirmGuiActionC2SPacket var1) {
        Short var2 = (Short)this.transactions.get(this.player.openScreenHandler.syncId);
        if (var2 != null
            && var1.getSyncId() == var2
            && this.player.openScreenHandler.syncId == var1.getWindowId()
            && !this.player.openScreenHandler.isNotRestricted(this.player)) {
            this.player.openScreenHandler.setPlayerRestriction(this.player, true);
        }
    }

    @Override
    public void onSignUpdate(UpdateSignC2SPacket var1) {
        this.player.updateLastActionTime();
        ServerWorld var2 = this.server.getWorld(this.player.dimension);
        if (var2.isPosLoaded(var1.method_8033(), var1.method_8034(), var1.method_8035())) {
            BlockEntity var3 = var2.getBlockEntity(var1.method_8033(), var1.method_8034(), var1.method_8035());
            if (var3 instanceof SignBlockEntity) {
                SignBlockEntity var4 = (SignBlockEntity)var3;
                if (!var4.isEditable() || var4.getEditor() != this.player) {
                    this.server.warn("Player " + this.player.getTranslationKey() + " just tried to change non-editable sign");
                    return;
                }
            }

            for (int var8 = 0; var8 < 4; var8++) {
                boolean var5 = true;
                if (var1.method_8036()[var8].length() > 15) {
                    var5 = false;
                } else {
                    for (int var6 = 0; var6 < var1.method_8036()[var8].length(); var6++) {
                        if (!SharedConstants.isValidChar(var1.method_8036()[var8].charAt(var6))) {
                            var5 = false;
                        }
                    }
                }

                if (!var5) {
                    var1.method_8036()[var8] = "!?";
                }
            }

            if (var3 instanceof SignBlockEntity) {
                int var9 = var1.method_8033();
                int var10 = var1.method_8034();
                int var11 = var1.method_8035();
                SignBlockEntity var7 = (SignBlockEntity)var3;
                System.arraycopy(var1.method_8036(), 0, var7.field_560, 0, 4);
                var7.markDirty();
                var2.method_3709(var9, var10, var11);
            }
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
        this.player.abilities.flying = var1.isFlying() && this.player.abilities.allowFlying;
    }

    @Override
    public void onRequestCommandCompletions(RequestCommandCompletionsC2SPacket var1) {
        ArrayList var2 = Lists.newArrayList();

        for (String var4 : this.server.method_2998(this.player, var1.getPartialCommand())) {
            var2.add(var4);
        }

        this.player.networkHandler.sendPacket(new CommandSuggestionsS2CPacket(var2.toArray(new String[var2.size()])));
    }

    @Override
    public void onClientSettings(ClientSettingsC2SPacket var1) {
        this.player.method_2150(var1);
    }

    @Override
    public void onCustomPayload(CustomPayloadC2SPacket var1) {
        if ("MC|BEdit".equals(var1.getChannel())) {
            PacketByteBuf var44 = new PacketByteBuf(Unpooled.wrappedBuffer(var1.method_7981()));

            try {
                ItemStack var49 = var44.readItemStack();
                if (var49 == null) {
                    return;
                }

                if (!WritableBookItem.isValid(var49.getNbt())) {
                    throw new IOException("Invalid book tag!");
                }

                ItemStack var53 = this.player.inventory.getMainHandStack();
                if (var53 != null) {
                    if (var49.getItem() == Items.WRITABLE_BOOK && var49.getItem() == var53.getItem()) {
                        var53.putSubNbt("pages", var49.getNbt().getList("pages", 8));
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
            PacketByteBuf var43 = new PacketByteBuf(Unpooled.wrappedBuffer(var1.method_7981()));

            try {
                ItemStack var48 = var43.readItemStack();
                if (var48 == null) {
                    return;
                }

                if (!WrittenBookItem.isValid(var48.getNbt())) {
                    throw new IOException("Invalid book tag!");
                }

                ItemStack var52 = this.player.inventory.getMainHandStack();
                if (var52 != null) {
                    if (var48.getItem() == Items.WRITTEN_BOOK && var52.getItem() == Items.WRITABLE_BOOK) {
                        var52.putSubNbt("author", new NbtString(this.player.getTranslationKey()));
                        var52.putSubNbt("title", new NbtString(var48.getNbt().getString("title")));
                        var52.putSubNbt("pages", var48.getNbt().getList("pages", 8));
                        var52.setItem(Items.WRITTEN_BOOK);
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
                DataInputStream var2 = new DataInputStream(new ByteArrayInputStream(var1.method_7981()));
                int var3 = var2.readInt();
                ScreenHandler var4 = this.player.openScreenHandler;
                if (var4 instanceof VillagerScreenHandler) {
                    ((VillagerScreenHandler)var4).setRecipeIndex(var3);
                }
            } catch (Exception var35) {
                LOGGER.error("Couldn't select trade", var35);
            }
        } else if ("MC|AdvCdm".equals(var1.getChannel())) {
            if (!this.server.areCommandBlocksEnabled()) {
                this.player.sendMessage(new TranslatableText("advMode.notEnabled"));
            } else if (this.player.canUseCommand(2, "") && this.player.abilities.creativeMode) {
                PacketByteBuf var40 = new PacketByteBuf(Unpooled.wrappedBuffer(var1.method_7981()));

                try {
                    byte var45 = var40.readByte();
                    CommandBlockExecutor var50 = null;
                    if (var45 == 0) {
                        BlockEntity var5 = this.player.world.getBlockEntity(var40.readInt(), var40.readInt(), var40.readInt());
                        if (var5 instanceof CommandBlockBlockEntity) {
                            var50 = ((CommandBlockBlockEntity)var5).getCommandExecutor();
                        }
                    } else if (var45 == 1) {
                        Entity var54 = this.player.world.getEntityById(var40.readInt());
                        if (var54 instanceof CommandBlockMinecartEntity) {
                            var50 = ((CommandBlockMinecartEntity)var54).getCommandExecutor();
                        }
                    }

                    String var55 = var40.readString(var40.readableBytes());
                    if (var50 != null) {
                        var50.setCommand(var55);
                        var50.markDirty();
                        this.player.sendMessage(new TranslatableText("advMode.setCommand.success", var55));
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
                    DataInputStream var41 = new DataInputStream(new ByteArrayInputStream(var1.method_7981()));
                    int var46 = var41.readInt();
                    int var51 = var41.readInt();
                    BeaconScreenHandler var56 = (BeaconScreenHandler)this.player.openScreenHandler;
                    Slot var6 = var56.getSlot(0);
                    if (var6.hasStack()) {
                        var6.takeStack(1);
                        BeaconBlockEntity var7 = var56.method_4590();
                        var7.setPrimary(var46);
                        var7.setSecondary(var51);
                        var7.markDirty();
                    }
                } catch (Exception var32) {
                    LOGGER.error("Couldn't set beacon", var32);
                }
            }
        } else if ("MC|ItemName".equals(var1.getChannel()) && this.player.openScreenHandler instanceof AnvilScreenHandler) {
            AnvilScreenHandler var42 = (AnvilScreenHandler)this.player.openScreenHandler;
            if (var1.method_7981() != null && var1.method_7981().length >= 1) {
                String var47 = SharedConstants.stripInvalidChars(new String(var1.method_7981(), Charsets.UTF_8));
                if (var47.length() <= 30) {
                    var42.rename(var47);
                }
            } else {
                var42.rename("");
            }
        }
    }

    @Override
    public void switchNetworkState(NetworkState var1, NetworkState var2) {
        if (var2 != NetworkState.PLAY) {
            throw new IllegalStateException("Unexpected change in protocol!");
        }
    }
}

