package com.chaos.eki_lib.objects.items;

import com.chaos.eki_lib.api.EkiLibApi;
import com.chaos.eki_lib.station.data.Station;
import com.chaos.eki_lib.utils.util.UtilDimensionHelper;
import com.chaos.eki_lib.utils.util.UtilStationConverter;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class StationTunerItem extends BaseItem {
    public StationTunerItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> tooltip, TooltipFlag flagIn) {
        CompoundTag compound = stack.getTag();
        Optional<Station> station = getStation(compound, worldIn);
        if (!station.isPresent())
            // upstream passed four null arguments (rendered as "null")
            tooltip.add(Component.translatable(
                    getDescriptionId() + ".tooltip",
                    "null",
                    "null",
                    "null",
                    "null"
            ));
        else {
            tooltip.add(Component.translatable(
                    getDescriptionId() + ".tooltip",
                    spreadArgs(
                            EkiLibApi.getStationByPosition(
                                    UtilStationConverter.toBlockPos(compound.getIntArray(UtilStationConverter.POSITION)),
                                    UtilDimensionHelper.getDimension(worldIn)
                            ).get().getName(),
                            compound.getIntArray(UtilStationConverter.POSITION)
                    )
            ).withStyle(ChatFormatting.GRAY));
        }
    }

    private Object[] spreadArgs(Object... obj) {
        Object[] objArr = new Object[4];
        objArr[0] = obj[0];
        for (int i = 1; i < 4; i++)
            objArr[i] = ((int[]) obj[1])[i - 1];
        return objArr;
    }

    public Optional<Station> getStation(CompoundTag compound, Level world) {
        if (compound == null || !compound.contains(UtilStationConverter.POSITION))
            return Optional.empty();
        // world can be null when tooltips are built without a level (not the case in 1.16); treat as "no station"
        if (world == null)
            return Optional.empty();
        return EkiLibApi.getStationByPosition(
                UtilStationConverter.toBlockPos(compound.getIntArray(UtilStationConverter.POSITION)),
                UtilDimensionHelper.getDimension(world)
        );
    }
}
