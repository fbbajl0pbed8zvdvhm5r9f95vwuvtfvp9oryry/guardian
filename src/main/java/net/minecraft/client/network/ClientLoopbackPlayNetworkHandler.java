package net.minecraft.client.network;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigInteger;
import java.net.InetAddress;
import java.net.Socket;
import java.net.URL;
import java.net.URLEncoder;
import java.security.PublicKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import javax.crypto.SecretKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5110;
import net.minecraft.class_5111;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.DropperBlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_1484;
import net.minecraft.client.class_482;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.CreditsScreen;
import net.minecraft.client.gui.screen.DemoScreen;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.VillagerTradingScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.particle.DamageParticle;
import net.minecraft.client.particle.ItemPickupParticle;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.EndCrystalEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.FireworkRocketEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LightningBoltEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.attribute.ClampedEntityAttribute;
import net.minecraft.entity.data.Merchant;
import net.minecraft.entity.data.Trader;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.LeashKnotEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.entity.player.ControllablePlayerEntity;
import net.minecraft.entity.player.OtherClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.entity.thrown.EggEntity;
import net.minecraft.entity.thrown.EnderPearlEntity;
import net.minecraft.entity.thrown.ExperienceBottleEntity;
import net.minecraft.entity.thrown.EyeOfEnderEntity;
import net.minecraft.entity.thrown.PotionEntity;
import net.minecraft.entity.thrown.SnowballEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.inventory.AnimalInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.network.Connection;
import net.minecraft.network.IntegratedConnection;
import net.minecraft.network.NetworkEncryptionUtils;
import net.minecraft.network.OutboundConnection;
import net.minecraft.network.Packet;
import net.minecraft.network.class_1536;
import net.minecraft.network.class_1539;
import net.minecraft.network.class_640;
import net.minecraft.network.class_642;
import net.minecraft.network.class_645;
import net.minecraft.network.class_654;
import net.minecraft.network.class_691;
import net.minecraft.network.class_716;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.c2s.login.LoginKeyC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.class_665;
import net.minecraft.network.packet.s2c.login.LoginHelloS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockBreakingProgressS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockEventS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatSuggestionS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkBlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.CloseHandledScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.DestroyEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAttachS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAttributesS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityChangeHeadYawS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEquipmentUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPositionChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.ExperienceOrbSpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.network.packet.s2c.play.ItemCollectS2CPacket;
import net.minecraft.network.packet.s2c.play.KeepAliveS2CPacket;
import net.minecraft.network.packet.s2c.play.MapUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.PaintingSpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerSpawnPositionChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerSpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.RemoveEntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardDisplayS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardObjectiveUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardPlayerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerPropertyUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.SignUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.StatisticsS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.class_687;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardCriterion;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardPlayerScore;
import net.minecraft.scoreboard.Team;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.stat.Stats;
import net.minecraft.text.ChatMessage;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.village.TraderOfferList;
import net.minecraft.world.GameMode;
import net.minecraft.world.PersistentStateManager;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.dimension.OverworldDimension;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.level.LevelInfo;
import org.lwjgl.input.Keyboard;

/**
 * Used for connecting to the integrated server.
 */
@Environment(EnvType.CLIENT)
public class ClientLoopbackPlayNetworkHandler extends PacketListener {
    private boolean disconnected;
    private Connection connection;
    public String field_1616;
    private MinecraftClient client;
    private ClientWorld world;
    private boolean positionLookSetup;
    public PersistentStateManager stateManager = new PersistentStateManager(null);
    private Map playerListEntries = new HashMap();
    public List field_1618 = new ArrayList();
    public int field_1619 = 20;
    private Screen loginScreen;
    Random random = new Random();

    public ClientLoopbackPlayNetworkHandler(MinecraftClient var1, String var2, int var3) {
        this.client = var1;
        Socket var4 = new Socket(InetAddress.getByName(var2), var3);
        this.connection = new OutboundConnection(var1.getLogManager(), var4, "Client", this);
    }

    public ClientLoopbackPlayNetworkHandler(MinecraftClient var1, String var2, int var3, Screen var4) {
        this.client = var1;
        this.loginScreen = var4;
        Socket var5 = new Socket(InetAddress.getByName(var2), var3);
        this.connection = new OutboundConnection(var1.getLogManager(), var5, "Client", this);
    }

    public ClientLoopbackPlayNetworkHandler(MinecraftClient var1, IntegratedServer var2) {
        this.client = var1;
        this.connection = new IntegratedConnection(var1.getLogManager(), this);
        var2.getLAN().setConnectionAndUsername((IntegratedConnection)this.connection, var1.getSession().getUsername());
    }

    public void method_1201() {
        if (this.connection != null) {
            this.connection.wakeThreads();
        }

        this.connection = null;
        this.world = null;
    }

    public void method_1203() {
        if (!this.disconnected && this.connection != null) {
            this.connection.applyQueuedPackets();
        }

        if (this.connection != null) {
            this.connection.wakeThreads();
        }
    }

    @Override
    public void onHello(LoginHelloS2CPacket var1) {
        String var2 = var1.getServerId().trim();
        PublicKey var3 = var1.getPublicKey();
        SecretKey var4 = NetworkEncryptionUtils.generateKey();
        if (!"-".equals(var2)) {
            String var5 = new BigInteger(NetworkEncryptionUtils.generateServerId(var2, var3, var4)).toString(16);
            String var6 = this.method_1199(this.client.getSession().getUsername(), this.client.getSession().getSessionId(), var5);
            if (!"ok".equalsIgnoreCase(var6)) {
                this.connection.disconnect("disconnect.loginFailedInfo", var6);
                return;
            }
        }

        this.sendPacket(new LoginKeyC2SPacket(var4, var3, var1.getNonce()));
    }

    private String method_1199(String var1, String var2, String var3) {
        try {
            URL var4 = new URL(
                "http://session.minecraft.net/game/joinserver.jsp?user=" + encode(var1) + "&sessionId=" + encode(var2) + "&serverId=" + encode(var3)
            );
            InputStream var5 = var4.openConnection(this.client.getNetworkProxy()).getInputStream();
            BufferedReader var6 = new BufferedReader(new InputStreamReader(var5));
            String var7 = var6.readLine();
            var6.close();
            return var7;
        } catch (IOException var8) {
            return var8.toString();
        }
    }

    private static String encode(String var0) {
        return URLEncoder.encode(var0, "UTF-8");
    }

    @Override
    public void onKey(LoginKeyC2SPacket var1) {
        this.sendPacket(new ClientStatusC2SPacket(0));
    }

    @Override
    public void onGameJoin(GameJoinS2CPacket var1) {
        this.client.interactionManager = new ClientPlayerInteractionManager(this.client, this);
        this.client.field_3763.method_1730(Stats.SERVERS_JOINED, 1);
        this.world = new ClientWorld(
            this,
            new LevelInfo(0L, var1.gameMode, false, var1.hardcore, var1.levelType),
            var1.dimension,
            var1.difficulty,
            this.client.profiler,
            this.client.getLogManager()
        );
        this.world.isClient = true;
        this.client.connect(this.world);
        this.client.field_3805.dimension = var1.dimension;
        this.client.setScreen(new DownloadingTerrainScreen(this));
        this.client.field_3805.id = var1.entityId;
        this.field_1619 = var1.maxPlayers;
        this.client.interactionManager.setGameMode(var1.gameMode);
        this.client.options.onPlayerModelPartChange();
    }

    @Override
    public void onEntitySpawn(EntitySpawnS2CPacket var1) {
        double var2 = var1.x / 32.0;
        double var4 = var1.y / 32.0;
        double var6 = var1.z / 32.0;
        Entity var8 = null;
        if (var1.type == 10) {
            var8 = AbstractMinecartEntity.method_5410(this.world, var2, var4, var6, var1.ownerId);
        } else if (var1.type == 90) {
            Entity var9 = this.getEntityById(var1.ownerId);
            if (var9 instanceof PlayerEntity) {
                var8 = new FishingBobberEntity(this.world, var2, var4, var6, (PlayerEntity)var9);
            }

            var1.ownerId = 0;
        } else if (var1.type == 60) {
            var8 = new AbstractArrowEntity(this.world, var2, var4, var6);
        } else if (var1.type == 61) {
            var8 = new SnowballEntity(this.world, var2, var4, var6);
        } else if (var1.type == 71) {
            var8 = new ItemFrameEntity(this.world, (int)var2, (int)var4, (int)var6, var1.ownerId);
            var1.ownerId = 0;
        } else if (var1.type == 77) {
            var8 = new LeashKnotEntity(this.world, (int)var2, (int)var4, (int)var6);
            var1.ownerId = 0;
        } else if (var1.type == 65) {
            var8 = new EnderPearlEntity(this.world, var2, var4, var6);
        } else if (var1.type == 72) {
            var8 = new EyeOfEnderEntity(this.world, var2, var4, var6);
        } else if (var1.type == 76) {
            var8 = new FireworkRocketEntity(this.world, var2, var4, var6, null);
        } else if (var1.type == 63) {
            var8 = new FireballEntity(this.world, var2, var4, var6, var1.velocityX / 8000.0, var1.velocityY / 8000.0, var1.velocityZ / 8000.0);
            var1.ownerId = 0;
        } else if (var1.type == 64) {
            var8 = new SmallFireballEntity(this.world, var2, var4, var6, var1.velocityX / 8000.0, var1.velocityY / 8000.0, var1.velocityZ / 8000.0);
            var1.ownerId = 0;
        } else if (var1.type == 66) {
            var8 = new WitherSkullEntity(this.world, var2, var4, var6, var1.velocityX / 8000.0, var1.velocityY / 8000.0, var1.velocityZ / 8000.0);
            var1.ownerId = 0;
        } else if (var1.type == 62) {
            var8 = new EggEntity(this.world, var2, var4, var6);
        } else if (var1.type == 73) {
            var8 = new PotionEntity(this.world, var2, var4, var6, var1.ownerId);
            var1.ownerId = 0;
        } else if (var1.type == 75) {
            var8 = new ExperienceBottleEntity(this.world, var2, var4, var6);
            var1.ownerId = 0;
        } else if (var1.type == 1) {
            var8 = new BoatEntity(this.world, var2, var4, var6);
        } else if (var1.type == 50) {
            var8 = new TntEntity(this.world, var2, var4, var6, null);
        } else if (var1.type == 51) {
            var8 = new EndCrystalEntity(this.world, var2, var4, var6);
        } else if (var1.type == 2) {
            var8 = new ItemEntity(this.world, var2, var4, var6);
        } else if (var1.type == 70) {
            var8 = new FallingBlockEntity(this.world, var2, var4, var6, var1.ownerId & 65535, var1.ownerId >> 16);
            var1.ownerId = 0;
        }

        if (var8 != null) {
            var8.trackedX = var1.x;
            var8.trackedY = var1.y;
            var8.trackedZ = var1.z;
            var8.pitch = var1.pitch * 360 / 256.0F;
            var8.yaw = var1.yaw * 360 / 256.0F;
            Entity[] var12 = var8.getParts();
            if (var12 != null) {
                int var10 = var1.id - var8.id;

                for (int var11 = 0; var11 < var12.length; var11++) {
                    var12[var11].id += var10;
                }
            }

            var8.id = var1.id;
            this.world.method_1253(var1.id, var8);
            if (var1.ownerId > 0) {
                if (var1.type == 60) {
                    Entity var13 = this.getEntityById(var1.ownerId);
                    if (var13 instanceof LivingEntity) {
                        AbstractArrowEntity var14 = (AbstractArrowEntity)var8;
                        var14.owner = var13;
                    }
                }

                var8.setVelocityClient(var1.velocityX / 8000.0, var1.velocityY / 8000.0, var1.velocityZ / 8000.0);
            }
        }
    }

    @Override
    public void onExperienceOrbSpawn(ExperienceOrbSpawnS2CPacket var1) {
        ExperienceOrbEntity var2 = new ExperienceOrbEntity(this.world, var1.x, var1.y, var1.z, var1.experience);
        var2.trackedX = var1.x;
        var2.trackedY = var1.y;
        var2.trackedZ = var1.z;
        var2.yaw = 0.0F;
        var2.pitch = 0.0F;
        var2.id = var1.id;
        this.world.method_1253(var1.id, var2);
    }

    @Override
    public void onWeatherEntitySpawn(class_640 var1) {
        double var2 = var1.x / 32.0;
        double var4 = var1.y / 32.0;
        double var6 = var1.z / 32.0;
        LightningBoltEntity var8 = null;
        if (var1.type == 1) {
            var8 = new LightningBoltEntity(this.world, var2, var4, var6);
        }

        if (var8 != null) {
            var8.trackedX = var1.x;
            var8.trackedY = var1.y;
            var8.trackedZ = var1.z;
            var8.yaw = 0.0F;
            var8.pitch = 0.0F;
            var8.id = var1.id;
            this.world.addEntity(var8);
        }
    }

    @Override
    public void onPaintingSpawn(PaintingSpawnS2CPacket var1) {
        PaintingEntity var2 = new PaintingEntity(this.world, var1.x, var1.y, var1.z, var1.rotation, var1.motive);
        this.world.method_1253(var1.id, var2);
    }

    @Override
    public void onEntityVelocityUpdate(EntityVelocityChangeS2CPacket var1) {
        Entity var2 = this.getEntityById(var1.id);
        if (var2 != null) {
            var2.setVelocityClient(var1.velocityX / 8000.0, var1.velocityY / 8000.0, var1.velocityZ / 8000.0);
        }
    }

    @Override
    public void onEntityTrackerUpdate(EntityTrackerUpdateS2CPacket var1) {
        Entity var2 = this.getEntityById(var1.id);
        if (var2 != null && var1.getTrackedValues() != null) {
            var2.getDataTracker().writeUpdatedEntries(var1.getTrackedValues());
        }
    }

    @Override
    public void onPlayerSpawn(PlayerSpawnS2CPacket var1) {
        double var2 = var1.x / 32.0;
        double var4 = var1.y / 32.0;
        double var6 = var1.z / 32.0;
        float var8 = var1.yaw * 360 / 256.0F;
        float var9 = var1.pitch * 360 / 256.0F;
        OtherClientPlayerEntity var10 = new OtherClientPlayerEntity(this.client.world, var1.username);
        var10.prevX = var10.prevTickX = var10.trackedX = var1.x;
        var10.prevY = var10.prevTickY = var10.trackedY = var1.y;
        var10.prevZ = var10.prevTickZ = var10.trackedZ = var1.z;
        int var11 = var1.handItem;
        if (var11 == 0) {
            var10.inventory.main[var10.inventory.selectedSlot] = null;
        } else {
            var10.inventory.main[var10.inventory.selectedSlot] = new ItemStack(var11, 1, 0);
        }

        var10.updatePositionAndAngles(var2, var4, var6, var8, var9);
        this.world.method_1253(var1.id, var10);
        List var12 = var1.getDataTrackerEntries();
        if (var12 != null) {
            var10.getDataTracker().writeUpdatedEntries(var12);
        }
    }

    @Override
    public void onEntityPosition(EntityPositionChangeS2CPacket var1) {
        Entity var2 = this.getEntityById(var1.id);
        if (var2 != null) {
            var2.trackedX = var1.x;
            var2.trackedY = var1.y;
            var2.trackedZ = var1.z;
            double var3 = var2.trackedX / 32.0;
            double var5 = var2.trackedY / 32.0 + 0.015625;
            double var7 = var2.trackedZ / 32.0;
            float var9 = var1.yaw * 360 / 256.0F;
            float var10 = var1.pitch * 360 / 256.0F;
            var2.method_2488(var3, var5, var7, var9, var10, 3);
        }
    }

    @Override
    public void onUpdateSelectedSlot(UpdateSelectedSlotC2SPacket var1) {
        if (var1.slot >= 0 && var1.slot < PlayerInventory.getHotbarSize()) {
            this.client.field_3805.inventory.selectedSlot = var1.slot;
        }
    }

    @Override
    public void onEntity(class_691 var1) {
        Entity var2 = this.getEntityById(var1.id);
        if (var2 != null) {
            var2.trackedX = var2.trackedX + var1.deltaX;
            var2.trackedY = var2.trackedY + var1.deltaY;
            var2.trackedZ = var2.trackedZ + var1.deltaZ;
            double var3 = var2.trackedX / 32.0;
            double var5 = var2.trackedY / 32.0;
            double var7 = var2.trackedZ / 32.0;
            float var9 = var1.rotate ? var1.yaw * 360 / 256.0F : var2.yaw;
            float var10 = var1.rotate ? var1.pitch * 360 / 256.0F : var2.pitch;
            var2.method_2488(var3, var5, var7, var9, var10, 3);
        }
    }

    @Override
    public void onEntityChangeHeadYaw(EntityChangeHeadYawS2CPacket var1) {
        Entity var2 = this.getEntityById(var1.id);
        if (var2 != null) {
            float var3 = var1.headYaw * 360 / 256.0F;
            var2.setHeadYaw(var3);
        }
    }

    @Override
    public void onEntitiesDestroy(DestroyEntityS2CPacket var1) {
        for (int var2 = 0; var2 < var1.entityIds.length; var2++) {
            this.world.removeEntity(var1.entityIds[var2]);
        }
    }

    @Override
    public void onPlayerMove(PlayerMoveC2SPacket var1) {
        ControllablePlayerEntity var2 = this.client.field_3805;
        double var3 = var2.x;
        double var5 = var2.y;
        double var7 = var2.z;
        float var9 = var2.yaw;
        float var10 = var2.pitch;
        if (var1.changePosition) {
            var3 = var1.x;
            var5 = var1.collisionY;
            var7 = var1.z;
        }

        if (var1.changeLook) {
            var9 = var1.yaw;
            var10 = var1.pitch;
        }

        var2.field_3214 = 0.0F;
        var2.velocityX = var2.velocityY = var2.velocityZ = 0.0;
        var2.updatePositionAndAngles(var3, var5, var7, var9, var10);
        var1.x = var2.x;
        var1.collisionY = var2.boundingBox.minY;
        var1.z = var2.z;
        var1.y = var2.y;
        this.connection.send(var1);
        if (!this.positionLookSetup) {
            this.client.field_3805.prevX = this.client.field_3805.x;
            this.client.field_3805.prevY = this.client.field_3805.y;
            this.client.field_3805.prevZ = this.client.field_3805.z;
            this.positionLookSetup = true;
            this.client.setScreen(null);
        }
    }

    @Override
    public void onChunkBlockUpdate(ChunkBlockUpdateS2CPacket var1) {
        int var2 = var1.x * 16;
        int var3 = var1.z * 16;
        if (var1.field_2412 != null) {
            DataInputStream var4 = new DataInputStream(new ByteArrayInputStream(var1.field_2412));

            try {
                for (int var5 = 0; var5 < var1.field_2413; var5++) {
                    short var6 = var4.readShort();
                    short var7 = var4.readShort();
                    int var8 = var7 >> 4 & 4095;
                    int var9 = var7 & 15;
                    int var10 = var6 >> 12 & 15;
                    int var11 = var6 >> 8 & 15;
                    int var12 = var6 & 255;
                    this.world.method_1257(var10 + var2, var12, var11 + var3, var8, var9);
                }
            } catch (IOException var13) {
            }
        }
    }

    @Override
    public void onChunkUpdate(ChunkUpdateS2CPacket var1) {
        if (var1.field_2483) {
            if (var1.field_2481 == 0) {
                this.world.handleChunk(var1.field_2479, var1.field_2480, false);
                return;
            }

            this.world.handleChunk(var1.field_2479, var1.field_2480, true);
        }

        this.world.method_1251(var1.field_2479 << 4, 0, var1.field_2480 << 4, (var1.field_2479 << 4) + 15, 256, (var1.field_2480 << 4) + 15);
        Chunk var2 = this.world.getChunk(var1.field_2479, var1.field_2480);
        if (var1.field_2483 && var2 == null) {
            this.world.handleChunk(var1.field_2479, var1.field_2480, true);
            var2 = this.world.getChunk(var1.field_2479, var1.field_2480);
        }

        if (var2 != null) {
            var2.method_3895(var1.method_1814(), var1.field_2481, var1.field_2482, var1.field_2483);
            this.world.onRenderRegionUpdate(var1.field_2479 << 4, 0, var1.field_2480 << 4, (var1.field_2479 << 4) + 15, 256, (var1.field_2480 << 4) + 15);
            if (!var1.field_2483 || !(this.world.dimension instanceof OverworldDimension)) {
                var2.method_3922();
            }
        }
    }

    @Override
    public void onBlockUpdate(BlockUpdateS2CPacket var1) {
        this.world.method_1257(var1.x, var1.y, var1.z, var1.block, var1.blockData);
    }

    @Override
    public void onDisconnect(DisconnectS2CPacket var1) {
        this.connection.disconnect("disconnect.kicked");
        this.disconnected = true;
        this.client.connect(null);
        if (this.loginScreen != null) {
            this.client.setScreen(new class_1484(this.loginScreen, "disconnect.disconnected", "disconnect.genericReason", var1.reason));
        } else {
            this.client
                .setScreen(new DisconnectedScreen(new MultiplayerScreen(new TitleScreen()), "disconnect.disconnected", "disconnect.genericReason", var1.reason));
        }
    }

    @Override
    public void onDisconnected(String var1, Object[] var2) {
        if (!this.disconnected) {
            this.disconnected = true;
            this.client.connect(null);
            if (this.loginScreen != null) {
                this.client.setScreen(new class_1484(this.loginScreen, "disconnect.lost", var1, var2));
            } else {
                this.client.setScreen(new DisconnectedScreen(new MultiplayerScreen(new TitleScreen()), "disconnect.lost", var1, var2));
            }
        }
    }

    public void sendPacketAndDisconnect(Packet var1) {
        if (!this.disconnected) {
            this.connection.send(var1);
            this.connection.scheduleDisconnect();
        }
    }

    /**
     * Sends a packet to the server.
     * 
     * @param packet the packet to send
     */
    public void sendPacket(Packet var1) {
        if (!this.disconnected) {
            this.connection.send(var1);
        }
    }

    @Override
    public void onItemPickupAnimation(ItemCollectS2CPacket var1) {
        Entity var2 = this.getEntityById(var1.entityId);
        LivingEntity var3 = (LivingEntity)this.getEntityById(var1.collectorEntityId);
        if (var3 == null) {
            var3 = this.client.field_3805;
        }

        if (var2 != null) {
            if (var2 instanceof ExperienceOrbEntity) {
                this.world.playSound((Entity)var2, "random.orb", 0.2F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            } else {
                this.world.playSound((Entity)var2, "random.pop", 0.2F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            }

            this.client.particleManager.addParticle(new ItemPickupParticle(this.client.world, var2, var3, -0.5F));
            this.world.removeEntity(var1.entityId);
        }
    }

    @Override
    public void onChatMessage(ChatMessageS2CPacket var1) {
        this.client.inGameHud.getChatHud().addMessage(ChatMessage.fromJson(var1.message).toString(true));
    }

    @Override
    public void onEntityAnimation(class_645 var1) {
        Entity var2 = this.getEntityById(var1.id);
        if (var2 != null) {
            if (var1.animationId == 1) {
                LivingEntity var3 = (LivingEntity)var2;
                var3.swingHand();
            } else if (var1.animationId == 2) {
                var2.animateDamage();
            } else if (var1.animationId == 3) {
                PlayerEntity var4 = (PlayerEntity)var2;
                var4.awaken(false, false, false);
            } else if (var1.animationId != 4) {
                if (var1.animationId == 6) {
                    this.client.particleManager.addParticle(new DamageParticle(this.client.world, var2));
                } else if (var1.animationId == 7) {
                    DamageParticle var5 = new DamageParticle(this.client.world, var2, "magicCrit");
                    this.client.particleManager.addParticle(var5);
                } else if (var1.animationId == 5 && var2 instanceof OtherClientPlayerEntity) {
                }
            }
        }
    }

    @Override
    public void method_1873(class_665 var1) {
        Entity var2 = this.getEntityById(var1.entityId);
        if (var2 != null) {
            if (var1.field_2461 == 0) {
                PlayerEntity var3 = (PlayerEntity)var2;
                var3.method_3152(var1.field_2458, var1.field_2459, var1.field_2460);
            }
        }
    }

    public void method_1204() {
        this.disconnected = true;
        this.connection.wakeThreads();
        this.connection.disconnect("disconnect.closed");
    }

    @Override
    public void method_1851(class_642 var1) {
        double var2 = var1.field_2375 / 32.0;
        double var4 = var1.field_2376 / 32.0;
        double var6 = var1.field_2377 / 32.0;
        float var8 = var1.field_2381 * 360 / 256.0F;
        float var9 = var1.field_2382 * 360 / 256.0F;
        LivingEntity var10 = (LivingEntity)EntityType.createInstanceFromRawId(var1.field_2374, this.client.world);
        var10.trackedX = var1.field_2375;
        var10.trackedY = var1.field_2376;
        var10.trackedZ = var1.field_2377;
        var10.headYaw = var1.field_2383 * 360 / 256.0F;
        Entity[] var11 = var10.getParts();
        if (var11 != null) {
            int var12 = var1.field_2373 - var10.id;

            for (int var13 = 0; var13 < var11.length; var13++) {
                var11[var13].id += var12;
            }
        }

        var10.id = var1.field_2373;
        var10.updatePositionAndAngles(var2, var4, var6, var8, var9);
        var10.velocityX = var1.field_2378 / 8000.0F;
        var10.velocityY = var1.field_2379 / 8000.0F;
        var10.velocityZ = var1.field_2380 / 8000.0F;
        this.world.method_1253(var1.field_2373, var10);
        List var14 = var1.method_1798();
        if (var14 != null) {
            var10.getDataTracker().writeUpdatedEntries(var14);
        }
    }

    @Override
    public void onWorldTimeUpdate(WorldTimeUpdateS2CPacket var1) {
        this.client.world.setTime(var1.tome);
        this.client.world.setTimeOfDay(var1.timeOfDay);
    }

    @Override
    public void onPlayerSpawnPosition(PlayerSpawnPositionChangeS2CPacket var1) {
        this.client.field_3805.method_4573(new BlockPos(var1.x, var1.y, var1.z), true);
        this.client.world.getLevelProperties().setSpawnPos(var1.x, var1.y, var1.z);
    }

    @Override
    public void onEntityAttach(EntityAttachS2CPacket var1) {
        Entity var2 = this.getEntityById(var1.field_6713);
        Entity var3 = this.getEntityById(var1.field_2632);
        if (var1.field_6712 == 0) {
            boolean var4 = false;
            if (var1.field_6713 == this.client.field_3805.id) {
                var2 = this.client.field_3805;
                if (var3 instanceof BoatEntity) {
                    ((BoatEntity)var3).method_3052(false);
                }

                var4 = var2.vehicle == null && var3 != null;
            } else if (var3 instanceof BoatEntity) {
                ((BoatEntity)var3).method_3052(true);
            }

            if (var2 == null) {
                return;
            }

            var2.startRiding(var3);
            if (var4) {
                GameOptions var5 = this.client.options;
                this.client.inGameHud.setOverlayMessage(I18n.translate("mount.onboard", GameOptions.getFormattedNameForKeyCode(var5.sneakKey.code)), false);
            }
        } else if (var1.field_6712 == 1 && var2 != null && var2 instanceof MobEntity) {
            if (var3 != null) {
                ((MobEntity)var2).attachLeash(var3, false);
            } else {
                ((MobEntity)var2).method_6157(false);
            }
        }
    }

    @Override
    public void onEntityStatus(EntityStatusS2CPacket var1) {
        Entity var2 = this.getEntityById(var1.id);
        if (var2 != null) {
            var2.handleStatus(var1.status);
        }
    }

    private Entity getEntityById(int var1) {
        return var1 == this.client.field_3805.id ? this.client.field_3805 : this.world.getEntityById(var1);
    }

    @Override
    public void onHealthUpdate(HealthUpdateS2CPacket var1) {
        this.client.field_3805.updateHealth(var1.health);
        this.client.field_3805.getHungerManager().setFoodLevel(var1.food);
        this.client.field_3805.getHungerManager().setSaturationLevelClient(var1.saturation);
    }

    @Override
    public void onExperienceBarUpdate(class_716 var1) {
        this.client.field_3805.setExperience(var1.field_2625, var1.field_2626, var1.field_2627);
    }

    @Override
    public void onPlayerRespawn(PlayerRespawnS2CPacket var1) {
        if (var1.dimension != this.client.field_3805.dimension) {
            this.positionLookSetup = false;
            Scoreboard var2 = this.world.getScoreboard();
            this.world = new ClientWorld(
                this,
                new LevelInfo(0L, var1.gameMode, false, this.client.world.getLevelProperties().isHardcore(), var1.generatorType),
                var1.dimension,
                var1.difficulty,
                this.client.profiler,
                this.client.getLogManager()
            );
            this.world.setScoreboard(var2);
            this.world.isClient = true;
            this.client.connect(this.world);
            this.client.field_3805.dimension = var1.dimension;
            this.client.setScreen(new DownloadingTerrainScreen(this));
        }

        this.client.setDimensionAndSpawn(var1.dimension);
        this.client.interactionManager.setGameMode(var1.gameMode);
    }

    @Override
    public void onExplosion(ExplosionS2CPacket var1) {
        Explosion var2 = new Explosion(this.client.world, null, var1.x, var1.y, var1.z, var1.radius);
        var2.affectedBlocks = var1.affectedBlocks;
        var2.affectWorld(true);
        this.client.field_3805.velocityX = this.client.field_3805.velocityX + var1.getPlayerVelocityX();
        this.client.field_3805.velocityY = this.client.field_3805.velocityY + var1.getPlayerVelocityY();
        this.client.field_3805.velocityZ = this.client.field_3805.velocityZ + var1.getPlayerVelocityZ();
    }

    @Override
    public void onOpenScreen(OpenScreenS2CPacket var1) {
        ControllablePlayerEntity var2 = this.client.field_3805;
        switch (var1.type) {
            case 0:
                var2.openInventory(new SimpleInventory(var1.customName, var1.hasCustomName, var1.size));
                var2.openScreenHandler.syncId = var1.syncId;
                break;
            case 1:
                var2.method_3173(MathHelper.floor(var2.x), MathHelper.floor(var2.y), MathHelper.floor(var2.z));
                var2.openScreenHandler.syncId = var1.syncId;
                break;
            case 2:
                FurnaceBlockEntity var4 = new FurnaceBlockEntity();
                if (var1.hasCustomName) {
                    var4.setCustomName(var1.customName);
                }

                var2.method_3156(var4);
                var2.openScreenHandler.syncId = var1.syncId;
                break;
            case 3:
                DispenserBlockEntity var7 = new DispenserBlockEntity();
                if (var1.hasCustomName) {
                    var7.setCustomName(var1.customName);
                }

                var2.method_3155(var7);
                var2.openScreenHandler.syncId = var1.syncId;
                break;
            case 4:
                var2.method_3198(MathHelper.floor(var2.x), MathHelper.floor(var2.y), MathHelper.floor(var2.z), var1.hasCustomName ? var1.customName : null);
                var2.openScreenHandler.syncId = var1.syncId;
                break;
            case 5:
                BrewingStandBlockEntity var5 = new BrewingStandBlockEntity();
                if (var1.hasCustomName) {
                    var5.setCustomName(var1.customName);
                }

                var2.method_3154(var5);
                var2.openScreenHandler.syncId = var1.syncId;
                break;
            case 6:
                var2.method_3168(new Merchant(var2), var1.hasCustomName ? var1.customName : null);
                var2.openScreenHandler.syncId = var1.syncId;
                break;
            case 7:
                BeaconBlockEntity var8 = new BeaconBlockEntity();
                var2.method_4571(var8);
                if (var1.hasCustomName) {
                    var8.setCustomName(var1.customName);
                }

                var2.openScreenHandler.syncId = var1.syncId;
                break;
            case 8:
                var2.method_4578(MathHelper.floor(var2.x), MathHelper.floor(var2.y), MathHelper.floor(var2.z));
                var2.openScreenHandler.syncId = var1.syncId;
                break;
            case 9:
                HopperBlockEntity var3 = new HopperBlockEntity();
                if (var1.hasCustomName) {
                    var3.setCustomName(var1.customName);
                }

                var2.method_5442(var3);
                var2.openScreenHandler.syncId = var1.syncId;
                break;
            case 10:
                DropperBlockEntity var6 = new DropperBlockEntity();
                if (var1.hasCustomName) {
                    var6.setCustomName(var1.customName);
                }

                var2.method_3155(var6);
                var2.openScreenHandler.syncId = var1.syncId;
                break;
            case 11:
                Entity var9 = this.getEntityById(var1.entityId);
                if (var9 != null && var9 instanceof HorseBaseEntity) {
                    var2.openHorseInventory((HorseBaseEntity)var9, new AnimalInventory(var1.customName, var1.hasCustomName, var1.size));
                    var2.openScreenHandler.syncId = var1.syncId;
                }
        }
    }

    @Override
    public void onScreenHandlerSlotUpdate(ScreenHandlerSlotUpdateS2CPacket var1) {
        ControllablePlayerEntity var2 = this.client.field_3805;
        if (var1.syncId == -1) {
            var2.inventory.setCursorStack(var1.stack);
        } else {
            boolean var3 = false;
            if (this.client.currentScreen instanceof CreativeInventoryScreen) {
                CreativeInventoryScreen var4 = (CreativeInventoryScreen)this.client.currentScreen;
                var3 = var4.getSelectedTab() != ItemGroup.INVENTORY.getIndex();
            }

            if (var1.syncId == 0 && var1.slot >= 36 && var1.slot < 45) {
                ItemStack var5 = var2.playerScreenHandler.getSlot(var1.slot).getStack();
                if (var1.stack != null && (var5 == null || var5.count < var1.stack.count)) {
                    var1.stack.pickupTick = 5;
                }

                var2.playerScreenHandler.setStackInSlot(var1.slot, var1.stack);
            } else if (var1.syncId == var2.openScreenHandler.syncId && (var1.syncId != 0 || !var3)) {
                var2.openScreenHandler.setStackInSlot(var1.slot, var1.stack);
            }
        }
    }

    @Override
    public void method_1863(class_654 var1) {
        ScreenHandler var2 = null;
        ControllablePlayerEntity var3 = this.client.field_3805;
        if (var1.field_2428 == 0) {
            var2 = var3.playerScreenHandler;
        } else if (var1.field_2428 == var3.openScreenHandler.syncId) {
            var2 = var3.openScreenHandler;
        }

        if (var2 != null && !var1.field_2430) {
            this.sendPacket(new class_654(var1.field_2428, var1.field_2429, true));
        }
    }

    @Override
    public void onInventory(InventoryS2CPacket var1) {
        ControllablePlayerEntity var2 = this.client.field_3805;
        if (var1.syncId == 0) {
            var2.playerScreenHandler.updateSlotStacks(var1.contents);
        } else if (var1.syncId == var2.openScreenHandler.syncId) {
            var2.openScreenHandler.updateSlotStacks(var1.contents);
        }
    }

    @Override
    public void onSignUpdate(SignUpdateS2CPacket var1) {
        boolean var2 = false;
        if (this.client.world.isPosLoaded(var1.x, var1.y, var1.z)) {
            BlockEntity var3 = this.client.world.getBlockEntity(var1.x, var1.y, var1.z);
            if (var3 instanceof SignBlockEntity) {
                SignBlockEntity var4 = (SignBlockEntity)var3;
                if (var4.isEditable()) {
                    for (int var5 = 0; var5 < 4; var5++) {
                        var4.field_560[var5] = var1.text[var5];
                    }

                    var4.markDirty();
                }

                var2 = true;
            }
        }

        if (!var2 && this.client.field_3805 != null) {
            this.client.field_3805.method_5505(ChatMessage.createTextMessage("Unable to locate sign at " + var1.x + ", " + var1.y + ", " + var1.z));
        }
    }

    @Override
    public void onBlockEntityUpdate(BlockEntityUpdateS2CPacket var1) {
        if (this.client.world.isPosLoaded(var1.x, var1.y, var1.z)) {
            BlockEntity var2 = this.client.world.getBlockEntity(var1.x, var1.y, var1.z);
            if (var2 != null) {
                if (var1.type == 1 && var2 instanceof MobSpawnerBlockEntity) {
                    var2.fromNbt(var1.nbt);
                } else if (var1.type == 2 && var2 instanceof CommandBlockBlockEntity) {
                    var2.fromNbt(var1.nbt);
                } else if (var1.type == 3 && var2 instanceof BeaconBlockEntity) {
                    var2.fromNbt(var1.nbt);
                } else if (var1.type == 4 && var2 instanceof SkullBlockEntity) {
                    var2.fromNbt(var1.nbt);
                }
            }
        }
    }

    @Override
    public void onScreenHandlerPropertyUpdate(ScreenHandlerPropertyUpdateS2CPacket var1) {
        ControllablePlayerEntity var2 = this.client.field_3805;
        this.onPacketError(var1);
        if (var2.openScreenHandler != null && var2.openScreenHandler.syncId == var1.syncId) {
            var2.openScreenHandler.setProperty(var1.propertyId, var1.value);
        }
    }

    @Override
    public void onEntityEquipmentUpdate(EntityEquipmentUpdateS2CPacket var1) {
        Entity var2 = this.getEntityById(var1.entityId);
        if (var2 != null) {
            var2.setArmorSlot(var1.equipmentSlot, var1.getStack());
        }
    }

    @Override
    public void onCloseHandledScreen(CloseHandledScreenS2CPacket var1) {
        this.client.field_3805.method_4279();
    }

    @Override
    public void onBlockEvent(BlockEventS2CPacket var1) {
        this.client.world.method_3654(var1.x, var1.y, var1.z, var1.block, var1.field_2666, var1.field_2667);
    }

    @Override
    public void onBlockBreakingProgress(BlockBreakingProgressS2CPacket var1) {
        this.client.world.method_3698(var1.getEntityId(), var1.getX(), var1.getY(), var1.getZ(), var1.getProgress());
    }

    @Override
    public void method_1881(class_687 var1) {
        for (int var2 = 0; var2 < var1.method_1818(); var2++) {
            int var3 = var1.method_1815(var2);
            int var4 = var1.method_1816(var2);
            this.world.handleChunk(var3, var4, true);
            this.world.method_1251(var3 << 4, 0, var4 << 4, (var3 << 4) + 15, 256, (var4 << 4) + 15);
            Chunk var5 = this.world.getChunk(var3, var4);
            if (var5 == null) {
                this.world.handleChunk(var3, var4, true);
                var5 = this.world.getChunk(var3, var4);
            }

            if (var5 != null) {
                var5.method_3895(var1.method_1817(var2), var1.field_2530[var2], var1.field_2531[var2], true);
                this.world.onRenderRegionUpdate(var3 << 4, 0, var4 << 4, (var3 << 4) + 15, 256, (var4 << 4) + 15);
                if (!(this.world.dimension instanceof OverworldDimension)) {
                    var5.method_3922();
                }
            }
        }
    }

    @Override
    public boolean method_1918() {
        return this.client != null && this.client.world != null && this.client.field_3805 != null && this.world != null;
    }

    @Override
    public void onGameStateChange(GameStateChangeS2CPacket var1) {
        ControllablePlayerEntity var2 = this.client.field_3805;
        int var3 = var1.changeType;
        int var4 = var1.field_2474;
        if (var3 >= 0 && var3 < GameStateChangeS2CPacket.REASON_MESSAGES.length && GameStateChangeS2CPacket.REASON_MESSAGES[var3] != null) {
            var2.method_3199(GameStateChangeS2CPacket.REASON_MESSAGES[var3]);
        }

        if (var3 == 1) {
            this.world.getLevelProperties().setRaining(true);
            this.world.setRainGradient(0.0F);
        } else if (var3 == 2) {
            this.world.getLevelProperties().setRaining(false);
            this.world.setRainGradient(1.0F);
        } else if (var3 == 3) {
            this.client.interactionManager.setGameMode(GameMode.setGameModeWithId(var4));
        } else if (var3 == 4) {
            this.client.setScreen(new CreditsScreen());
        } else if (var3 == 5) {
            GameOptions var5 = this.client.options;
            if (var4 == 0) {
                this.client.setScreen(new DemoScreen());
            } else if (var4 == 101) {
                this.client
                    .inGameHud
                    .getChatHud()
                    .method_900(
                        "demo.help.movement",
                        Keyboard.getKeyName(var5.forwardKey.code),
                        Keyboard.getKeyName(var5.leftKey.code),
                        Keyboard.getKeyName(var5.backKey.code),
                        Keyboard.getKeyName(var5.rightKey.code)
                    );
            } else if (var4 == 102) {
                this.client.inGameHud.getChatHud().method_900("demo.help.jump", Keyboard.getKeyName(var5.jumpKey.code));
            } else if (var4 == 103) {
                this.client.inGameHud.getChatHud().method_900("demo.help.inventory", Keyboard.getKeyName(var5.inventoryKey.code));
            }
        } else if (var3 == 6) {
            this.world.playSound(var2.x, var2.y + var2.getEyeHeight(), var2.z, "random.successful_hit", 0.18F, 0.45F, false);
        }
    }

    @Override
    public void onMapUpdate(MapUpdateS2CPacket var1) {
        if (var1.item == Item.MAP.id) {
            FilledMapItem.method_3455(var1.id, this.client.world).method_185(var1.data);
        } else {
            this.client.getLogManager().warn("Unknown itemid: " + var1.id);
        }
    }

    @Override
    public void onWorldEvent(WorldEventS2CPacket var1) {
        if (var1.isGlobal()) {
            this.client.world.dispatchWorldEvent(var1.eventId, var1.x, var1.y, var1.z, var1.data);
        } else {
            this.client.world.dispatchEvent(var1.eventId, var1.x, var1.y, var1.z, var1.data);
        }
    }

    @Override
    public void onStatistics(StatisticsS2CPacket var1) {
        this.client.field_3805.method_1261(Stats.getStat(var1.id), var1.amount);
    }

    @Override
    public void onEntityStatusEffect(EntityStatusEffectS2CPacket var1) {
        Entity var2 = this.getEntityById(var1.entityId);
        if (var2 instanceof LivingEntity) {
            StatusEffectInstance var3 = new StatusEffectInstance(var1.effectId, var1.duration, var1.amplifier);
            var3.setPermanent(var1.isPermanent());
            ((LivingEntity)var2).addStatusEffect(var3);
        }
    }

    @Override
    public void onRemoveEntityStatusEffect(RemoveEntityStatusEffectS2CPacket var1) {
        Entity var2 = this.getEntityById(var1.entityId);
        if (var2 instanceof LivingEntity) {
            ((LivingEntity)var2).removeEffect(var1.effectId);
        }
    }

    @Override
    public boolean method_1846() {
        return false;
    }

    @Override
    public void onPlayerList(PlayerListS2CPacket var1) {
        class_482 var2 = (class_482)this.playerListEntries.get(var1.field_2597);
        if (var2 == null && var1.field_2598) {
            var2 = new class_482(var1.field_2597);
            this.playerListEntries.put(var1.field_2597, var2);
            this.field_1618.add(var2);
        }

        if (var2 != null && !var1.field_2598) {
            this.playerListEntries.remove(var1.field_2597);
            this.field_1618.remove(var2);
        }

        if (var1.field_2598 && var2 != null) {
            var2.field_1680 = var1.field_2599;
        }
    }

    @Override
    public void onKeepAlive(KeepAliveS2CPacket var1) {
        this.sendPacket(new KeepAliveS2CPacket(var1.id));
    }

    @Override
    public void onPlayerAbilities(PlayerAbilitiesS2CPacket var1) {
        ControllablePlayerEntity var2 = this.client.field_3805;
        var2.abilities.flying = var1.isFlying();
        var2.abilities.creativeMode = var1.isCreativeMode();
        var2.abilities.invulnerable = var1.isInvulnerable();
        var2.abilities.allowFlying = var1.allowFlying();
        var2.abilities.setFlySpeed(var1.getFlySpeed());
        var2.abilities.setWalkSpeed(var1.getWalkSpeed());
    }

    @Override
    public void onChatSuggestions(ChatSuggestionS2CPacket var1) {
        String[] var2 = var1.getData().split("\u0000");
        if (this.client.currentScreen instanceof ChatScreen) {
            ChatScreen var3 = (ChatScreen)this.client.currentScreen;
            var3.setSuggestions(var2);
        }
    }

    @Override
    public void onPlaySound(PlaySoundS2CPacket var1) {
        this.client.world.playSound(var1.getX(), var1.getY(), var1.getZ(), var1.getSound(), var1.getVolume(), var1.getPitch(), false);
    }

    @Override
    public void onCustomPayload(CustomPayloadC2SPacket var1) {
        if ("MC|TrList".equals(var1.channel)) {
            DataInputStream var2 = new DataInputStream(new ByteArrayInputStream(var1.field_2455));

            try {
                int var3 = var2.readInt();
                Screen var4 = this.client.currentScreen;
                if (var4 != null && var4 instanceof VillagerTradingScreen && var3 == this.client.field_3805.openScreenHandler.syncId) {
                    Trader var5 = ((VillagerTradingScreen)var4).getTrader();
                    TraderOfferList var6 = TraderOfferList.method_3559(var2);
                    var5.setTraderOfferList(var6);
                }
            } catch (IOException var7) {
                var7.printStackTrace();
            }
        }
    }

    @Override
    public void onScoreboardObjectiveUpdate(ScoreboardObjectiveUpdateS2CPacket var1) {
        Scoreboard var2 = this.world.getScoreboard();
        if (var1.mode == 0) {
            ScoreboardObjective var3 = var2.method_4884(var1.name, ScoreboardCriterion.DUMMY);
            var3.setDisplayName(var1.displayName);
        } else {
            ScoreboardObjective var4 = var2.getNullableObjective(var1.name);
            if (var1.mode == 1) {
                var2.removeObjective(var4);
            } else if (var1.mode == 2) {
                var4.setDisplayName(var1.displayName);
            }
        }
    }

    @Override
    public void onScoreboardPlayerUpdate(ScoreboardPlayerUpdateS2CPacket var1) {
        Scoreboard var2 = this.world.getScoreboard();
        ScoreboardObjective var3 = var2.getNullableObjective(var1.field_6072);
        if (var1.field_6074 == 0) {
            ScoreboardPlayerScore var4 = var2.getPlayerScore(var1.field_6071, var3);
            var4.setScore(var1.field_6073);
        } else if (var1.field_6074 == 1) {
            var2.method_4893(var1.field_6071);
        }
    }

    @Override
    public void onScoreboardDisplay(ScoreboardDisplayS2CPacket var1) {
        Scoreboard var2 = this.world.getScoreboard();
        if (var1.name.length() == 0) {
            var2.setObjectiveSlot(var1.slot, null);
        } else {
            ScoreboardObjective var3 = var2.getNullableObjective(var1.name);
            var2.setObjectiveSlot(var1.slot, var3);
        }
    }

    @Override
    public void onTeam(class_1539 var1) {
        Scoreboard var2 = this.world.getScoreboard();
        Team var3;
        if (var1.operation == 0) {
            var3 = var2.addTeam(var1.teamName);
        } else {
            var3 = var2.getTeam(var1.teamName);
        }

        if (var1.operation == 0 || var1.operation == 2) {
            var3.setDisplayName(var1.displayName);
            var3.setPrefix(var1.prefix);
            var3.setSuffix(var1.suffix);
            var3.setFriendlyFlagsBitwise(var1.friendlyFlagsBitwise);
        }

        if (var1.operation == 0 || var1.operation == 3) {
            for (String var5 : var1.playerNames) {
                var2.method_4883(var5, var3);
            }
        }

        if (var1.operation == 4) {
            for (String var7 : var1.playerNames) {
                var2.removePlayerFromTeam(var7, var3);
            }
        }

        if (var1.operation == 1) {
            var2.removeTeam(var3);
        }
    }

    @Override
    public void onParticle(class_1536 var1) {
        for (int var2 = 0; var2 < var1.getCount(); var2++) {
            double var3 = this.random.nextGaussian() * var1.getOffsetX();
            double var5 = this.random.nextGaussian() * var1.getOffsetY();
            double var7 = this.random.nextGaussian() * var1.getOffsetZ();
            double var9 = this.random.nextGaussian() * var1.getSpeed();
            double var11 = this.random.nextGaussian() * var1.getSpeed();
            double var13 = this.random.nextGaussian() * var1.getSpeed();
            this.world.spawnParticle(var1.getParticle(), var1.getX() + var3, var1.getY() + var5, var1.getZ() + var7, var9, var11, var13);
        }
    }

    @Override
    public void onEntityAttributes(EntityAttributesS2CPacket var1) {
        Entity var2 = this.getEntityById(var1.getEntityId());
        if (var2 != null) {
            if (!(var2 instanceof LivingEntity)) {
                throw new IllegalStateException("Server tried to update attributes of a non-living entity (actually: " + var2 + ")");
            }

            class_5110 var3 = (class_5110)((LivingEntity)var2).getAttributeContainer();

            for (Entry var5 : var1.method_6057().entrySet()) {
                class_5111 var6 = var3.get((String)var5.getKey());
                if (var6 == null) {
                    var6 = var3.register(new ClampedEntityAttribute((String)var5.getKey(), 0.0, Double.MIN_NORMAL, Double.MAX_VALUE));
                }

                var6.method_22503((Double)var5.getValue());
            }
        }
    }

    public Connection method_1205() {
        return this.connection;
    }
}

