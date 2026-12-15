package com.example.earthcore;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

// Upgrades instalados numa máquina: velocidade e produção (até MAX_LEVEL de cada).
public class Upgrades {
    public static final int MAX_LEVEL = 4;
    private static final float EXTRA_CHANCE_PER_LEVEL = 0.25f;

    private int speed;
    private int production;

    public static boolean isUpgrade(ItemStack stack) {
        return stack.is(ModItems.SPEED_UPGRADE.get()) || stack.is(ModItems.PRODUCTION_UPGRADE.get());
    }

    public boolean tryInstall(ItemStack stack) {
        if (stack.is(ModItems.SPEED_UPGRADE.get()) && speed < MAX_LEVEL) {
            speed++;
            return true;
        }
        if (stack.is(ModItems.PRODUCTION_UPGRADE.get()) && production < MAX_LEVEL) {
            production++;
            return true;
        }
        return false;
    }

    public int speed() {
        return speed;
    }

    public int production() {
        return production;
    }

    public boolean hasAny() {
        return speed > 0 || production > 0;
    }

    // Tempo do ciclo: cada nível de velocidade corta 20% do tempo base (nível 4 = 5x mais rápido).
    public int scaleTicks(int base) {
        return Math.max(10, base * (MAX_LEVEL + 1 - speed) / (MAX_LEVEL + 1));
    }

    // Cada nível de produção dá +25% de chance de um item extra (nível 4 = sempre dobra).
    public boolean rollExtra(RandomSource random) {
        return production > 0 && random.nextFloat() < EXTRA_CHANCE_PER_LEVEL * production;
    }

    public void giveBack(Player player) {
        if (speed > 0) {
            player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.SPEED_UPGRADE.get(), speed));
        }
        if (production > 0) {
            player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.PRODUCTION_UPGRADE.get(), production));
        }
        speed = 0;
        production = 0;
    }

    public void drop(Level level, BlockPos pos) {
        if (speed > 0) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), new ItemStack(ModItems.SPEED_UPGRADE.get(), speed));
        }
        if (production > 0) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), new ItemStack(ModItems.PRODUCTION_UPGRADE.get(), production));
        }
    }

    public Component status() {
        return Component.translatable("message.earthcore.upgrades", speed, production, MAX_LEVEL);
    }

    public void save(CompoundTag tag) {
        tag.putInt("SpeedUpgrades", speed);
        tag.putInt("ProductionUpgrades", production);
    }

    public void load(CompoundTag tag) {
        speed = Mth.clamp(tag.getInt("SpeedUpgrades"), 0, MAX_LEVEL);
        production = Mth.clamp(tag.getInt("ProductionUpgrades"), 0, MAX_LEVEL);
    }

    // Clique direito com um upgrade na mão (lado servidor).
    public static void useUpgradeItem(BlockEntity be, ItemStack stack, Player player) {
        if (!(be instanceof UpgradeableMachine machine)) {
            return;
        }
        Upgrades up = machine.getUpgrades();
        if (up.tryInstall(stack)) {
            if (!player.isCreative()) {
                stack.shrink(1);
            }
            be.setChanged();
            player.displayClientMessage(up.status(), true);
        } else {
            player.displayClientMessage(Component.translatable("message.earthcore.upgrade_max"), true);
        }
    }

    // Agachar + mão vazia: devolve todos os upgrades.
    public static void handleSneak(BlockEntity be, Player player) {
        if (!(be instanceof UpgradeableMachine machine)) {
            return;
        }
        Upgrades up = machine.getUpgrades();
        if (up.hasAny()) {
            up.giveBack(player);
            be.setChanged();
            player.displayClientMessage(Component.translatable("message.earthcore.upgrades_removed"), true);
        } else {
            player.displayClientMessage(Component.translatable("message.earthcore.upgrades_none"), true);
        }
    }
}
