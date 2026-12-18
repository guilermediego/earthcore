package com.example.earthcore;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

// Cada máquina tem seu próprio armazenamento: um compartimento por minério, até 512 itens cada.
// A dimensão só decide quais minérios podem sair (OreCatalog); o armazenamento é sempre desta máquina.
public class OreSynthesizerBlockEntity extends BlockEntity implements UpgradeableMachine, MenuProvider {
    public static final int PROCESS_TIME = 100;          // ticks base por fragmento
    public static final int ENERGY_CAPACITY = 32000;     // FE
    public static final int TANK_CAPACITY = 4000;        // mB
    public static final int WATER_PER_OP = 250;          // mB por fragmento processado
    public static final int COMPARTMENT_CAPACITY = 512;  // itens por minério
    public static final int MAX_PARALLEL = 8;            // Upgrades de Processamento Paralelo
    public static final int MAX_COMPARTMENTS = 256;      // limite exibido na interface
    private static final int ENERGY_RECEIVE = 2000;      // FE/tick máximo de entrada
    private static final int BASE_ENERGY_PER_TICK = 40;  // FE/tick por receita (x velocidade)
    private static final int ABRASIVE_USES = 8;          // fragmentos por unidade de abrasivo
    private static final int ROLL_ATTEMPTS = 32;

    public static final int STATUS_IDLE = 0;
    public static final int STATUS_WORKING = 1;
    public static final int STATUS_NO_ENERGY = 2;
    public static final int STATUS_NO_WATER = 3;
    public static final int STATUS_NO_ABRASIVE = 4;
    public static final int STATUS_STORAGE_FULL = 5;
    public static final int STATUS_NO_ORES = 6;

    private final ItemStackHandler input = new ItemStackHandler(1) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return stack.is(ModItems.CORE_SHARD.get()); }
    };

    private final ItemStackHandler abrasive = new ItemStackHandler(1) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return stack.is(ModItems.ABRASIVE.get()); }
    };

    private final ItemStackHandler parallel = new ItemStackHandler(1) {
        @Override protected void onContentsChanged(int slot) { setChanged(); }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return stack.is(ModItems.PARALLEL_UPGRADE.get()); }
        @Override public int getSlotLimit(int slot) { return MAX_PARALLEL; }
    };

    // Tanque só aceita água e só enche por fora (ninguém drena).
    private final FluidTank tank = new FluidTank(TANK_CAPACITY, fluid -> fluid.is(Fluids.WATER)) {
        @Override protected void onContentsChanged() { setChanged(); }
        @Override public FluidStack drain(int maxDrain, IFluidHandler.FluidAction action) { return FluidStack.EMPTY; }
        @Override public FluidStack drain(FluidStack resource, IFluidHandler.FluidAction action) { return FluidStack.EMPTY; }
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

    // Receita em andamento: o resultado é sorteado ao iniciar, e o espaço dele fica reservado no compartimento.
    private static final class Job {
        final ItemStack result;
        int progress;

        Job(ItemStack result, int progress) {
            this.result = result;
            this.progress = progress;
        }
    }

    private final Map<Item, Integer> storage = new LinkedHashMap<>();
    private final List<Job> jobs = new ArrayList<>();
    private final Upgrades upgrades = new Upgrades(this::setChanged);
    private int abrasiveCharges;
    private int status = STATUS_IDLE;

    // Visão para funis: slot 0 = fragmentos (insere), 1 = abrasivo (insere), 2+ = um slot por compartimento (extrai).
    private final IItemHandler automation = new IItemHandler() {
        @Override public int getSlots() { return 2 + storage.size(); }
        @Override public ItemStack getStackInSlot(int slot) {
            if (slot == 0) return input.getStackInSlot(0);
            if (slot == 1) return abrasive.getStackInSlot(0);
            Item item = compartmentAt(slot - 2);
            if (item == null) return ItemStack.EMPTY;
            int count = Math.min(count(item), item.getDefaultMaxStackSize());
            return count <= 0 ? ItemStack.EMPTY : new ItemStack(item, count);
        }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot == 0) return input.insertItem(0, stack, simulate);
            if (slot == 1) return abrasive.insertItem(0, stack, simulate);
            return stack;
        }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot < 2) return ItemStack.EMPTY;
            Item item = compartmentAt(slot - 2);
            if (item == null) return ItemStack.EMPTY;
            int taken = extract(item, Math.min(amount, item.getDefaultMaxStackSize()), simulate);
            return taken <= 0 ? ItemStack.EMPTY : new ItemStack(item, taken);
        }
        @Override public int getSlotLimit(int slot) {
            if (slot == 0) return input.getSlotLimit(0);
            if (slot == 1) return abrasive.getSlotLimit(0);
            return COMPARTMENT_CAPACITY;
        }
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            if (slot == 0) return input.isItemValid(0, stack);
            if (slot == 1) return abrasive.isItemValid(0, stack);
            return false;
        }
    };

    public OreSynthesizerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ORE_SYNTHESIZER.get(), pos, state);
    }

    // ---- acesso ----
    public IItemHandler getAutomationHandler() { return automation; }
    public IEnergyStorage getEnergy() { return energy; }
    public IFluidHandler getTank() { return tank; }
    public ItemStackHandler getInput() { return input; }
    public ItemStackHandler getAbrasive() { return abrasive; }
    public ItemStackHandler getParallel() { return parallel; }

    @Override
    public Upgrades getUpgrades() { return upgrades; }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.earthcore.ore_synthesizer");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new OreSynthesizerMenu(id, inventory, this, compartments());
    }

    // ---- compartimentos ----
    public int count(Item item) {
        return storage.getOrDefault(item, 0);
    }

    private Item compartmentAt(int index) {
        int i = 0;
        for (Item item : storage.keySet()) {
            if (i++ == index) return item;
        }
        return null;
    }

    public int extract(Item item, int amount, boolean simulate) {
        int taken = Math.min(count(item), Math.max(0, amount));
        if (!simulate && taken > 0) {
            storage.put(item, count(item) - taken);
            setChanged();
        }
        return taken;
    }

    // Compartimentos mostrados: minérios possíveis nesta dimensão + qualquer minério já guardado.
    public List<Item> compartments() {
        List<Item> list = new ArrayList<>();
        if (level instanceof ServerLevel server) {
            list.addAll(OreCatalog.oresFor(server.getServer(), server.dimension()));
        }
        for (Item item : storage.keySet()) {
            if (!list.contains(item)) list.add(item);
        }
        return list.size() > MAX_COMPARTMENTS ? new ArrayList<>(list.subList(0, MAX_COMPARTMENTS)) : list;
    }

    // Primeiro compartimento cheio (512/512); enquanto existir um, a máquina inteira fica parada.
    public Item fullCompartment() {
        for (Map.Entry<Item, Integer> entry : storage.entrySet()) {
            if (entry.getValue() >= COMPARTMENT_CAPACITY) return entry.getKey();
        }
        return null;
    }

    private int reserved(Item item) {
        int total = count(item);
        for (Job job : jobs) {
            if (job.result.is(item)) total += job.result.getCount();
        }
        return total;
    }

    // ---- lógica ----
    public int maxJobs() {
        return 1 + parallel.getStackInSlot(0).getCount();
    }

    public int activeJobs() {
        return jobs.size();
    }

    public int status() {
        return status;
    }

    public int progress() {
        int best = 0;
        for (Job job : jobs) best = Math.max(best, job.progress);
        return best;
    }

    public int processTicks() {
        return upgrades.scaleTicks(PROCESS_TIME);
    }

    public int energyStored() {
        return energy.getEnergyStored();
    }

    public int water() {
        return tank.getFluidAmount();
    }

    private int energyPerJob() {
        return BASE_ENERGY_PER_TICK * (1 + upgrades.speed());
    }

    private boolean hasAbrasive() {
        return abrasiveCharges > 0 || !abrasive.getStackInSlot(0).isEmpty();
    }

    private int startBlocker() {
        if (input.getStackInSlot(0).isEmpty()) return STATUS_IDLE;
        if (!hasAbrasive()) return STATUS_NO_ABRASIVE;
        if (tank.getFluidAmount() < WATER_PER_OP) return STATUS_NO_WATER;
        return STATUS_WORKING;
    }

    private void useConsumables() {
        input.extractItem(0, 1, false);
        if (abrasiveCharges <= 0) {
            abrasive.extractItem(0, 1, false);
            abrasiveCharges = ABRASIVE_USES;
        }
        abrasiveCharges--;
        FluidStack fluid = tank.getFluid();
        int left = fluid.getAmount() - WATER_PER_OP;
        tank.setFluid(left > 0 ? fluid.copyWithAmount(left) : FluidStack.EMPTY);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, OreSynthesizerBlockEntity be) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        // Regra de parada total: um compartimento cheio pausa tudo (receitas em andamento guardam o progresso).
        if (be.fullCompartment() != null) {
            be.status = STATUS_STORAGE_FULL;
            return;
        }

        int blocker = STATUS_WORKING;
        while (be.jobs.size() < be.maxJobs()) {
            blocker = be.startBlocker();
            if (blocker != STATUS_WORKING) break;
            if (!be.tryStartJob(server)) {
                blocker = be.jobs.isEmpty() ? STATUS_NO_ORES : STATUS_WORKING;
                break;
            }
        }
        if (be.jobs.isEmpty()) {
            be.status = blocker;
            return;
        }

        int cost = be.energyPerJob();
        int ticks = be.processTicks();
        boolean starved = false;
        for (Job job : be.jobs) {
            if (be.energy.getEnergyStored() < cost) {
                starved = true;
                break;
            }
            be.energy.consume(cost);
            job.progress++;
        }
        be.status = starved ? STATUS_NO_ENERGY : STATUS_WORKING;

        Iterator<Job> it = be.jobs.iterator();
        while (it.hasNext()) {
            Job job = it.next();
            if (job.progress >= ticks) {
                be.storage.merge(job.result.getItem(), job.result.getCount(), Integer::sum);
                it.remove();
            }
        }
        be.setChanged();
    }

    // Sorteia o minério e só inicia se houver espaço reservado para ele (sem passar de 512).
    private boolean tryStartJob(ServerLevel level) {
        ItemStack rolled = rollOre(level);
        if (rolled.isEmpty()) {
            return false;
        }
        Item item = rolled.getItem();
        int space = COMPARTMENT_CAPACITY - reserved(item);
        if (space <= 0) {
            return false;
        }
        int amount = 1;
        if (upgrades.rollExtra(level.random)) {
            amount++;
        }
        useConsumables();
        jobs.add(new Job(new ItemStack(item, Math.min(amount, space)), 0));
        storage.putIfAbsent(item, 0);
        setChanged();
        return true;
    }

    // Sorteia na tabela da dimensão em que a máquina está, aceitando só minérios do catálogo dela.
    private ItemStack rollOre(ServerLevel level) {
        List<Item> allowed = OreCatalog.oresFor(level.getServer(), level.dimension());
        if (allowed.isEmpty()) {
            return ItemStack.EMPTY;
        }
        LootTable table = level.getServer().reloadableRegistries()
                .getLootTable(OreCatalog.tableFor(level.getServer(), level.dimension()));
        LootParams params = new LootParams.Builder(level).create(LootContextParamSets.EMPTY);
        for (int i = 0; i < ROLL_ATTEMPTS; i++) {
            for (ItemStack stack : table.getRandomItems(params)) {
                if (!stack.isEmpty() && allowed.contains(stack.getItem())) {
                    return stack;
                }
            }
        }
        return ItemStack.EMPTY;
    }

    public void dropContents(Level level, BlockPos pos) {
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), input.getStackInSlot(0));
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), abrasive.getStackInSlot(0));
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), parallel.getStackInSlot(0));
        // Fragmentos das receitas em andamento voltam inteiros.
        if (!jobs.isEmpty()) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(),
                    new ItemStack(ModItems.CORE_SHARD.get(), jobs.size()));
        }
        for (Map.Entry<Item, Integer> entry : storage.entrySet()) {
            int left = entry.getValue();
            int max = entry.getKey().getDefaultMaxStackSize();
            while (left > 0) {
                int n = Math.min(left, max);
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), new ItemStack(entry.getKey(), n));
                left -= n;
            }
        }
        upgrades.drop(level, pos);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Input", input.serializeNBT(registries));
        tag.put("Abrasive", abrasive.serializeNBT(registries));
        tag.put("Parallel", parallel.serializeNBT(registries));
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        tag.put("Energy", energy.serializeNBT(registries));
        tag.putInt("AbrasiveCharges", abrasiveCharges);
        // Contagens acima de 99 não cabem no codec de ItemStack: salva id + quantidade.
        ListTag stored = new ListTag();
        for (Map.Entry<Item, Integer> entry : storage.entrySet()) {
            CompoundTag e = new CompoundTag();
            e.putString("id", BuiltInRegistries.ITEM.getKey(entry.getKey()).toString());
            e.putInt("count", entry.getValue());
            stored.add(e);
        }
        tag.put("Storage", stored);
        ListTag running = new ListTag();
        for (Job job : jobs) {
            CompoundTag e = new CompoundTag();
            e.putString("id", BuiltInRegistries.ITEM.getKey(job.result.getItem()).toString());
            e.putInt("count", job.result.getCount());
            e.putInt("progress", job.progress);
            running.add(e);
        }
        tag.put("Jobs", running);
        upgrades.save(tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        input.deserializeNBT(registries, tag.getCompound("Input"));
        abrasive.deserializeNBT(registries, tag.getCompound("Abrasive"));
        if (tag.contains("Parallel")) {
            parallel.deserializeNBT(registries, tag.getCompound("Parallel"));
        }
        tank.readFromNBT(registries, tag.getCompound("Tank"));
        if (tag.contains("Energy")) {
            energy.deserializeNBT(registries, tag.get("Energy"));
        }
        abrasiveCharges = tag.getInt("AbrasiveCharges");
        storage.clear();
        for (Tag t : tag.getList("Storage", Tag.TAG_COMPOUND)) {
            CompoundTag e = (CompoundTag) t;
            Item item = itemById(e.getString("id"));
            if (item != null) storage.merge(item, e.getInt("count"), Integer::sum);
        }
        jobs.clear();
        for (Tag t : tag.getList("Jobs", Tag.TAG_COMPOUND)) {
            CompoundTag e = (CompoundTag) t;
            Item item = itemById(e.getString("id"));
            if (item != null) jobs.add(new Job(new ItemStack(item, Math.max(1, e.getInt("count"))), e.getInt("progress")));
        }
        migrateLegacyOutput(tag, registries);
        upgrades.load(tag, registries);
    }

    // Versão antiga: 9 slots de saída + item pendente. Move tudo para os compartimentos sem perder nada.
    private void migrateLegacyOutput(CompoundTag tag, HolderLookup.Provider registries) {
        if (tag.contains("Output")) {
            ItemStackHandler legacy = new ItemStackHandler(9);
            legacy.deserializeNBT(registries, tag.getCompound("Output"));
            for (int i = 0; i < legacy.getSlots(); i++) {
                ItemStack stack = legacy.getStackInSlot(i);
                if (!stack.isEmpty()) storage.merge(stack.getItem(), stack.getCount(), Integer::sum);
            }
        }
        if (tag.contains("Pending")) {
            ItemStack pending = ItemStack.parseOptional(registries, tag.getCompound("Pending"));
            if (!pending.isEmpty()) storage.merge(pending.getItem(), pending.getCount(), Integer::sum);
        }
    }

    private static Item itemById(String id) {
        ResourceLocation key = ResourceLocation.tryParse(id);
        return key == null ? null : BuiltInRegistries.ITEM.getOptional(key).orElse(null);
    }
}
