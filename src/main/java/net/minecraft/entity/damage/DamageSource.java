package net.minecraft.entity.damage;

import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.locale.I18n;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.explosion.Explosion;

public class DamageSource {
    public static DamageSource FIRE = new DamageSource("inFire").setFire();
    public static DamageSource LIGHTNING_BOLT = new DamageSource("lightningBolt");
    public static DamageSource ON_FIRE = new DamageSource("onFire").setBypassesArmor().setFire();
    public static DamageSource LAVA = new DamageSource("lava").setFire();
    public static DamageSource IN_WALL = new DamageSource("inWall").setBypassesArmor();
    public static DamageSource DROWN = new DamageSource("drown").setBypassesArmor();
    public static DamageSource STARVE = new DamageSource("starve").setBypassesArmor().setUnblockable();
    public static DamageSource CACTUS = new DamageSource("cactus");
    public static DamageSource FALL = new DamageSource("fall").setBypassesArmor();
    public static DamageSource OUT_OF_WORLD = new DamageSource("outOfWorld").setBypassesArmor().setOutOfWorld();
    public static DamageSource GENERIC = new DamageSource("generic").setBypassesArmor();
    public static DamageSource MAGIC = new DamageSource("magic").setBypassesArmor().isMagic();
    public static DamageSource WITHER = new DamageSource("wither").setBypassesArmor();
    public static DamageSource ANVIL = new DamageSource("anvil");
    public static DamageSource FALLING_BLOCK = new DamageSource("fallingBlock");
    private boolean bypassesArmor;
    private boolean outOfWorld;
    private boolean unblockable;
    private float exhaustion = 0.3F;
    private boolean fire;
    private boolean isProjectile;
    private boolean scaledWithDifficulty;
    private boolean magic;
    private boolean explosive;
    public String name;

    public static DamageSource mob(LivingEntity var0) {
        return new EntityDamageSource("mob", var0);
    }

    public static DamageSource player(PlayerEntity var0) {
        return new EntityDamageSource("player", var0);
    }

    public static DamageSource arrow(ArrowEntity var0, Entity var1) {
        return new ProjectileDamageSource("arrow", var0, var1).setProjectile();
    }

    public static DamageSource fireball(ProjectileEntity var0, Entity var1) {
        return var1 == null
            ? new ProjectileDamageSource("onFire", var0, var0).setFire().setProjectile()
            : new ProjectileDamageSource("fireball", var0, var1).setFire().setProjectile();
    }

    public static DamageSource thrown(Entity var0, Entity var1) {
        return new ProjectileDamageSource("thrown", var0, var1).setProjectile();
    }

    public static DamageSource magic(Entity var0, Entity var1) {
        return new ProjectileDamageSource("indirectMagic", var0, var1).setBypassesArmor().isMagic();
    }

    public static DamageSource thorns(Entity var0) {
        return new EntityDamageSource("thorns", var0).setThorns().isMagic();
    }

    public static DamageSource explosion(Explosion var0) {
        return var0 != null && var0.getSource() != null
            ? new EntityDamageSource("explosion.player", var0.getSource()).setScaledWithDifficulty().setExplosive()
            : new DamageSource("explosion").setScaledWithDifficulty().setExplosive();
    }

    public boolean isProjectile() {
        return this.isProjectile;
    }

    public DamageSource setProjectile() {
        this.isProjectile = true;
        return this;
    }

    public boolean isExplosive() {
        return this.explosive;
    }

    public DamageSource setExplosive() {
        this.explosive = true;
        return this;
    }

    public boolean bypassesArmor() {
        return this.bypassesArmor;
    }

    public float getExhaustion() {
        return this.exhaustion;
    }

    public boolean isOutOfWorld() {
        return this.outOfWorld;
    }

    public boolean isUnblockable() {
        return this.unblockable;
    }

    protected DamageSource(String var1) {
        this.name = var1;
    }

    public Entity getSource() {
        return this.getAttacker();
    }

    public Entity getAttacker() {
        return null;
    }

    protected DamageSource setBypassesArmor() {
        this.bypassesArmor = true;
        this.exhaustion = 0.0F;
        return this;
    }

    protected DamageSource setOutOfWorld() {
        this.outOfWorld = true;
        return this;
    }

    protected DamageSource setUnblockable() {
        this.unblockable = true;
        this.exhaustion = 0.0F;
        return this;
    }

    protected DamageSource setFire() {
        this.fire = true;
        return this;
    }

    public Text getDeathMessage(LivingEntity var1) {
        LivingEntity var2 = var1.getLastAttacker();
        String var3 = "death.attack." + this.name;
        String var4 = var3 + ".player";
        return var2 != null && I18n.hasTranslation(var4)
            ? new TranslatableText(var4, var1.getDisplayName(), var2.getDisplayName())
            : new TranslatableText(var3, var1.getDisplayName());
    }

    public boolean isFire() {
        return this.fire;
    }

    public String getName() {
        return this.name;
    }

    public DamageSource setScaledWithDifficulty() {
        this.scaledWithDifficulty = true;
        return this;
    }

    public boolean isScaledWithDifficulty() {
        return this.scaledWithDifficulty;
    }

    public boolean getMagic() {
        return this.magic;
    }

    public DamageSource isMagic() {
        this.magic = true;
        return this;
    }

    public boolean isCreativePlayer() {
        Entity var1 = this.getAttacker();
        return var1 instanceof PlayerEntity && ((PlayerEntity)var1).abilities.creativeMode;
    }
}

