package net.minecraft.client.network.handler;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import io.netty.buffer.Unpooled;
import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.Advancement;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BedBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.CampfireBlockEntity;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.entity.ConduitBlockEntity;
import net.minecraft.block.entity.EndGatewayBlockEntity;
import net.minecraft.block.entity.JigsawBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.entity.StructureBlockEntity;
import net.minecraft.client.ClientAdvancements;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.ClientPlayerInteractionManager;
import net.minecraft.client.DebugQueryHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.RecipeCollection;
import net.minecraft.client.command.ClientSuggestionProvider;
import net.minecraft.client.crafting.ClientRecipeBook;
import net.minecraft.client.entity.living.player.KeyboardInput;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.entity.living.player.RemoteClientPlayerEntity;
import net.minecraft.client.entity.particle.EntityPickupParticle;
import net.minecraft.client.gui.recipebook.RecipeBookGui;
import net.minecraft.client.gui.recipebook.RecipeUpdateListener;
import net.minecraft.client.gui.screen.CommandBlockScreen;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.CreditsScreen;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.DemoScreen;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.inventory.menu.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.inventory.menu.HorseScreen;
import net.minecraft.client.gui.screen.menu.StatsListener;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.toast.RecipeToast;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.ServerList;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.render.MapRenderer;
import net.minecraft.client.render.debug.BlockUpdateRenderer;
import net.minecraft.client.render.debug.WorldGenAttemptRenderer;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.search.SearchRegistry;
import net.minecraft.client.sound.instance.EmptyMinecartSoundInstance;
import net.minecraft.client.sound.instance.GuardianAttackSoundInstance;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.client.sound.instance.SoundInstance;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.world.chunk.ClientChunkCache;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.entity.EnderEyeEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.FireworksEntity;
import net.minecraft.entity.FishingBobberEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.PrimedTntEntity;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.data.SyncedData;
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
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.GuardianEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonPart;
import net.minecraft.entity.living.mob.monster.illager.EvokerFangsEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.DragonFireballEntity;
import net.minecraft.entity.projectile.EggEntity;
import net.minecraft.entity.projectile.EnderPearlEntity;
import net.minecraft.entity.projectile.ExperienceBottleEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.entity.projectile.LlamaSpitEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.entity.projectile.ShulkerBulletEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.entity.projectile.SpectralArrowEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.ChestMinecartEntity;
import net.minecraft.entity.vehicle.CommandBlockMinecartEntity;
import net.minecraft.entity.vehicle.FurnaceMinecartEntity;
import net.minecraft.entity.vehicle.HopperMinecartEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.entity.vehicle.RideableMinecartEntity;
import net.minecraft.entity.vehicle.SpawnerMinecartEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.menu.HorseMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.TraderMenu;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.PacketUtils;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.AcceptTeleportC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.play.InventoryMenuConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.ResourcePackC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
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
import net.minecraft.network.packet.s2c.play.BossEventS2CPacket;
import net.minecraft.network.packet.s2c.play.CameraS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.CloseInventoryMenuS2CPacket;
import net.minecraft.network.packet.s2c.play.CommandSuggestionsS2CPacket;
import net.minecraft.network.packet.s2c.play.CommandsS2CPacket;
import net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket;
import net.minecraft.network.packet.s2c.play.CustomSoundEventS2CPacket;
import net.minecraft.network.packet.s2c.play.DifficultyS2CPacket;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAttributesS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityDataS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEquipmentS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEventS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityHeadAnglesS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPassengersS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPickupS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityRemoveStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTeleportS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.ForgetWorldChunkS2CPacket;
import net.minecraft.network.packet.s2c.play.GameEventS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuConfirmS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuContentS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuDataS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuSlotContentS2CPacket;
import net.minecraft.network.packet.s2c.play.ItemCooldownS2CPacket;
import net.minecraft.network.packet.s2c.play.KeepAliveS2CPacket;
import net.minecraft.network.packet.s2c.play.LoginS2CPacket;
import net.minecraft.network.packet.s2c.play.LookAtS2CPacket;
import net.minecraft.network.packet.s2c.play.MapDataS2CPacket;
import net.minecraft.network.packet.s2c.play.NbtQueryS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenInventoryMenuS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenSignEditorS2CPacket;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaceRecipeS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerCombatS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerHealthS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerInfoS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerXpS2CPacket;
import net.minecraft.network.packet.s2c.play.RecipeS2CPacket;
import net.minecraft.network.packet.s2c.play.RecipesS2CPacket;
import net.minecraft.network.packet.s2c.play.RemoveEntitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.ResourcePackS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardDisplayS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardObjectiveS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardScoreS2CPacket;
import net.minecraft.network.packet.s2c.play.SelectAdvancementsTabS2CPacket;
import net.minecraft.network.packet.s2c.play.SelectSlotS2CPacket;
import net.minecraft.network.packet.s2c.play.SoundEventS2CPacket;
import net.minecraft.network.packet.s2c.play.SpawnPointS2CPacket;
import net.minecraft.network.packet.s2c.play.StatsS2CPacket;
import net.minecraft.network.packet.s2c.play.StopSoundS2CPacket;
import net.minecraft.network.packet.s2c.play.TabListS2CPacket;
import net.minecraft.network.packet.s2c.play.TagsS2CPacket;
import net.minecraft.network.packet.s2c.play.TeamS2CPacket;
import net.minecraft.network.packet.s2c.play.TitlesS2CPacket;
import net.minecraft.network.packet.s2c.play.UpdateAdvancementsS2CPacket;
import net.minecraft.network.packet.s2c.play.VehicleMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldBorderS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldChunkS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeS2CPacket;
import net.minecraft.realms.DisconnectedRealmsScreen;
import net.minecraft.realms.RealmsScreenProxy;
import net.minecraft.resource.Identifier;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.PlayerStats;
import net.minecraft.stat.Stat;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.FluidTags;
import net.minecraft.tag.ItemTags;
import net.minecraft.tag.TagManager;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_03940885;
import net.minecraft.unmapped.C_04050123;
import net.minecraft.unmapped.C_08834914;
import net.minecraft.unmapped.C_20420733;
import net.minecraft.unmapped.C_24077952;
import net.minecraft.unmapped.C_36919255;
import net.minecraft.unmapped.C_41700772;
import net.minecraft.unmapped.C_41742216;
import net.minecraft.unmapped.C_43995598;
import net.minecraft.unmapped.C_46236334;
import net.minecraft.unmapped.C_46916402;
import net.minecraft.unmapped.C_58202347;
import net.minecraft.unmapped.C_64420968;
import net.minecraft.unmapped.C_75775536;
import net.minecraft.unmapped.C_95129113;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.IPosition;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Position;
import net.minecraft.util.math.SectionPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LightType;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.chunk.ChunkNibbleStorage;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.map.SavedMapData;
import net.minecraft.world.village.trade.TradeOffers;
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
    private final Map<UUID, PlayerInfo> onlinePlayers = Maps.newHashMap();
    private final ClientAdvancements advancements;
    private final ClientSuggestionProvider suggestionProvider;
    private TagManager tags = new TagManager();
    private final DebugQueryHandler debugQueryHandler = new DebugQueryHandler(this);
    private int f_12392039 = 3;
    private final Random random = new Random();
    private CommandDispatcher<SuggestionProvider> commands = new CommandDispatcher<>();
    private final CraftingManager craftingManager = new CraftingManager();
    private final UUID f_58553383 = UUID.randomUUID();

    public ClientPlayNetworkHandler(Minecraft minecraft, Screen screen, Connection connection, GameProfile gameProfile) {
        this.minecraft = minecraft;
        this.callbackScreen = screen;
        this.connection = connection;
        this.profile = gameProfile;
        this.advancements = new ClientAdvancements(minecraft);
        this.suggestionProvider = new ClientSuggestionProvider(this, minecraft);
    }

    public ClientSuggestionProvider getSuggestionProvider() {
        return this.suggestionProvider;
    }

    public void closeWorld() {
        this.world = null;
    }

    public CraftingManager getCraftingManager() {
        return this.craftingManager;
    }

    @Override
    public void handleLogin(LoginS2CPacket loginS2CPacket) {
        PacketUtils.ensureOnSameThread(loginS2CPacket, this, this.minecraft);
        this.minecraft.interactionManager = new ClientPlayerInteractionManager(this.minecraft, this);
        this.f_12392039 = loginS2CPacket.m_99824040();
        this.world = new ClientWorld(
            this,
            new WorldSettings(0L, loginS2CPacket.getGameMode(), false, loginS2CPacket.getHardcore(), loginS2CPacket.getGeneratorType()),
            loginS2CPacket.getDimension(),
            this.f_12392039,
            this.minecraft.m_04248554(),
            this.minecraft.worldRenderer
        );
        this.minecraft.setWorld(this.world);
        if (this.minecraft.player == null) {
            this.minecraft.player = this.minecraft
                .interactionManager
                .createPlayer(this.world, new PlayerStats(), new ClientRecipeBook(this.world.getCraftingManager()));
            this.minecraft.player.yaw = -180.0F;
            if (this.minecraft.getServer() != null) {
                this.minecraft.getServer().setLocalPlayerUuid(this.minecraft.player.getUuid());
            }
        }

        this.minecraft.debugRenderer.m_92940973();
        this.minecraft.player.resetPos();
        int i = loginS2CPacket.getEntityId();
        this.world.m_17512834(i, this.minecraft.player);
        this.minecraft.player.input = new KeyboardInput(this.minecraft.options);
        this.minecraft.interactionManager.adjustPlayer(this.minecraft.player);
        this.minecraft.camera = this.minecraft.player;
        this.minecraft.player.dimension = loginS2CPacket.getDimension();
        this.minecraft.openScreen(new DownloadingTerrainScreen());
        this.minecraft.player.setNetworkId(i);
        this.minecraft.player.setReducedDebugInfo(loginS2CPacket.getReducedDebugInfo());
        this.minecraft.interactionManager.setGameMode(loginS2CPacket.getGameMode());
        this.minecraft.options.syncClientSettings();
        this.connection
            .send(
                new CustomPayloadC2SPacket(
                    CustomPayloadC2SPacket.BRAND, new PacketByteBuf(Unpooled.buffer()).writeString(ClientBrandRetriever.getClientModName())
                )
            );
        this.minecraft.m_10931271().m_88036444();
    }

    @Override
    public void handleAddEntity(AddEntityS2CPacket addEntityS2CPacket) {
        PacketUtils.ensureOnSameThread(addEntityS2CPacket, this, this.minecraft);
        double d = addEntityS2CPacket.getX();
        double e = addEntityS2CPacket.getY();
        double f = addEntityS2CPacket.getZ();
        EntityType<?> entityType = addEntityS2CPacket.getType();
        Entity entity;
        if (entityType == EntityType.CHEST_MINECART) {
            entity = new ChestMinecartEntity(this.world, d, e, f);
        } else if (entityType == EntityType.FURNACE_MINECART) {
            entity = new FurnaceMinecartEntity(this.world, d, e, f);
        } else if (entityType == EntityType.TNT_MINECART) {
            entity = new TntMinecartEntity(this.world, d, e, f);
        } else if (entityType == EntityType.SPAWNER_MINECART) {
            entity = new SpawnerMinecartEntity(this.world, d, e, f);
        } else if (entityType == EntityType.HOPPER_MINECART) {
            entity = new HopperMinecartEntity(this.world, d, e, f);
        } else if (entityType == EntityType.COMMAND_BLOCK_MINECART) {
            entity = new CommandBlockMinecartEntity(this.world, d, e, f);
        } else if (entityType == EntityType.MINECART) {
            entity = new RideableMinecartEntity(this.world, d, e, f);
        } else if (entityType == EntityType.FISHING_BOBBER) {
            Entity entity8 = this.world.getEntity(addEntityS2CPacket.getData());
            if (entity8 instanceof PlayerEntity) {
                entity = new FishingBobberEntity(this.world, (PlayerEntity)entity8, d, e, f);
            } else {
                entity = null;
            }
        } else if (entityType == EntityType.ARROW) {
            entity = new ArrowEntity(this.world, d, e, f);
            Entity entity12 = this.world.getEntity(addEntityS2CPacket.getData());
            if (entity12 != null) {
                ((AbstractArrowEntity)entity).setOwner(entity12);
            }
        } else if (entityType == EntityType.SPECTRAL_ARROW) {
            entity = new SpectralArrowEntity(this.world, d, e, f);
            Entity entity14 = this.world.getEntity(addEntityS2CPacket.getData());
            if (entity14 != null) {
                ((AbstractArrowEntity)entity).setOwner(entity14);
            }
        } else if (entityType == EntityType.TRIDENT) {
            entity = new TridentEntity(this.world, d, e, f);
            Entity entity16 = this.world.getEntity(addEntityS2CPacket.getData());
            if (entity16 != null) {
                ((AbstractArrowEntity)entity).setOwner(entity16);
            }
        } else if (entityType == EntityType.SNOWBALL) {
            entity = new SnowballEntity(this.world, d, e, f);
        } else if (entityType == EntityType.LLAMA_SPIT) {
            entity = new LlamaSpitEntity(
                this.world, d, e, f, addEntityS2CPacket.getVelocityX(), addEntityS2CPacket.getVelocityY(), addEntityS2CPacket.getVelocityZ()
            );
        } else if (entityType == EntityType.ITEM_FRAME) {
            entity = new ItemFrameEntity(this.world, new BlockPos(d, e, f), Direction.byId(addEntityS2CPacket.getData()));
        } else if (entityType == EntityType.LEASH_KNOT) {
            entity = new LeadKnotEntity(this.world, new BlockPos(d, e, f));
        } else if (entityType == EntityType.ENDER_PEARL) {
            entity = new EnderPearlEntity(this.world, d, e, f);
        } else if (entityType == EntityType.EYE_OF_ENDER_SIGNAL) {
            entity = new EnderEyeEntity(this.world, d, e, f);
        } else if (entityType == EntityType.FIREWORKS_ROCKET) {
            entity = new FireworksEntity(this.world, d, e, f, ItemStack.EMPTY);
        } else if (entityType == EntityType.FIREBALL) {
            entity = new FireballEntity(
                this.world, d, e, f, addEntityS2CPacket.getVelocityX(), addEntityS2CPacket.getVelocityY(), addEntityS2CPacket.getVelocityZ()
            );
        } else if (entityType == EntityType.DRAGON_FIREBALL) {
            entity = new DragonFireballEntity(
                this.world, d, e, f, addEntityS2CPacket.getVelocityX(), addEntityS2CPacket.getVelocityY(), addEntityS2CPacket.getVelocityZ()
            );
        } else if (entityType == EntityType.SMALL_FIREBALL) {
            entity = new SmallFireballEntity(
                this.world, d, e, f, addEntityS2CPacket.getVelocityX(), addEntityS2CPacket.getVelocityY(), addEntityS2CPacket.getVelocityZ()
            );
        } else if (entityType == EntityType.WITHER_SKULL) {
            entity = new WitherSkullEntity(
                this.world, d, e, f, addEntityS2CPacket.getVelocityX(), addEntityS2CPacket.getVelocityY(), addEntityS2CPacket.getVelocityZ()
            );
        } else if (entityType == EntityType.SHULKER_BULLET) {
            entity = new ShulkerBulletEntity(
                this.world, d, e, f, addEntityS2CPacket.getVelocityX(), addEntityS2CPacket.getVelocityY(), addEntityS2CPacket.getVelocityZ()
            );
        } else if (entityType == EntityType.EGG) {
            entity = new EggEntity(this.world, d, e, f);
        } else if (entityType == EntityType.EVOCATION_FANGS) {
            entity = new EvokerFangsEntity(this.world, d, e, f, 0.0F, 0, null);
        } else if (entityType == EntityType.POTION) {
            entity = new PotionEntity(this.world, d, e, f);
        } else if (entityType == EntityType.XP_BOTTLE) {
            entity = new ExperienceBottleEntity(this.world, d, e, f);
        } else if (entityType == EntityType.BOAT) {
            entity = new BoatEntity(this.world, d, e, f);
        } else if (entityType == EntityType.TNT) {
            entity = new PrimedTntEntity(this.world, d, e, f, null);
        } else if (entityType == EntityType.ARMOR_STAND) {
            entity = new ArmorStandEntity(this.world, d, e, f);
        } else if (entityType == EntityType.ENDER_CRYSTAL) {
            entity = new EnderCrystalEntity(this.world, d, e, f);
        } else if (entityType == EntityType.ITEM) {
            entity = new ItemEntity(this.world, d, e, f);
        } else if (entityType == EntityType.FALLING_BLOCK) {
            entity = new FallingBlockEntity(this.world, d, e, f, Block.deserialize(addEntityS2CPacket.getData()));
        } else if (entityType == EntityType.AREA_EFFECT_CLOUD) {
            entity = new AreaEffectCloudEntity(this.world, d, e, f);
        } else {
            entity = null;
        }

        if (entity != null) {
            int i = addEntityS2CPacket.getId();
            entity.m_33357175(d, e, f);
            entity.pitch = addEntityS2CPacket.getPitch() * 360 / 256.0F;
            entity.yaw = addEntityS2CPacket.getYaw() * 360 / 256.0F;
            entity.setNetworkId(i);
            entity.setUuid(addEntityS2CPacket.getUuid());
            this.world.forceEntity(i, entity);
            if (entity instanceof MinecartEntity) {
                this.minecraft.getSoundManager().play(new EmptyMinecartSoundInstance((MinecartEntity)entity));
            }
        }
    }

    @Override
    public void handleAddExperienceOrb(AddExperienceOrbS2CPacket addExperienceOrbS2CPacket) {
        PacketUtils.ensureOnSameThread(addExperienceOrbS2CPacket, this, this.minecraft);
        double d = addExperienceOrbS2CPacket.getX();
        double e = addExperienceOrbS2CPacket.getY();
        double f = addExperienceOrbS2CPacket.getZ();
        Entity entity = new ExperienceOrbEntity(this.world, d, e, f, addExperienceOrbS2CPacket.getXp());
        entity.m_33357175(d, e, f);
        entity.yaw = 0.0F;
        entity.pitch = 0.0F;
        entity.setNetworkId(addExperienceOrbS2CPacket.getId());
        this.world.forceEntity(addExperienceOrbS2CPacket.getId(), entity);
    }

    @Override
    public void handleAddGlobalEntity(AddGlobalEntityS2CPacket addGlobalEntityS2CPacket) {
        PacketUtils.ensureOnSameThread(addGlobalEntityS2CPacket, this, this.minecraft);
        double d = addGlobalEntityS2CPacket.getX();
        double e = addGlobalEntityS2CPacket.getY();
        double f = addGlobalEntityS2CPacket.getZ();
        if (addGlobalEntityS2CPacket.getType() == 1) {
            LightningBoltEntity lightningBoltEntity = new LightningBoltEntity(this.world, d, e, f, false);
            lightningBoltEntity.m_33357175(d, e, f);
            lightningBoltEntity.yaw = 0.0F;
            lightningBoltEntity.pitch = 0.0F;
            lightningBoltEntity.setNetworkId(addGlobalEntityS2CPacket.getId());
            this.world.m_70690634(lightningBoltEntity);
        }
    }

    @Override
    public void handleAddPainting(AddPaintingS2CPacket addPaintingS2CPacket) {
        PacketUtils.ensureOnSameThread(addPaintingS2CPacket, this, this.minecraft);
        PaintingEntity paintingEntity = new PaintingEntity(
            this.world, addPaintingS2CPacket.getPos(), addPaintingS2CPacket.getFacing(), addPaintingS2CPacket.getMotive()
        );
        paintingEntity.setNetworkId(addPaintingS2CPacket.getId());
        paintingEntity.setUuid(addPaintingS2CPacket.getUuid());
        this.world.forceEntity(addPaintingS2CPacket.getId(), paintingEntity);
    }

    @Override
    public void handleEntityVelocity(EntityVelocityS2CPacket entityVelocityS2CPacket) {
        PacketUtils.ensureOnSameThread(entityVelocityS2CPacket, this, this.minecraft);
        Entity entity = this.world.getEntity(entityVelocityS2CPacket.getId());
        if (entity != null) {
            entity.lerpVelocity(
                entityVelocityS2CPacket.getVelocityX() / 8000.0,
                entityVelocityS2CPacket.getVelocityY() / 8000.0,
                entityVelocityS2CPacket.getVelocityZ() / 8000.0
            );
        }
    }

    @Override
    public void handleEntityData(EntityDataS2CPacket entityDataS2CPacket) {
        PacketUtils.ensureOnSameThread(entityDataS2CPacket, this, this.minecraft);
        Entity entity = this.world.getEntity(entityDataS2CPacket.getId());
        if (entity != null && entityDataS2CPacket.getDataEntries() != null) {
            entity.getSyncedData().update(entityDataS2CPacket.getDataEntries());
        }
    }

    @Override
    public void handleAddPlayer(AddPlayerS2CPacket addPlayerS2CPacket) {
        PacketUtils.ensureOnSameThread(addPlayerS2CPacket, this, this.minecraft);
        double d = addPlayerS2CPacket.getX();
        double e = addPlayerS2CPacket.getY();
        double f = addPlayerS2CPacket.getZ();
        float g = addPlayerS2CPacket.getYaw() * 360 / 256.0F;
        float h = addPlayerS2CPacket.getPitch() * 360 / 256.0F;
        int i = addPlayerS2CPacket.getId();
        RemoteClientPlayerEntity remoteClientPlayerEntity = new RemoteClientPlayerEntity(
            this.minecraft.world, this.getOnlinePlayer(addPlayerS2CPacket.getUuid()).getProfile()
        );
        remoteClientPlayerEntity.setNetworkId(i);
        remoteClientPlayerEntity.lastX = d;
        remoteClientPlayerEntity.prevX = d;
        remoteClientPlayerEntity.lastY = e;
        remoteClientPlayerEntity.prevY = e;
        remoteClientPlayerEntity.lastZ = f;
        remoteClientPlayerEntity.prevZ = f;
        remoteClientPlayerEntity.m_33357175(d, e, f);
        remoteClientPlayerEntity.updatePositionAndAngles(d, e, f, g, h);
        this.world.m_17512834(i, remoteClientPlayerEntity);
        List<SyncedData.Entry<?>> list = addPlayerS2CPacket.getDataEntries();
        if (list != null) {
            remoteClientPlayerEntity.getSyncedData().update(list);
        }
    }

    @Override
    public void handleEntityTeleport(EntityTeleportS2CPacket entityTeleportS2CPacket) {
        PacketUtils.ensureOnSameThread(entityTeleportS2CPacket, this, this.minecraft);
        Entity entity = this.world.getEntity(entityTeleportS2CPacket.getId());
        if (entity != null) {
            double d = entityTeleportS2CPacket.getX();
            double e = entityTeleportS2CPacket.getY();
            double f = entityTeleportS2CPacket.getZ();
            entity.m_33357175(d, e, f);
            if (!entity.isLogicalSideForUpdatingMovement()) {
                float g = entityTeleportS2CPacket.getYaw() * 360 / 256.0F;
                float h = entityTeleportS2CPacket.getPitch() * 360 / 256.0F;
                if (!(Math.abs(entity.x - d) >= 0.03125) && !(Math.abs(entity.y - e) >= 0.015625) && !(Math.abs(entity.z - f) >= 0.03125)) {
                    entity.lerpPositionAndAngles(entity.x, entity.y, entity.z, g, h, 0, true);
                } else {
                    entity.lerpPositionAndAngles(d, e, f, g, h, 3, true);
                }

                entity.onGround = entityTeleportS2CPacket.getOnGround();
            }
        }
    }

    @Override
    public void handleSelectSlot(SelectSlotS2CPacket selectSlotS2CPacket) {
        PacketUtils.ensureOnSameThread(selectSlotS2CPacket, this, this.minecraft);
        if (PlayerInventory.isValidSlot(selectSlotS2CPacket.getSlot())) {
            this.minecraft.player.inventory.selectedSlot = selectSlotS2CPacket.getSlot();
        }
    }

    @Override
    public void handleEntityMove(EntityMoveS2CPacket entityMoveS2CPacket) {
        PacketUtils.ensureOnSameThread(entityMoveS2CPacket, this, this.minecraft);
        Entity entity = entityMoveS2CPacket.getEntity(this.world);
        if (entity != null) {
            entity.lastKnownX = entity.lastKnownX + entityMoveS2CPacket.getDx();
            entity.lastKnownY = entity.lastKnownY + entityMoveS2CPacket.getDy();
            entity.lastKnownZ = entity.lastKnownZ + entityMoveS2CPacket.getDz();
            Vec3d vec3d = EntityMoveS2CPacket.m_71627173(entity.lastKnownX, entity.lastKnownY, entity.lastKnownZ);
            if (!entity.isLogicalSideForUpdatingMovement()) {
                float f = entityMoveS2CPacket.hasAngles() ? entityMoveS2CPacket.getYaw() * 360 / 256.0F : entity.yaw;
                float g = entityMoveS2CPacket.hasAngles() ? entityMoveS2CPacket.getPitch() * 360 / 256.0F : entity.pitch;
                entity.lerpPositionAndAngles(vec3d.x, vec3d.y, vec3d.z, f, g, 3, false);
                entity.onGround = entityMoveS2CPacket.getOnGround();
            }
        }
    }

    @Override
    public void handleEntityHeadAngles(EntityHeadAnglesS2CPacket entityHeadAnglesS2CPacket) {
        PacketUtils.ensureOnSameThread(entityHeadAnglesS2CPacket, this, this.minecraft);
        Entity entity = entityHeadAnglesS2CPacket.getEntity(this.world);
        if (entity != null) {
            float f = entityHeadAnglesS2CPacket.getHeadYaw() * 360 / 256.0F;
            entity.updateTrackedHeadRotation(f, 3);
        }
    }

    @Override
    public void handleRemoveEntities(RemoveEntitiesS2CPacket removeEntitiesS2CPacket) {
        PacketUtils.ensureOnSameThread(removeEntitiesS2CPacket, this, this.minecraft);

        for (int i = 0; i < removeEntitiesS2CPacket.getIds().length; i++) {
            int j = removeEntitiesS2CPacket.getIds()[i];
            this.world.removeEntity(j);
        }
    }

    @Override
    public void handlePlayerMove(PlayerMoveS2CPacket playerMoveS2CPacket) {
        PacketUtils.ensureOnSameThread(playerMoveS2CPacket, this, this.minecraft);
        PlayerEntity playerEntity = this.minecraft.player;
        double d = playerMoveS2CPacket.getX();
        double e = playerMoveS2CPacket.getY();
        double f = playerMoveS2CPacket.getZ();
        float g = playerMoveS2CPacket.getYaw();
        float h = playerMoveS2CPacket.getPitch();
        Vec3d vec3d = playerEntity.m_94091929();
        double i = vec3d.x;
        double j = vec3d.y;
        double k = vec3d.z;
        if (playerMoveS2CPacket.getRelativeArgs().contains(PlayerMoveS2CPacket.Argument.X)) {
            playerEntity.prevX += d;
            d += playerEntity.x;
        } else {
            playerEntity.prevX = d;
            i = 0.0;
        }

        if (playerMoveS2CPacket.getRelativeArgs().contains(PlayerMoveS2CPacket.Argument.Y)) {
            playerEntity.prevY += e;
            e += playerEntity.y;
        } else {
            playerEntity.prevY = e;
            j = 0.0;
        }

        if (playerMoveS2CPacket.getRelativeArgs().contains(PlayerMoveS2CPacket.Argument.Z)) {
            playerEntity.prevZ += f;
            f += playerEntity.z;
        } else {
            playerEntity.prevZ = f;
            k = 0.0;
        }

        playerEntity.m_32166403(i, j, k);
        if (playerMoveS2CPacket.getRelativeArgs().contains(PlayerMoveS2CPacket.Argument.PITCH)) {
            h += playerEntity.pitch;
        }

        if (playerMoveS2CPacket.getRelativeArgs().contains(PlayerMoveS2CPacket.Argument.YAW)) {
            g += playerEntity.yaw;
        }

        playerEntity.updatePositionAndAngles(d, e, f, g, h);
        this.connection.send(new AcceptTeleportC2SPacket(playerMoveS2CPacket.getTeleportId()));
        this.connection
            .send(
                new PlayerMoveC2SPacket.PositionAndAngles(
                    playerEntity.x, playerEntity.getShape().minY, playerEntity.z, playerEntity.yaw, playerEntity.pitch, false
                )
            );
        if (!this.started) {
            this.minecraft.player.lastX = this.minecraft.player.x;
            this.minecraft.player.lastY = this.minecraft.player.y;
            this.minecraft.player.lastZ = this.minecraft.player.z;
            this.started = true;
            this.minecraft.openScreen(null);
        }
    }

    @Override
    public void handleBlocksUpdate(BlocksUpdateS2CPacket blocksUpdateS2CPacket) {
        PacketUtils.ensureOnSameThread(blocksUpdateS2CPacket, this, this.minecraft);

        for (BlocksUpdateS2CPacket.BlockUpdate blockUpdate : blocksUpdateS2CPacket.getUpdates()) {
            this.world.setBlockStateFromPacket(blockUpdate.getBlockPos(), blockUpdate.getBlockState());
        }
    }

    @Override
    public void handleWorldChunk(WorldChunkS2CPacket worldChunkS2CPacket) {
        PacketUtils.ensureOnSameThread(worldChunkS2CPacket, this, this.minecraft);
        int i = worldChunkS2CPacket.getChunkZ();
        int j = worldChunkS2CPacket.getChunkX();
        WorldChunk worldChunk = this.world
            .getChunkSource()
            .m_70604962(
                this.world,
                i,
                j,
                worldChunkS2CPacket.getReadBuffer(),
                worldChunkS2CPacket.m_21247459(),
                worldChunkS2CPacket.getSections(),
                worldChunkS2CPacket.isFull()
            );
        if (worldChunk != null && worldChunkS2CPacket.isFull()) {
            this.world.m_11330387(worldChunk);
        }

        for (int k = 0; k < 16; k++) {
            this.world.m_34980464(i, k, j);
        }

        for (NbtCompound nbtCompound : worldChunkS2CPacket.getBlockEntities()) {
            BlockPos blockPos = new BlockPos(nbtCompound.getInt("x"), nbtCompound.getInt("y"), nbtCompound.getInt("z"));
            BlockEntity blockEntity = this.world.getBlockEntity(blockPos);
            if (blockEntity != null) {
                blockEntity.readNbt(nbtCompound);
            }
        }
    }

    @Override
    public void handleForgetWorldChunk(ForgetWorldChunkS2CPacket forgetWorldChunkS2CPacket) {
        PacketUtils.ensureOnSameThread(forgetWorldChunkS2CPacket, this, this.minecraft);
        int i = forgetWorldChunkS2CPacket.getChunkX();
        int j = forgetWorldChunkS2CPacket.getChunkZ();
        ClientChunkCache clientChunkCache = this.world.getChunkSource();
        clientChunkCache.unloadChunk(i, j);
        C_04050123 c_04050123 = clientChunkCache.m_42492483();

        for (int k = 0; k < 16; k++) {
            this.world.m_34980464(i, k, j);
            c_04050123.m_45169760(SectionPos.of(i, k, j), true);
        }

        c_04050123.m_60985086(new ChunkPos(i, j), false);
    }

    @Override
    public void handleBlockUpdate(BlockUpdateS2CPacket blockUpdateS2CPacket) {
        PacketUtils.ensureOnSameThread(blockUpdateS2CPacket, this, this.minecraft);
        this.world.setBlockStateFromPacket(blockUpdateS2CPacket.getPos(), blockUpdateS2CPacket.getBlockState());
    }

    @Override
    public void handleDisconnect(DisconnectS2CPacket disconnectS2CPacket) {
        this.connection.disconnect(disconnectS2CPacket.getReason());
    }

    @Override
    public void onDisconnect(Text text) {
        this.minecraft.m_36970406();
        if (this.callbackScreen != null) {
            if (this.callbackScreen instanceof RealmsScreenProxy) {
                this.minecraft
                    .openScreen(new DisconnectedRealmsScreen(((RealmsScreenProxy)this.callbackScreen).m_23473308(), "disconnect.lost", text).getWrapped());
            } else {
                this.minecraft.openScreen(new DisconnectedScreen(this.callbackScreen, "disconnect.lost", text));
            }
        } else {
            this.minecraft.openScreen(new DisconnectedScreen(new MultiplayerScreen(new TitleScreen()), "disconnect.lost", text));
        }
    }

    public void sendPacket(Packet<?> packet) {
        this.connection.send(packet);
    }

    @Override
    public void handleEntityPickup(EntityPickupS2CPacket entityPickupS2CPacket) {
        PacketUtils.ensureOnSameThread(entityPickupS2CPacket, this, this.minecraft);
        Entity entity = this.world.getEntity(entityPickupS2CPacket.getId());
        LivingEntity livingEntity = (LivingEntity)this.world.getEntity(entityPickupS2CPacket.getCollectorId());
        if (livingEntity == null) {
            livingEntity = this.minecraft.player;
        }

        if (entity != null) {
            if (entity instanceof ExperienceOrbEntity) {
                this.world
                    .playSound(
                        entity.x,
                        entity.y,
                        entity.z,
                        SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
                        SoundCategory.PLAYERS,
                        0.1F,
                        (this.random.nextFloat() - this.random.nextFloat()) * 0.35F + 0.9F,
                        false
                    );
            } else {
                this.world
                    .playSound(
                        entity.x,
                        entity.y,
                        entity.z,
                        SoundEvents.ENTITY_ITEM_PICKUP,
                        SoundCategory.PLAYERS,
                        0.2F,
                        (this.random.nextFloat() - this.random.nextFloat()) * 1.4F + 2.0F,
                        false
                    );
            }

            if (entity instanceof ItemEntity) {
                ((ItemEntity)entity).getItem().setSize(entityPickupS2CPacket.getCount());
            }

            this.minecraft.particleManager.add(new EntityPickupParticle(this.world, entity, livingEntity, 0.5F));
            this.world.removeEntity(entityPickupS2CPacket.getId());
        }
    }

    @Override
    public void handleChatMessage(ChatMessageS2CPacket chatMessageS2CPacket) {
        PacketUtils.ensureOnSameThread(chatMessageS2CPacket, this, this.minecraft);
        this.minecraft.gui.handleChat(chatMessageS2CPacket.getType(), chatMessageS2CPacket.getMessage());
    }

    @Override
    public void handleEntityAnimation(EntityAnimationS2CPacket entityAnimationS2CPacket) {
        PacketUtils.ensureOnSameThread(entityAnimationS2CPacket, this, this.minecraft);
        Entity entity = this.world.getEntity(entityAnimationS2CPacket.getId());
        if (entity != null) {
            if (entityAnimationS2CPacket.getAction() == 0) {
                LivingEntity livingEntity = (LivingEntity)entity;
                livingEntity.swingArm(InteractionHand.MAIN_HAND);
            } else if (entityAnimationS2CPacket.getAction() == 3) {
                LivingEntity livingEntity2 = (LivingEntity)entity;
                livingEntity2.swingArm(InteractionHand.OFF_HAND);
            } else if (entityAnimationS2CPacket.getAction() == 1) {
                entity.animateDamage();
            } else if (entityAnimationS2CPacket.getAction() == 2) {
                PlayerEntity playerEntity = (PlayerEntity)entity;
                playerEntity.wakeUp(false, false, false);
            } else if (entityAnimationS2CPacket.getAction() == 4) {
                this.minecraft.particleManager.addEmitter(entity, ParticleTypes.CRIT);
            } else if (entityAnimationS2CPacket.getAction() == 5) {
                this.minecraft.particleManager.addEmitter(entity, ParticleTypes.ENCHANTED_HIT);
            }
        }
    }

    @Override
    public void handleAddMob(AddMobS2CPacket addMobS2CPacket) {
        PacketUtils.ensureOnSameThread(addMobS2CPacket, this, this.minecraft);
        double d = addMobS2CPacket.getX();
        double e = addMobS2CPacket.getY();
        double f = addMobS2CPacket.getZ();
        float g = addMobS2CPacket.getYaw() * 360 / 256.0F;
        float h = addMobS2CPacket.getPitch() * 360 / 256.0F;
        LivingEntity livingEntity = (LivingEntity)EntityType.create(addMobS2CPacket.getType(), this.minecraft.world);
        if (livingEntity != null) {
            livingEntity.m_33357175(d, e, f);
            livingEntity.bodyYaw = addMobS2CPacket.getHeadYaw() * 360 / 256.0F;
            livingEntity.headYaw = addMobS2CPacket.getHeadYaw() * 360 / 256.0F;
            if (livingEntity instanceof EnderDragonEntity) {
                EnderDragonPart[] enderDragonParts = ((EnderDragonEntity)livingEntity).m_65445817();

                for (int i = 0; i < enderDragonParts.length; i++) {
                    enderDragonParts[i].setNetworkId(i + addMobS2CPacket.getId());
                }
            }

            livingEntity.setNetworkId(addMobS2CPacket.getId());
            livingEntity.setUuid(addMobS2CPacket.getUuid());
            livingEntity.updatePositionAndAngles(d, e, f, g, h);
            livingEntity.m_32166403(
                addMobS2CPacket.getVelocityX() / 8000.0F, addMobS2CPacket.getVelocityY() / 8000.0F, addMobS2CPacket.getVelocityZ() / 8000.0F
            );
            this.world.forceEntity(addMobS2CPacket.getId(), livingEntity);
            List<SyncedData.Entry<?>> list = addMobS2CPacket.getDataEntries();
            if (list != null) {
                livingEntity.getSyncedData().update(list);
            }
        } else {
            LOGGER.warn("Skipping Entity with id {}", addMobS2CPacket.getType());
        }
    }

    @Override
    public void handleWorldTime(WorldTimeS2CPacket worldTimeS2CPacket) {
        PacketUtils.ensureOnSameThread(worldTimeS2CPacket, this, this.minecraft);
        this.minecraft.world.setTime(worldTimeS2CPacket.getTime());
        this.minecraft.world.setTimeOfDay(worldTimeS2CPacket.getTimeOfDay());
    }

    @Override
    public void handleSpawnPoint(SpawnPointS2CPacket spawnPointS2CPacket) {
        PacketUtils.ensureOnSameThread(spawnPointS2CPacket, this, this.minecraft);
        this.minecraft.player.setSpawnPoint(spawnPointS2CPacket.getPos(), true);
        this.minecraft.world.getData().setSpawnPoint(spawnPointS2CPacket.getPos());
    }

    @Override
    public void handleEntityPassengers(EntityPassengersS2CPacket entityPassengersS2CPacket) {
        PacketUtils.ensureOnSameThread(entityPassengersS2CPacket, this, this.minecraft);
        Entity entity = this.world.getEntity(entityPassengersS2CPacket.getId());
        if (entity == null) {
            LOGGER.warn("Received passengers for unknown entity");
        } else {
            boolean bl = entity.isPassenger(this.minecraft.player);
            entity.yeetPassengers();

            for (int i : entityPassengersS2CPacket.getPassengerIds()) {
                Entity entity2 = this.world.getEntity(i);
                if (entity2 != null) {
                    entity2.startRiding(entity, true);
                    if (entity2 == this.minecraft.player && !bl) {
                        this.minecraft.gui.setOverlayMessage(I18n.translate("mount.onboard", this.minecraft.options.sneakKey.getDisplayName()), false);
                    }
                }
            }
        }
    }

    @Override
    public void handleAttachEntity(AttachEntityS2CPacket attachEntityS2CPacket) {
        PacketUtils.ensureOnSameThread(attachEntityS2CPacket, this, this.minecraft);
        Entity entity = this.world.getEntity(attachEntityS2CPacket.getId());
        if (entity instanceof MobEntity) {
            ((MobEntity)entity).m_22963756(attachEntityS2CPacket.getLeashHolderId());
        }
    }

    private static ItemStack m_95194347(PlayerEntity playerEntity) {
        for (InteractionHand interactionHand : InteractionHand.values()) {
            ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
            if (itemStack.getItem() == Items.TOTEM_OF_UNDYING) {
                return itemStack;
            }
        }

        return new ItemStack(Items.TOTEM_OF_UNDYING);
    }

    @Override
    public void handleEntityEvent(EntityEventS2CPacket entityEventS2CPacket) {
        PacketUtils.ensureOnSameThread(entityEventS2CPacket, this, this.minecraft);
        Entity entity = entityEventS2CPacket.getEntity(this.world);
        if (entity != null) {
            if (entityEventS2CPacket.getEvent() == 21) {
                this.minecraft.getSoundManager().play(new GuardianAttackSoundInstance((GuardianEntity)entity));
            } else if (entityEventS2CPacket.getEvent() == 35) {
                int i = 40;
                this.minecraft.particleManager.addEmitter(entity, ParticleTypes.TOTEM_OF_UNDYING, 30);
                this.world.playSound(entity.x, entity.y, entity.z, SoundEvents.ITEM_TOTEM_USE, entity.getSoundCategory(), 1.0F, 1.0F, false);
                if (entity == this.minecraft.player) {
                    this.minecraft.gameRenderer.m_33193085(m_95194347(this.minecraft.player));
                }
            } else {
                entity.doEvent(entityEventS2CPacket.getEvent());
            }
        }
    }

    @Override
    public void handlePlayerHealth(PlayerHealthS2CPacket playerHealthS2CPacket) {
        PacketUtils.ensureOnSameThread(playerHealthS2CPacket, this, this.minecraft);
        this.minecraft.player.damageTo(playerHealthS2CPacket.getHealth());
        this.minecraft.player.getHungerManager().setFoodLevel(playerHealthS2CPacket.getHunger());
        this.minecraft.player.getHungerManager().setSaturationLevel(playerHealthS2CPacket.getSaturation());
    }

    @Override
    public void handlePlayerXp(PlayerXpS2CPacket playerXpS2CPacket) {
        PacketUtils.ensureOnSameThread(playerXpS2CPacket, this, this.minecraft);
        this.minecraft.player.setXp(playerXpS2CPacket.getLevelProgress(), playerXpS2CPacket.getXp(), playerXpS2CPacket.getLevel());
    }

    @Override
    public void handlePlayerRespawn(PlayerRespawnS2CPacket playerRespawnS2CPacket) {
        PacketUtils.ensureOnSameThread(playerRespawnS2CPacket, this, this.minecraft);
        DimensionType dimensionType = playerRespawnS2CPacket.getDimension();
        LocalClientPlayerEntity localClientPlayerEntity = this.minecraft.player;
        int i = localClientPlayerEntity.getNetworkId();
        if (dimensionType != localClientPlayerEntity.dimension) {
            this.started = false;
            Scoreboard scoreboard = this.world.getScoreboard();
            this.world = new ClientWorld(
                this,
                new WorldSettings(
                    0L, playerRespawnS2CPacket.getGameMode(), false, this.minecraft.world.getData().isHardcore(), playerRespawnS2CPacket.getGeneratorType()
                ),
                playerRespawnS2CPacket.getDimension(),
                this.f_12392039,
                this.minecraft.m_04248554(),
                this.minecraft.worldRenderer
            );
            this.world.setScoreboard(scoreboard);
            this.minecraft.setWorld(this.world);
            this.minecraft.openScreen(new DownloadingTerrainScreen());
        }

        this.world.resetSpawnPoint();
        this.world.unloadEntities();
        String string = localClientPlayerEntity.getServerBrand();
        this.minecraft.camera = null;
        LocalClientPlayerEntity localClientPlayerEntity2 = this.minecraft
            .interactionManager
            .createPlayer(this.world, localClientPlayerEntity.getStats(), localClientPlayerEntity.getRecipeBook());
        localClientPlayerEntity2.setNetworkId(i);
        localClientPlayerEntity2.dimension = dimensionType;
        this.minecraft.player = localClientPlayerEntity2;
        this.minecraft.camera = localClientPlayerEntity2;
        localClientPlayerEntity2.getSyncedData().update(localClientPlayerEntity.getSyncedData().getAll());
        localClientPlayerEntity2.resetPos();
        localClientPlayerEntity2.setServerBrand(string);
        this.world.m_17512834(i, localClientPlayerEntity2);
        localClientPlayerEntity2.yaw = -180.0F;
        localClientPlayerEntity2.input = new KeyboardInput(this.minecraft.options);
        this.minecraft.interactionManager.adjustPlayer(localClientPlayerEntity2);
        localClientPlayerEntity2.setReducedDebugInfo(localClientPlayerEntity.hasReducedDebugInfo());
        if (this.minecraft.screen instanceof DeathScreen) {
            this.minecraft.openScreen(null);
        }

        this.minecraft.interactionManager.setGameMode(playerRespawnS2CPacket.getGameMode());
    }

    @Override
    public void handleExplosion(ExplosionS2CPacket explosionS2CPacket) {
        PacketUtils.ensureOnSameThread(explosionS2CPacket, this, this.minecraft);
        Explosion explosion = new Explosion(
            this.minecraft.world,
            null,
            explosionS2CPacket.getX(),
            explosionS2CPacket.getY(),
            explosionS2CPacket.getZ(),
            explosionS2CPacket.getPower(),
            explosionS2CPacket.getDamagedBlocks()
        );
        explosion.damageBlocks(true);
        this.minecraft
            .player
            .m_28162558(
                this.minecraft
                    .player
                    .m_94091929()
                    .add(explosionS2CPacket.getPlayerVelocityX(), explosionS2CPacket.getPlayerVelocityY(), explosionS2CPacket.getPlayerVelocityZ())
            );
    }

    @Override
    public void handleOpenInventoryMenu(OpenInventoryMenuS2CPacket openInventoryMenuS2CPacket) {
        PacketUtils.ensureOnSameThread(openInventoryMenuS2CPacket, this, this.minecraft);
        Entity entity = this.world.getEntity(openInventoryMenuS2CPacket.getOwnerId());
        if (entity instanceof HorseBaseEntity) {
            LocalClientPlayerEntity localClientPlayerEntity = this.minecraft.player;
            HorseBaseEntity horseBaseEntity = (HorseBaseEntity)entity;
            SimpleInventory simpleInventory = new SimpleInventory(openInventoryMenuS2CPacket.getSize());
            HorseMenu horseMenu = new HorseMenu(openInventoryMenuS2CPacket.getMenuId(), localClientPlayerEntity.inventory, simpleInventory, horseBaseEntity);
            localClientPlayerEntity.menu = horseMenu;
            this.minecraft.openScreen(new HorseScreen(horseMenu, localClientPlayerEntity.inventory, horseBaseEntity));
        }
    }

    @Override
    public void m_43248827(C_64420968 c_64420968) {
        PacketUtils.ensureOnSameThread(c_64420968, this, this.minecraft);
        C_46236334.m_93366123(c_64420968.m_60095693(), this.minecraft, c_64420968.m_32930001(), c_64420968.m_20885720());
    }

    @Override
    public void handleInventoryMenuSlotContent(InventoryMenuSlotContentS2CPacket inventoryMenuSlotContentS2CPacket) {
        PacketUtils.ensureOnSameThread(inventoryMenuSlotContentS2CPacket, this, this.minecraft);
        PlayerEntity playerEntity = this.minecraft.player;
        ItemStack itemStack = inventoryMenuSlotContentS2CPacket.getItem();
        int i = inventoryMenuSlotContentS2CPacket.getSlotId();
        this.minecraft.getTutorial().onPickUpItem(itemStack);
        if (inventoryMenuSlotContentS2CPacket.getMenuId() == -1) {
            if (!(this.minecraft.screen instanceof CreativeInventoryScreen)) {
                playerEntity.inventory.setCursorItem(itemStack);
            }
        } else if (inventoryMenuSlotContentS2CPacket.getMenuId() == -2) {
            playerEntity.inventory.setItem(i, itemStack);
        } else {
            boolean bl = false;
            if (this.minecraft.screen instanceof CreativeInventoryScreen) {
                CreativeInventoryScreen creativeInventoryScreen = (CreativeInventoryScreen)this.minecraft.screen;
                bl = creativeInventoryScreen.getSelectedTab() != CreativeModeTab.INVENTORY.getId();
            }

            if (inventoryMenuSlotContentS2CPacket.getMenuId() == 0 && inventoryMenuSlotContentS2CPacket.getSlotId() >= 36 && i < 45) {
                if (!itemStack.isEmpty()) {
                    ItemStack itemStack2 = playerEntity.playerMenu.getSlot(i).getItem();
                    if (itemStack2.isEmpty() || itemStack2.getSize() < itemStack.getSize()) {
                        itemStack.setPopAnimationTime(5);
                    }
                }

                playerEntity.playerMenu.setItem(i, itemStack);
            } else if (inventoryMenuSlotContentS2CPacket.getMenuId() == playerEntity.menu.networkId
                && (inventoryMenuSlotContentS2CPacket.getMenuId() != 0 || !bl)) {
                playerEntity.menu.setItem(i, itemStack);
            }
        }
    }

    @Override
    public void handleInventoryMenuConfirm(InventoryMenuConfirmS2CPacket inventoryMenuConfirmS2CPacket) {
        PacketUtils.ensureOnSameThread(inventoryMenuConfirmS2CPacket, this, this.minecraft);
        InventoryMenu inventoryMenu = null;
        PlayerEntity playerEntity = this.minecraft.player;
        if (inventoryMenuConfirmS2CPacket.getMenuId() == 0) {
            inventoryMenu = playerEntity.playerMenu;
        } else if (inventoryMenuConfirmS2CPacket.getMenuId() == playerEntity.menu.networkId) {
            inventoryMenu = playerEntity.menu;
        }

        if (inventoryMenu != null && !inventoryMenuConfirmS2CPacket.getAccepted()) {
            this.sendPacket(new InventoryMenuConfirmC2SPacket(inventoryMenuConfirmS2CPacket.getMenuId(), inventoryMenuConfirmS2CPacket.getActionId(), true));
        }
    }

    @Override
    public void handleInventoryMenuContent(InventoryMenuContentS2CPacket inventoryMenuContentS2CPacket) {
        PacketUtils.ensureOnSameThread(inventoryMenuContentS2CPacket, this, this.minecraft);
        PlayerEntity playerEntity = this.minecraft.player;
        if (inventoryMenuContentS2CPacket.getMenuId() == 0) {
            playerEntity.playerMenu.setItems(inventoryMenuContentS2CPacket.getItems());
        } else if (inventoryMenuContentS2CPacket.getMenuId() == playerEntity.menu.networkId) {
            playerEntity.menu.setItems(inventoryMenuContentS2CPacket.getItems());
        }
    }

    @Override
    public void handleOpenSignEditor(OpenSignEditorS2CPacket openSignEditorS2CPacket) {
        PacketUtils.ensureOnSameThread(openSignEditorS2CPacket, this, this.minecraft);
        BlockEntity blockEntity = this.world.getBlockEntity(openSignEditorS2CPacket.getPos());
        if (!(blockEntity instanceof SignBlockEntity)) {
            blockEntity = new SignBlockEntity();
            blockEntity.setWorld(this.world);
            blockEntity.setPos(openSignEditorS2CPacket.getPos());
        }

        this.minecraft.player.openSignEditor((SignBlockEntity)blockEntity);
    }

    @Override
    public void handleBlockEntityUpdate(BlockEntityUpdateS2CPacket blockEntityUpdateS2CPacket) {
        PacketUtils.ensureOnSameThread(blockEntityUpdateS2CPacket, this, this.minecraft);
        if (this.minecraft.world.isChunkLoaded(blockEntityUpdateS2CPacket.getPos())) {
            BlockEntity blockEntity = this.minecraft.world.getBlockEntity(blockEntityUpdateS2CPacket.getPos());
            int i = blockEntityUpdateS2CPacket.getType();
            boolean bl = i == 2 && blockEntity instanceof CommandBlockBlockEntity;
            if (i == 1 && blockEntity instanceof MobSpawnerBlockEntity
                || bl
                || i == 3 && blockEntity instanceof BeaconBlockEntity
                || i == 4 && blockEntity instanceof SkullBlockEntity
                || i == 6 && blockEntity instanceof BannerBlockEntity
                || i == 7 && blockEntity instanceof StructureBlockEntity
                || i == 8 && blockEntity instanceof EndGatewayBlockEntity
                || i == 9 && blockEntity instanceof SignBlockEntity
                || i == 11 && blockEntity instanceof BedBlockEntity
                || i == 5 && blockEntity instanceof ConduitBlockEntity
                || i == 12 && blockEntity instanceof JigsawBlockEntity
                || i == 13 && blockEntity instanceof CampfireBlockEntity) {
                blockEntity.readNbt(blockEntityUpdateS2CPacket.getNbt());
            }

            if (bl && this.minecraft.screen instanceof CommandBlockScreen) {
                ((CommandBlockScreen)this.minecraft.screen).update();
            }
        }
    }

    @Override
    public void handleInventoryMenuData(InventoryMenuDataS2CPacket inventoryMenuDataS2CPacket) {
        PacketUtils.ensureOnSameThread(inventoryMenuDataS2CPacket, this, this.minecraft);
        PlayerEntity playerEntity = this.minecraft.player;
        if (playerEntity.menu != null && playerEntity.menu.networkId == inventoryMenuDataS2CPacket.getMenuId()) {
            playerEntity.menu.setData(inventoryMenuDataS2CPacket.getDataId(), inventoryMenuDataS2CPacket.getValue());
        }
    }

    @Override
    public void handleEntityEquipment(EntityEquipmentS2CPacket entityEquipmentS2CPacket) {
        PacketUtils.ensureOnSameThread(entityEquipmentS2CPacket, this, this.minecraft);
        Entity entity = this.world.getEntity(entityEquipmentS2CPacket.getId());
        if (entity != null) {
            entity.setEquipment(entityEquipmentS2CPacket.getEquipmentSlot(), entityEquipmentS2CPacket.getItem());
        }
    }

    @Override
    public void handleCloseInventoryMenu(CloseInventoryMenuS2CPacket closeInventoryMenuS2CPacket) {
        PacketUtils.ensureOnSameThread(closeInventoryMenuS2CPacket, this, this.minecraft);
        this.minecraft.player.doCloseMenu();
    }

    @Override
    public void handleBlockEvent(BlockEventS2CPacket blockEventS2CPacket) {
        PacketUtils.ensureOnSameThread(blockEventS2CPacket, this, this.minecraft);
        this.minecraft
            .world
            .addBlockEvent(blockEventS2CPacket.getPos(), blockEventS2CPacket.getBlock(), blockEventS2CPacket.getType(), blockEventS2CPacket.getData());
    }

    @Override
    public void handleBlockMiningProgress(BlockMiningProgressS2CPacket blockMiningProgressS2CPacket) {
        PacketUtils.ensureOnSameThread(blockMiningProgressS2CPacket, this, this.minecraft);
        this.minecraft
            .world
            .updateBlockMiningProgress(
                blockMiningProgressS2CPacket.getPlayerId(), blockMiningProgressS2CPacket.getPos(), blockMiningProgressS2CPacket.getProgress()
            );
    }

    @Override
    public void handleGameEvent(GameEventS2CPacket gameEventS2CPacket) {
        PacketUtils.ensureOnSameThread(gameEventS2CPacket, this, this.minecraft);
        PlayerEntity playerEntity = this.minecraft.player;
        int i = gameEventS2CPacket.getEvent();
        float f = gameEventS2CPacket.getData();
        int j = MathHelper.floor(f + 0.5F);
        if (i >= 0 && i < GameEventS2CPacket.EVENT_MESSAGES.length && GameEventS2CPacket.EVENT_MESSAGES[i] != null) {
            playerEntity.addMessage(new TranslatableText(GameEventS2CPacket.EVENT_MESSAGES[i]), false);
        }

        if (i == 1) {
            this.world.getData().setRaining(true);
            this.world.setRain(0.0F);
        } else if (i == 2) {
            this.world.getData().setRaining(false);
            this.world.setRain(1.0F);
        } else if (i == 3) {
            this.minecraft.interactionManager.setGameMode(GameMode.byId(j));
        } else if (i == 4) {
            if (j == 0) {
                this.minecraft.player.networkHandler.sendPacket(new ClientStatusC2SPacket(ClientStatusC2SPacket.Status.PERFORM_RESPAWN));
                this.minecraft.openScreen(new DownloadingTerrainScreen());
            } else if (j == 1) {
                this.minecraft
                    .openScreen(
                        new CreditsScreen(
                            true,
                            () -> this.minecraft.player.networkHandler.sendPacket(new ClientStatusC2SPacket(ClientStatusC2SPacket.Status.PERFORM_RESPAWN))
                        )
                    );
            }
        } else if (i == 5) {
            GameOptions gameOptions = this.minecraft.options;
            if (f == 0.0F) {
                this.minecraft.openScreen(new DemoScreen());
            } else if (f == 101.0F) {
                this.minecraft
                    .gui
                    .getChat()
                    .addMessage(
                        new TranslatableText(
                            "demo.help.movement",
                            gameOptions.forwardKey.getDisplayName(),
                            gameOptions.leftKey.getDisplayName(),
                            gameOptions.backKey.getDisplayName(),
                            gameOptions.rightKey.getDisplayName()
                        )
                    );
            } else if (f == 102.0F) {
                this.minecraft.gui.getChat().addMessage(new TranslatableText("demo.help.jump", gameOptions.jumpKey.getDisplayName()));
            } else if (f == 103.0F) {
                this.minecraft.gui.getChat().addMessage(new TranslatableText("demo.help.inventory", gameOptions.inventoryKey.getDisplayName()));
            } else if (f == 104.0F) {
                this.minecraft.gui.getChat().addMessage(new TranslatableText("demo.day.6", gameOptions.screenshotKey.getDisplayName()));
            }
        } else if (i == 6) {
            this.world
                .playSound(
                    playerEntity,
                    playerEntity.x,
                    playerEntity.y + playerEntity.getEyeHeight(),
                    playerEntity.z,
                    SoundEvents.ENTITY_ARROW_HIT_PLAYER,
                    SoundCategory.PLAYERS,
                    0.18F,
                    0.45F
                );
        } else if (i == 7) {
            this.world.setRain(f);
        } else if (i == 8) {
            this.world.setThunder(f);
        } else if (i == 9) {
            this.world
                .playSound(
                    playerEntity, playerEntity.x, playerEntity.y, playerEntity.z, SoundEvents.ENTITY_PUFFER_FISH_STING, SoundCategory.ANIMALS, 1.0F, 1.0F
                );
        } else if (i == 10) {
            this.world.addParticle(ParticleTypes.ELDER_GUARDIAN, playerEntity.x, playerEntity.y, playerEntity.z, 0.0, 0.0, 0.0);
            this.world
                .playSound(
                    playerEntity, playerEntity.x, playerEntity.y, playerEntity.z, SoundEvents.ENTITY_ELDER_GUARDIAN_CURSE, SoundCategory.MOBS, 1.0F, 1.0F
                );
        }
    }

    @Override
    public void handleMapData(MapDataS2CPacket mapDataS2CPacket) {
        PacketUtils.ensureOnSameThread(mapDataS2CPacket, this, this.minecraft);
        MapRenderer mapRenderer = this.minecraft.gameRenderer.getMapRenderer();
        String string = FilledMapItem.m_55727543(mapDataS2CPacket.getId());
        SavedMapData savedMapData = this.minecraft.world.m_60370760(string);
        if (savedMapData == null) {
            savedMapData = new SavedMapData(string);
            if (mapRenderer.getTexture(string) != null) {
                SavedMapData savedMapData2 = mapRenderer.getTextureMapData(mapRenderer.getTexture(string));
                if (savedMapData2 != null) {
                    savedMapData = savedMapData2;
                }
            }

            this.minecraft.world.m_83496163(savedMapData);
        }

        mapDataS2CPacket.apply(savedMapData);
        mapRenderer.updateTexture(savedMapData);
    }

    @Override
    public void handleWorldEvent(WorldEventS2CPacket worldEventS2CPacket) {
        PacketUtils.ensureOnSameThread(worldEventS2CPacket, this, this.minecraft);
        if (worldEventS2CPacket.isGlobal()) {
            this.minecraft.world.doGlobalEvent(worldEventS2CPacket.getEvent(), worldEventS2CPacket.getPos(), worldEventS2CPacket.getData());
        } else {
            this.minecraft.world.m_19194712(worldEventS2CPacket.getEvent(), worldEventS2CPacket.getPos(), worldEventS2CPacket.getData());
        }
    }

    @Override
    public void handleUpdateAdvancements(UpdateAdvancementsS2CPacket updateAdvancementsS2CPacket) {
        PacketUtils.ensureOnSameThread(updateAdvancementsS2CPacket, this, this.minecraft);
        this.advancements.update(updateAdvancementsS2CPacket);
    }

    @Override
    public void handleSelectAdvancementsTab(SelectAdvancementsTabS2CPacket selectAdvancementsTabS2CPacket) {
        PacketUtils.ensureOnSameThread(selectAdvancementsTabS2CPacket, this, this.minecraft);
        Identifier identifier = selectAdvancementsTabS2CPacket.getTab();
        if (identifier == null) {
            this.advancements.setSelectedTab(null, false);
        } else {
            Advancement advancement = this.advancements.getAdvancements().get(identifier);
            this.advancements.setSelectedTab(advancement, false);
        }
    }

    @Override
    public void handleCommands(CommandsS2CPacket commandsS2CPacket) {
        PacketUtils.ensureOnSameThread(commandsS2CPacket, this, this.minecraft);
        this.commands = new CommandDispatcher<>(commandsS2CPacket.getRoot());
    }

    @Override
    public void handleStopSound(StopSoundS2CPacket stopSoundS2CPacket) {
        PacketUtils.ensureOnSameThread(stopSoundS2CPacket, this, this.minecraft);
        this.minecraft.getSoundManager().stop(stopSoundS2CPacket.getSound(), stopSoundS2CPacket.getCategory());
    }

    @Override
    public void handleCommandSuggestions(CommandSuggestionsS2CPacket commandSuggestionsS2CPacket) {
        PacketUtils.ensureOnSameThread(commandSuggestionsS2CPacket, this, this.minecraft);
        this.suggestionProvider.completeSuggestions(commandSuggestionsS2CPacket.getId(), commandSuggestionsS2CPacket.getSuggestions());
    }

    @Override
    public void handleRecipes(RecipesS2CPacket recipesS2CPacket) {
        PacketUtils.ensureOnSameThread(recipesS2CPacket, this, this.minecraft);
        this.craftingManager.m_12041444(recipesS2CPacket.getRecipes());
        C_46916402<RecipeCollection> c_46916402 = this.minecraft.getSearchTree(SearchRegistry.RECIPE_COLLECTIONS);
        c_46916402.clear();
        ClientRecipeBook clientRecipeBook = this.minecraft.player.getRecipeBook();
        clientRecipeBook.reload();
        clientRecipeBook.getOrderedResults().forEach(c_46916402::add);
        c_46916402.reload();
    }

    @Override
    public void handleLookAt(LookAtS2CPacket lookAtS2CPacket) {
        PacketUtils.ensureOnSameThread(lookAtS2CPacket, this, this.minecraft);
        Vec3d vec3d = lookAtS2CPacket.getTo(this.world);
        if (vec3d != null) {
            this.minecraft.player.lookAt(lookAtS2CPacket.getFrom(), vec3d);
        }
    }

    @Override
    public void handleNbtQuery(NbtQueryS2CPacket nbtQueryS2CPacket) {
        PacketUtils.ensureOnSameThread(nbtQueryS2CPacket, this, this.minecraft);
        if (!this.debugQueryHandler.handleResponse(nbtQueryS2CPacket.getId(), nbtQueryS2CPacket.getNbt())) {
            LOGGER.debug("Got unhandled response to tag query {}", nbtQueryS2CPacket.getId());
        }
    }

    @Override
    public void handleStats(StatsS2CPacket statsS2CPacket) {
        PacketUtils.ensureOnSameThread(statsS2CPacket, this, this.minecraft);

        for (Entry<Stat<?>, Integer> entry : statsS2CPacket.getStats().entrySet()) {
            Stat<?> stat = entry.getKey();
            int i = entry.getValue();
            this.minecraft.player.getStats().set(this.minecraft.player, stat, i);
        }

        if (this.minecraft.screen instanceof StatsListener) {
            ((StatsListener)this.minecraft.screen).createGui();
        }
    }

    @Override
    public void handleRecipe(RecipeS2CPacket recipeS2CPacket) {
        PacketUtils.ensureOnSameThread(recipeS2CPacket, this, this.minecraft);
        ClientRecipeBook clientRecipeBook = this.minecraft.player.getRecipeBook();
        clientRecipeBook.setGuiOpen(recipeS2CPacket.isGuiOpen());
        clientRecipeBook.setFilteringCraftable(recipeS2CPacket.isFilteringCraftable());
        clientRecipeBook.setFurnaceGuiOpen(recipeS2CPacket.isFurnaceGuiOpen());
        clientRecipeBook.setFurnaceFilteringCraftable(recipeS2CPacket.isFurnaceFilteringCraftable());
        RecipeS2CPacket.State state = recipeS2CPacket.getState();
        switch (state) {
            case REMOVE:
                for (Identifier identifier : recipeS2CPacket.getRecipes()) {
                    this.craftingManager.getRecipe(identifier).ifPresent(clientRecipeBook::remove);
                }
                break;
            case INIT:
                for (Identifier identifier2 : recipeS2CPacket.getRecipes()) {
                    this.craftingManager.getRecipe(identifier2).ifPresent(clientRecipeBook::add);
                }

                for (Identifier identifier3 : recipeS2CPacket.getHighlightedRecipes()) {
                    this.craftingManager.getRecipe(identifier3).ifPresent(clientRecipeBook::addHighlight);
                }
                break;
            case ADD:
                for (Identifier identifier4 : recipeS2CPacket.getRecipes()) {
                    this.craftingManager.getRecipe(identifier4).ifPresent(recipe -> {
                        clientRecipeBook.add((Recipe<?>)recipe);
                        clientRecipeBook.addHighlight((Recipe<?>)recipe);
                        RecipeToast.addOrUpdate(this.minecraft.getToasts(), (Recipe<?>)recipe);
                    });
                }
        }

        clientRecipeBook.getOrderedResults().forEach(recipeCollection -> recipeCollection.updateKnownRecipes(clientRecipeBook));
        if (this.minecraft.screen instanceof RecipeUpdateListener) {
            ((RecipeUpdateListener)this.minecraft.screen).recipesUpdated();
        }
    }

    @Override
    public void handleEntityStatusEffect(EntityStatusEffectS2CPacket entityStatusEffectS2CPacket) {
        PacketUtils.ensureOnSameThread(entityStatusEffectS2CPacket, this, this.minecraft);
        Entity entity = this.world.getEntity(entityStatusEffectS2CPacket.getId());
        if (entity instanceof LivingEntity) {
            StatusEffect statusEffect = StatusEffect.byId(entityStatusEffectS2CPacket.getEffect());
            if (statusEffect != null) {
                StatusEffectInstance statusEffectInstance = new StatusEffectInstance(
                    statusEffect,
                    entityStatusEffectS2CPacket.getDuration(),
                    entityStatusEffectS2CPacket.getAmplifier(),
                    entityStatusEffectS2CPacket.getAmbient(),
                    entityStatusEffectS2CPacket.getParticles(),
                    entityStatusEffectS2CPacket.getIcon()
                );
                statusEffectInstance.setPermanent(entityStatusEffectS2CPacket.isPermanent());
                ((LivingEntity)entity).addStatusEffect(statusEffectInstance);
            }
        }
    }

    @Override
    public void handleTags(TagsS2CPacket tagsS2CPacket) {
        PacketUtils.ensureOnSameThread(tagsS2CPacket, this, this.minecraft);
        this.tags = tagsS2CPacket.getTags();
        if (!this.connection.isLocal()) {
            BlockTags.reset(this.tags.getBlockTags());
            ItemTags.reset(this.tags.getItemTags());
            FluidTags.reset(this.tags.getFluidTags());
            C_41742216.m_87991946(this.tags.m_09216215());
        }

        this.minecraft.getSearchTree(SearchRegistry.f_61090001).reload();
    }

    @Override
    public void handlePlayerCombat(PlayerCombatS2CPacket playerCombatS2CPacket) {
        PacketUtils.ensureOnSameThread(playerCombatS2CPacket, this, this.minecraft);
        if (playerCombatS2CPacket.event == PlayerCombatS2CPacket.Event.ENTITY_DIED) {
            Entity entity = this.world.getEntity(playerCombatS2CPacket.playerId);
            if (entity == this.minecraft.player) {
                this.minecraft.openScreen(new DeathScreen(playerCombatS2CPacket.message, this.world.getData().isHardcore()));
            }
        }
    }

    @Override
    public void handleDifficulty(DifficultyS2CPacket difficultyS2CPacket) {
        PacketUtils.ensureOnSameThread(difficultyS2CPacket, this, this.minecraft);
        this.minecraft.world.getData().setDifficulty(difficultyS2CPacket.getDifficulty());
        this.minecraft.world.getData().setDifficultyLocked(difficultyS2CPacket.getLocked());
    }

    @Override
    public void handleCamera(CameraS2CPacket cameraS2CPacket) {
        PacketUtils.ensureOnSameThread(cameraS2CPacket, this, this.minecraft);
        Entity entity = cameraS2CPacket.getCamera(this.world);
        if (entity != null) {
            this.minecraft.setCamera(entity);
        }
    }

    @Override
    public void handleWorldBorder(WorldBorderS2CPacket worldBorderS2CPacket) {
        PacketUtils.ensureOnSameThread(worldBorderS2CPacket, this, this.minecraft);
        worldBorderS2CPacket.apply(this.world.getWorldBorder());
    }

    @Override
    public void handleTitles(TitlesS2CPacket titlesS2CPacket) {
        PacketUtils.ensureOnSameThread(titlesS2CPacket, this, this.minecraft);
        TitlesS2CPacket.Type type = titlesS2CPacket.getType();
        String string = null;
        String string2 = null;
        String string3 = titlesS2CPacket.getText() != null ? titlesS2CPacket.getText().getFormattedString() : "";
        switch (type) {
            case TITLE:
                string = string3;
                break;
            case SUBTITLE:
                string2 = string3;
                break;
            case ACTIONBAR:
                this.minecraft.gui.setOverlayMessage(string3, false);
                return;
            case RESET:
                this.minecraft.gui.setTitles("", "", -1, -1, -1);
                this.minecraft.gui.resetTitleTimes();
                return;
        }

        this.minecraft.gui.setTitles(string, string2, titlesS2CPacket.getFadeIn(), titlesS2CPacket.getDuration(), titlesS2CPacket.getFadeOut());
    }

    @Override
    public void handleTabList(TabListS2CPacket tabListS2CPacket) {
        this.minecraft.gui.getPlayerTabOverlay().setHeader(tabListS2CPacket.getHeader().getFormattedString().isEmpty() ? null : tabListS2CPacket.getHeader());
        this.minecraft.gui.getPlayerTabOverlay().setFooter(tabListS2CPacket.getFooter().getFormattedString().isEmpty() ? null : tabListS2CPacket.getFooter());
    }

    @Override
    public void handleEntityRemoveStatusEffect(EntityRemoveStatusEffectS2CPacket entityRemoveStatusEffectS2CPacket) {
        PacketUtils.ensureOnSameThread(entityRemoveStatusEffectS2CPacket, this, this.minecraft);
        Entity entity = entityRemoveStatusEffectS2CPacket.getEntity(this.world);
        if (entity instanceof LivingEntity) {
            ((LivingEntity)entity).removeEffect(entityRemoveStatusEffectS2CPacket.getEffect());
        }
    }

    @Override
    public void handlePlayerInfo(PlayerInfoS2CPacket playerInfoS2CPacket) {
        PacketUtils.ensureOnSameThread(playerInfoS2CPacket, this, this.minecraft);

        for (PlayerInfoS2CPacket.Entry entry : playerInfoS2CPacket.getEntries()) {
            if (playerInfoS2CPacket.getAction() == PlayerInfoS2CPacket.Action.REMOVE_PLAYER) {
                this.onlinePlayers.remove(entry.getProfile().getId());
            } else {
                PlayerInfo playerInfo = this.onlinePlayers.get(entry.getProfile().getId());
                if (playerInfoS2CPacket.getAction() == PlayerInfoS2CPacket.Action.ADD_PLAYER) {
                    playerInfo = new PlayerInfo(entry);
                    this.onlinePlayers.put(playerInfo.getProfile().getId(), playerInfo);
                }

                if (playerInfo != null) {
                    switch (playerInfoS2CPacket.getAction()) {
                        case ADD_PLAYER:
                            playerInfo.setGameMode(entry.getGameMode());
                            playerInfo.setPing(entry.getPing());
                            playerInfo.setDisplayName(entry.getDisplayName());
                            break;
                        case UPDATE_GAME_MODE:
                            playerInfo.setGameMode(entry.getGameMode());
                            break;
                        case UPDATE_PING:
                            playerInfo.setPing(entry.getPing());
                            break;
                        case UPDATE_DISPLAY_NAME:
                            playerInfo.setDisplayName(entry.getDisplayName());
                    }
                }
            }
        }
    }

    @Override
    public void handleKeepAlive(KeepAliveS2CPacket keepAliveS2CPacket) {
        this.sendPacket(new KeepAliveC2SPacket(keepAliveS2CPacket.getTimeMillis()));
    }

    @Override
    public void handlePlayerAbilities(PlayerAbilitiesS2CPacket playerAbilitiesS2CPacket) {
        PacketUtils.ensureOnSameThread(playerAbilitiesS2CPacket, this, this.minecraft);
        PlayerEntity playerEntity = this.minecraft.player;
        playerEntity.abilities.flying = playerAbilitiesS2CPacket.isFlying();
        playerEntity.abilities.creativeMode = playerAbilitiesS2CPacket.isCreativeMode();
        playerEntity.abilities.invulnerable = playerAbilitiesS2CPacket.isInvulnerable();
        playerEntity.abilities.canFly = playerAbilitiesS2CPacket.allowsFlying();
        playerEntity.abilities.setFlySpeed(playerAbilitiesS2CPacket.getFlySpeed());
        playerEntity.abilities.setWalkSpeed(playerAbilitiesS2CPacket.getWalkSpeed());
    }

    @Override
    public void handleSoundEvent(SoundEventS2CPacket soundEventS2CPacket) {
        PacketUtils.ensureOnSameThread(soundEventS2CPacket, this, this.minecraft);
        this.minecraft
            .world
            .playSound(
                this.minecraft.player,
                soundEventS2CPacket.getX(),
                soundEventS2CPacket.getY(),
                soundEventS2CPacket.getZ(),
                soundEventS2CPacket.getSound(),
                soundEventS2CPacket.getCategory(),
                soundEventS2CPacket.getVolume(),
                soundEventS2CPacket.getPitch()
            );
    }

    @Override
    public void m_64173721(C_58202347 c_58202347) {
        PacketUtils.ensureOnSameThread(c_58202347, this, this.minecraft);
        Entity entity = this.world.getEntity(c_58202347.m_13192966());
        if (entity != null) {
            this.minecraft
                .world
                .playSound(this.minecraft.player, entity, c_58202347.m_16323550(), c_58202347.m_98454049(), c_58202347.m_42107257(), c_58202347.m_93592269());
        }
    }

    @Override
    public void handleCustomSoundEvent(CustomSoundEventS2CPacket customSoundEventS2CPacket) {
        PacketUtils.ensureOnSameThread(customSoundEventS2CPacket, this, this.minecraft);
        this.minecraft
            .getSoundManager()
            .play(
                new SimpleSoundInstance(
                    customSoundEventS2CPacket.getSound(),
                    customSoundEventS2CPacket.getCategory(),
                    customSoundEventS2CPacket.getVolume(),
                    customSoundEventS2CPacket.getPitch(),
                    false,
                    0,
                    SoundInstance.Attenuation.LINEAR,
                    (float)customSoundEventS2CPacket.getX(),
                    (float)customSoundEventS2CPacket.getY(),
                    (float)customSoundEventS2CPacket.getZ(),
                    false
                )
            );
    }

    @Override
    public void handleResourcePack(ResourcePackS2CPacket resourcePackS2CPacket) {
        String string = resourcePackS2CPacket.getUrl();
        String string2 = resourcePackS2CPacket.getHash();
        if (this.checkServerResourcePackUri(string)) {
            if (string.startsWith("level://")) {
                try {
                    String string3 = URLDecoder.decode(string.substring("level://".length()), StandardCharsets.UTF_8.toString());
                    File file = new File(this.minecraft.gameDir, "saves");
                    File file2 = new File(file, string3);
                    if (file2.isFile()) {
                        this.m_06539215(ResourcePackC2SPacket.Response.ACCEPTED);
                        CompletableFuture<?> completableFuture = this.minecraft.getResourcePacks().applyServerPack(file2);
                        this.m_41543028(completableFuture);
                        return;
                    }
                } catch (UnsupportedEncodingException var8) {
                }

                this.m_06539215(ResourcePackC2SPacket.Response.FAILED_DOWNLOAD);
            } else {
                ServerListEntry serverListEntry = this.minecraft.getCurrentServerEntry();
                if (serverListEntry != null && serverListEntry.getResourcePackStatus() == ServerListEntry.ResourcePackStatus.ENABLED) {
                    this.m_06539215(ResourcePackC2SPacket.Response.ACCEPTED);
                    this.m_41543028(this.minecraft.getResourcePacks().downloadServerPack(string, string2));
                } else if (serverListEntry != null && serverListEntry.getResourcePackStatus() != ServerListEntry.ResourcePackStatus.PROMPT) {
                    this.m_06539215(ResourcePackC2SPacket.Response.DECLINED);
                } else {
                    this.minecraft.execute(() -> this.minecraft.openScreen(new ConfirmScreen(bl -> {
                        this.minecraft = Minecraft.getInstance();
                        ServerListEntry serverListEntryx = this.minecraft.getCurrentServerEntry();
                        if (bl) {
                            if (serverListEntryx != null) {
                                serverListEntryx.setResourcePackStatus(ServerListEntry.ResourcePackStatus.ENABLED);
                            }

                            this.m_06539215(ResourcePackC2SPacket.Response.ACCEPTED);
                            this.m_41543028(this.minecraft.getResourcePacks().downloadServerPack(string, string2));
                        } else {
                            if (serverListEntryx != null) {
                                serverListEntryx.setResourcePackStatus(ServerListEntry.ResourcePackStatus.DISABLED);
                            }

                            this.m_06539215(ResourcePackC2SPacket.Response.DECLINED);
                        }

                        ServerList.update(serverListEntryx);
                        this.minecraft.openScreen(null);
                    }, new TranslatableText("multiplayer.texturePrompt.line1"), new TranslatableText("multiplayer.texturePrompt.line2"))));
                }
            }
        }
    }

    private boolean checkServerResourcePackUri(String string) {
        try {
            URI uRI = new URI(string);
            String string2 = uRI.getScheme();
            boolean bl = "level".equals(string2);
            if (!"http".equals(string2) && !"https".equals(string2) && !bl) {
                throw new URISyntaxException(string, "Wrong protocol");
            } else if (!bl || !string.contains("..") && string.endsWith("/resources.zip")) {
                return true;
            } else {
                throw new URISyntaxException(string, "Invalid levelstorage resourcepack path");
            }
        } catch (URISyntaxException uRISyntaxException) {
            this.m_06539215(ResourcePackC2SPacket.Response.FAILED_DOWNLOAD);
            return false;
        }
    }

    private void m_41543028(CompletableFuture<?> completableFuture) {
        completableFuture.thenRun(() -> this.m_06539215(ResourcePackC2SPacket.Response.SUCCESSFULLY_LOADED)).exceptionally(throwable -> {
            this.m_06539215(ResourcePackC2SPacket.Response.FAILED_DOWNLOAD);
            return null;
        });
    }

    private void m_06539215(ResourcePackC2SPacket.Response response) {
        this.connection.send(new ResourcePackC2SPacket(response));
    }

    @Override
    public void handleBossEvent(BossEventS2CPacket bossEventS2CPacket) {
        PacketUtils.ensureOnSameThread(bossEventS2CPacket, this, this.minecraft);
        this.minecraft.gui.getBossEventOverlay().update(bossEventS2CPacket);
    }

    @Override
    public void handleItemCooldown(ItemCooldownS2CPacket itemCooldownS2CPacket) {
        PacketUtils.ensureOnSameThread(itemCooldownS2CPacket, this, this.minecraft);
        if (itemCooldownS2CPacket.getCooldown() == 0) {
            this.minecraft.player.getItemCooldownManager().remove(itemCooldownS2CPacket.getItem());
        } else {
            this.minecraft.player.getItemCooldownManager().set(itemCooldownS2CPacket.getItem(), itemCooldownS2CPacket.getCooldown());
        }
    }

    @Override
    public void handleVehicleMove(VehicleMoveS2CPacket vehicleMoveS2CPacket) {
        PacketUtils.ensureOnSameThread(vehicleMoveS2CPacket, this, this.minecraft);
        Entity entity = this.minecraft.player.getVehicle();
        if (entity != this.minecraft.player && entity.isLogicalSideForUpdatingMovement()) {
            entity.updatePositionAndAngles(
                vehicleMoveS2CPacket.getX(),
                vehicleMoveS2CPacket.getY(),
                vehicleMoveS2CPacket.getZ(),
                vehicleMoveS2CPacket.getYaw(),
                vehicleMoveS2CPacket.getPitch()
            );
            this.connection.send(new VehicleMoveC2SPacket(entity));
        }
    }

    @Override
    public void m_94843379(C_95129113 c_95129113) {
        PacketUtils.ensureOnSameThread(c_95129113, this, this.minecraft);
        ItemStack itemStack = this.minecraft.player.getItemInHand(c_95129113.m_39266399());
        if (itemStack.getItem() == Items.WRITTEN_BOOK) {
            this.minecraft.openScreen(new C_41700772(new C_41700772.C_57142380(itemStack)));
        }
    }

    @Override
    public void handleCustomPayload(CustomPayloadS2CPacket customPayloadS2CPacket) {
        PacketUtils.ensureOnSameThread(customPayloadS2CPacket, this, this.minecraft);
        Identifier identifier = customPayloadS2CPacket.getChannel();
        PacketByteBuf packetByteBuf = null;

        try {
            packetByteBuf = customPayloadS2CPacket.getData();
            if (CustomPayloadS2CPacket.BRAND.equals(identifier)) {
                this.minecraft.player.setServerBrand(packetByteBuf.readString(32767));
            } else if (CustomPayloadS2CPacket.DEBUG_PATH.equals(identifier)) {
                int i = packetByteBuf.readInt();
                float f = packetByteBuf.readFloat();
                Path path = Path.fromPacket(packetByteBuf);
                this.minecraft.debugRenderer.pathfindingRenderer.addPath(i, path, f);
            } else if (CustomPayloadS2CPacket.DEBUG_NEIGHBORS_UPDATE.equals(identifier)) {
                long l = packetByteBuf.readVarLong();
                BlockPos blockPos = packetByteBuf.readBlockPos();
                ((BlockUpdateRenderer)this.minecraft.debugRenderer.blockUpdateRenderer).addUpdate(l, blockPos);
            } else if (CustomPayloadS2CPacket.DEBUG_CAVES.equals(identifier)) {
                BlockPos blockPos2 = packetByteBuf.readBlockPos();
                int j = packetByteBuf.readInt();
                List<BlockPos> list = Lists.newArrayList();
                List<Float> list2 = Lists.newArrayList();

                for (int k = 0; k < j; k++) {
                    list.add(packetByteBuf.readBlockPos());
                    list2.add(packetByteBuf.readFloat());
                }

                this.minecraft.debugRenderer.caveRenderer.add(blockPos2, list, list2);
            } else if (CustomPayloadS2CPacket.DEBUG_STRUCTURES.equals(identifier)) {
                DimensionType dimensionType = DimensionType.byId(packetByteBuf.readInt());
                StructureBox structureBox = new StructureBox(
                    packetByteBuf.readInt(),
                    packetByteBuf.readInt(),
                    packetByteBuf.readInt(),
                    packetByteBuf.readInt(),
                    packetByteBuf.readInt(),
                    packetByteBuf.readInt()
                );
                int m = packetByteBuf.readInt();
                List<StructureBox> list3 = Lists.newArrayList();
                List<Boolean> list4 = Lists.newArrayList();

                for (int n = 0; n < m; n++) {
                    list3.add(
                        new StructureBox(
                            packetByteBuf.readInt(),
                            packetByteBuf.readInt(),
                            packetByteBuf.readInt(),
                            packetByteBuf.readInt(),
                            packetByteBuf.readInt(),
                            packetByteBuf.readInt()
                        )
                    );
                    list4.add(packetByteBuf.readBoolean());
                }

                this.minecraft.debugRenderer.structureRenderer.add(structureBox, list3, list4, dimensionType);
            } else if (CustomPayloadS2CPacket.DEBUG_WORLDGEN_ATTEMPT.equals(identifier)) {
                ((WorldGenAttemptRenderer)this.minecraft.debugRenderer.worldGenAttemptRenderer)
                    .add(
                        packetByteBuf.readBlockPos(),
                        packetByteBuf.readFloat(),
                        packetByteBuf.readFloat(),
                        packetByteBuf.readFloat(),
                        packetByteBuf.readFloat(),
                        packetByteBuf.readFloat()
                    );
            } else if (CustomPayloadS2CPacket.f_21380044.equals(identifier)) {
                int o = packetByteBuf.readInt();

                for (int p = 0; p < o; p++) {
                    this.minecraft.debugRenderer.f_15612677.m_77134721(packetByteBuf.readSectionPos());
                }

                int q = packetByteBuf.readInt();

                for (int r = 0; r < q; r++) {
                    this.minecraft.debugRenderer.f_15612677.m_64885292(packetByteBuf.readSectionPos());
                }
            } else if (CustomPayloadS2CPacket.f_81856716.equals(identifier)) {
                BlockPos blockPos3 = packetByteBuf.readBlockPos();
                String string = packetByteBuf.readString();
                int s = packetByteBuf.readInt();
                C_43995598.C_49282059 c_49282059 = new C_43995598.C_49282059(blockPos3, string, s);
                this.minecraft.debugRenderer.f_15612677.m_41964044(c_49282059);
            } else if (CustomPayloadS2CPacket.f_58926586.equals(identifier)) {
                BlockPos blockPos4 = packetByteBuf.readBlockPos();
                this.minecraft.debugRenderer.f_15612677.m_34795915(blockPos4);
            } else if (CustomPayloadS2CPacket.f_40464889.equals(identifier)) {
                BlockPos blockPos5 = packetByteBuf.readBlockPos();
                int t = packetByteBuf.readInt();
                this.minecraft.debugRenderer.f_15612677.m_98944603(blockPos5, t);
            } else if (CustomPayloadS2CPacket.f_68345230.equals(identifier)) {
                BlockPos blockPos6 = packetByteBuf.readBlockPos();
                int u = packetByteBuf.readInt();
                int v = packetByteBuf.readInt();
                List<C_75775536.C_52051088> list5 = Lists.newArrayList();

                for (int w = 0; w < v; w++) {
                    int x = packetByteBuf.readInt();
                    boolean bl = packetByteBuf.readBoolean();
                    String string2 = packetByteBuf.readString(255);
                    list5.add(new C_75775536.C_52051088(blockPos6, x, string2, bl));
                }

                this.minecraft.debugRenderer.f_76302569.m_41244966(u, list5);
            } else if (CustomPayloadS2CPacket.f_33343712.equals(identifier)) {
                int y = packetByteBuf.readInt();
                Collection<BlockPos> collection = Lists.newArrayList();

                for (int z = 0; z < y; z++) {
                    collection.add(packetByteBuf.readBlockPos());
                }

                this.minecraft.debugRenderer.f_85059798.m_53351314(collection);
            } else if (CustomPayloadS2CPacket.f_08572583.equals(identifier)) {
                double d = packetByteBuf.readDouble();
                double e = packetByteBuf.readDouble();
                double g = packetByteBuf.readDouble();
                IPosition iPosition = new Position(d, e, g);
                UUID uUID = packetByteBuf.readUuid();
                int ab = packetByteBuf.readInt();
                String string3 = packetByteBuf.readString();
                String string4 = packetByteBuf.readString();
                int bb = packetByteBuf.readInt();
                String string5 = packetByteBuf.readString();
                boolean bl2 = packetByteBuf.readBoolean();
                Path path2;
                if (bl2) {
                    path2 = Path.fromPacket(packetByteBuf);
                } else {
                    path2 = null;
                }

                boolean bl3 = packetByteBuf.readBoolean();
                C_43995598.C_57732524 c_57732524 = new C_43995598.C_57732524(uUID, ab, string3, string4, bb, iPosition, string5, path2, bl3);
                int cb = packetByteBuf.readInt();

                for (int db = 0; db < cb; db++) {
                    String string6 = packetByteBuf.readString();
                    c_57732524.f_04368260.add(string6);
                }

                int eb = packetByteBuf.readInt();

                for (int fb = 0; fb < eb; fb++) {
                    String string7 = packetByteBuf.readString();
                    c_57732524.f_54626335.add(string7);
                }

                int gb = packetByteBuf.readInt();

                for (int hb = 0; hb < gb; hb++) {
                    String string8 = packetByteBuf.readString();
                    c_57732524.f_36221417.add(string8);
                }

                int ib = packetByteBuf.readInt();

                for (int jb = 0; jb < ib; jb++) {
                    BlockPos blockPos7 = packetByteBuf.readBlockPos();
                    c_57732524.f_99910678.add(blockPos7);
                }

                int kb = packetByteBuf.readInt();

                for (int lb = 0; lb < kb; lb++) {
                    String string9 = packetByteBuf.readString();
                    c_57732524.f_84151360.add(string9);
                }

                this.minecraft.debugRenderer.f_15612677.m_16750555(c_57732524);
            } else {
                LOGGER.warn("Unknown custom packed identifier: {}", identifier);
            }
        } finally {
            if (packetByteBuf != null) {
                packetByteBuf.release();
            }
        }
    }

    @Override
    public void handleScoreboardObjective(ScoreboardObjectiveS2CPacket scoreboardObjectiveS2CPacket) {
        PacketUtils.ensureOnSameThread(scoreboardObjectiveS2CPacket, this, this.minecraft);
        Scoreboard scoreboard = this.world.getScoreboard();
        String string = scoreboardObjectiveS2CPacket.getName();
        if (scoreboardObjectiveS2CPacket.getAction() == 0) {
            scoreboard.createObjective(
                string, ScoreboardCriterion.DUMMY, scoreboardObjectiveS2CPacket.getDisplayName(), scoreboardObjectiveS2CPacket.getRenderType()
            );
        } else if (scoreboard.containsObjective(string)) {
            ScoreboardObjective scoreboardObjective = scoreboard.getObjective(string);
            if (scoreboardObjectiveS2CPacket.getAction() == 1) {
                scoreboard.removeObjective(scoreboardObjective);
            } else if (scoreboardObjectiveS2CPacket.getAction() == 2) {
                scoreboardObjective.setRenderType(scoreboardObjectiveS2CPacket.getRenderType());
                scoreboardObjective.setDisplayName(scoreboardObjectiveS2CPacket.getDisplayName());
            }
        }
    }

    @Override
    public void handleScoreboardScore(ScoreboardScoreS2CPacket scoreboardScoreS2CPacket) {
        PacketUtils.ensureOnSameThread(scoreboardScoreS2CPacket, this, this.minecraft);
        Scoreboard scoreboard = this.world.getScoreboard();
        String string = scoreboardScoreS2CPacket.getObjective();
        switch (scoreboardScoreS2CPacket.getUpdateMode()) {
            case CHANGE:
                ScoreboardObjective scoreboardObjective = scoreboard.getObjectiveByName(string);
                ScoreboardScore scoreboardScore = scoreboard.getScore(scoreboardScoreS2CPacket.getOwner(), scoreboardObjective);
                scoreboardScore.set(scoreboardScoreS2CPacket.getScore());
                break;
            case REMOVE:
                scoreboard.removeScore(scoreboardScoreS2CPacket.getOwner(), scoreboard.getObjective(string));
        }
    }

    @Override
    public void handleScoreboardDisplay(ScoreboardDisplayS2CPacket scoreboardDisplayS2CPacket) {
        PacketUtils.ensureOnSameThread(scoreboardDisplayS2CPacket, this, this.minecraft);
        Scoreboard scoreboard = this.world.getScoreboard();
        String string = scoreboardDisplayS2CPacket.getObjective();
        ScoreboardObjective scoreboardObjective = string == null ? null : scoreboard.getObjectiveByName(string);
        scoreboard.setDisplayObjective(scoreboardDisplayS2CPacket.getSlot(), scoreboardObjective);
    }

    @Override
    public void handleTeam(TeamS2CPacket teamS2CPacket) {
        PacketUtils.ensureOnSameThread(teamS2CPacket, this, this.minecraft);
        Scoreboard scoreboard = this.world.getScoreboard();
        Team team;
        if (teamS2CPacket.getAction() == 0) {
            team = scoreboard.addTeam(teamS2CPacket.getName());
        } else {
            team = scoreboard.getTeam(teamS2CPacket.getName());
        }

        if (teamS2CPacket.getAction() == 0 || teamS2CPacket.getAction() == 2) {
            team.setDisplayName(teamS2CPacket.getDisplayName());
            team.setColor(teamS2CPacket.getColor());
            team.unpackFriendlyFlags(teamS2CPacket.getFlags());
            AbstractTeam.Visibility visibility = AbstractTeam.Visibility.byKey(teamS2CPacket.getNameTagVisibility());
            if (visibility != null) {
                team.setNameTagVisibility(visibility);
            }

            AbstractTeam.CollisionRule collisionRule = AbstractTeam.CollisionRule.byKey(teamS2CPacket.getCollisionRule());
            if (collisionRule != null) {
                team.setCollisionRule(collisionRule);
            }

            team.setPrefix(teamS2CPacket.getPrefix());
            team.setSuffix(teamS2CPacket.getSuffix());
        }

        if (teamS2CPacket.getAction() == 0 || teamS2CPacket.getAction() == 3) {
            for (String string : teamS2CPacket.getMembers()) {
                scoreboard.addMemberToTeam(string, team);
            }
        }

        if (teamS2CPacket.getAction() == 4) {
            for (String string2 : teamS2CPacket.getMembers()) {
                scoreboard.removeMemberFromTeam(string2, team);
            }
        }

        if (teamS2CPacket.getAction() == 1) {
            scoreboard.removeTeam(team);
        }
    }

    @Override
    public void handleParticle(ParticleS2CPacket particleS2CPacket) {
        PacketUtils.ensureOnSameThread(particleS2CPacket, this, this.minecraft);
        if (particleS2CPacket.getCount() == 0) {
            double d = particleS2CPacket.getVelocityScale() * particleS2CPacket.getVelocityX();
            double e = particleS2CPacket.getVelocityScale() * particleS2CPacket.getVelocityY();
            double f = particleS2CPacket.getVelocityScale() * particleS2CPacket.getVelocityZ();

            try {
                this.world
                    .addParticle(
                        particleS2CPacket.getType(),
                        particleS2CPacket.getIgnoreDistance(),
                        particleS2CPacket.getX(),
                        particleS2CPacket.getY(),
                        particleS2CPacket.getZ(),
                        d,
                        e,
                        f
                    );
            } catch (Throwable throwable) {
                LOGGER.warn("Could not spawn particle effect {}", particleS2CPacket.getType());
            }
        } else {
            for (int i = 0; i < particleS2CPacket.getCount(); i++) {
                double g = this.random.nextGaussian() * particleS2CPacket.getVelocityX();
                double h = this.random.nextGaussian() * particleS2CPacket.getVelocityY();
                double j = this.random.nextGaussian() * particleS2CPacket.getVelocityZ();
                double k = this.random.nextGaussian() * particleS2CPacket.getVelocityScale();
                double l = this.random.nextGaussian() * particleS2CPacket.getVelocityScale();
                double m = this.random.nextGaussian() * particleS2CPacket.getVelocityScale();

                try {
                    this.world
                        .addParticle(
                            particleS2CPacket.getType(),
                            particleS2CPacket.getIgnoreDistance(),
                            particleS2CPacket.getX() + g,
                            particleS2CPacket.getY() + h,
                            particleS2CPacket.getZ() + j,
                            k,
                            l,
                            m
                        );
                } catch (Throwable throwable2) {
                    LOGGER.warn("Could not spawn particle effect {}", particleS2CPacket.getType());
                    return;
                }
            }
        }
    }

    @Override
    public void handleEntityAttributes(EntityAttributesS2CPacket entityAttributesS2CPacket) {
        PacketUtils.ensureOnSameThread(entityAttributesS2CPacket, this, this.minecraft);
        Entity entity = this.world.getEntity(entityAttributesS2CPacket.getEntityId());
        if (entity != null) {
            if (!(entity instanceof LivingEntity)) {
                throw new IllegalStateException("Server tried to update attributes of a non-living entity (actually: " + entity + ")");
            }

            AbstractEntityAttributeContainer abstractEntityAttributeContainer = ((LivingEntity)entity).getAttributes();

            for (EntityAttributesS2CPacket.Entry entry : entityAttributesS2CPacket.getEntries()) {
                EntityAttributeInstance entityAttributeInstance = abstractEntityAttributeContainer.get(entry.getId());
                if (entityAttributeInstance == null) {
                    entityAttributeInstance = abstractEntityAttributeContainer.register(
                        new RangedEntityAttribute(null, entry.getId(), 0.0, Double.MIN_NORMAL, Double.MAX_VALUE)
                    );
                }

                entityAttributeInstance.setBase(entry.getBaseValue());
                entityAttributeInstance.clearModifiers();

                for (AttributeModifier attributeModifier : entry.getModifiers()) {
                    entityAttributeInstance.addModifier(attributeModifier);
                }
            }
        }
    }

    @Override
    public void handlePlaceRecipe(PlaceRecipeS2CPacket placeRecipeS2CPacket) {
        PacketUtils.ensureOnSameThread(placeRecipeS2CPacket, this, this.minecraft);
        InventoryMenu inventoryMenu = this.minecraft.player.menu;
        if (inventoryMenu.networkId == placeRecipeS2CPacket.getInventoryId() && inventoryMenu.isSynced(this.minecraft.player)) {
            this.craftingManager.getRecipe(placeRecipeS2CPacket.getRecipe()).ifPresent(recipe -> {
                if (this.minecraft.screen instanceof RecipeUpdateListener) {
                    RecipeBookGui recipeBookGui = ((RecipeUpdateListener)this.minecraft.screen).getRecipeBookGui();
                    recipeBookGui.setGhostRecipe((Recipe<?>)recipe, inventoryMenu.slots);
                }
            });
        }
    }

    @Override
    public void m_91406371(C_08834914 c_08834914) {
        PacketUtils.ensureOnSameThread(c_08834914, this, this.minecraft);
        int i = c_08834914.m_44106053();
        int j = c_08834914.m_01197160();
        C_04050123 c_04050123 = this.world.getChunkSource().m_42492483();
        int k = c_08834914.m_94493224();
        int l = c_08834914.m_50402833();
        Iterator<byte[]> iterator = c_08834914.m_34713993().iterator();
        this.m_76577900(i, j, c_04050123, LightType.SKY, k, l, iterator);
        int m = c_08834914.m_61472846();
        int n = c_08834914.m_15052767();
        Iterator<byte[]> iterator2 = c_08834914.m_30402004().iterator();
        this.m_76577900(i, j, c_04050123, LightType.BLOCK, m, n, iterator2);
    }

    @Override
    public void m_74021905(C_24077952 c_24077952) {
        PacketUtils.ensureOnSameThread(c_24077952, this, this.minecraft);
        InventoryMenu inventoryMenu = this.minecraft.player.menu;
        if (c_24077952.m_13064826() == inventoryMenu.networkId && inventoryMenu instanceof TraderMenu) {
            ((TraderMenu)inventoryMenu).m_75479114(new TradeOffers(c_24077952.m_10364896().toNbt()));
            ((TraderMenu)inventoryMenu).m_46505131(c_24077952.m_76995605());
            ((TraderMenu)inventoryMenu).m_41715457(c_24077952.m_52271318());
            ((TraderMenu)inventoryMenu).m_03592499(c_24077952.m_36122627());
            ((TraderMenu)inventoryMenu).m_86983831(c_24077952.m_17123263());
        }
    }

    @Override
    public void m_01069069(C_03940885 c_03940885) {
        PacketUtils.ensureOnSameThread(c_03940885, this, this.minecraft);
        this.f_12392039 = c_03940885.m_87144614();
        this.world.getChunkSource().m_49107435(c_03940885.m_87144614());
    }

    @Override
    public void m_15764923(C_20420733 c_20420733) {
        PacketUtils.ensureOnSameThread(c_20420733, this, this.minecraft);
        this.world.getChunkSource().m_04374037(c_20420733.m_95993948(), c_20420733.m_78957646());
    }

    @Override
    public void m_00518293(C_36919255 c_36919255) {
        PacketUtils.ensureOnSameThread(c_36919255, this, this.minecraft);
        this.minecraft
            .interactionManager
            .m_43434596(this.world, c_36919255.m_12668164(), c_36919255.m_01129226(), c_36919255.m_72475682(), c_36919255.m_24834544());
    }

    private void m_76577900(int i, int j, C_04050123 c_04050123, LightType lightType, int k, int l, Iterator<byte[]> iterator) {
        for (int m = 0; m < 18; m++) {
            int n = -1 + m;
            boolean bl = (k & 1 << m) != 0;
            boolean bl2 = (l & 1 << m) != 0;
            if (bl || bl2) {
                c_04050123.m_99490266(
                    lightType, SectionPos.of(i, n, j), bl ? new ChunkNibbleStorage((byte[])iterator.next().clone()) : new ChunkNibbleStorage()
                );
                this.world.m_34980464(i, n, j);
            }
        }
    }

    @Override
    public Connection getConnection() {
        return this.connection;
    }

    public Collection<PlayerInfo> getOnlinePlayers() {
        return this.onlinePlayers.values();
    }

    @Nullable
    public PlayerInfo getOnlinePlayer(UUID uUID) {
        return this.onlinePlayers.get(uUID);
    }

    @Nullable
    public PlayerInfo getOnlinePlayer(String string) {
        for (PlayerInfo playerInfo : this.onlinePlayers.values()) {
            if (playerInfo.getProfile().getName().equals(string)) {
                return playerInfo;
            }
        }

        return null;
    }

    public GameProfile getProfile() {
        return this.profile;
    }

    public ClientAdvancements getAdvancements() {
        return this.advancements;
    }

    public CommandDispatcher<SuggestionProvider> getCommands() {
        return this.commands;
    }

    public ClientWorld getWorld() {
        return this.world;
    }

    public TagManager getTags() {
        return this.tags;
    }

    public DebugQueryHandler getDebugQueryHandler() {
        return this.debugQueryHandler;
    }

    public UUID m_15838109() {
        return this.f_58553383;
    }
}

