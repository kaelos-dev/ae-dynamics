package net.kaelos.aedynamics.client.render;

import appeng.client.render.crafting.AbstractCraftingUnitModelProvider;
import appeng.client.render.crafting.LightBakedModel;
import appeng.client.render.crafting.MonitorBakedModel;
import appeng.client.render.crafting.UnitBakedModel;
import appeng.core.AppEng;
import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.block.crafting.AdvancedCraftingUnitType;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.ChunkRenderTypeSet;
import net.minecraftforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;

public class AdvancedCraftingUnitModelProvider extends AbstractCraftingUnitModelProvider<AdvancedCraftingUnitType> {
    private static final List<Material> MATERIALS = new ArrayList<>();
    private static final ChunkRenderTypeSet CUTOUT = ChunkRenderTypeSet.of(RenderType.cutout());

    protected static final Material RING_CORNER = texture("ring_corner");
    protected static final Material RING_SIDE_HOR = texture("ring_side_hor");
    protected static final Material RING_SIDE_VER = texture("ring_side_ver");
    protected static final Material UNIT_BASE = texture("unit_base");
    protected static final Material LIGHT_BASE = texture("light_base");
    protected static final Material MONITOR_BASE = ae2Texture("monitor_base");
    protected static final Material MONITOR_LIGHT_DARK = ae2Texture("monitor_light_dark");
    protected static final Material MONITOR_LIGHT_MEDIUM = ae2Texture("monitor_light_medium");
    protected static final Material MONITOR_LIGHT_BRIGHT = ae2Texture("monitor_light_bright");

    private static final Map<AdvancedCraftingUnitType, Material> LIGHT_MATERIALS = new EnumMap<>(AdvancedCraftingUnitType.class);

    public AdvancedCraftingUnitModelProvider(AdvancedCraftingUnitType type) {
        super(type);
    }

    @Override
    public List<Material> getMaterials() {
        return Collections.unmodifiableList(MATERIALS);
    }

    public TextureAtlasSprite getLightMaterial(Function<Material, TextureAtlasSprite> textureGetter) {
        Material material = LIGHT_MATERIALS.get(this.type);
        if (material == null) {
            throw new IllegalArgumentException("Crafting unit type " + this.type + " does not use a light texture.");
        }
        return textureGetter.apply(material);
    }

    @Override
    public BakedModel getBakedModel(Function<Material, TextureAtlasSprite> spriteGetter) {
        TextureAtlasSprite ringCorner = spriteGetter.apply(RING_CORNER);
        TextureAtlasSprite ringSideHor = spriteGetter.apply(RING_SIDE_HOR);
        TextureAtlasSprite ringSideVer = spriteGetter.apply(RING_SIDE_VER);

        return switch (this.type) {
            case UNIT -> new UnitBakedModel(ringCorner, ringSideHor, ringSideVer, spriteGetter.apply(UNIT_BASE)) {
                @Override
                public @NotNull ChunkRenderTypeSet getRenderTypes(@NotNull BlockState state, @NotNull RandomSource rand, @NotNull ModelData data) {
                    return CUTOUT;
                }
            };

            case MONITOR -> new MonitorBakedModel(
                    ringCorner, ringSideHor, ringSideVer,
                    spriteGetter.apply(UNIT_BASE),
                    spriteGetter.apply(MONITOR_BASE),
                    spriteGetter.apply(MONITOR_LIGHT_DARK),
                    spriteGetter.apply(MONITOR_LIGHT_MEDIUM),
                    spriteGetter.apply(MONITOR_LIGHT_BRIGHT)
            ) {
                @Override
                public @NotNull ChunkRenderTypeSet getRenderTypes(@NotNull BlockState state, @NotNull RandomSource rand, @NotNull ModelData data) {
                    return CUTOUT;
                }
            };

            default -> new LightBakedModel(ringCorner, ringSideHor, ringSideVer, spriteGetter.apply(LIGHT_BASE), this.getLightMaterial(spriteGetter)) {
                @Override
                public @NotNull ChunkRenderTypeSet getRenderTypes(@NotNull BlockState state, @NotNull RandomSource rand, @NotNull ModelData data) {
                    return CUTOUT;
                }
            };
        };
    }

    @SuppressWarnings("deprecation")
    private static Material texture(String name) {
        Material material = new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.fromNamespaceAndPath(AED.MOD_ID, "block/crafting/" + name));
        MATERIALS.add(material);
        return material;
    }

    @SuppressWarnings("deprecation")
    private static Material ae2Texture(String name) {
        Material material = new Material(TextureAtlas.LOCATION_BLOCKS, AppEng.makeId("block/crafting/" + name));
        MATERIALS.add(material);
        return material;
    }

    static {
        for (var type : AdvancedCraftingUnitType.values()) {
            if (type != AdvancedCraftingUnitType.UNIT && type != AdvancedCraftingUnitType.MONITOR) {
                LIGHT_MATERIALS.put(type, texture(type.getId() + "_light"));
            }
        }
    }
}
