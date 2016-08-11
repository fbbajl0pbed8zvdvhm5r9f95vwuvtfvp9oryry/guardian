package net.minecraft.entity.damage;

import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class ProjectileDamageSource extends EntityDamageSource {
    private final Entity shooter;

    public ProjectileDamageSource(String string, Entity entity, @Nullable Entity entity2) {
        super(string, entity);
        this.shooter = entity2;
    }

    @Nullable
    @Override
    public Entity getSource() {
        return this.source;
    }

    @Nullable
    @Override
    public Entity getAttacker() {
        return this.shooter;
    }

    @Override
    public Text getDeathMessage(LivingEntity livingEntity) {
        Text text = this.shooter == null ? this.source.getDisplayName() : this.shooter.getDisplayName();
        ItemStack itemStack = this.shooter instanceof LivingEntity ? ((LivingEntity)this.shooter).getItemInMainHand() : ItemStack.EMPTY;
        String string = "death.attack." + this.name;
        String string2 = string + ".item";
        return !itemStack.isEmpty() && itemStack.hasCustomHoverName() && I18n.hasTranslation(string2)
            ? new TranslatableText(string2, livingEntity.getDisplayName(), text, itemStack.getDisplayName())
            : new TranslatableText(string, livingEntity.getDisplayName(), text);
    }
}

