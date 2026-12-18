package com.leclowndu93150.wakes.compat.fishnships;

import com.leclowndu93150.wakes.platform.Services;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FishNShipsCompat {

    private static final double PADDLE_SPEED = Math.PI / 8.0;
    private static final double PADDLE_SOUND_TIME = Math.PI / 4.0;
    private static final float BOW_CLEARANCE = 0.375F;
    private static final Hull BOAT = new Hull(1.0F, 1.0F, 1.25F, 1.0F, 0.19F);
    private static final Hull SAILBOAT = new Hull(1.0F, 1.0F, 1.25F, 0.0F, 0.0F);
    private static final Hull CANOE = new Hull(1.44F, 1.44F, 1.25F, 1.0F, 0.06F);
    private static final Hull DINGHY = new Hull(1.44F, 1.44F, 1.75F, 1.25F, 0.06F);
    private static final Hull RAFT = new Hull(1.5F, 1.5F, 3.0F, 0.0F, 0.0F);
    private static final Hull SHIP = new Hull(2.56F, 2.63F, 2.3F, 0.0F, 0.0F);
    private static final Paddles NO_PADDLES = new Paddles(null, null);
    private static final Class<?> VESSEL = vesselClass();
    private static final Map<Class<?>, Paddles> PADDLES = new HashMap<>();
    private static final Map<EntityType<?>, Hull> HULLS = new HashMap<>();

    private FishNShipsCompat() {}

    public static boolean isVessel(Entity entity) {
        return VESSEL != null && VESSEL.isInstance(entity);
    }

    public static Hull hull(Entity entity) {
        if (!isVessel(entity)) return null;
        return HULLS.computeIfAbsent(entity.getType(), FishNShipsCompat::hullOf);
    }

    public static List<Vec3> paddlesInWater(Entity vessel, double y) {
        List<Vec3> positions = new ArrayList<>();
        Paddles paddles = PADDLES.computeIfAbsent(vessel.getClass(), FishNShipsCompat::paddles);
        if (paddles == NO_PADDLES) return positions;

        try {
            float[] phases = (float[]) paddles.positions().get(vessel);
            Vec3 rot = vessel.getViewVector(1.0F);
            Hull hull = hull(vessel);
            float reach = hull.paddleReach();
            double x = vessel.getX() + rot.x * hull.paddleForward();
            double z = vessel.getZ() + rot.z * hull.paddleForward();
            for (int i = 0; i < 2; i++) {
                if (!(boolean) paddles.state().invoke(vessel, i)) continue;

                double phase = phases[i] % (2 * Math.PI);
                if (PADDLE_SPEED / 2 <= phase && phase <= PADDLE_SOUND_TIME + PADDLE_SPEED) {
                    float side = i == 1 ? -reach : reach;
                    positions.add(new Vec3(x + rot.z * side, y, z - rot.x * side));
                }
            }
        } catch (ReflectiveOperationException exception) {
            PADDLES.put(vessel.getClass(), NO_PADDLES);
        }
        return positions;
    }

    private static Hull hullOf(EntityType<?> type) {
        String path = EntityType.getKey(type).getPath();
        if (path.contains("ship")) return SHIP;
        if (path.contains("raft")) return RAFT;
        if (path.contains("dinghy")) return DINGHY;
        if (path.contains("canoe")) return CANOE;
        if (path.contains("sailboat")) return SAILBOAT;
        return BOAT;
    }

    private static Paddles paddles(Class<?> type) {
        try {
            Method state = type.getMethod("getPaddleState", int.class);
            Field positions = field(type, "paddlePositions");
            positions.setAccessible(true);
            return new Paddles(state, positions);
        } catch (ReflectiveOperationException exception) {
            return NO_PADDLES;
        }
    }

    private static Field field(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (field.getName().equals(name)) return field;
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static Class<?> vesselClass() {
        if (!Services.PLATFORM.isModLoaded("fish_n_ships")) return null;

        try {
            return Class.forName("dev.hybridlabs.hapi.entity.base.vehicle.BaseBoatEntity");
        } catch (ClassNotFoundException exception) {
            return null;
        }
    }

    public record Hull(float bow, float stern, float beam, float paddleReach, float paddleForward) {
        public float bowReach() {
            return bow + BOW_CLEARANCE;
        }
    }

    private record Paddles(Method state, Field positions) {}
}
