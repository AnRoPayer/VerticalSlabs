// codex
package net.anropayer.verticalslabs;

import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import java.util.Locale;

/** Direction of the open half. NONE must be first for StateDefinition.any(). */
public enum SlabSide implements StringRepresentable {
    NONE(null), NORTH(Direction.NORTH), EAST(Direction.EAST), SOUTH(Direction.SOUTH), WEST(Direction.WEST);

    public static final EnumProperty<SlabSide> PROPERTY = EnumProperty.create("metaomni_vertical", SlabSide.class);
    public final Direction open;

    SlabSide(Direction open) {
        this.open = open;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static SlabSide of(Direction direction) {
        return switch (direction) {
            case NORTH -> NORTH;
            case SOUTH -> SOUTH;
            case EAST -> EAST;
            case WEST -> WEST;
            default -> throw new IllegalArgumentException("Expected horizontal direction: " + direction);
        };
    }

    public static SlabSide placement(Direction face, double x, double z, Direction look) {
        if (face.getAxis().isHorizontal()) return of(face);
        double dx = x - 0.5, dz = z - 0.5;
        Direction solidX = dx < 0 ? Direction.WEST : Direction.EAST;
        Direction solidZ = dz < 0 ? Direction.NORTH : Direction.SOUTH;
        if (Math.abs(dx) > Math.abs(dz)) return of(solidX.getOpposite());
        if (Math.abs(dz) > Math.abs(dx)) return of(solidZ.getOpposite());
        if (dx == 0 || look == solidX || look == solidZ) return of(look.getOpposite());
        return of((solidZ == Direction.NORTH || solidX == Direction.WEST ? solidZ : solidX).getOpposite());
    }

    public boolean accepts(boolean offhand, boolean direct, Direction face, SlabSide incoming) {
        return this != NONE && offhand && (direct ? face == open : incoming.open == open.getOpposite());
    }
}
