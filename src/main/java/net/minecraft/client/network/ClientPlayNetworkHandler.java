package net.minecraft.client.network;

import com.google.common.base.Charsets;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.InsecureTextureException;
import com.mojang.authlib.minecraft.InsecureTextureException.OutdatedTextureException;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.Achievement;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.DropperBlockEntity;
import net.minecraft.block.entity.FlowerPotBlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_1846;
import net.minecraft.client.class_482;
import net.minecraft.client.class_5014;
import net.minecraft.client.gui.StatsListener;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.CreditsScreen;
import net.minecraft.client.gui.screen.DemoScreen;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.VillagerTradingScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.multiplayer.ServerResourcePackMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.particle.DamageParticle;
import net.minecraft.client.particle.ItemPickupParticle;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.twitch.AchievementMetadata;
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
import net.minecraft.item.map.MapState;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkState;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.c2s.play.ConfirmGuiActionC2SPacket;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.play.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerPositionLookC2SPacket;
import net.minecraft.network.packet.s2c.play.BedSleepS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockActionS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockBreakingProgressS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkDataS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkMapS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkRenderDistanceCenterS2CPacket;
import net.minecraft.network.packet.s2c.play.CloseScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.CommandSuggestionsS2CPacket;
import net.minecraft.network.packet.s2c.play.ConfirmGuiActionS2CPacket;
import net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket;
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
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerSpawnPositionS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerSpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.RemoveEntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardDisplayS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardObjectiveUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardPlayerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerPropertyUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.SignEditorOpenS2CPacket;
import net.minecraft.network.packet.s2c.play.StatsUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.TeamS2CPacket;
import net.minecraft.network.packet.s2c.play.UpdateSignS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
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
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.village.TraderOfferList;
import net.minecraft.world.GameMode;
import net.minecraft.world.PersistentStateManager;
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
    private MinecraftClient client;
    private ClientWorld world;
    private boolean positionLookSetup;
    public PersistentStateManager stateManager = new PersistentStateManager(null);
    private Map playerListEntries = new HashMap();
    public List field_7911 = new ArrayList();
    public int maxPlayers = 20;
    private Screen loginScreen;
    private boolean field_7920 = false;
    private Random random = new Random();

    public ClientPlayNetworkHandler(MinecraftClient var1, Screen var2, ClientConnection var3) {
        this.client = var1;
        this.loginScreen = var2;
        this.connection = var3;
    }

    public void clearWorld() {
        this.world = null;
    }

    @Override
    public void tick() {
    }

    @Override
    public void onGameJoin(GameJoinS2CPacket var1) {
        this.client.interactionManager = new ClientPlayerInteractionManager(this.client, this);
        this.world = new ClientWorld(
            this,
            new LevelInfo(0L, var1.getGameMode(), false, var1.isHardcore(), var1.getGeneratorType()),
            var1.getChunkLoadDistance(),
            var1.getDifficulty(),
            this.client.profiler
        );
        this.world.isClient = true;
        this.client.connect(this.world);
        this.client.field_3805.dimension = var1.getChunkLoadDistance();
        this.client.setScreen(new DownloadingTerrainScreen(this));
        this.client.field_3805.setEntityId(var1.getEntityId());
        this.maxPlayers = var1.getMaxPlayers();
        this.client.interactionManager.setGameMode(var1.getGameMode());
        this.client.options.onPlayerModelPartChange();
        this.connection.send(new CustomPayloadC2SPacket("MC|Brand", ClientBrandRetriever.getClientModName().getBytes(Charsets.UTF_8)));
    }

    @Override
    public void onEntitySpawn(EntitySpawnS2CPacket var1) {
        double var2 = var1.getX() / 32.0;
        double var4 = var1.getY() / 32.0;
        double var6 = var1.getZ() / 32.0;
        Entity var8 = null;
        if (var1.getEntityData() == 10) {
            var8 = AbstractMinecartEntity.method_5410(this.world, var2, var4, var6, var1.getDataId());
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
            var8 = new ItemFrameEntity(this.world, (int)var2, (int)var4, (int)var6, var1.getDataId());
            var1.setDataId(0);
        } else if (var1.getEntityData() == 77) {
            var8 = new LeashKnotEntity(this.world, (int)var2, (int)var4, (int)var6);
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
        } else if (var1.getEntityData() == 51) {
            var8 = new EndCrystalEntity(this.world, var2, var4, var6);
        } else if (var1.getEntityData() == 2) {
            var8 = new ItemEntity(this.world, var2, var4, var6);
        } else if (var1.getEntityData() == 70) {
            var8 = new FallingBlockEntity(this.world, var2, var4, var6, Block.getById(var1.getDataId() & 65535), var1.getDataId() >> 16);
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
                    if (var13 instanceof LivingEntity) {
                        AbstractArrowEntity var14 = (AbstractArrowEntity)var8;
                        var14.owner = var13;
                    }
                }

                var8.setVelocityClient(var1.getVelocityX() / 8000.0, var1.getVelocityY() / 8000.0, var1.getVelocityZ() / 8000.0);
            }
        }
    }

    @Override
    public void onExperienceOrbSpawn(ExperienceOrbSpawnS2CPacket var1) {
        ExperienceOrbEntity var2 = new ExperienceOrbEntity(this.world, var1.getX(), var1.getY(), var1.getZ(), var1.getExperience());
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
        PaintingEntity var2 = new PaintingEntity(this.world, var1.method_7655(), var1.method_7656(), var1.method_7657(), var1.method_7658(), var1.getName());
        this.world.addEntity(var1.getId(), var2);
    }

    @Override
    public void onVelocityUpdate(EntityVelocityUpdateS2CPacket var1) {
        Entity var2 = this.world.getEntityById(var1.getId());
        if (var2 != null) {
            var2.setVelocityClient(var1.getVelocityX() / 8000.0, var1.getVelocityY() / 8000.0, var1.getVelocityZ() / 8000.0);
        }
    }

    @Override
    public void onEntityTrackerUpdate(EntityTrackerUpdateS2CPacket var1) {
        Entity var2 = this.world.getEntityById(var1.getId());
        if (var2 != null && var1.getTrackedValues() != null) {
            var2.getDataTracker().writeUpdatedEntries(var1.getTrackedValues());
        }
    }

    @Override
    public void onPlayerSpawn(PlayerSpawnS2CPacket var1) {
        double var2 = var1.getX() / 32.0;
        double var4 = var1.getY() / 32.0;
        double var6 = var1.getZ() / 32.0;
        float var8 = var1.getYaw() * 360 / 256.0F;
        float var9 = var1.getPitch() * 360 / 256.0F;
        GameProfile var10 = var1.method_7663();
        if (this.world.getPlayerByUuid(var10.getId()) != null) {
            this.connection.disconnect(new TranslatableText("disconnect.genericReason", "Server sent invalid player data."));
        }

        if (this.connection.method_22353() && this.client.getCurrentServerEntry() != null && !this.client.getCurrentServerEntry().isLocal()) {
            try {
                this.client.getSessionService().getTextures(var10, true);
            } catch (InsecureTextureException var14) {
                if (!(var14 instanceof OutdatedTextureException)) {
                    this.connection.disconnect(new TranslatableText("disconnect.genericReason", "Outdated server! Pretending to be 1.7.8"));
                }
            }
        }

        OtherClientPlayerEntity var11 = new OtherClientPlayerEntity(this.client.world, var1.method_7663());
        var11.prevX = var11.prevTickX = var11.trackedX = var1.getX();
        var11.prevY = var11.prevTickY = var11.trackedY = var1.getY();
        var11.prevZ = var11.prevTickZ = var11.trackedZ = var1.getZ();
        int var12 = var1.getHandStackId();
        if (var12 == 0) {
            var11.inventory.main[var11.inventory.selectedSlot] = null;
        } else {
            var11.inventory.main[var11.inventory.selectedSlot] = new ItemStack(Item.byRawId(var12), 1, 0);
        }

        var11.updatePositionAndAngles(var2, var4, var6, var8, var9);
        this.world.addEntity(var1.getId(), var11);
        List var13 = var1.getDataTrackerEntries();
        if (var13 != null) {
            var11.getDataTracker().writeUpdatedEntries(var13);
        }
    }

    @Override
    public void onEntityPosition(EntityPositionS2CPacket var1) {
        Entity var2 = this.world.getEntityById(var1.getId());
        if (var2 != null) {
            var2.trackedX = var1.getX();
            var2.trackedY = var1.getY();
            var2.trackedZ = var1.getZ();
            double var3 = var2.trackedX / 32.0;
            double var5 = var2.trackedY / 32.0 + 0.015625;
            double var7 = var2.trackedZ / 32.0;
            float var9 = var1.getYaw() * 360 / 256.0F;
            float var10 = var1.getPitch() * 360 / 256.0F;
            var2.method_2488(var3, var5, var7, var9, var10, 3);
        }
    }

    @Override
    public void onHeldItemChange(HeldItemChangeS2CPacket var1) {
        if (var1.getSlot() >= 0 && var1.getSlot() < PlayerInventory.getHotbarSize()) {
            this.client.field_3805.inventory.selectedSlot = var1.getSlot();
        }
    }

    @Override
    public void onEntityUpdate(EntityS2CPacket var1) {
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
            var2.method_2488(var3, var5, var7, var9, var10, 3);
        }
    }

    @Override
    public void onEntitySetHeadYaw(EntitySetHeadYawS2CPacket var1) {
        Entity var2 = var1.getEntity(this.world);
        if (var2 != null) {
            float var3 = var1.getHeadYaw() * 360 / 256.0F;
            var2.setHeadYaw(var3);
        }
    }

    @Override
    public void onEntitiesDestroy(EntitiesDestroyS2CPacket var1) {
        for (int var2 = 0; var2 < var1.getEntityIds().length; var2++) {
            this.world.removeEntity(var1.getEntityIds()[var2]);
        }
    }

    @Override
    public void onPlayerPositionLook(PlayerPositionLookS2CPacket var1) {
        ControllablePlayerEntity var2 = this.client.field_3805;
        double var3 = var1.getX();
        double var5 = var1.getY();
        double var7 = var1.getZ();
        float var9 = var1.getYaw();
        float var10 = var1.getPitch();
        var2.field_3214 = 0.0F;
        var2.velocityX = var2.velocityY = var2.velocityZ = 0.0;
        var2.updatePositionAndAngles(var3, var5, var7, var9, var10);
        this.connection
            .send(new PlayerPositionLookC2SPacket(var2.x, var2.boundingBox.minY, var2.y, var2.z, var1.getYaw(), var1.getPitch(), var1.method_7546()));
        if (!this.positionLookSetup) {
            this.client.field_3805.prevX = this.client.field_3805.x;
            this.client.field_3805.prevY = this.client.field_3805.y;
            this.client.field_3805.prevZ = this.client.field_3805.z;
            this.positionLookSetup = true;
            this.client.setScreen(null);
        }
    }

    @Override
    public void onChunkDeltaUpdate(ChunkDeltaUpdateS2CPacket var1) {
        int var2 = var1.method_7706().x * 16;
        int var3 = var1.method_7706().z * 16;
        if (var1.method_7707() != null) {
            DataInputStream var4 = new DataInputStream(new ByteArrayInputStream(var1.method_7707()));

            try {
                for (int var5 = 0; var5 < var1.method_7708(); var5++) {
                    short var6 = var4.readShort();
                    short var7 = var4.readShort();
                    int var8 = var7 >> 4 & 4095;
                    int var9 = var7 & 15;
                    int var10 = var6 >> 12 & 15;
                    int var11 = var6 >> 8 & 15;
                    int var12 = var6 & 255;
                    this.world.method_1257(var10 + var2, var12, var11 + var3, Block.getById(var8), var9);
                }
            } catch (IOException var13) {
            }
        }
    }

    @Override
    public void onChunkData(ChunkDataS2CPacket var1) {
        if (var1.shouldLoad()) {
            if (var1.method_7760() == 0) {
                this.world.handleChunk(var1.getChunkX(), var1.getChunkZ(), false);
                return;
            }

            this.world.handleChunk(var1.getChunkX(), var1.getChunkZ(), true);
        }

        this.world.method_1251(var1.getChunkX() << 4, 0, var1.getChunkZ() << 4, (var1.getChunkX() << 4) + 15, 256, (var1.getChunkZ() << 4) + 15);
        Chunk var2 = this.world.getChunk(var1.getChunkX(), var1.getChunkZ());
        var2.method_3895(var1.method_7757(), var1.method_7760(), var1.method_7761(), var1.shouldLoad());
        this.world.onRenderRegionUpdate(var1.getChunkX() << 4, 0, var1.getChunkZ() << 4, (var1.getChunkX() << 4) + 15, 256, (var1.getChunkZ() << 4) + 15);
        if (!var1.shouldLoad() || !(this.world.dimension instanceof OverworldDimension)) {
            var2.method_3922();
        }
    }

    @Override
    public void onBlockUpdate(BlockUpdateS2CPacket var1) {
        this.world.method_1257(var1.getX(), var1.getY(), var1.getZ(), var1.getBlock(), var1.getBlockData());
    }

    @Override
    public void onDisconnect(DisconnectS2CPacket var1) {
        this.connection.disconnect(var1.getReason());
    }

    @Override
    public void onDisconnected(Text var1) {
        this.client.connect(null);
        if (this.loginScreen != null) {
            this.client.setScreen(new class_5014(this.loginScreen, "disconnect.lost", var1));
        } else {
            this.client.setScreen(new DisconnectedScreen(new MultiplayerScreen(new TitleScreen()), "disconnect.lost", var1));
        }
    }

    public void sendPacket(Packet var1) {
        this.connection.send(var1);
    }

    @Override
    public void onChunkRenderDistanceCenter(ChunkRenderDistanceCenterS2CPacket var1) {
        Entity var2 = this.world.getEntityById(var1.getChunkX());
        LivingEntity var3 = (LivingEntity)this.world.getEntityById(var1.getChunkZ());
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
            this.world.removeEntity(var1.getChunkX());
        }
    }

    @Override
    public void onChatMessage(ChatMessageS2CPacket var1) {
        this.client.inGameHud.getChatHud().addMessage(var1.getMessage());
    }

    @Override
    public void onEntityAnimation(EntityAnimationS2CPacket var1) {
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
                this.client.particleManager.addParticle(new DamageParticle(this.client.world, var2));
            } else if (var1.getAnimationId() == 5) {
                DamageParticle var5 = new DamageParticle(this.client.world, var2, "magicCrit");
                this.client.particleManager.addParticle(var5);
            }
        }
    }

    @Override
    public void onBedSleep(BedSleepS2CPacket var1) {
        var1.getPlayer(this.world).method_3152(var1.getX(), var1.getY(), var1.getZ());
    }

    @Override
    public void onMobSpawn(MobSpawnS2CPacket var1) {
        double var2 = var1.getX() / 32.0;
        double var4 = var1.getY() / 32.0;
        double var6 = var1.getZ() / 32.0;
        float var8 = var1.getYaw() * 360 / 256.0F;
        float var9 = var1.getPitch() * 360 / 256.0F;
        LivingEntity var10 = (LivingEntity)EntityType.createInstanceFromRawId(var1.getEntityTypeId(), this.client.world);
        var10.trackedX = var1.getX();
        var10.trackedY = var1.getY();
        var10.trackedZ = var1.getZ();
        var10.headYaw = var1.getHeadYaw() * 360 / 256.0F;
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
        this.client.world.setTime(var1.getTime());
        this.client.world.setTimeOfDay(var1.getTimeOfDay());
    }

    @Override
    public void onPlayerSpawnPosition(PlayerSpawnPositionS2CPacket var1) {
        this.client.field_3805.method_4573(new BlockPos(var1.method_7899(), var1.method_7900(), var1.method_7901()), true);
        this.client.world.getLevelProperties().setSpawnPos(var1.method_7899(), var1.method_7900(), var1.method_7901());
    }

    @Override
    public void onEntityAttach(EntityAttachS2CPacket var1) {
        Entity var2 = this.world.getEntityById(var1.getId());
        Entity var3 = this.world.getEntityById(var1.getHoldingEntityId());
        if (var1.getAttachedEntityId() == 0) {
            boolean var4 = false;
            if (var1.getId() == this.client.field_3805.getEntityId()) {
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
                this.client
                    .inGameHud
                    .setOverlayMessage(I18n.translate("mount.onboard", GameOptions.getFormattedNameForKeyCode(var5.sneakKey.getCode())), false);
            }
        } else if (var1.getAttachedEntityId() == 1 && var2 != null && var2 instanceof MobEntity) {
            if (var3 != null) {
                ((MobEntity)var2).attachLeash(var3, false);
            } else {
                ((MobEntity)var2).detachLeash(false, false);
            }
        }
    }

    @Override
    public void onEntityStatus(EntityStatusS2CPacket var1) {
        Entity var2 = var1.getEntity(this.world);
        if (var2 != null) {
            var2.handleStatus(var1.getStatus());
        }
    }

    @Override
    public void onHealthUpdate(HealthUpdateS2CPacket var1) {
        this.client.field_3805.updateHealth(var1.getHealth());
        this.client.field_3805.getHungerManager().setFoodLevel(var1.getFood());
        this.client.field_3805.getHungerManager().setSaturationLevelClient(var1.getSaturation());
    }

    @Override
    public void onExperienceBarUpdate(ExperienceBarUpdateS2CPacket var1) {
        this.client.field_3805.setExperience(var1.getBarProgress(), var1.getExperienceLevel(), var1.getExperience());
    }

    @Override
    public void onPlayerRespawn(PlayerRespawnS2CPacket var1) {
        if (var1.getDimensionId() != this.client.field_3805.dimension) {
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
            this.world.isClient = true;
            this.client.connect(this.world);
            this.client.field_3805.dimension = var1.getDimensionId();
            this.client.setScreen(new DownloadingTerrainScreen(this));
        }

        this.client.setDimensionAndSpawn(var1.getDimensionId());
        this.client.interactionManager.setGameMode(var1.method_7848());
    }

    @Override
    public void onExplosion(ExplosionS2CPacket var1) {
        Explosion var2 = new Explosion(this.client.world, null, var1.getX(), var1.getY(), var1.getZ(), var1.getRadius());
        var2.affectedBlocks = var1.getAffectedBlocks();
        var2.affectWorld(true);
        this.client.field_3805.velocityX = this.client.field_3805.velocityX + var1.getPlayerVelocityX();
        this.client.field_3805.velocityY = this.client.field_3805.velocityY + var1.getPlayerVelocityY();
        this.client.field_3805.velocityZ = this.client.field_3805.velocityZ + var1.getPlayerVelocityZ();
    }

    @Override
    public void onOpenScreen(OpenScreenS2CPacket var1) {
        ControllablePlayerEntity var2 = this.client.field_3805;
        switch (var1.method_7716()) {
            case 0:
                var2.openInventory(new SimpleInventory(var1.getName(), var1.hasSlots(), var1.getSlotCount()));
                var2.openScreenHandler.syncId = var1.getId();
                break;
            case 1:
                var2.method_3173(MathHelper.floor(var2.x), MathHelper.floor(var2.y), MathHelper.floor(var2.z));
                var2.openScreenHandler.syncId = var1.getId();
                break;
            case 2:
                FurnaceBlockEntity var4 = new FurnaceBlockEntity();
                if (var1.hasSlots()) {
                    var4.setCustomName(var1.getName());
                }

                var2.method_3156(var4);
                var2.openScreenHandler.syncId = var1.getId();
                break;
            case 3:
                DispenserBlockEntity var7 = new DispenserBlockEntity();
                if (var1.hasSlots()) {
                    var7.setCustomName(var1.getName());
                }

                var2.method_3155(var7);
                var2.openScreenHandler.syncId = var1.getId();
                break;
            case 4:
                var2.method_3198(MathHelper.floor(var2.x), MathHelper.floor(var2.y), MathHelper.floor(var2.z), var1.hasSlots() ? var1.getName() : null);
                var2.openScreenHandler.syncId = var1.getId();
                break;
            case 5:
                BrewingStandBlockEntity var5 = new BrewingStandBlockEntity();
                if (var1.hasSlots()) {
                    var5.setCustomName(var1.getName());
                }

                var2.method_3154(var5);
                var2.openScreenHandler.syncId = var1.getId();
                break;
            case 6:
                var2.method_3168(new Merchant(var2), var1.hasSlots() ? var1.getName() : null);
                var2.openScreenHandler.syncId = var1.getId();
                break;
            case 7:
                BeaconBlockEntity var8 = new BeaconBlockEntity();
                var2.method_4571(var8);
                if (var1.hasSlots()) {
                    var8.setCustomName(var1.getName());
                }

                var2.openScreenHandler.syncId = var1.getId();
                break;
            case 8:
                var2.method_4578(MathHelper.floor(var2.x), MathHelper.floor(var2.y), MathHelper.floor(var2.z));
                var2.openScreenHandler.syncId = var1.getId();
                break;
            case 9:
                HopperBlockEntity var3 = new HopperBlockEntity();
                if (var1.hasSlots()) {
                    var3.setCustomName(var1.getName());
                }

                var2.method_5442(var3);
                var2.openScreenHandler.syncId = var1.getId();
                break;
            case 10:
                DropperBlockEntity var6 = new DropperBlockEntity();
                if (var1.hasSlots()) {
                    var6.setCustomName(var1.getName());
                }

                var2.method_3155(var6);
                var2.openScreenHandler.syncId = var1.getId();
                break;
            case 11:
                Entity var9 = this.world.getEntityById(var1.getEntityId());
                if (var9 != null && var9 instanceof HorseBaseEntity) {
                    var2.openHorseInventory((HorseBaseEntity)var9, new AnimalInventory(var1.getName(), var1.hasSlots(), var1.getSlotCount()));
                    var2.openScreenHandler.syncId = var1.getId();
                }
        }
    }

    @Override
    public void onScreenHandlerSlotUpdate(ScreenHandlerSlotUpdateS2CPacket var1) {
        ControllablePlayerEntity var2 = this.client.field_3805;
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
        ScreenHandler var2 = null;
        ControllablePlayerEntity var3 = this.client.field_3805;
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
        ControllablePlayerEntity var2 = this.client.field_3805;
        if (var1.getScreenId() == 0) {
            var2.playerScreenHandler.updateSlotStacks(var1.getSlotStacks());
        } else if (var1.getScreenId() == var2.openScreenHandler.syncId) {
            var2.openScreenHandler.updateSlotStacks(var1.getSlotStacks());
        }
    }

    @Override
    public void onSignEditorOpen(SignEditorOpenS2CPacket var1) {
        BlockEntity var2 = this.world.getBlockEntity(var1.method_7815(), var1.method_7816(), var1.method_7817());
        if (var2 == null) {
            var2 = new SignBlockEntity();
            var2.setWorld(this.world);
            var2.x = var1.method_7815();
            var2.y = var1.method_7816();
            var2.z = var1.method_7817();
        }

        this.client.field_3805.method_4572(var2);
    }

    @Override
    public void onUpdateSign(UpdateSignS2CPacket var1) {
        boolean var2 = false;
        if (this.client.world.isPosLoaded(var1.method_7906(), var1.method_7907(), var1.method_7908())) {
            BlockEntity var3 = this.client.world.getBlockEntity(var1.method_7906(), var1.method_7907(), var1.method_7908());
            if (var3 instanceof SignBlockEntity) {
                SignBlockEntity var4 = (SignBlockEntity)var3;
                if (var4.isEditable()) {
                    for (int var5 = 0; var5 < 4; var5++) {
                        var4.field_560[var5] = var1.method_7909()[var5];
                    }

                    var4.markDirty();
                }

                var2 = true;
            }
        }

        if (!var2 && this.client.field_3805 != null) {
            this.client
                .field_3805
                .sendMessage(new LiteralText("Unable to locate sign at " + var1.method_7906() + ", " + var1.method_7907() + ", " + var1.method_7908()));
        }
    }

    @Override
    public void onBlockEntityUpdate(BlockEntityUpdateS2CPacket var1) {
        if (this.client.world.isPosLoaded(var1.getX(), var1.getY(), var1.getZ())) {
            BlockEntity var2 = this.client.world.getBlockEntity(var1.getX(), var1.getY(), var1.getZ());
            if (var2 != null) {
                if (var1.getBlockEntityId() == 1 && var2 instanceof MobSpawnerBlockEntity) {
                    var2.fromNbt(var1.getNbt());
                } else if (var1.getBlockEntityId() == 2 && var2 instanceof CommandBlockBlockEntity) {
                    var2.fromNbt(var1.getNbt());
                } else if (var1.getBlockEntityId() == 3 && var2 instanceof BeaconBlockEntity) {
                    var2.fromNbt(var1.getNbt());
                } else if (var1.getBlockEntityId() == 4 && var2 instanceof SkullBlockEntity) {
                    var2.fromNbt(var1.getNbt());
                } else if (var1.getBlockEntityId() == 5 && var2 instanceof FlowerPotBlockEntity) {
                    var2.fromNbt(var1.getNbt());
                }
            }
        }
    }

    @Override
    public void onScreenHandlerPropertyUpdate(ScreenHandlerPropertyUpdateS2CPacket var1) {
        ControllablePlayerEntity var2 = this.client.field_3805;
        if (var2.openScreenHandler != null && var2.openScreenHandler.syncId == var1.getSyncId()) {
            var2.openScreenHandler.setProperty(var1.getPropertyId(), var1.getValue());
        }
    }

    @Override
    public void onEquipmentUpdate(EntityEquipmentUpdateS2CPacket var1) {
        Entity var2 = this.world.getEntityById(var1.getId());
        if (var2 != null) {
            var2.setArmorSlot(var1.getSlot(), var1.getStack());
        }
    }

    @Override
    public void onCloseScreen(CloseScreenS2CPacket var1) {
        this.client.field_3805.method_4279();
    }

    @Override
    public void onBlockAction(BlockActionS2CPacket var1) {
        this.client.world.method_3654(var1.getX(), var1.getY(), var1.getZ(), var1.getBlock(), var1.getType(), var1.getData());
    }

    @Override
    public void onBlockDestroyProgress(BlockBreakingProgressS2CPacket var1) {
        this.client.world.method_3698(var1.getEntityId(), var1.getX(), var1.getY(), var1.getZ(), var1.getProgress());
    }

    @Override
    public void onChunkMap(ChunkMapS2CPacket var1) {
        for (int var2 = 0; var2 < var1.getXPosLength(); var2++) {
            int var3 = var1.getXPos(var2);
            int var4 = var1.getZPos(var2);
            this.world.handleChunk(var3, var4, true);
            this.world.method_1251(var3 << 4, 0, var4 << 4, (var3 << 4) + 15, 256, (var4 << 4) + 15);
            Chunk var5 = this.world.getChunk(var3, var4);
            var5.method_3895(var1.getDataBytes(var2), var1.method_7769()[var2], var1.method_7770()[var2], true);
            this.world.onRenderRegionUpdate(var3 << 4, 0, var4 << 4, (var3 << 4) + 15, 256, (var4 << 4) + 15);
            if (!(this.world.dimension instanceof OverworldDimension)) {
                var5.method_3922();
            }
        }
    }

    @Override
    public void onGameStateChange(GameStateChangeS2CPacket var1) {
        ControllablePlayerEntity var2 = this.client.field_3805;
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
        }
    }

    @Override
    public void onMapUpdate(MapUpdateS2CPacket var1) {
        MapState var2 = FilledMapItem.getMapState(var1.getId(), this.client.world);
        var2.method_185(var1.method_7805());
        this.client.gameRenderer.getMapRenderer().updateTexture(var2);
    }

    @Override
    public void onWorldEvent(WorldEventS2CPacket var1) {
        if (var1.isGlobal()) {
            this.client.world.dispatchWorldEvent(var1.getEventId(), var1.method_7775(), var1.method_7776(), var1.method_7777(), var1.getEffectData());
        } else {
            this.client.world.dispatchEvent(var1.getEventId(), var1.method_7775(), var1.method_7776(), var1.method_7777(), var1.getEffectData());
        }
    }

    @Override
    public void onStatsUpdate(StatsUpdateS2CPacket var1) {
        boolean var2 = false;

        for (Entry var4 : var1.getStatMap().entrySet()) {
            Stat var5 = (Stat)var4.getKey();
            int var6 = (Integer)var4.getValue();
            if (var5.isAchievement() && var6 > 0) {
                if (this.field_7920 && this.client.field_3805.method_6844().getStatLevel(var5) == 0) {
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

            this.client.field_3805.method_6844().setStatLevel(this.client.field_3805, var5, var6);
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
        Entity var2 = this.world.getEntityById(var1.getEntityId());
        if (var2 instanceof LivingEntity) {
            StatusEffectInstance var3 = new StatusEffectInstance(var1.getEffectId(), var1.getDuration(), var1.getAmplifier());
            var3.setPermanent(var1.isPermanent());
            ((LivingEntity)var2).addStatusEffect(var3);
        }
    }

    @Override
    public void onRemoveEntityEffect(RemoveEntityStatusEffectS2CPacket var1) {
        Entity var2 = this.world.getEntityById(var1.getId());
        if (var2 instanceof LivingEntity) {
            ((LivingEntity)var2).removeEffect(var1.getEffectType());
        }
    }

    @Override
    public void onPlayerList(PlayerListS2CPacket var1) {
        class_482 var2 = (class_482)this.playerListEntries.get(var1.method_7832());
        if (var2 == null && var1.method_7833()) {
            var2 = new class_482(var1.method_7832());
            this.playerListEntries.put(var1.method_7832(), var2);
            this.field_7911.add(var2);
        }

        if (var2 != null && !var1.method_7833()) {
            this.playerListEntries.remove(var1.method_7832());
            this.field_7911.remove(var2);
        }

        if (var2 != null && var1.method_7833()) {
            var2.field_1680 = var1.method_7834();
        }
    }

    @Override
    public void onKeepAlive(KeepAliveS2CPacket var1) {
        this.sendPacket(new KeepAliveC2SPacket(var1.getId()));
    }

    @Override
    public void switchNetworkState(NetworkState var1, NetworkState var2) {
        throw new IllegalStateException("Unexpected protocol change!");
    }

    @Override
    public void onPlayerAbilities(PlayerAbilitiesS2CPacket var1) {
        ControllablePlayerEntity var2 = this.client.field_3805;
        var2.abilities.flying = var1.isFlying();
        var2.abilities.creativeMode = var1.isCreativeMode();
        var2.abilities.invulnerable = var1.isInvulnerable();
        var2.abilities.allowFlying = var1.allowFlying();
        var2.abilities.setFlySpeed(var1.getFlySpeed());
        var2.abilities.setWalkSpeed(var1.getFovModifier());
    }

    @Override
    public void onCommandSuggestions(CommandSuggestionsS2CPacket var1) {
        String[] var2 = var1.getSuggestions();
        if (this.client.currentScreen instanceof ChatScreen) {
            ChatScreen var3 = (ChatScreen)this.client.currentScreen;
            var3.setSuggestions(var2);
        }
    }

    @Override
    public void onPlaySound(PlaySoundIdS2CPacket var1) {
        this.client.world.playSound(var1.getX(), var1.getY(), var1.getZ(), var1.getSound(), var1.getVolume(), var1.getPitch(), false);
    }

    @Override
    public void onCustomPayload(CustomPayloadS2CPacket var1) {
        if ("MC|TrList".equals(var1.getChannel())) {
            ByteBuf var2 = Unpooled.wrappedBuffer(var1.getPayload());

            try {
                int var3 = var2.readInt();
                Screen var4 = this.client.currentScreen;
                if (var4 != null && var4 instanceof VillagerTradingScreen && var3 == this.client.field_3805.openScreenHandler.syncId) {
                    Trader var5 = ((VillagerTradingScreen)var4).getTrader();
                    TraderOfferList var6 = TraderOfferList.fromPacket(new PacketByteBuf(var2));
                    var5.setTraderOfferList(var6);
                }
            } catch (IOException var10) {
                LOGGER.error("Couldn't load trade info", var10);
            } finally {
                var2.release();
            }
        } else if ("MC|Brand".equals(var1.getChannel())) {
            this.client.field_3805.method_5711(new String(var1.getPayload(), Charsets.UTF_8));
        } else if ("MC|RPack".equals(var1.getChannel())) {
            String var12 = new String(var1.getPayload(), Charsets.UTF_8);
            if (this.client.getCurrentServerEntry() != null && this.client.getCurrentServerEntry().method_6849() == ServerResourcePackMode.ENABLED) {
                this.client.getResourcePackLoader().method_7036(var12);
            } else if (this.client.getCurrentServerEntry() == null || this.client.getCurrentServerEntry().method_6849() == ServerResourcePackMode.PROMPT) {
                this.client
                    .setScreen(
                        new ConfirmScreen(
                            new class_1846(this, var12),
                            I18n.translate("multiplayer.texturePrompt.line1"),
                            I18n.translate("multiplayer.texturePrompt.line2"),
                            0
                        )
                    );
            }
        }
    }

    @Override
    public void onScoreboardObjectiveUpdate(ScoreboardObjectiveUpdateS2CPacket var1) {
        Scoreboard var2 = this.world.getScoreboard();
        if (var1.getMode() == 0) {
            ScoreboardObjective var3 = var2.method_4884(var1.getName(), ScoreboardCriterion.DUMMY);
            var3.setDisplayName(var1.getDisplayName());
        } else {
            ScoreboardObjective var4 = var2.getNullableObjective(var1.getName());
            if (var1.getMode() == 1) {
                var2.removeObjective(var4);
            } else if (var1.getMode() == 2) {
                var4.setDisplayName(var1.getDisplayName());
            }
        }
    }

    @Override
    public void onScoreboardPlayerUpdate(ScoreboardPlayerUpdateS2CPacket var1) {
        Scoreboard var2 = this.world.getScoreboard();
        ScoreboardObjective var3 = var2.getNullableObjective(var1.getObjectiveName());
        if (var1.method_7897() == 0) {
            ScoreboardPlayerScore var4 = var2.getPlayerScore(var1.getPlayerName(), var3);
            var4.setScore(var1.getScore());
        } else if (var1.method_7897() == 1) {
            var2.method_4893(var1.getPlayerName());
        }
    }

    @Override
    public void onScoreboardDisplay(ScoreboardDisplayS2CPacket var1) {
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
            var3.setFriendlyFlagsBitwise(var1.getFlags());
        }

        if (var1.getMode() == 0 || var1.getMode() == 3) {
            for (String var5 : var1.getPlayerList()) {
                var2.addPlayerToTeam(var5, var1.getTeamName());
            }
        }

        if (var1.getMode() == 4) {
            for (String var7 : var1.getPlayerList()) {
                var2.removePlayerFromTeam(var7, var3);
            }
        }

        if (var1.getMode() == 1) {
            var2.removeTeam(var3);
        }
    }

    @Override
    public void onParticle(ParticleS2CPacket var1) {
        if (var1.getCount() == 0) {
            double var2 = var1.getSpeed() * var1.getOffsetX();
            double var4 = var1.getSpeed() * var1.getOffsetY();
            double var6 = var1.getSpeed() * var1.getOffsetZ();
            this.world.spawnParticle(var1.method_7779(), var1.getX(), var1.getY(), var1.getZ(), var2, var4, var6);
        } else {
            for (int var15 = 0; var15 < var1.getCount(); var15++) {
                double var3 = this.random.nextGaussian() * var1.getOffsetX();
                double var5 = this.random.nextGaussian() * var1.getOffsetY();
                double var7 = this.random.nextGaussian() * var1.getOffsetZ();
                double var9 = this.random.nextGaussian() * var1.getSpeed();
                double var11 = this.random.nextGaussian() * var1.getSpeed();
                double var13 = this.random.nextGaussian() * var1.getSpeed();
                this.world.spawnParticle(var1.method_7779(), var1.getX() + var3, var1.getY() + var5, var1.getZ() + var7, var9, var11, var13);
            }
        }
    }

    @Override
    public void onEntityAttributes(EntityAttributesS2CPacket var1) {
        Entity var2 = this.world.getEntityById(var1.getEntityId());
        if (var2 != null) {
            if (!(var2 instanceof LivingEntity)) {
                throw new IllegalStateException("Server tried to update attributes of a non-living entity (actually: " + var2 + ")");
            }

            AbstractEntityAttributeContainer var3 = ((LivingEntity)var2).getAttributeContainer();

            for (class_1692 var5 : var1.getEntries()) {
                EntityAttributeInstance var6 = var3.get(var5.method_6058());
                if (var6 == null) {
                    var6 = var3.register(new ClampedEntityAttribute(var5.method_6058(), 0.0, Double.MIN_NORMAL, Double.MAX_VALUE));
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
}

