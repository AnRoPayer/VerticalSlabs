// codex
package net.anropayer.verticalslabs.client;

import com.mojang.logging.LogUtils;
import com.mojang.math.Transformation;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import net.anropayer.verticalslabs.SlabSide;
import net.minecraft.client.renderer.block.model.MultiVariant;
import net.minecraft.client.renderer.block.model.Variant;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.resources.ResourceLocation;

public final class SlabVariants {
    private SlabVariants() {}

    public static Map<String, MultiVariant> expand(ResourceLocation id, Map<String, MultiVariant> source) {
        String property = SlabSide.PROPERTY.getName() + "=";
        if (source.keySet().stream().anyMatch(key -> key.contains(property))) return source;
        Map<String, MultiVariant> expanded = new LinkedHashMap<>();
        for (var entry : source.entrySet()) {
            String key = entry.getKey();
            MultiVariant original = entry.getValue();
            if (!Arrays.asList(key.split(",")).contains("type=bottom")) {
                expanded.put(key, original);
                continue;
            }
            for (SlabSide side : SlabSide.values()) {
                String variant = key + "," + property + side.getSerializedName();
                expanded.put(variant, side == SlabSide.NONE ? original : rotate(original, side));
            }
        }
        if (expanded.size() == source.size()) {
            LogUtils.getLogger().warn("No standard bottom variant for {}. Supply explicit metaomni_vertical models or exclude placement.", id);
            return source;
        }
        return expanded;
    }

    private static MultiVariant rotate(MultiVariant original, SlabSide side) {
        // X90 turns the empty upper half north. Rotate around world Y afterwards.
        int y = switch (side) {
            case NORTH -> 0;
            case EAST -> 90;
            case SOUTH -> 180;
            case WEST -> 270;
            default -> throw new IllegalArgumentException();
        };
        Transformation turn = BlockModelRotation.by(90, y).getRotation();
        return new MultiVariant(original.getVariants().stream().map(v ->
                new Variant(v.getModelLocation(), turn.compose(v.getRotation()), v.isUvLocked(), v.getWeight())).toList());
    }
}
