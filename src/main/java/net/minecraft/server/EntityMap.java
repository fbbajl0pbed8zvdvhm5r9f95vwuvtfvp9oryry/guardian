package net.minecraft.server;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Set;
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
import net.minecraft.entity.living.mob.ambient.BatEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.entity.living.mob.water.SquidEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.EggEntity;
import net.minecraft.entity.projectile.EnderPearlEntity;
import net.minecraft.entity.projectile.ExperienceBottleEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Int2ObjectHashMap;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.world.chunk.WorldChunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityMap {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ServerWorld world;
    private Set entities = Sets.newHashSet();
    private Int2ObjectHashMap entitiesById = new Int2ObjectHashMap();
    private int viewDistance;

    public EntityMap(ServerWorld var1) {
        this.world = var1;
        this.viewDistance = var1.getServer().getPlayerManager().getViewDistance();
    }

    public void onEntityAdded(Entity var1) {
        if (var1 instanceof ServerPlayerEntity) {
            this.startTracking(var1, 512, 2);
            ServerPlayerEntity var2 = (ServerPlayerEntity)var1;

            for (TrackedEntity var4 : this.entities) {
                if (var4.entity != var2) {
                    var4.updatePlayer(var2);
                }
            }
        } else if (var1 instanceof FishingBobberEntity) {
            this.startTracking(var1, 64, 5, true);
        } else if (var1 instanceof ArrowEntity) {
            this.startTracking(var1, 64, 20, false);
        } else if (var1 instanceof SmallFireballEntity) {
            this.startTracking(var1, 64, 10, false);
        } else if (var1 instanceof ProjectileEntity) {
            this.startTracking(var1, 64, 10, false);
        } else if (var1 instanceof SnowballEntity) {
            this.startTracking(var1, 64, 10, true);
        } else if (var1 instanceof EnderPearlEntity) {
            this.startTracking(var1, 64, 10, true);
        } else if (var1 instanceof EnderEyeEntity) {
            this.startTracking(var1, 64, 4, true);
        } else if (var1 instanceof EggEntity) {
            this.startTracking(var1, 64, 10, true);
        } else if (var1 instanceof PotionEntity) {
            this.startTracking(var1, 64, 10, true);
        } else if (var1 instanceof ExperienceBottleEntity) {
            this.startTracking(var1, 64, 10, true);
        } else if (var1 instanceof FireworksEntity) {
            this.startTracking(var1, 64, 10, true);
        } else if (var1 instanceof ItemEntity) {
            this.startTracking(var1, 64, 20, true);
        } else if (var1 instanceof MinecartEntity) {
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
        } else if (var1 instanceof SpawnableEntity) {
            this.startTracking(var1, 80, 3, true);
        } else if (var1 instanceof PrimedTntEntity) {
            this.startTracking(var1, 160, 10, true);
        } else if (var1 instanceof FallingBlockEntity) {
            this.startTracking(var1, 160, 20, true);
        } else if (var1 instanceof DecorationEntity) {
            this.startTracking(var1, 160, Integer.MAX_VALUE, false);
        } else if (var1 instanceof ArmorStandEntity) {
            boolean var5 = ((ArmorStandEntity)var1).isNoGravity();
            this.startTracking(var1, 160, var5 ? Integer.MAX_VALUE : 3, true);
        } else if (var1 instanceof ExperienceOrbEntity) {
            this.startTracking(var1, 160, 20, true);
        } else if (var1 instanceof EnderCrystalEntity) {
            this.startTracking(var1, 256, Integer.MAX_VALUE, false);
        }
    }

    public void startTracking(Entity var1, int var2, int var3) {
        this.startTracking(var1, var2, var3, false);
    }

    public void startTracking(Entity var1, int var2, int var3, boolean var4) {
        if (var2 > this.viewDistance) {
            var2 = this.viewDistance;
        }

        try {
            if (this.entitiesById.containsKey(var1.getNetworkId())) {
                throw new IllegalStateException("Entity is already tracked!");
            }

            TrackedEntity var5 = new TrackedEntity(var1, var2, var3, var4);
            this.entities.add(var5);
            this.entitiesById.put(var1.getNetworkId(), var5);
            var5.updatePlayers(this.world.players);
        } catch (Throwable var11) {
            CrashReport var6 = CrashReport.of(var11, "Adding entity to track");
            CrashReportCategory var7 = var6.addCategory("Entity To Track");
            var7.add("Tracking range", var2 + " blocks");
            var7.add("Update interval", new EntityMap__87668808(this, var3));
            var1.populateCrashReport(var7);
            CrashReportCategory var8 = var6.addCategory("Entity That Is Already Tracked");
            ((TrackedEntity)this.entitiesById.get(var1.getNetworkId())).entity.populateCrashReport(var8);

            try {
                throw new CrashException(var6);
            } catch (CrashException var10) {
                LOGGER.error("\"Silently\" catching entity tracking error.", var10);
            }
        }
    }

    public void onEntityRemoved(Entity var1) {
        if (var1 instanceof ServerPlayerEntity) {
            ServerPlayerEntity var2 = (ServerPlayerEntity)var1;

            for (TrackedEntity var4 : this.entities) {
                var4.removePlayer(var2);
            }
        }

        TrackedEntity var5 = (TrackedEntity)this.entitiesById.remove(var1.getNetworkId());
        if (var5 != null) {
            this.entities.remove(var5);
            var5.onRemoved();
        }
    }

    public void tick() {
        ArrayList var1 = Lists.newArrayList();

        for (TrackedEntity var3 : this.entities) {
            var3.tick(this.world.players);
            if (var3.moved && var3.entity instanceof ServerPlayerEntity) {
                var1.add((ServerPlayerEntity)var3.entity);
            }
        }

        for (int var6 = 0; var6 < var1.size(); var6++) {
            ServerPlayerEntity var7 = (ServerPlayerEntity)var1.get(var6);

            for (TrackedEntity var5 : this.entities) {
                if (var5.entity != var7) {
                    var5.updatePlayer(var7);
                }
            }
        }
    }

    public void updateVisibility(ServerPlayerEntity var1) {
        for (TrackedEntity var3 : this.entities) {
            if (var3.entity == var1) {
                var3.updatePlayers(this.world.players);
            } else {
                var3.updatePlayer(var1);
            }
        }
    }

    public void sendPacket(Entity var1, Packet var2) {
        TrackedEntity var3 = (TrackedEntity)this.entitiesById.get(var1.getNetworkId());
        if (var3 != null) {
            var3.sendPacket(var2);
        }
    }

    public void sendPacketToAll(Entity var1, Packet var2) {
        TrackedEntity var3 = (TrackedEntity)this.entitiesById.get(var1.getNetworkId());
        if (var3 != null) {
            var3.sendPacketToAll(var2);
        }
    }

    public void onPlayerRespawn(ServerPlayerEntity var1) {
        for (TrackedEntity var3 : this.entities) {
            var3.onPlayerRespawn(var1);
        }
    }

    public void addPlayer(ServerPlayerEntity var1, WorldChunk var2) {
        for (TrackedEntity var4 : this.entities) {
            if (var4.entity != var1 && var4.entity.chunkX == var2.chunkX && var4.entity.chunkZ == var2.chunkZ) {
                var4.updatePlayer(var1);
            }
        }
    }
}

