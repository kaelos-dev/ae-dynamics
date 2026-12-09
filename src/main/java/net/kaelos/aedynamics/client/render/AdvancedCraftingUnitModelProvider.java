package net.kaelos.aedynamics.client.render;

import appeng.client.render.crafting.AbstractCraftingUnitModelProvider;
import appeng.client.render.crafting.LightBakedModel;
import appeng.client.render.crafting.MonitorBakedModel;
import appeng.client.render.crafting.UnitBakedModel;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.block.unit.AdvancedCraftingUnitType;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.sprite.MaterialBaker;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;

import java.util.EnumMap;
import java.util.Map;

public class AdvancedCraftingUnitModelProvider
        extends AbstractCraftingUnitModelProvider<AdvancedCraftingUnitType>
        implements ModelDebugName {

    protected static final Material RING_CORNER = texture("ring_corner");
    protected static final Material RING_SIDE_HOR = texture("ring_side_hor");
    protected static final Material RING_SIDE_VER = texture("ring_side_ver");
    protected static final Material UNIT_BASE = texture("unit_base");
    protected static final Material LIGHT_BASE = texture("light_base");
    protected static final Material MONITOR_BASE = texture("monitor_base");
    protected static final Material MONITOR_LIGHT_DARK = texture("monitor_light_dark");
    protected static final Material MONITOR_LIGHT_MEDIUM = texture("monitor_light_medium");
    protected static final Material MONITOR_LIGHT_BRIGHT = texture("monitor_light_bright");

    private static final Map<AdvancedCraftingUnitType, Material> LIGHT_MATERIALS = new EnumMap<>(AdvancedCraftingUnitType.class);

    public AdvancedCraftingUnitModelProvider(AdvancedCraftingUnitType type) {
        super(type);
    }

    public Material.Baked getLightMaterial(MaterialBaker baker) {
        Material material = LIGHT_MATERIALS.get(this.type);
        if (material == null) {
            throw new IllegalArgumentException("Crafting unit type " + this.type + " does not use a light texture.");
        }
        return baker.get(material, this);
    }

    @Override
    public BlockStateModel bake(MaterialBaker baker) {
        Material.Baked ringCorner = baker.get(RING_CORNER, this);
        Material.Baked ringSideHor = baker.get(RING_SIDE_HOR, this);
        Material.Baked ringSideVer = baker.get(RING_SIDE_VER, this);

        return switch (this.type) {
            case UNIT -> new UnitBakedModel(ringCorner, ringSideHor, ringSideVer, baker.get(UNIT_BASE, this));
            case MONITOR -> new MonitorBakedModel(
                    ringCorner, ringSideHor, ringSideVer,
                    baker.get(UNIT_BASE, this),
                    baker.get(MONITOR_BASE, this),
                    baker.get(MONITOR_LIGHT_DARK, this),
                    baker.get(MONITOR_LIGHT_MEDIUM, this),
                    baker.get(MONITOR_LIGHT_BRIGHT, this)
            );
            default -> new LightBakedModel(
                    ringCorner, ringSideHor, ringSideVer,
                    baker.get(LIGHT_BASE, this),
                    getLightMaterial(baker)
            );
        };
    }

    @Override
    public String debugName() {
        return AED.MOD_ID + ":crafting_cube/" + this.type.getId();
    }

    private static Material texture(String name) {
        return new Material(Identifier.fromNamespaceAndPath(AED.MOD_ID, "block/crafting/" + name));
    }

    static {
        for (var type : AdvancedCraftingUnitType.values()) {
            if (type != AdvancedCraftingUnitType.UNIT && type != AdvancedCraftingUnitType.MONITOR) {
                LIGHT_MATERIALS.put(type, texture(type.getId() + "_light"));
            }
        }
    }

    public record Unbaked(AdvancedCraftingUnitType type) implements CustomUnbakedBlockStateModel {
        public static final Identifier ID = Identifier.fromNamespaceAndPath(AED.MOD_ID, "crafting_cube");

        private static final Codec<AdvancedCraftingUnitType> TYPE_CODEC = Codec.STRING.comapFlatMap(
                id -> {
                    for (var value : AdvancedCraftingUnitType.values()) {
                        if (value.getId().equals(id)) {
                            return DataResult.success(value);
                        }
                    }
                    return DataResult.error(() -> "Unknown crafting unit type: " + id);
                },
                AdvancedCraftingUnitType::getId
        );

        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                TYPE_CODEC.fieldOf("unit_type").forGetter(Unbaked::type)
        ).apply(inst, Unbaked::new));

        @Override
        public BlockStateModel bake(ModelBaker baker) {
            return new AdvancedCraftingUnitModelProvider(this.type).bake(baker.materials());
        }

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
        }

        @Override
        public MapCodec<Unbaked> codec() {
            return MAP_CODEC;
        }
    }
}
