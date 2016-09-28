package net.minecraft.server;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.entity.EnderEyeEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.FireworksEntity;
import net.minecraft.entity.FishingBobberEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.PrimedTntEntity;
import net.minecraft.entity.SpawnableEntity;
import net.minecraft.entity.decoration.DecorationEntity;
import net.minecraft.entity.living.ArmorStandEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.ambient.BatEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.entity.living.mob.monster.illager.EvokerFangsEntity;
import net.minecraft.entity.living.mob.water.SquidEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.EggEntity;
import net.minecraft.entity.projectile.EnderPearlEntity;
import net.minecraft.entity.projectile.ExperienceBottleEntity;
import net.minecraft.entity.projectile.LlamaSpitEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.ShulkerBulletEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AttachEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPassengersS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Int2ObjectHashMap;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.crash.CrashReportDetail;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.chunk.WorldChunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityMap {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ServerWorld world;
    private final Set<TrackedEntity> entities = Sets.newHashSet();
    private final Int2ObjectHashMap<TrackedEntity> entitiesById = new Int2ObjectHashMap<>();
    private int viewDistance;

    public EntityMap(ServerWorld serverWorld) {
        this.world = serverWorld;
        this.viewDistance = serverWorld.getServer().getPlayerManager().getViewDistance();
    }

    public static long packCoordinate(double d) {
        return MathHelper.lfloor(d * 4096.0);
    }

    @Environment(EnvType.CLIENT)
    public static void updatePosition(Entity entity, double d, double e, double f) {
        entity.lastKnownX = packCoordinate(d);
        entity.lastKnownY = packCoordinate(e);
        entity.lastKnownZ = packCoordinate(f);
    }

    public void onEntityAdded(Entity entity) {
        if (entity instanceof ServerPlayerEntity) {
            this.startTracking(entity, 512, 2);
            ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)entity;

            for (TrackedEntity trackedEntity : this.entities) {
                if (trackedEntity.getEntity() != serverPlayerEntity) {
                    trackedEntity.updatePlayer(serverPlayerEntity);
                }
            }
        } else if (entity instanceof FishingBobberEntity) {
            this.startTracking(entity, 64, 5, true);
        } else if (entity instanceof AbstractArrowEntity) {
            this.startTracking(entity, 64, 20, false);
        } else if (entity instanceof SmallFireballEntity) {
            this.startTracking(entity, 64, 10, false);
        } else if (entity instanceof ProjectileEntity) {
            this.startTracking(entity, 64, 10, true);
        } else if (entity instanceof SnowballEntity) {
            this.startTracking(entity, 64, 10, true);
        } else if (entity instanceof LlamaSpitEntity) {
            this.startTracking(entity, 64, 10, false);
        } else if (entity instanceof EnderPearlEntity) {
            this.startTracking(entity, 64, 10, true);
        } else if (entity instanceof EnderEyeEntity) {
            this.startTracking(entity, 64, 4, true);
        } else if (entity instanceof EggEntity) {
            this.startTracking(entity, 64, 10, true);
        } else if (entity instanceof PotionEntity) {
            this.startTracking(entity, 64, 10, true);
        } else if (entity instanceof ExperienceBottleEntity) {
            this.startTracking(entity, 64, 10, true);
        } else if (entity instanceof FireworksEntity) {
            this.startTracking(entity, 64, 10, true);
        } else if (entity instanceof ItemEntity) {
            this.startTracking(entity, 64, 20, true);
        } else if (entity instanceof MinecartEntity) {
            this.startTracking(entity, 80, 3, true);
        } else if (entity instanceof BoatEntity) {
            this.startTracking(entity, 80, 3, true);
        } else if (entity instanceof SquidEntity) {
            this.startTracking(entity, 64, 3, true);
        } else if (entity instanceof WitherEntity) {
            this.startTracking(entity, 80, 3, false);
        } else if (entity instanceof ShulkerBulletEntity) {
            this.startTracking(entity, 80, 3, true);
        } else if (entity instanceof BatEntity) {
            this.startTracking(entity, 80, 3, false);
        } else if (entity instanceof EnderDragonEntity) {
            this.startTracking(entity, 160, 3, true);
        } else if (entity instanceof SpawnableEntity) {
            this.startTracking(entity, 80, 3, true);
        } else if (entity instanceof PrimedTntEntity) {
            this.startTracking(entity, 160, 10, true);
        } else if (entity instanceof FallingBlockEntity) {
            this.startTracking(entity, 160, 20, true);
        } else if (entity instanceof DecorationEntity) {
            this.startTracking(entity, 160, Integer.MAX_VALUE, false);
        } else if (entity instanceof ArmorStandEntity) {
            this.startTracking(entity, 160, 3, true);
        } else if (entity instanceof ExperienceOrbEntity) {
            this.startTracking(entity, 160, 20, true);
        } else if (entity instanceof AreaEffectCloudEntity) {
            this.startTracking(entity, 160, Integer.MAX_VALUE, true);
        } else if (entity instanceof EnderCrystalEntity) {
            this.startTracking(entity, 256, Integer.MAX_VALUE, false);
        } else if (entity instanceof EvokerFangsEntity) {
            this.startTracking(entity, 160, 2, false);
        }
    }

    public void startTracking(Entity entity, int i, int j) {
        this.startTracking(entity, i, j, false);
    }

    public void startTracking(Entity entity, int i, final int j, boolean bl) {
        try {
            if (this.entitiesById.containsKey(entity.getNetworkId())) {
                throw new IllegalStateException("Entity is already tracked!");
            }

            TrackedEntity trackedEntity = new TrackedEntity(entity, i, this.viewDistance, j, bl);
            this.entities.add(trackedEntity);
            this.entitiesById.put(entity.getNetworkId(), trackedEntity);
            trackedEntity.updatePlayers(this.world.players);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Adding entity to track");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Entity To Track");
            crashReportCategory.add("Tracking range", i + " blocks");
            crashReportCategory.add("Update interval", new CrashReportDetail<String>() {
                public String call() throws Exception {
                    String string = "Once per " + j + " ticks";
                    if (j == Integer.MAX_VALUE) {
                        string = "Maximum (" + string + ")";
                    }

                    return string;
                }
            });
            entity.populateCrashReport(crashReportCategory);
            this.entitiesById.get(entity.getNetworkId()).getEntity().populateCrashReport(crashReport.addCategory("Entity That Is Already Tracked"));

            try {
                throw new CrashException(crashReport);
            } catch (CrashException crashException) {
                LOGGER.error("\"Silently\" catching entity tracking error.", crashException);
            }
        }
    }

    public void onEntityRemoved(Entity entity) {
        if (entity instanceof ServerPlayerEntity) {
            ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)entity;

            for (TrackedEntity trackedEntity : this.entities) {
                trackedEntity.removePlayer(serverPlayerEntity);
            }
        }

        TrackedEntity trackedEntity2 = this.entitiesById.remove(entity.getNetworkId());
        if (trackedEntity2 != null) {
            this.entities.remove(trackedEntity2);
            trackedEntity2.onRemoved();
        }
    }

    public void tick() {
        List<ServerPlayerEntity> list = Lists.newArrayList();

        for (TrackedEntity trackedEntity : this.entities) {
            trackedEntity.tick(this.world.players);
            if (trackedEntity.moved) {
                Entity entity = trackedEntity.getEntity();
                if (entity instanceof ServerPlayerEntity) {
                    list.add((ServerPlayerEntity)entity);
                }
            }
        }

        for (int i = 0; i < list.size(); i++) {
            ServerPlayerEntity serverPlayerEntity = list.get(i);

            for (TrackedEntity trackedEntity2 : this.entities) {
                if (trackedEntity2.getEntity() != serverPlayerEntity) {
                    trackedEntity2.updatePlayer(serverPlayerEntity);
                }
            }
        }
    }

    public void updateVisibility(ServerPlayerEntity serverPlayerEntity) {
        for (TrackedEntity trackedEntity : this.entities) {
            if (trackedEntity.getEntity() == serverPlayerEntity) {
                trackedEntity.updatePlayers(this.world.players);
            } else {
                trackedEntity.updatePlayer(serverPlayerEntity);
            }
        }
    }

    public void sendPacket(Entity entity, Packet<?> packet) {
        TrackedEntity trackedEntity = this.entitiesById.get(entity.getNetworkId());
        if (trackedEntity != null) {
            trackedEntity.sendPacket(packet);
        }
    }

    public void sendPacketToAll(Entity entity, Packet<?> packet) {
        TrackedEntity trackedEntity = this.entitiesById.get(entity.getNetworkId());
        if (trackedEntity != null) {
            trackedEntity.sendPacketToAll(packet);
        }
    }

    public void onPlayerRespawn(ServerPlayerEntity serverPlayerEntity) {
        for (TrackedEntity trackedEntity : this.entities) {
            trackedEntity.onPlayerRespawn(serverPlayerEntity);
        }
    }

    public void addPlayer(ServerPlayerEntity serverPlayerEntity, WorldChunk worldChunk) {
        List<Entity> list = Lists.newArrayList();
        List<Entity> list2 = Lists.newArrayList();

        for (TrackedEntity trackedEntity : this.entities) {
            Entity entity = trackedEntity.getEntity();
            if (entity != serverPlayerEntity && entity.chunkX == worldChunk.chunkX && entity.chunkZ == worldChunk.chunkZ) {
                trackedEntity.updatePlayer(serverPlayerEntity);
                if (entity instanceof MobEntity && ((MobEntity)entity).getLeashHolder() != null) {
                    list.add(entity);
                }

                if (!entity.getPassengers().isEmpty()) {
                    list2.add(entity);
                }
            }
        }

        if (!list.isEmpty()) {
            for (Entity entity2 : list) {
                serverPlayerEntity.networkHandler.sendPacket(new AttachEntityS2CPacket(entity2, ((MobEntity)entity2).getLeashHolder()));
            }
        }

        if (!list2.isEmpty()) {
            for (Entity entity3 : list2) {
                serverPlayerEntity.networkHandler.sendPacket(new EntityPassengersS2CPacket(entity3));
            }
        }
    }

    public void updateViewDistance(int i) {
        this.viewDistance = (i - 1) * 16;

        for (TrackedEntity trackedEntity : this.entities) {
            trackedEntity.setViewDistance(this.viewDistance);
        }
    }
}

