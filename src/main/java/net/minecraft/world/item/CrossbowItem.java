package net.minecraft.world.item;

import com.google.common.collect.Lists;
import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.CrossbowAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class CrossbowItem extends ProjectileWeaponItem implements Vanishable {
    private static final String TAG_CHARGED = "Charged";
    private static final String TAG_CHARGED_PROJECTILES = "ChargedProjectiles";
    private static final int MAX_CHARGE_DURATION = 25;
    public static final int DEFAULT_RANGE = 8;
    /**
     * Set to {@code true} when the crossbow is 20% charged.
     */
    private boolean startSoundPlayed = false;
    /**
     * Set to {@code true} when the crossbow is 50% charged.
     */
    private boolean midLoadSoundPlayed = false;
    private static final float START_SOUND_PERCENT = 0.2F;
    private static final float MID_SOUND_PERCENT = 0.5F;
    private static final float ARROW_POWER = 3.15F;
    private static final float FIREWORK_POWER = 1.6F;

    public CrossbowItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public Predicate<ItemStack> getSupportedHeldProjectiles() {
        return ARROW_OR_FIREWORK;
    }

    /**
     * Get the predicate to match ammunition when searching the player's inventory, not their main/offhand
     */
    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return ARROW_ONLY;
    }

    /**
     * Called to trigger the item's "innate" right click behavior. To handle when this item is used on a Block, see {@link #onItemUse}.
     */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (isCharged(itemStack)) {
            performShooting(level, player, hand, itemStack, getShootingPower(itemStack), 1.0F);
            setCharged(itemStack, false);
            return InteractionResultHolder.consume(itemStack);
        }

        if (!player.getProjectile(itemStack).isEmpty()) {
            if (!isCharged(itemStack)) {
                this.startSoundPlayed = false;
                this.midLoadSoundPlayed = false;
                player.startUsingItem(hand);
            }

            return InteractionResultHolder.consume(itemStack);
        } else {
            return InteractionResultHolder.fail(itemStack);
        }
    }

    private static float getShootingPower(ItemStack crossbowStack) {
        return containsChargedProjectile(crossbowStack, Items.FIREWORK_ROCKET) ? 1.6F : 3.15F;
    }

    /**
     * Called when the player stops using an Item (stops holding the right mouse button).
     */
    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entityLiving, int timeLeft) {
        int i = this.getUseDuration(stack) - timeLeft;
        float f = getPowerForTime(i, stack);
        if (f >= 1.0F && !isCharged(stack) && tryLoadProjectiles(entityLiving, stack)) {
            setCharged(stack, true);
            SoundSource soundSource = entityLiving instanceof Player ? SoundSource.PLAYERS : SoundSource.HOSTILE;
            level.playSound(
                null,
                entityLiving.getX(),
                entityLiving.getY(),
                entityLiving.getZ(),
                SoundEvents.CROSSBOW_LOADING_END,
                soundSource,
                1.0F,
                1.0F / (level.getRandom().nextFloat() * 0.5F + 1.0F) + 0.2F
            );
        }
    }

    private static boolean tryLoadProjectiles(LivingEntity shooter, ItemStack crossbowStack) {
        int i = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.MULTISHOT, crossbowStack);
        int j = i == 0 ? 1 : 3;
        boolean bl = shooter instanceof Player && ((Player)shooter).getAbilities().instabuild;
        ItemStack itemStack = shooter.getProjectile(crossbowStack);
        ItemStack itemStack2 = itemStack.copy();

        for (int k = 0; k < j; k++) {
            if (k > 0) {
                itemStack = itemStack2.copy();
            }

            if (itemStack.isEmpty() && bl) {
                itemStack = new ItemStack(Items.ARROW);
                itemStack2 = itemStack.copy();
            }

            if (!loadProjectile(shooter, crossbowStack, itemStack, k > 0, bl)) {
                return false;
            }
        }

        return true;
    }

    private static boolean loadProjectile(LivingEntity shooter, ItemStack crossbowStack, ItemStack ammoStack, boolean hasAmmo, boolean isCreative) {
        if (ammoStack.isEmpty()) {
            return false;
        }

        boolean bl = isCreative && ammoStack.getItem() instanceof ArrowItem;
        ItemStack itemStack;
        if (!bl && !isCreative && !hasAmmo) {
            itemStack = ammoStack.split(1);
            if (ammoStack.isEmpty() && shooter instanceof Player) {
                ((Player)shooter).getInventory().removeItem(ammoStack);
            }
        } else {
            itemStack = ammoStack.copy();
        }

        addChargedProjectile(crossbowStack, itemStack);
        return true;
    }

    public static boolean isCharged(ItemStack crossbowStack) {
        CompoundTag compoundTag = crossbowStack.getTag();
        return compoundTag != null && compoundTag.getBoolean("Charged");
    }

    public static void setCharged(ItemStack crossbowStack, boolean isCharged) {
        CompoundTag compoundTag = crossbowStack.getOrCreateTag();
        compoundTag.putBoolean("Charged", isCharged);
    }

    private static void addChargedProjectile(ItemStack crossbowStack, ItemStack ammoStack) {
        CompoundTag compoundTag = crossbowStack.getOrCreateTag();
        ListTag listTag;
        if (compoundTag.contains("ChargedProjectiles", 9)) {
            listTag = compoundTag.getList("ChargedProjectiles", 10);
        } else {
            listTag = new ListTag();
        }

        CompoundTag compoundTag2 = new CompoundTag();
        ammoStack.save(compoundTag2);
        listTag.add(compoundTag2);
        compoundTag.put("ChargedProjectiles", listTag);
    }

    private static List<ItemStack> getChargedProjectiles(ItemStack crossbowStack) {
        List<ItemStack> list = Lists.newArrayList();
        CompoundTag compoundTag = crossbowStack.getTag();
        if (compoundTag != null && compoundTag.contains("ChargedProjectiles", 9)) {
            ListTag listTag = compoundTag.getList("ChargedProjectiles", 10);
            if (listTag != null) {
                for (int i = 0; i < listTag.size(); i++) {
                    CompoundTag compoundTag2 = listTag.getCompound(i);
                    list.add(ItemStack.of(compoundTag2));
                }
            }
        }

        return list;
    }

    private static void clearChargedProjectiles(ItemStack crossbowStack) {
        CompoundTag compoundTag = crossbowStack.getTag();
        if (compoundTag != null) {
            ListTag listTag = compoundTag.getList("ChargedProjectiles", 9);
            listTag.clear();
            compoundTag.put("ChargedProjectiles", listTag);
        }
    }

    public static boolean containsChargedProjectile(ItemStack crossbowStack, Item ammoItem) {
        return getChargedProjectiles(crossbowStack).stream().anyMatch(stackToCheck -> stackToCheck.is(ammoItem));
    }

    private static void shootProjectile(
        Level level,
        LivingEntity shooter,
        InteractionHand hand,
        ItemStack crossbowStack,
        ItemStack ammoStack,
        float soundPitch,
        boolean isCreativeMode,
        float velocity,
        float inaccuracy,
        float projectileAngle
    ) {
        if (!level.isClientSide) {
            boolean bl = ammoStack.is(Items.FIREWORK_ROCKET);
            Projectile projectile;
            if (bl) {
                projectile = new FireworkRocketEntity(level, ammoStack, shooter, shooter.getX(), shooter.getEyeY() - 0.15F, shooter.getZ(), true);
            } else {
                projectile = getArrow(level, shooter, crossbowStack, ammoStack);
                if (isCreativeMode || projectileAngle != 0.0F) {
                    ((AbstractArrow)projectile).pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
                }
            }

            if (shooter instanceof CrossbowAttackMob crossbowAttackMob) {
                crossbowAttackMob.shootCrossbowProjectile(crossbowAttackMob.getTarget(), crossbowStack, projectile, projectileAngle);
            } else {
                Vec3 vec3 = shooter.getUpVector(1.0F);
                Quaternion quaternion = new Quaternion(new Vector3f(vec3), projectileAngle, true);
                Vec3 vec32 = shooter.getViewVector(1.0F);
                Vector3f vector3f = new Vector3f(vec32);
                vector3f.transform(quaternion);
                projectile.shoot(vector3f.x(), vector3f.y(), vector3f.z(), velocity, inaccuracy);
            }

            crossbowStack.hurtAndBreak(bl ? 3 : 1, shooter, contextEntity -> contextEntity.broadcastBreakEvent(hand));
            level.addFreshEntity(projectile);
            level.playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(), SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, 1.0F, soundPitch);
        }
    }

    private static AbstractArrow getArrow(Level level, LivingEntity livingEntity, ItemStack crossbowStack, ItemStack ammoStack) {
        ArrowItem arrowItem = (ArrowItem)(ammoStack.getItem() instanceof ArrowItem ? ammoStack.getItem() : Items.ARROW);
        AbstractArrow abstractArrow = arrowItem.createArrow(level, ammoStack, livingEntity);
        if (livingEntity instanceof Player) {
            abstractArrow.setCritArrow(true);
        }

        abstractArrow.setSoundEvent(SoundEvents.CROSSBOW_HIT);
        abstractArrow.setShotFromCrossbow(true);
        int i = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.PIERCING, crossbowStack);
        if (i > 0) {
            abstractArrow.setPierceLevel((byte)i);
        }

        return abstractArrow;
    }

    public static void performShooting(Level level, LivingEntity shooter, InteractionHand usedHand, ItemStack crossbowStack, float velocity, float inaccuracy) {
        List<ItemStack> list = getChargedProjectiles(crossbowStack);
        float[] fs = getShotPitches(shooter.getRandom());

        for (int i = 0; i < list.size(); i++) {
            ItemStack itemStack = list.get(i);
            boolean bl = shooter instanceof Player && ((Player)shooter).getAbilities().instabuild;
            if (!itemStack.isEmpty()) {
                if (i == 0) {
                    shootProjectile(level, shooter, usedHand, crossbowStack, itemStack, fs[i], bl, velocity, inaccuracy, 0.0F);
                } else if (i == 1) {
                    shootProjectile(level, shooter, usedHand, crossbowStack, itemStack, fs[i], bl, velocity, inaccuracy, -10.0F);
                } else if (i == 2) {
                    shootProjectile(level, shooter, usedHand, crossbowStack, itemStack, fs[i], bl, velocity, inaccuracy, 10.0F);
                }
            }
        }

        onCrossbowShot(level, shooter, crossbowStack);
    }

    private static float[] getShotPitches(Random random) {
        boolean bl = random.nextBoolean();
        return new float[]{1.0F, getRandomShotPitch(bl, random), getRandomShotPitch(!bl, random)};
    }

    private static float getRandomShotPitch(boolean isHighPitched, Random random) {
        float f = isHighPitched ? 0.63F : 0.43F;
        return 1.0F / (random.nextFloat() * 0.5F + 1.8F) + f;
    }

    /**
     * Called after {@plainlink #fireProjectiles} to clear the charged projectile and to update the player advancements.
     */
    private static void onCrossbowShot(Level level, LivingEntity shooter, ItemStack crossbowStack) {
        if (shooter instanceof ServerPlayer serverPlayer) {
            if (!level.isClientSide) {
                CriteriaTriggers.SHOT_CROSSBOW.trigger(serverPlayer, crossbowStack);
            }

            serverPlayer.awardStat(Stats.ITEM_USED.get(crossbowStack.getItem()));
        }

        clearChargedProjectiles(crossbowStack);
    }

    /**
     * Called as the item is being used by an entity.
     */
    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack stack, int count) {
        if (!level.isClientSide) {
            int i = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.QUICK_CHARGE, stack);
            SoundEvent soundEvent = this.getStartSound(i);
            SoundEvent soundEvent2 = i == 0 ? SoundEvents.CROSSBOW_LOADING_MIDDLE : null;
            float f = (float)(stack.getUseDuration() - count) / getChargeDuration(stack);
            if (f < 0.2F) {
                this.startSoundPlayed = false;
                this.midLoadSoundPlayed = false;
            }

            if (f >= 0.2F && !this.startSoundPlayed) {
                this.startSoundPlayed = true;
                level.playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), soundEvent, SoundSource.PLAYERS, 0.5F, 1.0F);
            }

            if (f >= 0.5F && soundEvent2 != null && !this.midLoadSoundPlayed) {
                this.midLoadSoundPlayed = true;
                level.playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), soundEvent2, SoundSource.PLAYERS, 0.5F, 1.0F);
            }
        }
    }

    /**
     * How long it takes to use or consume an item
     */
    @Override
    public int getUseDuration(ItemStack stack) {
        return getChargeDuration(stack) + 3;
    }

    /**
     * The time the crossbow must be used to reload it
     */
    public static int getChargeDuration(ItemStack crossbowStack) {
        int i = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.QUICK_CHARGE, crossbowStack);
        return i == 0 ? 25 : 25 - 5 * i;
    }

    /**
     * returns the action that specifies what animation to play when the items is being used
     */
    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.CROSSBOW;
    }

    private SoundEvent getStartSound(int enchantmentLevel) {
        switch (enchantmentLevel) {
            case 1:
                return SoundEvents.CROSSBOW_QUICK_CHARGE_1;
            case 2:
                return SoundEvents.CROSSBOW_QUICK_CHARGE_2;
            case 3:
                return SoundEvents.CROSSBOW_QUICK_CHARGE_3;
            default:
                return SoundEvents.CROSSBOW_LOADING_START;
        }
    }

    private static float getPowerForTime(int useTime, ItemStack crossbowStack) {
        float f = (float)useTime / getChargeDuration(crossbowStack);
        if (f > 1.0F) {
            f = 1.0F;
        }

        return f;
    }

    /**
     * allows items to add custom lines of information to the mouseover description
     */
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        List<ItemStack> list = getChargedProjectiles(stack);
        if (isCharged(stack) && !list.isEmpty()) {
            ItemStack itemStack = list.get(0);
            tooltip.add(new TranslatableComponent("item.minecraft.crossbow.projectile").append(" ").append(itemStack.getDisplayName()));
            if (flag.isAdvanced() && itemStack.is(Items.FIREWORK_ROCKET)) {
                List<Component> list2 = Lists.newArrayList();
                Items.FIREWORK_ROCKET.appendHoverText(itemStack, level, list2, flag);
                if (!list2.isEmpty()) {
                    for (int i = 0; i < list2.size(); i++) {
                        list2.set(i, new TextComponent("  ").append(list2.get(i)).withStyle(ChatFormatting.GRAY));
                    }

                    tooltip.addAll(list2);
                }
            }
        }
    }

    /**
     * If this itemstack's item is a crossbow
     */
    @Override
    public boolean useOnRelease(ItemStack stack) {
        return stack.is(this);
    }

    @Override
    public int getDefaultProjectileRange() {
        return 8;
    }
}

