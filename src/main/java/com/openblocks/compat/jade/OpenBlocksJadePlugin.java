package com.openblocks.compat.jade;

import com.openblocks.OpenBlocks;
import com.openblocks.core.util.XpUtils;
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
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/**
 * Optional Jade Fabric plugin showing Tank fluids (in mB), Grave owner/item count, and XP machine buffers.
 */
@WailaPlugin
public class OpenBlocksJadePlugin implements IWailaPlugin {
    private static final ResourceLocation TANK_UID = OpenBlocks.id("jade_tank");
    private static final ResourceLocation GRAVE_UID = OpenBlocks.id("jade_grave");
    private static final ResourceLocation XP_UID = OpenBlocks.id("jade_xp_machine");

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(TankProvider.INSTANCE, TankBlockEntity.class);
        registration.registerBlockDataProvider(GraveProvider.INSTANCE, GraveBlockEntity.class);
        registration.registerBlockDataProvider(XpMachineProvider.INSTANCE, XpBottlerBlockEntity.class);
        registration.registerBlockDataProvider(XpMachineProvider.INSTANCE, AutoAnvilBlockEntity.class);
        registration.registerBlockDataProvider(XpMachineProvider.INSTANCE, AutoEnchantmentTableBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(TankProvider.INSTANCE, TankBlock.class);
        registration.registerBlockComponent(GraveProvider.INSTANCE, GraveBlock.class);
        registration.registerBlockComponent(XpMachineProvider.INSTANCE, XpBottlerBlock.class);
        registration.registerBlockComponent(XpMachineProvider.INSTANCE, AutoAnvilBlock.class);
        registration.registerBlockComponent(XpMachineProvider.INSTANCE, AutoEnchantmentTableBlock.class);
    }

    private enum TankProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
        INSTANCE;

        @Override
        public ResourceLocation getUid() {
            return TANK_UID;
        }

        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            if (accessor.getBlockEntity() instanceof TankBlockEntity tank) {
                FluidVariant variant = tank.getFluidVariant();
                if (!variant.isBlank() && tank.getAmountDroplets() > 0L) {
                    String fluidName = variant.getFluid().defaultFluidState().createLegacyBlock().getBlock().getName().getString();
                    data.putString("FluidName", fluidName);
                    data.putLong("FluidAmountMb", XpUtils.dropletsToMb(tank.getAmountDroplets()));
                    data.putLong("FluidCapMb", XpUtils.dropletsToMb(tank.getCapacityDroplets()));
                }
            }
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CompoundTag data = accessor.getServerData();
            if (data.contains("FluidName")) {
                tooltip.add(Component.literal(
                    data.getString("FluidName") + ": "
                        + data.getLong("FluidAmountMb") + " / " + data.getLong("FluidCapMb") + " mB"
                ));
            }
        }
    }

    private enum GraveProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
        INSTANCE;

        @Override
        public ResourceLocation getUid() {
            return GRAVE_UID;
        }

        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            if (accessor.getBlockEntity() instanceof GraveBlockEntity grave) {
                data.putString("Owner", grave.getOwnerName());
                data.putInt("ItemCount", grave.getItems().size());
            }
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CompoundTag data = accessor.getServerData();
            if (data.contains("Owner") && !data.getString("Owner").isEmpty()) {
                tooltip.add(Component.translatable("tooltip.openblocks.jade.grave_owner", data.getString("Owner")));
            }
            if (data.contains("ItemCount")) {
                tooltip.add(Component.translatable("tooltip.openblocks.jade.grave_items", data.getInt("ItemCount")));
            }
        }
    }

    private enum XpMachineProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
        INSTANCE;

        @Override
        public ResourceLocation getUid() {
            return XP_UID;
        }

        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            long amountMb = 0L;
            long capMb = 0L;
            if (accessor.getBlockEntity() instanceof XpBottlerBlockEntity bottler) {
                amountMb = XpUtils.dropletsToMb(bottler.getTank().getAmount());
                capMb = XpUtils.dropletsToMb(XpBottlerBlockEntity.TANK_CAPACITY_DROPLETS);
            } else if (accessor.getBlockEntity() instanceof AutoAnvilBlockEntity anvil) {
                amountMb = XpUtils.dropletsToMb(anvil.getTank().getAmount());
                capMb = XpUtils.dropletsToMb(AutoAnvilBlockEntity.TANK_CAPACITY_DROPLETS);
            } else if (accessor.getBlockEntity() instanceof AutoEnchantmentTableBlockEntity table) {
                amountMb = XpUtils.dropletsToMb(table.getTank().getAmount());
                capMb = XpUtils.dropletsToMb(AutoEnchantmentTableBlockEntity.TANK_CAPACITY_DROPLETS);
            }
            data.putLong("XpAmountMb", amountMb);
            data.putLong("XpCapMb", capMb);
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CompoundTag data = accessor.getServerData();
            if (data.contains("XpCapMb") && data.getLong("XpCapMb") > 0L) {
                tooltip.add(Component.literal(
                    "Liquid XP: " + data.getLong("XpAmountMb") + " / " + data.getLong("XpCapMb") + " mB"
                ));
            }
        }
    }
}
