package com.example.homelander.ability;

import com.example.homelander.network.AbilityPacket;
import com.example.homelander.registry.ModItems;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber
public final class HomelanderAbilities {
    private static final Map<UUID, Boolean> LASERS = new HashMap<>();
    private static final Map<UUID, Integer> LASER_TICKS = new HashMap<>();
    private static final double LASER_RANGE = 28.0D;

    public static boolean hasFullSuit(ServerPlayer player) {
        return player.getInventory().getArmor(0).is(ModItems.HOMELANDER_BOOTS.get())
                && player.getInventory().getArmor(1).is(ModItems.HOMELANDER_LEGGINGS.get())
                && player.getInventory().getArmor(2).is(ModItems.HOMELANDER_CHESTPLATE.get());
    }

    public static void handlePacket(ServerPlayer player, AbilityPacket packet) {
        if (!hasFullSuit(player)) {
            stopFlight(player);
            LASERS.remove(player.getUUID());
            return;
        }
        if (packet.flightToggle()) {
            if (player.getAbilities().mayfly) {
                player.getAbilities().flying = !player.getAbilities().flying;
            } else {
                player.getAbilities().mayfly = true;
                player.getAbilities().flying = true;
            }
            player.onUpdateAbilities();
        }
        LASERS.put(player.getUUID(), packet.laserActive());
    }

    private static void stopFlight(ServerPlayer player) {
        if (!player.isCreative() && !player.isSpectator()) {
            player.getAbilities().flying = false;
            player.getAbilities().mayfly = false;
            player.onUpdateAbilities();
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (!hasFullSuit(player)) {
            stopFlight(player);
            LASERS.remove(player.getUUID());
            return;
        }
        if (LASERS.getOrDefault(player.getUUID(), false)) {
            tickLaser(player);
        }
    }

    private static void tickLaser(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) return;
        Vec3 start = player.getEyePosition();
        Vec3 direction = player.getLookAngle().normalize();
        Vec3 end = start.add(direction.scale(LASER_RANGE));
        var blockHit = level.clip(new net.minecraft.world.level.ClipContext(
                start, end, net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, player));
        Vec3 beamEnd = blockHit.getType() == net.minecraft.world.phys.HitResult.Type.MISS
                ? end : blockHit.getLocation();

        DustParticleOptions red = new DustParticleOptions(new Vector3f(1.0F, 0.015F, 0.015F), 1.35F);
        int steps = Math.max(1, (int)(start.distanceTo(beamEnd) * 2.0D));
        for (int i = 0; i <= steps; i++) {
            Vec3 point = start.lerp(beamEnd, (double)i / steps);
            level.sendParticles(red, point.x, point.y, point.z, 1, 0.015, 0.015, 0.015, 0.0);
        }

        int tick = LASER_TICKS.merge(player.getUUID(), 1, Integer::sum);
        if (tick % 10 != 0) return;

        AABB search = new AABB(start, beamEnd).inflate(0.65D);
        LivingEntity target = null;
        double nearest = Double.MAX_VALUE;
        for (Entity entity : level.getEntities(player, search, e -> e instanceof LivingEntity && e.isPickable())) {
            LivingEntity living = (LivingEntity) entity;
            AABB box = living.getBoundingBox().inflate(0.25D);
            if (box.clip(start, beamEnd).isPresent()) {
                double distance = start.distanceToSqr(living.position());
                if (distance < nearest) {
                    nearest = distance;
                    target = living;
                }
            }
        }
        if (target != null && target != player) {
            target.hurt(player.damageSources().playerAttack(player), 6.0F);
            target.setSecondsOnFire(2);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getEntity().getUUID();
        LASERS.remove(id);
        LASER_TICKS.remove(id);
    }

    private HomelanderAbilities() {}
}
