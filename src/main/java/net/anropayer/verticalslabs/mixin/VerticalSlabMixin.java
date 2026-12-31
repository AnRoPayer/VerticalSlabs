// codex
package net.anropayer.verticalslabs.mixin;

import net.anropayer.verticalslabs.SlabSide;
import net.anropayer.verticalslabs.VerticalSlabs;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SlabBlock.class)
public abstract class VerticalSlabMixin extends Block {
    protected VerticalSlabMixin(Properties properties) {
        super(properties);
    }

    @Inject(method = "createBlockStateDefinition", at = @At("TAIL"), require = 1)
    private void metaomni$defineSide(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo ci) {
        if (VerticalSlabs.supports(this)) builder.add(SlabSide.PROPERTY);
    }

    @Inject(method = "getShape", at = @At("HEAD"), cancellable = true, require = 1)
    private void metaomni$verticalShape(BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context, CallbackInfoReturnable<VoxelShape> cir) {
        SlabSide side = VerticalSlabs.side(state);
        if (side != SlabSide.NONE) cir.setReturnValue(VerticalSlabs.shape(side));
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        SlabSide side = VerticalSlabs.side(state);
        return side == SlabSide.NONE ? super.rotate(state, rotation)
                : state.setValue(SlabSide.PROPERTY, SlabSide.of(rotation.rotate(side.open)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        SlabSide side = VerticalSlabs.side(state);
        return side == SlabSide.NONE ? super.mirror(state, mirror)
                : state.setValue(SlabSide.PROPERTY, SlabSide.of(mirror.mirror(side.open)));
    }

    @Inject(method = "canBeReplaced", at = @At("HEAD"), cancellable = true, require = 1)
    private void metaomni$replaceSide(BlockState state, BlockPlaceContext ctx, CallbackInfoReturnable<Boolean> cir) {
        if (!state.hasProperty(SlabSide.PROPERTY)) return;
        SlabSide side = VerticalSlabs.side(state);
        boolean vertical = VerticalSlabs.vertical(this, ctx);
        if (vertical || side != SlabSide.NONE) cir.setReturnValue(vertical && VerticalSlabs.merge(side, ctx));
    }

    // Keep the vanilla water lookup. BlockItem still checks obstruction before writing anything.
    @Inject(method = "getStateForPlacement", at = @At("RETURN"), cancellable = true, require = 1)
    private void metaomni$placeSide(BlockPlaceContext ctx, CallbackInfoReturnable<BlockState> cir) {
        BlockState result = cir.getReturnValue();
        if (result == null || !result.hasProperty(SlabSide.PROPERTY)) return;
        boolean vertical = VerticalSlabs.vertical(this, ctx);
        if (result.getValue(SlabBlock.TYPE) == SlabType.DOUBLE) {
            SlabSide old = VerticalSlabs.side(ctx.getLevel().getBlockState(ctx.getClickedPos()));
            if ((vertical || old != SlabSide.NONE) && !(vertical && VerticalSlabs.merge(old, ctx))) {
                cir.setReturnValue(null);
                return;
            }
            cir.setReturnValue(result.setValue(SlabSide.PROPERTY, SlabSide.NONE));
        } else if (vertical) {
            cir.setReturnValue(result.setValue(SlabBlock.TYPE, SlabType.BOTTOM)
                    .setValue(SlabSide.PROPERTY, VerticalSlabs.incoming(ctx)));
        }
    }
}
