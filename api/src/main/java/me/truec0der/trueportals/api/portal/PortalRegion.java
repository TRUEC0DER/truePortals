package me.truec0der.trueportals.api.portal;

import org.bukkit.Location;

public record PortalRegion(String world, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
    public static Builder builder(String world) {
        return new Builder(world);
    }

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

    public boolean contains(Location location) {
        return location.getWorld() != null && world.equals(location.getWorld().getName())
                && location.getBlockX() >= minX && location.getBlockX() <= maxX
                && location.getBlockY() >= minY && location.getBlockY() <= maxY
                && location.getBlockZ() >= minZ && location.getBlockZ() <= maxZ;
    }

    public static final class Builder {
        private final String world;
        private int[] pos1;
        private int[] pos2;

        private Builder(String world) {
            this.world = world;
        }

        public Builder pos1(int x, int y, int z) {
            pos1 = new int[]{x, y, z};
            return this;
        }

        public Builder pos2(int x, int y, int z) {
            pos2 = new int[]{x, y, z};
            return this;
        }

        public PortalRegion build() {
            if (pos1 == null || pos2 == null) throw new IllegalArgumentException("Both region.pos1 and region.pos2 are required");
            return new PortalRegion(world, pos1[0], pos1[1], pos1[2], pos2[0], pos2[1], pos2[2]);
        }
    }
}
