package net.minecraft.world.item;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

public abstract class ProjectileWeaponItem extends Item {
    public static final Predicate<ItemStack> ARROW_ONLY = stack -> stack.is(ItemTags.ARROWS);
    public static final Predicate<ItemStack> ARROW_OR_FIREWORK = ARROW_ONLY.or(stack -> stack.is(Items.FIREWORK_ROCKET));

    public ProjectileWeaponItem(Item.Properties properties) {
        super(properties);
    }

    public Predicate<ItemStack> getSupportedHeldProjectiles() {
        return this.getAllSupportedProjectiles();
    }

    /**
     * Get the predicate to match ammunition when searching the player's inventory, not their main/offhand
     */
    public abstract Predicate<ItemStack> getAllSupportedProjectiles();

    public static ItemStack getHeldProjectile(LivingEntity shooter, Predicate<ItemStack> isAmmo) {
        if (isAmmo.test(shooter.getItemInHand(InteractionHand.OFF_HAND))) {
            return shooter.getItemInHand(InteractionHand.OFF_HAND);
        } else {
            return isAmmo.test(shooter.getItemInHand(InteractionHand.MAIN_HAND)) ? shooter.getItemInHand(InteractionHand.MAIN_HAND) : ItemStack.EMPTY;
        }
    }

    /**
     * Return the enchantability factor of the item, most of the time is based on material.
     */
    @Override
    public int getEnchantmentValue() {
        return 1;
    }

    public abstract int getDefaultProjectileRange();

    protected void shoot(
        Level level,
        LivingEntity shooter,
        InteractionHand hand,
        ItemStack weapon,
        List<ItemStack> projectileItems,
        float velocity,
        float inaccuracy,
        boolean isCrit,
        @Nullable LivingEntity target
    ) {
        float f = 10.0F;
        float g = projectileItems.size() == 1 ? 0.0F : 20.0F / (projectileItems.size() - 1);
        float h = (projectileItems.size() - 1) % 2 * g / 2.0F;
        float i = 1.0F;

        for (int j = 0; j < projectileItems.size(); j++) {
            ItemStack itemStack = projectileItems.get(j);
            if (!itemStack.isEmpty()) {
                float k = h + i * ((j + 1) / 2) * g;
                i = -i;
                weapon.hurtAndBreak(this.getDurabilityUse(itemStack), shooter, LivingEntity.getSlotForHand(hand));
                Projectile projectile = this.createProjectile(level, shooter, weapon, itemStack, isCrit);
                this.shootProjectile(shooter, projectile, j, velocity, inaccuracy, k, target);
                level.addFreshEntity(projectile);
            }
        }
    }

    protected int getDurabilityUse(ItemStack stack) {
        return 1;
    }

    protected abstract void shootProjectile(
        LivingEntity shooter, Projectile projectile, int index, float velocity, float inaccuracy, float angle, @Nullable LivingEntity target
    );

    protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean isCrit) {
        ArrowItem arrowItem2 = ammo.getItem() instanceof ArrowItem arrowItem ? arrowItem : (ArrowItem)Items.ARROW;
        AbstractArrow abstractArrow = arrowItem2.createArrow(level, ammo, shooter);
        if (isCrit) {
            abstractArrow.setCritArrow(true);
        }

        int i = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.POWER, weapon);
        if (i > 0) {
            abstractArrow.setBaseDamage(abstractArrow.getBaseDamage() + i * 0.5 + 0.5);
        }

        int j = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.PUNCH, weapon);
        if (j > 0) {
            abstractArrow.setKnockback(j);
        }

        if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FLAME, weapon) > 0) {
            abstractArrow.igniteForSeconds(100);
        }

        int k = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.PIERCING, weapon);
        if (k > 0) {
            abstractArrow.setPierceLevel((byte)k);
        }

        return abstractArrow;
    }

    protected static boolean hasInfiniteArrows(ItemStack weapon, ItemStack ammo, boolean hasInfiniteMaterials) {
        return hasInfiniteMaterials || ammo.is(Items.ARROW) && EnchantmentHelper.getItemEnchantmentLevel(Enchantments.INFINITY, weapon) > 0;
    }

    protected static List<ItemStack> draw(ItemStack weapon, ItemStack ammo, LivingEntity shooter) {
        if (ammo.isEmpty()) {
            return List.of();
        }

        int i = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.MULTISHOT, weapon);
        int j = i == 0 ? 1 : 3;
        List<ItemStack> list = new ArrayList<>(j);
        ItemStack itemStack = ammo.copy();

        for (int k = 0; k < j; k++) {
            list.add(useAmmo(weapon, k == 0 ? ammo : itemStack, shooter, k > 0));
        }

        return list;
    }

    protected static ItemStack useAmmo(ItemStack weapon, ItemStack ammo, LivingEntity shooter, boolean intangable) {
        boolean bl = !intangable && !hasInfiniteArrows(weapon, ammo, shooter.hasInfiniteMaterials());
        if (!bl) {
            ItemStack itemStack = ammo.copyWithCount(1);
            itemStack.set(DataComponents.INTANGIBLE_PROJECTILE, Unit.INSTANCE);
            return itemStack;
        }

        ItemStack itemStack2 = ammo.split(1);
        if (ammo.isEmpty() && shooter instanceof Player player) {
            player.getInventory().removeItem(ammo);
        }

        return itemStack2;
    }
}

