package com.example.earthcore;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

public class CoreRefineryBlockEntity extends BlockEntity implements UpgradeableMachine, MenuProvider {
    public static final int ENERGY_CAPACITY = 32000;     // FE
    public static final int TANK_CAPACITY = 8000;        // mB por tanque
    public static final int OUTPUT_SLOTS = 4;
    private static final int ENERGY_RECEIVE = 2000;      // FE/tick máximo de entrada

    public static final int DATA_COUNT = 8;
    public static final int STATUS_NO_RECIPE = 0;
    public static final int STATUS_WORKING = 1;
    public static final int STATUS_NO_ENERGY = 2;
    public static final int STATUS_NO_WATER = 3;
    public static final int STATUS_NO_ALLOY = 4;
    public static final int STATUS_OUTPUT_FULL = 5;
    public static final int STATUS_NO_INGREDIENT = 6;

    private final ItemStackHandler input = new ItemStackHandler(1) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return isRecipeIngredient(stack); }
    };

    private final ItemStackHandler output = new ItemStackHandler(OUTPUT_SLOTS) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };

    // Os dois tanques só enchem por fora; ninguém drena os ingredientes.
    private final FluidTank alloyTank = new FluidTank(TANK_CAPACITY,
            fluid -> fluid.getFluid().isSame(ModFluids.IRON_NICKEL_ALLOY.get())) {
        @Override protected void onContentsChanged() { setChanged(); }
    };

    private final FluidTank waterTank = new FluidTank(TANK_CAPACITY, fluid -> fluid.is(Fluids.WATER)) {
        @Override protected void onContentsChanged() { setChanged(); }
    };

    // Visão para tubos: tanque 0 = liga, 1 = água. Só aceita encher.
    private final IFluidHandler fluidHandler = new IFluidHandler() {
        @Override public int getTanks() { return 2; }
        @Override public FluidStack getFluidInTank(int tank) { return tankAt(tank).getFluid(); }
        @Override public int getTankCapacity(int tank) { return TANK_CAPACITY; }
        @Override public boolean isFluidValid(int tank, FluidStack stack) { return tankAt(tank).isFluidValid(stack); }
        @Override public int fill(FluidStack resource, FluidAction action) {
            if (alloyTank.isFluidValid(resource)) return alloyTank.fill(resource, action);
            if (waterTank.isFluidValid(resource)) return waterTank.fill(resource, action);
            return 0;
        }
        @Override public FluidStack drain(FluidStack resource, FluidAction action) { return FluidStack.EMPTY; }
        @Override public FluidStack drain(int maxDrain, FluidAction action) { return FluidStack.EMPTY; }
    };

    private class MachineEnergy extends EnergyStorage {
        MachineEnergy(int capacity, int maxReceive) { super(capacity, maxReceive, 0); }
        void consume(int amount) { energy = Math.max(0, energy - amount); }
        @Override public int receiveEnergy(int toReceive, boolean simulate) {
            int received = super.receiveEnergy(toReceive, simulate);
            if (received > 0 && !simulate) setChanged();
            return received;
        }
    }

    private final MachineEnergy energy = new MachineEnergy(ENERGY_CAPACITY, ENERGY_RECEIVE);

    // Visão para funis: slot 0 = ingrediente (só insere), 1-4 = resultado (só extrai).
    private final IItemHandler automation = new IItemHandler() {
        @Override public int getSlots() { return 1 + OUTPUT_SLOTS; }
        @Override public ItemStack getStackInSlot(int slot) {
            return slot == 0 ? input.getStackInSlot(0) : output.getStackInSlot(slot - 1);
        }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot == 0 ? input.insertItem(0, stack, simulate) : stack;
        }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == 0 ? ItemStack.EMPTY : output.extractItem(slot - 1, amount, simulate);
        }
        @Override public int getSlotLimit(int slot) {
            return slot == 0 ? input.getSlotLimit(0) : output.getSlotLimit(slot - 1);
        }
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && input.isItemValid(0, stack);
        }
    };

    private final Upgrades upgrades = new Upgrades(this::setChanged);

    private CoreRefineryRecipe.Mode mode = CoreRefineryRecipe.Mode.IRON_NICKEL;
    private int progress;
    private int status = STATUS_NO_INGREDIENT;
    private ResourceLocation currentRecipe;
    private int currentTicks;
    private int currentEnergy;

    private final ContainerData dataAccess = new ContainerData() {
        @Override public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> currentTicks;
                case 2 -> energy.getEnergyStored();
                case 3 -> alloyTank.getFluidAmount();
                case 4 -> waterTank.getFluidAmount();
                case 5 -> mode.ordinal();
                case 6 -> status;
                case 7 -> currentEnergy;
                default -> 0;
            };
        }
        @Override public void set(int index, int value) { }
        @Override public int getCount() { return DATA_COUNT; }
    };

    public CoreRefineryBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CORE_REFINERY.get(), pos, state);
    }

    // ---- acesso ----
    public IItemHandler getAutomationHandler() { return automation; }
    public IEnergyStorage getEnergy() { return energy; }
    public IFluidHandler getFluidHandler() { return fluidHandler; }
    public ItemStackHandler getInput() { return input; }
    public ItemStackHandler getOutput() { return output; }
    public ContainerData getDataAccess() { return dataAccess; }
    public CoreRefineryRecipe.Mode getMode() { return mode; }

    @Override
    public Upgrades getUpgrades() { return upgrades; }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.earthcore.core_refinery");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new CoreRefineryMenu(id, inventory, this);
    }

    private FluidTank tankAt(int tank) {
        return tank == 0 ? alloyTank : waterTank;
    }

    // Botão da interface: alterna FERRO + NÍQUEL <-> NIFE. Nada é consumido antes do fim, então nada se perde.
    public void toggleMode() {
        mode = mode.next();
        progress = 0;
        currentRecipe = null;
        setChanged();
    }

    // ---- receitas ----
    private boolean isRecipeIngredient(ItemStack stack) {
        if (level == null) {
            return true;
        }
        for (RecipeHolder<CoreRefineryRecipe> holder : level.getRecipeManager().getAllRecipesFor(ModRecipes.CORE_REFINERY_TYPE.get())) {
            if (holder.value().ingredient().test(stack)) {
                return true;
            }
        }
        return false;
    }

    private Optional<RecipeHolder<CoreRefineryRecipe>> findRecipe(Level level) {
        SingleRecipeInput recipeInput = new SingleRecipeInput(input.getStackInSlot(0));
        for (RecipeHolder<CoreRefineryRecipe> holder : level.getRecipeManager().getAllRecipesFor(ModRecipes.CORE_REFINERY_TYPE.get())) {
            if (holder.value().mode() == mode && holder.value().matches(recipeInput, level)) {
                return Optional.of(holder);
            }
        }
        return Optional.empty();
    }

    // Simula a saída completa (com o item extra possível do Upgrade de Produção) numa cópia do inventário.
    private boolean hasSpaceFor(CoreRefineryRecipe recipe) {
        ItemStackHandler copy = new ItemStackHandler(OUTPUT_SLOTS);
        for (int i = 0; i < OUTPUT_SLOTS; i++) {
            copy.setStackInSlot(i, output.getStackInSlot(i).copy());
        }
        int extra = upgrades.production() > 0 ? 1 : 0;
        for (ItemStack result : recipe.results()) {
            ItemStack rest = result.copyWithCount(result.getCount() + extra);
            for (int i = 0; i < OUTPUT_SLOTS && !rest.isEmpty(); i++) {
                rest = copy.insertItem(i, rest, false);
            }
            if (!rest.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CoreRefineryBlockEntity be) {
        if (level.isClientSide) {
            return;
        }
        Optional<RecipeHolder<CoreRefineryRecipe>> found = be.findRecipe(level);
        if (found.isEmpty()) {
            // Pausa: o progresso fica guardado e continua se a mesma receita voltar a ser válida.
            be.status = be.input.getStackInSlot(0).isEmpty() ? STATUS_NO_INGREDIENT : STATUS_NO_RECIPE;
            return;
        }
        RecipeHolder<CoreRefineryRecipe> holder = found.get();
        CoreRefineryRecipe recipe = holder.value();
        if (!holder.id().equals(be.currentRecipe)) {
            be.currentRecipe = holder.id();
            be.progress = 0;
        }
        be.currentTicks = be.upgrades.scaleTicks(recipe.time());
        be.currentEnergy = recipe.energyPerTick() * (1 + be.upgrades.speed());

        // Confere tudo antes de avançar; se faltar algo, pausa sem perder o progresso.
        if (be.alloyTank.getFluidAmount() < recipe.alloy()) {
            be.status = STATUS_NO_ALLOY;
            return;
        }
        if (be.waterTank.getFluidAmount() < recipe.water()) {
            be.status = STATUS_NO_WATER;
            return;
        }
        if (!be.hasSpaceFor(recipe)) {
            be.status = STATUS_OUTPUT_FULL;
            return;
        }
        if (be.energy.getEnergyStored() < be.currentEnergy) {
            be.status = STATUS_NO_ENERGY;
            return;
        }
        be.status = STATUS_WORKING;
        be.energy.consume(be.currentEnergy);
        be.progress++;
        be.setChanged();
        if (be.progress < be.currentTicks) {
            return;
        }
        be.progress = 0;
        be.craft(level, recipe);
    }

    private void craft(Level level, CoreRefineryRecipe recipe) {
        alloyTank.drain(recipe.alloy(), IFluidHandler.FluidAction.EXECUTE);
        waterTank.drain(recipe.water(), IFluidHandler.FluidAction.EXECUTE);
        input.extractItem(0, recipe.ingredientCount(), false);
        // Cada saída rola seu próprio bônus de produção (modo FERRO + NÍQUEL tem duas).
        for (ItemStack result : recipe.results()) {
            ItemStack stack = result.copy();
            if (upgrades.rollExtra(level.random)) {
                stack.grow(1);
            }
            for (int i = 0; i < OUTPUT_SLOTS && !stack.isEmpty(); i++) {
                stack = output.insertItem(i, stack, false);
            }
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY() + 1, worldPosition.getZ(), stack);
            }
        }
        setChanged();
    }

    public void dropContents(Level level, BlockPos pos) {
        List<ItemStack> drops = new ArrayList<>();
        drops.add(input.getStackInSlot(0));
        for (int i = 0; i < OUTPUT_SLOTS; i++) {
            drops.add(output.getStackInSlot(i));
        }
        for (ItemStack stack : drops) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
        }
        upgrades.drop(level, pos);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Input", input.serializeNBT(registries));
        tag.put("Output", output.serializeNBT(registries));
        tag.put("Alloy", alloyTank.writeToNBT(registries, new CompoundTag()));
        tag.put("Water", waterTank.writeToNBT(registries, new CompoundTag()));
        tag.put("Energy", energy.serializeNBT(registries));
        tag.putInt("Progress", progress);
        tag.putString("Mode", mode.getSerializedName());
        if (currentRecipe != null) {
            tag.putString("Recipe", currentRecipe.toString());
        }
        upgrades.save(tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        input.deserializeNBT(registries, tag.getCompound("Input"));
        output.deserializeNBT(registries, tag.getCompound("Output"));
        alloyTank.readFromNBT(registries, tag.getCompound("Alloy"));
        waterTank.readFromNBT(registries, tag.getCompound("Water"));
        if (tag.contains("Energy")) {
            energy.deserializeNBT(registries, tag.get("Energy"));
        }
        progress = tag.getInt("Progress");
        mode = CoreRefineryRecipe.Mode.byName(tag.getString("Mode"));
        currentRecipe = tag.contains("Recipe") ? ResourceLocation.tryParse(tag.getString("Recipe")) : null;
        upgrades.load(tag, registries);
    }
}
