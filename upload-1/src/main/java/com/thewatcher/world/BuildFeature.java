package com.thewatcher.world;

import com.thewatcher.gen.Builds;
import com.thewatcher.horror.RealmBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

/** Places one of the mod's builds during world generation, on fairly flat, dry ground. */
public class BuildFeature extends Feature<DefaultFeatureConfig> {
    private final Builds.Kind kind;

    public BuildFeature(Builds.Kind kind) {
        super(DefaultFeatureConfig.CODEC);
        this.kind = kind;
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> ctx) {
        StructureWorldAccess world = ctx.getWorld();
        BlockPos o = ctx.getOrigin();
        int reach = switch (kind) { case HANGING_TREE, WELL -> 3; case WATCHTOWER -> 5; case CHAPEL, GRAVEYARD, BURNED_HOUSE -> 9; default -> 7; };
        if (!placeable(world, o, reach)) return false;
        place(world, kind, o, ctx.getRandom().nextLong());
        return true;
    }

    /** Dry ground, and no more than 3 blocks up or down anywhere across the footprint. */
    public static boolean placeable(StructureWorldAccess world, BlockPos o, int r) {
        BlockState ground = world.getBlockState(o.down());
        if (!ground.getFluidState().isEmpty() || ground.isOf(Blocks.ICE) || ground.isOf(Blocks.PACKED_ICE)) return false;
        if (!world.getBlockState(o).getFluidState().isEmpty()) return false;
        for (int dx = -r; dx <= r; dx += r)
            for (int dz = -r; dz <= r; dz += r) {
                int y = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, o.getX() + dx, o.getZ() + dz);
                if (Math.abs(y - o.getY()) > 3) return false;
            }
        return true;
    }

    /** Builds it (used by world generation and by /watcher build). */
    public static void place(net.minecraft.world.WorldAccess world, Builds.Kind kind, BlockPos o, long seed) {
        Builds.build(kind, RealmBlocks.sink(world), o.getX(), o.getY(), o.getZ(), new java.util.Random(seed));
        java.util.Random jr = new java.util.Random(seed ^ 0x5EED);
        switch (kind) {
            case CABIN -> Journal.fillChest(world, o.add(-3, 0, -2), jr);
            case WATCHTOWER -> Journal.fillChest(world, o.add(1, 25, 2), jr, Journal.create("watch log", Journal.WATCH_LOG));
            case BURNED_HOUSE -> Journal.fillChest(world, o.add(3, 0, 3), jr, Journal.create("the last pages", Journal.LAST_PAGES));
            default -> {}
        }
    }
}
