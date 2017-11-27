package net.minecraft.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.IdRegistry;
import net.minecraft.util.registry.MappedRegistry;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class Item {
    public static final IdRegistry<Identifier, Item> REGISTRY = new IdRegistry<>();
    private static final Map<Block, Item> BLOCK_ITEMS = Maps.newHashMap();
    private static final ItemProperty DAMAGED = new ItemProperty() {
        @Environment(EnvType.CLIENT)
        @Override
        public float apply(ItemStack itemStack, @Nullable World world, @Nullable LivingEntity livingEntity) {
            return itemStack.isDamaged() ? 1.0F : 0.0F;
        }
    };
    private static final ItemProperty DAMAGE = new ItemProperty() {
        @Environment(EnvType.CLIENT)
        @Override
        public float apply(ItemStack itemStack, @Nullable World world, @Nullable LivingEntity livingEntity) {
            return MathHelper.clamp((float)itemStack.getDamage() / itemStack.getMaxDamage(), 0.0F, 1.0F);
        }
    };
    private static final ItemProperty LEFTHANDED = new ItemProperty() {
        @Environment(EnvType.CLIENT)
        @Override
        public float apply(ItemStack itemStack, @Nullable World world, @Nullable LivingEntity livingEntity) {
            return livingEntity != null && livingEntity.getMainArm() != Arm.RIGHT ? 1.0F : 0.0F;
        }
    };
    private static final ItemProperty COOLDOWN = new ItemProperty() {
        @Environment(EnvType.CLIENT)
        @Override
        public float apply(ItemStack itemStack, @Nullable World world, @Nullable LivingEntity livingEntity) {
            return livingEntity instanceof PlayerEntity
                ? ((PlayerEntity)livingEntity).getItemCooldownManager().getCooldownProgress(itemStack.getItem(), 0.0F)
                : 0.0F;
        }
    };
    private final Registry<Identifier, ItemProperty> properties = new MappedRegistry<>();
    protected static final UUID ATTACK_DAMAGE_MODIFIER_UUID = UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF");
    protected static final UUID ATTACK_SPEED_MODIFIER_UUID = UUID.fromString("FA233E1C-4180-4865-B01B-BCCE9785ACA3");
    protected CreativeModeTab creativeModeTab;
    protected static Random random = new Random();
    protected int maxStackSize = 64;
    private int maxDamage;
    protected boolean handheld;
    private Item recipeRemainder;
    private String key;

    public static int getId(Item item) {
        return item == null ? 0 : REGISTRY.getId(item);
    }

    public static Item byId(int i) {
        return REGISTRY.get(i);
    }

    public static Item byBlock(Block block) {
        Item item = BLOCK_ITEMS.get(block);
        return item == null ? Items.AIR : item;
    }

    public final void addProperty(Identifier identifier, ItemProperty itemProperty) {
        this.properties.put(identifier, itemProperty);
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public ItemProperty getProperty(Identifier identifier) {
        return this.properties.get(identifier);
    }

    @Environment(EnvType.CLIENT)
    public boolean hasProperties() {
        return !this.properties.isEmpty();
    }

    public boolean validateNbt(NbtCompound nbtCompound) {
        return false;
    }

    public boolean canMineBlock(BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity) {
        return true;
    }

    public Item() {
        this.addProperty(new Identifier("lefthanded"), LEFTHANDED);
        this.addProperty(new Identifier("cooldown"), COOLDOWN);
    }

    public Item setMaxStackSize(int i) {
        this.maxStackSize = i;
        return this;
    }

    public InteractionResult useOn(ItemUseContext itemUseContext) {
        return InteractionResult.PASS;
    }

    public float getMiningSpeed(ItemStack itemStack, BlockState blockState) {
        return 1.0F;
    }

    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        return new InteractionResultHolder<>(InteractionResult.PASS, playerEntity.getItemInHand(interactionHand));
    }

    public ItemStack finishUsing(ItemStack itemStack, World world, LivingEntity livingEntity) {
        return itemStack;
    }

    public int getMaxStackSize() {
        return this.maxStackSize;
    }

    public int getMaxDamage() {
        return this.maxDamage;
    }

    protected Item setMaxDamage(int i) {
        this.maxDamage = i;
        if (i > 0) {
            this.addProperty(new Identifier("damaged"), DAMAGED);
            this.addProperty(new Identifier("damage"), DAMAGE);
        }

        return this;
    }

    public boolean isDamageable() {
        return this.maxDamage > 0;
    }

    public boolean attack(ItemStack itemStack, LivingEntity livingEntity, LivingEntity livingEntity2) {
        return false;
    }

    public boolean mineBlock(ItemStack itemStack, World world, BlockState blockState, BlockPos blockPos, LivingEntity livingEntity) {
        return false;
    }

    public boolean canMineBlock(BlockState blockState) {
        return false;
    }

    public boolean interact(ItemStack itemStack, PlayerEntity playerEntity, LivingEntity livingEntity, InteractionHand interactionHand) {
        return false;
    }

    public Item setHandheld() {
        this.handheld = true;
        return this;
    }

    protected String makeTranslationKey() {
        if (this.key == null) {
            Identifier identifier = REGISTRY.getKey(this);
            this.key = "item." + identifier.getNamespace() + "." + identifier.getPath().replace('/', '.');
        }

        return this.key;
    }

    @Environment(EnvType.CLIENT)
    public boolean isHandheld() {
        return this.handheld;
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldRotate() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public String getName() {
        return I18n.translate(this.getTranslationKey());
    }

    public String getTranslationKey() {
        return this.makeTranslationKey();
    }

    public String getTranslationKey(ItemStack itemStack) {
        return this.getTranslationKey();
    }

    public Item setRecipeRemainder(Item item) {
        this.recipeRemainder = item;
        return this;
    }

    public boolean shouldSyncNbt() {
        return true;
    }

    @Nullable
    public Item getRecipeRemainder() {
        return this.recipeRemainder;
    }

    public boolean hasRecipeRemainder() {
        return this.recipeRemainder != null;
    }

    public void tick(ItemStack itemStack, World world, Entity entity, int i, boolean bl) {
    }

    public void onResult(ItemStack itemStack, World world, PlayerEntity playerEntity) {
    }

    public boolean isNetworkSynced() {
        return false;
    }

    public UseAction getUseAction(ItemStack itemStack) {
        return UseAction.NONE;
    }

    public int getUseDuration(ItemStack itemStack) {
        return 0;
    }

    public void stopUsing(ItemStack itemStack, World world, LivingEntity livingEntity, int i) {
    }

    @Environment(EnvType.CLIENT)
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<String> list, TooltipFlag tooltipFlag) {
    }

    public String getName(ItemStack itemStack) {
        return I18n.translate(this.getTranslationKey(itemStack));
    }

    public Rarity getRarity(ItemStack itemStack) {
        return itemStack.hasEnchantments() ? Rarity.RARE : Rarity.COMMON;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasEnchantmentGlint(ItemStack itemStack) {
        return itemStack.hasEnchantments();
    }

    public boolean isEnchantable(ItemStack itemStack) {
        return this.getMaxStackSize() == 1 && this.isDamageable();
    }

    @Nullable
    protected HitResult getUseTarget(World world, PlayerEntity playerEntity, boolean bl) {
        float f = playerEntity.pitch;
        float g = playerEntity.yaw;
        double d = playerEntity.x;
        double e = playerEntity.y + playerEntity.getEyeHeight();
        double h = playerEntity.z;
        Vec3d vec3d = new Vec3d(d, e, h);
        float i = MathHelper.cos(-g * (float) (Math.PI / 180.0) - (float) Math.PI);
        float j = MathHelper.sin(-g * (float) (Math.PI / 180.0) - (float) Math.PI);
        float k = -MathHelper.cos(-f * (float) (Math.PI / 180.0));
        float l = MathHelper.sin(-f * (float) (Math.PI / 180.0));
        float m = j * k;
        float n = l;
        float o = i * k;
        double p = 5.0;
        Vec3d vec3d2 = vec3d.add(m * 5.0, n * 5.0, o * 5.0);
        return world.rayTrace(vec3d, vec3d2, bl, !bl, false);
    }

    public int getEnchantability() {
        return 0;
    }

    public void addToCreativeMenu(CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        if (this.isInCreativeModeTab(creativeModeTab)) {
            defaultedList.add(new ItemStack(this));
        }
    }

    protected boolean isInCreativeModeTab(CreativeModeTab creativeModeTab) {
        CreativeModeTab creativeModeTab2 = this.getCreativeModeTab();
        return creativeModeTab2 != null && (creativeModeTab == CreativeModeTab.SEARCH || creativeModeTab == creativeModeTab2);
    }

    @Nullable
    public CreativeModeTab getCreativeModeTab() {
        return this.creativeModeTab;
    }

    public Item setCreativeModeTab(CreativeModeTab creativeModeTab) {
        this.creativeModeTab = creativeModeTab;
        return this;
    }

    public boolean isRepairable(ItemStack itemStack, ItemStack itemStack2) {
        return false;
    }

    public Multimap<String, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot equipmentSlot) {
        return HashMultimap.create();
    }

    public static void init() {
        register(Blocks.AIR, new AirItem(Blocks.AIR));
        register(Blocks.STONE);
        register(Blocks.GRANITE);
        register(Blocks.POLISHED_GRANITE);
        register(Blocks.DIORITE);
        register(Blocks.POLISHED_DIORITE);
        register(Blocks.ANDESITE);
        register(Blocks.POLISHED_ANDESITE);
        register(Blocks.GRASS_BLOCK);
        register(Blocks.DIRT);
        register(Blocks.COARSE_DIRT);
        register(Blocks.PODZOL);
        register(Blocks.COBBLESTONE);
        register(Blocks.OAK_PLANKS);
        register(Blocks.SPRUCE_PLANKS);
        register(Blocks.BIRCH_PLANKS);
        register(Blocks.JUNGLE_PLANKS);
        register(Blocks.ACACIA_PLANKS);
        register(Blocks.DARK_OAK_PLANKS);
        register(Blocks.OAK_SAPLING);
        register(Blocks.POTTED_CORNFLOWER);
        register(Blocks.BIRCH_SAPLING);
        register(Blocks.JUNGLE_SAPLING);
        register(Blocks.ACACIA_SAPLING);
        register(Blocks.DARK_OAK_SAPLING);
        register(Blocks.BEDROCK);
        register(Blocks.SAND);
        register(Blocks.RED_SAND);
        register(Blocks.GRAVEL);
        register(Blocks.GOLD_ORE);
        register(Blocks.IRON_ORE);
        register(Blocks.COAL_ORE);
        register(Blocks.OAK_LOG);
        register(Blocks.SPRUCE_LOG);
        register(Blocks.BIRCH_LOG);
        register(Blocks.JUNGLE_LOG);
        register(Blocks.ACACIA_LOG);
        register(Blocks.DARK_OAK_LOG);
        register(Blocks.OAK_WOOD);
        register(Blocks.SPRUCE_WOOD);
        register(Blocks.BIRCH_WOOD);
        register(Blocks.JUNGLE_WOOD);
        register(Blocks.ACACIA_WOOD);
        register(Blocks.DARK_OAK_WOOD);
        register(Blocks.OAK_LEAVES);
        register(Blocks.SPRUCE_LEAVES);
        register(Blocks.BIRCH_LEAVES);
        register(Blocks.JUNGLE_LEAVES);
        register(Blocks.ACACIA_LEAVES);
        register(Blocks.DARK_OAK_LEAVES);
        register(Blocks.SPONGE);
        register(Blocks.WET_SPONGE);
        register(Blocks.GLASS);
        register(Blocks.LAPIS_ORE);
        register(Blocks.LAPIS_BLOCK);
        register(Blocks.DISPENSER);
        register(Blocks.SANDSTONE);
        register(Blocks.CHISELED_SANDSTONE);
        register(Blocks.CUT_SANDSTONE);
        register(Blocks.NOTE_BLOCK);
        register(Blocks.POWERED_RAIL);
        register(Blocks.DETECTOR_RAIL);
        register(Blocks.STICKY_PISTON);
        register(Blocks.WEB);
        register(Blocks.GRASS);
        register(Blocks.FERN);
        register(Blocks.DEADBUSH);
        register(Blocks.PISTON);
        register(Blocks.WHITE_WOOL);
        register(Blocks.ORANGE_WOOL);
        register(Blocks.MAGENTA_WOOL);
        register(Blocks.LIGHT_BLUE_WOOL);
        register(Blocks.YELLOW_WOOL);
        register(Blocks.LIME_WOOL);
        register(Blocks.PINK_WOOL);
        register(Blocks.GRAY_WOOL);
        register(Blocks.LIGHT_GRAY_WOOL);
        register(Blocks.CYAN_WOOL);
        register(Blocks.PURPLE_WOOL);
        register(Blocks.BLUE_WOOL);
        register(Blocks.BROWN_WOOL);
        register(Blocks.GREEN_WOOL);
        register(Blocks.RED_WOOL);
        register(Blocks.BLACK_WOOL);
        register(Blocks.DANDELION);
        register(Blocks.POPPY);
        register(Blocks.BLUE_ORCHID);
        register(Blocks.ALLIUM);
        register(Blocks.AZURE_BLUET);
        register(Blocks.RED_TULIP);
        register(Blocks.ORANGE_TULIP);
        register(Blocks.WHITE_TULIP);
        register(Blocks.PINK_TULIP);
        register(Blocks.OXEYE_DAISY);
        register(Blocks.BROWN_MUSHROOM);
        register(Blocks.RED_MUSHROOM);
        register(Blocks.GOLD_BLOCK);
        register(Blocks.IRON_BLOCK);
        register(Blocks.OAK_SLAB);
        register(Blocks.SPRUCE_SLAB);
        register(Blocks.BIRCH_SLAB);
        register(Blocks.JUNGLE_SLAB);
        register(Blocks.ACACIA_SLAB);
        register(Blocks.DARK_OAK_SLAB);
        register(Blocks.STONE_SLAB);
        register(Blocks.SANDSTONE_SLAB);
        register(Blocks.PETRIFIED_OAK_SLAB);
        register(Blocks.COBBLESTONE_SLAB);
        register(Blocks.BRICK_SLAB);
        register(Blocks.STONE_BRICK_SLAB);
        register(Blocks.NETHER_BRICK_SLAB);
        register(Blocks.QUARTZ_SLAB);
        register(Blocks.RED_SANDSTONE_SLAB);
        register(Blocks.PURPUR_SLAB);
        register(Blocks.SMOOTH_QUARTZ);
        register(Blocks.SMOOTH_RED_SANDSTONE);
        register(Blocks.SMOOTH_SANDSTONE);
        register(Blocks.SMOOTH_STONE);
        register(Blocks.BRICKS);
        register(Blocks.TNT);
        register(Blocks.BOOKSHELF);
        register(Blocks.MOSSY_COBBLESTONE);
        register(Blocks.OBSIDIAN);
        register(Blocks.TORCH, new WheatSeedsItem(Blocks.TORCH, Blocks.WALL_TORCH));
        register(Blocks.END_ROD);
        register(Blocks.CHORUS_PLANT);
        register(Blocks.CHORUS_FLOWER);
        register(Blocks.PURPUR_BLOCK);
        register(Blocks.PURPUR_PILLAR);
        register(Blocks.PURPUR_STAIRS);
        register(Blocks.MOB_SPAWNER);
        register(Blocks.OAK_STAIRS);
        register(Blocks.CHEST);
        register(Blocks.DIAMOND_ORE);
        register(Blocks.DIAMOND_BLOCK);
        register(Blocks.CRAFTING_TABLE);
        register(Blocks.FARMLAND);
        register(Blocks.FURNACE);
        register(Blocks.LADDER);
        register(Blocks.RAIL);
        register(Blocks.COBBLESTONE_STAIRS);
        register(Blocks.LEVER);
        register(Blocks.STONE_PRESSURE_PLATE);
        register(Blocks.OAK_PRESSURE_PLATE);
        register(Blocks.SPRUCE_PRESSURE_PLATE);
        register(Blocks.BIRCH_PRESSURE_PLATE);
        register(Blocks.JUNGLE_PRESSURE_PLATE);
        register(Blocks.ACACIA_PRESSURE_PLATE);
        register(Blocks.DARK_OAK_PRESSURE_PLATE);
        register(Blocks.REDSTONE_ORE);
        register(Blocks.REDSTONE_TORCH, new WheatSeedsItem(Blocks.REDSTONE_TORCH, Blocks.REDSTONE_WALL_TORCH));
        register(Blocks.STONE_BUTTON);
        register(Blocks.SNOW_LAYER);
        register(Blocks.ICE);
        register(Blocks.SNOW);
        register(Blocks.CACTUS);
        register(Blocks.CLAY);
        register(Blocks.JUKEBOX);
        register(Blocks.FENCE);
        register(Blocks.SPRUCE_FENCE);
        register(Blocks.BIRCH_FENCE);
        register(Blocks.JUNGLE_FENCE);
        register(Blocks.ACACIA_FENCE);
        register(Blocks.DARK_OAK_FENCE);
        register(Blocks.PUMPKIN);
        register(Blocks.CARVED_PUMPKIN);
        register(Blocks.NETHERRACK);
        register(Blocks.SOUL_SAND);
        register(Blocks.GLOWSTONE);
        register(Blocks.LIT_PUMPKIN);
        register(Blocks.OAK_TRAPDOOR);
        register(Blocks.SPRUCE_TRAPDOOR);
        register(Blocks.BIRCH_TRAPDOOR);
        register(Blocks.JUNGLE_TRAPDOOR);
        register(Blocks.ACACIA_TRAPDOOR);
        register(Blocks.DARK_OAK_TRAPDOOR);
        register(Blocks.INFESTED_STONE);
        register(Blocks.INFESTED_COBBLESTONE);
        register(Blocks.INFESTED_STONE_BRICKS);
        register(Blocks.INFESTED_MOSSY_STONE_BRICKS);
        register(Blocks.INFESTED_CRACKED_STONE_BRICKS);
        register(Blocks.INFESTED_CHISELED_STONE_BRICKS);
        register(Blocks.STONE_BRICKS);
        register(Blocks.MOSSY_STONE_BRICKS);
        register(Blocks.CRACKED_STONE_BRICKS);
        register(Blocks.CHISELED_STONE_BRICKS);
        register(Blocks.BROWN_MUSHROOM_BLOCK);
        register(Blocks.RED_MUSHROOM_BLOCK);
        register(Blocks.MUSHROOM_STEM);
        register(Blocks.IRON_BARS);
        register(Blocks.GLASS_PANE);
        register(Blocks.MELON_BLOCK);
        register(Blocks.VINE);
        register(Blocks.FENCE_GATE);
        register(Blocks.SPRUCE_FENCE_GATE);
        register(Blocks.BIRCH_FENCE_GATE);
        register(Blocks.JUNGLE_FENCE_GATE);
        register(Blocks.ACACIA_FENCE_GATE);
        register(Blocks.DARK_OAK_FENCE_GATE);
        register(Blocks.BRICK_STAIRS);
        register(Blocks.STONE_BRICK_STAIRS);
        register(Blocks.MYCELIUM);
        register(Blocks.LILY_PAD, new LilyPadItem(Blocks.LILY_PAD));
        register(Blocks.NETHER_BRICKS);
        register(Blocks.NETHER_BRICK_FENCE);
        register(Blocks.NETHER_BRICK_STAIRS);
        register(Blocks.ENCHANTING_TABLE);
        register(Blocks.END_PORTAL_FRAME);
        register(Blocks.END_STONE);
        register(Blocks.END_BRICKS);
        register(Blocks.DRAGON_EGG);
        register(Blocks.REDSTONE_LAMP);
        register(Blocks.SANDSTONE_STAIRS);
        register(Blocks.EMERALD_ORE);
        register(Blocks.ENDER_CHEST);
        register(Blocks.TRIPWIRE_HOOK);
        register(Blocks.EMERALD_BLOCK);
        register(Blocks.SPRUCE_STAIRS);
        register(Blocks.BIRCH_STAIRS);
        register(Blocks.JUNGLE_STAIRS);
        register(Blocks.COMMAND_BLOCK, new ShulkerBoxItem(Blocks.COMMAND_BLOCK));
        register(Blocks.BEACON);
        register(Blocks.COBBLESTONE_WALL);
        register(Blocks.MOSSY_COBBLESTONE_WALL);
        register(Blocks.OAK_BUTTON);
        register(Blocks.SPRUCE_BUTTON);
        register(Blocks.BIRCH_BUTTON);
        register(Blocks.JUNGLE_BUTTON);
        register(Blocks.ACACIA_BUTTON);
        register(Blocks.DARK_OAK_BUTTON);
        register(Blocks.ANVIL);
        register(Blocks.CHIPPED_ANVIL);
        register(Blocks.DAMAGED_ANVIL);
        register(Blocks.TRAPPED_CHEST);
        register(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE);
        register(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);
        register(Blocks.DAYLIGHT_DETECTOR);
        register(Blocks.REDSTONE_BLOCK);
        register(Blocks.QUARTZ_ORE);
        register(Blocks.HOPPER);
        register(Blocks.CHISELED_QUARTZ_BLOCK);
        register(Blocks.QUARTZ_BLOCK);
        register(Blocks.QUARTZ_PILLAR);
        register(Blocks.QUARTZ_STAIRS);
        register(Blocks.ACTIVATOR_RAIL);
        register(Blocks.DROPPER);
        register(Blocks.WHITE_TERRACOTTA);
        register(Blocks.ORANGE_TERRACOTTA);
        register(Blocks.MAGENTA_TERRACOTTA);
        register(Blocks.LIGHT_BLUE_TERRACOTTA);
        register(Blocks.YELLOW_TERRACOTTA);
        register(Blocks.LIME_TERRACOTTA);
        register(Blocks.PINK_TERRACOTTA);
        register(Blocks.GRAY_TERRACOTTA);
        register(Blocks.LIGHT_GRAY_TERRACOTTA);
        register(Blocks.CYAN_TERRACOTTA);
        register(Blocks.PURPLE_TERRACOTTA);
        register(Blocks.BLUE_TERRACOTTA);
        register(Blocks.BROWN_TERRACOTTA);
        register(Blocks.GREEN_TERRACOTTA);
        register(Blocks.RED_TERRACOTTA);
        register(Blocks.BLACK_TERRACOTTA);
        register(Blocks.BARRIER);
        register(Blocks.IRON_TRAPDOOR);
        register(Blocks.HAY);
        register(Blocks.WHITE_CARPET);
        register(Blocks.ORANGE_CARPET);
        register(Blocks.MAGENTA_CARPET);
        register(Blocks.LIGHT_BLUE_CARPET);
        register(Blocks.YELLOW_CARPET);
        register(Blocks.LIME_CARPET);
        register(Blocks.PINK_CARPET);
        register(Blocks.GRAY_CARPET);
        register(Blocks.LIGHT_GRAY_CARPET);
        register(Blocks.CYAN_CARPET);
        register(Blocks.PURPLE_CARPET);
        register(Blocks.BLUE_CARPET);
        register(Blocks.BROWN_CARPET);
        register(Blocks.GREEN_CARPET);
        register(Blocks.RED_CARPET);
        register(Blocks.BLACK_CARPET);
        register(Blocks.HARDENED_CLAY);
        register(Blocks.COAL_BLOCK);
        register(Blocks.PACKED_ICE);
        register(Blocks.ACACIA_STAIRS);
        register(Blocks.DARK_OAK_STAIRS);
        register(Blocks.SLIME);
        register(Blocks.GRASS_PATH);
        register(Blocks.SUNFLOWER);
        register(Blocks.LILAC);
        register(Blocks.ROSE_BUSH);
        register(Blocks.PEONY);
        register(Blocks.TALL_GRASS);
        register(Blocks.LARGE_FERN);
        register(Blocks.WHITE_STAINED_GLASS);
        register(Blocks.ORANGE_STAINED_GLASS);
        register(Blocks.MAGENTA_STAINED_GLASS);
        register(Blocks.LIGHT_BLUE_STAINED_GLASS);
        register(Blocks.YELLOW_STAINED_GLASS);
        register(Blocks.LIME_STAINED_GLASS);
        register(Blocks.PINK_STAINED_GLASS);
        register(Blocks.GRAY_STAINED_GLASS);
        register(Blocks.LIGHT_GRAY_STAINED_GLASS);
        register(Blocks.CYAN_STAINED_GLASS);
        register(Blocks.PURPLE_STAINED_GLASS);
        register(Blocks.BLUE_STAINED_GLASS);
        register(Blocks.BROWN_STAINED_GLASS);
        register(Blocks.GREEN_STAINED_GLASS);
        register(Blocks.RED_STAINED_GLASS);
        register(Blocks.BLACK_STAINED_GLASS);
        register(Blocks.WHITE_STAINED_GLASS_PANE);
        register(Blocks.ORANGE_STAINED_GLASS_PANE);
        register(Blocks.MAGENTA_STAINED_GLASS_PANE);
        register(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE);
        register(Blocks.YELLOW_STAINED_GLASS_PANE);
        register(Blocks.LIME_STAINED_GLASS_PANE);
        register(Blocks.PINK_STAINED_GLASS_PANE);
        register(Blocks.GRAY_STAINED_GLASS_PANE);
        register(Blocks.LIGHT_GRAY_STAINED_GLASS_PANE);
        register(Blocks.CYAN_STAINED_GLASS_PANE);
        register(Blocks.PURPLE_STAINED_GLASS_PANE);
        register(Blocks.BLUE_STAINED_GLASS_PANE);
        register(Blocks.BROWN_STAINED_GLASS_PANE);
        register(Blocks.GREEN_STAINED_GLASS_PANE);
        register(Blocks.RED_STAINED_GLASS_PANE);
        register(Blocks.BLACK_STAINED_GLASS_PANE);
        register(Blocks.PRISMARINE);
        register(Blocks.PRISMARINE_BRICKS);
        register(Blocks.DARK_PRISMARINE);
        register(Blocks.SEA_LANTERN);
        register(Blocks.RED_SANDSTONE);
        register(Blocks.CHISELED_RED_SANDSTONE);
        register(Blocks.CUT_RED_SANDSTONE);
        register(Blocks.RED_SANDSTONE_STAIRS);
        register(Blocks.REPEATING_COMMAND_BLOCK, new ShulkerBoxItem(Blocks.REPEATING_COMMAND_BLOCK));
        register(Blocks.CHAIN_COMMAND_BLOCK, new ShulkerBoxItem(Blocks.CHAIN_COMMAND_BLOCK));
        register(Blocks.MAGMA);
        register(Blocks.NETHER_WART_BLOCK);
        register(Blocks.RED_NETHER_BRICK);
        register(Blocks.BONE_BLOCK);
        register(Blocks.STRUCTURE_VOID);
        register(Blocks.OBSERVER);
        register(Blocks.WHITE_SHULKER_BOX, new BlockItem(Blocks.WHITE_SHULKER_BOX).setMaxStackSize(1));
        register(Blocks.ORANGE_SHULKER_BOX, new BlockItem(Blocks.ORANGE_SHULKER_BOX).setMaxStackSize(1));
        register(Blocks.MAGENTA_SHULKER_BOX, new BlockItem(Blocks.MAGENTA_SHULKER_BOX).setMaxStackSize(1));
        register(Blocks.LIGHT_BLUE_SHULKER_BOX, new BlockItem(Blocks.LIGHT_BLUE_SHULKER_BOX).setMaxStackSize(1));
        register(Blocks.YELLOW_SHULKER_BOX, new BlockItem(Blocks.YELLOW_SHULKER_BOX).setMaxStackSize(1));
        register(Blocks.LIME_SHULKER_BOX, new BlockItem(Blocks.LIME_SHULKER_BOX).setMaxStackSize(1));
        register(Blocks.PINK_SHULKER_BOX, new BlockItem(Blocks.PINK_SHULKER_BOX).setMaxStackSize(1));
        register(Blocks.GRAY_SHULKER_BOX, new BlockItem(Blocks.GRAY_SHULKER_BOX).setMaxStackSize(1));
        register(Blocks.SILVER_SHULKER_BOX, new BlockItem(Blocks.SILVER_SHULKER_BOX).setMaxStackSize(1));
        register(Blocks.CYAN_SHULKER_BOX, new BlockItem(Blocks.CYAN_SHULKER_BOX).setMaxStackSize(1));
        register(Blocks.PURPLE_SHULKER_BOX, new BlockItem(Blocks.PURPLE_SHULKER_BOX).setMaxStackSize(1));
        register(Blocks.BLUE_SHULKER_BOX, new BlockItem(Blocks.BLUE_SHULKER_BOX).setMaxStackSize(1));
        register(Blocks.BROWN_SHULKER_BOX, new BlockItem(Blocks.BROWN_SHULKER_BOX).setMaxStackSize(1));
        register(Blocks.GREEN_SHULKER_BOX, new BlockItem(Blocks.GREEN_SHULKER_BOX).setMaxStackSize(1));
        register(Blocks.RED_SHULKER_BOX, new BlockItem(Blocks.RED_SHULKER_BOX).setMaxStackSize(1));
        register(Blocks.BLACK_SHULKER_BOX, new BlockItem(Blocks.BLACK_SHULKER_BOX).setMaxStackSize(1));
        register(Blocks.WHITE_GLAZED_TERRACOTTA);
        register(Blocks.ORANGE_GLAZED_TERRACOTTA);
        register(Blocks.MAGENTA_GLAZED_TERRACOTTA);
        register(Blocks.LIGHT_BLUE_GLAZED_TERRACOTTA);
        register(Blocks.YELLOW_GLAZED_TERRACOTTA);
        register(Blocks.LIME_GLAZED_TERRACOTTA);
        register(Blocks.PINK_GLAZED_TERRACOTTA);
        register(Blocks.GRAY_GLAZED_TERRACOTTA);
        register(Blocks.SILVER_GLAZED_TERRACOTTA);
        register(Blocks.CYAN_GLAZED_TERRACOTTA);
        register(Blocks.PURPLE_GLAZED_TERRACOTTA);
        register(Blocks.BLUE_GLAZED_TERRACOTTA);
        register(Blocks.BROWN_GLAZED_TERRACOTTA);
        register(Blocks.GREEN_GLAZED_TERRACOTTA);
        register(Blocks.RED_GLAZED_TERRACOTTA);
        register(Blocks.BLACK_GLAZED_TERRACOTTA);
        register(Blocks.WHITE_CONCRETE);
        register(Blocks.ORANGE_CONCRETE);
        register(Blocks.MAGENTA_CONCRETE);
        register(Blocks.LIGHT_BLUE_CONCRETE);
        register(Blocks.YELLOW_CONCRETE);
        register(Blocks.LIME_CONCRETE);
        register(Blocks.PINK_CONCRETE);
        register(Blocks.GRAY_CONCRETE);
        register(Blocks.LIGHT_GRAY_CONCRETE);
        register(Blocks.CYAN_CONCRETE);
        register(Blocks.PURPLE_CONCRETE);
        register(Blocks.BLUE_CONCRETE);
        register(Blocks.BROWN_CONCRETE);
        register(Blocks.GREEN_CONCRETE);
        register(Blocks.RED_CONCRETE);
        register(Blocks.BLACK_CONCRETE);
        register(Blocks.WHITE_CONCRETE_POWDER);
        register(Blocks.ORANGE_CONCRETE_POWDER);
        register(Blocks.MAGENTA_CONCRETE_POWDER);
        register(Blocks.LIGHT_BLUE_CONCRETE_POWDER);
        register(Blocks.YELLOW_CONCRETE_POWDER);
        register(Blocks.LIME_CONCRETE_POWDER);
        register(Blocks.PINK_CONCRETE_POWDER);
        register(Blocks.GRAY_CONCRETE_POWDER);
        register(Blocks.LIGHT_GRAY_CONCRETE_POWDER);
        register(Blocks.CYAN_CONCRETE_POWDER);
        register(Blocks.PURPLE_CONCRETE_POWDER);
        register(Blocks.BLUE_CONCRETE_POWDER);
        register(Blocks.BROWN_CONCRETE_POWDER);
        register(Blocks.GREEN_CONCRETE_POWDER);
        register(Blocks.RED_CONCRETE_POWDER);
        register(Blocks.BLACK_CONCRETE_POWDER);
        register(Blocks.IRON_DOOR);
        register(Blocks.WOODEN_DOOR);
        register(Blocks.SPRUCE_DOOR);
        register(Blocks.BIRCH_DOOR);
        register(Blocks.JUNGLE_DOOR);
        register(Blocks.ACACIA_DOOR);
        register(Blocks.DARK_OAK_DOOR);
        register(Blocks.REPEATER);
        register(Blocks.COMPARATOR);
        register(Blocks.STRUCTURE_BLOCK, new ShulkerBoxItem(Blocks.STRUCTURE_BLOCK));
        register("iron_shovel", new ShovelItem(Item.Tier.IRON));
        register("iron_pickaxe", new PickaxeItem(Item.Tier.IRON));
        register("iron_axe", new AxeItem(Item.Tier.IRON));
        register("flint_and_steel", new FlintAndSteelItem());
        register("apple", new FoodItem(4, 0.3F, false));
        register("bow", new BowItem());
        register("arrow", new ArrowItem());
        register("coal", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("charcoal", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("diamond", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("iron_ingot", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("gold_ingot", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("iron_sword", new SwordItem(Item.Tier.IRON));
        register("wooden_sword", new SwordItem(Item.Tier.WOOD));
        register("wooden_shovel", new ShovelItem(Item.Tier.WOOD));
        register("wooden_pickaxe", new PickaxeItem(Item.Tier.WOOD));
        register("wooden_axe", new AxeItem(Item.Tier.WOOD));
        register("stone_sword", new SwordItem(Item.Tier.STONE));
        register("stone_shovel", new ShovelItem(Item.Tier.STONE));
        register("stone_pickaxe", new PickaxeItem(Item.Tier.STONE));
        register("stone_axe", new AxeItem(Item.Tier.STONE));
        register("diamond_sword", new SwordItem(Item.Tier.DIAMOND));
        register("diamond_shovel", new ShovelItem(Item.Tier.DIAMOND));
        register("diamond_pickaxe", new PickaxeItem(Item.Tier.DIAMOND));
        register("diamond_axe", new AxeItem(Item.Tier.DIAMOND));
        register("stick", new Item().setHandheld().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("bowl", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("mushroom_stew", new StewItem(6));
        register("golden_sword", new SwordItem(Item.Tier.GOLD));
        register("golden_shovel", new ShovelItem(Item.Tier.GOLD));
        register("golden_pickaxe", new PickaxeItem(Item.Tier.GOLD));
        register("golden_axe", new AxeItem(Item.Tier.GOLD));
        register("string", new ItemNameBlockItem());
        register("feather", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("gunpowder", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("wooden_hoe", new HoeItem(Item.Tier.WOOD));
        register("stone_hoe", new HoeItem(Item.Tier.STONE));
        register("iron_hoe", new HoeItem(Item.Tier.IRON));
        register("diamond_hoe", new HoeItem(Item.Tier.DIAMOND));
        register("golden_hoe", new HoeItem(Item.Tier.GOLD));
        register("wheat_seeds", new PlaceableItem(Blocks.WHEAT));
        register("wheat", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("bread", new FoodItem(5, 0.6F, false));
        register("leather_helmet", new ArmorItem(ArmorItem.Tier.CLOTH, 0, EquipmentSlot.HEAD));
        register("leather_chestplate", new ArmorItem(ArmorItem.Tier.CLOTH, 0, EquipmentSlot.CHEST));
        register("leather_leggings", new ArmorItem(ArmorItem.Tier.CLOTH, 0, EquipmentSlot.LEGS));
        register("leather_boots", new ArmorItem(ArmorItem.Tier.CLOTH, 0, EquipmentSlot.FEET));
        register("chainmail_helmet", new ArmorItem(ArmorItem.Tier.CHAIN, 1, EquipmentSlot.HEAD));
        register("chainmail_chestplate", new ArmorItem(ArmorItem.Tier.CHAIN, 1, EquipmentSlot.CHEST));
        register("chainmail_leggings", new ArmorItem(ArmorItem.Tier.CHAIN, 1, EquipmentSlot.LEGS));
        register("chainmail_boots", new ArmorItem(ArmorItem.Tier.CHAIN, 1, EquipmentSlot.FEET));
        register("iron_helmet", new ArmorItem(ArmorItem.Tier.IRON, 2, EquipmentSlot.HEAD));
        register("iron_chestplate", new ArmorItem(ArmorItem.Tier.IRON, 2, EquipmentSlot.CHEST));
        register("iron_leggings", new ArmorItem(ArmorItem.Tier.IRON, 2, EquipmentSlot.LEGS));
        register("iron_boots", new ArmorItem(ArmorItem.Tier.IRON, 2, EquipmentSlot.FEET));
        register("diamond_helmet", new ArmorItem(ArmorItem.Tier.DIAMOND, 3, EquipmentSlot.HEAD));
        register("diamond_chestplate", new ArmorItem(ArmorItem.Tier.DIAMOND, 3, EquipmentSlot.CHEST));
        register("diamond_leggings", new ArmorItem(ArmorItem.Tier.DIAMOND, 3, EquipmentSlot.LEGS));
        register("diamond_boots", new ArmorItem(ArmorItem.Tier.DIAMOND, 3, EquipmentSlot.FEET));
        register("golden_helmet", new ArmorItem(ArmorItem.Tier.GOLD, 4, EquipmentSlot.HEAD));
        register("golden_chestplate", new ArmorItem(ArmorItem.Tier.GOLD, 4, EquipmentSlot.CHEST));
        register("golden_leggings", new ArmorItem(ArmorItem.Tier.GOLD, 4, EquipmentSlot.LEGS));
        register("golden_boots", new ArmorItem(ArmorItem.Tier.GOLD, 4, EquipmentSlot.FEET));
        register("flint", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("porkchop", new FoodItem(3, 0.3F, true));
        register("cooked_porkchop", new FoodItem(8, 0.8F, true));
        register("painting", new DecorationItem(PaintingEntity.class));
        register("golden_apple", new GoldenAppleItem(4, 1.2F, false).setAlwaysEdible());
        register("enchanted_golden_apple", new EnchantedGoldenAppleItem(4, 1.2F, false).setAlwaysEdible());
        register("sign", new SignItem());
        Item item = new BucketItem(Blocks.AIR).setMaxStackSize(16);
        register("bucket", item);
        register("water_bucket", new BucketItem(Blocks.FLOWING_WATER).setRecipeRemainder(item));
        register("lava_bucket", new BucketItem(Blocks.FLOWING_LAVA).setRecipeRemainder(item));
        register("minecart", new MinecartItem(MinecartEntity.Type.RIDEABLE));
        register("saddle", new SaddleItem());
        register("redstone", new BlockItem(Blocks.REDSTONE_WIRE));
        register("snowball", new SnowballItem());
        register("oak_boat", new BoatItem(BoatEntity.Type.OAK));
        register("leather", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("milk_bucket", new MilkBucketItem().setRecipeRemainder(item));
        register("brick", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("clay_ball", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register(Blocks.REEDS);
        register("paper", new Item().setCreativeModeTab(CreativeModeTab.MISC));
        register("book", new BookItem().setCreativeModeTab(CreativeModeTab.MISC));
        register("slime_ball", new Item().setCreativeModeTab(CreativeModeTab.MISC));
        register("chest_minecart", new MinecartItem(MinecartEntity.Type.CHEST));
        register("furnace_minecart", new MinecartItem(MinecartEntity.Type.FURNACE));
        register("egg", new EggItem());
        register("compass", new CompassItem().setCreativeModeTab(CreativeModeTab.TOOLS));
        register("fishing_rod", new FishingRodItem());
        register("clock", new ClockItem().setCreativeModeTab(CreativeModeTab.TOOLS));
        register("glowstone_dust", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("cod", new FishItem(FishItem.Type.COD, false));
        register("salmon", new FishItem(FishItem.Type.SALMON, false));
        register("clownfish", new FishItem(FishItem.Type.CLOWNFISH, false));
        register("pufferfish", new FishItem(FishItem.Type.PUFFERFISH, false));
        register("cooked_cod", new FishItem(FishItem.Type.COD, true));
        register("cooked_salmon", new FishItem(FishItem.Type.SALMON, true));
        register("ink_sac", new DyeItem(DyeColor.BLACK).setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("rose_red", new DyeItem(DyeColor.RED).setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("cactus_green", new DyeItem(DyeColor.GREEN).setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("cocoa_beans", new CocoaBeansItem(DyeColor.BROWN).setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("lapis_lazuli", new DyeItem(DyeColor.BLUE).setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("purple_dye", new DyeItem(DyeColor.PURPLE).setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("cyan_dye", new DyeItem(DyeColor.CYAN).setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("light_gray_dye", new DyeItem(DyeColor.SILVER).setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("gray_dye", new DyeItem(DyeColor.GRAY).setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("pink_dye", new DyeItem(DyeColor.PINK).setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("lime_dye", new DyeItem(DyeColor.LIME).setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("dandelion_yellow", new DyeItem(DyeColor.YELLOW).setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("light_blue_dye", new DyeItem(DyeColor.LIGHT_BLUE).setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("magenta_dye", new DyeItem(DyeColor.MAGENTA).setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("orange_dye", new DyeItem(DyeColor.ORANGE).setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("bone_meal", new BoneMealItem(DyeColor.WHITE).setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("bone", new Item().setHandheld().setCreativeModeTab(CreativeModeTab.MISC));
        register("sugar", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register(Blocks.CAKE, new BlockItem(Blocks.CAKE).setMaxStackSize(1));
        register(Blocks.WHITE_BED, new BlockItem(Blocks.WHITE_BED).setMaxStackSize(1));
        register(Blocks.ORANGE_BED, new BlockItem(Blocks.ORANGE_BED).setMaxStackSize(1));
        register(Blocks.MAGENTA_BED, new BlockItem(Blocks.MAGENTA_BED).setMaxStackSize(1));
        register(Blocks.LIGHT_BLUE_BED, new BlockItem(Blocks.LIGHT_BLUE_BED).setMaxStackSize(1));
        register(Blocks.YELLOW_BED, new BlockItem(Blocks.YELLOW_BED).setMaxStackSize(1));
        register(Blocks.LIME_BED, new BlockItem(Blocks.LIME_BED).setMaxStackSize(1));
        register(Blocks.PINK_BED, new BlockItem(Blocks.PINK_BED).setMaxStackSize(1));
        register(Blocks.GRAY_BED, new BlockItem(Blocks.GRAY_BED).setMaxStackSize(1));
        register(Blocks.LIGHT_GRAY_BED, new BlockItem(Blocks.LIGHT_GRAY_BED).setMaxStackSize(1));
        register(Blocks.CYAN_BED, new BlockItem(Blocks.CYAN_BED).setMaxStackSize(1));
        register(Blocks.PURPLE_BED, new BlockItem(Blocks.PURPLE_BED).setMaxStackSize(1));
        register(Blocks.BLUE_BED, new BlockItem(Blocks.BLUE_BED).setMaxStackSize(1));
        register(Blocks.BROWN_BED, new BlockItem(Blocks.BROWN_BED).setMaxStackSize(1));
        register(Blocks.GREEN_BED, new BlockItem(Blocks.GREEN_BED).setMaxStackSize(1));
        register(Blocks.RED_BED, new BlockItem(Blocks.RED_BED).setMaxStackSize(1));
        register(Blocks.BLACK_BED, new BlockItem(Blocks.BLACK_BED).setMaxStackSize(1));
        register("cookie", new FoodItem(2, 0.1F, false));
        register("filled_map", new FilledMapItem());
        register("shears", new ShearsItem());
        register("melon", new FoodItem(2, 0.3F, false));
        register("pumpkin_seeds", new PlaceableItem(Blocks.PUMPKIN_STEM));
        register("melon_seeds", new PlaceableItem(Blocks.MELON_STEM));
        register("beef", new FoodItem(3, 0.3F, true));
        register("cooked_beef", new FoodItem(8, 0.8F, true));
        register("chicken", new FoodItem(2, 0.3F, true).setStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER, 600, 0), 0.3F));
        register("cooked_chicken", new FoodItem(6, 0.6F, true));
        register("rotten_flesh", new FoodItem(4, 0.1F, true).setStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER, 600, 0), 0.8F));
        register("ender_pearl", new EnderPearlItem());
        register("blaze_rod", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS).setHandheld());
        register("ghast_tear", new Item().setCreativeModeTab(CreativeModeTab.BREWING));
        register("gold_nugget", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("nether_wart", new PlaceableItem(Blocks.NETHER_WART));
        register("potion", new PotionItem());
        Item item2 = new GlassBottleItem();
        register("glass_bottle", item2);
        register("spider_eye", new FoodItem(2, 0.8F, false).setStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 100, 0), 1.0F));
        register("fermented_spider_eye", new Item().setCreativeModeTab(CreativeModeTab.BREWING));
        register("blaze_powder", new Item().setCreativeModeTab(CreativeModeTab.BREWING));
        register("magma_cream", new Item().setCreativeModeTab(CreativeModeTab.BREWING));
        register(Blocks.BREWING_STAND);
        register(Blocks.CAULDRON);
        register("ender_eye", new EnderEyeItem());
        register("speckled_melon", new Item().setCreativeModeTab(CreativeModeTab.BREWING));
        register("bat_spawn_egg", new SpawnEggItem("bat", 4996656, 986895).setCreativeModeTab(CreativeModeTab.MISC));
        register("blaze_spawn_egg", new SpawnEggItem("blaze", 16167425, 16775294).setCreativeModeTab(CreativeModeTab.MISC));
        register("cave_spider_spawn_egg", new SpawnEggItem("cave_spider", 803406, 11013646).setCreativeModeTab(CreativeModeTab.MISC));
        register("chicken_spawn_egg", new SpawnEggItem("chicken", 10592673, 16711680).setCreativeModeTab(CreativeModeTab.MISC));
        register("cow_spawn_egg", new SpawnEggItem("cow", 4470310, 10592673).setCreativeModeTab(CreativeModeTab.MISC));
        register("creeper_spawn_egg", new SpawnEggItem("creeper", 894731, 0).setCreativeModeTab(CreativeModeTab.MISC));
        register("donkey_spawn_egg", new SpawnEggItem("donkey", 5457209, 8811878).setCreativeModeTab(CreativeModeTab.MISC));
        register("elder_guardian_spawn_egg", new SpawnEggItem("elder_guardian", 13552826, 7632531).setCreativeModeTab(CreativeModeTab.MISC));
        register("enderman_spawn_egg", new SpawnEggItem("enderman", 1447446, 0).setCreativeModeTab(CreativeModeTab.MISC));
        register("endermite_spawn_egg", new SpawnEggItem("endermite", 1447446, 7237230).setCreativeModeTab(CreativeModeTab.MISC));
        register("evocation_illager_spawn_egg", new SpawnEggItem("evocation_illager", 9804699, 1973274).setCreativeModeTab(CreativeModeTab.MISC));
        register("ghast_spawn_egg", new SpawnEggItem("ghast", 16382457, 12369084).setCreativeModeTab(CreativeModeTab.MISC));
        register("guardian_spawn_egg", new SpawnEggItem("guardian", 5931634, 15826224).setCreativeModeTab(CreativeModeTab.MISC));
        register("horse_spawn_egg", new SpawnEggItem("horse", 12623485, 15656192).setCreativeModeTab(CreativeModeTab.MISC));
        register("husk_spawn_egg", new SpawnEggItem("husk", 7958625, 15125652).setCreativeModeTab(CreativeModeTab.MISC));
        register("llama_spawn_egg", new SpawnEggItem("llama", 12623485, 10051392).setCreativeModeTab(CreativeModeTab.MISC));
        register("magma_cube_spawn_egg", new SpawnEggItem("magma_cube", 3407872, 16579584).setCreativeModeTab(CreativeModeTab.MISC));
        register("mooshroom_spawn_egg", new SpawnEggItem("mooshroom", 10489616, 12040119).setCreativeModeTab(CreativeModeTab.MISC));
        register("mule_spawn_egg", new SpawnEggItem("mule", 1769984, 5321501).setCreativeModeTab(CreativeModeTab.MISC));
        register("ocelot_spawn_egg", new SpawnEggItem("ocelot", 15720061, 5653556).setCreativeModeTab(CreativeModeTab.MISC));
        register("parrot_spawn_egg", new SpawnEggItem("parrot", 894731, 16711680).setCreativeModeTab(CreativeModeTab.MISC));
        register("pig_spawn_egg", new SpawnEggItem("pig", 15771042, 14377823).setCreativeModeTab(CreativeModeTab.MISC));
        register("polar_bear_spawn_egg", new SpawnEggItem("polar_bear", 15921906, 9803152).setCreativeModeTab(CreativeModeTab.MISC));
        register("rabbit_spawn_egg", new SpawnEggItem("rabbit", 10051392, 7555121).setCreativeModeTab(CreativeModeTab.MISC));
        register("sheep_spawn_egg", new SpawnEggItem("sheep", 15198183, 16758197).setCreativeModeTab(CreativeModeTab.MISC));
        register("shulker_spawn_egg", new SpawnEggItem("shulker", 9725844, 5060690).setCreativeModeTab(CreativeModeTab.MISC));
        register("silverfish_spawn_egg", new SpawnEggItem("silverfish", 7237230, 3158064).setCreativeModeTab(CreativeModeTab.MISC));
        register("skeleton_spawn_egg", new SpawnEggItem("skeleton", 12698049, 4802889).setCreativeModeTab(CreativeModeTab.MISC));
        register("skeleton_horse_spawn_egg", new SpawnEggItem("skeleton_horse", 6842447, 15066584).setCreativeModeTab(CreativeModeTab.MISC));
        register("slime_spawn_egg", new SpawnEggItem("slime", 5349438, 8306542).setCreativeModeTab(CreativeModeTab.MISC));
        register("spider_spawn_egg", new SpawnEggItem("spider", 3419431, 11013646).setCreativeModeTab(CreativeModeTab.MISC));
        register("squid_spawn_egg", new SpawnEggItem("squid", 2243405, 7375001).setCreativeModeTab(CreativeModeTab.MISC));
        register("stray_spawn_egg", new SpawnEggItem("stray", 6387319, 14543594).setCreativeModeTab(CreativeModeTab.MISC));
        register("vex_spawn_egg", new SpawnEggItem("vex", 8032420, 15265265).setCreativeModeTab(CreativeModeTab.MISC));
        register("villager_spawn_egg", new SpawnEggItem("villager", 5651507, 12422002).setCreativeModeTab(CreativeModeTab.MISC));
        register("vindication_illager_spawn_egg", new SpawnEggItem("vindication_illager", 9804699, 2580065).setCreativeModeTab(CreativeModeTab.MISC));
        register("witch_spawn_egg", new SpawnEggItem("witch", 3407872, 5349438).setCreativeModeTab(CreativeModeTab.MISC));
        register("wither_skeleton_spawn_egg", new SpawnEggItem("wither_skeleton", 1315860, 4672845).setCreativeModeTab(CreativeModeTab.MISC));
        register("wolf_spawn_egg", new SpawnEggItem("wolf", 14144467, 13545366).setCreativeModeTab(CreativeModeTab.MISC));
        register("zombie_spawn_egg", new SpawnEggItem("zombie", 44975, 7969893).setCreativeModeTab(CreativeModeTab.MISC));
        register("zombie_horse_spawn_egg", new SpawnEggItem("zombie_horse", 3232308, 9945732).setCreativeModeTab(CreativeModeTab.MISC));
        register("zombie_pigman_spawn_egg", new SpawnEggItem("zombie_pigman", 15373203, 5009705).setCreativeModeTab(CreativeModeTab.MISC));
        register("zombie_villager_spawn_egg", new SpawnEggItem("zombie_villager", 5651507, 7969893).setCreativeModeTab(CreativeModeTab.MISC));
        register("experience_bottle", new ExperienceBottleItem());
        register("fire_charge", new FireChargeItem());
        register("writable_book", new BookAndQuillItem().setCreativeModeTab(CreativeModeTab.MISC));
        register("written_book", new WrittenBookItem().setMaxStackSize(16));
        register("emerald", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("item_frame", new DecorationItem(ItemFrameEntity.class));
        register(Blocks.FLOWER_POT);
        register("carrot", new CropItem(3, 0.6F, Blocks.CARROTS));
        register("potato", new CropItem(1, 0.3F, Blocks.POTATOES));
        register("baked_potato", new FoodItem(5, 0.6F, false));
        register("poisonous_potato", new FoodItem(2, 0.3F, false).setStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 100, 0), 0.6F));
        register("map", new EmptyMapItem());
        register("golden_carrot", new FoodItem(6, 1.2F, false).setCreativeModeTab(CreativeModeTab.BREWING));
        register(Blocks.SKELETON_SKULL, new WheatSeedsItem(Blocks.SKELETON_SKULL, Blocks.SKELETON_WALL_SKULL));
        register(Blocks.WITHER_SKELETON_SKULL, new WheatSeedsItem(Blocks.WITHER_SKELETON_SKULL, Blocks.WITHER_SKELETON_WALL_SKULL));
        register(Blocks.PLAYER_HEAD, new SkullItem(Blocks.PLAYER_HEAD, Blocks.PLAYER_WALL_HEAD));
        register(Blocks.ZOMBIE_HEAD, new WheatSeedsItem(Blocks.ZOMBIE_HEAD, Blocks.ZOMBIE_WALL_HEAD));
        register(Blocks.CREEPER_HEAD, new WheatSeedsItem(Blocks.CREEPER_HEAD, Blocks.CREEPER_WALL_HEAD));
        register(Blocks.DRAGON_HEAD, new WheatSeedsItem(Blocks.DRAGON_HEAD, Blocks.DRAGON_WALL_HEAD));
        register("carrot_on_a_stick", new CarrotOnAStickItem());
        register("nether_star", new NetherStarItem().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("pumpkin_pie", new FoodItem(8, 0.3F, false).setCreativeModeTab(CreativeModeTab.FOOD));
        register("firework_rocket", new FireworksItem().setCreativeModeTab(CreativeModeTab.MISC));
        register("firework_star", new FireworksChargeItem().setCreativeModeTab(CreativeModeTab.MISC));
        register("enchanted_book", new EnchantedBookItem().setMaxStackSize(1));
        register("nether_brick", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("quartz", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("tnt_minecart", new MinecartItem(MinecartEntity.Type.TNT));
        register("hopper_minecart", new MinecartItem(MinecartEntity.Type.HOPPER));
        register("prismarine_shard", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("prismarine_crystals", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("rabbit", new FoodItem(3, 0.3F, true));
        register("cooked_rabbit", new FoodItem(5, 0.6F, true));
        register("rabbit_stew", new StewItem(10));
        register("rabbit_foot", new Item().setCreativeModeTab(CreativeModeTab.BREWING));
        register("rabbit_hide", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("armor_stand", new ArmorStandItem().setMaxStackSize(16));
        register("iron_horse_armor", new Item().setMaxStackSize(1).setCreativeModeTab(CreativeModeTab.MISC));
        register("golden_horse_armor", new Item().setMaxStackSize(1).setCreativeModeTab(CreativeModeTab.MISC));
        register("diamond_horse_armor", new Item().setMaxStackSize(1).setCreativeModeTab(CreativeModeTab.MISC));
        register("lead", new LeadItem());
        register("name_tag", new NameTagItem());
        register("command_block_minecart", new MinecartItem(MinecartEntity.Type.COMMAND_BLOCK).setCreativeModeTab(null));
        register("mutton", new FoodItem(2, 0.3F, true));
        register("cooked_mutton", new FoodItem(6, 0.8F, true));
        register("white_banner", new BannerItem(Blocks.WHITE_BANNER, Blocks.WHITE_WALL_BANNER).setMaxStackSize(16));
        register("orange_banner", new BannerItem(Blocks.ORANGE_BANNER, Blocks.ORANGE_WALL_BANNER).setMaxStackSize(16));
        register("magenta_banner", new BannerItem(Blocks.MAGENTA_BANNER, Blocks.MAGENTA_WALL_BANNER).setMaxStackSize(16));
        register("light_blue_banner", new BannerItem(Blocks.LIGHT_BLUE_BANNER, Blocks.LIGHT_BLUE_WALL_BANNER).setMaxStackSize(16));
        register("yellow_banner", new BannerItem(Blocks.YELLOW_BANNER, Blocks.YELLOW_WALL_BANNER).setMaxStackSize(16));
        register("lime_banner", new BannerItem(Blocks.LIME_BANNER, Blocks.LIME_WALL_BANNER).setMaxStackSize(16));
        register("pink_banner", new BannerItem(Blocks.PINK_BANNER, Blocks.PINK_WALL_BANNER).setMaxStackSize(16));
        register("gray_banner", new BannerItem(Blocks.GRAY_BANNER, Blocks.GRAY_WALL_BANNER).setMaxStackSize(16));
        register("light_gray_banner", new BannerItem(Blocks.LIGHT_GRAY_BANNER, Blocks.LIGHT_GRAY_WALL_BANNER).setMaxStackSize(16));
        register("cyan_banner", new BannerItem(Blocks.CYAN_BANNER, Blocks.CYAN_WALL_BANNER).setMaxStackSize(16));
        register("purple_banner", new BannerItem(Blocks.PURPLE_BANNER, Blocks.PURPLE_WALL_BANNER).setMaxStackSize(16));
        register("blue_banner", new BannerItem(Blocks.BLUE_BANNER, Blocks.BLUE_WALL_BANNER).setMaxStackSize(16));
        register("brown_banner", new BannerItem(Blocks.BROWN_BANNER, Blocks.BROWN_WALL_BANNER).setMaxStackSize(16));
        register("green_banner", new BannerItem(Blocks.GREEN_BANNER, Blocks.GREEN_WALL_BANNER).setMaxStackSize(16));
        register("red_banner", new BannerItem(Blocks.RED_BANNER, Blocks.RED_WALL_BANNER).setMaxStackSize(16));
        register("black_banner", new BannerItem(Blocks.BLACK_BANNER, Blocks.BLACK_WALL_BANNER).setMaxStackSize(16));
        register("end_crystal", new EndCrystalItem());
        register("chorus_fruit", new ChorusFruitItem(4, 0.3F).setAlwaysEdible().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("chorus_fruit_popped", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("beetroot", new FoodItem(1, 0.6F, false));
        register("beetroot_seeds", new PlaceableItem(Blocks.BEETROOTS));
        register("beetroot_soup", new StewItem(6));
        register("dragon_breath", new Item().setCreativeModeTab(CreativeModeTab.BREWING).setRecipeRemainder(item2));
        register("splash_potion", new SplashPotionItem());
        register("spectral_arrow", new SpectralArrowItem());
        register("tipped_arrow", new TippedArrowItem());
        register("lingering_potion", new LingeringPotionItem());
        register("shield", new ShieldItem());
        register("elytra", new ElytraItem());
        register("spruce_boat", new BoatItem(BoatEntity.Type.SPRUCE));
        register("birch_boat", new BoatItem(BoatEntity.Type.BIRCH));
        register("jungle_boat", new BoatItem(BoatEntity.Type.JUNGLE));
        register("acacia_boat", new BoatItem(BoatEntity.Type.ACACIA));
        register("dark_oak_boat", new BoatItem(BoatEntity.Type.DARK_OAK));
        register("totem_of_undying", new Item().setMaxStackSize(1).setCreativeModeTab(CreativeModeTab.COMBAT));
        register("shulker_shell", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("iron_nugget", new Item().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("knowledge_book", new KnowledgeBookItem());
        register("debug_stick", new DebugStickItem().setMaxStackSize(1));
        register("music_disc_13", new MusicDiscItem(1, SoundEvents.RECORD_13));
        register("music_disc_cat", new MusicDiscItem(2, SoundEvents.RECORD_CAT));
        register("music_disc_blocks", new MusicDiscItem(3, SoundEvents.RECORD_BLOCKS));
        register("music_disc_chirp", new MusicDiscItem(4, SoundEvents.RECORD_CHIRP));
        register("music_disc_far", new MusicDiscItem(5, SoundEvents.RECORD_FAR));
        register("music_disc_mall", new MusicDiscItem(6, SoundEvents.RECORD_MALL));
        register("music_disc_mellohi", new MusicDiscItem(7, SoundEvents.RECORD_MELLOHI));
        register("music_disc_stal", new MusicDiscItem(8, SoundEvents.RECORD_STAL));
        register("music_disc_strad", new MusicDiscItem(9, SoundEvents.RECORD_STRAD));
        register("music_disc_ward", new MusicDiscItem(10, SoundEvents.RECORD_WARD));
        register("music_disc_11", new MusicDiscItem(11, SoundEvents.RECORD_11));
        register("music_disc_wait", new MusicDiscItem(12, SoundEvents.RECORD_WAIT));
    }

    private static void register(Block block) {
        register(block, new BlockItem(block));
    }

    protected static void register(Block block, Item item) {
        register(Block.REGISTRY.getKey(block), item);
    }

    private static void register(String string, Item item) {
        register(new Identifier(string), item);
    }

    private static void register(Identifier identifier, Item item) {
        if (item instanceof BlockItem) {
            ((BlockItem)item).register(BLOCK_ITEMS, item);
        }

        REGISTRY.put(identifier, item);
    }

    @Environment(EnvType.CLIENT)
    public ItemStack defaultItem() {
        return new ItemStack(this);
    }

    public enum Tier {
        WOOD(0, 59, 2.0F, 0.0F, 15),
        STONE(1, 131, 4.0F, 1.0F, 5),
        IRON(2, 250, 6.0F, 2.0F, 14),
        DIAMOND(3, 1561, 8.0F, 3.0F, 10),
        GOLD(0, 32, 12.0F, 0.0F, 22);

        private final int level;
        private final int durability;
        private final float miningSpeed;
        private final float attackDamage;
        private final int enchantability;

        Tier(int i, int j, float f, float g, int k) {
            this.level = i;
            this.durability = j;
            this.miningSpeed = f;
            this.attackDamage = g;
            this.enchantability = k;
        }

        public int getDurability() {
            return this.durability;
        }

        public float getMiningSpeed() {
            return this.miningSpeed;
        }

        public float getAttackDamage() {
            return this.attackDamage;
        }

        public int getLevel() {
            return this.level;
        }

        public int getEnchantability() {
            return this.enchantability;
        }

        public Ingredient getRepairIngredient() {
            if (this == STONE) {
                return Ingredient.of(Blocks.COBBLESTONE);
            } else if (this == GOLD) {
                return Ingredient.of(Items.GOLD_INGOT);
            } else if (this == IRON) {
                return Ingredient.of(Items.IRON_INGOT);
            } else {
                return this == DIAMOND
                    ? Ingredient.of(Items.DIAMOND)
                    : Ingredient.of(
                        Blocks.OAK_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.BIRCH_PLANKS, Blocks.JUNGLE_PLANKS, Blocks.ACACIA_PLANKS, Blocks.DARK_OAK_PLANKS
                    );
            }
        }
    }
}

