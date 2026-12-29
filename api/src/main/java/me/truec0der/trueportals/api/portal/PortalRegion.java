package me.truec0der.trueportals.api.portal;

import org.bukkit.Location;

/**
 * A box of blocks in one world. Either corner can come first. Both are inclusive.
 * @param world Bukkit world name
 * @param minX lowest X
 * @param minY lowest Y
 * @param minZ lowest Z
 * @param maxX highest X
 * @param maxY highest Y
 * @param maxZ highest Z
 */
public record PortalRegion(String world, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
    /**
     * {@return a builder for a region in one world}
     * @param world Bukkit world name
     */
    public static Builder builder(String world) {
        return new Builder(world);
    }

    /** Orders the two block positions independently on each axis. */
    public PortalRegion(String world, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        if (world == null || world.isBlank()) throw new IllegalArgumentException("Missing region.world");
        this.world = world;
        this.minX = Math.min(minX, maxX);
        this.minY = Math.min(minY, maxY);
        this.minZ = Math.min(minZ, maxZ);
        this.maxX = Math.max(minX, maxX);
        this.maxY = Math.max(minY, maxY);
        this.maxZ = Math.max(minZ, maxZ);
    }

    /**
     * {@return whether the location's block is inside this region}
     * @param location position to check, including its world
     */
    public boolean contains(Location location) {
        return location.getWorld() != null && world.equals(location.getWorld().getName())
                && location.getBlockX() >= minX && location.getBlockX() <= maxX
                && location.getBlockY() >= minY && location.getBlockY() <= maxY
                && location.getBlockZ() >= minZ && location.getBlockZ() <= maxZ;
    }

    /** Sets both corners of a region in block coordinates. */
    public static final class Builder {
        private final String world;
        private int[] pos1;
        private int[] pos2;

        private Builder(String world) {
            this.world = world;
        }

        /**
         * Sets the first corner.
         * @param x block X
         * @param y block Y
         * @param z block Z
         * @return this builder
         */
        public Builder pos1(int x, int y, int z) {
            pos1 = new int[]{x, y, z};
            return this;
        }

        /**
         * Sets the opposite corner.
         * @param x block X
         * @param y block Y
         * @param z block Z
         * @return this builder
         */
        public Builder pos2(int x, int y, int z) {
            pos2 = new int[]{x, y, z};
            return this;
        }

        /**
         * {@return the region bounded by both corners}
         * @throws IllegalArgumentException if the world name or a corner is missing
         */
        public PortalRegion build() {
            if (pos1 == null || pos2 == null) throw new IllegalArgumentException("Both region.pos1 and region.pos2 are required");
            return new PortalRegion(world, pos1[0], pos1[1], pos1[2], pos2[0], pos2[1], pos2[2]);
        }
    }
}
