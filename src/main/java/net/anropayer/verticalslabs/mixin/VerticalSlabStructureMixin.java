// codex
package net.anropayer.verticalslabs.mixin;

import net.anropayer.verticalslabs.SlabSide;
import net.anropayer.verticalslabs.VerticalSlabs;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(StructureTemplate.class)
public abstract class VerticalSlabStructureMixin {
    // Match placeInWorld's mirror-then-rotate order for queried structure blocks.
    @Redirect(method = "filterBlocks(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructurePlaceSettings;Lnet/minecraft/world/level/block/Block;Z)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;rotate(Lnet/minecraft/world/level/block/Rotation;)Lnet/minecraft/world/level/block/state/BlockState;"),
            require = 1, allow = 1)
    private BlockState metaomni$mirrorSlab(BlockState state, Rotation rotation, BlockPos origin,
            StructurePlaceSettings settings, Block block, boolean transformPosition) {
        if (VerticalSlabs.side(state) != SlabSide.NONE) state = state.mirror(settings.getMirror());
        return state.rotate(rotation);
    }
}
