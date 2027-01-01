// codex
package net.anropayer.verticalslabs;

import java.lang.reflect.Method;
import java.util.Map;
import net.minecraft.core.Direction;

public final class WorldEditSlabTransform {
    private WorldEditSlabTransform() {}

    private static final class Api {
        static final ClassLoader LOADER = WorldEditSlabTransform.class.getClassLoader();
        static final Class<?> HOLDER = type("world.block.BlockStateHolder");
        static final Class<?> PROPERTY = type("registry.state.Property");
        static final Class<?> VECTOR = type("math.Vector3");
        static final Method BLOCK = method(HOLDER, "getBlockType");
        static final Method PROPERTIES = method(type("world.block.BlockType"), "getPropertyMap");
        static final Method VALUE = method(HOLDER, "getState", PROPERTY);
        static final Method WITH = method(HOLDER, "with", PROPERTY, Object.class);
        static final Method AT = method(VECTOR, "at", double.class, double.class, double.class);
        static final Method APPLY = method(type("math.transform.Transform"), "apply", VECTOR);
        static final Method X = method(VECTOR, "x");
        static final Method Y = method(VECTOR, "y");
        static final Method Z = method(VECTOR, "z");

        static Class<?> type(String name) {
            try {
                return Class.forName("com.sk89q.worldedit." + name, false, LOADER);
            } catch (ClassNotFoundException e) {
                throw new IllegalStateException("Missing WorldEdit type " + name, e);
            }
        }

        static Method method(Class<?> owner, String name, Class<?>... params) {
            try {
                return owner.getMethod(name, params);
            } catch (NoSuchMethodException e) {
                throw new IllegalStateException("Unsupported WorldEdit API: " + owner.getName() + "." + name, e);
            }
        }
    }

    public static Object apply(Object original, Object transform, Object result) {
        try {
            Object type = Api.BLOCK.invoke(original);
            // BlockType.getProperty throws on missing keys, including ordinary clipboard blocks.
            Map<?, ?> properties = (Map<?, ?>) Api.PROPERTIES.invoke(type);
            Object vertical = properties.get(SlabSide.PROPERTY.getName());
            if (vertical == null) return result;
            Object slabType = properties.get("type");
            if (slabType == null || !(Api.VALUE.invoke(original, slabType) instanceof String half)
                    || !("top".equals(half) || "bottom".equals(half))) return result;
            if (!(Api.VALUE.invoke(original, vertical) instanceof String side)) return result;
            Direction open = "top".equals(half) ? Direction.DOWN : Direction.UP;
            if ("bottom".equals(half) && !"none".equals(side)) open = Direction.byName(side);
            if (open == null) return result;

            // Subtract the transformed origin to ignore clipboard translation.
            Object zero = Api.APPLY.invoke(transform, Api.AT.invoke(null, 0.0, 0.0, 0.0));
            Object point = Api.APPLY.invoke(transform, Api.AT.invoke(null,
                    (double) open.getStepX(), (double) open.getStepY(), (double) open.getStepZ()));
            double x = delta(Api.X, point, zero);
            double y = delta(Api.Y, point, zero);
            double z = delta(Api.Z, point, zero);
            if (!Double.isFinite(x + y + z) || (x == 0 && y == 0 && z == 0)) return result;
            Direction next = Direction.getNearest(x, y, z);
            result = Api.WITH.invoke(result, slabType, next == Direction.DOWN ? "top" : "bottom");
            return Api.WITH.invoke(result, vertical, next.getAxis().isHorizontal() ? next.getName() : "none");
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not transform vertical slab through WorldEdit", e);
        }
    }

    private static double delta(Method component, Object point, Object origin) throws ReflectiveOperationException {
        return (double) component.invoke(point) - (double) component.invoke(origin);
    }
}
