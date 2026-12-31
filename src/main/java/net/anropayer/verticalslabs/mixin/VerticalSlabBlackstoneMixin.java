// codex
package net.anropayer.verticalslabs.mixin;

import net.anropayer.verticalslabs.SlabSide;
import net.anropayer.verticalslabs.VerticalSlabs;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlackstoneReplaceProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlackstoneReplaceProcessor.class)
public abstract class VerticalSlabBlackstoneMixin {
    @Inject(method = "processBlock", at = @At("RETURN"), cancellable = true, require = 1)
    private void metaomni$keepSide(LevelReader level, BlockPos origin, BlockPos pivot, StructureBlockInfo raw,
            StructureBlockInfo current, StructurePlaceSettings settings, CallbackInfoReturnable<StructureBlockInfo> cir) {
        StructureBlockInfo result = cir.getReturnValue();
        if (result == null || result == current || !result.state().hasProperty(SlabSide.PROPERTY)) return;
        SlabSide side = VerticalSlabs.side(current.state());
        if (side == SlabSide.NONE) return;
        cir.setReturnValue(new StructureBlockInfo(result.pos(), result.state().setValue(SlabSide.PROPERTY, side)
                .setValue(SlabBlock.WATERLOGGED, current.state().getValue(SlabBlock.WATERLOGGED)), result.nbt()));
    }
}
