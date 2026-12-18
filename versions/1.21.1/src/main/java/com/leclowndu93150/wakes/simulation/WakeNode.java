package com.leclowndu93150.wakes.simulation;

import com.leclowndu93150.wakes.config.WakesConfig;
import com.leclowndu93150.wakes.utils.WakesUtils;
import it.unimi.dsi.fastutil.longs.Long2FloatMap;
import it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class WakeNode {
    public final SimulationNode simulationNode;

    public final int x;
    public final int y;
    public final int z;
    public static final float WATER_OFFSET = 8 / 9f;

    public WakeNode NORTH = null;
    public WakeNode EAST = null;
    public WakeNode SOUTH = null;
    public WakeNode WEST = null;

    // TODO MAKE DISAPPEARANCE DEPENDENT ON WAVE VALUES INSTEAD OF AGE/TIME (MAYBE)
    public static int maxAge = 30;
    private static final float QUIET_AMPLITUDE = 1.0f;
    private static final int MAX_LINGER = 4;
    public int age = 0;
    private boolean dead = false;

    public float t = 0;
    public int floodLevel;

    public int cachedFluidColor;
    public boolean hasCachedFluidColor = false;

    private WakeNode(int x, int y, int z, int floodLevel) {
        this.simulationNode = new SimulationNode.WakeSimulation();
        this.x = x;
        this.y = y;
        this.z = z;
        this.floodLevel = floodLevel;
    }

    private WakeNode(long pos, int y) {
        this.simulationNode = new SimulationNode.WakeSimulation();
        int[] xz = WakesUtils.longAsPos(pos);
        this.x = xz[0];
        this.y = y;
        this.z = xz[1];
        this.floodLevel = WakesConfig.DEBUG.floodFillDistance.get();
    }

    public SimulationNode getSimulationNode(WakeNode neighboringNode) {
        if (neighboringNode == null || neighboringNode.isDead()) return null;
        return neighboringNode.simulationNode;
    }

    public void unlink() {
        if (this.NORTH != null) {
            this.NORTH.SOUTH = null;
            this.NORTH = null;
        }
        if (this.SOUTH != null) {
            this.SOUTH.NORTH = null;
            this.SOUTH = null;
        }
        if (this.EAST != null) {
            this.EAST.WEST = null;
            this.EAST = null;
        }
        if (this.WEST != null) {
            this.WEST.EAST = null;
            this.WEST = null;
        }
    }

    public boolean tick(WakeHandler wakeHandler) {
        if (!tickAdvance()) return false;
        tickSolve(wakeHandler);
        return true;
    }

    public boolean tickAdvance() {
        if (this.isDead()) return false;
        if (this.age++ >= WakeNode.maxAge) {
            if (this.age >= WakeNode.maxAge * MAX_LINGER || this.simulationNode.isQuiet(QUIET_AMPLITUDE)) {
                this.markDead();
                return false;
            }
        }
        this.t = Math.min(1f, this.age / (float) WakeNode.maxAge);
        this.simulationNode.advance();
        return true;
    }

    public void tickSolve(WakeHandler wakeHandler) {
        if (this.isDead()) return;

        this.simulationNode.solve(
                null,
                getSimulationNode(this.NORTH),
                getSimulationNode(this.SOUTH),
                getSimulationNode(this.EAST),
                getSimulationNode(this.WEST)
        );

        floodFill(wakeHandler);
    }

    public void floodFill(WakeHandler wakeHandler) {
        if (floodLevel > 0 && this.age > WakesConfig.DEBUG.floodFillTickDelay.get()) {
            if (this.NORTH == null) {
                wakeHandler.insert(new WakeNode(this.x, this.y, this.z - 1, floodLevel - 1));
            } else {
                this.NORTH.updateFloodLevel(floodLevel - 1);
            }
            if (this.EAST == null) {
                wakeHandler.insert(new WakeNode(this.x + 1, this.y, this.z, floodLevel - 1));
            } else {
                this.EAST.updateFloodLevel(floodLevel - 1);
            }
            if (this.SOUTH == null) {
                wakeHandler.insert(new WakeNode(this.x, this.y, this.z + 1, floodLevel - 1));
            } else {
                this.SOUTH.updateFloodLevel(floodLevel - 1);
            }
            if (this.WEST == null) {
                wakeHandler.insert(new WakeNode(this.x - 1, this.y, this.z, floodLevel - 1));
            } else {
                this.WEST.updateFloodLevel(floodLevel - 1);
            }
            floodLevel = 0;
            // TODO IF BLOCK IS BROKEN (AND WATER APPEARS IN ITS STEAD) RETRY FLOOD FILL
        }
    }

    public void updateAdjacency(WakeNode node) {
        if (node.x == this.x && node.z == this.z - 1) {
            this.NORTH = node;
            node.SOUTH = this;
            return;
        }
        if (node.x == this.x + 1 && node.z == this.z) {
            this.EAST = node;
            node.WEST = this;
            return;
        }
        if (node.x == this.x && node.z == this.z + 1) {
            this.SOUTH = node;
            node.NORTH = this;
            return;
        }
        if (node.x == this.x - 1 && node.z == this.z) {
            this.WEST = node;
            node.EAST = this;
        }
    }

    public void updateFloodLevel(int newLevel) {
        this.age = 0;
        if (newLevel > this.floodLevel) {
            this.floodLevel = newLevel;
        }
    }

    public boolean validPos(Level world) {
        FluidState fluidState = world.getFluidState(this.blockPos());
        FluidState fluidStateAbove = world.getFluidState(this.blockPos().above());
        if (WakesConfig.getFluidWhitelist().contains(fluidState.getType()) && fluidStateAbove.isEmpty()) {
            return fluidState.isSource();
        }
        return false;
    }

    public AABB toBox() {
        return new AABB(this.x, this.y, this.z, this.x + 1, this.y + (1 - WakeNode.WATER_OFFSET), this.z + 1);
    }

    public void revive(WakeNode node) {
        this.age = 0;
        this.simulationNode.initialValues = node.simulationNode.initialValues;
    }

    public void markDead() {
        this.dead = true;
    }

    public boolean isDead() {
        return this.dead;
    }

    public BlockPos blockPos() {
        return new BlockPos(this.x, this.y, this.z);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WakeNode wakeNode = (WakeNode) o;
        return x == wakeNode.x && z == wakeNode.z;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, z);
    }

    @Override
    public String toString() {
        return String.format("WakeNode{%d, %d, %d}", x, y, z);
    }
    public static class Factory {
        public static Set<WakeNode> splashNodes(Entity entity, int y) {
            int res = WakeHandler.resolution.res;
            int w = (int) (0.8 * entity.getBbWidth() * res / 2);
            int x = (int) (entity.getX() * res);
            int z = (int) (entity.getZ() * res);

            LongArrayList pixelsAffected = new LongArrayList();
            for (int i = -w; i < w; i++) {
                for (int j = -w; j < w; j++) {
                    if (i*i + j*j < w*w) {
                        pixelsAffected.add(WakesUtils.posAsLong(x + i, z + j));
                    }
                }
            }
            return pixelsToNodes(pixelsAffected, y, WakesConfig.GENERAL.splashStrength.get(), Math.abs(entity.getDeltaMovement().y));
        }

        public static Set<WakeNode> splashCircle(double x, int y, double z, float radius, float waveStrength, double velocity) {
            int res = WakeHandler.resolution.res;
            int w = (int) (radius * res);
            int px = (int) Math.floor(x * res);
            int pz = (int) Math.floor(z * res);

            LongArrayList pixelsAffected = new LongArrayList();
            for (int i = -w; i < w; i++) {
                for (int j = -w; j < w; j++) {
                    if (i * i + j * j < w * w) {
                        pixelsAffected.add(WakesUtils.posAsLong(px + i, pz + j));
                    }
                }
            }
            return pixelsToNodes(pixelsAffected, y, waveStrength, velocity);
        }

        public static Set<WakeNode> rowingNodes(Boat boat, int y) {
            Set<WakeNode> nodesAffected = new HashSet<>();
            double velocity = boat.getDeltaMovement().horizontalDistance();
            for (int i = 0; i < 2; i++) {
                if (boat.getPaddleState(i)) {
                    double phase = boat.paddlePositions[i] % (2*Math.PI);
                    if (Boat.PADDLE_SPEED / 2 <= phase && phase <= Boat.PADDLE_SOUND_TIME + Boat.PADDLE_SPEED) {
                        Vec3 rot = boat.getViewVector(1.0f);
                        double x = boat.getX() + (i == 1 ? -rot.z : rot.z);
                        double z = boat.getZ() + (i == 1 ? rot.x : -rot.x);
                        Vec3 paddlePos = new Vec3(x, y, z);
                        Vec3 dir = Vec3.directionFromRotation(0, boat.getYRot()).scale(velocity);
                        Vec3 from = paddlePos;
                        Vec3 to = paddlePos.add(dir.scale(2));
                        nodesAffected.addAll(nodeTrail(from.x, from.z, to.x, to.z, y, WakesConfig.GENERAL.paddleStrength.get(), velocity));
                    }
                }
            }
            return nodesAffected;
        }

        public static Set<WakeNode> nodeTrail(double fromX, double fromZ, double toX, double toZ, int y, float waveStrength, double velocity) {
            return nodeTrails(Collections.singletonList(new Trail(fromX, fromZ, toX, toZ)), y, waveStrength, velocity);
        }

        public static Set<WakeNode> nodeTrails(Iterable<Trail> trails, int y, float waveStrength, double velocity) {
            LongArrayList pixelsAffected = new LongArrayList();
            for (Trail trail : trails) {
                addNodeTrailPixels(trail, pixelsAffected);
            }
            return pixelsToNodes(pixelsAffected, y, waveStrength, velocity);
        }

        private static void addNodeTrailPixels(Trail trail, LongArrayList pixelsAffected) {
            int res = WakeHandler.resolution.res;
            int x1 = (int) (trail.fromX * res);
            int z1 = (int) (trail.fromZ * res);
            int x2 = (int) (trail.toX * res);
            int z2 = (int) (trail.toZ * res);

            WakesUtils.bresenhamLine(x1, z1, x2, z2, pixelsAffected::add);
        }

        public static Set<WakeNode> thickNodeTrail(double fromX, double fromZ, double toX, double toZ, int y, float waveStrength, double velocity, float width) {
            return thickNodeTrails(Collections.singletonList(new Trail(fromX, fromZ, toX, toZ)), y, waveStrength, velocity, width);
        }

        public static Set<WakeNode> thickNodeTrails(Iterable<Trail> trails, int y, float waveStrength, double velocity, float width) {
            LongArrayList pixelsAffected = new LongArrayList();
            for (Trail trail : trails) {
                addThickTrailPixels(trail, width, pixelsAffected);
            }
            return pixelsToNodes(pixelsAffected, y, waveStrength, velocity);
        }

        public static Set<WakeNode> fadingTrail(List<Vec3> points, int y, float strength, float width, int lifetime) {
            Long2FloatOpenHashMap values = new Long2FloatOpenHashMap();
            LongArrayList pixels = new LongArrayList();
            for (int i = 1; i < points.size(); i++) {
                float value = strength * (1 - (i - 0.5f) / lifetime);
                Vec3 from = points.get(i);
                Vec3 to = points.get(i - 1);
                pixels.clear();
                addThickTrailPixels(new Trail(from.x, from.z, to.x, to.z), width, pixels);
                for (LongIterator iterator = pixels.iterator(); iterator.hasNext();) {
                    long pixel = iterator.nextLong();
                    values.put(pixel, Math.max(values.get(pixel), value));
                }
            }
            return pixelsToNodes(values, y);
        }

        private static void addThickTrailPixels(Trail trail, float width, LongArrayList pixelsAffected) {
            // Skip wake generation for very large distances (likely teleports)
            double distanceSq = (trail.toX - trail.fromX) * (trail.toX - trail.fromX) + (trail.toZ - trail.fromZ) * (trail.toZ - trail.fromZ);
            if (distanceSq > 400) { // 20 blocks squared
                return;
            }

            int res = WakeHandler.resolution.res;
            int x1 = (int) Math.floor(trail.fromX * res);
            int z1 = (int) Math.floor(trail.fromZ * res);
            int x2 = (int) Math.floor(trail.toX * res);
            int z2 = (int) Math.floor(trail.toZ * res);
            int w = Math.max(1, (int) (0.8 * width * res / 2));

            double lineDx = x2 - x1;
            double lineDz = z1 - z2;
            double len = Math.sqrt(lineDx * lineDx + lineDz * lineDz);

            if (len > 1000 || len <= 0.0) {
                return;
            }

            double nx = (z1 - z2) / len;
            double nz = (x2 - x1) / len;
            for (int i = -w; i < w; i++) {
                WakesUtils.bresenhamLine((int) (x1 + nx * i), (int) (z1 + nz * i), (int) (x2 + nx * i), (int) (z2 + nz * i), pixelsAffected::add);
            }
        }

        public static Set<WakeNode> nodeLine(double x, int y, double z, float waveStrength, Vec3 velocity, float width) {
            int res = WakeHandler.resolution.res;
            Vec3 dir = velocity.normalize();
            double nx = -dir.z;
            double nz = dir.x;
            int w = (int) (0.8 * width * res / 2);

            int x1 = (int) (x * res - nx * w);
            int z1 = (int) (z * res - nz * w);
            int x2 = (int) (x * res + nx * w);
            int z2 = (int) (z * res + nz * w);

            LongArrayList pixelsAffected = new LongArrayList();
            WakesUtils.bresenhamLine(x1, z1, x2, z2, pixelsAffected::add);
            return pixelsToNodes(pixelsAffected, y, waveStrength, velocity.horizontalDistance());
        }

        private static Set<WakeNode> pixelsToNodes(LongArrayList pixelsAffected, int y, float waveStrength, double velocity) {
            if ((int) (waveStrength * velocity) < 1) {
                return new HashSet<>();
            }
            int res = WakeHandler.resolution.res;
            int power = WakeHandler.resolution.power;
            Long2ObjectOpenHashMap<LongOpenHashSet> pixelsInNodes = new Long2ObjectOpenHashMap<>();
            for (LongIterator iterator = pixelsAffected.iterator(); iterator.hasNext();) {
                long pixel = iterator.nextLong();
                int x = (int) (pixel >> 32);
                int z = (int) pixel;
                long k = WakesUtils.posAsLong(x >> power, z >> power);
                long v = WakesUtils.posAsLong(x % res, z % res);
                LongOpenHashSet subPixels = pixelsInNodes.get(k);
                if (subPixels == null) {
                    subPixels = new LongOpenHashSet();
                    pixelsInNodes.put(k, subPixels);
                }
                subPixels.add(v);
            }

            Set<WakeNode> nodesAffected = new HashSet<>(pixelsInNodes.size());
            for (LongIterator nodePositions = pixelsInNodes.keySet().iterator(); nodePositions.hasNext();) {
                long nodePos = nodePositions.nextLong();
                WakeNode node = new WakeNode(nodePos, y);
                LongIterator subPixels = pixelsInNodes.get(nodePos).iterator();
                while (subPixels.hasNext()) {
                    node.simulationNode.setInitialValue(subPixels.nextLong(), (int) (waveStrength * velocity));
                }
                nodesAffected.add(node);
            }
            return nodesAffected;
        }

        private static Set<WakeNode> pixelsToNodes(Long2FloatOpenHashMap values, int y) {
            int res = WakeHandler.resolution.res;
            int power = WakeHandler.resolution.power;
            Long2ObjectOpenHashMap<WakeNode> nodes = new Long2ObjectOpenHashMap<>();
            for (Long2FloatMap.Entry entry : values.long2FloatEntrySet()) {
                long pixel = entry.getLongKey();
                int x = (int) (pixel >> 32);
                int z = (int) pixel;
                long key = WakesUtils.posAsLong(x >> power, z >> power);
                WakeNode node = nodes.get(key);
                if (node == null) {
                    node = new WakeNode(key, y);
                    nodes.put(key, node);
                }
                node.simulationNode.setInitialValue(WakesUtils.posAsLong(x % res, z % res), entry.getFloatValue());
            }
            return new HashSet<>(nodes.values());
        }

        public static class Trail {
            public final double fromX;
            public final double fromZ;
            public final double toX;
            public final double toZ;

            public Trail(double fromX, double fromZ, double toX, double toZ) {
                this.fromX = fromX;
                this.fromZ = fromZ;
                this.toX = toX;
                this.toZ = toZ;
            }
        }
    }
}
