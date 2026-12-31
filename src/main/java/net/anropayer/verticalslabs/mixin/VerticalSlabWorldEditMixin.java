// codex
package net.anropayer.verticalslabs.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.sk89q.worldedit.extent.transform.BlockTransformExtent", remap = false)
public abstract class VerticalSlabWorldEditMixin {
    @Inject(method = "transform(Lcom/sk89q/worldedit/world/block/BlockStateHolder;Lcom/sk89q/worldedit/math/transform/Transform;)Lcom/sk89q/worldedit/world/block/BlockStateHolder;",
            at = @At("RETURN"), cancellable = true, require = 1)
    private static void metaomni$transformSlab(@Coerce Object original, @Coerce Object transform,
            CallbackInfoReturnable<Object> cir) {
        cir.setReturnValue(net.anropayer.verticalslabs.WorldEditSlabTransform.apply(original, transform, cir.getReturnValue()));
    }
}
