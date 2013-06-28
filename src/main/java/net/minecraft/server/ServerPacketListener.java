package net.minecraft.server;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.WritableBookItem;
import net.minecraft.item.WrittenBookItem;
import net.minecraft.nbt.NbtString;
import net.minecraft.network.Connection;
import net.minecraft.network.Packet;
import net.minecraft.network.class_1689;
import net.minecraft.network.class_645;
import net.minecraft.network.class_651;
import net.minecraft.network.class_654;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.c2s.play.ButtonClickC2SPacket;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.CreativeInventoryActionC2SPacket;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerPositionLookC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatSuggestionS2CPacket;
import net.minecraft.network.packet.s2c.play.CloseHandledScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.KeepAliveS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.SignUpdateS2CPacket;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.BeaconScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.VillagerScreenHandler;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.ChatMessage;
import net.minecraft.util.Formatting;
import net.minecraft.util.SharedConstants;
import net.minecraft.util.collection.IntObjectStorage;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.crash.provider.PacketClassProvider;
import net.minecraft.util.crash.provider.PacketIDProvider;
import net.minecraft.util.math.Box;
import org.apache.commons.lang3.StringUtils;

public class ServerPacketListener extends PacketListener {
    public final Connection connection;
    private final MinecraftServer server;
    public boolean field_2895;
    public ServerPlayerEntity player;
    private int ticks;
    private int floatingTicks;
    private boolean hasMoved;
    private int keepAliveId;
    private long lastKeepAliveTime;
    private static Random RANDOM = new Random();
    private long lastKeepAliveTick;
    private int messageCooldown;
    private int creativeItemDropThreshold;
    private double lastTickX;
    private double lastTickY;
    private double lastTickZ;
    private boolean field_2910 = true;
    private IntObjectStorage storage = new IntObjectStorage();

    public ServerPacketListener(MinecraftServer var1, Connection var2, ServerPlayerEntity var3) {
        this.server = var1;
        this.connection = var2;
        var2.setPacketListener(this);
        this.player = var3;
        var3.field_2823 = this;
    }

    public void tick() {
        this.hasMoved = false;
        this.ticks++;
        this.server.profiler.push("packetflow");
        this.connection.applyQueuedPackets();
        this.server.profiler.swap("keepAlive");
        if (this.ticks - this.lastKeepAliveTick > 20L) {
            this.lastKeepAliveTick = this.ticks;
            this.lastKeepAliveTime = System.nanoTime() / 1000000L;
            this.keepAliveId = RANDOM.nextInt();
            this.sendPacket(new KeepAliveS2CPacket(this.keepAliveId));
        }

        if (this.messageCooldown > 0) {
            this.messageCooldown--;
        }

        if (this.creativeItemDropThreshold > 0) {
            this.creativeItemDropThreshold--;
        }

        this.server.profiler.swap("playerTick");
        this.server.profiler.pop();
    }

    public void disconnect(String var1) {
        if (!this.field_2895) {
            this.player.method_2160();
            this.sendPacket(new DisconnectS2CPacket(var1));
            this.connection.scheduleDisconnect();
            this.server
                .getPlayerManager()
                .method_6061(ChatMessage.createTranslateMessage("multiplayer.player.left", this.player.getLocalizationKey()).setColor(Formatting.YELLOW));
            this.server.getPlayerManager().remove(this.player);
            this.field_2895 = true;
        }
    }

    @Override
    public void onPlayerInput(class_1689 var1) {
        this.player.setVehicleInput(var1.getSideways(), var1.getForward(), var1.isJumping(), var1.isSneaking());
    }

    @Override
    public void onPlayerMove(PlayerMoveC2SPacket var1) {
        ServerWorld var2 = this.server.getWorld(this.player.dimension);
        this.hasMoved = true;
        if (!this.player.killedEnderdragon) {
            if (!this.field_2910) {
                double var3 = var1.collisionY - this.lastTickY;
                if (var1.x == this.lastTickX && var3 * var3 < 0.01 && var1.z == this.lastTickZ) {
                    this.field_2910 = true;
                }
            }

            if (this.field_2910) {
                if (this.player.vehicle != null) {
                    float var35 = this.player.yaw;
                    float var4 = this.player.pitch;
                    this.player.vehicle.updatePassengerPosition();
                    double var36 = this.player.x;
                    double var37 = this.player.y;
                    double var38 = this.player.z;
                    double var39 = 0.0;
                    double var42 = 0.0;
                    if (var1.changeLook) {
                        var35 = var1.yaw;
                        var4 = var1.pitch;
                    }

                    if (var1.changePosition && var1.collisionY == -999.0 && var1.y == -999.0) {
                        if (Math.abs(var1.x) > 1.0 || Math.abs(var1.z) > 1.0) {
                            System.err.println(this.player.getUsername() + " was caught trying to crash the server with an invalid position.");
                            this.disconnect("Nope!");
                            return;
                        }

                        var39 = var1.x;
                        var42 = var1.z;
                    }

                    this.player.onGround = var1.onGround;
                    this.player.tickPlayer();
                    this.player.move(var39, 0.0, var42);
                    this.player.updatePositionAndAngles(var36, var37, var38, var35, var4);
                    this.player.velocityX = var39;
                    this.player.velocityZ = var42;
                    if (this.player.vehicle != null) {
                        var2.method_22499(this.player.vehicle, true);
                    }

                    if (this.player.vehicle != null) {
                        this.player.vehicle.updatePassengerPosition();
                    }

                    this.server.getPlayerManager().method_2003(this.player);
                    if (this.field_2910) {
                        this.lastTickX = this.player.x;
                        this.lastTickY = this.player.y;
                        this.lastTickZ = this.player.z;
                    }

                    var2.checkChunk(this.player);
                    return;
                }

                if (this.player.isSleeping()) {
                    this.player.tickPlayer();
                    this.player.updatePositionAndAngles(this.lastTickX, this.lastTickY, this.lastTickZ, this.player.yaw, this.player.pitch);
                    var2.checkChunk(this.player);
                    return;
                }

                double var34 = this.player.y;
                this.lastTickX = this.player.x;
                this.lastTickY = this.player.y;
                this.lastTickZ = this.player.z;
                double var5 = this.player.x;
                double var7 = this.player.y;
                double var9 = this.player.z;
                float var11 = this.player.yaw;
                float var12 = this.player.pitch;
                if (var1.changePosition && var1.collisionY == -999.0 && var1.y == -999.0) {
                    var1.changePosition = false;
                }

                if (var1.changePosition) {
                    var5 = var1.x;
                    var7 = var1.collisionY;
                    var9 = var1.z;
                    double var13 = var1.y - var1.collisionY;
                    if (!this.player.isSleeping() && (var13 > 1.65 || var13 < 0.1)) {
                        this.disconnect("Illegal stance");
                        this.server.getLogManager().warn(this.player.getUsername() + " had an illegal stance: " + var13);
                        return;
                    }

                    if (Math.abs(var1.x) > 3.2E7 || Math.abs(var1.z) > 3.2E7) {
                        this.disconnect("Illegal position");
                        return;
                    }
                }

                if (var1.changeLook) {
                    var11 = var1.yaw;
                    var12 = var1.pitch;
                }

                this.player.tickPlayer();
                this.player.field_3214 = 0.0F;
                this.player.updatePositionAndAngles(this.lastTickX, this.lastTickY, this.lastTickZ, var11, var12);
                if (!this.field_2910) {
                    return;
                }

                double var40 = var5 - this.player.x;
                double var15 = var7 - this.player.y;
                double var17 = var9 - this.player.z;
                double var19 = Math.min(Math.abs(var40), Math.abs(this.player.velocityX));
                double var21 = Math.min(Math.abs(var15), Math.abs(this.player.velocityY));
                double var23 = Math.min(Math.abs(var17), Math.abs(this.player.velocityZ));
                double var25 = var19 * var19 + var21 * var21 + var23 * var23;
                if (var25 > 100.0 && (!this.server.isSinglePlayer() || !this.server.getUserName().equals(this.player.getUsername()))) {
                    this.server
                        .getLogManager()
                        .warn(
                            this.player.getUsername()
                                + " moved too quickly! "
                                + var40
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
                    this.requestTeleport(this.lastTickX, this.lastTickY, this.lastTickZ, this.player.yaw, this.player.pitch);
                    return;
                }

                float var27 = 0.0625F;
                boolean var28 = var2.doesBoxCollide(this.player, this.player.boundingBox.method_591().increment(var27, var27, var27)).isEmpty();
                if (this.player.onGround && !var1.onGround && var15 > 0.0) {
                    this.player.addExhaustion(0.2F);
                }

                this.player.move(var40, var15, var17);
                this.player.onGround = var1.onGround;
                this.player.method_3209(var40, var15, var17);
                double var29 = var15;
                var40 = var5 - this.player.x;
                var15 = var7 - this.player.y;
                if (var15 > -0.5 || var15 < 0.5) {
                    var15 = 0.0;
                }

                var17 = var9 - this.player.z;
                var25 = var40 * var40 + var15 * var15 + var17 * var17;
                boolean var31 = false;
                if (var25 > 0.0625 && !this.player.isSleeping() && !this.player.interactionManager.isCreative()) {
                    var31 = true;
                    this.server.getLogManager().warn(this.player.getUsername() + " moved wrongly!");
                }

                this.player.updatePositionAndAngles(var5, var7, var9, var11, var12);
                boolean var32 = var2.doesBoxCollide(this.player, this.player.boundingBox.method_591().increment(var27, var27, var27)).isEmpty();
                if (var28 && (var31 || !var32) && !this.player.isSleeping()) {
                    this.requestTeleport(this.lastTickX, this.lastTickY, this.lastTickZ, var11, var12);
                    return;
                }

                Box var33 = this.player.boundingBox.method_591().expand(var27, var27, var27).stretch(0.0, -0.55, 0.0);
                if (this.server.isFlightEnabled() || this.player.interactionManager.isCreative() || var2.isBoxNotEmpty(var33)) {
                    this.floatingTicks = 0;
                } else if (var29 >= -0.03125) {
                    this.floatingTicks++;
                    if (this.floatingTicks > 80) {
                        this.server.getLogManager().warn(this.player.getUsername() + " was kicked for floating too long!");
                        this.disconnect("Flying is not enabled on this server");
                        return;
                    }
                }

                this.player.onGround = var1.onGround;
                this.server.getPlayerManager().method_2003(this.player);
                this.player.handleFall(this.player.y - var34, var1.onGround);
            } else if (this.ticks % 20 == 0) {
                this.requestTeleport(this.lastTickX, this.lastTickY, this.lastTickZ, this.player.yaw, this.player.pitch);
            }
        }
    }

    public void requestTeleport(double var1, double var3, double var5, float var7, float var8) {
        this.field_2910 = false;
        this.lastTickX = var1;
        this.lastTickY = var3;
        this.lastTickZ = var5;
        this.player.updatePositionAndAngles(var1, var3, var5, var7, var8);
        this.player.field_2823.sendPacket(new PlayerPositionLookC2SPacket(var1, var3 + 1.62F, var3, var5, var7, var8, false));
    }

    @Override
    public void onPlayerAction(PlayerActionC2SPacket var1) {
        ServerWorld var2 = this.server.getWorld(this.player.dimension);
        if (var1.action == 4) {
            this.player.dropSelectedItem(false);
        } else if (var1.action == 3) {
            this.player.dropSelectedItem(true);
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
                if (!this.server.method_5385(var2, var4, var5, var6, this.player)) {
                    this.player.interactionManager.method_2167(var4, var5, var6, var1.side);
                } else {
                    this.player.field_2823.sendPacket(new BlockUpdateS2CPacket(var4, var5, var6, var2));
                }
            } else if (var1.action == 2) {
                this.player.interactionManager.method_2166(var4, var5, var6);
                if (var2.getBlock(var4, var5, var6) != 0) {
                    this.player.field_2823.sendPacket(new BlockUpdateS2CPacket(var4, var5, var6, var2));
                }
            } else if (var1.action == 1) {
                this.player.interactionManager.method_2175(var4, var5, var6);
                if (var2.getBlock(var4, var5, var6) != 0) {
                    this.player.field_2823.sendPacket(new BlockUpdateS2CPacket(var4, var5, var6, var2));
                }
            }
        }
    }

    @Override
    public void onPlayerInteractBlock(PlayerInteractBlockC2SPacket var1) {
        ServerWorld var2 = this.server.getWorld(this.player.dimension);
        ItemStack var3 = this.player.inventory.getMainHandStack();
        boolean var4 = false;
        int var5 = var1.getX();
        int var6 = var1.getY();
        int var7 = var1.getZ();
        int var8 = var1.getSide();
        if (var1.getSide() == 255) {
            if (var3 == null) {
                return;
            }

            this.player.interactionManager.interactItem(this.player, var2, var3);
        } else if (var1.getY() < this.server.getWorldHeight() - 1 || var1.getSide() != 1 && var1.getY() < this.server.getWorldHeight()) {
            if (this.field_2910
                && this.player.squaredDistanceTo(var5 + 0.5, var6 + 0.5, var7 + 0.5) < 64.0
                && !this.server.method_5385(var2, var5, var6, var7, this.player)) {
                this.player
                    .interactionManager
                    .method_2170(this.player, var2, var3, var5, var6, var7, var8, var1.method_1949(), var1.method_1950(), var1.method_1951());
            }

            var4 = true;
        } else {
            this.player
                .field_2823
                .sendPacket(
                    new ChatMessageS2CPacket(ChatMessage.createTranslateMessage("build.tooHigh", this.server.getWorldHeight()).setColor(Formatting.RED))
                );
            var4 = true;
        }

        if (var4) {
            this.player.field_2823.sendPacket(new BlockUpdateS2CPacket(var5, var6, var7, var2));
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

            this.player.field_2823.sendPacket(new BlockUpdateS2CPacket(var5, var6, var7, var2));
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
    public void onDisconnected(String var1, Object[] var2) {
        this.server.getLogManager().info(this.player.getUsername() + " lost connection: " + var1);
        this.server
            .getPlayerManager()
            .method_6061(ChatMessage.createTranslateMessage("multiplayer.player.left", this.player.getLocalizationKey()).setColor(Formatting.YELLOW));
        this.server.getPlayerManager().remove(this.player);
        this.field_2895 = true;
        if (this.server.isSinglePlayer() && this.player.getUsername().equals(this.server.getUserName())) {
            this.server.getLogManager().info("Stopping singleplayer server as player logged out");
            this.server.stopRunning();
        }
    }

    @Override
    public void onPacketError(Packet var1) {
        this.server.getLogManager().warn(this.getClass() + " wasn't prepared to deal with a " + var1.getClass());
        this.disconnect("Protocol error, unexpected packet");
    }

    public void sendPacket(Packet var1) {
        if (var1 instanceof ChatMessageS2CPacket) {
            ChatMessageS2CPacket var2 = (ChatMessageS2CPacket)var1;
            int var3 = this.player.getChatFilterLevel();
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
            CrashReport var6 = CrashReport.create(var5, "Sending packet");
            CrashReportSection var4 = var6.addElement("Packet being sent");
            var4.add("Packet ID", new PacketIDProvider(this, var1));
            var4.add("Packet class", new PacketClassProvider(this, var1));
            throw new CrashException(var6);
        }
    }

    @Override
    public void onUpdateSelectedSlot(UpdateSelectedSlotC2SPacket var1) {
        if (var1.slot >= 0 && var1.slot < PlayerInventory.getHotbarSize()) {
            this.player.inventory.selectedSlot = var1.slot;
        } else {
            this.server.getLogManager().warn(this.player.getUsername() + " tried to set an invalid carried item");
        }
    }

    @Override
    public void onChatMessage(ChatMessageS2CPacket var1) {
        if (this.player.getChatFilterLevel() == 2) {
            this.sendPacket(new ChatMessageS2CPacket(ChatMessage.createTranslateMessage("chat.cannotSend").setColor(Formatting.RED)));
        } else {
            String var2 = var1.message;
            if (var2.length() > 100) {
                this.disconnect("Chat message too long");
            } else {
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
                    if (this.player.getChatFilterLevel() == 1) {
                        this.sendPacket(new ChatMessageS2CPacket(ChatMessage.createTranslateMessage("chat.cannotSend").setColor(Formatting.RED)));
                        return;
                    }

                    ChatMessage var5 = ChatMessage.createTranslateMessage("chat.type.text", this.player.getLocalizationKey(), var2);
                    this.server.getPlayerManager().method_6062(var5, false);
                }

                this.messageCooldown += 20;
                if (this.messageCooldown > 200 && !this.server.getPlayerManager().canCheat(this.player.getUsername())) {
                    this.disconnect("disconnect.spam");
                }
            }
        }
    }

    private void executeCommand(String var1) {
        this.server.getCommandManager().execute(this.player, var1);
    }

    @Override
    public void onEntityAnimation(class_645 var1) {
        if (var1.animationId == 1) {
            this.player.swingHand();
        }
    }

    @Override
    public void onClientCommand(ClientCommandC2SPacket var1) {
        if (var1.command == 1) {
            this.player.setSneaking(true);
        } else if (var1.command == 2) {
            this.player.setSneaking(false);
        } else if (var1.command == 4) {
            this.player.setSprinting(true);
        } else if (var1.command == 5) {
            this.player.setSprinting(false);
        } else if (var1.command == 3) {
            this.player.awaken(false, true, true);
            this.field_2910 = false;
        } else if (var1.command == 6) {
            if (this.player.vehicle != null && this.player.vehicle instanceof HorseBaseEntity) {
                ((HorseBaseEntity)this.player.vehicle).method_6299(var1.field_6707);
            }
        } else if (var1.command == 7 && this.player.vehicle != null && this.player.vehicle instanceof HorseBaseEntity) {
            ((HorseBaseEntity)this.player.vehicle).openInventory(this.player);
        }
    }

    @Override
    public void onDisconnect(DisconnectS2CPacket var1) {
        this.connection.disconnect("disconnect.quitting");
    }

    public int method_2202() {
        return this.connection.getQueuedWorldUpdates();
    }

    @Override
    public void onPlayerInteractEntity(PlayerInteractEntityC2SPacket var1) {
        ServerWorld var2 = this.server.getWorld(this.player.dimension);
        Entity var3 = var2.getEntityById(var1.targetId);
        if (var3 != null) {
            boolean var4 = this.player.canSee(var3);
            double var5 = 36.0;
            if (!var4) {
                var5 = 9.0;
            }

            if (this.player.squaredDistanceTo(var3) < var5) {
                if (var1.type == 0) {
                    this.player.method_3215(var3);
                } else if (var1.type == 1) {
                    this.player.attack(var3);
                }
            }
        }
    }

    @Override
    public void onClientStatus(ClientStatusC2SPacket var1) {
        if (var1.mode == 1) {
            if (this.player.killedEnderdragon) {
                this.player = this.server.getPlayerManager().respawnPlayer(this.player, 0, true);
            } else if (this.player.getServerWorld().getLevelProperties().isHardcore()) {
                if (this.server.isSinglePlayer() && this.player.getUsername().equals(this.server.getUserName())) {
                    this.player.field_2823.disconnect("You have died. Game over, man, it's game over!");
                    this.server.method_2980();
                } else {
                    BanEntry var2 = new BanEntry(this.player.getUsername());
                    var2.setReason("Death in Hardcore");
                    this.server.getPlayerManager().getBannedIps().add(var2);
                    this.player.field_2823.disconnect("You have died. Game over, man, it's game over!");
                }
            } else {
                if (this.player.getHealth() > 0.0F) {
                    return;
                }

                this.player = this.server.getPlayerManager().respawnPlayer(this.player, 0, false);
            }
        }
    }

    @Override
    public boolean method_1918() {
        return true;
    }

    @Override
    public void onPlayerRespawn(PlayerRespawnS2CPacket var1) {
    }

    @Override
    public void onCloseHandledScreen(CloseHandledScreenS2CPacket var1) {
        this.player.closeOpenedScreenHandler();
    }

    @Override
    public void onClickSlot(ClickSlotC2SPacket var1) {
        if (this.player.openScreenHandler.syncId == var1.syncId && this.player.openScreenHandler.isNotRestricted(this.player)) {
            ItemStack var2 = this.player.openScreenHandler.onSlotClick(var1.slot, var1.clickData, var1.actionType, this.player);
            if (ItemStack.equalsAll(var1.stack, var2)) {
                this.player.field_2823.sendPacket(new class_654(var1.syncId, var1.field_2436, true));
                this.player.skipPacketSlotUpdates = true;
                this.player.openScreenHandler.sendContentUpdates();
                this.player.method_2158();
                this.player.skipPacketSlotUpdates = false;
            } else {
                this.storage.set(this.player.openScreenHandler.syncId, var1.field_2436);
                this.player.field_2823.sendPacket(new class_654(var1.syncId, var1.field_2436, false));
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
        if (this.player.openScreenHandler.syncId == var1.syncId && this.player.openScreenHandler.isNotRestricted(this.player)) {
            this.player.openScreenHandler.onButtonClick(this.player, var1.buttonId);
            this.player.openScreenHandler.sendContentUpdates();
        }
    }

    @Override
    public void onCreativeInventoryAction(CreativeInventoryActionC2SPacket var1) {
        if (this.player.interactionManager.isCreative()) {
            boolean var2 = var1.slot < 0;
            ItemStack var3 = var1.stack;
            boolean var4 = var1.slot >= 1 && var1.slot < 36 + PlayerInventory.getHotbarSize();
            boolean var5 = var3 == null || var3.id < Item.ITEMS.length && var3.id >= 0 && Item.ITEMS[var3.id] != null;
            boolean var6 = var3 == null || var3.getData() >= 0 && var3.getData() >= 0 && var3.count <= 64 && var3.count > 0;
            if (var4 && var5 && var6) {
                if (var3 == null) {
                    this.player.playerScreenHandler.setStackInSlot(var1.slot, null);
                } else {
                    this.player.playerScreenHandler.setStackInSlot(var1.slot, var3);
                }

                this.player.playerScreenHandler.setPlayerRestriction(this.player, true);
            } else if (var2 && var5 && var6 && this.creativeItemDropThreshold < 200) {
                this.creativeItemDropThreshold += 20;
                ItemEntity var7 = this.player.dropStack(var3);
                if (var7 != null) {
                    var7.method_3058();
                }
            }
        }
    }

    @Override
    public void method_1863(class_654 var1) {
        Short var2 = (Short)this.storage.get(this.player.openScreenHandler.syncId);
        if (var2 != null
            && var1.field_2429 == var2
            && this.player.openScreenHandler.syncId == var1.field_2428
            && !this.player.openScreenHandler.isNotRestricted(this.player)) {
            this.player.openScreenHandler.setPlayerRestriction(this.player, true);
        }
    }

    @Override
    public void onSignUpdate(SignUpdateS2CPacket var1) {
        ServerWorld var2 = this.server.getWorld(this.player.dimension);
        if (var2.isPosLoaded(var1.x, var1.y, var1.z)) {
            BlockEntity var3 = var2.getBlockEntity(var1.x, var1.y, var1.z);
            if (var3 instanceof SignBlockEntity) {
                SignBlockEntity var4 = (SignBlockEntity)var3;
                if (!var4.isEditable()) {
                    this.server.warn("Player " + this.player.getUsername() + " just tried to change non-editable sign");
                    return;
                }
            }

            for (int var8 = 0; var8 < 4; var8++) {
                boolean var5 = true;
                if (var1.text[var8].length() > 15) {
                    var5 = false;
                } else {
                    for (int var6 = 0; var6 < var1.text[var8].length(); var6++) {
                        if (SharedConstants.FONT_CHARS.indexOf(var1.text[var8].charAt(var6)) < 0) {
                            var5 = false;
                        }
                    }
                }

                if (!var5) {
                    var1.text[var8] = "!?";
                }
            }

            if (var3 instanceof SignBlockEntity) {
                int var9 = var1.x;
                int var10 = var1.y;
                int var11 = var1.z;
                SignBlockEntity var7 = (SignBlockEntity)var3;
                System.arraycopy(var1.text, 0, var7.field_560, 0, 4);
                var7.markDirty();
                var2.method_3709(var9, var10, var11);
            }
        }
    }

    @Override
    public void onKeepAlive(KeepAliveS2CPacket var1) {
        if (var1.id == this.keepAliveId) {
            int var2 = (int)(System.nanoTime() / 1000000L - this.lastKeepAliveTime);
            this.player.ping = (this.player.ping * 3 + var2) / 4;
        }
    }

    @Override
    public boolean method_1846() {
        return true;
    }

    @Override
    public void onPlayerAbilities(PlayerAbilitiesS2CPacket var1) {
        this.player.abilities.flying = var1.isFlying() && this.player.abilities.allowFlying;
    }

    @Override
    public void onChatSuggestions(ChatSuggestionS2CPacket var1) {
        StringBuilder var2 = new StringBuilder();

        for (String var4 : this.server.method_2998(this.player, var1.getData())) {
            if (var2.length() > 0) {
                var2.append("\u0000");
            }

            var2.append(var4);
        }

        this.player.field_2823.sendPacket(new ChatSuggestionS2CPacket(var2.toString()));
    }

    @Override
    public void method_1860(class_651 var1) {
        this.player.method_2150(var1);
    }

    @Override
    public void onCustomPayload(CustomPayloadC2SPacket var1) {
        if ("MC|BEdit".equals(var1.channel)) {
            try {
                DataInputStream var2 = new DataInputStream(new ByteArrayInputStream(var1.field_2455));
                ItemStack var3 = Packet.readStack(var2);
                if (!WritableBookItem.method_3466(var3.getNbt())) {
                    throw new IOException("Invalid book tag!");
                }

                ItemStack var4 = this.player.inventory.getMainHandStack();
                if (var3 != null && var3.id == Item.WRITABLE_BOOK.id && var3.id == var4.id) {
                    var4.putSubNbt("pages", var3.getNbt().getList("pages"));
                }
            } catch (Exception var12) {
                var12.printStackTrace();
            }
        } else if ("MC|BSign".equals(var1.channel)) {
            try {
                DataInputStream var13 = new DataInputStream(new ByteArrayInputStream(var1.field_2455));
                ItemStack var18 = Packet.readStack(var13);
                if (!WrittenBookItem.isValid(var18.getNbt())) {
                    throw new IOException("Invalid book tag!");
                }

                ItemStack var23 = this.player.inventory.getMainHandStack();
                if (var18 != null && var18.id == Item.WRITTEN_BOOK.id && var23.id == Item.WRITABLE_BOOK.id) {
                    var23.putSubNbt("author", new NbtString("author", this.player.getUsername()));
                    var23.putSubNbt("title", new NbtString("title", var18.getNbt().getString("title")));
                    var23.putSubNbt("pages", var18.getNbt().getList("pages"));
                    var23.id = Item.WRITTEN_BOOK.id;
                }
            } catch (Exception var11) {
                var11.printStackTrace();
            }
        } else if ("MC|TrSel".equals(var1.channel)) {
            try {
                DataInputStream var14 = new DataInputStream(new ByteArrayInputStream(var1.field_2455));
                int var19 = var14.readInt();
                ScreenHandler var24 = this.player.openScreenHandler;
                if (var24 instanceof VillagerScreenHandler) {
                    ((VillagerScreenHandler)var24).setRecipeIndex(var19);
                }
            } catch (Exception var10) {
                var10.printStackTrace();
            }
        } else if ("MC|AdvCdm".equals(var1.channel)) {
            if (!this.server.areCommandBlocksEnabled()) {
                this.player.method_5505(ChatMessage.createTranslateMessage("advMode.notEnabled"));
            } else if (this.player.canUseCommand(2, "") && this.player.abilities.creativeMode) {
                try {
                    DataInputStream var15 = new DataInputStream(new ByteArrayInputStream(var1.field_2455));
                    int var20 = var15.readInt();
                    int var25 = var15.readInt();
                    int var5 = var15.readInt();
                    String var6 = Packet.readString(var15, 256);
                    BlockEntity var7 = this.player.world.getBlockEntity(var20, var25, var5);
                    if (var7 != null && var7 instanceof CommandBlockBlockEntity) {
                        ((CommandBlockBlockEntity)var7).method_4207(var6);
                        this.player.world.method_3709(var20, var25, var5);
                        this.player.method_5505(ChatMessage.createTranslateMessage("advMode.setCommand.success", var6));
                    }
                } catch (Exception var9) {
                    var9.printStackTrace();
                }
            } else {
                this.player.method_5505(ChatMessage.createTranslateMessage("advMode.notAllowed"));
            }
        } else if ("MC|Beacon".equals(var1.channel)) {
            if (this.player.openScreenHandler instanceof BeaconScreenHandler) {
                try {
                    DataInputStream var16 = new DataInputStream(new ByteArrayInputStream(var1.field_2455));
                    int var21 = var16.readInt();
                    int var26 = var16.readInt();
                    BeaconScreenHandler var27 = (BeaconScreenHandler)this.player.openScreenHandler;
                    Slot var28 = var27.getSlot(0);
                    if (var28.hasStack()) {
                        var28.takeStack(1);
                        BeaconBlockEntity var29 = var27.method_4590();
                        var29.setPrimary(var21);
                        var29.setSecondary(var26);
                        var29.markDirty();
                    }
                } catch (Exception var8) {
                    var8.printStackTrace();
                }
            }
        } else if ("MC|ItemName".equals(var1.channel) && this.player.openScreenHandler instanceof AnvilScreenHandler) {
            AnvilScreenHandler var17 = (AnvilScreenHandler)this.player.openScreenHandler;
            if (var1.field_2455 != null && var1.field_2455.length >= 1) {
                String var22 = SharedConstants.stripInvalidChars(new String(var1.field_2455));
                if (var22.length() <= 30) {
                    var17.rename(var22);
                }
            } else {
                var17.rename("");
            }
        }
    }
}

