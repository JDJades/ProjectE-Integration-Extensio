package com.wjx.neoforge.projecteintegration_ext.addons.gtceu;

import com.gregtechceu.gtceu.api.recipe.ingredient.FluidIngredient;
import com.gregtechceu.gtceu.api.recipe.ingredient.IntProviderFluidIngredient;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;

import java.lang.reflect.Method;

record GregTechFluidIngredient(int amount, FluidStack[] stacks) {
    private static final Method GET_STACKS = findMethod(FluidIngredient.class, "getStacks");
    private static final boolean USES_FORGE_STACKS = GET_STACKS.getReturnType() == FluidStack[].class;

    static GregTechFluidIngredient from(Object content) {
        if (!(content instanceof FluidIngredient ingredient)
                || (ingredient.getNbt() != null && !ingredient.getNbt().isEmpty())) {
            return null;
        }
        if (USES_FORGE_STACKS) {
            if (ingredient instanceof IntProviderFluidIngredient || ingredient.getAmount() <= 0) {
                return null;
            }
            return new GregTechFluidIngredient(ingredient.getAmount(), ingredient.getStacks());
        }
        // GTCEu 1.4.4 uses LDLib fluid stacks and represents amounts as longs.
        return ingredient.getClass() == FluidIngredient.class ? LegacyFluidStacks.read(ingredient) : null;
    }

    private static Method findMethod(Class<?> owner, String name) {
        try {
            return owner.getMethod(name);
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException("Missing GTCEu fluid API method: " + name, e);
        }
    }

    private static final class LegacyFluidStacks {
        private static final Method GET_AMOUNT = findMethod(FluidIngredient.class, "getAmount");
        private static final Method GET_FLUID = findMethod(GET_STACKS.getReturnType().getComponentType(), "getFluid");

        private static GregTechFluidIngredient read(FluidIngredient ingredient) {
            try {
                long amount = (long) GET_AMOUNT.invoke(ingredient);
                if (amount <= 0 || amount > Integer.MAX_VALUE) {
                    return null;
                }
                Object[] legacyStacks = (Object[]) GET_STACKS.invoke(ingredient);
                FluidStack[] stacks = new FluidStack[legacyStacks.length];
                for (int i = 0; i < stacks.length; i++) {
                    Fluid fluid = (Fluid) GET_FLUID.invoke(legacyStacks[i]);
                    stacks[i] = new FluidStack(fluid, (int) amount);
                }
                return new GregTechFluidIngredient((int) amount, stacks);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Could not read a legacy GTCEu fluid ingredient", e);
            }
        }
    }
}
