package net.minecraft.client.network.handler;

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
import net.minecraft.client.ClientPlayerInteractionManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.entity.living.player.RemoteClientPlayerEntity;
import net.minecraft.client.entity.particle.EntityPickupParticle;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.CreditsScreen;
import net.minecraft.client.gui.screen.DemoScreen;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.inventory.BookEditScreen;
import net.minecraft.client.gui.screen.inventory.menu.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.inventory.menu.VillagerScreen;
import net.minecraft.client.gui.screen.menu.StatsListener;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.ServerListEntry__ResourcePackStatus;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.instance.GuardianAttackSoundInstance;
import net.minecraft.client.twitch.AchievementMetadata;
import net.minecraft.client.twitch.PlayerCombatMetadata;
import net.minecraft.client.twitch.PlayerDeathMetadata;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.world.villager.trade.ClientTrader;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.entity.EnderEyeEntity;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.FireworksEntity;
import net.minecraft.entity.FishingBobberEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.PrimedTntEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.LeadKnotEntity;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.ArmorStandEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AbstractEntityAttributeContainer;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.RangedEntityAttribute;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.GuardianEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.EggEntity;
import net.minecraft.entity.projectile.EnderPearlEntity;
import net.minecraft.entity.projectile.ExperienceBottleEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.entity.vehicle.MinecartEntity__Type;
import net.minecraft.inventory.AnimalInventory;
import net.minecraft.inventory.MenuInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.menu.EmptyMenuProvider;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.PacketUtils;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.play.InventoryMenuConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket__PositionAndAngles;
import net.minecraft.network.packet.c2s.play.ResourcePackC2SPacket;
import net.minecraft.network.packet.c2s.play.ResourcePackC2SPacket__Response;
import net.minecraft.network.packet.s2c.play.AddEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.AddExperienceOrbS2CPacket;
import net.minecraft.network.packet.s2c.play.AddGlobalEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.AddMobS2CPacket;
import net.minecraft.network.packet.s2c.play.AddPaintingS2CPacket;
import net.minecraft.network.packet.s2c.play.AddPlayerS2CPacket;
import net.minecraft.network.packet.s2c.play.AttachEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockEventS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockMiningProgressS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlocksUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlocksUpdateS2CPacket__BlockUpdate;
import net.minecraft.network.packet.s2c.play.CameraS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.CloseInventoryMenuS2CPacket;
import net.minecraft.network.packet.s2c.play.CommandSuggestionsS2CPacket;
import net.minecraft.network.packet.s2c.play.CompressionThresholdS2CPacket;
import net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket;
import net.minecraft.network.packet.s2c.play.DifficultyS2CPacket;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAttributesS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAttributesS2CPacket__Entry;
import net.minecraft.network.packet.s2c.play.EntityDataS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEquipmentS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEventS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityHeadAnglesS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPickupS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityRemoveStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitySyncS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTeleportS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.GameEventS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuConfirmS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuContentS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuDataS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuSlotContentS2CPacket;
import net.minecraft.network.packet.s2c.play.KeepAliveS2CPacket;
import net.minecraft.network.packet.s2c.play.LoginS2CPacket;
import net.minecraft.network.packet.s2c.play.MapDataS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenInventoryMenuS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenSignEditorS2CPacket;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerCombatS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerCombatS2CPacket__Event;
import net.minecraft.network.packet.s2c.play.PlayerHealthS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerInfoS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerInfoS2CPacket__Action;
import net.minecraft.network.packet.s2c.play.PlayerInfoS2CPacket__Entry;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket__Argument;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerSleepS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerXpS2CPacket;
import net.minecraft.network.packet.s2c.play.RemoveEntitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.ResourcePackS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardDisplayS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardObjectiveS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardScoreS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardScoreS2CPacket__UpdateMode;
import net.minecraft.network.packet.s2c.play.SelectSlotS2CPacket;
import net.minecraft.network.packet.s2c.play.SignUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.SoundEventS2CPacket;
import net.minecraft.network.packet.s2c.play.SpawnPointS2CPacket;
import net.minecraft.network.packet.s2c.play.StatsS2CPacket;
import net.minecraft.network.packet.s2c.play.TabListS2CPacket;
import net.minecraft.network.packet.s2c.play.TeamS2CPacket;
import net.minecraft.network.packet.s2c.play.TitlesS2CPacket;
import net.minecraft.network.packet.s2c.play.TitlesS2CPacket__Type;
import net.minecraft.network.packet.s2c.play.WorldBorderS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldChunkS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldChunksS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeS2CPacket;
import net.minecraft.realms.DisconnectedRealmsScreen;
import net.minecraft.realms.RealmsScreenProxy;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.scoreboard.team.AbstractTeam__Visibility;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.stat.Stat;
import net.minecraft.stat.achievement.AchievementStat;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.StringUtils;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.dimension.OverworldDimension;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.map.SavedMapData;
import net.minecraft.world.village.trade.TradeOffers;
import net.minecraft.world.village.trade.Trader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientPlayNetworkHandler implements ClientPlayPacketHandler {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Connection connection;
    private final GameProfile profile;
    private final Screen callbackScreen;
    private Minecraft minecraft;
    private ClientWorld world;
    private boolean started;
    private final Map onlinePlayers = Maps.newHashMap();
    public int maxPlayerCount = 20;
    private boolean hasAchievements = false;
    private final Random random = new Random();

    public ClientPlayNetworkHandler(Minecraft var1, Screen var2, Connection var3, GameProfile var4) {
        this.minecraft = var1;
        this.callbackScreen = var2;
        this.connection = var3;
        this.profile = var4;
    }

    public void closeWorld() {
        this.world = null;
    }

    @Override
    public void handleLogin(LoginS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        this.minecraft.interactionManager = new ClientPlayerInteractionManager(this.minecraft, this);
        this.world = new ClientWorld(
            this,
            new WorldSettings(0L, var1.getGameMode(), false, var1.getHardcore(), var1.getGeneratorType()),
            var1.getDimension(),
            var1.getDifficulty(),
            this.minecraft.profiler
        );
        this.minecraft.options.difficulty = var1.getDifficulty();
        this.minecraft.setWorld(this.world);
        this.minecraft.player.dimension = var1.getDimension();
        this.minecraft.openScreen(new DownloadingTerrainScreen(this));
        this.minecraft.player.setNetworkId(var1.getEntityId());
        this.maxPlayerCount = var1.getMaxPlayerCount();
        this.minecraft.player.setReducedDebugInfo(var1.getReducedDebugInfo());
        this.minecraft.interactionManager.setGameMode(var1.getGameMode());
        this.minecraft.options.syncClientSettings();
        this.connection.send(new CustomPayloadC2SPacket("MC|Brand", new PacketByteBuf(Unpooled.buffer()).writeString(ClientBrandRetriever.getClientModName())));
    }

    @Override
    public void handleAddEntity(AddEntityS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        double var2 = var1.getX() / 32.0;
        double var4 = var1.getY() / 32.0;
        double var6 = var1.getZ() / 32.0;
        Entity var8 = null;
        if (var1.getType() == 10) {
            var8 = MinecartEntity.create(this.world, var2, var4, var6, MinecartEntity__Type.byIndex(var1.getData()));
        } else if (var1.getType() == 90) {
            Entity var9 = this.world.getEntity(var1.getData());
            if (var9 instanceof PlayerEntity) {
                var8 = new FishingBobberEntity(this.world, var2, var4, var6, (PlayerEntity)var9);
            }

            var1.setData(0);
        } else if (var1.getType() == 60) {
            var8 = new ArrowEntity(this.world, var2, var4, var6);
        } else if (var1.getType() == 61) {
            var8 = new SnowballEntity(this.world, var2, var4, var6);
        } else if (var1.getType() == 71) {
            var8 = new ItemFrameEntity(
                this.world, new BlockPos(MathHelper.floor(var2), MathHelper.floor(var4), MathHelper.floor(var6)), Direction.byIdHorizontal(var1.getData())
            );
            var1.setData(0);
        } else if (var1.getType() == 77) {
            var8 = new LeadKnotEntity(this.world, new BlockPos(MathHelper.floor(var2), MathHelper.floor(var4), MathHelper.floor(var6)));
            var1.setData(0);
        } else if (var1.getType() == 65) {
            var8 = new EnderPearlEntity(this.world, var2, var4, var6);
        } else if (var1.getType() == 72) {
            var8 = new EnderEyeEntity(this.world, var2, var4, var6);
        } else if (var1.getType() == 76) {
            var8 = new FireworksEntity(this.world, var2, var4, var6, null);
        } else if (var1.getType() == 63) {
            var8 = new FireballEntity(this.world, var2, var4, var6, var1.getVelocityX() / 8000.0, var1.getVelocityY() / 8000.0, var1.getVelocityZ() / 8000.0);
            var1.setData(0);
        } else if (var1.getType() == 64) {
            var8 = new SmallFireballEntity(
                this.world, var2, var4, var6, var1.getVelocityX() / 8000.0, var1.getVelocityY() / 8000.0, var1.getVelocityZ() / 8000.0
            );
            var1.setData(0);
        } else if (var1.getType() == 66) {
            var8 = new WitherSkullEntity(this.world, var2, var4, var6, var1.getVelocityX() / 8000.0, var1.getVelocityY() / 8000.0, var1.getVelocityZ() / 8000.0);
            var1.setData(0);
        } else if (var1.getType() == 62) {
            var8 = new EggEntity(this.world, var2, var4, var6);
        } else if (var1.getType() == 73) {
            var8 = new PotionEntity(this.world, var2, var4, var6, var1.getData());
            var1.setData(0);
        } else if (var1.getType() == 75) {
            var8 = new ExperienceBottleEntity(this.world, var2, var4, var6);
            var1.setData(0);
        } else if (var1.getType() == 1) {
            var8 = new BoatEntity(this.world, var2, var4, var6);
        } else if (var1.getType() == 50) {
            var8 = new PrimedTntEntity(this.world, var2, var4, var6, null);
        } else if (var1.getType() == 78) {
            var8 = new ArmorStandEntity(this.world, var2, var4, var6);
        } else if (var1.getType() == 51) {
            var8 = new EnderCrystalEntity(this.world, var2, var4, var6);
        } else if (var1.getType() == 2) {
            var8 = new ItemEntity(this.world, var2, var4, var6);
        } else if (var1.getType() == 70) {
            var8 = new FallingBlockEntity(this.world, var2, var4, var6, Block.deserialize(var1.getData() & 65535));
            var1.setData(0);
        }

        if (var8 != null) {
            var8.lastKnownX = var1.getX();
            var8.lastKnownY = var1.getY();
            var8.lastKnownZ = var1.getZ();
            var8.pitch = var1.getPitch() * 360 / 256.0F;
            var8.yaw = var1.getYaw() * 360 / 256.0F;
            Entity[] var12 = var8.getParts();
            if (var12 != null) {
                int var10 = var1.getId() - var8.getNetworkId();

                for (int var11 = 0; var11 < var12.length; var11++) {
                    var12[var11].setNetworkId(var12[var11].getNetworkId() + var10);
                }
            }

            var8.setNetworkId(var1.getId());
            this.world.forceEntity(var1.getId(), var8);
            if (var1.getData() > 0) {
                if (var1.getType() == 60) {
                    Entity var13 = this.world.getEntity(var1.getData());
                    if (var13 instanceof LivingEntity && var8 instanceof ArrowEntity) {
                        ((ArrowEntity)var8).shooter = var13;
                    }
                }

                var8.lerpVelocity(var1.getVelocityX() / 8000.0, var1.getVelocityY() / 8000.0, var1.getVelocityZ() / 8000.0);
            }
        }
    }

    @Override
    public void handleAddExperienceOrb(AddExperienceOrbS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        ExperienceOrbEntity var2 = new ExperienceOrbEntity(this.world, var1.getX() / 32.0, var1.getY() / 32.0, var1.getZ() / 32.0, var1.getXp());
        var2.lastKnownX = var1.getX();
        var2.lastKnownY = var1.getY();
        var2.lastKnownZ = var1.getZ();
        var2.yaw = 0.0F;
        var2.pitch = 0.0F;
        var2.setNetworkId(var1.getId());
        this.world.forceEntity(var1.getId(), var2);
    }

    @Override
    public void handleAddGlobalEntity(AddGlobalEntityS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        double var2 = var1.getX() / 32.0;
        double var4 = var1.getY() / 32.0;
        double var6 = var1.getZ() / 32.0;
        LightningBoltEntity var8 = null;
        if (var1.getType() == 1) {
            var8 = new LightningBoltEntity(this.world, var2, var4, var6);
        }

        if (var8 != null) {
            var8.lastKnownX = var1.getX();
            var8.lastKnownY = var1.getY();
            var8.lastKnownZ = var1.getZ();
            var8.yaw = 0.0F;
            var8.pitch = 0.0F;
            var8.setNetworkId(var1.getId());
            this.world.addGlobalEntity(var8);
        }
    }

    @Override
    public void handleAddPainting(AddPaintingS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        PaintingEntity var2 = new PaintingEntity(this.world, var1.getPos(), var1.getFacing(), var1.getMotive());
        this.world.forceEntity(var1.getId(), var2);
    }

    @Override
    public void handleEntityVelocity(EntityVelocityS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        Entity var2 = this.world.getEntity(var1.getId());
        if (var2 != null) {
            var2.lerpVelocity(var1.getVelocityX() / 8000.0, var1.getVelocityY() / 8000.0, var1.getVelocityZ() / 8000.0);
        }
    }

    @Override
    public void handleEntityData(EntityDataS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        Entity var2 = this.world.getEntity(var1.getId());
        if (var2 != null && var1.getDataEntries() != null) {
            var2.getSyncedData().update(var1.getDataEntries());
        }
    }

    @Override
    public void handleAddPlayer(AddPlayerS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        double var2 = var1.getX() / 32.0;
        double var4 = var1.getY() / 32.0;
        double var6 = var1.getZ() / 32.0;
        float var8 = var1.getYaw() * 360 / 256.0F;
        float var9 = var1.getPitch() * 360 / 256.0F;
        RemoteClientPlayerEntity var10 = new RemoteClientPlayerEntity(this.minecraft.world, this.getOnlinePlayer(var1.getUuid()).getProfile());
        var10.lastX = var10.prevX = var10.lastKnownX = var1.getX();
        var10.lastY = var10.prevY = var10.lastKnownY = var1.getY();
        var10.lastZ = var10.prevZ = var10.lastKnownZ = var1.getZ();
        int var11 = var1.getMainHandItem();
        if (var11 == 0) {
            var10.inventory.items[var10.inventory.selectedSlot] = null;
        } else {
            var10.inventory.items[var10.inventory.selectedSlot] = new ItemStack(Item.byId(var11), 1, 0);
        }

        var10.updatePositionAndAngles(var2, var4, var6, var8, var9);
        this.world.forceEntity(var1.getId(), var10);
        List var12 = var1.getDataEntries();
        if (var12 != null) {
            var10.getSyncedData().update(var12);
        }
    }

    @Override
    public void handleEntityTeleport(EntityTeleportS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        Entity var2 = this.world.getEntity(var1.getId());
        if (var2 != null) {
            var2.lastKnownX = var1.getX();
            var2.lastKnownY = var1.getY();
            var2.lastKnownZ = var1.getZ();
            double var3 = var2.lastKnownX / 32.0;
            double var5 = var2.lastKnownY / 32.0;
            double var7 = var2.lastKnownZ / 32.0;
            float var9 = var1.getYaw() * 360 / 256.0F;
            float var10 = var1.getPitch() * 360 / 256.0F;
            if (!(Math.abs(var2.x - var3) >= 0.03125) && !(Math.abs(var2.y - var5) >= 0.015625) && !(Math.abs(var2.z - var7) >= 0.03125)) {
                var2.lerpPositionAndAngles(var2.x, var2.y, var2.z, var9, var10, 3, true);
            } else {
                var2.lerpPositionAndAngles(var3, var5, var7, var9, var10, 3, true);
            }

            var2.onGround = var1.getOnGround();
        }
    }

    @Override
    public void handleSelectSlot(SelectSlotS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        if (var1.getSlot() >= 0 && var1.getSlot() < PlayerInventory.getHotbarSize()) {
            this.minecraft.player.inventory.selectedSlot = var1.getSlot();
        }
    }

    @Override
    public void handleEntityMove(EntityMoveS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        Entity var2 = var1.getEntity(this.world);
        if (var2 != null) {
            var2.lastKnownX = var2.lastKnownX + var1.getDx();
            var2.lastKnownY = var2.lastKnownY + var1.getDy();
            var2.lastKnownZ = var2.lastKnownZ + var1.getDz();
            double var3 = var2.lastKnownX / 32.0;
            double var5 = var2.lastKnownY / 32.0;
            double var7 = var2.lastKnownZ / 32.0;
            float var9 = var1.hasAngles() ? var1.getYaw() * 360 / 256.0F : var2.yaw;
            float var10 = var1.hasAngles() ? var1.getPitch() * 360 / 256.0F : var2.pitch;
            var2.lerpPositionAndAngles(var3, var5, var7, var9, var10, 3, false);
            var2.onGround = var1.getOnGround();
        }
    }

    @Override
    public void handleEntityHeadAngles(EntityHeadAnglesS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        Entity var2 = var1.getEntity(this.world);
        if (var2 != null) {
            float var3 = var1.getHeadYaw() * 360 / 256.0F;
            var2.setHeadYaw(var3);
        }
    }

    @Override
    public void handleRemoveEntities(RemoveEntitiesS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);

        for (int var2 = 0; var2 < var1.getIds().length; var2++) {
            this.world.removeEntity(var1.getIds()[var2]);
        }
    }

    @Override
    public void handlePlayerMove(PlayerMoveS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        LocalClientPlayerEntity var2 = this.minecraft.player;
        double var3 = var1.getX();
        double var5 = var1.getY();
        double var7 = var1.getZ();
        float var9 = var1.getYaw();
        float var10 = var1.getPitch();
        if (var1.getRelativeArgs().contains(PlayerMoveS2CPacket__Argument.X)) {
            var3 += var2.x;
        } else {
            var2.velocityX = 0.0;
        }

        if (var1.getRelativeArgs().contains(PlayerMoveS2CPacket__Argument.Y)) {
            var5 += var2.y;
        } else {
            var2.velocityY = 0.0;
        }

        if (var1.getRelativeArgs().contains(PlayerMoveS2CPacket__Argument.Z)) {
            var7 += var2.z;
        } else {
            var2.velocityZ = 0.0;
        }

        if (var1.getRelativeArgs().contains(PlayerMoveS2CPacket__Argument.PITCH)) {
            var10 += var2.pitch;
        }

        if (var1.getRelativeArgs().contains(PlayerMoveS2CPacket__Argument.YAW)) {
            var9 += var2.yaw;
        }

        var2.updatePositionAndAngles(var3, var5, var7, var9, var10);
        this.connection.send(new PlayerMoveC2SPacket__PositionAndAngles(var2.x, var2.getShape().minY, var2.z, var2.yaw, var2.pitch, false));
        if (!this.started) {
            this.minecraft.player.lastX = this.minecraft.player.x;
            this.minecraft.player.lastY = this.minecraft.player.y;
            this.minecraft.player.lastZ = this.minecraft.player.z;
            this.started = true;
            this.minecraft.openScreen(null);
        }
    }

    @Override
    public void handleBlocksUpdate(BlocksUpdateS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);

        for (BlocksUpdateS2CPacket__BlockUpdate var5 : var1.getUpdates()) {
            this.world.setBlockStateFromPacket(var5.getBlockPos(), var5.getBlockState());
        }
    }

    @Override
    public void handleWorldChunk(WorldChunkS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        if (var1.isFull()) {
            if (var1.getSections() == 0) {
                this.world.updateChunk(var1.getChunkX(), var1.getChunkZ(), false);
                return;
            }

            this.world.updateChunk(var1.getChunkX(), var1.getChunkZ(), true);
        }

        this.world.clearBlockResets(var1.getChunkX() << 4, 0, var1.getChunkZ() << 4, (var1.getChunkX() << 4) + 15, 256, (var1.getChunkZ() << 4) + 15);
        WorldChunk var2 = this.world.getChunkAt(var1.getChunkX(), var1.getChunkZ());
        var2.update(var1.getChunkData(), var1.getSections(), var1.isFull());
        this.world.notifyRegionChanged(var1.getChunkX() << 4, 0, var1.getChunkZ() << 4, (var1.getChunkX() << 4) + 15, 256, (var1.getChunkZ() << 4) + 15);
        if (!var1.isFull() || !(this.world.dimension instanceof OverworldDimension)) {
            var2.resetBorderLightChecks();
        }
    }

    @Override
    public void handleBlockUpdate(BlockUpdateS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        this.world.setBlockStateFromPacket(var1.getPos(), var1.getBlockState());
    }

    @Override
    public void handleDisconnect(DisconnectS2CPacket var1) {
        this.connection.disconnect(var1.getReason());
    }

    @Override
    public void onDisconnect(Text var1) {
        this.minecraft.setWorld(null);
        if (this.callbackScreen != null) {
            if (this.callbackScreen instanceof RealmsScreenProxy) {
                this.minecraft
                    .openScreen(new DisconnectedRealmsScreen(((RealmsScreenProxy)this.callbackScreen).getDelegate(), "disconnect.lost", var1).getWrapped());
            } else {
                this.minecraft.openScreen(new DisconnectedScreen(this.callbackScreen, "disconnect.lost", var1));
            }
        } else {
            this.minecraft.openScreen(new DisconnectedScreen(new MultiplayerScreen(new TitleScreen()), "disconnect.lost", var1));
        }
    }

    public void sendPacket(Packet var1) {
        this.connection.send(var1);
    }

    @Override
    public void handleEntityPickup(EntityPickupS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        Entity var2 = this.world.getEntity(var1.getId());
        LivingEntity var3 = (LivingEntity)this.world.getEntity(var1.getCollectorId());
        if (var3 == null) {
            var3 = this.minecraft.player;
        }

        if (var2 != null) {
            if (var2 instanceof ExperienceOrbEntity) {
                this.world.playSound((Entity)var2, "random.orb", 0.2F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            } else {
                this.world.playSound((Entity)var2, "random.pop", 0.2F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            }

            this.minecraft.particleManager.add(new EntityPickupParticle(this.world, var2, var3, 0.5F));
            this.world.removeEntity(var1.getId());
        }
    }

    @Override
    public void handleChatMessage(ChatMessageS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        if (var1.getType() == 2) {
            this.minecraft.gui.setOverlayMessage(var1.getMessage(), false);
        } else {
            this.minecraft.gui.getChat().addMessage(var1.getMessage());
        }
    }

    @Override
    public void handleEntityAnimation(EntityAnimationS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        Entity var2 = this.world.getEntity(var1.getId());
        if (var2 != null) {
            if (var1.getAction() == 0) {
                LivingEntity var3 = (LivingEntity)var2;
                var3.swingArm();
            } else if (var1.getAction() == 1) {
                var2.animateDamage();
            } else if (var1.getAction() == 2) {
                PlayerEntity var4 = (PlayerEntity)var2;
                var4.wakeUp(false, false, false);
            } else if (var1.getAction() == 4) {
                this.minecraft.particleManager.addEmitter(var2, ParticleType.CRIT);
            } else if (var1.getAction() == 5) {
                this.minecraft.particleManager.addEmitter(var2, ParticleType.CRIT_MAGIC);
            }
        }
    }

    @Override
    public void handlePlayerSleep(PlayerSleepS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        var1.getPlayer(this.world).trySleep(var1.getPos());
    }

    @Override
    public void handleAddMob(AddMobS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        double var2 = var1.getX() / 32.0;
        double var4 = var1.getY() / 32.0;
        double var6 = var1.getZ() / 32.0;
        float var8 = var1.getYaw() * 360 / 256.0F;
        float var9 = var1.getPitch() * 360 / 256.0F;
        LivingEntity var10 = (LivingEntity)Entities.create(var1.getType(), this.minecraft.world);
        var10.lastKnownX = var1.getX();
        var10.lastKnownY = var1.getY();
        var10.lastKnownZ = var1.getZ();
        var10.bodyYaw = var10.headYaw = var1.getHeadYaw() * 360 / 256.0F;
        Entity[] var11 = var10.getParts();
        if (var11 != null) {
            int var12 = var1.getId() - var10.getNetworkId();

            for (int var13 = 0; var13 < var11.length; var13++) {
                var11[var13].setNetworkId(var11[var13].getNetworkId() + var12);
            }
        }

        var10.setNetworkId(var1.getId());
        var10.updatePositionAndAngles(var2, var4, var6, var8, var9);
        var10.velocityX = var1.getVelocityX() / 8000.0F;
        var10.velocityY = var1.getVelocityY() / 8000.0F;
        var10.velocityZ = var1.getVelocityZ() / 8000.0F;
        this.world.forceEntity(var1.getId(), var10);
        List var14 = var1.getDataEntries();
        if (var14 != null) {
            var10.getSyncedData().update(var14);
        }
    }

    @Override
    public void handleWorldTime(WorldTimeS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        this.minecraft.world.setTime(var1.getTime());
        this.minecraft.world.setTimeOfDay(var1.getTimeOfDay());
    }

    @Override
    public void handleSpawnPoint(SpawnPointS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        this.minecraft.player.setSpawnPoint(var1.getPos(), true);
        this.minecraft.world.getData().setSpawnPoint(var1.getPos());
    }

    @Override
    public void handleAttachEntity(AttachEntityS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        Entity var2 = this.world.getEntity(var1.getId());
        Entity var3 = this.world.getEntity(var1.getAttachedId());
        if (var1.getType() == 0) {
            boolean var4 = false;
            if (var1.getId() == this.minecraft.player.getNetworkId()) {
                var2 = this.minecraft.player;
                if (var3 instanceof BoatEntity) {
                    ((BoatEntity)var3).setEmpty(false);
                }

                var4 = var2.vehicle == null && var3 != null;
            } else if (var3 instanceof BoatEntity) {
                ((BoatEntity)var3).setEmpty(true);
            }

            if (var2 == null) {
                return;
            }

            var2.startRiding(var3);
            if (var4) {
                GameOptions var5 = this.minecraft.options;
                this.minecraft.gui.setOverlayMessage(I18n.translate("mount.onboard", GameOptions.getKeyName(var5.sneakKey.getKeyCode())), false);
            }
        } else if (var1.getType() == 1 && var2 instanceof MobEntity) {
            if (var3 != null) {
                ((MobEntity)var2).attachLeash(var3, false);
            } else {
                ((MobEntity)var2).detachLeash(false, false);
            }
        }
    }

    @Override
    public void handleEntityEvent(EntityEventS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        Entity var2 = var1.getEntity(this.world);
        if (var2 != null) {
            if (var1.getEvent() == 21) {
                this.minecraft.getSoundManager().play(new GuardianAttackSoundInstance((GuardianEntity)var2));
            } else {
                var2.doEvent(var1.getEvent());
            }
        }
    }

    @Override
    public void handlePlayerHealth(PlayerHealthS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        this.minecraft.player.damageTo(var1.getHealth());
        this.minecraft.player.getHungerManager().setFoodLevel(var1.getHunger());
        this.minecraft.player.getHungerManager().setSaturationLevel(var1.getSaturation());
    }

    @Override
    public void handlePlayerXp(PlayerXpS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        this.minecraft.player.setXp(var1.getLevelProgress(), var1.getXp(), var1.getLevel());
    }

    @Override
    public void handlePlayerRespawn(PlayerRespawnS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        if (var1.getDimension() != this.minecraft.player.dimension) {
            this.started = false;
            Scoreboard var2 = this.world.getScoreboard();
            this.world = new ClientWorld(
                this,
                new WorldSettings(0L, var1.getGameMode(), false, this.minecraft.world.getData().isHardcore(), var1.getGeneratorType()),
                var1.getDimension(),
                var1.getDifficulty(),
                this.minecraft.profiler
            );
            this.world.setScoreboard(var2);
            this.minecraft.setWorld(this.world);
            this.minecraft.player.dimension = var1.getDimension();
            this.minecraft.openScreen(new DownloadingTerrainScreen(this));
        }

        this.minecraft.respawnPlayer(var1.getDimension());
        this.minecraft.interactionManager.setGameMode(var1.getGameMode());
    }

    @Override
    public void handleExplosion(ExplosionS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        Explosion var2 = new Explosion(this.minecraft.world, null, var1.getX(), var1.getY(), var1.getZ(), var1.getPower(), var1.getDamagedBlocks());
        var2.damageBlocks(true);
        this.minecraft.player.velocityX = this.minecraft.player.velocityX + var1.getPlayerVelocityX();
        this.minecraft.player.velocityY = this.minecraft.player.velocityY + var1.getPlayerVelocityY();
        this.minecraft.player.velocityZ = this.minecraft.player.velocityZ + var1.getPlayerVelocityZ();
    }

    @Override
    public void handleOpenInventoryMenu(OpenInventoryMenuS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        LocalClientPlayerEntity var2 = this.minecraft.player;
        if ("minecraft:container".equals(var1.getMenuType())) {
            var2.openChestMenu(new SimpleInventory(var1.getDisplayName(), var1.getSize()));
            var2.menu.networkId = var1.getMenuId();
        } else if ("minecraft:villager".equals(var1.getMenuType())) {
            var2.openTraderMenu(new ClientTrader(var2, var1.getDisplayName()));
            var2.menu.networkId = var1.getMenuId();
        } else if ("EntityHorse".equals(var1.getMenuType())) {
            Entity var3 = this.world.getEntity(var1.getOwnerId());
            if (var3 instanceof HorseBaseEntity) {
                var2.openHorseMenu((HorseBaseEntity)var3, new AnimalInventory(var1.getDisplayName(), var1.getSize()));
                var2.menu.networkId = var1.getMenuId();
            }
        } else if (!var1.hasSize()) {
            var2.openMenu(new EmptyMenuProvider(var1.getMenuType(), var1.getDisplayName()));
            var2.menu.networkId = var1.getMenuId();
        } else {
            MenuInventory var4 = new MenuInventory(var1.getMenuType(), var1.getDisplayName(), var1.getSize());
            var2.openChestMenu(var4);
            var2.menu.networkId = var1.getMenuId();
        }
    }

    @Override
    public void handleInventoryMenuSlotContent(InventoryMenuSlotContentS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        LocalClientPlayerEntity var2 = this.minecraft.player;
        if (var1.getMenuId() == -1) {
            var2.inventory.setCursorItem(var1.getItem());
        } else {
            boolean var3 = false;
            if (this.minecraft.screen instanceof CreativeInventoryScreen) {
                CreativeInventoryScreen var4 = (CreativeInventoryScreen)this.minecraft.screen;
                var3 = var4.getSelectedTab() != CreativeModeTab.INVENTORY.getId();
            }

            if (var1.getMenuId() == 0 && var1.getSlotId() >= 36 && var1.getSlotId() < 45) {
                ItemStack var5 = var2.playerMenu.getSlot(var1.getSlotId()).getItem();
                if (var1.getItem() != null && (var5 == null || var5.size < var1.getItem().size)) {
                    var1.getItem().popAnimationTime = 5;
                }

                var2.playerMenu.setItem(var1.getSlotId(), var1.getItem());
            } else if (var1.getMenuId() == var2.menu.networkId && (var1.getMenuId() != 0 || !var3)) {
                var2.menu.setItem(var1.getSlotId(), var1.getItem());
            }
        }
    }

    @Override
    public void handleInventoryMenuConfirm(InventoryMenuConfirmS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        InventoryMenu var2 = null;
        LocalClientPlayerEntity var3 = this.minecraft.player;
        if (var1.getMenuId() == 0) {
            var2 = var3.playerMenu;
        } else if (var1.getMenuId() == var3.menu.networkId) {
            var2 = var3.menu;
        }

        if (var2 != null && !var1.getAccepted()) {
            this.sendPacket(new InventoryMenuConfirmC2SPacket(var1.getMenuId(), var1.getActionId(), true));
        }
    }

    @Override
    public void handleInventoryMenuContent(InventoryMenuContentS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        LocalClientPlayerEntity var2 = this.minecraft.player;
        if (var1.getMenuId() == 0) {
            var2.playerMenu.setItems(var1.getItems());
        } else if (var1.getMenuId() == var2.menu.networkId) {
            var2.menu.setItems(var1.getItems());
        }
    }

    @Override
    public void handleOpenSignEditor(OpenSignEditorS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        BlockEntity var2 = this.world.getBlockEntity(var1.getPos());
        if (!(var2 instanceof SignBlockEntity)) {
            var2 = new SignBlockEntity();
            var2.setWorld(this.world);
            var2.setPos(var1.getPos());
        }

        this.minecraft.player.openSignEditor((SignBlockEntity)var2);
    }

    @Override
    public void handleSignBlockEntityUpdate(SignUpdateS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        boolean var2 = false;
        if (this.minecraft.world.isChunkLoaded(var1.getPos())) {
            BlockEntity var3 = this.minecraft.world.getBlockEntity(var1.getPos());
            if (var3 instanceof SignBlockEntity) {
                SignBlockEntity var4 = (SignBlockEntity)var3;
                if (var4.isEditable()) {
                    System.arraycopy(var1.getLines(), 0, var4.lines, 0, 4);
                    var4.markDirty();
                }

                var2 = true;
            }
        }

        if (!var2 && this.minecraft.player != null) {
            this.minecraft
                .player
                .sendMessage(new LiteralText("Unable to locate sign at " + var1.getPos().getX() + ", " + var1.getPos().getY() + ", " + var1.getPos().getZ()));
        }
    }

    @Override
    public void handleBlockEntityUpdate(BlockEntityUpdateS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        if (this.minecraft.world.isChunkLoaded(var1.getPos())) {
            BlockEntity var2 = this.minecraft.world.getBlockEntity(var1.getPos());
            int var3 = var1.getType();
            if (var3 == 1 && var2 instanceof MobSpawnerBlockEntity
                || var3 == 2 && var2 instanceof CommandBlockBlockEntity
                || var3 == 3 && var2 instanceof BeaconBlockEntity
                || var3 == 4 && var2 instanceof SkullBlockEntity
                || var3 == 5 && var2 instanceof FlowerPotBlockEntity
                || var3 == 6 && var2 instanceof BannerBlockEntity) {
                var2.readNbt(var1.getNbt());
            }
        }
    }

    @Override
    public void handleInventoryMenuData(InventoryMenuDataS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        LocalClientPlayerEntity var2 = this.minecraft.player;
        if (var2.menu != null && var2.menu.networkId == var1.getMenuId()) {
            var2.menu.setData(var1.getDataId(), var1.getValue());
        }
    }

    @Override
    public void handleEntityEquipment(EntityEquipmentS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        Entity var2 = this.world.getEntity(var1.getId());
        if (var2 != null) {
            var2.setEquipment(var1.getEquipmentSlot(), var1.getItem());
        }
    }

    @Override
    public void handleCloseInventoryMenu(CloseInventoryMenuS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        this.minecraft.player.doCloseMenu();
    }

    @Override
    public void handleBlockEvent(BlockEventS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        this.minecraft.world.addBlockEvent(var1.getPos(), var1.getBlock(), var1.getType(), var1.getData());
    }

    @Override
    public void handleBlockMiningProgress(BlockMiningProgressS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        this.minecraft.world.updateBlockMiningProgress(var1.getPlayerId(), var1.getPos(), var1.getProgress());
    }

    @Override
    public void handleWorldChunks(WorldChunksS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);

        for (int var2 = 0; var2 < var1.getChunkCount(); var2++) {
            int var3 = var1.getChunkX(var2);
            int var4 = var1.getChunkZ(var2);
            this.world.updateChunk(var3, var4, true);
            this.world.clearBlockResets(var3 << 4, 0, var4 << 4, (var3 << 4) + 15, 256, (var4 << 4) + 15);
            WorldChunk var5 = this.world.getChunkAt(var3, var4);
            var5.update(var1.getData(var2), var1.getSections(var2), true);
            this.world.notifyRegionChanged(var3 << 4, 0, var4 << 4, (var3 << 4) + 15, 256, (var4 << 4) + 15);
            if (!(this.world.dimension instanceof OverworldDimension)) {
                var5.resetBorderLightChecks();
            }
        }
    }

    @Override
    public void handleGameEvent(GameEventS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        LocalClientPlayerEntity var2 = this.minecraft.player;
        int var3 = var1.getEvent();
        float var4 = var1.getData();
        int var5 = MathHelper.floor(var4 + 0.5F);
        if (var3 >= 0 && var3 < GameEventS2CPacket.EVENT_MESSAGES.length && GameEventS2CPacket.EVENT_MESSAGES[var3] != null) {
            var2.addMessage(new TranslatableText(GameEventS2CPacket.EVENT_MESSAGES[var3]));
        }

        if (var3 == 1) {
            this.world.getData().setRaining(true);
            this.world.setRain(0.0F);
        } else if (var3 == 2) {
            this.world.getData().setRaining(false);
            this.world.setRain(1.0F);
        } else if (var3 == 3) {
            this.minecraft.interactionManager.setGameMode(WorldSettings__GameMode.byId(var5));
        } else if (var3 == 4) {
            this.minecraft.openScreen(new CreditsScreen());
        } else if (var3 == 5) {
            GameOptions var6 = this.minecraft.options;
            if (var4 == 0.0F) {
                this.minecraft.openScreen(new DemoScreen());
            } else if (var4 == 101.0F) {
                this.minecraft
                    .gui
                    .getChat()
                    .addMessage(
                        new TranslatableText(
                            "demo.help.movement",
                            GameOptions.getKeyName(var6.forwardKey.getKeyCode()),
                            GameOptions.getKeyName(var6.leftKey.getKeyCode()),
                            GameOptions.getKeyName(var6.backKey.getKeyCode()),
                            GameOptions.getKeyName(var6.rightKey.getKeyCode())
                        )
                    );
            } else if (var4 == 102.0F) {
                this.minecraft.gui.getChat().addMessage(new TranslatableText("demo.help.jump", GameOptions.getKeyName(var6.jumpKey.getKeyCode())));
            } else if (var4 == 103.0F) {
                this.minecraft.gui.getChat().addMessage(new TranslatableText("demo.help.inventory", GameOptions.getKeyName(var6.inventoryKey.getKeyCode())));
            }
        } else if (var3 == 6) {
            this.world.playSound(var2.x, var2.y + var2.getEyeHeight(), var2.z, "random.successful_hit", 0.18F, 0.45F, false);
        } else if (var3 == 7) {
            this.world.setRain(var4);
        } else if (var3 == 8) {
            this.world.setThunder(var4);
        } else if (var3 == 10) {
            this.world.addParticle(ParticleType.MOB_APPEARANCE, var2.x, var2.y, var2.z, 0.0, 0.0, 0.0);
            this.world.playSound(var2.x, var2.y, var2.z, "mob.guardian.curse", 1.0F, 1.0F, false);
        }
    }

    @Override
    public void handleMapData(MapDataS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        SavedMapData var2 = FilledMapItem.getMapData(var1.getId(), this.minecraft.world);
        var1.apply(var2);
        this.minecraft.gameRenderer.getMapRenderer().updateTexture(var2);
    }

    @Override
    public void handleWorldEvent(WorldEventS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        if (var1.isGlobal()) {
            this.minecraft.world.doGlobalEvent(var1.getEvent(), var1.getPos(), var1.getData());
        } else {
            this.minecraft.world.doEvent(var1.getEvent(), var1.getPos(), var1.getData());
        }
    }

    @Override
    public void handleStats(StatsS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        boolean var2 = false;

        for (Entry var4 : var1.getStats().entrySet()) {
            Stat var5 = (Stat)var4.getKey();
            int var6 = (Integer)var4.getValue();
            if (var5.isAchievement() && var6 > 0) {
                if (this.hasAchievements && this.minecraft.player.getStats().get(var5) == 0) {
                    AchievementStat var7 = (AchievementStat)var5;
                    this.minecraft.toast.set(var7);
                    this.minecraft.getTwitchStream().sendActionMetadata(new AchievementMetadata(var7), 0L);
                    if (var5 == Achievements.OPEN_INVENTORY) {
                        this.minecraft.options.showInventoryAchievementHint = false;
                        this.minecraft.options.save();
                    }
                }

                var2 = true;
            }

            this.minecraft.player.getStats().set(this.minecraft.player, var5, var6);
        }

        if (!this.hasAchievements && !var2 && this.minecraft.options.showInventoryAchievementHint) {
            this.minecraft.toast.setTutorial(Achievements.OPEN_INVENTORY);
        }

        this.hasAchievements = true;
        if (this.minecraft.screen instanceof StatsListener) {
            ((StatsListener)this.minecraft.screen).onStatsReady();
        }
    }

    @Override
    public void handleEntityStatusEffect(EntityStatusEffectS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        Entity var2 = this.world.getEntity(var1.getId());
        if (var2 instanceof LivingEntity) {
            StatusEffectInstance var3 = new StatusEffectInstance(var1.getEffect(), var1.getDuration(), var1.getAmplifier(), false, var1.getParticles());
            var3.setPermanent(var1.isPermanent());
            ((LivingEntity)var2).addStatusEffect(var3);
        }
    }

    @Override
    public void handlePlayerCombat(PlayerCombatS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        Entity var2 = this.world.getEntity(var1.killerId);
        LivingEntity var3 = var2 instanceof LivingEntity ? (LivingEntity)var2 : null;
        if (var1.event == PlayerCombatS2CPacket__Event.END_COMBAT) {
            long var4 = 1000 * var1.duration / 20;
            PlayerCombatMetadata var6 = new PlayerCombatMetadata(this.minecraft.player, var3);
            this.minecraft.getTwitchStream().sendSpanMetadata(var6, 0L - var4, 0L);
        } else if (var1.event == PlayerCombatS2CPacket__Event.ENTITY_DIED) {
            Entity var7 = this.world.getEntity(var1.playerId);
            if (var7 instanceof PlayerEntity) {
                PlayerDeathMetadata var5 = new PlayerDeathMetadata((PlayerEntity)var7, var3);
                var5.setDescription(var1.message);
                this.minecraft.getTwitchStream().sendActionMetadata(var5, 0L);
            }
        }
    }

    @Override
    public void handleDifficulty(DifficultyS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        this.minecraft.world.getData().setDifficulty(var1.getDifficulty());
        this.minecraft.world.getData().setDifficultyLocked(var1.getLocked());
    }

    @Override
    public void handleCamera(CameraS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        Entity var2 = var1.getCamera(this.world);
        if (var2 != null) {
            this.minecraft.setCamera(var2);
        }
    }

    @Override
    public void handleWorldBorder(WorldBorderS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        var1.apply(this.world.getWorldBorder());
    }

    @Override
    public void handleTitles(TitlesS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        TitlesS2CPacket__Type var2 = var1.getType();
        String var3 = null;
        String var4 = null;
        String var5 = var1.getText() != null ? var1.getText().getFormattedString() : "";
        switch (var2) {
            case TITLE:
                var3 = var5;
                break;
            case SUBTITLE:
                var4 = var5;
                break;
            case RESET:
                this.minecraft.gui.setTitles("", "", -1, -1, -1);
                this.minecraft.gui.resetTitleTimes();
                return;
        }

        this.minecraft.gui.setTitles(var3, var4, var1.getFadeIn(), var1.getDuration(), var1.getFadeOut());
    }

    @Override
    public void handleCompressionThreshold(CompressionThresholdS2CPacket var1) {
        if (!this.connection.isLocal()) {
            this.connection.setCompressionThreshold(var1.getCompressionThreshold());
        }
    }

    @Override
    public void handleTabList(TabListS2CPacket var1) {
        this.minecraft.gui.getPlayerTabOverlay().setHeader(var1.getHeader().getFormattedString().length() == 0 ? null : var1.getHeader());
        this.minecraft.gui.getPlayerTabOverlay().setFooter(var1.getFooter().getFormattedString().length() == 0 ? null : var1.getFooter());
    }

    @Override
    public void handleEntityRemoveStatusEffect(EntityRemoveStatusEffectS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        Entity var2 = this.world.getEntity(var1.getId());
        if (var2 instanceof LivingEntity) {
            ((LivingEntity)var2).removeEffect(var1.getEffect());
        }
    }

    @Override
    public void handlePlayerInfo(PlayerInfoS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);

        for (PlayerInfoS2CPacket__Entry var3 : var1.getEntries()) {
            if (var1.getAction() == PlayerInfoS2CPacket__Action.REMOVE_PLAYER) {
                this.onlinePlayers.remove(var3.getProfile().getId());
            } else {
                PlayerInfo var4 = (PlayerInfo)this.onlinePlayers.get(var3.getProfile().getId());
                if (var1.getAction() == PlayerInfoS2CPacket__Action.ADD_PLAYER) {
                    var4 = new PlayerInfo(var3);
                    this.onlinePlayers.put(var4.getProfile().getId(), var4);
                }

                if (var4 != null) {
                    switch (var1.getAction()) {
                        case ADD_PLAYER:
                            var4.setGameMode(var3.getGameMode());
                            var4.setPing(var3.getPing());
                            break;
                        case UPDATE_GAME_MODE:
                            var4.setGameMode(var3.getGameMode());
                            break;
                        case UPDATE_PING:
                            var4.setPing(var3.getPing());
                            break;
                        case UPDATE_DISPLAY_NAME:
                            var4.setDisplayName(var3.getDisplayName());
                    }
                }
            }
        }
    }

    @Override
    public void handleKeepAlive(KeepAliveS2CPacket var1) {
        this.sendPacket(new KeepAliveC2SPacket(var1.getTimeMillis()));
    }

    @Override
    public void handlePlayerAbilities(PlayerAbilitiesS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        LocalClientPlayerEntity var2 = this.minecraft.player;
        var2.abilities.flying = var1.isFlying();
        var2.abilities.creativeMode = var1.isCreativeMode();
        var2.abilities.invulnerable = var1.isInvulnerable();
        var2.abilities.canFly = var1.allowsFlying();
        var2.abilities.setFlySpeed(var1.getFlySpeed());
        var2.abilities.setWalkSpeed(var1.getWalkSpeed());
    }

    @Override
    public void handleCommandSuggestions(CommandSuggestionsS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        String[] var2 = var1.getSuggestions();
        if (this.minecraft.screen instanceof ChatScreen) {
            ChatScreen var3 = (ChatScreen)this.minecraft.screen;
            var3.setMessageHistory(var2);
        }
    }

    @Override
    public void handleSoundEvent(SoundEventS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        this.minecraft.world.playSound(var1.getX(), var1.getY(), var1.getZ(), var1.getSound(), var1.getVolume(), var1.getPitch(), false);
    }

    @Override
    public void handleResourcePack(ResourcePackS2CPacket var1) {
        String var2 = var1.getUrl();
        String var3 = var1.getHash();
        if (var2.startsWith("level://")) {
            String var4 = var2.substring("level://".length());
            File var5 = new File(this.minecraft.gameDir, "saves");
            File var6 = new File(var5, var4);
            if (var6.isFile()) {
                this.connection.send(new ResourcePackC2SPacket(var3, ResourcePackC2SPacket__Response.ACCEPTED));
                Futures.addCallback(this.minecraft.getResourcePacks().applyServerPack(var6), new ClientPlayNetworkHandler__69828781(this, var3));
            } else {
                this.connection.send(new ResourcePackC2SPacket(var3, ResourcePackC2SPacket__Response.FAILED_DOWNLOAD));
            }
        } else {
            if (this.minecraft.getCurrentServerEntry() != null
                && this.minecraft.getCurrentServerEntry().getResourcePackStatus() == ServerListEntry__ResourcePackStatus.ENABLED) {
                this.connection.send(new ResourcePackC2SPacket(var3, ResourcePackC2SPacket__Response.ACCEPTED));
                Futures.addCallback(this.minecraft.getResourcePacks().downloadServerPack(var2, var3), new ClientPlayNetworkHandler__77147747(this, var3));
            } else if (this.minecraft.getCurrentServerEntry() != null
                && this.minecraft.getCurrentServerEntry().getResourcePackStatus() != ServerListEntry__ResourcePackStatus.PROMPT) {
                this.connection.send(new ResourcePackC2SPacket(var3, ResourcePackC2SPacket__Response.DECLINED));
            } else {
                this.minecraft.executeTask(new ClientPlayNetworkHandler__10912577(this, var3, var2));
            }
        }
    }

    @Override
    public void handleEntitySync(EntitySyncS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        Entity var2 = var1.getEntity(this.world);
        if (var2 != null) {
            var2.syncNbt(var1.getNbt());
        }
    }

    @Override
    public void handleCustomPayload(CustomPayloadS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        if ("MC|TrList".equals(var1.getChannel())) {
            PacketByteBuf var2 = var1.getData();

            try {
                int var3 = var2.readInt();
                Screen var4 = this.minecraft.screen;
                if (var4 != null && var4 instanceof VillagerScreen && var3 == this.minecraft.player.menu.networkId) {
                    Trader var5 = ((VillagerScreen)var4).getTrader();
                    TradeOffers var6 = TradeOffers.deserialize(var2);
                    var5.setOffers(var6);
                }
            } catch (IOException var10) {
                LOGGER.error("Couldn't load trade info", var10);
            } finally {
                var2.release();
            }
        } else if ("MC|Brand".equals(var1.getChannel())) {
            this.minecraft.player.setServerBrand(var1.getData().readString(32767));
        } else if ("MC|BOpen".equals(var1.getChannel())) {
            ItemStack var12 = this.minecraft.player.getItemInHand();
            if (var12 != null && var12.getItem() == Items.WRITTEN_BOOK) {
                this.minecraft.openScreen(new BookEditScreen(this.minecraft.player, var12, false));
            }
        }
    }

    @Override
    public void handleScoreboardObjective(ScoreboardObjectiveS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        Scoreboard var2 = this.world.getScoreboard();
        if (var1.getAction() == 0) {
            ScoreboardObjective var3 = var2.createObjective(var1.getName(), ScoreboardCriterion.DUMMY);
            var3.setDisplayName(var1.getDisplayName());
            var3.setRenderType(var1.getRenderType());
        } else {
            ScoreboardObjective var4 = var2.getObjective(var1.getName());
            if (var1.getAction() == 1) {
                var2.removeObjective(var4);
            } else if (var1.getAction() == 2) {
                var4.setDisplayName(var1.getDisplayName());
                var4.setRenderType(var1.getRenderType());
            }
        }
    }

    @Override
    public void handleScoreboardScore(ScoreboardScoreS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        Scoreboard var2 = this.world.getScoreboard();
        ScoreboardObjective var3 = var2.getObjective(var1.getObjective());
        if (var1.getUpdateMode() == ScoreboardScoreS2CPacket__UpdateMode.CHANGE) {
            ScoreboardScore var4 = var2.getScore(var1.getOwner(), var3);
            var4.set(var1.getScore());
        } else if (var1.getUpdateMode() == ScoreboardScoreS2CPacket__UpdateMode.REMOVE) {
            if (StringUtils.isStringEmpty(var1.getObjective())) {
                var2.removeScore(var1.getOwner(), null);
            } else if (var3 != null) {
                var2.removeScore(var1.getOwner(), var3);
            }
        }
    }

    @Override
    public void handleScoreboardDisplay(ScoreboardDisplayS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        Scoreboard var2 = this.world.getScoreboard();
        if (var1.getObjective().length() == 0) {
            var2.setDisplayObjective(var1.getSlot(), null);
        } else {
            ScoreboardObjective var3 = var2.getObjective(var1.getObjective());
            var2.setDisplayObjective(var1.getSlot(), var3);
        }
    }

    @Override
    public void handleTeam(TeamS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        Scoreboard var2 = this.world.getScoreboard();
        Team var3;
        if (var1.getAction() == 0) {
            var3 = var2.addTeam(var1.getName());
        } else {
            var3 = var2.getTeam(var1.getName());
        }

        if (var1.getAction() == 0 || var1.getAction() == 2) {
            var3.setDisplayName(var1.getDisplayName());
            var3.setPrefix(var1.getPrefix());
            var3.setSuffix(var1.getSuffix());
            var3.setColor(Formatting.byId(var1.getColor()));
            var3.unpackFriendlyFlags(var1.getFlags());
            AbstractTeam__Visibility var4 = AbstractTeam__Visibility.byKey(var1.getNameTagVisibility());
            if (var4 != null) {
                var3.setNameTagVisibility(var4);
            }
        }

        if (var1.getAction() == 0 || var1.getAction() == 3) {
            for (String var5 : var1.getMembers()) {
                var2.addMemberToTeam(var5, var1.getName());
            }
        }

        if (var1.getAction() == 4) {
            for (String var8 : var1.getMembers()) {
                var2.removeMemberFromTeam(var8, var3);
            }
        }

        if (var1.getAction() == 1) {
            var2.removeTeam(var3);
        }
    }

    @Override
    public void handleParticle(ParticleS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        if (var1.getCount() == 0) {
            double var2 = var1.getVelocityScale() * var1.getVelocityX();
            double var4 = var1.getVelocityScale() * var1.getVelocityY();
            double var6 = var1.getVelocityScale() * var1.getVelocityZ();

            try {
                this.world.addParticle(var1.getType(), var1.getIgnoreDistance(), var1.getX(), var1.getY(), var1.getZ(), var2, var4, var6, var1.getParameters());
            } catch (Throwable var17) {
                LOGGER.warn("Could not spawn particle effect " + var1.getType());
            }
        } else {
            for (int var18 = 0; var18 < var1.getCount(); var18++) {
                double var3 = this.random.nextGaussian() * var1.getVelocityX();
                double var5 = this.random.nextGaussian() * var1.getVelocityY();
                double var7 = this.random.nextGaussian() * var1.getVelocityZ();
                double var9 = this.random.nextGaussian() * var1.getVelocityScale();
                double var11 = this.random.nextGaussian() * var1.getVelocityScale();
                double var13 = this.random.nextGaussian() * var1.getVelocityScale();

                try {
                    this.world
                        .addParticle(
                            var1.getType(),
                            var1.getIgnoreDistance(),
                            var1.getX() + var3,
                            var1.getY() + var5,
                            var1.getZ() + var7,
                            var9,
                            var11,
                            var13,
                            var1.getParameters()
                        );
                } catch (Throwable var16) {
                    LOGGER.warn("Could not spawn particle effect " + var1.getType());
                    return;
                }
            }
        }
    }

    @Override
    public void handleEntityAttributes(EntityAttributesS2CPacket var1) {
        PacketUtils.ensureOnSameThread(var1, this, this.minecraft);
        Entity var2 = this.world.getEntity(var1.getEntityId());
        if (var2 != null) {
            if (!(var2 instanceof LivingEntity)) {
                throw new IllegalStateException("Server tried to update attributes of a non-living entity (actually: " + var2 + ")");
            }

            AbstractEntityAttributeContainer var3 = ((LivingEntity)var2).getAttributes();

            for (EntityAttributesS2CPacket__Entry var5 : var1.getEntries()) {
                EntityAttributeInstance var6 = var3.get(var5.getId());
                if (var6 == null) {
                    var6 = var3.register(new RangedEntityAttribute(null, var5.getId(), 0.0, Double.MIN_NORMAL, Double.MAX_VALUE));
                }

                var6.setBase(var5.getBaseValue());
                var6.clearModifiers();

                for (AttributeModifier var8 : var5.getModifiers()) {
                    var6.addModifier(var8);
                }
            }
        }
    }

    public Connection getConnection() {
        return this.connection;
    }

    public Collection getOnlinePlayers() {
        return this.onlinePlayers.values();
    }

    public PlayerInfo getOnlinePlayer(UUID var1) {
        return (PlayerInfo)this.onlinePlayers.get(var1);
    }

    public PlayerInfo getOnlinePlayer(String var1) {
        for (PlayerInfo var3 : this.onlinePlayers.values()) {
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

