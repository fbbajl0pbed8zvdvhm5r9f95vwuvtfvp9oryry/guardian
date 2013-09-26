package net.minecraft.client.network.handler;

import com.google.common.base.Charsets;
import com.google.gson.Gson;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import com.mojang.authlib.exceptions.InvalidCredentialsException;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.net.InetAddress;
import java.net.Socket;
import java.security.PublicKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.Map.Entry;
import javax.crypto.SecretKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
import net.minecraft.client.ClientPlayerInteractionManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.entity.living.player.RemoteClientPlayerEntity;
import net.minecraft.client.entity.particle.EmitterParticle;
import net.minecraft.client.entity.particle.EntityPickupParticle;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.CreditsScreen;
import net.minecraft.client.gui.screen.DemoScreen;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.inventory.menu.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.inventory.menu.VillagerScreen;
import net.minecraft.client.gui.screen.menu.ServerDisconnectedScreen;
import net.minecraft.client.gui.screen.menu.StatsListener;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.SoundCategory;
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
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AbstractEntityAttributeContainer;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.RangedEntityAttribute;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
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
import net.minecraft.inventory.AnimalInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.Connection;
import net.minecraft.network.LocalConnection;
import net.minecraft.network.PacketHandler;
import net.minecraft.network.RemoteConnection;
import net.minecraft.network.encryption.EncryptionUtils;
import net.minecraft.network.packet.AddEntityPacket;
import net.minecraft.network.packet.AddExperienceOrbPacket;
import net.minecraft.network.packet.AddGlobalEntityPacket;
import net.minecraft.network.packet.AddMobPacket;
import net.minecraft.network.packet.AddPaintingPacket;
import net.minecraft.network.packet.AddPlayerPacket;
import net.minecraft.network.packet.AttachEntityPacket;
import net.minecraft.network.packet.BlockEntityUpdatePacket;
import net.minecraft.network.packet.BlockEventPacket;
import net.minecraft.network.packet.BlockMiningProgressPacket;
import net.minecraft.network.packet.BlockUpdatePacket;
import net.minecraft.network.packet.BlocksUpdatePacket;
import net.minecraft.network.packet.ChatMessagePacket;
import net.minecraft.network.packet.ClientReplyPacket;
import net.minecraft.network.packet.ClientStatusPacket;
import net.minecraft.network.packet.CloseInventoryMenuPacket;
import net.minecraft.network.packet.CommandSuggestionsPacket;
import net.minecraft.network.packet.CustomPayloadPacket;
import net.minecraft.network.packet.DisconnectPacket;
import net.minecraft.network.packet.EntityAnimationPacket;
import net.minecraft.network.packet.EntityAttributesPacket;
import net.minecraft.network.packet.EntityAttributesPacket__Entry;
import net.minecraft.network.packet.EntityDataPacket;
import net.minecraft.network.packet.EntityEquipmentPacket;
import net.minecraft.network.packet.EntityEventPacket;
import net.minecraft.network.packet.EntityHeadAnglesPacket;
import net.minecraft.network.packet.EntityMovePacket;
import net.minecraft.network.packet.EntityPickupPacket;
import net.minecraft.network.packet.EntityRemoveStatusEffectPacket;
import net.minecraft.network.packet.EntityStatusEffectPacket;
import net.minecraft.network.packet.EntityTeleportPacket;
import net.minecraft.network.packet.EntityVelocityPacket;
import net.minecraft.network.packet.ExplosionPacket;
import net.minecraft.network.packet.GameEventPacket;
import net.minecraft.network.packet.InventoryMenuConfirmPacket;
import net.minecraft.network.packet.InventoryMenuContentPacket;
import net.minecraft.network.packet.InventoryMenuDataPacket;
import net.minecraft.network.packet.InventoryMenuSlotContentPacket;
import net.minecraft.network.packet.KeepAlivePacket;
import net.minecraft.network.packet.KeyPacket;
import net.minecraft.network.packet.LoginPacket;
import net.minecraft.network.packet.MapDataPacket;
import net.minecraft.network.packet.OpenInventoryMenuPacket;
import net.minecraft.network.packet.OpenSignEditorPacket;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.ParticlePacket;
import net.minecraft.network.packet.PlayerAbilitiesPacket;
import net.minecraft.network.packet.PlayerHealthPacket;
import net.minecraft.network.packet.PlayerInfoPacket;
import net.minecraft.network.packet.PlayerMovePacket;
import net.minecraft.network.packet.PlayerRespawnPacket;
import net.minecraft.network.packet.PlayerSleepPacket;
import net.minecraft.network.packet.PlayerXpPacket;
import net.minecraft.network.packet.RemoveEntitiesPacket;
import net.minecraft.network.packet.ScoreboardDisplayPacket;
import net.minecraft.network.packet.ScoreboardObjectivePacket;
import net.minecraft.network.packet.ScoreboardScorePacket;
import net.minecraft.network.packet.SelectSlotPacket;
import net.minecraft.network.packet.SignUpdatePacket;
import net.minecraft.network.packet.SoundEventPacket;
import net.minecraft.network.packet.SpawnPointPacket;
import net.minecraft.network.packet.StatsPacket;
import net.minecraft.network.packet.TeamPacket;
import net.minecraft.network.packet.WorldChunkPacket;
import net.minecraft.network.packet.WorldChunksPacket;
import net.minecraft.network.packet.WorldEventPacket;
import net.minecraft.network.packet.WorldTimePacket;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.stat.Stat;
import net.minecraft.stat.achievement.AchievementStat;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.Text__Serializer;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.dimension.OverworldDimension;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.map.SavedMapData;
import net.minecraft.world.storage.SavedDataStorage;
import net.minecraft.world.village.trade.TradeOffers;
import net.minecraft.world.village.trade.Trader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientNetworkHandler extends PacketHandler {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new Gson();
    private boolean disconnected;
    private final MinecraftSessionService sessionService;
    private Connection connection;
    public String message;
    private Minecraft minecraft;
    private ClientWorld world;
    private boolean started;
    public SavedDataStorage savedDataStorage = new SavedDataStorage(null);
    private Map onlinePlayersByName = new HashMap();
    public List onlinePlayers = new ArrayList();
    public int maxPlayerCount = 20;
    private Screen callbackScreen;
    private boolean hasAchievements = false;
    Random random = new Random();

    public ClientNetworkHandler(Minecraft var1, String var2, int var3) {
        this.minecraft = var1;
        Socket var4 = new Socket(InetAddress.getByName(var2), var3);
        this.connection = new RemoteConnection(var4, "Client", this);
        this.sessionService = new YggdrasilAuthenticationService(var1.getNetworkProxy(), UUID.randomUUID().toString()).createMinecraftSessionService();
    }

    public ClientNetworkHandler(Minecraft var1, String var2, int var3, Screen var4) {
        this.minecraft = var1;
        this.callbackScreen = var4;
        Socket var5 = new Socket(InetAddress.getByName(var2), var3);
        this.connection = new RemoteConnection(var5, "Client", this);
        this.sessionService = new YggdrasilAuthenticationService(var1.getNetworkProxy(), UUID.randomUUID().toString()).createMinecraftSessionService();
    }

    public ClientNetworkHandler(Minecraft var1, IntegratedServer var2) {
        this.minecraft = var1;
        this.connection = new LocalConnection(this);
        var2.getConnection().setConnection((LocalConnection)this.connection, var1.getSession().getProfile());
        this.sessionService = new YggdrasilAuthenticationService(var1.getNetworkProxy(), UUID.randomUUID().toString()).createMinecraftSessionService();
    }

    public void closeWorld() {
        if (this.connection != null) {
            this.connection.interrupt();
        }

        this.connection = null;
        this.world = null;
    }

    public void tick() {
        if (!this.disconnected && this.connection != null) {
            this.connection.tick();
        }

        if (this.connection != null) {
            this.connection.interrupt();
        }
    }

    @Override
    public void handleKey(KeyPacket var1) {
        String var2 = var1.getServerKey().trim();
        PublicKey var3 = var1.getPublicKey();
        SecretKey var4 = EncryptionUtils.generateSecretKey();
        if (!"-".equals(var2)) {
            String var5 = new BigInteger(EncryptionUtils.digest(var2, var3, var4)).toString(16);

            try {
                this.sessionService.joinServer(this.minecraft.getSession().getProfile(), this.minecraft.getSession().getAccessToken(), var2);
            } catch (AuthenticationUnavailableException var7) {
                this.connection.disconnect("disconnect.loginFailedInfo", I18n.translate("disconnect.loginFailedInfo.serversUnavailable"));
                return;
            } catch (InvalidCredentialsException var8) {
                this.connection.disconnect("disconnect.loginFailedInfo", I18n.translate("disconnect.loginFailedInfo.invalidSession"));
                return;
            } catch (AuthenticationException var9) {
                this.connection.disconnect("disconnect.loginFailedInfo", var9.getMessage());
                return;
            }
        }

        this.sendPacket(new ClientReplyPacket(var4, var3, var1.getNonce()));
    }

    @Override
    public void handleClientReply(ClientReplyPacket var1) {
        this.sendPacket(new ClientStatusPacket(0));
    }

    @Override
    public void handleLogin(LoginPacket var1) {
        this.minecraft.interactionManager = new ClientPlayerInteractionManager(this.minecraft, this);
        this.world = new ClientWorld(
            this, new WorldSettings(0L, var1.gameMode, false, var1.hardcore, var1.generatorType), var1.dimension, var1.difficulty, this.minecraft.profiler
        );
        this.world.isMultiplayer = true;
        this.minecraft.setWorld(this.world);
        this.minecraft.player.dimension = var1.dimension;
        this.minecraft.openScreen(new DownloadingTerrainScreen(this));
        this.minecraft.player.networkId = var1.gameVersion;
        this.maxPlayerCount = var1.maxPlayerCount;
        this.minecraft.interactionManager.setGameMode(var1.gameMode);
        this.minecraft.options.syncClientSettings();
        this.connection.send(new CustomPayloadPacket("MC|Brand", ClientBrandRetriever.getClientModName().getBytes(Charsets.UTF_8)));
    }

    @Override
    public void handleAddEntity(AddEntityPacket var1) {
        double var2 = var1.x / 32.0;
        double var4 = var1.y / 32.0;
        double var6 = var1.z / 32.0;
        Entity var8 = null;
        if (var1.type == 10) {
            var8 = MinecartEntity.create(this.world, var2, var4, var6, var1.data);
        } else if (var1.type == 90) {
            Entity var9 = this.getEntity(var1.data);
            if (var9 instanceof PlayerEntity) {
                var8 = new FishingBobberEntity(this.world, var2, var4, var6, (PlayerEntity)var9);
            }

            var1.data = 0;
        } else if (var1.type == 60) {
            var8 = new ArrowEntity(this.world, var2, var4, var6);
        } else if (var1.type == 61) {
            var8 = new SnowballEntity(this.world, var2, var4, var6);
        } else if (var1.type == 71) {
            var8 = new ItemFrameEntity(this.world, (int)var2, (int)var4, (int)var6, var1.data);
            var1.data = 0;
        } else if (var1.type == 77) {
            var8 = new LeadKnotEntity(this.world, (int)var2, (int)var4, (int)var6);
            var1.data = 0;
        } else if (var1.type == 65) {
            var8 = new EnderPearlEntity(this.world, var2, var4, var6);
        } else if (var1.type == 72) {
            var8 = new EnderEyeEntity(this.world, var2, var4, var6);
        } else if (var1.type == 76) {
            var8 = new FireworksEntity(this.world, var2, var4, var6, null);
        } else if (var1.type == 63) {
            var8 = new FireballEntity(this.world, var2, var4, var6, var1.velocityX / 8000.0, var1.velocityY / 8000.0, var1.velocityZ / 8000.0);
            var1.data = 0;
        } else if (var1.type == 64) {
            var8 = new SmallFireballEntity(this.world, var2, var4, var6, var1.velocityX / 8000.0, var1.velocityY / 8000.0, var1.velocityZ / 8000.0);
            var1.data = 0;
        } else if (var1.type == 66) {
            var8 = new WitherSkullEntity(this.world, var2, var4, var6, var1.velocityX / 8000.0, var1.velocityY / 8000.0, var1.velocityZ / 8000.0);
            var1.data = 0;
        } else if (var1.type == 62) {
            var8 = new EggEntity(this.world, var2, var4, var6);
        } else if (var1.type == 73) {
            var8 = new PotionEntity(this.world, var2, var4, var6, var1.data);
            var1.data = 0;
        } else if (var1.type == 75) {
            var8 = new ExperienceBottleEntity(this.world, var2, var4, var6);
            var1.data = 0;
        } else if (var1.type == 1) {
            var8 = new BoatEntity(this.world, var2, var4, var6);
        } else if (var1.type == 50) {
            var8 = new PrimedTntEntity(this.world, var2, var4, var6, null);
        } else if (var1.type == 51) {
            var8 = new EnderCrystalEntity(this.world, var2, var4, var6);
        } else if (var1.type == 2) {
            var8 = new ItemEntity(this.world, var2, var4, var6);
        } else if (var1.type == 70) {
            var8 = new FallingBlockEntity(this.world, var2, var4, var6, Block.byId(var1.data & 65535), var1.data >> 16);
            var1.data = 0;
        }

        if (var8 != null) {
            var8.lastKnownX = var1.x;
            var8.lastKnownY = var1.y;
            var8.lastKnownZ = var1.z;
            var8.pitch = var1.pitch * 360 / 256.0F;
            var8.yaw = var1.yaw * 360 / 256.0F;
            Entity[] var12 = var8.getParts();
            if (var12 != null) {
                int var10 = var1.id - var8.networkId;

                for (int var11 = 0; var11 < var12.length; var11++) {
                    var12[var11].networkId += var10;
                }
            }

            var8.networkId = var1.id;
            this.world.forceEntity(var1.id, var8);
            if (var1.data > 0) {
                if (var1.type == 60) {
                    Entity var13 = this.getEntity(var1.data);
                    if (var13 instanceof LivingEntity) {
                        ArrowEntity var14 = (ArrowEntity)var8;
                        var14.shooter = var13;
                    }
                }

                var8.lerpVelocity(var1.velocityX / 8000.0, var1.velocityY / 8000.0, var1.velocityZ / 8000.0);
            }
        }
    }

    @Override
    public void handleAddExperienceOrb(AddExperienceOrbPacket var1) {
        ExperienceOrbEntity var2 = new ExperienceOrbEntity(this.world, var1.x, var1.y, var1.z, var1.xp);
        var2.lastKnownX = var1.x;
        var2.lastKnownY = var1.y;
        var2.lastKnownZ = var1.z;
        var2.yaw = 0.0F;
        var2.pitch = 0.0F;
        var2.networkId = var1.id;
        this.world.forceEntity(var1.id, var2);
    }

    @Override
    public void handleAddGlobalEntity(AddGlobalEntityPacket var1) {
        double var2 = var1.x / 32.0;
        double var4 = var1.y / 32.0;
        double var6 = var1.z / 32.0;
        LightningBoltEntity var8 = null;
        if (var1.type == 1) {
            var8 = new LightningBoltEntity(this.world, var2, var4, var6);
        }

        if (var8 != null) {
            var8.lastKnownX = var1.x;
            var8.lastKnownY = var1.y;
            var8.lastKnownZ = var1.z;
            var8.yaw = 0.0F;
            var8.pitch = 0.0F;
            var8.networkId = var1.id;
            this.world.addGlobalEntity(var8);
        }
    }

    @Override
    public void handleAddPainting(AddPaintingPacket var1) {
        PaintingEntity var2 = new PaintingEntity(this.world, var1.x, var1.y, var1.z, var1.facing, var1.motive);
        this.world.forceEntity(var1.id, var2);
    }

    @Override
    public void handleEntityVelocity(EntityVelocityPacket var1) {
        Entity var2 = this.getEntity(var1.id);
        if (var2 != null) {
            var2.lerpVelocity(var1.velocityX / 8000.0, var1.velocityY / 8000.0, var1.velocityZ / 8000.0);
        }
    }

    @Override
    public void handleEntityData(EntityDataPacket var1) {
        Entity var2 = this.getEntity(var1.id);
        if (var2 != null && var1.getDataEntries() != null) {
            var2.getSyncedData().update(var1.getDataEntries());
        }
    }

    @Override
    public void handleAddPlayer(AddPlayerPacket var1) {
        double var2 = var1.x / 32.0;
        double var4 = var1.y / 32.0;
        double var6 = var1.z / 32.0;
        float var8 = var1.yaw * 360 / 256.0F;
        float var9 = var1.pitch * 360 / 256.0F;
        RemoteClientPlayerEntity var10 = new RemoteClientPlayerEntity(this.minecraft.world, var1.profile);
        var10.lastX = var10.prevX = var10.lastKnownX = var1.x;
        var10.lastY = var10.prevY = var10.lastKnownY = var1.y;
        var10.lastZ = var10.prevZ = var10.lastKnownZ = var1.z;
        int var11 = var1.itemInHand;
        if (var11 == 0) {
            var10.inventory.items[var10.inventory.selectedSlot] = null;
        } else {
            var10.inventory.items[var10.inventory.selectedSlot] = new ItemStack(Item.byId(var11), 1, 0);
        }

        var10.updatePositionAndAngles(var2, var4, var6, var8, var9);
        this.world.forceEntity(var1.id, var10);
        List var12 = var1.getDataEntries();
        if (var12 != null) {
            var10.getSyncedData().update(var12);
        }
    }

    @Override
    public void handleEntityTeleport(EntityTeleportPacket var1) {
        Entity var2 = this.getEntity(var1.id);
        if (var2 != null) {
            var2.lastKnownX = var1.x;
            var2.lastKnownY = var1.y;
            var2.lastKnownZ = var1.z;
            double var3 = var2.lastKnownX / 32.0;
            double var5 = var2.lastKnownY / 32.0 + 0.015625;
            double var7 = var2.lastKnownZ / 32.0;
            float var9 = var1.yaw * 360 / 256.0F;
            float var10 = var1.pitch * 360 / 256.0F;
            var2.lerpPositionAndAngles(var3, var5, var7, var9, var10, 3);
        }
    }

    @Override
    public void handleSelectSlot(SelectSlotPacket var1) {
        if (var1.slot >= 0 && var1.slot < PlayerInventory.getHotbarSize()) {
            this.minecraft.player.inventory.selectedSlot = var1.slot;
        }
    }

    @Override
    public void handleEntityMove(EntityMovePacket var1) {
        Entity var2 = this.getEntity(var1.id);
        if (var2 != null) {
            var2.lastKnownX = var2.lastKnownX + var1.dx;
            var2.lastKnownY = var2.lastKnownY + var1.dy;
            var2.lastKnownZ = var2.lastKnownZ + var1.dz;
            double var3 = var2.lastKnownX / 32.0;
            double var5 = var2.lastKnownY / 32.0;
            double var7 = var2.lastKnownZ / 32.0;
            float var9 = var1.hasAngles ? var1.yaw * 360 / 256.0F : var2.yaw;
            float var10 = var1.hasAngles ? var1.pitch * 360 / 256.0F : var2.pitch;
            var2.lerpPositionAndAngles(var3, var5, var7, var9, var10, 3);
        }
    }

    @Override
    public void handleEntityHeadAngles(EntityHeadAnglesPacket var1) {
        Entity var2 = this.getEntity(var1.id);
        if (var2 != null) {
            float var3 = var1.headYaw * 360 / 256.0F;
            var2.setHeadYaw(var3);
        }
    }

    @Override
    public void handleRemoveEntities(RemoveEntitiesPacket var1) {
        for (int var2 = 0; var2 < var1.ids.length; var2++) {
            this.world.removeEntity(var1.ids[var2]);
        }
    }

    @Override
    public void handlePlayerMove(PlayerMovePacket var1) {
        LocalClientPlayerEntity var2 = this.minecraft.player;
        double var3 = var2.x;
        double var5 = var2.y;
        double var7 = var2.z;
        float var9 = var2.yaw;
        float var10 = var2.pitch;
        if (var1.hasPos) {
            var3 = var1.x;
            var5 = var1.minY;
            var7 = var1.z;
        }

        if (var1.hasAngles) {
            var9 = var1.yaw;
            var10 = var1.pitch;
        }

        var2.eyeHeightSneakOffset = 0.0F;
        var2.velocityX = var2.velocityY = var2.velocityZ = 0.0;
        var2.updatePositionAndAngles(var3, var5, var7, var9, var10);
        var1.x = var2.x;
        var1.minY = var2.shape.minY;
        var1.z = var2.z;
        var1.y = var2.y;
        this.connection.send(var1);
        if (!this.started) {
            this.minecraft.player.lastX = this.minecraft.player.x;
            this.minecraft.player.lastY = this.minecraft.player.y;
            this.minecraft.player.lastZ = this.minecraft.player.z;
            this.started = true;
            this.minecraft.openScreen(null);
        }
    }

    @Override
    public void handleBlocksUpdate(BlocksUpdatePacket var1) {
        int var2 = var1.chunkX * 16;
        int var3 = var1.chunkZ * 16;
        if (var1.updates != null) {
            DataInputStream var4 = new DataInputStream(new ByteArrayInputStream(var1.updates));

            try {
                for (int var5 = 0; var5 < var1.blockChangeCount; var5++) {
                    short var6 = var4.readShort();
                    short var7 = var4.readShort();
                    int var8 = var7 >> 4 & 4095;
                    int var9 = var7 & 15;
                    int var10 = var6 >> 12 & 15;
                    int var11 = var6 >> 8 & 15;
                    int var12 = var6 & 255;
                    this.world.setBlockWithMetadataFromPacket(var10 + var2, var12, var11 + var3, Block.byId(var8), var9);
                }
            } catch (IOException var13) {
            }
        }
    }

    @Override
    public void handleWorldChunk(WorldChunkPacket var1) {
        if (var1.full) {
            if (var1.sectionsWithData == 0) {
                this.world.updateChunk(var1.chunkX, var1.chunkZ, false);
                return;
            }

            this.world.updateChunk(var1.chunkX, var1.chunkZ, true);
        }

        this.world.clearBlockResets(var1.chunkX << 4, 0, var1.chunkZ << 4, (var1.chunkX << 4) + 15, 256, (var1.chunkZ << 4) + 15);
        WorldChunk var2 = this.world.getChunkAt(var1.chunkX, var1.chunkZ);
        if (var1.full && var2 == null) {
            this.world.updateChunk(var1.chunkX, var1.chunkZ, true);
            var2 = this.world.getChunkAt(var1.chunkX, var1.chunkZ);
        }

        if (var2 != null) {
            var2.update(var1.getChunkData(), var1.sectionsWithData, var1.sectionsWithBlockIdsUpper, var1.full);
            this.world.notifyRegionChanged(var1.chunkX << 4, 0, var1.chunkZ << 4, (var1.chunkX << 4) + 15, 256, (var1.chunkZ << 4) + 15);
            if (!var1.full || !(this.world.dimension instanceof OverworldDimension)) {
                var2.resetBorderLightChecks();
            }
        }
    }

    @Override
    public void handleBlockUpdate(BlockUpdatePacket var1) {
        this.world.setBlockWithMetadataFromPacket(var1.x, var1.y, var1.z, var1.getBlock(), var1.metadata);
    }

    @Override
    public void handleDisconnect(DisconnectPacket var1) {
        this.connection.disconnect("disconnect.kicked");
        this.disconnected = true;
        this.minecraft.setWorld(null);
        if (this.callbackScreen != null) {
            this.minecraft.openScreen(new ServerDisconnectedScreen(this.callbackScreen, "disconnect.disconnected", "disconnect.genericReason", var1.reason));
        } else {
            this.minecraft
                .openScreen(
                    new DisconnectedScreen(new MultiplayerScreen(new TitleScreen()), "disconnect.disconnected", "disconnect.genericReason", var1.reason)
                );
        }
    }

    @Override
    public void onDisconnect(String var1, Object[] var2) {
        if (!this.disconnected) {
            this.disconnected = true;
            this.minecraft.setWorld(null);
            if (this.callbackScreen != null) {
                this.minecraft.openScreen(new ServerDisconnectedScreen(this.callbackScreen, "disconnect.lost", var1, var2));
            } else {
                this.minecraft.openScreen(new DisconnectedScreen(new MultiplayerScreen(new TitleScreen()), "disconnect.lost", var1, var2));
            }
        }
    }

    public void sendPacketAndDisconnect(Packet var1) {
        if (!this.disconnected) {
            this.connection.send(var1);
            this.connection.close();
        }
    }

    public void sendPacket(Packet var1) {
        if (!this.disconnected) {
            this.connection.send(var1);
        }
    }

    @Override
    public void handleEntityPickup(EntityPickupPacket var1) {
        Entity var2 = this.getEntity(var1.id);
        LivingEntity var3 = (LivingEntity)this.getEntity(var1.collectorId);
        if (var3 == null) {
            var3 = this.minecraft.player;
        }

        if (var2 != null) {
            if (var2 instanceof ExperienceOrbEntity) {
                this.world.playSound((Entity)var2, "random.orb", 0.2F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            } else {
                this.world.playSound((Entity)var2, "random.pop", 0.2F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            }

            this.minecraft.particleManager.add(new EntityPickupParticle(this.minecraft.world, var2, var3, -0.5F));
            this.world.removeEntity(var1.id);
        }
    }

    @Override
    public void handleChatMessage(ChatMessagePacket var1) {
        Text var2 = null;

        try {
            var2 = this.deserializeChatMessage(var1.message);
            this.minecraft.gui.getChat().addMessage(var2);
        } catch (Throwable var7) {
            CrashReport var4 = CrashReport.of(var7, "Showing chat");
            CrashReportCategory var5 = var4.addCategory("Chat message being added");
            var5.add("Raw Message", new ClientNetworkHandler__02217203(this, var1));
            Text var6 = var2;
            var5.add("Reconstructed Component", new ClientNetworkHandler__33713046(this, var6));
            throw new CrashException(var4);
        }
    }

    private Text deserializeChatMessage(String var1) {
        return Text__Serializer.fromJson(var1);
    }

    @Override
    public void handleEntityAnimation(EntityAnimationPacket var1) {
        Entity var2 = this.getEntity(var1.id);
        if (var2 != null) {
            if (var1.action == 1) {
                LivingEntity var3 = (LivingEntity)var2;
                var3.swingArm();
            } else if (var1.action == 2) {
                var2.animateDamage();
            } else if (var1.action == 3) {
                PlayerEntity var4 = (PlayerEntity)var2;
                var4.wakeUp(false, false, false);
            } else if (var1.action != 4) {
                if (var1.action == 6) {
                    this.minecraft.particleManager.add(new EmitterParticle(this.minecraft.world, var2));
                } else if (var1.action == 7) {
                    EmitterParticle var5 = new EmitterParticle(this.minecraft.world, var2, "magicCrit");
                    this.minecraft.particleManager.add(var5);
                } else if (var1.action == 5 && var2 instanceof RemoteClientPlayerEntity) {
                }
            }
        }
    }

    @Override
    public void handlePlayerSleep(PlayerSleepPacket var1) {
        Entity var2 = this.getEntity(var1.id);
        if (var2 != null) {
            if (var1.action == 0) {
                PlayerEntity var3 = (PlayerEntity)var2;
                var3.trySleep(var1.x, var1.y, var1.z);
            }
        }
    }

    public void disconnect() {
        this.disconnected = true;
        this.connection.interrupt();
        this.connection.disconnect("disconnect.closed");
    }

    @Override
    public void handleAddMob(AddMobPacket var1) {
        double var2 = var1.x / 32.0;
        double var4 = var1.y / 32.0;
        double var6 = var1.z / 32.0;
        float var8 = var1.yaw * 360 / 256.0F;
        float var9 = var1.pitch * 360 / 256.0F;
        LivingEntity var10 = (LivingEntity)Entities.create(var1.type, this.minecraft.world);
        var10.lastKnownX = var1.x;
        var10.lastKnownY = var1.y;
        var10.lastKnownZ = var1.z;
        var10.headYaw = var1.headYaw * 360 / 256.0F;
        Entity[] var11 = var10.getParts();
        if (var11 != null) {
            int var12 = var1.id - var10.networkId;

            for (int var13 = 0; var13 < var11.length; var13++) {
                var11[var13].networkId += var12;
            }
        }

        var10.networkId = var1.id;
        var10.updatePositionAndAngles(var2, var4, var6, var8, var9);
        var10.velocityX = var1.velocityX / 8000.0F;
        var10.velocityY = var1.velocityY / 8000.0F;
        var10.velocityZ = var1.velocityZ / 8000.0F;
        this.world.forceEntity(var1.id, var10);
        List var14 = var1.getDataEntries();
        if (var14 != null) {
            var10.getSyncedData().update(var14);
        }
    }

    @Override
    public void handleWorldTime(WorldTimePacket var1) {
        this.minecraft.world.setTime(var1.time);
        this.minecraft.world.setTimeOfDay(var1.timeOfDay);
    }

    @Override
    public void handleSpawnPoint(SpawnPointPacket var1) {
        this.minecraft.player.setSpawnPoint(new Vec3i(var1.x, var1.y, var1.z), true);
        this.minecraft.world.getData().setSpawnPoint(var1.x, var1.y, var1.z);
    }

    @Override
    public void handleAttachEntity(AttachEntityPacket var1) {
        Entity var2 = this.getEntity(var1.id);
        Entity var3 = this.getEntity(var1.attachedId);
        if (var1.type == 0) {
            boolean var4 = false;
            if (var1.id == this.minecraft.player.networkId) {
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
        } else if (var1.type == 1 && var2 != null && var2 instanceof MobEntity) {
            if (var3 != null) {
                ((MobEntity)var2).attachLeash(var3, false);
            } else {
                ((MobEntity)var2).detachLeash(false, false);
            }
        }
    }

    @Override
    public void handleEntityEvent(EntityEventPacket var1) {
        Entity var2 = this.getEntity(var1.id);
        if (var2 != null) {
            var2.doEvent(var1.event);
        }
    }

    private Entity getEntity(int var1) {
        return var1 == this.minecraft.player.networkId ? this.minecraft.player : this.world.getEntity(var1);
    }

    @Override
    public void handlePlayerHealth(PlayerHealthPacket var1) {
        this.minecraft.player.damageTo(var1.health);
        this.minecraft.player.getHungerManager().setFoodLevel(var1.hunger);
        this.minecraft.player.getHungerManager().setSaturationLevel(var1.saturation);
    }

    @Override
    public void handlePlayerXp(PlayerXpPacket var1) {
        this.minecraft.player.setXp(var1.levelProgress, var1.xp, var1.level);
    }

    @Override
    public void handlePlayerRespawn(PlayerRespawnPacket var1) {
        if (var1.dimension != this.minecraft.player.dimension) {
            this.started = false;
            Scoreboard var2 = this.world.getScoreboard();
            this.world = new ClientWorld(
                this,
                new WorldSettings(0L, var1.gameMode, false, this.minecraft.world.getData().isHardcore(), var1.generatorType),
                var1.dimension,
                var1.difficulty,
                this.minecraft.profiler
            );
            this.world.setScoreboard(var2);
            this.world.isMultiplayer = true;
            this.minecraft.setWorld(this.world);
            this.minecraft.player.dimension = var1.dimension;
            this.minecraft.openScreen(new DownloadingTerrainScreen(this));
        }

        this.minecraft.respawnPlayer(var1.dimension);
        this.minecraft.interactionManager.setGameMode(var1.gameMode);
    }

    @Override
    public void handleExplosion(ExplosionPacket var1) {
        Explosion var2 = new Explosion(this.minecraft.world, null, var1.x, var1.y, var1.z, var1.power);
        var2.damagedBlocks = var1.damagedBlocks;
        var2.damageBlocks(true);
        this.minecraft.player.velocityX = this.minecraft.player.velocityX + var1.getPlayerVelocityX();
        this.minecraft.player.velocityY = this.minecraft.player.velocityY + var1.getPlayerVelocityY();
        this.minecraft.player.velocityZ = this.minecraft.player.velocityZ + var1.getPlayerVelocityZ();
    }

    @Override
    public void handleOpenInventoryMenu(OpenInventoryMenuPacket var1) {
        LocalClientPlayerEntity var2 = this.minecraft.player;
        switch (var1.type) {
            case 0:
                var2.openChestMenu(new SimpleInventory(var1.displayName, var1.hasCustomName, var1.size));
                var2.menu.networkId = var1.menuId;
                break;
            case 1:
                var2.openCraftingTableMenu(MathHelper.floor(var2.x), MathHelper.floor(var2.y), MathHelper.floor(var2.z));
                var2.menu.networkId = var1.menuId;
                break;
            case 2:
                FurnaceBlockEntity var4 = new FurnaceBlockEntity();
                if (var1.hasCustomName) {
                    var4.setCustomName(var1.displayName);
                }

                var2.openFurnaceMenu(var4);
                var2.menu.networkId = var1.menuId;
                break;
            case 3:
                DispenserBlockEntity var7 = new DispenserBlockEntity();
                if (var1.hasCustomName) {
                    var7.setCustomName(var1.displayName);
                }

                var2.openDispenserMenu(var7);
                var2.menu.networkId = var1.menuId;
                break;
            case 4:
                var2.openEnchantingTableMenu(
                    MathHelper.floor(var2.x), MathHelper.floor(var2.y), MathHelper.floor(var2.z), var1.hasCustomName ? var1.displayName : null
                );
                var2.menu.networkId = var1.menuId;
                break;
            case 5:
                BrewingStandBlockEntity var5 = new BrewingStandBlockEntity();
                if (var1.hasCustomName) {
                    var5.setCustomName(var1.displayName);
                }

                var2.openBrewingStandMenu(var5);
                var2.menu.networkId = var1.menuId;
                break;
            case 6:
                var2.openTraderMenu(new ClientTrader(var2), var1.hasCustomName ? var1.displayName : null);
                var2.menu.networkId = var1.menuId;
                break;
            case 7:
                BeaconBlockEntity var8 = new BeaconBlockEntity();
                var2.openBeaconMenu(var8);
                if (var1.hasCustomName) {
                    var8.setCustomName(var1.displayName);
                }

                var2.menu.networkId = var1.menuId;
                break;
            case 8:
                var2.openAnvilMenu(MathHelper.floor(var2.x), MathHelper.floor(var2.y), MathHelper.floor(var2.z));
                var2.menu.networkId = var1.menuId;
                break;
            case 9:
                HopperBlockEntity var3 = new HopperBlockEntity();
                if (var1.hasCustomName) {
                    var3.setCustomName(var1.displayName);
                }

                var2.openHopperMenu(var3);
                var2.menu.networkId = var1.menuId;
                break;
            case 10:
                DropperBlockEntity var6 = new DropperBlockEntity();
                if (var1.hasCustomName) {
                    var6.setCustomName(var1.displayName);
                }

                var2.openDispenserMenu(var6);
                var2.menu.networkId = var1.menuId;
                break;
            case 11:
                Entity var9 = this.getEntity(var1.ownerId);
                if (var9 != null && var9 instanceof HorseBaseEntity) {
                    var2.openHorseMenu((HorseBaseEntity)var9, new AnimalInventory(var1.displayName, var1.hasCustomName, var1.size));
                    var2.menu.networkId = var1.menuId;
                }
        }
    }

    @Override
    public void handleInventoryMenuSlotContent(InventoryMenuSlotContentPacket var1) {
        LocalClientPlayerEntity var2 = this.minecraft.player;
        if (var1.menuId == -1) {
            var2.inventory.setCursorItem(var1.item);
        } else {
            boolean var3 = false;
            if (this.minecraft.screen instanceof CreativeInventoryScreen) {
                CreativeInventoryScreen var4 = (CreativeInventoryScreen)this.minecraft.screen;
                var3 = var4.getSelectedTab() != CreativeModeTab.INVENTORY.getId();
            }

            if (var1.menuId == 0 && var1.slot >= 36 && var1.slot < 45) {
                ItemStack var5 = var2.playerMenu.getSlot(var1.slot).getItem();
                if (var1.item != null && (var5 == null || var5.size < var1.item.size)) {
                    var1.item.popAnimationTime = 5;
                }

                var2.playerMenu.setItem(var1.slot, var1.item);
            } else if (var1.menuId == var2.menu.networkId && (var1.menuId != 0 || !var3)) {
                var2.menu.setItem(var1.slot, var1.item);
            }
        }
    }

    @Override
    public void handleInventoryMenuConfirm(InventoryMenuConfirmPacket var1) {
        InventoryMenu var2 = null;
        LocalClientPlayerEntity var3 = this.minecraft.player;
        if (var1.menuId == 0) {
            var2 = var3.playerMenu;
        } else if (var1.menuId == var3.menu.networkId) {
            var2 = var3.menu;
        }

        if (var2 != null && !var1.accepted) {
            this.sendPacket(new InventoryMenuConfirmPacket(var1.menuId, var1.interactionId, true));
        }
    }

    @Override
    public void handleInventoryMenuContent(InventoryMenuContentPacket var1) {
        LocalClientPlayerEntity var2 = this.minecraft.player;
        if (var1.menuId == 0) {
            var2.playerMenu.setItems(var1.items);
        } else if (var1.menuId == var2.menu.networkId) {
            var2.menu.setItems(var1.items);
        }
    }

    @Override
    public void handleOpenSignEditor(OpenSignEditorPacket var1) {
        BlockEntity var2 = this.world.getBlockEntity(var1.x, var1.y, var1.z);
        if (var2 != null) {
            this.minecraft.player.openSignEditor(var2);
        } else if (var1.action == 0) {
            SignBlockEntity var3 = new SignBlockEntity();
            var3.setWorld(this.world);
            var3.x = var1.x;
            var3.y = var1.y;
            var3.z = var1.z;
            this.minecraft.player.openSignEditor(var3);
        }
    }

    @Override
    public void handleSignBlockEntityUpdate(SignUpdatePacket var1) {
        boolean var2 = false;
        if (this.minecraft.world.isChunkLoaded(var1.x, var1.y, var1.z)) {
            BlockEntity var3 = this.minecraft.world.getBlockEntity(var1.x, var1.y, var1.z);
            if (var3 instanceof SignBlockEntity) {
                SignBlockEntity var4 = (SignBlockEntity)var3;
                if (var4.isEditable()) {
                    for (int var5 = 0; var5 < 4; var5++) {
                        var4.lines[var5] = var1.lines[var5];
                    }

                    var4.markDirty();
                }

                var2 = true;
            }
        }

        if (!var2 && this.minecraft.player != null) {
            this.minecraft.player.sendMessage(new LiteralText("Unable to locate sign at " + var1.x + ", " + var1.y + ", " + var1.z));
        }
    }

    @Override
    public void handleBlockEntityUpdate(BlockEntityUpdatePacket var1) {
        if (this.minecraft.world.isChunkLoaded(var1.x, var1.y, var1.z)) {
            BlockEntity var2 = this.minecraft.world.getBlockEntity(var1.x, var1.y, var1.z);
            if (var2 != null) {
                if (var1.type == 1 && var2 instanceof MobSpawnerBlockEntity) {
                    var2.readNbt(var1.nbt);
                } else if (var1.type == 2 && var2 instanceof CommandBlockBlockEntity) {
                    var2.readNbt(var1.nbt);
                } else if (var1.type == 3 && var2 instanceof BeaconBlockEntity) {
                    var2.readNbt(var1.nbt);
                } else if (var1.type == 4 && var2 instanceof SkullBlockEntity) {
                    var2.readNbt(var1.nbt);
                } else if (var1.type == 5 && var2 instanceof FlowerPotBlockEntity) {
                    var2.readNbt(var1.nbt);
                }
            }
        }
    }

    @Override
    public void handleInventoryMenuData(InventoryMenuDataPacket var1) {
        LocalClientPlayerEntity var2 = this.minecraft.player;
        this.handleUnknownPacket(var1);
        if (var2.menu != null && var2.menu.networkId == var1.menuId) {
            var2.menu.setData(var1.dataId, var1.value);
        }
    }

    @Override
    public void handleEntityEquipment(EntityEquipmentPacket var1) {
        Entity var2 = this.getEntity(var1.id);
        if (var2 != null) {
            var2.setEquipment(var1.slot, var1.getItem());
        }
    }

    @Override
    public void handleCloseInventoryMenu(CloseInventoryMenuPacket var1) {
        this.minecraft.player.doCloseMenu();
    }

    @Override
    public void handleBlockEvent(BlockEventPacket var1) {
        this.minecraft.world.addBlockEvent(var1.x, var1.y, var1.z, var1.getBlock(), var1.type, var1.data);
    }

    @Override
    public void handleBlockMiningProgress(BlockMiningProgressPacket var1) {
        this.minecraft.world.updateBlockMiningProgress(var1.getPlayerId(), var1.getX(), var1.getY(), var1.getZ(), var1.getProgress());
    }

    @Override
    public void handleWorldChunks(WorldChunksPacket var1) {
        for (int var2 = 0; var2 < var1.getChunkCount(); var2++) {
            int var3 = var1.getChunkX(var2);
            int var4 = var1.getChunkZ(var2);
            this.world.updateChunk(var3, var4, true);
            this.world.clearBlockResets(var3 << 4, 0, var4 << 4, (var3 << 4) + 15, 256, (var4 << 4) + 15);
            WorldChunk var5 = this.world.getChunkAt(var3, var4);
            if (var5 == null) {
                this.world.updateChunk(var3, var4, true);
                var5 = this.world.getChunkAt(var3, var4);
            }

            if (var5 != null) {
                var5.update(var1.getData(var2), var1.sections[var2], var1.sectionsWithBlockIdsUpper[var2], true);
                this.world.notifyRegionChanged(var3 << 4, 0, var4 << 4, (var3 << 4) + 15, 256, (var4 << 4) + 15);
                if (!(this.world.dimension instanceof OverworldDimension)) {
                    var5.resetBorderLightChecks();
                }
            }
        }
    }

    @Override
    public boolean canRunOffMainThread() {
        return this.minecraft != null && this.minecraft.world != null && this.minecraft.player != null && this.world != null;
    }

    @Override
    public void handleGameEvent(GameEventPacket var1) {
        LocalClientPlayerEntity var2 = this.minecraft.player;
        int var3 = var1.event;
        float var4 = var1.data;
        if (var3 >= 0 && var3 < GameEventPacket.EVENT_MESSAGES.length && GameEventPacket.EVENT_MESSAGES[var3] != null) {
            var2.addMessage(new TranslatableText(GameEventPacket.EVENT_MESSAGES[var3]));
        }

        if (var3 == 1) {
            this.world.getData().setRaining(true);
            this.world.setRain(0.0F);
        } else if (var3 == 2) {
            this.world.getData().setRaining(false);
            this.world.setRain(1.0F);
        } else if (var3 == 3) {
            this.minecraft.interactionManager.setGameMode(WorldSettings__GameMode.byId(MathHelper.floor(var4)));
        } else if (var3 == 4) {
            this.minecraft.openScreen(new CreditsScreen());
        } else if (var3 == 5) {
            GameOptions var5 = this.minecraft.options;
            if (var4 == 0.0F) {
                this.minecraft.openScreen(new DemoScreen());
            } else if (var4 == 101.0F) {
                this.minecraft
                    .gui
                    .getChat()
                    .addMessage(
                        new TranslatableText(
                            "demo.help.movement",
                            GameOptions.getKeyName(var5.forwardKey.getKeyCode()),
                            GameOptions.getKeyName(var5.leftKey.getKeyCode()),
                            GameOptions.getKeyName(var5.backKey.getKeyCode()),
                            GameOptions.getKeyName(var5.rightKey.getKeyCode())
                        )
                    );
            } else if (var4 == 102.0F) {
                this.minecraft.gui.getChat().addMessage(new TranslatableText("demo.help.jump", GameOptions.getKeyName(var5.jumpKey.getKeyCode())));
            } else if (var4 == 103.0F) {
                this.minecraft.gui.getChat().addMessage(new TranslatableText("demo.help.inventory", GameOptions.getKeyName(var5.inventoryKey.getKeyCode())));
            }
        } else if (var3 == 6) {
            this.world.playSound(var2.x, var2.y + var2.getEyeHeight(), var2.z, "random.successful_hit", 0.18F, 0.45F, false, SoundCategory.MOBS);
        } else if (var3 == 7) {
            this.world.setRain(var4);
        } else if (var3 == 8) {
            this.world.setThunder(var4);
        }
    }

    @Override
    public void handleMapData(MapDataPacket var1) {
        if (var1.type == Item.getId(Items.FILLED_MAP)) {
            SavedMapData var2 = FilledMapItem.getMapData(var1.id, this.minecraft.world);
            var2.update(var1.data);
            this.minecraft.gameRenderer.getMapRenderer().updateTexture(var2);
        } else {
            LOGGER.warn("Unknown itemid: " + var1.id);
        }
    }

    @Override
    public void handleWorldEvent(WorldEventPacket var1) {
        if (var1.isGlobal()) {
            this.minecraft.world.doGlobalEvent(var1.event, var1.x, var1.y, var1.z, var1.data);
        } else {
            this.minecraft.world.doEvent(var1.event, var1.x, var1.y, var1.z, var1.data);
        }
    }

    @Override
    public void handleStats(StatsPacket var1) {
        boolean var2 = false;

        for (Entry var4 : var1.stats.entrySet()) {
            Stat var5 = (Stat)var4.getKey();
            int var6 = (Integer)var4.getValue();
            if (var5.isAchievement() && var6 > 0) {
                if (this.hasAchievements && this.minecraft.player.getStats().get(var5) == 0) {
                    this.minecraft.toast.set((AchievementStat)var5);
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
    public void handleEntityStatusEffect(EntityStatusEffectPacket var1) {
        Entity var2 = this.getEntity(var1.id);
        if (var2 instanceof LivingEntity) {
            StatusEffectInstance var3 = new StatusEffectInstance(var1.effect, var1.duration, var1.amplifier);
            var3.setPermanent(var1.isPermanent());
            ((LivingEntity)var2).addStatusEffect(var3);
        }
    }

    @Override
    public void handleEntityRemoveStatusEffect(EntityRemoveStatusEffectPacket var1) {
        Entity var2 = this.getEntity(var1.id);
        if (var2 instanceof LivingEntity) {
            ((LivingEntity)var2).removeEffect(var1.effect);
        }
    }

    @Override
    public boolean isServer() {
        return false;
    }

    @Override
    public void handlePlayerInfo(PlayerInfoPacket var1) {
        PlayerInfo var2 = (PlayerInfo)this.onlinePlayersByName.get(var1.playerName);
        if (var2 == null && var1.online) {
            var2 = new PlayerInfo(var1.playerName);
            this.onlinePlayersByName.put(var1.playerName, var2);
            this.onlinePlayers.add(var2);
        }

        if (var2 != null && !var1.online) {
            this.onlinePlayersByName.remove(var1.playerName);
            this.onlinePlayers.remove(var2);
        }

        if (var1.online && var2 != null) {
            var2.ping = var1.ping;
        }
    }

    @Override
    public void handleKeepAlive(KeepAlivePacket var1) {
        this.sendPacket(new KeepAlivePacket(var1.timeMillis));
    }

    @Override
    public void handlePlayerAbilities(PlayerAbilitiesPacket var1) {
        LocalClientPlayerEntity var2 = this.minecraft.player;
        var2.abilities.flying = var1.isFlying();
        var2.abilities.creativeMode = var1.isCreativeMode();
        var2.abilities.invulnerable = var1.isInvulnerable();
        var2.abilities.canFly = var1.allowsFlying();
        var2.abilities.setFlySpeed(var1.getFlySpeed());
        var2.abilities.setWalkSpeed(var1.getWalkSpeed());
    }

    @Override
    public void handleCommandSuggestions(CommandSuggestionsPacket var1) {
        String[] var2 = var1.getCommand().split("\u0000");
        if (this.minecraft.screen instanceof ChatScreen) {
            ChatScreen var3 = (ChatScreen)this.minecraft.screen;
            var3.setMessageHistory(var2);
        }
    }

    @Override
    public void handleSoundEvent(SoundEventPacket var1) {
        this.minecraft.world.playSound(var1.getX(), var1.getY(), var1.getZ(), var1.getSound(), var1.getVolume(), var1.getPitch(), false, var1.getCategory());
    }

    @Override
    public void handleCustomPayload(CustomPayloadPacket var1) {
        if ("MC|TrList".equals(var1.channel)) {
            DataInputStream var2 = new DataInputStream(new ByteArrayInputStream(var1.data));

            try {
                int var3 = var2.readInt();
                Screen var4 = this.minecraft.screen;
                if (var4 != null && var4 instanceof VillagerScreen && var3 == this.minecraft.player.menu.networkId) {
                    Trader var5 = ((VillagerScreen)var4).getTrader();
                    TradeOffers var6 = TradeOffers.deserialize(var2);
                    var5.setOffers(var6);
                }
            } catch (IOException var7) {
                LOGGER.error("Couldn't load trade info", var7);
            }
        } else if ("MC|Brand".equals(var1.channel)) {
            this.minecraft.player.setServerBrand(new String(var1.data, Charsets.UTF_8));
        } else if ("MC|RPack".equals(var1.channel)) {
            String var8 = new String(var1.data, Charsets.UTF_8);
            if (this.minecraft.options.serverTextures) {
                if (this.minecraft.getCurrentServerEntry() != null && this.minecraft.getCurrentServerEntry().acceptTextures()) {
                    this.minecraft.getResourcePacks().downloadServerPack(var8);
                } else if (this.minecraft.getCurrentServerEntry() == null || this.minecraft.getCurrentServerEntry().mustAcceptTextures()) {
                    this.minecraft
                        .openScreen(
                            new ConfirmScreen(
                                new ClientNetworkHandler__42536472(this, var8),
                                I18n.translate("multiplayer.texturePrompt.line1"),
                                I18n.translate("multiplayer.texturePrompt.line2"),
                                0
                            )
                        );
                }
            }
        }
    }

    @Override
    public void handleScoreboardObjective(ScoreboardObjectivePacket var1) {
        Scoreboard var2 = this.world.getScoreboard();
        if (var1.action == 0) {
            ScoreboardObjective var3 = var2.createObjective(var1.name, ScoreboardCriterion.DUMMY);
            var3.setDisplayName(var1.displayName);
        } else {
            ScoreboardObjective var4 = var2.getObjective(var1.name);
            if (var1.action == 1) {
                var2.removeObjective(var4);
            } else if (var1.action == 2) {
                var4.setDisplayName(var1.displayName);
            }
        }
    }

    @Override
    public void handleScoreboardScore(ScoreboardScorePacket var1) {
        Scoreboard var2 = this.world.getScoreboard();
        ScoreboardObjective var3 = var2.getObjective(var1.objective);
        if (var1.updateMode == 0) {
            ScoreboardScore var4 = var2.getScore(var1.owner, var3);
            var4.set(var1.score);
        } else if (var1.updateMode == 1) {
            var2.removeScores(var1.owner);
        }
    }

    @Override
    public void handleScoreboardDisplay(ScoreboardDisplayPacket var1) {
        Scoreboard var2 = this.world.getScoreboard();
        if (var1.objective.length() == 0) {
            var2.setDisplayObjective(var1.slot, null);
        } else {
            ScoreboardObjective var3 = var2.getObjective(var1.objective);
            var2.setDisplayObjective(var1.slot, var3);
        }
    }

    @Override
    public void handleTeam(TeamPacket var1) {
        Scoreboard var2 = this.world.getScoreboard();
        Team var3;
        if (var1.action == 0) {
            var3 = var2.addTeam(var1.name);
        } else {
            var3 = var2.getTeam(var1.name);
        }

        if (var1.action == 0 || var1.action == 2) {
            var3.setDisplayName(var1.displayName);
            var3.setPrefix(var1.prefix);
            var3.setSuffix(var1.suffix);
            var3.unpackFriendlyFlags(var1.flags);
        }

        if (var1.action == 0 || var1.action == 3) {
            for (String var5 : var1.members) {
                var2.addMemberToTeam(var5, var1.name);
            }
        }

        if (var1.action == 4) {
            for (String var7 : var1.members) {
                var2.removeMemberFromTeam(var7, var3);
            }
        }

        if (var1.action == 1) {
            var2.removeTeam(var3);
        }
    }

    @Override
    public void handleParticle(ParticlePacket var1) {
        if (var1.getCount() == 0) {
            double var2 = var1.getVelocityScale() * var1.getVelocityX();
            double var4 = var1.getVelocityScale() * var1.getVelocityY();
            double var6 = var1.getVelocityScale() * var1.getVelocityZ();
            this.world.addParticle(var1.getType(), var1.getX(), var1.getY(), var1.getZ(), var2, var4, var6);
        } else {
            for (int var15 = 0; var15 < var1.getCount(); var15++) {
                double var3 = this.random.nextGaussian() * var1.getVelocityX();
                double var5 = this.random.nextGaussian() * var1.getVelocityY();
                double var7 = this.random.nextGaussian() * var1.getVelocityZ();
                double var9 = this.random.nextGaussian() * var1.getVelocityScale();
                double var11 = this.random.nextGaussian() * var1.getVelocityScale();
                double var13 = this.random.nextGaussian() * var1.getVelocityScale();
                this.world.addParticle(var1.getType(), var1.getX() + var3, var1.getY() + var5, var1.getZ() + var7, var9, var11, var13);
            }
        }
    }

    @Override
    public void handleEntityAttributes(EntityAttributesPacket var1) {
        Entity var2 = this.getEntity(var1.getEntityId());
        if (var2 != null) {
            if (!(var2 instanceof LivingEntity)) {
                throw new IllegalStateException("Server tried to update attributes of a non-living entity (actually: " + var2 + ")");
            }

            AbstractEntityAttributeContainer var3 = ((LivingEntity)var2).getAttributes();

            for (EntityAttributesPacket__Entry var5 : var1.getEntries()) {
                EntityAttributeInstance var6 = var3.get(var5.getId());
                if (var6 == null) {
                    var6 = var3.register(new RangedEntityAttribute(var5.getId(), 0.0, Double.MIN_NORMAL, Double.MAX_VALUE));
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
}

