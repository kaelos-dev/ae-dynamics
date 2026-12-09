package net.kaelos.aedynamics.block.molecularassembler;

import appeng.block.AEBaseEntityBlock;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuLocators;
import appeng.util.InteractionUtil;
import net.kaelos.aedynamics.entity.crafting.molecularassembler.ExtremeMolecularAssemblerBlockEntity;
import net.kaelos.aedynamics.menu.molecularassembler.ExtremeMolecularAssemblerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

public class ExtremeMolecularAssemblerBlock extends AEBaseEntityBlock<ExtremeMolecularAssemblerBlockEntity> {
    public ExtremeMolecularAssemblerBlock(BlockBehaviour.Properties props) {
        super(metalProps(props).noOcclusion());
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        var be = this.getBlockEntity(level, pos);
        if (be != null && !InteractionUtil.isInAlternateUseMode(player)) {
            if (!level.isClientSide()) {
                MenuOpener.open(ExtremeMolecularAssemblerMenu.TYPE, player, MenuLocators.forBlockEntity(be));
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }
}
