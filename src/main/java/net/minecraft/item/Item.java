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
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.Tag;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.RayTraceFluidContext;
import net.minecraft.world.World;

public class Item implements ItemLike {
    public static final Map<Block, Item> BLOCK_ITEMS = Maps.newHashMap();
    private static final ItemProperty DAMAGED = (itemStack, world, livingEntity) -> itemStack.isDamaged() ? 1.0F : 0.0F;
    private static final ItemProperty DAMAGE = (itemStack, world, livingEntity) -> MathHelper.clamp(
        (float)itemStack.getDamage() / itemStack.getMaxDamage(), 0.0F, 1.0F
    );
    private static final ItemProperty LEFTHANDED = (itemStack, world, livingEntity) -> livingEntity != null && livingEntity.getMainArm() != Arm.RIGHT
        ? 1.0F
        : 0.0F;
    private static final ItemProperty COOLDOWN = (itemStack, world, livingEntity) -> livingEntity instanceof PlayerEntity
        ? ((PlayerEntity)livingEntity).getItemCooldownManager().getCooldownProgress(itemStack.getItem(), 0.0F)
        : 0.0F;
    protected static final UUID ATTACK_DAMAGE_MODIFIER_UUID = UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF");
    protected static final UUID ATTACK_SPEED_MODIFIER_UUID = UUID.fromString("FA233E1C-4180-4865-B01B-BCCE9785ACA3");
    protected static Random random = new Random();
    private final Map<Identifier, ItemProperty> properties = Maps.newHashMap();
    protected final CreativeModeTab creativeModeTab;
    private final Rarity rarity;
    private final int maxStackSize;
    private final int maxDamage;
    private final Item recipeRemainder;
    @Nullable
    private String key;

    public static int getId(Item item) {
        return item == null ? 0 : Registry.ITEM.getId(item);
    }

    public static Item byId(int i) {
        return Registry.ITEM.get(i);
    }

    @Deprecated
    public static Item byBlock(Block block) {
        Item item = BLOCK_ITEMS.get(block);
        return item == null ? Items.AIR : item;
    }

    public Item(Item.Properties properties) {
        this.addProperty(new Identifier("lefthanded"), LEFTHANDED);
        this.addProperty(new Identifier("cooldown"), COOLDOWN);
        this.creativeModeTab = properties.creativeModeTab;
        this.rarity = properties.rarity;
        this.recipeRemainder = properties.recipeRemainder;
        this.maxDamage = properties.maxDamage;
        this.maxStackSize = properties.maxStackSize;
        if (this.maxDamage > 0) {
            this.addProperty(new Identifier("damaged"), DAMAGED);
            this.addProperty(new Identifier("damage"), DAMAGE);
        }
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

    @Override
    public Item asItem() {
        return this;
    }

    public final void addProperty(Identifier identifier, ItemProperty itemProperty) {
        this.properties.put(identifier, itemProperty);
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

    public final int getMaxStackSize() {
        return this.maxStackSize;
    }

    public final int getMaxDamage() {
        return this.maxDamage;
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

    protected String makeTranslationKey() {
        if (this.key == null) {
            this.key = Utils.makeTranslationKey("item", Registry.ITEM.getKey(this));
        }

        return this.key;
    }

    @Environment(EnvType.CLIENT)
    public Text getName() {
        return new TranslatableText(this.getTranslationKey());
    }

    public String getTranslationKey() {
        return this.makeTranslationKey();
    }

    public String getTranslationKey(ItemStack itemStack) {
        return this.getTranslationKey();
    }

    public boolean shouldSyncNbt() {
        return true;
    }

    @Nullable
    public final Item getRecipeRemainder() {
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

    public Text getName(ItemStack itemStack) {
        return new TranslatableText(this.getTranslationKey(itemStack));
    }

    @Environment(EnvType.CLIENT)
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<Text> list, TooltipFlag tooltipFlag) {
    }

    @Environment(EnvType.CLIENT)
    public boolean hasEnchantmentGlint(ItemStack itemStack) {
        return itemStack.hasEnchantments();
    }

    public Rarity getRarity(ItemStack itemStack) {
        if (!itemStack.hasEnchantments()) {
            return this.rarity;
        }

        switch (this.rarity) {
            case COMMON:
            case UNCOMMON:
                return Rarity.RARE;
            case RARE:
                return Rarity.EPIC;
            case EPIC:
            default:
                return this.rarity;
        }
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
        return world.rayTrace(vec3d, vec3d2, bl ? RayTraceFluidContext.SOURCE_ONLY : RayTraceFluidContext.NEVER, false, false);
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
    public final CreativeModeTab getCreativeModeTab() {
        return this.creativeModeTab;
    }

    public boolean isRepairable(ItemStack itemStack, ItemStack itemStack2) {
        return false;
    }

    public Multimap<String, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot equipmentSlot) {
        return HashMultimap.create();
    }

    public static void init() {
        register(Blocks.AIR, new AirItem(Blocks.AIR, new Item.Properties()));
        register(Blocks.STONE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.GRANITE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.POLISHED_GRANITE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.DIORITE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.POLISHED_DIORITE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.ANDESITE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.POLISHED_ANDESITE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.GRASS_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.DIRT, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.COARSE_DIRT, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.PODZOL, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.COBBLESTONE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.OAK_PLANKS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.SPRUCE_PLANKS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BIRCH_PLANKS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.JUNGLE_PLANKS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.ACACIA_PLANKS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.DARK_OAK_PLANKS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.OAK_SAPLING, CreativeModeTab.DECORATIONS);
        register(Blocks.POTTED_CORNFLOWER, CreativeModeTab.DECORATIONS);
        register(Blocks.BIRCH_SAPLING, CreativeModeTab.DECORATIONS);
        register(Blocks.JUNGLE_SAPLING, CreativeModeTab.DECORATIONS);
        register(Blocks.ACACIA_SAPLING, CreativeModeTab.DECORATIONS);
        register(Blocks.DARK_OAK_SAPLING, CreativeModeTab.DECORATIONS);
        register(Blocks.BEDROCK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.SAND, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.RED_SAND, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.GRAVEL, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.GOLD_ORE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.IRON_ORE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.COAL_ORE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.OAK_LOG, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.SPRUCE_LOG, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BIRCH_LOG, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.JUNGLE_LOG, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.ACACIA_LOG, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.DARK_OAK_LOG, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.STRIPPED_OAK_LOG, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.STRIPPED_SPRUCE_LOG, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.STRIPPED_BIRCH_LOG, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.STRIPPED_JUNGLE_LOG, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.STRIPPED_ACACIA_LOG, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.STRIPPED_DARK_OAK_LOG, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.STRIPPED_OAK_WOOD, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.STRIPPED_SPRUCE_WOOD, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.STRIPPED_BIRCH_WOOD, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.STRIPPED_JUNGLE_WOOD, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.STRIPPED_ACACIA_WOOD, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.STRIPPED_DARK_OAK_WOOD, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.OAK_WOOD, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.SPRUCE_WOOD, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BIRCH_WOOD, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.JUNGLE_WOOD, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.ACACIA_WOOD, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.DARK_OAK_WOOD, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.OAK_LEAVES, CreativeModeTab.DECORATIONS);
        register(Blocks.SPRUCE_LEAVES, CreativeModeTab.DECORATIONS);
        register(Blocks.BIRCH_LEAVES, CreativeModeTab.DECORATIONS);
        register(Blocks.JUNGLE_LEAVES, CreativeModeTab.DECORATIONS);
        register(Blocks.ACACIA_LEAVES, CreativeModeTab.DECORATIONS);
        register(Blocks.DARK_OAK_LEAVES, CreativeModeTab.DECORATIONS);
        register(Blocks.SPONGE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.WET_SPONGE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.GLASS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.LAPIS_ORE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.LAPIS_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.DISPENSER, CreativeModeTab.REDSTONE);
        register(Blocks.SANDSTONE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.CHISELED_SANDSTONE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.CUT_SANDSTONE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.NOTE_BLOCK, CreativeModeTab.REDSTONE);
        register(Blocks.POWERED_RAIL, CreativeModeTab.TRANSPORTATION);
        register(Blocks.DETECTOR_RAIL, CreativeModeTab.TRANSPORTATION);
        register(Blocks.STICKY_PISTON, CreativeModeTab.REDSTONE);
        register(Blocks.WEB, CreativeModeTab.DECORATIONS);
        register(Blocks.GRASS, CreativeModeTab.DECORATIONS);
        register(Blocks.FERN, CreativeModeTab.DECORATIONS);
        register(Blocks.DEADBUSH, CreativeModeTab.DECORATIONS);
        register(Blocks.SEA_GRASS, CreativeModeTab.DECORATIONS);
        register(Blocks.SEA_PICKLE, CreativeModeTab.DECORATIONS);
        register(Blocks.PISTON, CreativeModeTab.REDSTONE);
        register(Blocks.WHITE_WOOL, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.ORANGE_WOOL, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.MAGENTA_WOOL, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.LIGHT_BLUE_WOOL, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.YELLOW_WOOL, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.LIME_WOOL, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.PINK_WOOL, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.GRAY_WOOL, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.LIGHT_GRAY_WOOL, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.CYAN_WOOL, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.PURPLE_WOOL, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BLUE_WOOL, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BROWN_WOOL, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.GREEN_WOOL, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.RED_WOOL, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BLACK_WOOL, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.DANDELION, CreativeModeTab.DECORATIONS);
        register(Blocks.POPPY, CreativeModeTab.DECORATIONS);
        register(Blocks.BLUE_ORCHID, CreativeModeTab.DECORATIONS);
        register(Blocks.ALLIUM, CreativeModeTab.DECORATIONS);
        register(Blocks.AZURE_BLUET, CreativeModeTab.DECORATIONS);
        register(Blocks.RED_TULIP, CreativeModeTab.DECORATIONS);
        register(Blocks.ORANGE_TULIP, CreativeModeTab.DECORATIONS);
        register(Blocks.WHITE_TULIP, CreativeModeTab.DECORATIONS);
        register(Blocks.PINK_TULIP, CreativeModeTab.DECORATIONS);
        register(Blocks.OXEYE_DAISY, CreativeModeTab.DECORATIONS);
        register(Blocks.BROWN_MUSHROOM, CreativeModeTab.DECORATIONS);
        register(Blocks.RED_MUSHROOM, CreativeModeTab.DECORATIONS);
        register(Blocks.GOLD_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.IRON_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.OAK_SLAB, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.SPRUCE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BIRCH_SLAB, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.JUNGLE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.ACACIA_SLAB, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.DARK_OAK_SLAB, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.STONE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.SANDSTONE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.PETRIFIED_OAK_SLAB, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.COBBLESTONE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BRICK_SLAB, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.STONE_BRICK_SLAB, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.NETHER_BRICK_SLAB, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.QUARTZ_SLAB, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.RED_SANDSTONE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.PURPUR_SLAB, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.PRISMARINE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.PRISMARINE_BRICK_SLAB, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.DARK_PRISMARINE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.SMOOTH_QUARTZ, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.SMOOTH_RED_SANDSTONE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.SMOOTH_SANDSTONE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.SMOOTH_STONE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BRICKS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.TNT, CreativeModeTab.REDSTONE);
        register(Blocks.BOOKSHELF, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.MOSSY_COBBLESTONE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.OBSIDIAN, CreativeModeTab.BUILDING_BLOCKS);
        register(new WheatSeedsItem(Blocks.TORCH, Blocks.WALL_TORCH, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(Blocks.END_ROD, CreativeModeTab.DECORATIONS);
        register(Blocks.CHORUS_PLANT, CreativeModeTab.DECORATIONS);
        register(Blocks.CHORUS_FLOWER, CreativeModeTab.DECORATIONS);
        register(Blocks.PURPUR_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.PURPUR_PILLAR, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.PURPUR_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.MOB_SPAWNER);
        register(Blocks.OAK_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.CHEST, CreativeModeTab.DECORATIONS);
        register(Blocks.DIAMOND_ORE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.DIAMOND_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.CRAFTING_TABLE, CreativeModeTab.DECORATIONS);
        register(Blocks.FARMLAND, CreativeModeTab.DECORATIONS);
        register(Blocks.FURNACE, CreativeModeTab.DECORATIONS);
        register(Blocks.LADDER, CreativeModeTab.DECORATIONS);
        register(Blocks.RAIL, CreativeModeTab.TRANSPORTATION);
        register(Blocks.COBBLESTONE_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.LEVER, CreativeModeTab.REDSTONE);
        register(Blocks.STONE_PRESSURE_PLATE, CreativeModeTab.REDSTONE);
        register(Blocks.OAK_PRESSURE_PLATE, CreativeModeTab.REDSTONE);
        register(Blocks.SPRUCE_PRESSURE_PLATE, CreativeModeTab.REDSTONE);
        register(Blocks.BIRCH_PRESSURE_PLATE, CreativeModeTab.REDSTONE);
        register(Blocks.JUNGLE_PRESSURE_PLATE, CreativeModeTab.REDSTONE);
        register(Blocks.ACACIA_PRESSURE_PLATE, CreativeModeTab.REDSTONE);
        register(Blocks.DARK_OAK_PRESSURE_PLATE, CreativeModeTab.REDSTONE);
        register(Blocks.REDSTONE_ORE, CreativeModeTab.BUILDING_BLOCKS);
        register(new WheatSeedsItem(Blocks.REDSTONE_TORCH, Blocks.REDSTONE_WALL_TORCH, new Item.Properties().creativeModeTab(CreativeModeTab.REDSTONE)));
        register(Blocks.STONE_BUTTON, CreativeModeTab.REDSTONE);
        register(Blocks.SNOW_LAYER, CreativeModeTab.DECORATIONS);
        register(Blocks.ICE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.SNOW, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.CACTUS, CreativeModeTab.DECORATIONS);
        register(Blocks.CLAY, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.JUKEBOX, CreativeModeTab.DECORATIONS);
        register(Blocks.FENCE, CreativeModeTab.DECORATIONS);
        register(Blocks.SPRUCE_FENCE, CreativeModeTab.DECORATIONS);
        register(Blocks.BIRCH_FENCE, CreativeModeTab.DECORATIONS);
        register(Blocks.JUNGLE_FENCE, CreativeModeTab.DECORATIONS);
        register(Blocks.ACACIA_FENCE, CreativeModeTab.DECORATIONS);
        register(Blocks.DARK_OAK_FENCE, CreativeModeTab.DECORATIONS);
        register(Blocks.PUMPKIN, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.CARVED_PUMPKIN, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.NETHERRACK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.SOUL_SAND, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.GLOWSTONE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.LIT_PUMPKIN, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.OAK_TRAPDOOR, CreativeModeTab.REDSTONE);
        register(Blocks.SPRUCE_TRAPDOOR, CreativeModeTab.REDSTONE);
        register(Blocks.BIRCH_TRAPDOOR, CreativeModeTab.REDSTONE);
        register(Blocks.JUNGLE_TRAPDOOR, CreativeModeTab.REDSTONE);
        register(Blocks.ACACIA_TRAPDOOR, CreativeModeTab.REDSTONE);
        register(Blocks.DARK_OAK_TRAPDOOR, CreativeModeTab.REDSTONE);
        register(Blocks.INFESTED_STONE, CreativeModeTab.DECORATIONS);
        register(Blocks.INFESTED_COBBLESTONE, CreativeModeTab.DECORATIONS);
        register(Blocks.INFESTED_STONE_BRICKS, CreativeModeTab.DECORATIONS);
        register(Blocks.INFESTED_MOSSY_STONE_BRICKS, CreativeModeTab.DECORATIONS);
        register(Blocks.INFESTED_CRACKED_STONE_BRICKS, CreativeModeTab.DECORATIONS);
        register(Blocks.INFESTED_CHISELED_STONE_BRICKS, CreativeModeTab.DECORATIONS);
        register(Blocks.STONE_BRICKS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.MOSSY_STONE_BRICKS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.CRACKED_STONE_BRICKS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.CHISELED_STONE_BRICKS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BROWN_MUSHROOM_BLOCK, CreativeModeTab.DECORATIONS);
        register(Blocks.RED_MUSHROOM_BLOCK, CreativeModeTab.DECORATIONS);
        register(Blocks.MUSHROOM_STEM, CreativeModeTab.DECORATIONS);
        register(Blocks.IRON_BARS, CreativeModeTab.DECORATIONS);
        register(Blocks.GLASS_PANE, CreativeModeTab.DECORATIONS);
        register(Blocks.MELON_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.VINE, CreativeModeTab.DECORATIONS);
        register(Blocks.FENCE_GATE, CreativeModeTab.REDSTONE);
        register(Blocks.SPRUCE_FENCE_GATE, CreativeModeTab.REDSTONE);
        register(Blocks.BIRCH_FENCE_GATE, CreativeModeTab.REDSTONE);
        register(Blocks.JUNGLE_FENCE_GATE, CreativeModeTab.REDSTONE);
        register(Blocks.ACACIA_FENCE_GATE, CreativeModeTab.REDSTONE);
        register(Blocks.DARK_OAK_FENCE_GATE, CreativeModeTab.REDSTONE);
        register(Blocks.BRICK_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.STONE_BRICK_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.MYCELIUM, CreativeModeTab.BUILDING_BLOCKS);
        register(new LilyPadItem(Blocks.LILY_PAD, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(Blocks.NETHER_BRICKS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.NETHER_BRICK_FENCE, CreativeModeTab.DECORATIONS);
        register(Blocks.NETHER_BRICK_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.ENCHANTING_TABLE, CreativeModeTab.DECORATIONS);
        register(Blocks.END_PORTAL_FRAME, CreativeModeTab.DECORATIONS);
        register(Blocks.END_STONE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.END_BRICKS, CreativeModeTab.BUILDING_BLOCKS);
        register(new BlockItem(Blocks.DRAGON_EGG, new Item.Properties().rarity(Rarity.EPIC)));
        register(Blocks.REDSTONE_LAMP, CreativeModeTab.REDSTONE);
        register(Blocks.SANDSTONE_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.EMERALD_ORE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.ENDER_CHEST, CreativeModeTab.DECORATIONS);
        register(Blocks.TRIPWIRE_HOOK, CreativeModeTab.REDSTONE);
        register(Blocks.EMERALD_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.SPRUCE_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BIRCH_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.JUNGLE_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
        register(new ShulkerBoxItem(Blocks.COMMAND_BLOCK, new Item.Properties().rarity(Rarity.EPIC)));
        register(new BlockItem(Blocks.BEACON, new Item.Properties().creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE)));
        register(Blocks.COBBLESTONE_WALL, CreativeModeTab.DECORATIONS);
        register(Blocks.MOSSY_COBBLESTONE_WALL, CreativeModeTab.DECORATIONS);
        register(Blocks.OAK_BUTTON, CreativeModeTab.REDSTONE);
        register(Blocks.SPRUCE_BUTTON, CreativeModeTab.REDSTONE);
        register(Blocks.BIRCH_BUTTON, CreativeModeTab.REDSTONE);
        register(Blocks.JUNGLE_BUTTON, CreativeModeTab.REDSTONE);
        register(Blocks.ACACIA_BUTTON, CreativeModeTab.REDSTONE);
        register(Blocks.DARK_OAK_BUTTON, CreativeModeTab.REDSTONE);
        register(Blocks.ANVIL, CreativeModeTab.DECORATIONS);
        register(Blocks.CHIPPED_ANVIL, CreativeModeTab.DECORATIONS);
        register(Blocks.DAMAGED_ANVIL, CreativeModeTab.DECORATIONS);
        register(Blocks.TRAPPED_CHEST, CreativeModeTab.REDSTONE);
        register(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE, CreativeModeTab.REDSTONE);
        register(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, CreativeModeTab.REDSTONE);
        register(Blocks.DAYLIGHT_DETECTOR, CreativeModeTab.REDSTONE);
        register(Blocks.REDSTONE_BLOCK, CreativeModeTab.REDSTONE);
        register(Blocks.QUARTZ_ORE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.HOPPER, CreativeModeTab.REDSTONE);
        register(Blocks.CHISELED_QUARTZ_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.QUARTZ_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.QUARTZ_PILLAR, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.QUARTZ_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.ACTIVATOR_RAIL, CreativeModeTab.TRANSPORTATION);
        register(Blocks.DROPPER, CreativeModeTab.REDSTONE);
        register(Blocks.WHITE_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.ORANGE_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.MAGENTA_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.LIGHT_BLUE_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.YELLOW_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.LIME_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.PINK_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.GRAY_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.LIGHT_GRAY_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.CYAN_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.PURPLE_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BLUE_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BROWN_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.GREEN_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.RED_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BLACK_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BARRIER);
        register(Blocks.IRON_TRAPDOOR, CreativeModeTab.REDSTONE);
        register(Blocks.HAY, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.WHITE_CARPET, CreativeModeTab.DECORATIONS);
        register(Blocks.ORANGE_CARPET, CreativeModeTab.DECORATIONS);
        register(Blocks.MAGENTA_CARPET, CreativeModeTab.DECORATIONS);
        register(Blocks.LIGHT_BLUE_CARPET, CreativeModeTab.DECORATIONS);
        register(Blocks.YELLOW_CARPET, CreativeModeTab.DECORATIONS);
        register(Blocks.LIME_CARPET, CreativeModeTab.DECORATIONS);
        register(Blocks.PINK_CARPET, CreativeModeTab.DECORATIONS);
        register(Blocks.GRAY_CARPET, CreativeModeTab.DECORATIONS);
        register(Blocks.LIGHT_GRAY_CARPET, CreativeModeTab.DECORATIONS);
        register(Blocks.CYAN_CARPET, CreativeModeTab.DECORATIONS);
        register(Blocks.PURPLE_CARPET, CreativeModeTab.DECORATIONS);
        register(Blocks.BLUE_CARPET, CreativeModeTab.DECORATIONS);
        register(Blocks.BROWN_CARPET, CreativeModeTab.DECORATIONS);
        register(Blocks.GREEN_CARPET, CreativeModeTab.DECORATIONS);
        register(Blocks.RED_CARPET, CreativeModeTab.DECORATIONS);
        register(Blocks.BLACK_CARPET, CreativeModeTab.DECORATIONS);
        register(Blocks.HARDENED_CLAY, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.COAL_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.PACKED_ICE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.ACACIA_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.DARK_OAK_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.SLIME, CreativeModeTab.DECORATIONS);
        register(Blocks.GRASS_PATH, CreativeModeTab.DECORATIONS);
        register(new DoubleBlockItem(Blocks.SUNFLOWER, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new DoubleBlockItem(Blocks.LILAC, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new DoubleBlockItem(Blocks.ROSE_BUSH, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new DoubleBlockItem(Blocks.PEONY, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new DoubleBlockItem(Blocks.TALL_GRASS, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new DoubleBlockItem(Blocks.LARGE_FERN, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(Blocks.WHITE_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.ORANGE_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.MAGENTA_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.LIGHT_BLUE_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.YELLOW_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.LIME_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.PINK_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.GRAY_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.LIGHT_GRAY_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.CYAN_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.PURPLE_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BLUE_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BROWN_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.GREEN_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.RED_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BLACK_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.WHITE_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
        register(Blocks.ORANGE_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
        register(Blocks.MAGENTA_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
        register(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
        register(Blocks.YELLOW_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
        register(Blocks.LIME_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
        register(Blocks.PINK_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
        register(Blocks.GRAY_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
        register(Blocks.LIGHT_GRAY_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
        register(Blocks.CYAN_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
        register(Blocks.PURPLE_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
        register(Blocks.BLUE_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
        register(Blocks.BROWN_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
        register(Blocks.GREEN_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
        register(Blocks.RED_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
        register(Blocks.BLACK_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
        register(Blocks.PRISMARINE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.PRISMARINE_BRICKS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.DARK_PRISMARINE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.PRISMARINE_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.PRISMARINE_BRICK_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.DARK_PRISMARINE_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.SEA_LANTERN, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.RED_SANDSTONE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.CHISELED_RED_SANDSTONE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.CUT_RED_SANDSTONE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.RED_SANDSTONE_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
        register(new ShulkerBoxItem(Blocks.REPEATING_COMMAND_BLOCK, new Item.Properties().rarity(Rarity.EPIC)));
        register(new ShulkerBoxItem(Blocks.CHAIN_COMMAND_BLOCK, new Item.Properties().rarity(Rarity.EPIC)));
        register(Blocks.MAGMA, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.NETHER_WART_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.RED_NETHER_BRICK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BONE_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.STRUCTURE_VOID);
        register(Blocks.OBSERVER, CreativeModeTab.REDSTONE);
        register(new BlockItem(Blocks.SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BlockItem(Blocks.WHITE_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BlockItem(Blocks.ORANGE_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BlockItem(Blocks.MAGENTA_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BlockItem(Blocks.LIGHT_BLUE_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BlockItem(Blocks.YELLOW_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BlockItem(Blocks.LIME_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BlockItem(Blocks.PINK_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BlockItem(Blocks.GRAY_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BlockItem(Blocks.SILVER_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BlockItem(Blocks.CYAN_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BlockItem(Blocks.PURPLE_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BlockItem(Blocks.BLUE_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BlockItem(Blocks.BROWN_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BlockItem(Blocks.GREEN_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BlockItem(Blocks.RED_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BlockItem(Blocks.BLACK_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(Blocks.WHITE_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
        register(Blocks.ORANGE_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
        register(Blocks.MAGENTA_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
        register(Blocks.LIGHT_BLUE_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
        register(Blocks.YELLOW_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
        register(Blocks.LIME_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
        register(Blocks.PINK_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
        register(Blocks.GRAY_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
        register(Blocks.SILVER_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
        register(Blocks.CYAN_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
        register(Blocks.PURPLE_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
        register(Blocks.BLUE_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
        register(Blocks.BROWN_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
        register(Blocks.GREEN_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
        register(Blocks.RED_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
        register(Blocks.BLACK_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
        register(Blocks.WHITE_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.ORANGE_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.MAGENTA_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.LIGHT_BLUE_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.YELLOW_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.LIME_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.PINK_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.GRAY_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.LIGHT_GRAY_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.CYAN_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.PURPLE_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BLUE_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BROWN_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.GREEN_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.RED_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BLACK_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.WHITE_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.ORANGE_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.MAGENTA_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.LIGHT_BLUE_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.YELLOW_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.LIME_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.PINK_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.GRAY_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.LIGHT_GRAY_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.CYAN_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.PURPLE_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BLUE_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BROWN_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.GREEN_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.RED_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BLACK_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.TURTLE_EGG, CreativeModeTab.MISC);
        register(Blocks.DEAD_TUBE_CORAL_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.DEAD_BRAIN_CORAL_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.DEAD_BUBBLE_CORAL_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.DEAD_FIRE_CORAL_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.DEAD_HORN_CORAL_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.TUBE_CORAL_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BRAIN_CORAL_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.BUBBLE_CORAL_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.FIRE_CORAL_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.HORN_CORAL_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
        register(Blocks.TUBE_CORAL, CreativeModeTab.DECORATIONS);
        register(Blocks.BRAIN_CORAL, CreativeModeTab.DECORATIONS);
        register(Blocks.BUBBLE_CORAL, CreativeModeTab.DECORATIONS);
        register(Blocks.FIRE_CORAL, CreativeModeTab.DECORATIONS);
        register(Blocks.HORN_CORAL, CreativeModeTab.DECORATIONS);
        register(Blocks.DEAD_BRAIN_CORAL, CreativeModeTab.DECORATIONS);
        register(Blocks.DEAD_BUBBLE_CORAL, CreativeModeTab.DECORATIONS);
        register(Blocks.DEAD_FIRE_CORAL, CreativeModeTab.DECORATIONS);
        register(Blocks.DEAD_HORN_CORAL, CreativeModeTab.DECORATIONS);
        register(Blocks.DEAD_TUBE_CORAL, CreativeModeTab.DECORATIONS);
        register(new WheatSeedsItem(Blocks.TUBE_CORAL_FAN, Blocks.TUBE_CORAL_WALL_FAN, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new WheatSeedsItem(Blocks.BRAIN_CORAL_FAN, Blocks.BRAIN_CORAL_WALL_FAN, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new WheatSeedsItem(Blocks.BUBBLE_CORAL_FAN, Blocks.BUBBLE_CORAL_WALL_FAN, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new WheatSeedsItem(Blocks.FIRE_CORAL_FAN, Blocks.FIRE_CORAL_WALL_FAN, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new WheatSeedsItem(Blocks.HORN_CORAL_FAN, Blocks.HORN_CORAL_WALL_FAN, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(
            new WheatSeedsItem(Blocks.DEAD_TUBE_CORAL_FAN, Blocks.DEAD_TUBE_CORAL_WALL_FAN, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS))
        );
        register(
            new WheatSeedsItem(
                Blocks.DEAD_BRAIN_CORAL_FAN, Blocks.DEAD_BRAIN_CORAL_WALL_FAN, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)
            )
        );
        register(
            new WheatSeedsItem(
                Blocks.DEAD_BUBBLE_CORAL_FAN, Blocks.DEAD_BUBBLE_CORAL_WALL_FAN, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)
            )
        );
        register(
            new WheatSeedsItem(Blocks.DEAD_FIRE_CORAL_FAN, Blocks.DEAD_FIRE_CORAL_WALL_FAN, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS))
        );
        register(
            new WheatSeedsItem(Blocks.DEAD_HORN_CORAL_FAN, Blocks.DEAD_HORN_CORAL_WALL_FAN, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS))
        );
        register(Blocks.BLUE_ICE, CreativeModeTab.BUILDING_BLOCKS);
        register(new BlockItem(Blocks.CONDUIT, new Item.Properties().creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE)));
        register(new DoubleBlockItem(Blocks.IRON_DOOR, new Item.Properties().creativeModeTab(CreativeModeTab.REDSTONE)));
        register(new DoubleBlockItem(Blocks.WOODEN_DOOR, new Item.Properties().creativeModeTab(CreativeModeTab.REDSTONE)));
        register(new DoubleBlockItem(Blocks.SPRUCE_DOOR, new Item.Properties().creativeModeTab(CreativeModeTab.REDSTONE)));
        register(new DoubleBlockItem(Blocks.BIRCH_DOOR, new Item.Properties().creativeModeTab(CreativeModeTab.REDSTONE)));
        register(new DoubleBlockItem(Blocks.JUNGLE_DOOR, new Item.Properties().creativeModeTab(CreativeModeTab.REDSTONE)));
        register(new DoubleBlockItem(Blocks.ACACIA_DOOR, new Item.Properties().creativeModeTab(CreativeModeTab.REDSTONE)));
        register(new DoubleBlockItem(Blocks.DARK_OAK_DOOR, new Item.Properties().creativeModeTab(CreativeModeTab.REDSTONE)));
        register(Blocks.REPEATER, CreativeModeTab.REDSTONE);
        register(Blocks.COMPARATOR, CreativeModeTab.REDSTONE);
        register(new ShulkerBoxItem(Blocks.STRUCTURE_BLOCK, new Item.Properties().rarity(Rarity.EPIC)));
        register("turtle_helmet", new ArmorItem(BuiltInArmorTiers.TURTLE, EquipmentSlot.HEAD, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT)));
        register("scute", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("iron_shovel", new ShovelItem(BuiltInTiers.IRON, 1.5F, -3.0F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
        register("iron_pickaxe", new PickaxeItem(BuiltInTiers.IRON, 1, -2.8F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
        register("iron_axe", new AxeItem(BuiltInTiers.IRON, 6.0F, -3.1F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
        register("flint_and_steel", new FlintAndSteelItem(new Item.Properties().maxDamageUnstackable(64).creativeModeTab(CreativeModeTab.TOOLS)));
        register("apple", new FoodItem(4, 0.3F, false, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)));
        register("bow", new BowItem(new Item.Properties().maxDamageUnstackable(384).creativeModeTab(CreativeModeTab.COMBAT)));
        register("arrow", new ArrowItem(new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT)));
        register("coal", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("charcoal", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("diamond", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("iron_ingot", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("gold_ingot", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("iron_sword", new SwordItem(BuiltInTiers.IRON, 3, -2.4F, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT)));
        register("wooden_sword", new SwordItem(BuiltInTiers.WOOD, 3, -2.4F, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT)));
        register("wooden_shovel", new ShovelItem(BuiltInTiers.WOOD, 1.5F, -3.0F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
        register("wooden_pickaxe", new PickaxeItem(BuiltInTiers.WOOD, 1, -2.8F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
        register("wooden_axe", new AxeItem(BuiltInTiers.WOOD, 6.0F, -3.2F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
        register("stone_sword", new SwordItem(BuiltInTiers.STONE, 3, -2.4F, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT)));
        register("stone_shovel", new ShovelItem(BuiltInTiers.STONE, 1.5F, -3.0F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
        register("stone_pickaxe", new PickaxeItem(BuiltInTiers.STONE, 1, -2.8F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
        register("stone_axe", new AxeItem(BuiltInTiers.STONE, 7.0F, -3.2F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
        register("diamond_sword", new SwordItem(BuiltInTiers.DIAMOND, 3, -2.4F, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT)));
        register("diamond_shovel", new ShovelItem(BuiltInTiers.DIAMOND, 1.5F, -3.0F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
        register("diamond_pickaxe", new PickaxeItem(BuiltInTiers.DIAMOND, 1, -2.8F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
        register("diamond_axe", new AxeItem(BuiltInTiers.DIAMOND, 5.0F, -3.0F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
        register("stick", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("bowl", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("mushroom_stew", new StewItem(6, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.FOOD)));
        register("golden_sword", new SwordItem(BuiltInTiers.GOLD, 3, -2.4F, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT)));
        register("golden_shovel", new ShovelItem(BuiltInTiers.GOLD, 1.5F, -3.0F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
        register("golden_pickaxe", new PickaxeItem(BuiltInTiers.GOLD, 1, -2.8F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
        register("golden_axe", new AxeItem(BuiltInTiers.GOLD, 6.0F, -3.0F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
        register("string", new ItemNameBlockItem(new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("feather", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("gunpowder", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("wooden_hoe", new HoeItem(BuiltInTiers.WOOD, -3.0F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
        register("stone_hoe", new HoeItem(BuiltInTiers.STONE, -2.0F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
        register("iron_hoe", new HoeItem(BuiltInTiers.IRON, -1.0F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
        register("diamond_hoe", new HoeItem(BuiltInTiers.DIAMOND, 0.0F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
        register("golden_hoe", new HoeItem(BuiltInTiers.GOLD, -3.0F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
        register("wheat_seeds", new PlaceableItem(Blocks.WHEAT, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("wheat", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("bread", new FoodItem(5, 0.6F, false, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)));
        register(
            "leather_helmet",
            new DyeableArmorItem(BuiltInArmorTiers.LEATHER, EquipmentSlot.HEAD, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
        );
        register(
            "leather_chestplate",
            new DyeableArmorItem(BuiltInArmorTiers.LEATHER, EquipmentSlot.CHEST, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
        );
        register(
            "leather_leggings",
            new DyeableArmorItem(BuiltInArmorTiers.LEATHER, EquipmentSlot.LEGS, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
        );
        register(
            "leather_boots", new DyeableArmorItem(BuiltInArmorTiers.LEATHER, EquipmentSlot.FEET, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
        );
        register("chainmail_helmet", new ArmorItem(BuiltInArmorTiers.CHAIN, EquipmentSlot.HEAD, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT)));
        register(
            "chainmail_chestplate", new ArmorItem(BuiltInArmorTiers.CHAIN, EquipmentSlot.CHEST, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
        );
        register(
            "chainmail_leggings", new ArmorItem(BuiltInArmorTiers.CHAIN, EquipmentSlot.LEGS, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
        );
        register("chainmail_boots", new ArmorItem(BuiltInArmorTiers.CHAIN, EquipmentSlot.FEET, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT)));
        register("iron_helmet", new ArmorItem(BuiltInArmorTiers.IRON, EquipmentSlot.HEAD, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT)));
        register("iron_chestplate", new ArmorItem(BuiltInArmorTiers.IRON, EquipmentSlot.CHEST, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT)));
        register("iron_leggings", new ArmorItem(BuiltInArmorTiers.IRON, EquipmentSlot.LEGS, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT)));
        register("iron_boots", new ArmorItem(BuiltInArmorTiers.IRON, EquipmentSlot.FEET, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT)));
        register("diamond_helmet", new ArmorItem(BuiltInArmorTiers.DIAMOND, EquipmentSlot.HEAD, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT)));
        register(
            "diamond_chestplate", new ArmorItem(BuiltInArmorTiers.DIAMOND, EquipmentSlot.CHEST, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
        );
        register(
            "diamond_leggings", new ArmorItem(BuiltInArmorTiers.DIAMOND, EquipmentSlot.LEGS, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
        );
        register("diamond_boots", new ArmorItem(BuiltInArmorTiers.DIAMOND, EquipmentSlot.FEET, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT)));
        register("golden_helmet", new ArmorItem(BuiltInArmorTiers.GOLD, EquipmentSlot.HEAD, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT)));
        register("golden_chestplate", new ArmorItem(BuiltInArmorTiers.GOLD, EquipmentSlot.CHEST, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT)));
        register("golden_leggings", new ArmorItem(BuiltInArmorTiers.GOLD, EquipmentSlot.LEGS, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT)));
        register("golden_boots", new ArmorItem(BuiltInArmorTiers.GOLD, EquipmentSlot.FEET, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT)));
        register("flint", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("porkchop", new FoodItem(3, 0.3F, true, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)));
        register("cooked_porkchop", new FoodItem(8, 0.8F, true, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)));
        register("painting", new DecorationItem(PaintingEntity.class, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(
            "golden_apple",
            new GoldenAppleItem(4, 1.2F, false, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).rarity(Rarity.RARE)).setAlwaysEdible()
        );
        register(
            "enchanted_golden_apple",
            new EnchantedGoldenAppleItem(4, 1.2F, false, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).rarity(Rarity.EPIC)).setAlwaysEdible()
        );
        register("sign", new SignItem(new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS)));
        Item item = new BucketItem(Fluids.EMPTY, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.MISC));
        register("bucket", item);
        register(
            "water_bucket", new BucketItem(Fluids.WATER, new Item.Properties().recipeRemainder(item).maxStackSize(1).creativeModeTab(CreativeModeTab.MISC))
        );
        register("lava_bucket", new BucketItem(Fluids.LAVA, new Item.Properties().recipeRemainder(item).maxStackSize(1).creativeModeTab(CreativeModeTab.MISC)));
        register(
            "minecart", new MinecartItem(MinecartEntity.Type.RIDEABLE, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.TRANSPORTATION))
        );
        register("saddle", new SaddleItem(new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.TRANSPORTATION)));
        register("redstone", new BlockItem(Blocks.REDSTONE_WIRE, new Item.Properties().creativeModeTab(CreativeModeTab.REDSTONE)));
        register("snowball", new SnowballItem(new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.MISC)));
        register("oak_boat", new BoatItem(BoatEntity.Type.OAK, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.TRANSPORTATION)));
        register("leather", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("milk_bucket", new MilkBucketItem(new Item.Properties().recipeRemainder(item).maxStackSize(1).creativeModeTab(CreativeModeTab.MISC)));
        register(
            "pufferfish_bucket",
            new FishBucketItem(EntityType.PUFFERFISH, Fluids.WATER, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC))
        );
        register(
            "salmon_bucket", new FishBucketItem(EntityType.SALMON, Fluids.WATER, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC))
        );
        register("cod_bucket", new FishBucketItem(EntityType.COD, Fluids.WATER, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC)));
        register(
            "tropical_fish_bucket",
            new FishBucketItem(EntityType.TROPICAL_FISH, Fluids.WATER, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC))
        );
        register("brick", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("clay_ball", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register(Blocks.REEDS, CreativeModeTab.MISC);
        register(Blocks.KELP, CreativeModeTab.MISC);
        register(Blocks.DRIED_KELP_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
        register("paper", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("book", new BookItem(new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("slime_ball", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register(
            "chest_minecart",
            new MinecartItem(MinecartEntity.Type.CHEST, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.TRANSPORTATION))
        );
        register(
            "furnace_minecart",
            new MinecartItem(MinecartEntity.Type.FURNACE, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.TRANSPORTATION))
        );
        register("egg", new EggItem(new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.MATERIALS)));
        register("compass", new CompassItem(new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
        register("fishing_rod", new FishingRodItem(new Item.Properties().maxDamageUnstackable(64).creativeModeTab(CreativeModeTab.TOOLS)));
        register("clock", new ClockItem(new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
        register("glowstone_dust", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("cod", new FishItem(FishItem.Type.COD, false, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)));
        register("salmon", new FishItem(FishItem.Type.SALMON, false, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)));
        register("tropical_fish", new FishItem(FishItem.Type.CLOWNFISH, false, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)));
        register("pufferfish", new FishItem(FishItem.Type.PUFFERFISH, false, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)));
        register("cooked_cod", new FishItem(FishItem.Type.COD, true, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)));
        register("cooked_salmon", new FishItem(FishItem.Type.SALMON, true, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)));
        register("ink_sac", new DyeItem(DyeColor.BLACK, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("rose_red", new DyeItem(DyeColor.RED, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("cactus_green", new DyeItem(DyeColor.GREEN, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("cocoa_beans", new CocoaBeansItem(DyeColor.BROWN, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("lapis_lazuli", new DyeItem(DyeColor.BLUE, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("purple_dye", new DyeItem(DyeColor.PURPLE, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("cyan_dye", new DyeItem(DyeColor.CYAN, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("light_gray_dye", new DyeItem(DyeColor.SILVER, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("gray_dye", new DyeItem(DyeColor.GRAY, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("pink_dye", new DyeItem(DyeColor.PINK, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("lime_dye", new DyeItem(DyeColor.LIME, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("dandelion_yellow", new DyeItem(DyeColor.YELLOW, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("light_blue_dye", new DyeItem(DyeColor.LIGHT_BLUE, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("magenta_dye", new DyeItem(DyeColor.MAGENTA, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("orange_dye", new DyeItem(DyeColor.ORANGE, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("bone_meal", new BoneMealItem(DyeColor.WHITE, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("bone", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("sugar", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register(new BlockItem(Blocks.CAKE, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.FOOD)));
        register(new BedItem(Blocks.WHITE_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BedItem(Blocks.ORANGE_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BedItem(Blocks.MAGENTA_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BedItem(Blocks.LIGHT_BLUE_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BedItem(Blocks.YELLOW_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BedItem(Blocks.LIME_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BedItem(Blocks.PINK_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BedItem(Blocks.GRAY_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BedItem(Blocks.LIGHT_GRAY_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BedItem(Blocks.CYAN_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BedItem(Blocks.PURPLE_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BedItem(Blocks.BLUE_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BedItem(Blocks.BROWN_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BedItem(Blocks.GREEN_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BedItem(Blocks.RED_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(new BedItem(Blocks.BLACK_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register("cookie", new FoodItem(2, 0.1F, false, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)));
        register("filled_map", new FilledMapItem(new Item.Properties()));
        register("shears", new ShearsItem(new Item.Properties().maxDamageUnstackable(238).creativeModeTab(CreativeModeTab.TOOLS)));
        register("melon_slice", new FoodItem(2, 0.3F, false, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)));
        register("dried_kelp", new FoodItem(1, 0.3F, false, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)).setLarge());
        register("pumpkin_seeds", new PlaceableItem(Blocks.PUMPKIN_STEM, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("melon_seeds", new PlaceableItem(Blocks.MELON_STEM, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("beef", new FoodItem(3, 0.3F, true, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)));
        register("cooked_beef", new FoodItem(8, 0.8F, true, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)));
        register(
            "chicken",
            new FoodItem(2, 0.3F, true, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD))
                .setStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER, 600, 0), 0.3F)
        );
        register("cooked_chicken", new FoodItem(6, 0.6F, true, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)));
        register(
            "rotten_flesh",
            new FoodItem(4, 0.1F, true, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD))
                .setStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER, 600, 0), 0.8F)
        );
        register("ender_pearl", new EnderPearlItem(new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.MISC)));
        register("blaze_rod", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("ghast_tear", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.BREWING)));
        register("gold_nugget", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("nether_wart", new PlaceableItem(Blocks.NETHER_WART, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("potion", new PotionItem(new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.BREWING)));
        Item item2 = new GlassBottleItem(new Item.Properties().creativeModeTab(CreativeModeTab.BREWING));
        register("glass_bottle", item2);
        register(
            "spider_eye",
            new FoodItem(2, 0.8F, false, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD))
                .setStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 100, 0), 1.0F)
        );
        register("fermented_spider_eye", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.BREWING)));
        register("blaze_powder", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.BREWING)));
        register("magma_cream", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.BREWING)));
        register(Blocks.BREWING_STAND, CreativeModeTab.BREWING);
        register(Blocks.CAULDRON, CreativeModeTab.BREWING);
        register("ender_eye", new EnderEyeItem(new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("glistering_melon_slice", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.BREWING)));
        register("bat_spawn_egg", new SpawnEggItem(EntityType.BAT, 4996656, 986895, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("blaze_spawn_egg", new SpawnEggItem(EntityType.BLAZE, 16167425, 16775294, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register(
            "cave_spider_spawn_egg", new SpawnEggItem(EntityType.CAVE_SPIDER, 803406, 11013646, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
        );
        register("chicken_spawn_egg", new SpawnEggItem(EntityType.CHICKEN, 10592673, 16711680, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("cod_spawn_egg", new SpawnEggItem(EntityType.COD, 12691306, 15058059, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("cow_spawn_egg", new SpawnEggItem(EntityType.COW, 4470310, 10592673, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("creeper_spawn_egg", new SpawnEggItem(EntityType.CREEPER, 894731, 0, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("dolphin_spawn_egg", new SpawnEggItem(EntityType.DOLPHIN, 2243405, 16382457, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("donkey_spawn_egg", new SpawnEggItem(EntityType.DONKEY, 5457209, 8811878, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("drowned_spawn_egg", new SpawnEggItem(EntityType.DROWNED, 9433559, 7969893, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register(
            "elder_guardian_spawn_egg",
            new SpawnEggItem(EntityType.ELDER_GUARDIAN, 13552826, 7632531, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
        );
        register("enderman_spawn_egg", new SpawnEggItem(EntityType.ENDERMAN, 1447446, 0, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("endermite_spawn_egg", new SpawnEggItem(EntityType.ENDERMITE, 1447446, 7237230, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register(
            "evoker_spawn_egg", new SpawnEggItem(EntityType.EVOCATION_ILLAGER, 9804699, 1973274, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
        );
        register("ghast_spawn_egg", new SpawnEggItem(EntityType.GHAST, 16382457, 12369084, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("guardian_spawn_egg", new SpawnEggItem(EntityType.GUARDIAN, 5931634, 15826224, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("horse_spawn_egg", new SpawnEggItem(EntityType.HORSE, 12623485, 15656192, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("husk_spawn_egg", new SpawnEggItem(EntityType.HUSK, 7958625, 15125652, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("llama_spawn_egg", new SpawnEggItem(EntityType.LLAMA, 12623485, 10051392, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register(
            "magma_cube_spawn_egg", new SpawnEggItem(EntityType.MAGMA_CUBE, 3407872, 16579584, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
        );
        register("mooshroom_spawn_egg", new SpawnEggItem(EntityType.MOOSHROOM, 10489616, 12040119, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("mule_spawn_egg", new SpawnEggItem(EntityType.MULE, 1769984, 5321501, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("ocelot_spawn_egg", new SpawnEggItem(EntityType.OCELOT, 15720061, 5653556, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("parrot_spawn_egg", new SpawnEggItem(EntityType.PARROT, 894731, 16711680, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("phantom_spawn_egg", new SpawnEggItem(EntityType.PHANTOM, 4411786, 8978176, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("pig_spawn_egg", new SpawnEggItem(EntityType.PIG, 15771042, 14377823, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register(
            "polar_bear_spawn_egg", new SpawnEggItem(EntityType.POLAR_BEAR, 15921906, 9803152, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
        );
        register(
            "pufferfish_spawn_egg", new SpawnEggItem(EntityType.PUFFERFISH, 16167425, 3654642, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
        );
        register("rabbit_spawn_egg", new SpawnEggItem(EntityType.RABBIT, 10051392, 7555121, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("salmon_spawn_egg", new SpawnEggItem(EntityType.SALMON, 10489616, 951412, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("sheep_spawn_egg", new SpawnEggItem(EntityType.SHEEP, 15198183, 16758197, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("shulker_spawn_egg", new SpawnEggItem(EntityType.SHULKER, 9725844, 5060690, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("silverfish_spawn_egg", new SpawnEggItem(EntityType.SILVERFISH, 7237230, 3158064, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("skeleton_spawn_egg", new SpawnEggItem(EntityType.SKELETON, 12698049, 4802889, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register(
            "skeleton_horse_spawn_egg",
            new SpawnEggItem(EntityType.SKELETON_HORSE, 6842447, 15066584, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
        );
        register("slime_spawn_egg", new SpawnEggItem(EntityType.SLIME, 5349438, 8306542, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("spider_spawn_egg", new SpawnEggItem(EntityType.SPIDER, 3419431, 11013646, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("squid_spawn_egg", new SpawnEggItem(EntityType.SQUID, 2243405, 7375001, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("stray_spawn_egg", new SpawnEggItem(EntityType.STRAY, 6387319, 14543594, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register(
            "tropical_fish_spawn_egg",
            new SpawnEggItem(EntityType.TROPICAL_FISH, 15690005, 16775663, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
        );
        register("turtle_spawn_egg", new SpawnEggItem(EntityType.TURTLE, 15198183, 44975, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("vex_spawn_egg", new SpawnEggItem(EntityType.VEX, 8032420, 15265265, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("villager_spawn_egg", new SpawnEggItem(EntityType.VILLAGER, 5651507, 12422002, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register(
            "vindicator_spawn_egg",
            new SpawnEggItem(EntityType.VINDICATION_ILLAGER, 9804699, 2580065, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
        );
        register("witch_spawn_egg", new SpawnEggItem(EntityType.WITCH, 3407872, 5349438, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register(
            "wither_skeleton_spawn_egg",
            new SpawnEggItem(EntityType.WITHER_SKELETON, 1315860, 4672845, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
        );
        register("wolf_spawn_egg", new SpawnEggItem(EntityType.WOLF, 14144467, 13545366, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("zombie_spawn_egg", new SpawnEggItem(EntityType.ZOMBIE, 44975, 7969893, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register(
            "zombie_horse_spawn_egg", new SpawnEggItem(EntityType.ZOMBIE_HORSE, 3232308, 9945732, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
        );
        register(
            "zombie_pigman_spawn_egg",
            new SpawnEggItem(EntityType.ZOMBIE_PIGMAN, 15373203, 5009705, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
        );
        register(
            "zombie_villager_spawn_egg",
            new SpawnEggItem(EntityType.ZOMBIE_VILLAGER, 5651507, 7969893, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
        );
        register("experience_bottle", new ExperienceBottleItem(new Item.Properties().creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.UNCOMMON)));
        register("fire_charge", new FireChargeItem(new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("writable_book", new BookAndQuillItem(new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC)));
        register("written_book", new WrittenBookItem(new Item.Properties().maxStackSize(16)));
        register("emerald", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("item_frame", new ItemFrameItem(new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)));
        register(Blocks.FLOWER_POT, CreativeModeTab.DECORATIONS);
        register("carrot", new CropItem(3, 0.6F, Blocks.CARROTS, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)));
        register("potato", new CropItem(1, 0.3F, Blocks.POTATOES, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)));
        register("baked_potato", new FoodItem(5, 0.6F, false, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)));
        register(
            "poisonous_potato",
            new FoodItem(2, 0.3F, false, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD))
                .setStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 100, 0), 0.6F)
        );
        register("map", new EmptyMapItem(new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("golden_carrot", new FoodItem(6, 1.2F, false, new Item.Properties().creativeModeTab(CreativeModeTab.BREWING)));
        register(
            new WheatSeedsItem(
                Blocks.SKELETON_SKULL, Blocks.SKELETON_WALL_SKULL, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS).rarity(Rarity.UNCOMMON)
            )
        );
        register(
            new WheatSeedsItem(
                Blocks.WITHER_SKELETON_SKULL,
                Blocks.WITHER_SKELETON_WALL_SKULL,
                new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS).rarity(Rarity.UNCOMMON)
            )
        );
        register(
            new SkullItem(
                Blocks.PLAYER_HEAD, Blocks.PLAYER_WALL_HEAD, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS).rarity(Rarity.UNCOMMON)
            )
        );
        register(
            new WheatSeedsItem(
                Blocks.ZOMBIE_HEAD, Blocks.ZOMBIE_WALL_HEAD, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS).rarity(Rarity.UNCOMMON)
            )
        );
        register(
            new WheatSeedsItem(
                Blocks.CREEPER_HEAD, Blocks.CREEPER_WALL_HEAD, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS).rarity(Rarity.UNCOMMON)
            )
        );
        register(
            new WheatSeedsItem(
                Blocks.DRAGON_HEAD, Blocks.DRAGON_WALL_HEAD, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS).rarity(Rarity.UNCOMMON)
            )
        );
        register("carrot_on_a_stick", new CarrotOnAStickItem(new Item.Properties().maxDamageUnstackable(25).creativeModeTab(CreativeModeTab.TRANSPORTATION)));
        register("nether_star", new NetherStarItem(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS).rarity(Rarity.UNCOMMON)));
        register("pumpkin_pie", new FoodItem(8, 0.3F, false, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)));
        register("firework_rocket", new FireworksItem(new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("firework_star", new FireworksChargeItem(new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
        register("enchanted_book", new EnchantedBookItem(new Item.Properties().maxStackSize(1).rarity(Rarity.UNCOMMON)));
        register("nether_brick", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("quartz", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register(
            "tnt_minecart", new MinecartItem(MinecartEntity.Type.TNT, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.TRANSPORTATION))
        );
        register(
            "hopper_minecart",
            new MinecartItem(MinecartEntity.Type.HOPPER, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.TRANSPORTATION))
        );
        register("prismarine_shard", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("prismarine_crystals", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("rabbit", new FoodItem(3, 0.3F, true, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)));
        register("cooked_rabbit", new FoodItem(5, 0.6F, true, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)));
        register("rabbit_stew", new StewItem(10, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.FOOD)));
        register("rabbit_foot", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.BREWING)));
        register("rabbit_hide", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("armor_stand", new ArmorStandItem(new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS)));
        register("iron_horse_armor", new Item(new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC)));
        register("golden_horse_armor", new Item(new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC)));
        register("diamond_horse_armor", new Item(new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC)));
        register("lead", new LeadItem(new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
        register("name_tag", new NameTagItem(new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
        register("command_block_minecart", new MinecartItem(MinecartEntity.Type.COMMAND_BLOCK, new Item.Properties().maxStackSize(1)));
        register("mutton", new FoodItem(2, 0.3F, true, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)));
        register("cooked_mutton", new FoodItem(6, 0.8F, true, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)));
        register(
            "white_banner",
            new BannerItem(Blocks.WHITE_BANNER, Blocks.WHITE_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
        );
        register(
            "orange_banner",
            new BannerItem(Blocks.ORANGE_BANNER, Blocks.ORANGE_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
        );
        register(
            "magenta_banner",
            new BannerItem(
                Blocks.MAGENTA_BANNER, Blocks.MAGENTA_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS)
            )
        );
        register(
            "light_blue_banner",
            new BannerItem(
                Blocks.LIGHT_BLUE_BANNER, Blocks.LIGHT_BLUE_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS)
            )
        );
        register(
            "yellow_banner",
            new BannerItem(Blocks.YELLOW_BANNER, Blocks.YELLOW_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
        );
        register(
            "lime_banner",
            new BannerItem(Blocks.LIME_BANNER, Blocks.LIME_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
        );
        register(
            "pink_banner",
            new BannerItem(Blocks.PINK_BANNER, Blocks.PINK_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
        );
        register(
            "gray_banner",
            new BannerItem(Blocks.GRAY_BANNER, Blocks.GRAY_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
        );
        register(
            "light_gray_banner",
            new BannerItem(
                Blocks.LIGHT_GRAY_BANNER, Blocks.LIGHT_GRAY_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS)
            )
        );
        register(
            "cyan_banner",
            new BannerItem(Blocks.CYAN_BANNER, Blocks.CYAN_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
        );
        register(
            "purple_banner",
            new BannerItem(Blocks.PURPLE_BANNER, Blocks.PURPLE_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
        );
        register(
            "blue_banner",
            new BannerItem(Blocks.BLUE_BANNER, Blocks.BLUE_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
        );
        register(
            "brown_banner",
            new BannerItem(Blocks.BROWN_BANNER, Blocks.BROWN_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
        );
        register(
            "green_banner",
            new BannerItem(Blocks.GREEN_BANNER, Blocks.GREEN_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
        );
        register(
            "red_banner",
            new BannerItem(Blocks.RED_BANNER, Blocks.RED_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
        );
        register(
            "black_banner",
            new BannerItem(Blocks.BLACK_BANNER, Blocks.BLACK_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
        );
        register("end_crystal", new EndCrystalItem(new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS).rarity(Rarity.RARE)));
        register("chorus_fruit", new ChorusFruitItem(4, 0.3F, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)).setAlwaysEdible());
        register("popped_chorus_fruit", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("beetroot", new FoodItem(1, 0.6F, false, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD)));
        register("beetroot_seeds", new PlaceableItem(Blocks.BEETROOTS, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("beetroot_soup", new StewItem(6, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.FOOD)));
        register("dragon_breath", new Item(new Item.Properties().recipeRemainder(item2).creativeModeTab(CreativeModeTab.BREWING).rarity(Rarity.UNCOMMON)));
        register("splash_potion", new SplashPotionItem(new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.BREWING)));
        register("spectral_arrow", new SpectralArrowItem(new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT)));
        register("tipped_arrow", new TippedArrowItem(new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT)));
        register("lingering_potion", new LingeringPotionItem(new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.BREWING)));
        register("shield", new ShieldItem(new Item.Properties().maxDamageUnstackable(336).creativeModeTab(CreativeModeTab.COMBAT)));
        register(
            "elytra", new ElytraItem(new Item.Properties().maxDamageUnstackable(432).creativeModeTab(CreativeModeTab.TRANSPORTATION).rarity(Rarity.UNCOMMON))
        );
        register("spruce_boat", new BoatItem(BoatEntity.Type.SPRUCE, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.TRANSPORTATION)));
        register("birch_boat", new BoatItem(BoatEntity.Type.BIRCH, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.TRANSPORTATION)));
        register("jungle_boat", new BoatItem(BoatEntity.Type.JUNGLE, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.TRANSPORTATION)));
        register("acacia_boat", new BoatItem(BoatEntity.Type.ACACIA, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.TRANSPORTATION)));
        register("dark_oak_boat", new BoatItem(BoatEntity.Type.DARK_OAK, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.TRANSPORTATION)));
        register("totem_of_undying", new Item(new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.COMBAT).rarity(Rarity.UNCOMMON)));
        register("shulker_shell", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("iron_nugget", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("knowledge_book", new KnowledgeBookItem(new Item.Properties().maxStackSize(1)));
        register("debug_stick", new DebugStickItem(new Item.Properties().maxStackSize(1)));
        register(
            "music_disc_13",
            new MusicDiscItem(1, SoundEvents.RECORD_13, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
        );
        register(
            "music_disc_cat",
            new MusicDiscItem(2, SoundEvents.RECORD_CAT, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
        );
        register(
            "music_disc_blocks",
            new MusicDiscItem(3, SoundEvents.RECORD_BLOCKS, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
        );
        register(
            "music_disc_chirp",
            new MusicDiscItem(4, SoundEvents.RECORD_CHIRP, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
        );
        register(
            "music_disc_far",
            new MusicDiscItem(5, SoundEvents.RECORD_FAR, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
        );
        register(
            "music_disc_mall",
            new MusicDiscItem(6, SoundEvents.RECORD_MALL, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
        );
        register(
            "music_disc_mellohi",
            new MusicDiscItem(7, SoundEvents.RECORD_MELLOHI, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
        );
        register(
            "music_disc_stal",
            new MusicDiscItem(8, SoundEvents.RECORD_STAL, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
        );
        register(
            "music_disc_strad",
            new MusicDiscItem(9, SoundEvents.RECORD_STRAD, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
        );
        register(
            "music_disc_ward",
            new MusicDiscItem(10, SoundEvents.RECORD_WARD, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
        );
        register(
            "music_disc_11",
            new MusicDiscItem(11, SoundEvents.RECORD_11, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
        );
        register(
            "music_disc_wait",
            new MusicDiscItem(12, SoundEvents.RECORD_WAIT, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
        );
        register("trident", new TridentItem(new Item.Properties().maxDamageUnstackable(250).creativeModeTab(CreativeModeTab.COMBAT)));
        register("phantom_membrane", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.BREWING)));
        register("nautilus_shell", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
        register("heart_of_the_sea", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS).rarity(Rarity.UNCOMMON)));
    }

    private static void register(Block block) {
        register(new BlockItem(block, new Item.Properties()));
    }

    private static void register(Block block, CreativeModeTab creativeModeTab) {
        register(new BlockItem(block, new Item.Properties().creativeModeTab(creativeModeTab)));
    }

    private static void register(BlockItem blockItem) {
        register(blockItem.getBlock(), blockItem);
    }

    protected static void register(Block block, Item item) {
        register(Registry.BLOCK.getKey(block), item);
    }

    private static void register(String string, Item item) {
        register(new Identifier(string), item);
    }

    private static void register(Identifier identifier, Item item) {
        if (item instanceof BlockItem) {
            ((BlockItem)item).register(BLOCK_ITEMS, item);
        }

        Registry.ITEM.register(identifier, item);
    }

    @Environment(EnvType.CLIENT)
    public ItemStack defaultItem() {
        return new ItemStack(this);
    }

    public boolean is(Tag<Item> tag) {
        return tag.contains(this);
    }

    public static class Properties {
        private int maxStackSize = 64;
        private int maxDamage;
        private Item recipeRemainder;
        private CreativeModeTab creativeModeTab;
        private Rarity rarity = Rarity.COMMON;

        public Item.Properties maxStackSize(int i) {
            if (this.maxDamage > 0) {
                throw new RuntimeException("Unable to have damage AND stack.");
            }

            this.maxStackSize = i;
            return this;
        }

        public Item.Properties maxDamage(int i) {
            return this.maxDamage == 0 ? this.maxDamageUnstackable(i) : this;
        }

        private Item.Properties maxDamageUnstackable(int i) {
            this.maxDamage = i;
            this.maxStackSize = 1;
            return this;
        }

        public Item.Properties recipeRemainder(Item item) {
            this.recipeRemainder = item;
            return this;
        }

        public Item.Properties creativeModeTab(CreativeModeTab creativeModeTab) {
            this.creativeModeTab = creativeModeTab;
            return this;
        }

        public Item.Properties rarity(Rarity rarity) {
            this.rarity = rarity;
            return this;
        }
    }
}

