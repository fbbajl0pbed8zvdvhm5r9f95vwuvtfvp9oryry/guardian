package net.minecraft.server.entity.living.player;

import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.datafixers.util.Either;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.OptionalInt;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.advancement.PlayerAdvancements;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.command.argument.AnchorArgument;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.EntityDamageSource;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.player.ChatVisibility;
import net.minecraft.entity.living.player.ItemCooldownManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.HorseMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.InventoryMenuListener;
import net.minecraft.inventory.menu.NamedMenuProvider;
import net.minecraft.inventory.slot.CraftingResultSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.NetworkSyncedItem;
import net.minecraft.item.WrittenBookItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientSettingsC2SPacket;
import net.minecraft.network.packet.s2c.play.AddPlayerS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.CameraS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.CloseInventoryMenuS2CPacket;
import net.minecraft.network.packet.s2c.play.DifficultyS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEventS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityRemoveStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.ForgetWorldChunkS2CPacket;
import net.minecraft.network.packet.s2c.play.GameEventS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuContentS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuDataS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuSlotContentS2CPacket;
import net.minecraft.network.packet.s2c.play.LookAtS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenInventoryMenuS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenSignEditorS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerCombatS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerHealthS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerXpS2CPacket;
import net.minecraft.network.packet.s2c.play.RemoveEntitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.ResourcePackS2CPacket;
import net.minecraft.network.packet.s2c.play.SoundEventS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.ServerPlayerInteractionManager;
import net.minecraft.server.crafting.ServerRecipeBook;
import net.minecraft.server.network.ServerItemCooldownManager;
import net.minecraft.server.network.handler.ServerPlayNetworkHandler;
import net.minecraft.server.stat.ServerPlayerStats;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import net.minecraft.tag.BlockTags;
import net.minecraft.text.Formatting;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.MessageType;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_24077952;
import net.minecraft.unmapped.C_64420968;
import net.minecraft.unmapped.C_75765617;
import net.minecraft.unmapped.C_95129113;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.Utils;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.SectionPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.WorldData;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.village.trade.TradeOffers;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerPlayerEntity extends PlayerEntity implements InventoryMenuListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private String language = "en_US";
    public ServerPlayNetworkHandler networkHandler;
    public final MinecraftServer server;
    public final ServerPlayerInteractionManager interactionManager;
    private final List<Integer> removedEntities = Lists.newLinkedList();
    private final PlayerAdvancements advancements;
    private final ServerPlayerStats stats;
    private float completeHealth = Float.MIN_VALUE;
    private int lastFoodScore = Integer.MIN_VALUE;
    private int lastAirScore = Integer.MIN_VALUE;
    private int lastArmorScore = Integer.MIN_VALUE;
    private int lastXpLevelScore = Integer.MIN_VALUE;
    private int lastXpScore = Integer.MIN_VALUE;
    private float lastHealth = -1.0E8F;
    private int lastHungerLevel = -99999999;
    private boolean wasHungry = true;
    private int lastSentXp = -99999999;
    private int spawnProtectionTicks = 60;
    private ChatVisibility chatVisibility;
    private boolean chatColors = true;
    private long lastActionTime = Utils.getTimeMillis();
    private Entity camera;
    private boolean inTeleportationState;
    private boolean seenCredits;
    private final ServerRecipeBook recipeBook;
    private Vec3d levitationStartPos;
    private int levitationStartTime;
    private boolean disconnected;
    @Nullable
    private Vec3d enteredNetherPos;
    private SectionPos f_93879033 = SectionPos.of(0, 0, 0);
    private int menuId;
    public boolean useItemCooldown;
    public int ping;
    public boolean leavingTheEnd;

    public ServerPlayerEntity(
        MinecraftServer minecraftServer, ServerWorld serverWorld, GameProfile gameProfile, ServerPlayerInteractionManager serverPlayerInteractionManager
    ) {
        super(serverWorld, gameProfile);
        serverPlayerInteractionManager.player = this;
        this.interactionManager = serverPlayerInteractionManager;
        this.server = minecraftServer;
        this.recipeBook = new ServerRecipeBook(minecraftServer.getCraftingManager());
        this.stats = minecraftServer.getPlayerManager().getStats(this);
        this.advancements = minecraftServer.getPlayerManager().getAdvancements(this);
        this.stepHeight = 1.0F;
        this.moveToSpawn(serverWorld);
    }

    private void moveToSpawn(ServerWorld serverWorld) {
        BlockPos blockPos = serverWorld.getSpawnPoint();
        if (serverWorld.dimension.hasSkyLight() && serverWorld.getData().getDefaultGameMode() != GameMode.ADVENTURE) {
            int i = Math.max(0, this.server.getSpawnRadius(serverWorld));
            int j = MathHelper.floor(serverWorld.getWorldBorder().getDistanceFrom(blockPos.getX(), blockPos.getZ()));
            if (j < i) {
                i = j;
            }

            if (j <= 1) {
                i = 1;
            }

            long l = i * 2 + 1;
            long m = l * l;
            int k = m > 2147483647L ? Integer.MAX_VALUE : (int)m;
            int n = this.calculateSpawnOffsetMultiplier(k);
            int o = new Random().nextInt(k);

            for (int p = 0; p < k; p++) {
                int q = (o + n * p) % k;
                int r = q % (i * 2 + 1);
                int s = q / (i * 2 + 1);
                BlockPos blockPos2 = serverWorld.getDimension().findValidSpawnPos(blockPos.getX() + r - i, blockPos.getZ() + s - i, false);
                if (blockPos2 != null) {
                    this.refreshPositionAndAngles(blockPos2, 0.0F, 0.0F);
                    if (serverWorld.m_96742420(this)) {
                        break;
                    }
                }
            }
        } else {
            this.refreshPositionAndAngles(blockPos, 0.0F, 0.0F);

            while (!serverWorld.m_96742420(this) && this.y < 255.0) {
                this.setPosition(this.x, this.y + 1.0, this.z);
            }
        }
    }

    private int calculateSpawnOffsetMultiplier(int i) {
        return i <= 16 ? i - 1 : 17;
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("playerGameType", 99)) {
            if (this.getServer().shouldForceGameMode()) {
                this.interactionManager.setGameMode(this.getServer().getDefaultGameMode());
            } else {
                this.interactionManager.setGameMode(GameMode.byId(nbtCompound.getInt("playerGameType")));
            }
        }

        if (nbtCompound.contains("enteredNetherPosition", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("enteredNetherPosition");
            this.enteredNetherPos = new Vec3d(nbtCompound2.getDouble("x"), nbtCompound2.getDouble("y"), nbtCompound2.getDouble("z"));
        }

        this.seenCredits = nbtCompound.getBoolean("seenCredits");
        if (nbtCompound.contains("recipeBook", 10)) {
            this.recipeBook.readNbt(nbtCompound.getCompound("recipeBook"));
        }

        if (this.isSleeping()) {
            this.stopSleeping();
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("playerGameType", this.interactionManager.getGameMode().getId());
        nbtCompound.putBoolean("seenCredits", this.seenCredits);
        if (this.enteredNetherPos != null) {
            NbtCompound nbtCompound2 = new NbtCompound();
            nbtCompound2.putDouble("x", this.enteredNetherPos.x);
            nbtCompound2.putDouble("y", this.enteredNetherPos.y);
            nbtCompound2.putDouble("z", this.enteredNetherPos.z);
            nbtCompound.put("enteredNetherPosition", nbtCompound2);
        }

        Entity entity = this.getVehicle();
        Entity entity2 = this.getMount();
        if (entity2 != null && entity != this && entity.hasPlayerRider()) {
            NbtCompound nbtCompound3 = new NbtCompound();
            NbtCompound nbtCompound4 = new NbtCompound();
            entity.writeNbtIfNotMount(nbtCompound4);
            nbtCompound3.putUuid("Attach", entity2.getUuid());
            nbtCompound3.put("Entity", nbtCompound4);
            nbtCompound.put("RootVehicle", nbtCompound3);
        }

        nbtCompound.put("recipeBook", this.recipeBook.toNbt());
    }

    public void setExperiencePoints(int i) {
        float f = this.getNextLevelExperience();
        float g = (f - 1.0F) / f;
        this.xpProgress = MathHelper.clamp(i / f, 0.0F, g);
        this.lastSentXp = -1;
    }

    public void setExperienceLevel(int i) {
        this.xpLevel = i;
        this.lastSentXp = -1;
    }

    @Override
    public void addXp(int i) {
        super.addXp(i);
        this.lastSentXp = -1;
    }

    @Override
    public void applyEnchantmentCosts(ItemStack itemStack, int i) {
        super.applyEnchantmentCosts(itemStack, i);
        this.lastSentXp = -1;
    }

    public void initMenu() {
        this.menu.addListener(this);
    }

    @Override
    public void endCombat() {
        super.endCombat();
        this.networkHandler.sendPacket(new PlayerCombatS2CPacket(this.getDamageTracker(), PlayerCombatS2CPacket.Event.ENTER_COMBAT));
    }

    @Override
    public void enterCombat() {
        super.enterCombat();
        this.networkHandler.sendPacket(new PlayerCombatS2CPacket(this.getDamageTracker(), PlayerCombatS2CPacket.Event.END_COMBAT));
    }

    @Override
    protected void onBlockCollision(BlockState blockState) {
        CriterionTriggers.ENTER_BLOCK.run(this, blockState);
    }

    @Override
    protected ItemCooldownManager createCooldownManager() {
        return new ServerItemCooldownManager(this);
    }

    @Override
    public void tick() {
        this.interactionManager.tick();
        this.spawnProtectionTicks--;
        if (this.invulnerableTimer > 0) {
            this.invulnerableTimer--;
        }

        this.menu.updateListeners();
        if (!this.world.isClient && !this.menu.isValid(this)) {
            this.closeMenu();
            this.menu = this.playerMenu;
        }

        while (!this.removedEntities.isEmpty()) {
            int i = Math.min(this.removedEntities.size(), Integer.MAX_VALUE);
            int[] is = new int[i];
            Iterator<Integer> iterator = this.removedEntities.iterator();
            int j = 0;

            while (iterator.hasNext() && j < i) {
                is[j++] = iterator.next();
                iterator.remove();
            }

            this.networkHandler.sendPacket(new RemoveEntitiesS2CPacket(is));
        }

        Entity entity = this.getCamera();
        if (entity != this) {
            if (entity.isAlive()) {
                this.updatePositionAndAngles(entity.x, entity.y, entity.z, entity.yaw, entity.pitch);
                this.getServerWorld().getChunkSource().m_03398161(this);
                if (this.isSneaking()) {
                    this.setCamera(this);
                }
            } else {
                this.setCamera(this);
            }
        }

        CriterionTriggers.TICK.run(this);
        if (this.levitationStartPos != null) {
            CriterionTriggers.LEVITATION.run(this, this.levitationStartPos, this.ticks - this.levitationStartTime);
        }

        this.advancements.tick(this);
    }

    public void tickPlayer() {
        try {
            if (!this.isSpectator() || this.world.isChunkLoaded(new BlockPos(this))) {
                super.tick();
            }

            for (int i = 0; i < this.inventory.getSize(); i++) {
                ItemStack itemStack = this.inventory.getItem(i);
                if (itemStack.getItem().isNetworkSynced()) {
                    Packet<?> packet = ((NetworkSyncedItem)itemStack.getItem()).getUpdatePacket(itemStack, this.world, this);
                    if (packet != null) {
                        this.networkHandler.sendPacket(packet);
                    }
                }
            }

            if (this.getHealth() != this.lastHealth
                || this.lastHungerLevel != this.hungerManager.getFoodLevel()
                || this.hungerManager.getSaturationLevel() == 0.0F != this.wasHungry) {
                this.networkHandler
                    .sendPacket(new PlayerHealthS2CPacket(this.getHealth(), this.hungerManager.getFoodLevel(), this.hungerManager.getSaturationLevel()));
                this.lastHealth = this.getHealth();
                this.lastHungerLevel = this.hungerManager.getFoodLevel();
                this.wasHungry = this.hungerManager.getSaturationLevel() == 0.0F;
            }

            if (this.getHealth() + this.getAbsorption() != this.completeHealth) {
                this.completeHealth = this.getHealth() + this.getAbsorption();
                this.updateScores(ScoreboardCriterion.HEALTH, MathHelper.ceil(this.completeHealth));
            }

            if (this.hungerManager.getFoodLevel() != this.lastFoodScore) {
                this.lastFoodScore = this.hungerManager.getFoodLevel();
                this.updateScores(ScoreboardCriterion.FOOD, MathHelper.ceil(this.lastFoodScore));
            }

            if (this.getBreath() != this.lastAirScore) {
                this.lastAirScore = this.getBreath();
                this.updateScores(ScoreboardCriterion.AIR, MathHelper.ceil(this.lastAirScore));
            }

            if (this.getArmorProtection() != this.lastArmorScore) {
                this.lastArmorScore = this.getArmorProtection();
                this.updateScores(ScoreboardCriterion.ARMOR, MathHelper.ceil(this.lastArmorScore));
            }

            if (this.xp != this.lastXpScore) {
                this.lastXpScore = this.xp;
                this.updateScores(ScoreboardCriterion.XP, MathHelper.ceil(this.lastXpScore));
            }

            if (this.xpLevel != this.lastXpLevelScore) {
                this.lastXpLevelScore = this.xpLevel;
                this.updateScores(ScoreboardCriterion.LEVEL, MathHelper.ceil(this.lastXpLevelScore));
            }

            if (this.xp != this.lastSentXp) {
                this.lastSentXp = this.xp;
                this.networkHandler.sendPacket(new PlayerXpS2CPacket(this.xpProgress, this.xp, this.xpLevel));
            }

            if (this.ticks % 20 == 0) {
                CriterionTriggers.LOCATION.run(this);
            }
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Ticking player");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Player being ticked");
            this.populateCrashReport(crashReportCategory);
            throw new CrashException(crashReport);
        }
    }

    private void updateScores(ScoreboardCriterion scoreboardCriterion, int i) {
        this.getScoreboard().forEachObjective(scoreboardCriterion, this.getScoreboardName(), scoreboardScore -> scoreboardScore.set(i));
    }

    @Override
    public void die(DamageSource damageSource) {
        boolean bl = this.world.getGameRules().getBoolean(GameRules.SHOW_DEATH_MESSAGES);
        if (bl) {
            Text text = this.getDamageTracker().getDeathMessage();
            this.networkHandler
                .sendPacket(
                    new PlayerCombatS2CPacket(this.getDamageTracker(), PlayerCombatS2CPacket.Event.ENTITY_DIED, text),
                    future -> {
                        if (!future.isSuccess()) {
                            int i = 256;
                            String string = text.getString(256);
                            Text text2 = new TranslatableText("death.attack.message_too_long", new LiteralText(string).setFormatting(Formatting.YELLOW));
                            Text text3 = new TranslatableText("death.attack.even_more_magic", this.getDisplayName())
                                .withStyle(style -> style.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, text2)));
                            this.networkHandler.sendPacket(new PlayerCombatS2CPacket(this.getDamageTracker(), PlayerCombatS2CPacket.Event.ENTITY_DIED, text3));
                        }
                    }
                );
            AbstractTeam abstractTeam = this.getTeam();
            if (abstractTeam == null || abstractTeam.getDeathMessageVisibility() == AbstractTeam.Visibility.ALWAYS) {
                this.server.getPlayerManager().sendSystemMessage(text);
            } else if (abstractTeam.getDeathMessageVisibility() == AbstractTeam.Visibility.HIDE_FOR_OTHER_TEAMS) {
                this.server.getPlayerManager().sendMessageToTeamMembers(this, text);
            } else if (abstractTeam.getDeathMessageVisibility() == AbstractTeam.Visibility.HIDE_FOR_OWN_TEAM) {
                this.server.getPlayerManager().sendMessageToNonTeamMembers(this, text);
            }
        } else {
            this.networkHandler.sendPacket(new PlayerCombatS2CPacket(this.getDamageTracker(), PlayerCombatS2CPacket.Event.ENTITY_DIED));
        }

        this.dropShoulderEntities();
        if (!this.isSpectator()) {
            this.m_72373583(damageSource);
        }

        this.getScoreboard().forEachObjective(ScoreboardCriterion.DEATH_COUNT, this.getScoreboardName(), ScoreboardScore::increment);
        LivingEntity livingEntity = this.getLastAttacker();
        if (livingEntity != null) {
            this.incrementStat(Stats.KILLED_BY.get(livingEntity.getType()));
            livingEntity.takeKillScore(this, this.score, damageSource);
            if (!this.world.isClient && livingEntity instanceof WitherEntity) {
                boolean bl2 = false;
                if (this.world.getGameRules().getBoolean(GameRules.MOB_GRIEFING)) {
                    BlockPos blockPos = new BlockPos(this.x, this.y, this.z);
                    BlockState blockState = Blocks.WITHER_ROSE.defaultState();
                    if (this.world.getBlockState(blockPos).isAir() && blockState.canSurvive(this.world, blockPos)) {
                        this.world.setBlockState(blockPos, blockState, 3);
                        bl2 = true;
                    }
                }

                if (!bl2) {
                    ItemEntity itemEntity = new ItemEntity(this.world, this.x, this.y, this.z, new ItemStack(Items.WITHER_ROSE));
                    this.world.addEntity(itemEntity);
                }
            }
        }

        this.incrementStat(Stats.DEATHS);
        this.clearStat(Stats.CUSTOM.get(Stats.TIME_SINCE_DEATH));
        this.clearStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
        this.extinguish();
        this.setFlag(0, false);
        this.getDamageTracker().resetStatus();
    }

    @Override
    public void takeKillScore(Entity entity, int i, DamageSource damageSource) {
        if (entity != this) {
            super.takeKillScore(entity, i, damageSource);
            this.addToScore(i);
            String string = this.getScoreboardName();
            String string2 = entity.getScoreboardName();
            this.getScoreboard().forEachObjective(ScoreboardCriterion.TOTAL_KILL_COUNT, string, ScoreboardScore::increment);
            if (entity instanceof PlayerEntity) {
                this.incrementStat(Stats.PLAYERS_KILLED);
                this.getScoreboard().forEachObjective(ScoreboardCriterion.PLAYER_KILL_COUNT, string, ScoreboardScore::increment);
            } else {
                this.incrementStat(Stats.MOBS_KILLED);
            }

            this.updateScoreboardScore(string, string2, ScoreboardCriterion.TEAM_KILL_BY_COLOR);
            this.updateScoreboardScore(string2, string, ScoreboardCriterion.KILLED_BY_TEAM_BY_COLOR);
            CriterionTriggers.PLAYER_KILLED_ENTITY.run(this, entity, damageSource);
        }
    }

    private void updateScoreboardScore(String string, String string2, ScoreboardCriterion[] scoreboardCriterions) {
        Team team = this.getScoreboard().getTeamOfMember(string2);
        if (team != null) {
            int i = team.getColor().getId();
            if (i >= 0 && i < scoreboardCriterions.length) {
                this.getScoreboard().forEachObjective(scoreboardCriterions[i], string, ScoreboardScore::increment);
            }
        }
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        boolean bl = this.server.isDedicated() && this.canPvp() && "fall".equals(damageSource.name);
        if (!bl && this.spawnProtectionTicks > 0 && damageSource != DamageSource.OUT_OF_WORLD) {
            return false;
        }

        if (damageSource instanceof EntityDamageSource) {
            Entity entity = damageSource.getAttacker();
            if (entity instanceof PlayerEntity && !this.canAttack((PlayerEntity)entity)) {
                return false;
            }

            if (entity instanceof AbstractArrowEntity) {
                AbstractArrowEntity abstractArrowEntity = (AbstractArrowEntity)entity;
                Entity entity2 = abstractArrowEntity.getEntity();
                if (entity2 instanceof PlayerEntity && !this.canAttack((PlayerEntity)entity2)) {
                    return false;
                }
            }
        }

        return super.takeDamage(damageSource, f);
    }

    @Override
    public boolean canAttack(PlayerEntity playerEntity) {
        return !this.canPvp() ? false : super.canAttack(playerEntity);
    }

    private boolean canPvp() {
        return this.server.isPvpEnabled();
    }

    @Nullable
    @Override
    public Entity changeDimension(DimensionType dimensionType) {
        this.inTeleportationState = true;
        DimensionType dimensionType2 = this.dimension;
        if (dimensionType2 == DimensionType.THE_END && dimensionType == DimensionType.OVERWORLD) {
            this.m_98350750();
            this.getServerWorld().m_84329225(this);
            if (!this.leavingTheEnd) {
                this.leavingTheEnd = true;
                this.networkHandler.sendPacket(new GameEventS2CPacket(4, this.seenCredits ? 0.0F : 1.0F));
                this.seenCredits = true;
            }

            return this;
        } else {
            ServerWorld serverWorld = this.server.getWorld(dimensionType2);
            this.dimension = dimensionType;
            ServerWorld serverWorld2 = this.server.getWorld(dimensionType);
            WorldData worldData = this.world.getData();
            this.networkHandler.sendPacket(new PlayerRespawnS2CPacket(dimensionType, worldData.getGeneratorType(), this.interactionManager.getGameMode()));
            this.networkHandler.sendPacket(new DifficultyS2CPacket(worldData.getDifficulty(), worldData.isDifficultyLocked()));
            PlayerManager playerManager = this.server.getPlayerManager();
            playerManager.updatePermissions(this);
            serverWorld.m_84329225(this);
            this.removed = false;
            double d = this.x;
            double e = this.y;
            double f = this.z;
            float g = this.pitch;
            float h = this.yaw;
            double i = 8.0;
            float j = h;
            serverWorld.m_29372137().push("moving");
            if (dimensionType2 == DimensionType.OVERWORLD && dimensionType == DimensionType.NETHER) {
                this.enteredNetherPos = new Vec3d(this.x, this.y, this.z);
                d /= 8.0;
                f /= 8.0;
            } else if (dimensionType2 == DimensionType.NETHER && dimensionType == DimensionType.OVERWORLD) {
                d *= 8.0;
                f *= 8.0;
            } else if (dimensionType2 == DimensionType.OVERWORLD && dimensionType == DimensionType.THE_END) {
                BlockPos blockPos = serverWorld2.getForcedSpawnPoint();
                d = blockPos.getX();
                e = blockPos.getY();
                f = blockPos.getZ();
                h = 90.0F;
                g = 0.0F;
            }

            this.setPositionAndAngles(d, e, f, h, g);
            serverWorld.m_29372137().pop();
            serverWorld.m_29372137().push("placing");
            double k = Math.min(-2.9999872E7, serverWorld2.getWorldBorder().getMinX() + 16.0);
            double l = Math.min(-2.9999872E7, serverWorld2.getWorldBorder().getMinZ() + 16.0);
            double m = Math.min(2.9999872E7, serverWorld2.getWorldBorder().getMaxX() - 16.0);
            double n = Math.min(2.9999872E7, serverWorld2.getWorldBorder().getMaxZ() - 16.0);
            d = MathHelper.clamp(d, k, m);
            f = MathHelper.clamp(f, l, n);
            this.setPositionAndAngles(d, e, f, h, g);
            if (dimensionType == DimensionType.THE_END) {
                int o = MathHelper.floor(this.x);
                int p = MathHelper.floor(this.y) - 1;
                int q = MathHelper.floor(this.z);
                int r = 1;
                int s = 0;

                for (int t = -2; t <= 2; t++) {
                    for (int u = -2; u <= 2; u++) {
                        for (int v = -1; v < 3; v++) {
                            int w = o + u * 1 + t * 0;
                            int x = p + v;
                            int y = q + u * 0 - t * 1;
                            boolean bl = v < 0;
                            serverWorld2.setBlockState(new BlockPos(w, x, y), bl ? Blocks.OBSIDIAN.defaultState() : Blocks.AIR.defaultState());
                        }
                    }
                }

                this.setPositionAndAngles(o, p, q, h, 0.0F);
                this.m_28162558(Vec3d.ZERO);
            } else if (!serverWorld2.getPortalForcer().findNetherPortal(this, j)) {
                serverWorld2.getPortalForcer().generateNetherPortal(this);
                serverWorld2.getPortalForcer().findNetherPortal(this, j);
            }

            serverWorld.m_29372137().pop();
            this.setWorld(serverWorld2);
            serverWorld2.m_27906731(this);
            this.m_16641839(serverWorld);
            this.networkHandler.teleport(this.x, this.y, this.z, h, g);
            this.interactionManager.setWorld(serverWorld2);
            this.networkHandler.sendPacket(new PlayerAbilitiesS2CPacket(this.abilities));
            playerManager.sendWorldInfo(this, serverWorld2);
            playerManager.sendPlayerInfo(this);

            for (StatusEffectInstance statusEffectInstance : this.getStatusEffects()) {
                this.networkHandler.sendPacket(new EntityStatusEffectS2CPacket(this.getNetworkId(), statusEffectInstance));
            }

            this.networkHandler.sendPacket(new WorldEventS2CPacket(1032, BlockPos.ORIGIN, 0, false));
            this.lastSentXp = -1;
            this.lastHealth = -1.0F;
            this.lastHungerLevel = -1;
            return this;
        }
    }

    private void m_16641839(ServerWorld serverWorld) {
        DimensionType dimensionType = serverWorld.dimension.getType();
        DimensionType dimensionType2 = this.world.dimension.getType();
        CriterionTriggers.CHANGED_DIMENSION.run(this, dimensionType, dimensionType2);
        if (dimensionType == DimensionType.NETHER && dimensionType2 == DimensionType.OVERWORLD && this.enteredNetherPos != null) {
            CriterionTriggers.NETHER_TRAVEL.run(this, this.enteredNetherPos);
        }

        if (dimensionType2 != DimensionType.NETHER) {
            this.enteredNetherPos = null;
        }
    }

    @Override
    public boolean broadcastTo(ServerPlayerEntity serverPlayerEntity) {
        if (serverPlayerEntity.isSpectator()) {
            return this.getCamera() == this;
        } else {
            return this.isSpectator() ? false : super.broadcastTo(serverPlayerEntity);
        }
    }

    private void updateBlockEntity(BlockEntity blockEntity) {
        if (blockEntity != null) {
            BlockEntityUpdateS2CPacket blockEntityUpdateS2CPacket = blockEntity.createUpdatePacket();
            if (blockEntityUpdateS2CPacket != null) {
                this.networkHandler.sendPacket(blockEntityUpdateS2CPacket);
            }
        }
    }

    @Override
    public void sendPickup(Entity entity, int i) {
        super.sendPickup(entity, i);
        this.menu.updateListeners();
    }

    @Override
    public Either<PlayerEntity.SleepAllowedStatus, C_75765617> trySleep(BlockPos blockPos) {
        return super.trySleep(blockPos).ifRight(c_75765617 -> {
            this.incrementStat(Stats.SLEEP_IN_BED);
            CriterionTriggers.SLEPT_IN_BED.run(this);
        });
    }

    @Override
    public void wakeUp(boolean bl, boolean bl2, boolean bl3) {
        if (this.isSleeping()) {
            this.getServerWorld().getChunkSource().m_74378524(this, new EntityAnimationS2CPacket(this, 2));
        }

        super.wakeUp(bl, bl2, bl3);
        if (this.networkHandler != null) {
            this.networkHandler.teleport(this.x, this.y, this.z, this.yaw, this.pitch);
        }
    }

    @Override
    public boolean startRiding(Entity entity, boolean bl) {
        Entity entity2 = this.getMount();
        if (!super.startRiding(entity, bl)) {
            return false;
        }

        Entity entity3 = this.getMount();
        if (entity3 != entity2 && this.networkHandler != null) {
            this.networkHandler.teleport(this.x, this.y, this.z, this.yaw, this.pitch);
        }

        return true;
    }

    @Override
    public void stopRiding() {
        Entity entity = this.getMount();
        super.stopRiding();
        Entity entity2 = this.getMount();
        if (entity2 != entity && this.networkHandler != null) {
            this.networkHandler.teleport(this.x, this.y, this.z, this.yaw, this.pitch);
        }
    }

    @Override
    public boolean isInvulnerable(DamageSource damageSource) {
        return super.isInvulnerable(damageSource) || this.isInTeleportationState() || this.abilities.invulnerable && damageSource == DamageSource.WITHER;
    }

    @Override
    protected void checkFallDamage(double d, boolean bl, BlockState blockState, BlockPos blockPos) {
    }

    @Override
    protected void applyMovementEffects(BlockPos blockPos) {
        if (!this.isSpectator()) {
            super.applyMovementEffects(blockPos);
        }
    }

    public void handleFall(double d, boolean bl) {
        int i = MathHelper.floor(this.x);
        int j = MathHelper.floor(this.y - 0.2F);
        int k = MathHelper.floor(this.z);
        BlockPos blockPos = new BlockPos(i, j, k);
        if (this.world.isChunkLoaded(blockPos)) {
            BlockState blockState = this.world.getBlockState(blockPos);
            if (blockState.isAir()) {
                BlockPos blockPos2 = blockPos.down();
                BlockState blockState2 = this.world.getBlockState(blockPos2);
                Block block = blockState2.getBlock();
                if (block.is(BlockTags.FENCES) || block.is(BlockTags.WALLS) || block instanceof FenceGateBlock) {
                    blockPos = blockPos2;
                    blockState = blockState2;
                }
            }

            super.checkFallDamage(d, bl, blockState, blockPos);
        }
    }

    @Override
    public void openSignEditor(SignBlockEntity signBlockEntity) {
        signBlockEntity.setPlayer(this);
        this.networkHandler.sendPacket(new OpenSignEditorS2CPacket(signBlockEntity.getPos()));
    }

    private void incrementSyncId() {
        this.menuId = this.menuId % 100 + 1;
    }

    @Override
    public OptionalInt m_82890790(@Nullable NamedMenuProvider namedMenuProvider) {
        if (namedMenuProvider == null) {
            return OptionalInt.empty();
        }

        if (this.menu != this.playerMenu) {
            this.closeMenu();
        }

        this.incrementSyncId();
        InventoryMenu inventoryMenu = namedMenuProvider.m_74002254(this.menuId, this.inventory, this);
        if (inventoryMenu == null) {
            if (this.isSpectator()) {
                this.addMessage(new TranslatableText("container.spectatorCantOpen").setFormatting(Formatting.RED), true);
            }

            return OptionalInt.empty();
        } else {
            this.networkHandler.sendPacket(new C_64420968(inventoryMenu.networkId, inventoryMenu.m_20734866(), namedMenuProvider.getDisplayName()));
            inventoryMenu.addListener(this);
            this.menu = inventoryMenu;
            return OptionalInt.of(this.menuId);
        }
    }

    @Override
    public void m_71098426(int i, TradeOffers tradeOffers, int j, int k, boolean bl, boolean bl2) {
        this.networkHandler.sendPacket(new C_24077952(i, tradeOffers, j, k, bl, bl2));
    }

    @Override
    public void openHorseMenu(HorseBaseEntity horseBaseEntity, Inventory inventory) {
        if (this.menu != this.playerMenu) {
            this.closeMenu();
        }

        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenInventoryMenuS2CPacket(this.menuId, inventory.getSize(), horseBaseEntity.getNetworkId()));
        this.menu = new HorseMenu(this.menuId, this.inventory, inventory, horseBaseEntity);
        this.menu.addListener(this);
    }

    @Override
    public void openEditBookScreen(ItemStack itemStack, InteractionHand interactionHand) {
        Item item = itemStack.getItem();
        if (item == Items.WRITTEN_BOOK) {
            if (WrittenBookItem.resolvePages(itemStack, this.createCommandSourceStack(), this)) {
                this.menu.updateListeners();
            }

            this.networkHandler.sendPacket(new C_95129113(interactionHand));
        }
    }

    @Override
    public void openCommandBlockMenu(CommandBlockBlockEntity commandBlockBlockEntity) {
        commandBlockBlockEntity.setSynced(true);
        this.updateBlockEntity(commandBlockBlockEntity);
    }

    @Override
    public void onSlotChanged(InventoryMenu inventoryMenu, int i, ItemStack itemStack) {
        if (!(inventoryMenu.getSlot(i) instanceof CraftingResultSlot)) {
            if (inventoryMenu == this.playerMenu) {
                CriterionTriggers.INVENTORY_CHANGED.run(this, this.inventory);
            }

            if (!this.useItemCooldown) {
                this.networkHandler.sendPacket(new InventoryMenuSlotContentS2CPacket(inventoryMenu.networkId, i, itemStack));
            }
        }
    }

    public void setMenu(InventoryMenu inventoryMenu) {
        this.onMenuChanged(inventoryMenu, inventoryMenu.getItems());
    }

    @Override
    public void onMenuChanged(InventoryMenu inventoryMenu, DefaultedList<ItemStack> defaultedList) {
        this.networkHandler.sendPacket(new InventoryMenuContentS2CPacket(inventoryMenu.networkId, defaultedList));
        this.networkHandler.sendPacket(new InventoryMenuSlotContentS2CPacket(-1, -1, this.inventory.getCursorItem()));
    }

    @Override
    public void onDataChanged(InventoryMenu inventoryMenu, int i, int j) {
        this.networkHandler.sendPacket(new InventoryMenuDataS2CPacket(inventoryMenu.networkId, i, j));
    }

    @Override
    public void closeMenu() {
        this.networkHandler.sendPacket(new CloseInventoryMenuS2CPacket(this.menu.networkId));
        this.doCloseMenu();
    }

    public void use() {
        if (!this.useItemCooldown) {
            this.networkHandler.sendPacket(new InventoryMenuSlotContentS2CPacket(-1, -1, this.inventory.getCursorItem()));
        }
    }

    public void doCloseMenu() {
        this.menu.close(this);
        this.menu = this.playerMenu;
    }

    public void setPlayerInput(float f, float g, boolean bl, boolean bl2) {
        if (this.isRiding()) {
            if (f >= -1.0F && f <= 1.0F) {
                this.sidewaysSpeed = f;
            }

            if (g >= -1.0F && g <= 1.0F) {
                this.forwardSpeed = g;
            }

            this.jumping = bl;
            this.setSneaking(bl2);
        }
    }

    @Override
    public void incrementStat(Stat<?> stat, int i) {
        this.stats.increment(this, stat, i);
        this.getScoreboard().forEachObjective(stat, this.getScoreboardName(), scoreboardScore -> scoreboardScore.increase(i));
    }

    @Override
    public void clearStat(Stat<?> stat) {
        this.stats.set(this, stat, 0);
        this.getScoreboard().forEachObjective(stat, this.getScoreboardName(), ScoreboardScore::clearScore);
    }

    @Override
    public int unlockRecipes(Collection<Recipe<?>> collection) {
        return this.recipeBook.addRecipes(collection, this);
    }

    @Override
    public void unlockRecipes(Identifier[] identifiers) {
        List<Recipe<?>> list = Lists.newArrayList();

        for (Identifier identifier : identifiers) {
            this.server.getCraftingManager().getRecipe(identifier).ifPresent(list::add);
        }

        this.unlockRecipes(list);
    }

    @Override
    public int lockRecipes(Collection<Recipe<?>> collection) {
        return this.recipeBook.removeRecipes(collection, this);
    }

    @Override
    public void increaseXp(int i) {
        super.increaseXp(i);
        this.lastSentXp = -1;
    }

    public void onDisconnect() {
        this.disconnected = true;
        this.yeetPassengers();
        if (this.isSleeping()) {
            this.wakeUp(true, false, false);
        }
    }

    public boolean isDisconnected() {
        return this.disconnected;
    }

    public void markHealthDirty() {
        this.lastHealth = -1.0E8F;
    }

    @Override
    public void addMessage(Text text, boolean bl) {
        this.networkHandler.sendPacket(new ChatMessageS2CPacket(text, bl ? MessageType.GAME_INFO : MessageType.CHAT));
    }

    @Override
    protected void consumeItem() {
        if (!this.itemInUse.isEmpty() && this.isUsingItem()) {
            this.networkHandler.sendPacket(new EntityEventS2CPacket(this, (byte)9));
            super.consumeItem();
        }
    }

    @Override
    public void lookAt(AnchorArgument.Anchor anchor, Vec3d vec3d) {
        super.lookAt(anchor, vec3d);
        this.networkHandler.sendPacket(new LookAtS2CPacket(anchor, vec3d.x, vec3d.y, vec3d.z));
    }

    public void lookAtEntity(AnchorArgument.Anchor anchor, Entity entity, AnchorArgument.Anchor anchor2) {
        Vec3d vec3d = anchor2.apply(entity);
        super.lookAt(anchor, vec3d);
        this.networkHandler.sendPacket(new LookAtS2CPacket(anchor, entity, anchor2));
    }

    public void copyFrom(ServerPlayerEntity serverPlayerEntity, boolean bl) {
        if (bl) {
            this.inventory.copy(serverPlayerEntity.inventory);
            this.setHealth(serverPlayerEntity.getHealth());
            this.hungerManager = serverPlayerEntity.hungerManager;
            this.xpLevel = serverPlayerEntity.xpLevel;
            this.xp = serverPlayerEntity.xp;
            this.xpProgress = serverPlayerEntity.xpProgress;
            this.setScore(serverPlayerEntity.getScore());
            this.lastPortalPos = serverPlayerEntity.lastPortalPos;
            this.lastPortalOffset = serverPlayerEntity.lastPortalOffset;
            this.lastPortalFacing = serverPlayerEntity.lastPortalFacing;
        } else if (this.world.getGameRules().getBoolean(GameRules.KEEP_INVENTORY) || serverPlayerEntity.isSpectator()) {
            this.inventory.copy(serverPlayerEntity.inventory);
            this.xpLevel = serverPlayerEntity.xpLevel;
            this.xp = serverPlayerEntity.xp;
            this.xpProgress = serverPlayerEntity.xpProgress;
            this.setScore(serverPlayerEntity.getScore());
        }

        this.enchantmentTableSeed = serverPlayerEntity.enchantmentTableSeed;
        this.enderchest = serverPlayerEntity.enderchest;
        this.getSyncedData().set(MODEL_PARTS, serverPlayerEntity.getSyncedData().get(MODEL_PARTS));
        this.lastSentXp = -1;
        this.lastHealth = -1.0F;
        this.lastHungerLevel = -1;
        this.recipeBook.copyFrom(serverPlayerEntity.recipeBook);
        this.removedEntities.addAll(serverPlayerEntity.removedEntities);
        this.seenCredits = serverPlayerEntity.seenCredits;
        this.enteredNetherPos = serverPlayerEntity.enteredNetherPos;
        this.setLeftShoulderData(serverPlayerEntity.getLeftShoulderData());
        this.setRightShoulderData(serverPlayerEntity.getRightShoulderData());
    }

    @Override
    protected void onStatusEffectApplied(StatusEffectInstance statusEffectInstance) {
        super.onStatusEffectApplied(statusEffectInstance);
        this.networkHandler.sendPacket(new EntityStatusEffectS2CPacket(this.getNetworkId(), statusEffectInstance));
        if (statusEffectInstance.getEffect() == StatusEffects.LEVITATION) {
            this.levitationStartTime = this.ticks;
            this.levitationStartPos = new Vec3d(this.x, this.y, this.z);
        }

        CriterionTriggers.EFFECTS_CHANGED.run(this);
    }

    @Override
    protected void onStatusEffectUpgraded(StatusEffectInstance statusEffectInstance, boolean bl) {
        super.onStatusEffectUpgraded(statusEffectInstance, bl);
        this.networkHandler.sendPacket(new EntityStatusEffectS2CPacket(this.getNetworkId(), statusEffectInstance));
        CriterionTriggers.EFFECTS_CHANGED.run(this);
    }

    @Override
    protected void onStatusEffectRemoved(StatusEffectInstance statusEffectInstance) {
        super.onStatusEffectRemoved(statusEffectInstance);
        this.networkHandler.sendPacket(new EntityRemoveStatusEffectS2CPacket(this.getNetworkId(), statusEffectInstance.getEffect()));
        if (statusEffectInstance.getEffect() == StatusEffects.LEVITATION) {
            this.levitationStartPos = null;
        }

        CriterionTriggers.EFFECTS_CHANGED.run(this);
    }

    @Override
    public void teleport(double d, double e, double f) {
        this.networkHandler.teleport(d, e, f, this.yaw, this.pitch);
    }

    @Override
    public void addCritParticles(Entity entity) {
        this.getServerWorld().getChunkSource().m_74378524(this, new EntityAnimationS2CPacket(entity, 4));
    }

    @Override
    public void addEnchantedCritParticles(Entity entity) {
        this.getServerWorld().getChunkSource().m_74378524(this, new EntityAnimationS2CPacket(entity, 5));
    }

    @Override
    public void syncAbilities() {
        if (this.networkHandler != null) {
            this.networkHandler.sendPacket(new PlayerAbilitiesS2CPacket(this.abilities));
            this.updateVisibility();
        }
    }

    public ServerWorld getServerWorld() {
        return (ServerWorld)this.world;
    }

    @Override
    public void setGameMode(GameMode gameMode) {
        this.interactionManager.setGameMode(gameMode);
        this.networkHandler.sendPacket(new GameEventS2CPacket(3, gameMode.getId()));
        if (gameMode == GameMode.SPECTATOR) {
            this.dropShoulderEntities();
            this.stopRiding();
        } else {
            this.setCamera(this);
        }

        this.syncAbilities();
        this.markEffects();
    }

    @Override
    public boolean isSpectator() {
        return this.interactionManager.getGameMode() == GameMode.SPECTATOR;
    }

    @Override
    public boolean isCreative() {
        return this.interactionManager.getGameMode() == GameMode.CREATIVE;
    }

    @Override
    public void sendMessage(Text text) {
        this.sendMessageToClient(text, MessageType.SYSTEM);
    }

    public void sendMessageToClient(Text text, MessageType messageType) {
        this.networkHandler
            .sendPacket(
                new ChatMessageS2CPacket(text, messageType),
                future -> {
                    if (!future.isSuccess() && (messageType == MessageType.GAME_INFO || messageType == MessageType.SYSTEM)) {
                        int i = 256;
                        String string = text.getString(256);
                        Text text2 = new LiteralText(string).setFormatting(Formatting.YELLOW);
                        this.networkHandler
                            .sendPacket(
                                new ChatMessageS2CPacket(
                                    new TranslatableText("multiplayer.message_not_delivered", text2).setFormatting(Formatting.RED), MessageType.SYSTEM
                                )
                            );
                    }
                }
            );
    }

    public String getIp() {
        String string = this.networkHandler.connection.getAddress().toString();
        string = string.substring(string.indexOf("/") + 1);
        return string.substring(0, string.indexOf(":"));
    }

    public void updateSettings(ClientSettingsC2SPacket clientSettingsC2SPacket) {
        this.language = clientSettingsC2SPacket.getLanguage();
        this.chatVisibility = clientSettingsC2SPacket.getChatVisibility();
        this.chatColors = clientSettingsC2SPacket.getChatColors();
        this.getSyncedData().set(MODEL_PARTS, (byte)clientSettingsC2SPacket.getModelParts());
        this.getSyncedData().set(MAIN_ARM, (byte)(clientSettingsC2SPacket.getMainArm() == Arm.LEFT ? 0 : 1));
    }

    public ChatVisibility getChatVisibility() {
        return this.chatVisibility;
    }

    public void sendResourcePack(String string, String string2) {
        this.networkHandler.sendPacket(new ResourcePackS2CPacket(string, string2));
    }

    @Override
    protected int getPermissions() {
        return this.server.getPermissions(this.getGameProfile());
    }

    public void updateLastActionTime() {
        this.lastActionTime = Utils.getTimeMillis();
    }

    public ServerPlayerStats getStats() {
        return this.stats;
    }

    public ServerRecipeBook getRecipeBook() {
        return this.recipeBook;
    }

    public void sendRemoveEntity(Entity entity) {
        if (entity instanceof PlayerEntity) {
            this.networkHandler.sendPacket(new RemoveEntitiesS2CPacket(entity.getNetworkId()));
        } else {
            this.removedEntities.add(entity.getNetworkId());
        }
    }

    public void cancelRemoveEntity(Entity entity) {
        this.removedEntities.remove(Integer.valueOf(entity.getNetworkId()));
    }

    @Override
    protected void updateVisibility() {
        if (this.isSpectator()) {
            this.clearEffectParticles();
            this.setInvisible(true);
        } else {
            super.updateVisibility();
        }
    }

    public Entity getCamera() {
        return this.camera == null ? this : this.camera;
    }

    public void setCamera(Entity entity) {
        Entity entity2 = this.getCamera();
        this.camera = entity == null ? this : entity;
        if (entity2 != this.camera) {
            this.networkHandler.sendPacket(new CameraS2CPacket(this.camera));
            this.teleport(this.camera.x, this.camera.y, this.camera.z);
        }
    }

    @Override
    protected void tickPortalCooldown() {
        if (this.portalCooldown > 0 && !this.inTeleportationState) {
            this.portalCooldown--;
        }
    }

    @Override
    public void attack(Entity entity) {
        if (this.interactionManager.getGameMode() == GameMode.SPECTATOR) {
            this.setCamera(entity);
        } else {
            super.attack(entity);
        }
    }

    public long getLastActionTime() {
        return this.lastActionTime;
    }

    @Nullable
    public Text getPlayerListName() {
        return null;
    }

    @Override
    public void swingArm(InteractionHand interactionHand) {
        super.swingArm(interactionHand);
        this.resetLastAttackedTicks();
    }

    public boolean isInTeleportationState() {
        return this.inTeleportationState;
    }

    public void onTeleportationDone() {
        this.inTeleportationState = false;
    }

    public void setFlying() {
        this.setFlag(7, true);
    }

    public void clearFlying() {
        this.setFlag(7, true);
        this.setFlag(7, false);
    }

    public PlayerAdvancements getAdvancements() {
        return this.advancements;
    }

    public void teleport(ServerWorld serverWorld, double d, double e, double f, float g, float h) {
        this.setCamera(this);
        this.stopRiding();
        if (serverWorld == this.world) {
            this.networkHandler.teleport(d, e, f, g, h);
        } else {
            ServerWorld serverWorld2 = this.getServerWorld();
            this.dimension = serverWorld.dimension.getType();
            WorldData worldData = serverWorld.getData();
            this.networkHandler.sendPacket(new PlayerRespawnS2CPacket(this.dimension, worldData.getGeneratorType(), this.interactionManager.getGameMode()));
            this.networkHandler.sendPacket(new DifficultyS2CPacket(worldData.getDifficulty(), worldData.isDifficultyLocked()));
            this.server.getPlayerManager().updatePermissions(this);
            serverWorld2.m_84329225(this);
            this.removed = false;
            this.setPositionAndAngles(d, e, f, g, h);
            this.setWorld(serverWorld);
            serverWorld.m_26606299(this);
            this.m_16641839(serverWorld2);
            this.networkHandler.teleport(d, e, f, g, h);
            this.interactionManager.setWorld(serverWorld);
            this.server.getPlayerManager().sendWorldInfo(this, serverWorld);
            this.server.getPlayerManager().sendPlayerInfo(this);
        }
    }

    public void m_93900877(ChunkPos chunkPos, Packet<?> packet, Packet<?> packet2) {
        this.networkHandler.sendPacket(packet2);
        this.networkHandler.sendPacket(packet);
    }

    public void m_84085736(ChunkPos chunkPos) {
        this.networkHandler.sendPacket(new ForgetWorldChunkS2CPacket(chunkPos.x, chunkPos.z));
    }

    public SectionPos m_36445792() {
        return this.f_93879033;
    }

    public void m_68165893(SectionPos sectionPos) {
        this.f_93879033 = sectionPos;
    }

    @Override
    public void m_02744415(SoundEvent soundEvent, SoundCategory soundCategory, float f, float g) {
        this.networkHandler.sendPacket(new SoundEventS2CPacket(soundEvent, soundCategory, this.x, this.y, this.z, f, g));
    }

    @Override
    public Packet<?> m_00781305() {
        return new AddPlayerS2CPacket(this);
    }

    @Override
    public ItemEntity dropItem(ItemStack itemStack, boolean bl, boolean bl2) {
        ItemEntity itemEntity = super.dropItem(itemStack, bl, bl2);
        if (itemEntity == null) {
            return null;
        }

        this.world.addEntity(itemEntity);
        ItemStack itemStack2 = itemEntity.getItem();
        if (bl2) {
            if (!itemStack2.isEmpty()) {
                this.incrementStat(Stats.DROPPED.get(itemStack2.getItem()), itemStack.getSize());
            }

            this.incrementStat(Stats.DROPS);
        }

        return itemEntity;
    }
}

