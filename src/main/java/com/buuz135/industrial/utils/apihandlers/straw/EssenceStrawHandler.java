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

package com.buuz135.industrial.utils.apihandlers.straw;

import com.buuz135.industrial.module.ModuleCore;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class EssenceStrawHandler extends StrawHandlerBase {
    private static final int EXP_TO_FLUID = 20;
    private static final Component TOO_MANY_LEVELS = Component.literal("You have more than 21862 levels, that's too much XP.");

    public EssenceStrawHandler() {
        super(ModuleCore.ESSENCE.getSourceFluid());
    }

    @Override
    public int onDrink(Level level, BlockPos pos, Player player, IFluidHandler handler) {
        try {
            int requiredXp = player.getXpNeededForNextLevel();
            int fluidVolume = requiredXp * EXP_TO_FLUID;

            if (handler instanceof IFluidHandlerItem) {
                fluidVolume = 1000;
            }

            FluidStack drained = handler.drain(fluidVolume, IFluidHandler.FluidAction.SIMULATE);

            if (!drained.isEmpty()) {
                player.giveExperiencePoints(drained.getAmount() / EXP_TO_FLUID);
                level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.1f,
                        0.5F * ((level.random.nextFloat() - level.random.nextFloat()) * 0.7F + 1.8F));

                return drained.getAmount();
            }
        } catch (ArithmeticException ex) {
            player.displayClientMessage(TOO_MANY_LEVELS, true);
        }

        return 0;
    }

    @Override
    public int getMinAmount() {
        return EXP_TO_FLUID;
    }

}