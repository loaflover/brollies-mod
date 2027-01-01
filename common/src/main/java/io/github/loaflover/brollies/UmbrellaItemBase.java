package io.github.loaflover.brollies;

import com.google.common.collect.MapMaker;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public abstract class UmbrellaItemBase extends Item {
    /** Only closed ones have this written on them, so every umbrella from before version 2 is open. */
    private static final String CLOSED_KEY = "brollies_closed";
    /** While the button is held down the game uses the item again every four ticks. */
    private static final int HELD_DOWN = 6;
    /** When each player last used one. The player on the server and the one on the screen count as two, although the game calls them equal. */
    private static final Map<Player, Integer> LAST_USE = new MapMaker().weakKeys().makeMap();

    public final UmbrellaKind kind;

    protected UmbrellaItemBase(UmbrellaKind kind) {
        //#if old
        super(fireproof(kind, new Item.Properties().durability(kind.durability)));
        //#else
        //$ super(fireproof(kind, kind.repairable(Ids.item(kind.id)).durability(kind.durability)));
        //#endif
        this.kind = kind;
    }

    private static Item.Properties fireproof(UmbrellaKind kind, Item.Properties item) {
        return kind.isNether() ? item.fireResistant() : item;
    }

    @Override
    public void onCraftedBy(ItemStack stack, Level level, Player player) {
        Goals.crafted(player, stack);
    }

    public static boolean isOpen(ItemStack stack) {
        return stack.getItem() instanceof UmbrellaItemBase && !Compat.extra(stack).getBoolean(CLOSED_KEY);
    }

    static void setOpen(ItemStack umbrella, boolean open) {
        if (isOpen(umbrella) == open) return;
        CompoundTag extra = Compat.extra(umbrella).copy();
        if (open) extra.remove(CLOSED_KEY);
        else extra.putBoolean(CLOSED_KEY, true);
        Compat.setExtra(umbrella, extra);
    }

    protected enum Used { NOTHING, AGAIN, DONE }

    /** Waxes or scrapes it, or else opens or closes it. In the off hand that takes sneaking, because there it is used along with whatever the other hand does. */
    protected static Used used(Level level, Player player, InteractionHand hand) {
        Integer last = LAST_USE.put(player, player.tickCount);
        if (Patina.treat(level, player, hand)) return Used.DONE;
        if (hand == InteractionHand.OFF_HAND && !player.isSecondaryUseActive() || meansBlock(level, player)) return Used.NOTHING;
        if (last != null && player.tickCount - last >= 0 && player.tickCount - last <= HELD_DOWN) return Used.AGAIN;
        ItemStack umbrella = player.getItemInHand(hand);
        boolean open = !isOpen(umbrella);
        setOpen(umbrella, open);
        level.playSound(player, player.getX(), player.getY() + 1, player.getZ(), open ? Content.openSound : Content.closeSound, player.getSoundSource(), 1, 0.95F + 0.1F * level.getRandom().nextFloat());
        return Used.DONE;
    }

    /** Whoever clicks a full stand or an empty cauldron, or something above them, wants to do something else with the umbrella. */
    private static boolean meansBlock(Level level, Player player) {
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (hit.getType() != HitResult.Type.BLOCK) return false;
        Block block = level.getBlockState(hit.getBlockPos()).getBlock();
        return hit.getDirection() == Direction.DOWN || block instanceof StandBlockBase || block instanceof AbstractCauldronBlock;
    }

    protected void addTooltip(ItemStack stack, Consumer<Component> lines) {
        Component pattern = UmbrellaPattern.describe(stack);
        if (pattern != null) lines.accept(pattern.copy().withStyle(ChatFormatting.GRAY));
        if (UmbrellaPattern.glows(stack)) lines.accept(Component.translatable("pattern.brollies.glows").withStyle(ChatFormatting.AQUA));
        lines.accept(Component.translatable("tooltip.brollies.shelter").withStyle(ChatFormatting.GRAY));
        lines.accept(Component.translatable(isOpen(stack) ? "tooltip.brollies.close" : "tooltip.brollies.open").withStyle(ChatFormatting.GRAY));
        switch (kind) {
            case WOOL -> lines.accept(Component.translatable("tooltip.brollies.umbrella").withStyle(ChatFormatting.GRAY));
            case PAPER -> lines.accept(Component.translatable("tooltip.brollies.paper_umbrella").withStyle(ChatFormatting.GRAY));
            case PHANTOM -> lines.accept(Component.translatable("tooltip.brollies.phantom_umbrella").withStyle(ChatFormatting.GRAY));
            case COPPER -> lines.accept(Component.translatable("tooltip.brollies.copper_umbrella").withStyle(ChatFormatting.RED));
            case CRIMSON_FUNGUS, WARPED_FUNGUS -> lines.accept(Component.translatable("tooltip.brollies.nether_shroombrella").withStyle(ChatFormatting.GRAY));
            case RED_MUSHROOM, BROWN_MUSHROOM -> { }
        }
    }

    @Override
    public Component getName(ItemStack stack) {
        return Patina.name(stack, super.getName(stack));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return HangingUmbrellaBlock.hang(context);
    }

    //#if old
    @Override
    public boolean isValidRepairItem(ItemStack umbrella, ItemStack material) {
        return kind.repairedBy(material) || super.isValidRepairItem(umbrella, material);
    }
    //#endif

    // The next two are loader hooks (Forge/NeoForge and Fabric). They stop the hand
    // from dipping each time the umbrella loses a point of durability in the rain.
    // There is no @Override because each hook exists on only some of the loaders.

    public boolean shouldCauseReequipAnimation(ItemStack before, ItemStack after, boolean slotChanged) {
        return slotChanged || !before.is(after.getItem());
    }

    public boolean allowNbtUpdateAnimation(Player player, InteractionHand hand, ItemStack before, ItemStack after) {
        return false;
    }
}
