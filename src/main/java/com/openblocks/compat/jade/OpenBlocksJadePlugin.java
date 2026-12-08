package com.openblocks.compat.jade;

import com.openblocks.OpenBlocks;
import com.openblocks.feature.grave.GraveBlock;
import com.openblocks.feature.grave.GraveBlockEntity;
import com.openblocks.feature.tank.TankBlock;
import com.openblocks.feature.tank.TankBlockEntity;
import com.openblocks.feature.xp.AutoAnvilBlock;
import com.openblocks.feature.xp.AutoAnvilBlockEntity;
import com.openblocks.feature.xp.AutoEnchantmentTableBlock;
import com.openblocks.feature.xp.AutoEnchantmentTableBlockEntity;
import com.openblocks.feature.xp.XpBottlerBlock;
import com.openblocks.feature.xp.XpBottlerBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.fluids.FluidStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

@WailaPlugin
public class OpenBlocksJadePlugin implements IWailaPlugin {
    private static final Identifier TANK_UID = OpenBlocks.id("jade_tank");
    private static final Identifier GRAVE_UID = OpenBlocks.id("jade_grave");
    private static final Identifier XP_UID = OpenBlocks.id("jade_xp_machine");

    @Override
    public void register(IWailaCommonRegistration registration) {
        if (!ModList.get().isLoaded("jade")) {
            return;
        }
        registration.registerBlockDataProvider(TankProvider.INSTANCE, TankBlockEntity.class);
        registration.registerBlockDataProvider(GraveProvider.INSTANCE, GraveBlockEntity.class);
        registration.registerBlockDataProvider(XpMachineProvider.INSTANCE, XpBottlerBlockEntity.class);
        registration.registerBlockDataProvider(XpMachineProvider.INSTANCE, AutoAnvilBlockEntity.class);
        registration.registerBlockDataProvider(XpMachineProvider.INSTANCE, AutoEnchantmentTableBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        if (!ModList.get().isLoaded("jade")) {
            return;
        }
        registration.registerBlockComponent(TankProvider.INSTANCE, TankBlock.class);
        registration.registerBlockComponent(GraveProvider.INSTANCE, GraveBlock.class);
        registration.registerBlockComponent(XpMachineProvider.INSTANCE, XpBottlerBlock.class);
        registration.registerBlockComponent(XpMachineProvider.INSTANCE, AutoAnvilBlock.class);
        registration.registerBlockComponent(XpMachineProvider.INSTANCE, AutoEnchantmentTableBlock.class);
    }

    private enum TankProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
        INSTANCE;

        @Override
        public Identifier getUid() {
            return TANK_UID;
        }

        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            if (accessor.getBlockEntity() instanceof TankBlockEntity tank) {
                FluidStack fluid = tank.getFluidHandler().getFluidInTank(0);
                if (!fluid.isEmpty()) {
                    data.putString("FluidName", fluid.getHoverName().getString());
                    data.putInt("FluidAmount", fluid.getAmount());
                    data.putInt("FluidCap", tank.getFluidHandler().getTankCapacity(0));
                }
            }
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CompoundTag data = accessor.getServerData();
            if (data.contains("FluidName")) {
                tooltip.add(Component.literal(data.getString("FluidName") + ": "
                        + data.getInt("FluidAmount") + " / " + data.getInt("FluidCap") + " mB"));
            }
        }
    }

    private enum GraveProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
        INSTANCE;

        @Override
        public Identifier getUid() {
            return GRAVE_UID;
        }

        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            if (accessor.getBlockEntity() instanceof GraveBlockEntity grave) {
                data.putString("Owner", grave.getOwnerName());
            }
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CompoundTag data = accessor.getServerData();
            if (data.contains("Owner") && !data.getString("Owner").isEmpty()) {
                tooltip.add(Component.translatable("tooltip.openblocks.jade.grave_owner", data.getString("Owner")));
            }
        }
    }

    private enum XpMachineProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
        INSTANCE;

        @Override
        public Identifier getUid() {
            return XP_UID;
        }

        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            int amount = 0;
            int cap = 0;
            if (accessor.getBlockEntity() instanceof XpBottlerBlockEntity bottler) {
                amount = bottler.getFluidHandler().getFluidInTank(0).getAmount();
                cap = bottler.getFluidHandler().getTankCapacity(0);
            } else if (accessor.getBlockEntity() instanceof AutoAnvilBlockEntity anvil) {
                amount = anvil.getFluidHandler().getFluidInTank(0).getAmount();
                cap = anvil.getFluidHandler().getTankCapacity(0);
            } else if (accessor.getBlockEntity() instanceof AutoEnchantmentTableBlockEntity table) {
                amount = table.getFluidHandler().getFluidInTank(0).getAmount();
                cap = table.getFluidHandler().getTankCapacity(0);
            }
            data.putInt("XpAmount", amount);
            data.putInt("XpCap", cap);
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CompoundTag data = accessor.getServerData();
            if (data.contains("XpCap") && data.getIntOr("XpCap", 0) > 0) {
                tooltip.add(Component.literal("Liquid XP: " + data.getInt("XpAmount") + " / " + data.getInt("XpCap") + " mB"));
            }
        }
    }
}
