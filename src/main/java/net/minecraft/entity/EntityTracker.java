package net.minecraft.entity;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Set;
import net.minecraft.class_4942;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.ExplosiveProjectileEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.thrown.EggEntity;
import net.minecraft.entity.thrown.EnderPearlEntity;
import net.minecraft.entity.thrown.ExperienceBottleEntity;
import net.minecraft.entity.thrown.EyeOfEnderEntity;
import net.minecraft.entity.thrown.PotionEntity;
import net.minecraft.entity.thrown.SnowballEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.network.Packet;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.collection.IntObjectStorage;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.world.chunk.Chunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityTracker {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ServerWorld world;
    private Set trackedEntities = Sets.newHashSet();
    private IntObjectStorage trackedEntityIds = new IntObjectStorage();
    private int field_2786;

    public EntityTracker(ServerWorld var1) {
        this.world = var1;
        this.field_2786 = var1.getServer().getPlayerManager().method_1978();
    }

    public void startTracking(Entity var1) {
        if (var1 instanceof ServerPlayerEntity) {
            this.startTracking(var1, 512, 2);
            ServerPlayerEntity var2 = (ServerPlayerEntity)var1;

            for (TrackedEntityInstance var4 : this.trackedEntities) {
                if (var4.trackedEntity != var2) {
                    var4.method_2184(var2);
                }
            }
        } else if (var1 instanceof FishingBobberEntity) {
            this.startTracking(var1, 64, 5, true);
        } else if (var1 instanceof AbstractArrowEntity) {
            this.startTracking(var1, 64, 20, false);
        } else if (var1 instanceof SmallFireballEntity) {
            this.startTracking(var1, 64, 10, false);
        } else if (var1 instanceof ExplosiveProjectileEntity) {
            this.startTracking(var1, 64, 10, false);
        } else if (var1 instanceof SnowballEntity) {
            this.startTracking(var1, 64, 10, true);
        } else if (var1 instanceof EnderPearlEntity) {
            this.startTracking(var1, 64, 10, true);
        } else if (var1 instanceof EyeOfEnderEntity) {
            this.startTracking(var1, 64, 4, true);
        } else if (var1 instanceof EggEntity) {
            this.startTracking(var1, 64, 10, true);
        } else if (var1 instanceof PotionEntity) {
            this.startTracking(var1, 64, 10, true);
        } else if (var1 instanceof ExperienceBottleEntity) {
            this.startTracking(var1, 64, 10, true);
        } else if (var1 instanceof FireworkRocketEntity) {
            this.startTracking(var1, 64, 10, true);
        } else if (var1 instanceof ItemEntity) {
            this.startTracking(var1, 64, 20, true);
        } else if (var1 instanceof AbstractMinecartEntity) {
            this.startTracking(var1, 80, 3, true);
        } else if (var1 instanceof BoatEntity) {
            this.startTracking(var1, 80, 3, true);
        } else if (var1 instanceof SquidEntity) {
            this.startTracking(var1, 64, 3, true);
        } else if (var1 instanceof WitherEntity) {
            this.startTracking(var1, 80, 3, false);
        } else if (var1 instanceof BatEntity) {
            this.startTracking(var1, 80, 3, false);
        } else if (var1 instanceof EnderDragonEntity) {
            this.startTracking(var1, 160, 3, true);
        } else if (var1 instanceof EntityCategoryProvider) {
            this.startTracking(var1, 80, 3, true);
        } else if (var1 instanceof TntEntity) {
            this.startTracking(var1, 160, 10, true);
        } else if (var1 instanceof FallingBlockEntity) {
            this.startTracking(var1, 160, 20, true);
        } else if (var1 instanceof AbstractDecorationEntity) {
            this.startTracking(var1, 160, Integer.MAX_VALUE, false);
        } else if (var1 instanceof ArmorStandEntity) {
            this.startTracking(var1, 160, 3, true);
        } else if (var1 instanceof ExperienceOrbEntity) {
            this.startTracking(var1, 160, 20, true);
        } else if (var1 instanceof EndCrystalEntity) {
            this.startTracking(var1, 256, Integer.MAX_VALUE, false);
        }
    }

    public void startTracking(Entity var1, int var2, int var3) {
        this.startTracking(var1, var2, var3, false);
    }

    public void startTracking(Entity var1, int var2, int var3, boolean var4) {
        if (var2 > this.field_2786) {
            var2 = this.field_2786;
        }

        try {
            if (this.trackedEntityIds.hasEntry(var1.getEntityId())) {
                throw new IllegalStateException("Entity is already tracked!");
            }

            TrackedEntityInstance var5 = new TrackedEntityInstance(var1, var2, var3, var4);
            this.trackedEntities.add(var5);
            this.trackedEntityIds.set(var1.getEntityId(), var5);
            var5.method_2185(this.world.playerEntities);
        } catch (Throwable var11) {
            CrashReport var6 = CrashReport.create(var11, "Adding entity to track");
            CrashReportSection var7 = var6.addElement("Entity To Track");
            var7.add("Tracking range", var2 + " blocks");
            var7.add("Update interval", new class_4942(this, var3));
            var1.populateCrashReport(var7);
            CrashReportSection var8 = var6.addElement("Entity That Is Already Tracked");
            ((TrackedEntityInstance)this.trackedEntityIds.get(var1.getEntityId())).trackedEntity.populateCrashReport(var8);

            try {
                throw new CrashException(var6);
            } catch (CrashException var10) {
                LOGGER.error("\"Silently\" catching entity tracking error.", var10);
            }
        }
    }

    public void method_2101(Entity var1) {
        if (var1 instanceof ServerPlayerEntity) {
            ServerPlayerEntity var2 = (ServerPlayerEntity)var1;

            for (TrackedEntityInstance var4 : this.trackedEntities) {
                var4.method_2180(var2);
            }
        }

        TrackedEntityInstance var5 = (TrackedEntityInstance)this.trackedEntityIds.remove(var1.getEntityId());
        if (var5 != null) {
            this.trackedEntities.remove(var5);
            var5.method_2178();
        }
    }

    public void method_2095() {
        ArrayList var1 = Lists.newArrayList();

        for (TrackedEntityInstance var3 : this.trackedEntities) {
            var3.method_2181(this.world.playerEntities);
            if (var3.field_2872 && var3.trackedEntity instanceof ServerPlayerEntity) {
                var1.add((ServerPlayerEntity)var3.trackedEntity);
            }
        }

        for (int var6 = 0; var6 < var1.size(); var6++) {
            ServerPlayerEntity var7 = (ServerPlayerEntity)var1.get(var6);

            for (TrackedEntityInstance var5 : this.trackedEntities) {
                if (var5.trackedEntity != var7) {
                    var5.method_2184(var7);
                }
            }
        }
    }

    public void method_10747(ServerPlayerEntity var1) {
        for (TrackedEntityInstance var3 : this.trackedEntities) {
            if (var3.trackedEntity == var1) {
                var3.method_2185(this.world.playerEntities);
            } else {
                var3.method_2184(var1);
            }
        }
    }

    public void sendToOtherTrackingEntities(Entity var1, Packet var2) {
        TrackedEntityInstance var3 = (TrackedEntityInstance)this.trackedEntityIds.get(var1.getEntityId());
        if (var3 != null) {
            var3.method_2179(var2);
        }
    }

    public void sendToAllTrackingEntities(Entity var1, Packet var2) {
        TrackedEntityInstance var3 = (TrackedEntityInstance)this.trackedEntityIds.get(var1.getEntityId());
        if (var3 != null) {
            var3.method_2183(var2);
        }
    }

    public void method_2096(ServerPlayerEntity var1) {
        for (TrackedEntityInstance var3 : this.trackedEntities) {
            var3.removeTrackingPlayer(var1);
        }
    }

    public void method_4410(ServerPlayerEntity var1, Chunk var2) {
        for (TrackedEntityInstance var4 : this.trackedEntities) {
            if (var4.trackedEntity != var1 && var4.trackedEntity.chunkX == var2.chunkX && var4.trackedEntity.chunkZ == var2.chunkZ) {
                var4.method_2184(var1);
            }
        }
    }
}

