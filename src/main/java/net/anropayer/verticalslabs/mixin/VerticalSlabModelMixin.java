// codex
package net.anropayer.verticalslabs.mixin;

import java.util.Map;
import net.anropayer.verticalslabs.client.SlabVariants;
import net.anropayer.verticalslabs.SlabSide;
import net.minecraft.client.renderer.block.model.BlockModelDefinition;
import net.minecraft.client.renderer.block.model.MultiVariant;
import net.minecraft.client.resources.model.BlockStateModelLoader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockStateModelLoader.class)
public abstract class VerticalSlabModelMixin {
    // Expand before model groups are assigned, so changing only direction triggers a rebuild.
    @Redirect(method = "loadBlockStateDefinitions", require = 1, allow = 1,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/model/BlockModelDefinition;getVariants()Ljava/util/Map;"))
    private Map<String, MultiVariant> metaomni$variants(BlockModelDefinition definition, ResourceLocation id,
            StateDefinition<Block, BlockState> states) {
        Map<String, MultiVariant> source = definition.getVariants();
        if (states.getProperty(SlabSide.PROPERTY.getName()) != SlabSide.PROPERTY) return source;
        return SlabVariants.expand(id, source);
    }
}
