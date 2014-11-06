package net.minecraft.client.network;

import com.google.common.collect.Maps;
import com.google.common.util.concurrent.Futures;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2290;
import net.minecraft.class_2571;
import net.minecraft.class_2573;
import net.minecraft.class_2577;
import net.minecraft.class_2578;
import net.minecraft.class_2579;
import net.minecraft.class_2584;
import net.minecraft.class_2586;
import net.minecraft.class_2592;
import net.minecraft.class_2638;
import net.minecraft.class_4755;
import net.minecraft.class_4756;
import net.minecraft.class_4757;
import net.minecraft.advancement.Achievement;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.entity.FlowerPotBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.StatsListener;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.CreditsScreen;
import net.minecraft.client.gui.screen.DemoScreen;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.VillagerTradingScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.multiplayer.ServerResourcePackMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.particle.ItemPickupParticle;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.client.realms.RealmsScreenProxy;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.GuardianAttackSoundInstance;
import net.minecraft.client.twitch.AchievementMetadata;
import net.minecraft.client.twitch.CombatMetadata;
import net.minecraft.client.twitch.PlayerDeathData;
import net.minecraft.client.world.BlockCommunicationNameable;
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
import net.minecraft.entity.class_1692;
import net.minecraft.entity.attribute.AbstractEntityAttributeContainer;
import net.minecraft.entity.attribute.AttributeModifier;
import net.minecraft.entity.attribute.ClampedEntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.data.Merchant;
import net.minecraft.entity.data.Trader;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.LeashKnotEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.entity.player.ClientPlayerEntity;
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
import net.minecraft.inventory.ClientNetworkSyncedInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.item.map.MapState;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkThreadUtils;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.c2s.play.ConfirmGuiActionC2SPacket;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.play.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerPositionLookC2SPacket;
import net.minecraft.network.packet.c2s.play.ResourcePackStatusC2SPacket;
import net.minecraft.network.packet.s2c.play.BedSleepS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockActionS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockBreakingProgressS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkDataS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkLoadDistanceS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkMapS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkRenderDistanceCenterS2CPacket;
import net.minecraft.network.packet.s2c.play.CloseScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.CombatEventS2CPacket;
import net.minecraft.network.packet.s2c.play.CommandSuggestionsS2CPacket;
import net.minecraft.network.packet.s2c.play.ConfirmGuiActionS2CPacket;
import net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket;
import net.minecraft.network.packet.s2c.play.DifficultyS2CPacket;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitiesDestroyS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAttachS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAttributesS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEquipmentUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPositionS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitySetHeadYawS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitySpawnGlobalS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExperienceBarUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExperienceOrbSpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.HeldItemChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.network.packet.s2c.play.KeepAliveS2CPacket;
import net.minecraft.network.packet.s2c.play.MapUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.MobSpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.PaintingSpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundIdS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListHeaderS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerSpawnPositionS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerSpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.RemoveEntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.ResourcePackSendS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardDisplayS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardObjectiveUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardPlayerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerPropertyUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.SetCameraEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.SignEditorOpenS2CPacket;
import net.minecraft.network.packet.s2c.play.StatsUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.TeamS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.network.packet.s2c.play.UpdateEntityNbtS2CPacket;
import net.minecraft.network.packet.s2c.play.UpdateSignS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldBorderS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.realms.DisconnectedRealmsScreen;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardCriterion;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardPlayerScore;
import net.minecraft.scoreboard.Team;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.stat.Stat;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.ChatUtil;
import net.minecraft.util.Formatting;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.village.TraderOfferList;
import net.minecraft.world.GameMode;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.dimension.OverworldDimension;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.level.LevelInfo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientPlayNetworkHandler implements ClientPlayPacketListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ClientConnection connection;
    private final GameProfile profile;
    private final Screen loginScreen;
    private MinecraftClient client;
    private ClientWorld world;
    private boolean positionLookSetup;
    private final Map playerListEntries = Maps.newHashMap();
    public int maxPlayers = 20;
    private boolean field_7920 = false;
    private final Random random = new Random();

    public ClientPlayNetworkHandler(MinecraftClient var1, Screen var2, ClientConnection var3, GameProfile var4) {
        this.client = var1;
        this.loginScreen = var2;
        this.connection = var3;
        this.profile = var4;
    }

    public void clearWorld() {
        this.world = null;
    }

    @Override
    public void onGameJoin(GameJoinS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        this.client.interactionManager = new ClientPlayerInteractionManager(this.client, this);
        this.world = new ClientWorld(
            this,
            new LevelInfo(0L, var1.getGameMode(), false, var1.isHardcore(), var1.getGeneratorType()),
            var1.getChunkLoadDistance(),
            var1.getDifficulty(),
            this.client.profiler
        );
        this.client.options.difficulty = var1.getDifficulty();
        this.client.connect(this.world);
        this.client.player.dimension = var1.getChunkLoadDistance();
        this.client.setScreen(new DownloadingTerrainScreen(this));
        this.client.player.setEntityId(var1.getEntityId());
        this.maxPlayers = var1.getMaxPlayers();
        this.client.player.setReducedDebugInfo(var1.hasReducedDebugInfo());
        this.client.interactionManager.setGameMode(var1.getGameMode());
        this.client.options.onPlayerModelPartChange();
        this.connection.send(new CustomPayloadC2SPacket("MC|Brand", new PacketByteBuf(Unpooled.buffer()).writeString(ClientBrandRetriever.getClientModName())));
    }

    @Override
    public void onEntitySpawn(EntitySpawnS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        double var2 = var1.getX() / 32.0;
        double var4 = var1.getY() / 32.0;
        double var6 = var1.getZ() / 32.0;
        Entity var8 = null;
        if (var1.getEntityData() == 10) {
            var8 = AbstractMinecartEntity.method_11164(this.world, var2, var4, var6, class_2638.method_11173(var1.getDataId()));
        } else if (var1.getEntityData() == 90) {
            Entity var9 = this.world.getEntityById(var1.getDataId());
            if (var9 instanceof PlayerEntity) {
                var8 = new FishingBobberEntity(this.world, var2, var4, var6, (PlayerEntity)var9);
            }

            var1.setDataId(0);
        } else if (var1.getEntityData() == 60) {
            var8 = new AbstractArrowEntity(this.world, var2, var4, var6);
        } else if (var1.getEntityData() == 61) {
            var8 = new SnowballEntity(this.world, var2, var4, var6);
        } else if (var1.getEntityData() == 71) {
            var8 = new ItemFrameEntity(
                this.world, new BlockPos(MathHelper.floor(var2), MathHelper.floor(var4), MathHelper.floor(var6)), Direction.fromHorizontal(var1.getDataId())
            );
            var1.setDataId(0);
        } else if (var1.getEntityData() == 77) {
            var8 = new LeashKnotEntity(this.world, new BlockPos(MathHelper.floor(var2), MathHelper.floor(var4), MathHelper.floor(var6)));
            var1.setDataId(0);
        } else if (var1.getEntityData() == 65) {
            var8 = new EnderPearlEntity(this.world, var2, var4, var6);
        } else if (var1.getEntityData() == 72) {
            var8 = new EyeOfEnderEntity(this.world, var2, var4, var6);
        } else if (var1.getEntityData() == 76) {
            var8 = new FireworkRocketEntity(this.world, var2, var4, var6, null);
        } else if (var1.getEntityData() == 63) {
            var8 = new FireballEntity(this.world, var2, var4, var6, var1.getVelocityX() / 8000.0, var1.getVelocityY() / 8000.0, var1.getVelocityZ() / 8000.0);
            var1.setDataId(0);
        } else if (var1.getEntityData() == 64) {
            var8 = new SmallFireballEntity(
                this.world, var2, var4, var6, var1.getVelocityX() / 8000.0, var1.getVelocityY() / 8000.0, var1.getVelocityZ() / 8000.0
            );
            var1.setDataId(0);
        } else if (var1.getEntityData() == 66) {
            var8 = new WitherSkullEntity(this.world, var2, var4, var6, var1.getVelocityX() / 8000.0, var1.getVelocityY() / 8000.0, var1.getVelocityZ() / 8000.0);
            var1.setDataId(0);
        } else if (var1.getEntityData() == 62) {
            var8 = new EggEntity(this.world, var2, var4, var6);
        } else if (var1.getEntityData() == 73) {
            var8 = new PotionEntity(this.world, var2, var4, var6, var1.getDataId());
            var1.setDataId(0);
        } else if (var1.getEntityData() == 75) {
            var8 = new ExperienceBottleEntity(this.world, var2, var4, var6);
            var1.setDataId(0);
        } else if (var1.getEntityData() == 1) {
            var8 = new BoatEntity(this.world, var2, var4, var6);
        } else if (var1.getEntityData() == 50) {
            var8 = new TntEntity(this.world, var2, var4, var6, null);
        } else if (var1.getEntityData() == 78) {
            var8 = new ArmorStandEntity(this.world, var2, var4, var6);
        } else if (var1.getEntityData() == 51) {
            var8 = new EndCrystalEntity(this.world, var2, var4, var6);
        } else if (var1.getEntityData() == 2) {
            var8 = new ItemEntity(this.world, var2, var4, var6);
        } else if (var1.getEntityData() == 70) {
            var8 = new FallingBlockEntity(this.world, var2, var4, var6, Block.getStateFromRawId(var1.getDataId() & 65535));
            var1.setDataId(0);
        }

        if (var8 != null) {
            var8.trackedX = var1.getX();
            var8.trackedY = var1.getY();
            var8.trackedZ = var1.getZ();
            var8.pitch = var1.getPitch() * 360 / 256.0F;
            var8.yaw = var1.getYaw() * 360 / 256.0F;
            Entity[] var12 = var8.getParts();
            if (var12 != null) {
                int var10 = var1.getId() - var8.getEntityId();

                for (int var11 = 0; var11 < var12.length; var11++) {
                    var12[var11].setEntityId(var12[var11].getEntityId() + var10);
                }
            }

            var8.setEntityId(var1.getId());
            this.world.addEntity(var1.getId(), var8);
            if (var1.getDataId() > 0) {
                if (var1.getEntityData() == 60) {
                    Entity var13 = this.world.getEntityById(var1.getDataId());
                    if (var13 instanceof LivingEntity && var8 instanceof AbstractArrowEntity) {
                        ((AbstractArrowEntity)var8).owner = var13;
                    }
                }

                var8.setVelocityClient(var1.getVelocityX() / 8000.0, var1.getVelocityY() / 8000.0, var1.getVelocityZ() / 8000.0);
            }
        }
    }

    @Override
    public void onExperienceOrbSpawn(ExperienceOrbSpawnS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        ExperienceOrbEntity var2 = new ExperienceOrbEntity(this.world, var1.getX() / 32.0, var1.getY() / 32.0, var1.getZ() / 32.0, var1.getExperience());
        var2.trackedX = var1.getX();
        var2.trackedY = var1.getY();
        var2.trackedZ = var1.getZ();
        var2.yaw = 0.0F;
        var2.pitch = 0.0F;
        var2.setEntityId(var1.getId());
        this.world.addEntity(var1.getId(), var2);
    }

    @Override
    public void onEntitySpawnGlobal(EntitySpawnGlobalS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        double var2 = var1.getX() / 32.0;
        double var4 = var1.getY() / 32.0;
        double var6 = var1.getZ() / 32.0;
        LightningBoltEntity var8 = null;
        if (var1.getEntityTypeId() == 1) {
            var8 = new LightningBoltEntity(this.world, var2, var4, var6);
        }

        if (var8 != null) {
            var8.trackedX = var1.getX();
            var8.trackedY = var1.getY();
            var8.trackedZ = var1.getZ();
            var8.yaw = 0.0F;
            var8.pitch = 0.0F;
            var8.setEntityId(var1.getId());
            this.world.addEntity(var8);
        }
    }

    @Override
    public void onPaintingSpawn(PaintingSpawnS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        PaintingEntity var2 = new PaintingEntity(this.world, var1.getPos(), var1.getFacing(), var1.getName());
        this.world.addEntity(var1.getId(), var2);
    }

    @Override
    public void onVelocityUpdate(EntityVelocityUpdateS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        Entity var2 = this.world.getEntityById(var1.getId());
        if (var2 != null) {
            var2.setVelocityClient(var1.getVelocityX() / 8000.0, var1.getVelocityY() / 8000.0, var1.getVelocityZ() / 8000.0);
        }
    }

    @Override
    public void onEntityTrackerUpdate(EntityTrackerUpdateS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        Entity var2 = this.world.getEntityById(var1.getId());
        if (var2 != null && var1.getTrackedValues() != null) {
            var2.getDataTracker().writeUpdatedEntries(var1.getTrackedValues());
        }
    }

    @Override
    public void onPlayerSpawn(PlayerSpawnS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        double var2 = var1.getX() / 32.0;
        double var4 = var1.getY() / 32.0;
        double var6 = var1.getZ() / 32.0;
        float var8 = var1.getYaw() * 360 / 256.0F;
        float var9 = var1.getPitch() * 360 / 256.0F;
        OtherClientPlayerEntity var10 = new OtherClientPlayerEntity(this.client.world, this.getPlayerListEntry(var1.getPlayerUuid()).getProfile());
        var10.prevX = var10.prevTickX = var10.trackedX = var1.getX();
        var10.prevY = var10.prevTickY = var10.trackedY = var1.getY();
        var10.prevZ = var10.prevTickZ = var10.trackedZ = var1.getZ();
        int var11 = var1.getHandStackId();
        if (var11 == 0) {
            var10.inventory.main[var10.inventory.selectedSlot] = null;
        } else {
            var10.inventory.main[var10.inventory.selectedSlot] = new ItemStack(Item.byRawId(var11), 1, 0);
        }

        var10.updatePositionAndAngles(var2, var4, var6, var8, var9);
        this.world.addEntity(var1.getId(), var10);
        List var12 = var1.getDataTrackerEntries();
        if (var12 != null) {
            var10.getDataTracker().writeUpdatedEntries(var12);
        }
    }

    @Override
    public void onEntityPosition(EntityPositionS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        Entity var2 = this.world.getEntityById(var1.getId());
        if (var2 != null) {
            var2.trackedX = var1.getX();
            var2.trackedY = var1.getY();
            var2.trackedZ = var1.getZ();
            double var3 = var2.trackedX / 32.0;
            double var5 = var2.trackedY / 32.0;
            double var7 = var2.trackedZ / 32.0;
            float var9 = var1.getYaw() * 360 / 256.0F;
            float var10 = var1.getPitch() * 360 / 256.0F;
            if (!(Math.abs(var2.x - var3) >= 0.03125) && !(Math.abs(var2.y - var5) >= 0.015625) && !(Math.abs(var2.z - var7) >= 0.03125)) {
                var2.updateTrackedPositionAndAngles(var2.x, var2.y, var2.z, var9, var10, 3, true);
            } else {
                var2.updateTrackedPositionAndAngles(var3, var5, var7, var9, var10, 3, true);
            }

            var2.onGround = var1.isOnGround();
        }
    }

    @Override
    public void onHeldItemChange(HeldItemChangeS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        if (var1.getSlot() >= 0 && var1.getSlot() < PlayerInventory.getHotbarSize()) {
            this.client.player.inventory.selectedSlot = var1.getSlot();
        }
    }

    @Override
    public void onEntityUpdate(EntityS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        Entity var2 = var1.getEntity(this.world);
        if (var2 != null) {
            var2.trackedX = var2.trackedX + var1.getX();
            var2.trackedY = var2.trackedY + var1.getY();
            var2.trackedZ = var2.trackedZ + var1.getZ();
            double var3 = var2.trackedX / 32.0;
            double var5 = var2.trackedY / 32.0;
            double var7 = var2.trackedZ / 32.0;
            float var9 = var1.shouldRotate() ? var1.getYaw() * 360 / 256.0F : var2.yaw;
            float var10 = var1.shouldRotate() ? var1.getPitch() * 360 / 256.0F : var2.pitch;
            var2.updateTrackedPositionAndAngles(var3, var5, var7, var9, var10, 3, false);
            var2.onGround = var1.isOnGround();
        }
    }

    @Override
    public void onEntitySetHeadYaw(EntitySetHeadYawS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        Entity var2 = var1.getEntity(this.world);
        if (var2 != null) {
            float var3 = var1.getHeadYaw() * 360 / 256.0F;
            var2.setHeadYaw(var3);
        }
    }

    @Override
    public void onEntitiesDestroy(EntitiesDestroyS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);

        for (int var2 = 0; var2 < var1.getEntityIds().length; var2++) {
            this.world.removeEntity(var1.getEntityIds()[var2]);
        }
    }

    @Override
    public void onPlayerPositionLook(PlayerPositionLookS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        ClientPlayerEntity var2 = this.client.player;
        double var3 = var1.getX();
        double var5 = var1.getY();
        double var7 = var1.getZ();
        float var9 = var1.getYaw();
        float var10 = var1.getPitch();
        if (var1.getFlags().contains(class_2571.X)) {
            var3 += var2.x;
        } else {
            var2.velocityX = 0.0;
        }

        if (var1.getFlags().contains(class_2571.Y)) {
            var5 += var2.y;
        } else {
            var2.velocityY = 0.0;
        }

        if (var1.getFlags().contains(class_2571.Z)) {
            var7 += var2.z;
        } else {
            var2.velocityZ = 0.0;
        }

        if (var1.getFlags().contains(class_2571.X_ROT)) {
            var10 += var2.pitch;
        }

        if (var1.getFlags().contains(class_2571.Y_ROT)) {
            var9 += var2.yaw;
        }

        var2.updatePositionAndAngles(var3, var5, var7, var9, var10);
        this.connection.send(new PlayerPositionLookC2SPacket(var2.x, var2.getBoundingBox().minY, var2.z, var2.yaw, var2.pitch, false));
        if (!this.positionLookSetup) {
            this.client.player.prevX = this.client.player.x;
            this.client.player.prevY = this.client.player.y;
            this.client.player.prevZ = this.client.player.z;
            this.positionLookSetup = true;
            this.client.setScreen(null);
        }
    }

    @Override
    public void onChunkDeltaUpdate(ChunkDeltaUpdateS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);

        for (class_2573 var5 : var1.method_10647()) {
            this.world.setBlockStateWithoutNeighborUpdates(var5.method_10649(), var5.method_10651());
        }
    }

    @Override
    public void onChunkData(ChunkDataS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        if (var1.shouldLoad()) {
            if (var1.method_7760() == 0) {
                this.world.handleChunk(var1.getChunkX(), var1.getChunkZ(), false);
                return;
            }

            this.world.handleChunk(var1.getChunkX(), var1.getChunkZ(), true);
        }

        this.world.method_1251(var1.getChunkX() << 4, 0, var1.getChunkZ() << 4, (var1.getChunkX() << 4) + 15, 256, (var1.getChunkZ() << 4) + 15);
        Chunk var2 = this.world.getChunk(var1.getChunkX(), var1.getChunkZ());
        var2.method_3895(var1.method_7757(), var1.method_7760(), var1.shouldLoad());
        this.world.onRenderRegionUpdate(var1.getChunkX() << 4, 0, var1.getChunkZ() << 4, (var1.getChunkX() << 4) + 15, 256, (var1.getChunkZ() << 4) + 15);
        if (!var1.shouldLoad() || !(this.world.dimension instanceof OverworldDimension)) {
            var2.method_3922();
        }
    }

    @Override
    public void onBlockUpdate(BlockUpdateS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        this.world.setBlockStateWithoutNeighborUpdates(var1.getPos(), var1.getState());
    }

    @Override
    public void onDisconnect(DisconnectS2CPacket var1) {
        this.connection.disconnect(var1.getReason());
    }

    @Override
    public void onDisconnected(Text var1) {
        this.client.connect(null);
        if (this.loginScreen != null) {
            if (this.loginScreen instanceof RealmsScreenProxy) {
                this.client
                    .setScreen(new DisconnectedRealmsScreen(((RealmsScreenProxy)this.loginScreen).getRealmsScreen(), "disconnect.lost", var1).getProxy());
            } else {
                this.client.setScreen(new DisconnectedScreen(this.loginScreen, "disconnect.lost", var1));
            }
        } else {
            this.client.setScreen(new DisconnectedScreen(new MultiplayerScreen(new TitleScreen()), "disconnect.lost", var1));
        }
    }

    public void sendPacket(Packet var1) {
        this.connection.send(var1);
    }

    @Override
    public void onChunkRenderDistanceCenter(ChunkRenderDistanceCenterS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        Entity var2 = this.world.getEntityById(var1.getChunkX());
        LivingEntity var3 = (LivingEntity)this.world.getEntityById(var1.getChunkZ());
        if (var3 == null) {
            var3 = this.client.player;
        }

        if (var2 != null) {
            if (var2 instanceof ExperienceOrbEntity) {
                this.world.playSound((Entity)var2, "random.orb", 0.2F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            } else {
                this.world.playSound((Entity)var2, "random.pop", 0.2F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            }

            this.client.particleManager.addParticle(new ItemPickupParticle(this.world, var2, var3, 0.5F));
            this.world.removeEntity(var1.getChunkX());
        }
    }

    @Override
    public void onChatMessage(ChatMessageS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        if (var1.getType() == 2) {
            this.client.inGameHud.setOverlayMessage(var1.getMessage(), false);
        } else {
            this.client.inGameHud.getChatHud().addMessage(var1.getMessage());
        }
    }

    @Override
    public void onEntityAnimation(EntityAnimationS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        Entity var2 = this.world.getEntityById(var1.getId());
        if (var2 != null) {
            if (var1.getAnimationId() == 0) {
                LivingEntity var3 = (LivingEntity)var2;
                var3.swingHand();
            } else if (var1.getAnimationId() == 1) {
                var2.animateDamage();
            } else if (var1.getAnimationId() == 2) {
                PlayerEntity var4 = (PlayerEntity)var2;
                var4.awaken(false, false, false);
            } else if (var1.getAnimationId() == 4) {
                this.client.particleManager.addEmitter(var2, ParticleType.CRIT);
            } else if (var1.getAnimationId() == 5) {
                this.client.particleManager.addEmitter(var2, ParticleType.CRIT_MAGIC);
            }
        }
    }

    @Override
    public void onBedSleep(BedSleepS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        var1.getPlayer(this.world).method_11235(var1.getBedPos());
    }

    @Override
    public void onMobSpawn(MobSpawnS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        double var2 = var1.getX() / 32.0;
        double var4 = var1.getY() / 32.0;
        double var6 = var1.getZ() / 32.0;
        float var8 = var1.getYaw() * 360 / 256.0F;
        float var9 = var1.getPitch() * 360 / 256.0F;
        LivingEntity var10 = (LivingEntity)EntityType.createInstanceFromRawId(var1.getEntityTypeId(), this.client.world);
        var10.trackedX = var1.getX();
        var10.trackedY = var1.getY();
        var10.trackedZ = var1.getZ();
        var10.bodyYaw = var10.headYaw = var1.getHeadYaw() * 360 / 256.0F;
        Entity[] var11 = var10.getParts();
        if (var11 != null) {
            int var12 = var1.getId() - var10.getEntityId();

            for (int var13 = 0; var13 < var11.length; var13++) {
                var11[var13].setEntityId(var11[var13].getEntityId() + var12);
            }
        }

        var10.setEntityId(var1.getId());
        var10.updatePositionAndAngles(var2, var4, var6, var8, var9);
        var10.velocityX = var1.getVelocityX() / 8000.0F;
        var10.velocityY = var1.getVelocityY() / 8000.0F;
        var10.velocityZ = var1.getVelocityZ() / 8000.0F;
        this.world.addEntity(var1.getId(), var10);
        List var14 = var1.getEntries();
        if (var14 != null) {
            var10.getDataTracker().writeUpdatedEntries(var14);
        }
    }

    @Override
    public void onWorldTimeUpdate(WorldTimeUpdateS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        this.client.world.setTime(var1.getTime());
        this.client.world.setTimeOfDay(var1.getTimeOfDay());
    }

    @Override
    public void onPlayerSpawnPosition(PlayerSpawnPositionS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        this.client.player.setPlayerSpawn(var1.getPos(), true);
        this.client.world.getLevelProperties().setSpawnPos(var1.getPos());
    }

    @Override
    public void onEntityAttach(EntityAttachS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        Entity var2 = this.world.getEntityById(var1.getId());
        Entity var3 = this.world.getEntityById(var1.getHoldingEntityId());
        if (var1.getAttachedEntityId() == 0) {
            boolean var4 = false;
            if (var1.getId() == this.client.player.getEntityId()) {
                var2 = this.client.player;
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
                this.client
                    .inGameHud
                    .setOverlayMessage(I18n.translate("mount.onboard", GameOptions.getFormattedNameForKeyCode(var5.sneakKey.getCode())), false);
            }
        } else if (var1.getAttachedEntityId() == 1 && var2 instanceof MobEntity) {
            if (var3 != null) {
                ((MobEntity)var2).attachLeash(var3, false);
            } else {
                ((MobEntity)var2).detachLeash(false, false);
            }
        }
    }

    @Override
    public void onEntityStatus(EntityStatusS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        Entity var2 = var1.getEntity(this.world);
        if (var2 != null) {
            if (var1.getStatus() == 21) {
                this.client.getSoundManager().play(new GuardianAttackSoundInstance((GuardianEntity)var2));
            } else {
                var2.handleStatus(var1.getStatus());
            }
        }
    }

    @Override
    public void onHealthUpdate(HealthUpdateS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        this.client.player.updateHealth(var1.getHealth());
        this.client.player.getHungerManager().setFoodLevel(var1.getFood());
        this.client.player.getHungerManager().setSaturationLevelClient(var1.getSaturation());
    }

    @Override
    public void onExperienceBarUpdate(ExperienceBarUpdateS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        this.client.player.setExperience(var1.getBarProgress(), var1.getExperienceLevel(), var1.getExperience());
    }

    @Override
    public void onPlayerRespawn(PlayerRespawnS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        if (var1.getDimensionId() != this.client.player.dimension) {
            this.positionLookSetup = false;
            Scoreboard var2 = this.world.getScoreboard();
            this.world = new ClientWorld(
                this,
                new LevelInfo(0L, var1.method_7848(), false, this.client.world.getLevelProperties().isHardcore(), var1.getGeneratorType()),
                var1.getDimensionId(),
                var1.getDifficulty(),
                this.client.profiler
            );
            this.world.setScoreboard(var2);
            this.client.connect(this.world);
            this.client.player.dimension = var1.getDimensionId();
            this.client.setScreen(new DownloadingTerrainScreen(this));
        }

        this.client.setDimensionAndSpawn(var1.getDimensionId());
        this.client.interactionManager.setGameMode(var1.method_7848());
    }

    @Override
    public void onExplosion(ExplosionS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        Explosion var2 = new Explosion(this.client.world, null, var1.getX(), var1.getY(), var1.getZ(), var1.getRadius(), var1.getAffectedBlocks());
        var2.affectWorld(true);
        this.client.player.velocityX = this.client.player.velocityX + var1.getPlayerVelocityX();
        this.client.player.velocityY = this.client.player.velocityY + var1.getPlayerVelocityY();
        this.client.player.velocityZ = this.client.player.velocityZ + var1.getPlayerVelocityZ();
    }

    @Override
    public void onOpenScreen(OpenScreenS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        ClientPlayerEntity var2 = this.client.player;
        if ("minecraft:container".equals(var1.getName())) {
            var2.openInventory(new SimpleInventory(var1.getText(), var1.getSlotCount()));
            var2.openScreenHandler.syncId = var1.getId();
        } else if ("minecraft:villager".equals(var1.getName())) {
            var2.openTradingScreen(new Merchant(var2, var1.getText()));
            var2.openScreenHandler.syncId = var1.getId();
        } else if ("EntityHorse".equals(var1.getName())) {
            Entity var3 = this.world.getEntityById(var1.getEntityId());
            if (var3 instanceof HorseBaseEntity) {
                var2.openHorseInventory((HorseBaseEntity)var3, new AnimalInventory(var1.getText(), var1.getSlotCount()));
                var2.openScreenHandler.syncId = var1.getId();
            }
        } else if (!var1.hasSlots()) {
            var2.openHandledScreen(new BlockCommunicationNameable(var1.getName(), var1.getText()));
            var2.openScreenHandler.syncId = var1.getId();
        } else {
            ClientNetworkSyncedInventory var4 = new ClientNetworkSyncedInventory(var1.getName(), var1.getText(), var1.getSlotCount());
            var2.openInventory(var4);
            var2.openScreenHandler.syncId = var1.getId();
        }
    }

    @Override
    public void onScreenHandlerSlotUpdate(ScreenHandlerSlotUpdateS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        ClientPlayerEntity var2 = this.client.player;
        if (var1.getSyncId() == -1) {
            var2.inventory.setCursorStack(var1.getItemStack());
        } else {
            boolean var3 = false;
            if (this.client.currentScreen instanceof CreativeInventoryScreen) {
                CreativeInventoryScreen var4 = (CreativeInventoryScreen)this.client.currentScreen;
                var3 = var4.getSelectedTab() != ItemGroup.INVENTORY.getIndex();
            }

            if (var1.getSyncId() == 0 && var1.getSlot() >= 36 && var1.getSlot() < 45) {
                ItemStack var5 = var2.playerScreenHandler.getSlot(var1.getSlot()).getStack();
                if (var1.getItemStack() != null && (var5 == null || var5.count < var1.getItemStack().count)) {
                    var1.getItemStack().pickupTick = 5;
                }

                var2.playerScreenHandler.setStackInSlot(var1.getSlot(), var1.getItemStack());
            } else if (var1.getSyncId() == var2.openScreenHandler.syncId && (var1.getSyncId() != 0 || !var3)) {
                var2.openScreenHandler.setStackInSlot(var1.getSlot(), var1.getItemStack());
            }
        }
    }

    @Override
    public void onGuiActionConfirm(ConfirmGuiActionS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        ScreenHandler var2 = null;
        ClientPlayerEntity var3 = this.client.player;
        if (var1.getId() == 0) {
            var2 = var3.playerScreenHandler;
        } else if (var1.getId() == var3.openScreenHandler.syncId) {
            var2 = var3.openScreenHandler;
        }

        if (var2 != null && !var1.wasAccepted()) {
            this.sendPacket(new ConfirmGuiActionC2SPacket(var1.getId(), var1.getActionId(), true));
        }
    }

    @Override
    public void onInventory(InventoryS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        ClientPlayerEntity var2 = this.client.player;
        if (var1.getScreenId() == 0) {
            var2.playerScreenHandler.updateSlotStacks(var1.getSlotStacks());
        } else if (var1.getScreenId() == var2.openScreenHandler.syncId) {
            var2.openScreenHandler.updateSlotStacks(var1.getSlotStacks());
        }
    }

    @Override
    public void onSignEditorOpen(SignEditorOpenS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        BlockEntity var2 = this.world.getBlockEntity(var1.getPos());
        if (!(var2 instanceof SignBlockEntity)) {
            var2 = new SignBlockEntity();
            var2.setWorld(this.world);
            var2.setPos(var1.getPos());
        }

        this.client.player.openEditSignScreen((SignBlockEntity)var2);
    }

    @Override
    public void onUpdateSign(UpdateSignS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        boolean var2 = false;
        if (this.client.world.blockExists(var1.getBlockPos())) {
            BlockEntity var3 = this.client.world.getBlockEntity(var1.getBlockPos());
            if (var3 instanceof SignBlockEntity) {
                SignBlockEntity var4 = (SignBlockEntity)var3;
                if (var4.isEditable()) {
                    System.arraycopy(var1.getSignText(), 0, var4.text, 0, 4);
                    var4.markDirty();
                }

                var2 = true;
            }
        }

        if (!var2 && this.client.player != null) {
            this.client
                .player
                .sendMessage(
                    new LiteralText(
                        "Unable to locate sign at " + var1.getBlockPos().getX() + ", " + var1.getBlockPos().getY() + ", " + var1.getBlockPos().getZ()
                    )
                );
        }
    }

    @Override
    public void onBlockEntityUpdate(BlockEntityUpdateS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        if (this.client.world.blockExists(var1.getPos())) {
            BlockEntity var2 = this.client.world.getBlockEntity(var1.getPos());
            int var3 = var1.getBlockEntityId();
            if (var3 == 1 && var2 instanceof MobSpawnerBlockEntity
                || var3 == 2 && var2 instanceof CommandBlockBlockEntity
                || var3 == 3 && var2 instanceof BeaconBlockEntity
                || var3 == 4 && var2 instanceof SkullBlockEntity
                || var3 == 5 && var2 instanceof FlowerPotBlockEntity
                || var3 == 6 && var2 instanceof BannerBlockEntity) {
                var2.fromNbt(var1.getNbt());
            }
        }
    }

    @Override
    public void onScreenHandlerPropertyUpdate(ScreenHandlerPropertyUpdateS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        ClientPlayerEntity var2 = this.client.player;
        if (var2.openScreenHandler != null && var2.openScreenHandler.syncId == var1.getSyncId()) {
            var2.openScreenHandler.setProperty(var1.getPropertyId(), var1.getValue());
        }
    }

    @Override
    public void onEquipmentUpdate(EntityEquipmentUpdateS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        Entity var2 = this.world.getEntityById(var1.getId());
        if (var2 != null) {
            var2.setArmorSlot(var1.getSlot(), var1.getStack());
        }
    }

    @Override
    public void onCloseScreen(CloseScreenS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        this.client.player.closeScreen();
    }

    @Override
    public void onBlockAction(BlockActionS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        this.client.world.addBlockAction(var1.getPos(), var1.getBlock(), var1.getType(), var1.getData());
    }

    @Override
    public void onBlockDestroyProgress(BlockBreakingProgressS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        this.client.world.setBlockBreakingInfo(var1.getEntityId(), var1.getPos(), var1.getProgress());
    }

    @Override
    public void onChunkMap(ChunkMapS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);

        for (int var2 = 0; var2 < var1.getXPosLength(); var2++) {
            int var3 = var1.getXPos(var2);
            int var4 = var1.getZPos(var2);
            this.world.handleChunk(var3, var4, true);
            this.world.method_1251(var3 << 4, 0, var4 << 4, (var3 << 4) + 15, 256, (var4 << 4) + 15);
            Chunk var5 = this.world.getChunk(var3, var4);
            var5.method_3895(var1.getDataBytes(var2), var1.etDataSize(var2), true);
            this.world.onRenderRegionUpdate(var3 << 4, 0, var4 << 4, (var3 << 4) + 15, 256, (var4 << 4) + 15);
            if (!(this.world.dimension instanceof OverworldDimension)) {
                var5.method_3922();
            }
        }
    }

    @Override
    public void onGameStateChange(GameStateChangeS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        ClientPlayerEntity var2 = this.client.player;
        int var3 = var1.getChangeType();
        float var4 = var1.getValue();
        int var5 = MathHelper.floor(var4 + 0.5F);
        if (var3 >= 0 && var3 < GameStateChangeS2CPacket.REASON_MESSAGES.length && GameStateChangeS2CPacket.REASON_MESSAGES[var3] != null) {
            var2.addMessage(new TranslatableText(GameStateChangeS2CPacket.REASON_MESSAGES[var3]));
        }

        if (var3 == 1) {
            this.world.getLevelProperties().setRaining(true);
            this.world.setRainGradient(0.0F);
        } else if (var3 == 2) {
            this.world.getLevelProperties().setRaining(false);
            this.world.setRainGradient(1.0F);
        } else if (var3 == 3) {
            this.client.interactionManager.setGameMode(GameMode.setGameModeWithId(var5));
        } else if (var3 == 4) {
            this.client.setScreen(new CreditsScreen());
        } else if (var3 == 5) {
            GameOptions var6 = this.client.options;
            if (var4 == 0.0F) {
                this.client.setScreen(new DemoScreen());
            } else if (var4 == 101.0F) {
                this.client
                    .inGameHud
                    .getChatHud()
                    .addMessage(
                        new TranslatableText(
                            "demo.help.movement",
                            GameOptions.getFormattedNameForKeyCode(var6.forwardKey.getCode()),
                            GameOptions.getFormattedNameForKeyCode(var6.leftKey.getCode()),
                            GameOptions.getFormattedNameForKeyCode(var6.backKey.getCode()),
                            GameOptions.getFormattedNameForKeyCode(var6.rightKey.getCode())
                        )
                    );
            } else if (var4 == 102.0F) {
                this.client
                    .inGameHud
                    .getChatHud()
                    .addMessage(new TranslatableText("demo.help.jump", GameOptions.getFormattedNameForKeyCode(var6.jumpKey.getCode())));
            } else if (var4 == 103.0F) {
                this.client
                    .inGameHud
                    .getChatHud()
                    .addMessage(new TranslatableText("demo.help.inventory", GameOptions.getFormattedNameForKeyCode(var6.inventoryKey.getCode())));
            }
        } else if (var3 == 6) {
            this.world.playSound(var2.x, var2.y + var2.getEyeHeight(), var2.z, "random.successful_hit", 0.18F, 0.45F, false);
        } else if (var3 == 7) {
            this.world.setRainGradient(var4);
        } else if (var3 == 8) {
            this.world.setThunderGradient(var4);
        } else if (var3 == 10) {
            this.world.addParticle(ParticleType.MOB_APPEARANCE, var2.x, var2.y, var2.z, 0.0, 0.0, 0.0);
            this.world.playSound(var2.x, var2.y, var2.z, "mob.guardian.curse", 1.0F, 1.0F, false);
        }
    }

    @Override
    public void onMapUpdate(MapUpdateS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        MapState var2 = FilledMapItem.getMapState(var1.getId(), this.client.world);
        var1.apply(var2);
        this.client.gameRenderer.getMapRenderer().updateTexture(var2);
    }

    @Override
    public void onWorldEvent(WorldEventS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        if (var1.isGlobal()) {
            this.client.world.method_4689(var1.getEventId(), var1.getPos(), var1.getEffectData());
        } else {
            this.client.world.syncGlobalEvent(var1.getEventId(), var1.getPos(), var1.getEffectData());
        }
    }

    @Override
    public void onStatsUpdate(StatsUpdateS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        boolean var2 = false;

        for (Entry var4 : var1.getStatMap().entrySet()) {
            Stat var5 = (Stat)var4.getKey();
            int var6 = (Integer)var4.getValue();
            if (var5.isAchievement() && var6 > 0) {
                if (this.field_7920 && this.client.player.getStatHandler().getStatLevel(var5) == 0) {
                    Achievement var7 = (Achievement)var5;
                    this.client.notification.display(var7);
                    this.client.getTwitchStreamProvider().method_7248(new AchievementMetadata(var7), 0L);
                    if (var5 == AchievementsAndCriterions.TAKING_INVENTORY) {
                        this.client.options.showInventoryAchievementHint = false;
                        this.client.options.save();
                    }
                }

                var2 = true;
            }

            this.client.player.getStatHandler().setStatLevel(this.client.player, var5, var6);
        }

        if (!this.field_7920 && !var2 && this.client.options.showInventoryAchievementHint) {
            this.client.notification.displayRaw(AchievementsAndCriterions.TAKING_INVENTORY);
        }

        this.field_7920 = true;
        if (this.client.currentScreen instanceof StatsListener) {
            ((StatsListener)this.client.currentScreen).onStatsReady();
        }
    }

    @Override
    public void onEntityPotionEffect(EntityStatusEffectS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        Entity var2 = this.world.getEntityById(var1.getEntityId());
        if (var2 instanceof LivingEntity) {
            StatusEffectInstance var3 = new StatusEffectInstance(var1.getEffectId(), var1.getDuration(), var1.getAmplifier(), false, var1.shouldShowParticles());
            var3.setPermanent(var1.isPermanent());
            ((LivingEntity)var2).addStatusEffect(var3);
        }
    }

    @Override
    public void onCombatEvent(CombatEventS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        Entity var2 = this.world.getEntityById(var1.attackerEntityId);
        LivingEntity var3 = var2 instanceof LivingEntity ? (LivingEntity)var2 : null;
        if (var1.field_11625 == class_2577.END_COMBAT) {
            long var4 = 1000 * var1.timeSinceLastAttack / 20;
            CombatMetadata var6 = new CombatMetadata(this.client.player, var3);
            this.client.getTwitchStreamProvider().method_10470(var6, 0L - var4, 0L);
        } else if (var1.field_11625 == class_2577.ENTITY_DIED) {
            Entity var7 = this.world.getEntityById(var1.entityId);
            if (var7 instanceof PlayerEntity) {
                PlayerDeathData var5 = new PlayerDeathData((PlayerEntity)var7, var3);
                var5.setDescription(var1.deathMessage);
                this.client.getTwitchStreamProvider().method_7248(var5, 0L);
            }
        }
    }

    @Override
    public void onDifficulty(DifficultyS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        this.client.world.getLevelProperties().setDifficulty(var1.getDifficulty());
        this.client.world.getLevelProperties().setDifficultyLocked(var1.isDifficultyLocked());
    }

    @Override
    public void onSetCameraEntity(SetCameraEntityS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        Entity var2 = var1.getEntity(this.world);
        if (var2 != null) {
            this.client.setCameraEntity(var2);
        }
    }

    @Override
    public void onWorldBorder(WorldBorderS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        var1.apply(this.world.getWorldBorder());
    }

    @Override
    public void onTitle(TitleS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        class_2586 var2 = var1.method_10685();
        String var3 = null;
        String var4 = null;
        String var5 = var1.getText() != null ? var1.getText().asFormattedString() : "";
        switch (var2) {
            case TITLE:
                var3 = var5;
                break;
            case SUBTITLE:
                var4 = var5;
                break;
            case RESET:
                this.client.inGameHud.setTitles("", "", -1, -1, -1);
                this.client.inGameHud.setDefaultTitleFade();
                return;
        }

        this.client.inGameHud.setTitles(var3, var4, var1.getFadeInTicks(), var1.getStayTicks(), var1.getFadeOutTicks());
    }

    @Override
    public void onChunkLoadDistance(ChunkLoadDistanceS2CPacket var1) {
        if (!this.connection.isLocal()) {
            this.connection.setCompressionThreshold(var1.getDistance());
        }
    }

    @Override
    public void onPlayerListHeader(PlayerListHeaderS2CPacket var1) {
        this.client.inGameHud.getPlayerListWidget().setHeader(var1.getHeader().asFormattedString().length() == 0 ? null : var1.getHeader());
        this.client.inGameHud.getPlayerListWidget().setFooter(var1.getFooter().asFormattedString().length() == 0 ? null : var1.getFooter());
    }

    @Override
    public void onRemoveEntityEffect(RemoveEntityStatusEffectS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        Entity var2 = this.world.getEntityById(var1.getId());
        if (var2 instanceof LivingEntity) {
            ((LivingEntity)var2).removeEffect(var1.getEffectType());
        }
    }

    @Override
    public void onPlayerList(PlayerListS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);

        for (class_2579 var3 : var1.getEntries()) {
            if (var1.method_7833() == class_2578.REMOVE_PLAYER) {
                this.playerListEntries.remove(var3.method_10671().getId());
            } else {
                PlayerListEntry var4 = (PlayerListEntry)this.playerListEntries.get(var3.method_10671().getId());
                if (var1.method_7833() == class_2578.ADD_PLAYER) {
                    var4 = new PlayerListEntry(var3);
                    this.playerListEntries.put(var4.getProfile().getId(), var4);
                }

                if (var4 != null) {
                    switch (var1.method_7833()) {
                        case ADD_PLAYER:
                            var4.setGameMode(var3.method_10673());
                            var4.setLatency(var3.method_10672());
                            break;
                        case UPDATE_GAME_MODE:
                            var4.setGameMode(var3.method_10673());
                            break;
                        case UPDATE_LATENCY:
                            var4.setLatency(var3.method_10672());
                            break;
                        case UPDATE_DISPLAY_NAME:
                            var4.setDisplayName(var3.method_10674());
                    }
                }
            }
        }
    }

    @Override
    public void onKeepAlive(KeepAliveS2CPacket var1) {
        this.sendPacket(new KeepAliveC2SPacket(var1.getId()));
    }

    @Override
    public void onPlayerAbilities(PlayerAbilitiesS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        ClientPlayerEntity var2 = this.client.player;
        var2.abilities.flying = var1.isFlying();
        var2.abilities.creativeMode = var1.isCreativeMode();
        var2.abilities.invulnerable = var1.isInvulnerable();
        var2.abilities.allowFlying = var1.allowFlying();
        var2.abilities.setFlySpeed(var1.getFlySpeed());
        var2.abilities.setWalkSpeed(var1.getFovModifier());
    }

    @Override
    public void onCommandSuggestions(CommandSuggestionsS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        String[] var2 = var1.getSuggestions();
        if (this.client.currentScreen instanceof ChatScreen) {
            ChatScreen var3 = (ChatScreen)this.client.currentScreen;
            var3.setSuggestions(var2);
        }
    }

    @Override
    public void onPlaySound(PlaySoundIdS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        this.client.world.playSound(var1.getX(), var1.getY(), var1.getZ(), var1.getSound(), var1.getVolume(), var1.getPitch(), false);
    }

    @Override
    public void onResourcePackSend(ResourcePackSendS2CPacket var1) {
        String var2 = var1.getURL();
        String var3 = var1.getHash();
        if (var2.startsWith("level://")) {
            String var4 = var2.substring("level://".length());
            File var5 = new File(this.client.runDirectory, "saves");
            File var6 = new File(var5, var4);
            if (var6.isFile()) {
                this.connection.send(new ResourcePackStatusC2SPacket(var3, class_2592.ACCEPTED));
                Futures.addCallback(this.client.getResourcePackLoader().loadServerPack(var6), new class_4755(this, var3));
            } else {
                this.connection.send(new ResourcePackStatusC2SPacket(var3, class_2592.FAILED_DOWNLOAD));
            }
        } else {
            if (this.client.getCurrentServerEntry() != null && this.client.getCurrentServerEntry().method_6849() == ServerResourcePackMode.ENABLED) {
                this.connection.send(new ResourcePackStatusC2SPacket(var3, class_2592.ACCEPTED));
                Futures.addCallback(this.client.getResourcePackLoader().downloadResourcePack(var2, var3), new class_4756(this, var3));
            } else if (this.client.getCurrentServerEntry() != null && this.client.getCurrentServerEntry().method_6849() != ServerResourcePackMode.PROMPT) {
                this.connection.send(new ResourcePackStatusC2SPacket(var3, class_2592.DECLINED));
            } else {
                this.client.submit(new class_4757(this, var3, var2));
            }
        }
    }

    @Override
    public void onUpdateEntityNbt(UpdateEntityNbtS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        Entity var2 = var1.getEntity(this.world);
        if (var2 != null) {
            var2.fromClientNbt(var1.getNbt());
        }
    }

    @Override
    public void onCustomPayload(CustomPayloadS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        if ("MC|TrList".equals(var1.getChannel())) {
            PacketByteBuf var2 = var1.getPayload();

            try {
                int var3 = var2.readInt();
                Screen var4 = this.client.currentScreen;
                if (var4 != null && var4 instanceof VillagerTradingScreen && var3 == this.client.player.openScreenHandler.syncId) {
                    Trader var5 = ((VillagerTradingScreen)var4).getTrader();
                    TraderOfferList var6 = TraderOfferList.fromPacket(var2);
                    var5.setTraderOfferList(var6);
                }
            } catch (IOException var10) {
                LOGGER.error("Couldn't load trade info", var10);
            } finally {
                var2.release();
            }
        } else if ("MC|Brand".equals(var1.getChannel())) {
            this.client.player.setServerBrand(var1.getPayload().readString(32767));
        } else if ("MC|BOpen".equals(var1.getChannel())) {
            ItemStack var12 = this.client.player.getMainHandStack();
            if (var12 != null && var12.getItem() == Items.WRITTEN_BOOK) {
                this.client.setScreen(new BookEditScreen(this.client.player, var12, false));
            }
        }
    }

    @Override
    public void onScoreboardObjectiveUpdate(ScoreboardObjectiveUpdateS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        Scoreboard var2 = this.world.getScoreboard();
        if (var1.getMode() == 0) {
            ScoreboardObjective var3 = var2.method_4884(var1.getName(), ScoreboardCriterion.DUMMY);
            var3.setDisplayName(var1.getDisplayName());
            var3.method_9350(var1.method_10682());
        } else {
            ScoreboardObjective var4 = var2.getNullableObjective(var1.getName());
            if (var1.getMode() == 1) {
                var2.removeObjective(var4);
            } else if (var1.getMode() == 2) {
                var4.setDisplayName(var1.getDisplayName());
                var4.method_9350(var1.method_10682());
            }
        }
    }

    @Override
    public void onScoreboardPlayerUpdate(ScoreboardPlayerUpdateS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        Scoreboard var2 = this.world.getScoreboard();
        ScoreboardObjective var3 = var2.getNullableObjective(var1.getObjectiveName());
        if (var1.method_7897() == class_2584.CHANGE) {
            ScoreboardPlayerScore var4 = var2.getPlayerScore(var1.getPlayerName(), var3);
            var4.setScore(var1.getScore());
        } else if (var1.method_7897() == class_2584.REMOVE) {
            if (ChatUtil.isEmpty(var1.getObjectiveName())) {
                var2.resetPlayerScore(var1.getPlayerName(), null);
            } else if (var3 != null) {
                var2.resetPlayerScore(var1.getPlayerName(), var3);
            }
        }
    }

    @Override
    public void onScoreboardDisplay(ScoreboardDisplayS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        Scoreboard var2 = this.world.getScoreboard();
        if (var1.getName().length() == 0) {
            var2.setObjectiveSlot(var1.getSlot(), null);
        } else {
            ScoreboardObjective var3 = var2.getNullableObjective(var1.getName());
            var2.setObjectiveSlot(var1.getSlot(), var3);
        }
    }

    @Override
    public void onTeam(TeamS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        Scoreboard var2 = this.world.getScoreboard();
        Team var3;
        if (var1.getMode() == 0) {
            var3 = var2.addTeam(var1.getTeamName());
        } else {
            var3 = var2.getTeam(var1.getTeamName());
        }

        if (var1.getMode() == 0 || var1.getMode() == 2) {
            var3.setDisplayName(var1.getDisplayName());
            var3.setPrefix(var1.getPlayerPrefix());
            var3.setSuffix(var1.getNameTagVisibilityRule());
            var3.setFormatting(Formatting.byColorIndex(var1.getFormatting()));
            var3.setFriendlyFlagsBitwise(var1.getFlags());
            class_2290 var4 = class_2290.method_9366(var1.getVisibilityRule());
            if (var4 != null) {
                var3.method_9353(var4);
            }
        }

        if (var1.getMode() == 0 || var1.getMode() == 3) {
            for (String var5 : var1.getPlayerList()) {
                var2.addPlayerToTeam(var5, var1.getTeamName());
            }
        }

        if (var1.getMode() == 4) {
            for (String var8 : var1.getPlayerList()) {
                var2.removePlayerFromTeam(var8, var3);
            }
        }

        if (var1.getMode() == 1) {
            var2.removeTeam(var3);
        }
    }

    @Override
    public void onParticle(ParticleS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        if (var1.getCount() == 0) {
            double var2 = var1.getSpeed() * var1.getOffsetX();
            double var4 = var1.getSpeed() * var1.getOffsetY();
            double var6 = var1.getSpeed() * var1.getOffsetZ();

            try {
                this.world.addParticle(var1.getParameters(), var1.isLongDistance(), var1.getX(), var1.getY(), var1.getZ(), var2, var4, var6, var1.getArgs());
            } catch (Throwable var17) {
                LOGGER.warn("Could not spawn particle effect " + var1.getParameters());
            }
        } else {
            for (int var18 = 0; var18 < var1.getCount(); var18++) {
                double var3 = this.random.nextGaussian() * var1.getOffsetX();
                double var5 = this.random.nextGaussian() * var1.getOffsetY();
                double var7 = this.random.nextGaussian() * var1.getOffsetZ();
                double var9 = this.random.nextGaussian() * var1.getSpeed();
                double var11 = this.random.nextGaussian() * var1.getSpeed();
                double var13 = this.random.nextGaussian() * var1.getSpeed();

                try {
                    this.world
                        .addParticle(
                            var1.getParameters(),
                            var1.isLongDistance(),
                            var1.getX() + var3,
                            var1.getY() + var5,
                            var1.getZ() + var7,
                            var9,
                            var11,
                            var13,
                            var1.getArgs()
                        );
                } catch (Throwable var16) {
                    LOGGER.warn("Could not spawn particle effect " + var1.getParameters());
                    return;
                }
            }
        }
    }

    @Override
    public void onEntityAttributes(EntityAttributesS2CPacket var1) {
        NetworkThreadUtils.forceMainThread(var1, this, this.client);
        Entity var2 = this.world.getEntityById(var1.getEntityId());
        if (var2 != null) {
            if (!(var2 instanceof LivingEntity)) {
                throw new IllegalStateException("Server tried to update attributes of a non-living entity (actually: " + var2 + ")");
            }

            AbstractEntityAttributeContainer var3 = ((LivingEntity)var2).getAttributeContainer();

            for (class_1692 var5 : var1.getEntries()) {
                EntityAttributeInstance var6 = var3.get(var5.method_6058());
                if (var6 == null) {
                    var6 = var3.register(new ClampedEntityAttribute(null, var5.method_6058(), 0.0, Double.MIN_NORMAL, Double.MAX_VALUE));
                }

                var6.setBaseValue(var5.method_6059());
                var6.clearModifiers();

                for (AttributeModifier var8 : var5.method_6060()) {
                    var6.addModifier(var8);
                }
            }
        }
    }

    public ClientConnection getClientConnection() {
        return this.connection;
    }

    public Collection getPlayerList() {
        return this.playerListEntries.values();
    }

    public PlayerListEntry getPlayerListEntry(UUID var1) {
        return (PlayerListEntry)this.playerListEntries.get(var1);
    }

    public PlayerListEntry getPlayerListEntry(String var1) {
        for (PlayerListEntry var3 : this.playerListEntries.values()) {
            if (var3.getProfile().getName().equals(var1)) {
                return var3;
            }
        }

        return null;
    }

    public GameProfile getProfile() {
        return this.profile;
    }
}

