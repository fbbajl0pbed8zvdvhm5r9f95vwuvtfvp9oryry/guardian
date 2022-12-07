package net.minecraft.world.damagesource;

import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Fireball;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.Vec3;

public class DamageSource {
    public static final DamageSource IN_FIRE = new DamageSource("inFire").bypassArmor().setIsFire();
    public static final DamageSource LIGHTNING_BOLT = new DamageSource("lightningBolt");
    public static final DamageSource ON_FIRE = new DamageSource("onFire").bypassArmor().setIsFire();
    public static final DamageSource LAVA = new DamageSource("lava").setIsFire();
    public static final DamageSource HOT_FLOOR = new DamageSource("hotFloor").setIsFire();
    public static final DamageSource IN_WALL = new DamageSource("inWall").bypassArmor();
    public static final DamageSource CRAMMING = new DamageSource("cramming").bypassArmor();
    public static final DamageSource DROWN = new DamageSource("drown").bypassArmor();
    public static final DamageSource STARVE = new DamageSource("starve").bypassArmor().bypassMagic();
    public static final DamageSource CACTUS = new DamageSource("cactus");
    public static final DamageSource FALL = new DamageSource("fall").bypassArmor().setIsFall();
    public static final DamageSource FLY_INTO_WALL = new DamageSource("flyIntoWall").bypassArmor();
    public static final DamageSource OUT_OF_WORLD = new DamageSource("outOfWorld").bypassArmor().bypassInvul();
    public static final DamageSource GENERIC = new DamageSource("generic").bypassArmor();
    public static final DamageSource MAGIC = new DamageSource("magic").bypassArmor().setMagic();
    public static final DamageSource WITHER = new DamageSource("wither").bypassArmor();
    public static final DamageSource DRAGON_BREATH = new DamageSource("dragonBreath").bypassArmor();
    public static final DamageSource DRY_OUT = new DamageSource("dryout");
    public static final DamageSource SWEET_BERRY_BUSH = new DamageSource("sweetBerryBush");
    public static final DamageSource FREEZE = new DamageSource("freeze").bypassArmor();
    public static final DamageSource STALAGMITE = new DamageSource("stalagmite").bypassArmor().setIsFall();
    private boolean damageHelmet;
    private boolean bypassArmor;
    private boolean bypassInvul;
    /**
     * Whether the damage ignores modification by potion effects or enchantments.
     */
    private boolean bypassMagic;
    private boolean bypassEnchantments;
    private float exhaustion = 0.1F;
    private boolean isFireSource;
    private boolean isProjectile;
    private boolean scalesWithDifficulty;
    private boolean isMagic;
    private boolean isExplosion;
    private boolean isFall;
    private boolean noAggro;
    public final String msgId;

    public static DamageSource fallingBlock(Entity entity) {
        return new EntityDamageSource("fallingBlock", entity).damageHelmet();
    }

    public static DamageSource anvil(Entity entity) {
        return new EntityDamageSource("anvil", entity).damageHelmet();
    }

    public static DamageSource fallingStalactite(Entity entity) {
        return new EntityDamageSource("fallingStalactite", entity).damageHelmet();
    }

    public static DamageSource sting(LivingEntity bee) {
        return new EntityDamageSource("sting", bee);
    }

    public static DamageSource mobAttack(LivingEntity mob) {
        return new EntityDamageSource("mob", mob);
    }

    public static DamageSource indirectMobAttack(Entity source, @Nullable LivingEntity indirectEntity) {
        return new IndirectEntityDamageSource("mob", source, indirectEntity);
    }

    /**
     * Returns an {@link net.minecraft.world.damagesource.EntityDamageSource} of type player.
     */
    public static DamageSource playerAttack(Player player) {
        return new EntityDamageSource("player", player);
    }

    /**
     * Returns the {@link net.minecraft.world.damagesource.IndirectEntityDamageSource} of an arrow.
     */
    public static DamageSource arrow(AbstractArrow arrow, @Nullable Entity indirectEntity) {
        return new IndirectEntityDamageSource("arrow", arrow, indirectEntity).setProjectile();
    }

    public static DamageSource trident(Entity source, @Nullable Entity indirectEntity) {
        return new IndirectEntityDamageSource("trident", source, indirectEntity).setProjectile();
    }

    public static DamageSource fireworks(FireworkRocketEntity firework, @Nullable Entity indirectEntity) {
        return new IndirectEntityDamageSource("fireworks", firework, indirectEntity).setExplosion();
    }

    public static DamageSource fireball(Fireball fireball, @Nullable Entity indirectEntity) {
        return indirectEntity == null
            ? new IndirectEntityDamageSource("onFire", fireball, fireball).setIsFire().setProjectile()
            : new IndirectEntityDamageSource("fireball", fireball, indirectEntity).setIsFire().setProjectile();
    }

    public static DamageSource witherSkull(WitherSkull witherSkull, Entity indirectEntity) {
        return new IndirectEntityDamageSource("witherSkull", witherSkull, indirectEntity).setProjectile();
    }

    public static DamageSource thrown(Entity source, @Nullable Entity indirectEntity) {
        return new IndirectEntityDamageSource("thrown", source, indirectEntity).setProjectile();
    }

    public static DamageSource indirectMagic(Entity source, @Nullable Entity indirectEntity) {
        return new IndirectEntityDamageSource("indirectMagic", source, indirectEntity).bypassArmor().setMagic();
    }

    /**
     * Returns the {@link net.minecraft.world.damagesource.EntityDamageSource} of the Thorns enchantment.
     */
    public static DamageSource thorns(Entity source) {
        return new EntityDamageSource("thorns", source).setThorns().setMagic();
    }

    public static DamageSource explosion(@Nullable Explosion explosion) {
        return explosion != null ? explosion(explosion.getDirectSourceEntity(), explosion.getIndirectSourceEntity()) : explosion(null, null);
    }

    public static DamageSource explosion(@Nullable Entity directSource, @Nullable Entity indirectSource) {
        if (indirectSource != null && directSource != null) {
            return new IndirectEntityDamageSource("explosion.player", directSource, indirectSource).setScalesWithDifficulty().setExplosion();
        } else {
            return directSource != null
                ? new EntityDamageSource("explosion", directSource).setScalesWithDifficulty().setExplosion()
                : new DamageSource("explosion").setScalesWithDifficulty().setExplosion();
        }
    }

    public static DamageSource sonicBoom(Entity entity) {
        return new EntityDamageSource("sonic_boom", entity).bypassArmor().bypassEnchantments().setMagic();
    }

    public static DamageSource badRespawnPointExplosion(Vec3 vec3) {
        return new BadRespawnPointDamage(vec3);
    }

    @Override
    public String toString() {
        return "DamageSource (" + this.msgId + ")";
    }

    /**
     * Returns {@code true} if the damage is projectile based.
     */
    public boolean isProjectile() {
        return this.isProjectile;
    }

    /**
     * Define the damage type as projectile based.
     */
    public DamageSource setProjectile() {
        this.isProjectile = true;
        return this;
    }

    public boolean isExplosion() {
        return this.isExplosion;
    }

    public DamageSource setExplosion() {
        this.isExplosion = true;
        return this;
    }

    public boolean isBypassArmor() {
        return this.bypassArmor;
    }

    public boolean isDamageHelmet() {
        return this.damageHelmet;
    }

    /**
     * How much satiate (food) is consumed by this {@code DamageSource}.
     */
    public float getFoodExhaustion() {
        return this.exhaustion;
    }

    public boolean isBypassInvul() {
        return this.bypassInvul;
    }

    /**
     * Whether the damage ignores modification by potion effects or enchantments.
     */
    public boolean isBypassMagic() {
        return this.bypassMagic;
    }

    public boolean isBypassEnchantments() {
        return this.bypassEnchantments;
    }

    protected DamageSource(String msgId) {
        this.msgId = msgId;
    }

    /**
     * Retrieves the immediate causer of the damage, e.g. the arrow entity, not its shooter
     */
    @Nullable
    public Entity getDirectEntity() {
        return this.getEntity();
    }

    /**
     * Retrieves the true causer of the damage, e.g. the player who fired an arrow, the shulker who fired the bullet, etc.
     */
    @Nullable
    public Entity getEntity() {
        return null;
    }

    protected DamageSource bypassArmor() {
        this.bypassArmor = true;
        this.exhaustion = 0.0F;
        return this;
    }

    protected DamageSource damageHelmet() {
        this.damageHelmet = true;
        return this;
    }

    protected DamageSource bypassInvul() {
        this.bypassInvul = true;
        return this;
    }

    /**
     * Sets a value indicating whether the damage is absolute (ignores modification by potion effects or enchantments), and also clears out hunger damage.
     */
    protected DamageSource bypassMagic() {
        this.bypassMagic = true;
        this.exhaustion = 0.0F;
        return this;
    }

    protected DamageSource bypassEnchantments() {
        this.bypassEnchantments = true;
        return this;
    }

    /**
     * Define the damage type as fire based.
     */
    protected DamageSource setIsFire() {
        this.isFireSource = true;
        return this;
    }

    public DamageSource setNoAggro() {
        this.noAggro = true;
        return this;
    }

    /**
     * Gets the death message that is displayed when the player dies
     */
    public Component getLocalizedDeathMessage(LivingEntity livingEntity) {
        LivingEntity livingEntity2 = livingEntity.getKillCredit();
        String string = "death.attack." + this.msgId;
        String string2 = string + ".player";
        return livingEntity2 != null
            ? Component.translatable(string2, livingEntity.getDisplayName(), livingEntity2.getDisplayName())
            : Component.translatable(string, livingEntity.getDisplayName());
    }

    /**
     * Returns {@code true} if the damage is fire based.
     */
    public boolean isFire() {
        return this.isFireSource;
    }

    public boolean isNoAggro() {
        return this.noAggro;
    }

    /**
     * Return the name of damage type.
     */
    public String getMsgId() {
        return this.msgId;
    }

    /**
     * Set whether this damage source will have its damage amount scaled based on the current difficulty.
     */
    public DamageSource setScalesWithDifficulty() {
        this.scalesWithDifficulty = true;
        return this;
    }

    /**
     * Return whether this damage source will have its damage amount scaled based on the current difficulty.
     */
    public boolean scalesWithDifficulty() {
        return this.scalesWithDifficulty;
    }

    /**
     * Returns {@code true} if the damage is magic based.
     */
    public boolean isMagic() {
        return this.isMagic;
    }

    /**
     * Define the damage type as magic based.
     */
    public DamageSource setMagic() {
        this.isMagic = true;
        return this;
    }

    public boolean isFall() {
        return this.isFall;
    }

    public DamageSource setIsFall() {
        this.isFall = true;
        return this;
    }

    public boolean isCreativePlayer() {
        Entity entity = this.getEntity();
        return entity instanceof Player && ((Player)entity).getAbilities().instabuild;
    }

    /**
     * Gets the location from which the damage originates.
     */
    @Nullable
    public Vec3 getSourcePosition() {
        return null;
    }
}

