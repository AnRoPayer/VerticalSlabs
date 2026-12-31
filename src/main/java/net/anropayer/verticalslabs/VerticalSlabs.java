// codex
package net.anropayer.verticalslabs;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.WeatheringCopperSlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class VerticalSlabs {
    private VerticalSlabs() {}

    // Only affects placement, never the state ID table or previously saved geometry.
    private static final Set<String> EXCLUDED = Arrays.stream(
            System.getProperty("metaomni_cmd.verticalSlabExclusions", "").split(","))
            .map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toUnmodifiableSet());

    public static boolean supports(Block block) {
        return block.getClass() == SlabBlock.class || block.getClass() == WeatheringCopperSlabBlock.class;
    }

    public static SlabSide side(BlockState state) {
        return state.hasProperty(SlabSide.PROPERTY) && state.getValue(SlabBlock.TYPE) == SlabType.BOTTOM
                ? state.getValue(SlabSide.PROPERTY) : SlabSide.NONE;
    }

    private static final VoxelShape NORTH = Block.box(0, 0, 8, 16, 16, 16);
    private static final VoxelShape SOUTH = Block.box(0, 0, 0, 16, 16, 8);
    private static final VoxelShape WEST = Block.box(8, 0, 0, 16, 16, 16);
    private static final VoxelShape EAST = Block.box(0, 0, 0, 8, 16, 16);

    public static VoxelShape shape(SlabSide side) {
        return switch (side) {
            case NORTH -> NORTH;
            case SOUTH -> SOUTH;
            case EAST -> EAST;
            case WEST -> WEST;
            case NONE -> throw new IllegalArgumentException("Horizontal slab uses vanilla shape");
        };
    }

    public static boolean vertical(Block block, BlockPlaceContext ctx) {
        if (ctx.getHand() != InteractionHand.OFF_HAND || ctx.getPlayer() == null
                || !ctx.getItemInHand().is(block.asItem())) return false;
        if (EXCLUDED.isEmpty()) return true;
        ResourceLocation id = block.builtInRegistryHolder().key().location();
        return !EXCLUDED.contains(id.toString());
    }

    public static SlabSide incoming(BlockPlaceContext ctx) {
        BlockPos pos = ctx.getClickedPos();
        return SlabSide.placement(ctx.getClickedFace(), ctx.getClickLocation().x - pos.getX(),
                ctx.getClickLocation().z - pos.getZ(), ctx.getHorizontalDirection());
    }

    public static boolean merge(SlabSide side, BlockPlaceContext ctx) {
        return side.accepts(true, ctx.replacingClickedOnBlock(), ctx.getClickedFace(), incoming(ctx));
    }
}
