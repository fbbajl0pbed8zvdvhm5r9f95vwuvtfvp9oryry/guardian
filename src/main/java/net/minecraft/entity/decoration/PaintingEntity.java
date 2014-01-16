package net.minecraft.entity.decoration;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class PaintingEntity extends DecorationEntity {
    public PaintingEntity__Motive motive;

    public PaintingEntity(World var1) {
        super(var1);
    }

    public PaintingEntity(World var1, int var2, int var3, int var4, int var5) {
        super(var1, var2, var3, var4);
        ArrayList var6 = Lists.newArrayList();

        for (PaintingEntity__Motive var10 : PaintingEntity__Motive.values()) {
            this.motive = var10;
            this.setDirection(Direction.byIdHorizontal(var5));
            if (this.canSurvive()) {
                var6.add(var10);
            }
        }

        if (!var6.isEmpty()) {
            this.motive = (PaintingEntity__Motive)var6.get(this.random.nextInt(var6.size()));
        }

        this.setDirection(Direction.byIdHorizontal(var5));
    }

    @Environment(EnvType.CLIENT)
    public PaintingEntity(World var1, int var2, int var3, int var4, int var5, String var6) {
        this(var1, var2, var3, var4, var5);

        for (PaintingEntity__Motive var10 : PaintingEntity__Motive.values()) {
            if (var10.name.equals(var6)) {
                this.motive = var10;
                break;
            }
        }

        this.setDirection(Direction.byIdHorizontal(var5));
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        var1.putString("Motive", this.motive.name);
        super.writeCustomNbt(var1);
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        String var2 = var1.getString("Motive");

        for (PaintingEntity__Motive var6 : PaintingEntity__Motive.values()) {
            if (var6.name.equals(var2)) {
                this.motive = var6;
            }
        }

        if (this.motive == null) {
            this.motive = PaintingEntity__Motive.KEBAB;
        }

        super.readCustomNbt(var1);
    }

    @Override
    public int getWidth() {
        return this.motive.width;
    }

    @Override
    public int getHeight() {
        return this.motive.height;
    }

    @Override
    public void onAttack(Entity var1) {
        if (var1 instanceof PlayerEntity) {
            PlayerEntity var2 = (PlayerEntity)var1;
            if (var2.abilities.creativeMode) {
                return;
            }
        }

        this.dropItem(new ItemStack(Items.PAINTING), 0.0F);
    }
}

