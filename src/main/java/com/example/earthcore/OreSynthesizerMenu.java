package com.example.earthcore;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;

public class OreSynthesizerMenu extends AbstractContainerMenu {
    public static final int DATA_FIXED = 8;
    private static final int SLOT_INPUT = 0;
    private static final int SLOT_ABRASIVE = 1;
    private static final int SLOT_SPEED = 2;
    private static final int SLOT_PRODUCTION = 3;
    private static final int SLOT_PARALLEL = 4;
    private static final int PLAYER_START = 5;
    private static final int HOTBAR_START = PLAYER_START + 27;
    private static final int HOTBAR_END = HOTBAR_START + 9;

    // Compartimento mostrado na interface: minério, mod de origem e dimensões onde pode ser produzido.
    public record Compartment(Item item, List<ResourceLocation> dimensions) {}

    private final ContainerLevelAccess access;
    private final ContainerData data;
    private final OreSynthesizerBlockEntity be;
    private final List<Compartment> compartments;

    // Cliente
    public OreSynthesizerMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, (OreSynthesizerBlockEntity) inventory.player.level().getBlockEntity(buf.readBlockPos()),
                readCompartments(buf), null);
    }

    // Servidor
    public OreSynthesizerMenu(int id, Inventory inventory, OreSynthesizerBlockEntity be, List<Item> items) {
        this(id, inventory, be, withDimensions(be, items), be);
    }

    private OreSynthesizerMenu(int id, Inventory inventory, OreSynthesizerBlockEntity be,
                               List<Compartment> compartments, OreSynthesizerBlockEntity server) {
        super(ModMenus.ORE_SYNTHESIZER.get(), id);
        this.be = be;
        this.compartments = compartments;
        this.data = server != null ? serverData(server, compartments) : new SimpleContainerData(DATA_FIXED + compartments.size());
        this.access = ContainerLevelAccess.create(be.getLevel(), be.getBlockPos());

        addSlot(new SlotItemHandler(be.getInput(), 0, 40, 18));
        addSlot(new SlotItemHandler(be.getAbrasive(), 0, 40, 40));
        addSlot(new UpgradeSlot(be.getUpgrades().getSlots(), 0, 62, 18, 0));
        addSlot(new UpgradeSlot(be.getUpgrades().getSlots(), 1, 62, 40, 1));
        addSlot(new UpgradeSlot(be.getParallel(), 0, 84, 18, 2));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 140 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 198));
        }
        addDataSlots(data);
    }

    private static List<Compartment> withDimensions(OreSynthesizerBlockEntity be, List<Item> items) {
        MinecraftServer server = be.getLevel() == null ? null : be.getLevel().getServer();
        List<Compartment> list = new ArrayList<>();
        for (Item item : items) {
            list.add(new Compartment(item, server == null ? List.of() : OreCatalog.dimensionsOf(server, item)));
        }
        return list;
    }

    public static void writeExtra(RegistryFriendlyByteBuf buf, BlockPos pos, OreSynthesizerBlockEntity be, List<Item> items) {
        buf.writeBlockPos(pos);
        List<Compartment> list = withDimensions(be, items);
        buf.writeVarInt(list.size());
        for (Compartment c : list) {
            buf.writeResourceLocation(BuiltInRegistries.ITEM.getKey(c.item()));
            buf.writeVarInt(c.dimensions().size());
            c.dimensions().forEach(buf::writeResourceLocation);
        }
    }

    private static List<Compartment> readCompartments(RegistryFriendlyByteBuf buf) {
        int size = buf.readVarInt();
        List<Compartment> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            Item item = BuiltInRegistries.ITEM.get(buf.readResourceLocation());
            int dims = buf.readVarInt();
            List<ResourceLocation> dimensions = new ArrayList<>(dims);
            for (int d = 0; d < dims; d++) {
                dimensions.add(buf.readResourceLocation());
            }
            list.add(new Compartment(item, dimensions));
        }
        return list;
    }

    // 0 progresso, 1 tempo, 2 energia, 3 água, 4 status, 5 receitas ativas, 6 máximo paralelo,
    // 7 compartimento cheio (+1), 8+ quantidade em cada compartimento.
    private static ContainerData serverData(OreSynthesizerBlockEntity be, List<Compartment> compartments) {
        return new ContainerData() {
            @Override public int get(int index) {
                return switch (index) {
                    case 0 -> be.progress();
                    case 1 -> be.processTicks();
                    case 2 -> be.energyStored();
                    case 3 -> be.water();
                    case 4 -> be.status();
                    case 5 -> be.activeJobs();
                    case 6 -> be.maxJobs();
                    case 7 -> {
                        Item full = be.fullCompartment();
                        int found = 0;
                        for (int i = 0; full != null && i < compartments.size(); i++) {
                            if (compartments.get(i).item() == full) {
                                found = i + 1;
                                break;
                            }
                        }
                        yield found;
                    }
                    default -> be.count(compartments.get(index - DATA_FIXED).item());
                };
            }
            @Override public void set(int index, int value) { }
            @Override public int getCount() { return DATA_FIXED + compartments.size(); }
        };
    }

    public int getData(int index) {
        return data.get(index);
    }

    public List<Compartment> getCompartments() {
        return compartments;
    }

    public int countAt(int index) {
        return data.get(DATA_FIXED + index);
    }

    // Botão = índice * 2 (+1 com Shift). Clique retira um pacote; Shift retira tudo que couber no inventário.
    @Override
    public boolean clickMenuButton(Player player, int id) {
        int index = id >> 1;
        if (index < 0 || index >= compartments.size()) {
            return false;
        }
        Item item = compartments.get(index).item();
        int max = item.getDefaultMaxStackSize();
        int wanted = (id & 1) == 1 ? be.count(item) : Math.min(max, be.count(item));
        // Só retira o que cabe: no Criativo, Inventory.add apaga a sobra em vez de devolvê-la.
        wanted = Math.min(wanted, roomFor(player.getInventory(), new ItemStack(item)));
        while (wanted > 0) {
            int n = Math.min(wanted, max);
            ItemStack stack = new ItemStack(item, be.extract(item, n, true));
            if (stack.isEmpty()) break;
            int before = stack.getCount();
            player.getInventory().add(stack);
            int moved = before - stack.getCount();
            if (moved <= 0) break;
            be.extract(item, moved, false);
            wanted -= moved;
            if (moved < before) break;
        }
        return true;
    }

    private static int roomFor(Inventory inventory, ItemStack stack) {
        int room = 0;
        for (ItemStack slot : inventory.offhand) {
            if (ItemStack.isSameItemSameComponents(slot, stack)) {
                room += Math.max(0, Math.min(slot.getMaxStackSize(), inventory.getMaxStackSize()) - slot.getCount());
            }
        }
        for (ItemStack slot : inventory.items) {
            if (slot.isEmpty()) {
                room += Math.min(stack.getMaxStackSize(), inventory.getMaxStackSize());
            } else if (ItemStack.isSameItemSameComponents(slot, stack)) {
                room += Math.max(0, Math.min(slot.getMaxStackSize(), inventory.getMaxStackSize()) - slot.getCount());
            }
        }
        return room;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        if (index < PLAYER_START) {
            if (!moveItemStackTo(stack, PLAYER_START, HOTBAR_END, true)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.is(ModItems.CORE_SHARD.get())) {
            if (!moveItemStackTo(stack, SLOT_INPUT, SLOT_INPUT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.is(ModItems.ABRASIVE.get())) {
            if (!moveItemStackTo(stack, SLOT_ABRASIVE, SLOT_ABRASIVE + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.is(ModItems.SPEED_UPGRADE.get())) {
            if (!moveItemStackTo(stack, SLOT_SPEED, SLOT_SPEED + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.is(ModItems.PRODUCTION_UPGRADE.get())) {
            if (!moveItemStackTo(stack, SLOT_PRODUCTION, SLOT_PRODUCTION + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.is(ModItems.PARALLEL_UPGRADE.get())) {
            if (!moveItemStackTo(stack, SLOT_PARALLEL, SLOT_PARALLEL + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (index < HOTBAR_START) {
            if (!moveItemStackTo(stack, HOTBAR_START, HOTBAR_END, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, PLAYER_START, HOTBAR_START, false)) {
            return ItemStack.EMPTY;
        }

        be.setChanged();
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == copy.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.ORE_SYNTHESIZER.get());
    }
}
