package net.minecraft.util.datafix;

import net.minecraft.block.JukeboxBlock;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.DropperBlockEntity;
import net.minecraft.block.entity.FlowerPotBlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.MovingBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.FireworksEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.living.ArmorStandEntity;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.SnowGolemEntity;
import net.minecraft.entity.living.mob.ambient.BatEntity;
import net.minecraft.entity.living.mob.monster.BlazeEntity;
import net.minecraft.entity.living.mob.monster.CaveSpiderEntity;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.entity.living.mob.monster.ElderGuardianEntity;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import net.minecraft.entity.living.mob.monster.EndermiteEntity;
import net.minecraft.entity.living.mob.monster.GhastEntity;
import net.minecraft.entity.living.mob.monster.GiantEntity;
import net.minecraft.entity.living.mob.monster.GuardianEntity;
import net.minecraft.entity.living.mob.monster.HuskEntity;
import net.minecraft.entity.living.mob.monster.MagmaCubeEntity;
import net.minecraft.entity.living.mob.monster.ShulkerEntity;
import net.minecraft.entity.living.mob.monster.SilverfishEntity;
import net.minecraft.entity.living.mob.monster.SkeletonEntity;
import net.minecraft.entity.living.mob.monster.SlimeEntity;
import net.minecraft.entity.living.mob.monster.SpiderEntity;
import net.minecraft.entity.living.mob.monster.StrayEntity;
import net.minecraft.entity.living.mob.monster.WitchEntity;
import net.minecraft.entity.living.mob.monster.WitherSkeletonEntity;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.mob.monster.ZombiePigmanEntity;
import net.minecraft.entity.living.mob.monster.ZombieVillagerEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.living.mob.passive.animal.CowEntity;
import net.minecraft.entity.living.mob.passive.animal.DonkeyEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseEntity;
import net.minecraft.entity.living.mob.passive.animal.MooshroomEntity;
import net.minecraft.entity.living.mob.passive.animal.MuleEntity;
import net.minecraft.entity.living.mob.passive.animal.PigEntity;
import net.minecraft.entity.living.mob.passive.animal.RabbitEntity;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.entity.living.mob.passive.animal.SkeletonHorseEntity;
import net.minecraft.entity.living.mob.passive.animal.ZombieHorseEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.entity.living.mob.water.SquidEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.DragonFireballEntity;
import net.minecraft.entity.projectile.EggEntity;
import net.minecraft.entity.projectile.EnderPearlEntity;
import net.minecraft.entity.projectile.ExperienceBottleEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.entity.projectile.SpectralArrowEntity;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.entity.vehicle.ChestMinecartEntity;
import net.minecraft.entity.vehicle.CommandBlockMinecartEntity;
import net.minecraft.entity.vehicle.FurnaceMinecartEntity;
import net.minecraft.entity.vehicle.HopperMinecartEntity;
import net.minecraft.entity.vehicle.RideableMinecartEntity;
import net.minecraft.entity.vehicle.SpawnerMinecartEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.datafix.fixes.ArmorStandSilentFix;
import net.minecraft.util.datafix.fixes.BannerColorFix;
import net.minecraft.util.datafix.fixes.BlockEntityIdFix;
import net.minecraft.util.datafix.fixes.CookedFishedIdFix;
import net.minecraft.util.datafix.fixes.ElderGuardianSplitFix;
import net.minecraft.util.datafix.fixes.EntityHealthFix;
import net.minecraft.util.datafix.fixes.EntityIdFix;
import net.minecraft.util.datafix.fixes.EntityRidingToPassengersFix;
import net.minecraft.util.datafix.fixes.EquipmentToArmorAndHandFix;
import net.minecraft.util.datafix.fixes.HorseSaddleFix;
import net.minecraft.util.datafix.fixes.HorseSplitFix;
import net.minecraft.util.datafix.fixes.ItemIdFix;
import net.minecraft.util.datafix.fixes.MinecartIdFix;
import net.minecraft.util.datafix.fixes.MobSpawnerEntityIdFix;
import net.minecraft.util.datafix.fixes.OptionsForceVboFix;
import net.minecraft.util.datafix.fixes.PaintingItemFrameDirectionFix;
import net.minecraft.util.datafix.fixes.PotionIdFix;
import net.minecraft.util.datafix.fixes.ShulkerBoxColorFix;
import net.minecraft.util.datafix.fixes.ShulkerBoxFix;
import net.minecraft.util.datafix.fixes.ShulkerColorFix;
import net.minecraft.util.datafix.fixes.SignTextStrictJsonFix;
import net.minecraft.util.datafix.fixes.SkeletonSplitFix;
import net.minecraft.util.datafix.fixes.SpawnEggFix;
import net.minecraft.util.datafix.fixes.StringUuidFix;
import net.minecraft.util.datafix.fixes.WaterPotionFix;
import net.minecraft.util.datafix.fixes.WrittenBookPagesStrictJsonFix;
import net.minecraft.util.datafix.fixes.ZombieSplitFix;
import net.minecraft.util.datafix.fixes.ZombieVillagerTypeFix;
import net.minecraft.world.WorldData;
import net.minecraft.world.chunk.storage.AnvilChunkStorage;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class DataFixes {
    private static void addFixes(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.ENTITY, new EquipmentToArmorAndHandFix());
        dataFixerUpper.register(References.BLOCK_ENTITY, new SignTextStrictJsonFix());
        dataFixerUpper.register(References.ITEM_INSTANCE, new ItemIdFix());
        dataFixerUpper.register(References.ITEM_INSTANCE, new PotionIdFix());
        dataFixerUpper.register(References.ITEM_INSTANCE, new SpawnEggFix());
        dataFixerUpper.register(References.ENTITY, new MinecartIdFix());
        dataFixerUpper.register(References.BLOCK_ENTITY, new MobSpawnerEntityIdFix());
        dataFixerUpper.register(References.ENTITY, new StringUuidFix());
        dataFixerUpper.register(References.ENTITY, new EntityHealthFix());
        dataFixerUpper.register(References.ENTITY, new HorseSaddleFix());
        dataFixerUpper.register(References.ENTITY, new PaintingItemFrameDirectionFix());
        dataFixerUpper.register(References.ENTITY, new RedundantChanceNbtFix());
        dataFixerUpper.register(References.ENTITY, new EntityRidingToPassengersFix());
        dataFixerUpper.register(References.ENTITY, new ArmorStandSilentFix());
        dataFixerUpper.register(References.ITEM_INSTANCE, new WrittenBookPagesStrictJsonFix());
        dataFixerUpper.register(References.ITEM_INSTANCE, new CookedFishedIdFix());
        dataFixerUpper.register(References.ENTITY, new ZombieVillagerTypeFix());
        dataFixerUpper.register(References.OPTIONS, new OptionsForceVboFix());
        dataFixerUpper.register(References.ENTITY, new ElderGuardianSplitFix());
        dataFixerUpper.register(References.ENTITY, new SkeletonSplitFix());
        dataFixerUpper.register(References.ENTITY, new ZombieSplitFix());
        dataFixerUpper.register(References.ENTITY, new HorseSplitFix());
        dataFixerUpper.register(References.BLOCK_ENTITY, new BlockEntityIdFix());
        dataFixerUpper.register(References.ENTITY, new EntityIdFix());
        dataFixerUpper.register(References.ITEM_INSTANCE, new BannerColorFix());
        dataFixerUpper.register(References.ITEM_INSTANCE, new WaterPotionFix());
        dataFixerUpper.register(References.ENTITY, new ShulkerColorFix());
        dataFixerUpper.register(References.ITEM_INSTANCE, new ShulkerBoxFix());
        dataFixerUpper.register(References.BLOCK_ENTITY, new ShulkerBoxColorFix());
    }

    public static DataFixerUpper createDataFixerUpper() {
        DataFixerUpper dataFixerUpper = new DataFixerUpper(811);
        WorldData.registerSchema(dataFixerUpper);
        PlayerEntity.registerSchema(dataFixerUpper);
        AnvilChunkStorage.registerSchema(dataFixerUpper);
        ItemStack.registerSchema(dataFixerUpper);
        StructureTemplate.registerSchema(dataFixerUpper);
        Entity.registerSchema(dataFixerUpper);
        ArmorStandEntity.registerSchema(dataFixerUpper);
        AbstractArrowEntity.registerSchema(dataFixerUpper);
        BatEntity.registerSchema(dataFixerUpper);
        BlazeEntity.registerSchema(dataFixerUpper);
        CaveSpiderEntity.registerSchema(dataFixerUpper);
        ChickenEntity.registerSchema(dataFixerUpper);
        CowEntity.registerSchema(dataFixerUpper);
        CreeperEntity.registerSchema(dataFixerUpper);
        DragonFireballEntity.registerSchema(dataFixerUpper);
        EnderDragonEntity.registerSchema(dataFixerUpper);
        EndermanEntity.registerSchema(dataFixerUpper);
        EndermiteEntity.registerSchema(dataFixerUpper);
        FallingBlockEntity.registerSchema(dataFixerUpper);
        FireballEntity.registerSchema(dataFixerUpper);
        FireworksEntity.registerSchema(dataFixerUpper);
        GhastEntity.registerSchema(dataFixerUpper);
        GiantEntity.registerSchema(dataFixerUpper);
        GuardianEntity.registerSchema(dataFixerUpper);
        ElderGuardianEntity.registerSchema(dataFixerUpper);
        HorseEntity.registerSchema(dataFixerUpper);
        SkeletonHorseEntity.registerSchema(dataFixerUpper);
        ZombieHorseEntity.registerSchema(dataFixerUpper);
        MuleEntity.registerSchema(dataFixerUpper);
        DonkeyEntity.registerSchema(dataFixerUpper);
        ItemEntity.registerSchema(dataFixerUpper);
        ItemFrameEntity.registerSchema(dataFixerUpper);
        MagmaCubeEntity.registerSchema(dataFixerUpper);
        ChestMinecartEntity.registerSchema(dataFixerUpper);
        CommandBlockMinecartEntity.registerSchema(dataFixerUpper);
        FurnaceMinecartEntity.registerSchema(dataFixerUpper);
        HopperMinecartEntity.registerSchema(dataFixerUpper);
        RideableMinecartEntity.registerSchema(dataFixerUpper);
        SpawnerMinecartEntity.registerSchema(dataFixerUpper);
        TntMinecartEntity.registerSchema(dataFixerUpper);
        MooshroomEntity.registerSchema(dataFixerUpper);
        OcelotEntity.registerSchema(dataFixerUpper);
        PigEntity.registerSchema(dataFixerUpper);
        ZombiePigmanEntity.registerSchema(dataFixerUpper);
        RabbitEntity.registerSchema(dataFixerUpper);
        SheepEntity.registerSchema(dataFixerUpper);
        ShulkerEntity.registerSchema(dataFixerUpper);
        SilverfishEntity.registerSchema(dataFixerUpper);
        SkeletonEntity.registerSchema(dataFixerUpper);
        WitherSkeletonEntity.registerSchema(dataFixerUpper);
        HuskEntity.registerSchema(dataFixerUpper);
        ZombieVillagerEntity.registerSchema(dataFixerUpper);
        StrayEntity.registerSchema(dataFixerUpper);
        SlimeEntity.registerSchema(dataFixerUpper);
        SmallFireballEntity.registerSchema(dataFixerUpper);
        SnowGolemEntity.registerSchema(dataFixerUpper);
        SnowballEntity.registerSchema(dataFixerUpper);
        SpectralArrowEntity.registerSchema(dataFixerUpper);
        SpiderEntity.registerSchema(dataFixerUpper);
        SquidEntity.registerSchema(dataFixerUpper);
        EggEntity.registerSchema(dataFixerUpper);
        EnderPearlEntity.registerSchema(dataFixerUpper);
        ExperienceBottleEntity.registerSchema(dataFixerUpper);
        PotionEntity.registerSchema(dataFixerUpper);
        ArrowEntity.registerSchema(dataFixerUpper);
        VillagerEntity.registerSchema(dataFixerUpper);
        IronGolemEntity.registerSchema(dataFixerUpper);
        WitchEntity.registerSchema(dataFixerUpper);
        WitherEntity.registerSchema(dataFixerUpper);
        WitherSkullEntity.registerSchema(dataFixerUpper);
        WolfEntity.registerSchema(dataFixerUpper);
        ZombieEntity.registerSchema(dataFixerUpper);
        MovingBlockEntity.registerSchema(dataFixerUpper);
        FlowerPotBlockEntity.registerSchema(dataFixerUpper);
        FurnaceBlockEntity.registerSchema(dataFixerUpper);
        ChestBlockEntity.registerSchema(dataFixerUpper);
        DispenserBlockEntity.registerSchema(dataFixerUpper);
        DropperBlockEntity.registerSchema(dataFixerUpper);
        BrewingStandBlockEntity.registerSchema(dataFixerUpper);
        HopperBlockEntity.registerSchema(dataFixerUpper);
        JukeboxBlock.registerSchema(dataFixerUpper);
        MobSpawnerBlockEntity.registerSchema(dataFixerUpper);
        ShulkerBoxBlockEntity.registerSchema(dataFixerUpper);
        addFixes(dataFixerUpper);
        return dataFixerUpper;
    }

    public static NbtCompound runCompound(DataFixer dataFixer, NbtCompound nbtCompound, int i, String string) {
        if (nbtCompound.contains(string, 10)) {
            nbtCompound.put(string, dataFixer.run(References.ITEM_INSTANCE, nbtCompound.getCompound(string), i));
        }

        return nbtCompound;
    }

    public static NbtCompound runList(DataFixer dataFixer, NbtCompound nbtCompound, int i, String string) {
        if (nbtCompound.contains(string, 9)) {
            NbtList nbtList = nbtCompound.getList(string, 10);

            for (int j = 0; j < nbtList.size(); j++) {
                nbtList.setElement(j, dataFixer.run(References.ITEM_INSTANCE, nbtList.getCompound(j), i));
            }
        }

        return nbtCompound;
    }
}

