/*
 * This file is part of Industrial Foregoing.
 *
 * Copyright 2021, Buuz135
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of
 * this software and associated documentation files (the "Software"), to deal in the
 * Software without restriction, including without limitation the rights to use, copy,
 * modify, merge, publish, distribute, sublicense, and/or sell copies of the Software,
 * and to permit persons to whom the Software is furnished to do so, subject to the
 * following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies
 * or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED,
 * INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR
 * PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE
 * FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE,
 * ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package com.buuz135.industrial.item;

import com.buuz135.industrial.api.straw.StrawHandler;
import com.buuz135.industrial.utils.IndustrialTags;
import com.buuz135.industrial.utils.StrawUtils;
import com.hrznstudio.titanium.recipe.generator.TitaniumShapedRecipeBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.EmptyFluidHandler;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

;

public class ItemStraw extends IFCustomItem {

    public ItemStraw(CreativeModeTab group) {
        super("straw", group, new Properties().stacksTo(1));
    }

    @Override
    @Nonnull
    public ItemStack finishUsingItem(@Nonnull ItemStack heldStack, Level world, @Nonnull LivingEntity entity) {
        if (!world.isClientSide && entity instanceof Player player) {
            BlockHitResult blockRayTraceResult = getPlayerPOVHitResult(world, player, ClipContext.Fluid.SOURCE_ONLY);
            if (blockRayTraceResult.getType() == HitResult.Type.BLOCK) {
                BlockPos pos = blockRayTraceResult.getBlockPos();
                BlockState state = world.getBlockState(pos);
                FluidState fluidState = world.getFluidState(pos);
                if (fluidState.isSource() && state.getBlock() instanceof BucketPickup bucket) {
                    StrawUtils.getStrawHandler(fluidState.getType()).ifPresent(straw -> {
                        ItemStack stack = bucket.pickupBlock(world, pos, state);
                        stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).ifPresent(iFluidHandlerItem -> {
                            if (!iFluidHandlerItem.getFluidInTank(0).isEmpty()) {
                                straw.onDrink(world, pos, player, iFluidHandlerItem);
                            }
                        });

                    });
                    return heldStack;
                }

                BlockEntity tile = world.getBlockEntity(pos);
                if (tile != null) {
                    IFluidHandler handler = tile.getCapability(ForgeCapabilities.FLUID_HANDLER).orElse(EmptyFluidHandler.INSTANCE);
                    FluidStack stack = handler.getFluidInTank(0);

                    if (!stack.isEmpty()) {
                        StrawUtils.getStrawHandler(stack.getFluid()).ifPresent(straw -> {
                            if (stack.getAmount() >= straw.getMinAmount()) {
                                handler.drain(straw.onDrink(world, pos, player, handler), IFluidHandler.FluidAction.EXECUTE);
                            }
                        });
                    }
                }
            }
        }
        return heldStack;
    }

    @Override
    @Nonnull
    public InteractionResultHolder<ItemStack> use(@Nonnull Level worldIn, @Nonnull Player playerIn, @Nonnull InteractionHand handIn) {
        BlockHitResult blockRayTraceResult = getPlayerPOVHitResult(worldIn, playerIn, ClipContext.Fluid.SOURCE_ONLY);
        if (blockRayTraceResult.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = blockRayTraceResult.getBlockPos();
            FluidState fluid = worldIn.getFluidState(pos);
            if (!fluid.isEmpty() && StrawUtils.getStrawHandler(fluid.getType()).isPresent()) {
                playerIn.startUsingItem(handIn);
                return InteractionResultHolder.success(playerIn.getItemInHand(handIn));
            }

            BlockEntity tile = worldIn.getBlockEntity(pos);
            if (tile != null) {
                IFluidHandler handler = tile.getCapability(ForgeCapabilities.FLUID_HANDLER).orElse(EmptyFluidHandler.INSTANCE);
                FluidStack stack = handler.getFluidInTank(0);

                if (!stack.isEmpty()) {
                    Optional<StrawHandler> straw = StrawUtils.getStrawHandler(stack.getFluid());
                    if (straw.isPresent() && stack.getAmount() >= straw.get().getMinAmount()) {
                        playerIn.startUsingItem(handIn);
                        return InteractionResultHolder.success(playerIn.getItemInHand(handIn));
                    }
                }
            }
        }

        return super.use(worldIn, playerIn, handIn);
    }

    @Override
    public int getUseDuration(ItemStack p_77626_1_) {
        return 1;
    }

    @Override
    public boolean hasTooltipDetails(@Nullable Key key) {
        return key == null;
    }

    @Override
    public void addTooltipDetails(@Nullable Key key, ItemStack stack, List<Component> tooltip, boolean advanced) {
        super.addTooltipDetails(key, stack, tooltip, advanced);
        tooltip.add(Component.literal(ChatFormatting.GRAY + "\"The One Who Codes\""));
    }

    @Override
    public void registerRecipe(Consumer<FinishedRecipe> consumer) {
        TitaniumShapedRecipeBuilder.shapedRecipe(this)
                .pattern("PP ").pattern(" P ").pattern(" P ")
                .define('P', IndustrialTags.Items.PLASTIC)
                .save(consumer);
    }
}
