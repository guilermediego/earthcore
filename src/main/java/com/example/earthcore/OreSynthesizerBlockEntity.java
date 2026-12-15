package com.example.earthcore;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

public class OreSynthesizerBlockEntity extends BlockEntity implements UpgradeableMachine {
    private static final int PROCESS_TIME = 100; // ticks (5s) por fragmento
    private static final int ROLL_ATTEMPTS = 8;
    private static final ResourceKey<LootTable> ORE_TABLE = ResourceKey.create(
            Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(EarthCore.MODID, "machines/ore_synth"));

    private final ItemStackHandler input = new ItemStackHandler(1) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return stack.is(ModItems.CORE_SHARD.get()); }
    };

    private final ItemStackHandler output = new ItemStackHandler(9) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };

    // Visão para funis/tubos: slot 0 = entrada (só insere), slots 1-9 = saída (só extrai).
    private final IItemHandler automation = new IItemHandler() {
        @Override public int getSlots() { return 10; }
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

    private int progress;
    private final Upgrades upgrades = new Upgrades();
    private ItemStack pending = ItemStack.EMPTY; // minério já sorteado esperando espaço na saída

    public OreSynthesizerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ORE_SYNTHESIZER.get(), pos, state);
    }

    @Override
    public Upgrades getUpgrades() {
        return upgrades;
    }

    public IItemHandler getAutomationHandler() { return automation; }
    public ItemStackHandler getInput() { return input; }

    public boolean giveOutputTo(Player player) {
        boolean any = false;
        for (int i = 0; i < output.getSlots(); i++) {
            ItemStack stack = output.extractItem(i, output.getSlotLimit(i), false);
            if (!stack.isEmpty()) {
                player.getInventory().placeItemBackInInventory(stack);
                any = true;
            }
        }
        return any;
    }

    public void dropContents(Level level, BlockPos pos) {
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), input.getStackInSlot(0));
        for (int i = 0; i < output.getSlots(); i++) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), output.getStackInSlot(i));
        }
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), pending);
        upgrades.drop(level, pos);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, OreSynthesizerBlockEntity be) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        if (be.pending.isEmpty()) {
            if (be.input.getStackInSlot(0).isEmpty()) {
                be.progress = 0;
                return;
            }
            be.progress++;
            if (be.progress < be.upgrades.scaleTicks(PROCESS_TIME)) {
                return;
            }
            be.progress = 0;
            ItemStack rolled = be.rollOre(server);
            if (rolled.isEmpty()) {
                return; // nada disponível na tabela: não gasta o fragmento
            }
            be.input.extractItem(0, 1, false);
            if (be.upgrades.rollExtra(level.random) && rolled.getCount() < rolled.getMaxStackSize()) {
                rolled.grow(1);
            }
            be.pending = rolled;
        }
        be.pending = ItemHandlerHelper.insertItemStacked(be.output, be.pending, false);
        be.setChanged();
    }

    // Sorteia na tabela data/earthcore/loot_table/machines/ore_synth.json
    private ItemStack rollOre(ServerLevel level) {
        LootTable table = level.getServer().reloadableRegistries().getLootTable(ORE_TABLE);
        LootParams params = new LootParams.Builder(level).create(LootContextParamSets.EMPTY);
        for (int i = 0; i < ROLL_ATTEMPTS; i++) {
            for (ItemStack stack : table.getRandomItems(params)) {
                if (!stack.isEmpty()) {
                    return stack;
                }
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Input", input.serializeNBT(registries));
        tag.put("Output", output.serializeNBT(registries));
        tag.put("Pending", pending.saveOptional(registries));
        tag.putInt("Progress", progress);
        upgrades.save(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        input.deserializeNBT(registries, tag.getCompound("Input"));
        output.deserializeNBT(registries, tag.getCompound("Output"));
        pending = ItemStack.parseOptional(registries, tag.getCompound("Pending"));
        progress = tag.getInt("Progress");
        upgrades.load(tag);
    }
}
