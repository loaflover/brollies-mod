package io.github.loaflover.brollies;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class StandBlockBase extends BaseEntityBlock {
    private static final VoxelShape SHAPE = Shapes.join(Block.box(3, 0, 3, 13, 11, 13), Block.box(5, 2, 5, 11, 11, 11), BooleanOp.ONLY_FIRST);

    protected StandBlockBase() {
        this(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_LIGHT_BLUE).strength(1.25F, 4.2F)
                .sound(SoundType.STONE).noOcclusion());
    }

    protected StandBlockBase(Properties properties) {
        super(properties);
    }

    /** What the pick block key gives. */
    protected ItemStack picked(BlockGetter level, BlockPos pos) {
        return new ItemStack(this);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    /** Puts the held umbrella in, or takes one out when holding anything else. */
    protected InteractionResult interact(Level level, BlockPos pos, Player player, InteractionHand hand) {
        if (!(level.getBlockEntity(pos) instanceof StandBlockEntityBase stand)) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);
        boolean puttingIn = held.getItem() instanceof UmbrellaItemBase;
        if (puttingIn ? stand.umbrellas().size() >= StandBlockEntityBase.SIZE : stand.umbrellas().isEmpty()) return InteractionResult.PASS;
        if (!puttingIn) {
            if (!level.isClientSide) {
                ItemStack out = stand.takeLast();
                if (held.isEmpty()) player.setItemInHand(hand, out);
                else if (!player.getInventory().add(out)) player.drop(out, false);
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0F, 0.9F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide) {
            stand.add(player.getAbilities().instabuild ? held.copyWithCount(1) : held.split(1));
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0F, 0.9F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    //#if old
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof StandBlockEntityBase stand) {
            for (ItemStack umbrella : stand.umbrellas()) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, umbrella);
            }
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, newState, moved);
    }
    //#else
    //$ @Override
    //$ protected void affectNeighborsAfterRemoval(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, boolean moved) {
    //$     Containers.updateNeighboursAfterDestroy(state, level, pos);
    //$ }
    //#endif

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return state.is(Content.stand) && level instanceof ServerLevel ? (l, p, s, entity) -> ((StandBlockEntityBase) entity).tick((ServerLevel) l) : null;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        BlockEntity entity = level.getBlockEntity(pos);
        // 0, 4, 8, 12 and 15.
        return entity instanceof StandBlockEntityBase stand ? Math.min(15, 4 * stand.umbrellas().size()) : 0;
    }
}
