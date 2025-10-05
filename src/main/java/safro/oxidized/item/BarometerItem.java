package safro.oxidized.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import net.minecraft.world.level.ServerWorldProperties;
import org.jetbrains.annotations.NotNull;
import safro.oxidized.mixin.ServerWorldAccessor;

public class BarometerItem extends Item {
    public BarometerItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(@NotNull World world, PlayerEntity user, Hand hand) {
        if (world instanceof ServerWorld serverWorld) {
            var properties = ((ServerWorldAccessor) serverWorld).getWorldProperties();
            var biome = serverWorld.getBiome(user.getBlockPos()).value();
            if (serverWorld.isThundering()) {
                user.sendMessage(getTime(properties, false, false), true);
            } else if (serverWorld.isRaining()) {
                user.sendMessage(getTime(properties, true, biome.isCold(user.getBlockPos(), world.getSeaLevel())), true);
            } else {
                user.sendMessage(Text.translatable("text.oxidized.clearweather", properties.getClearWeatherTime() / 20).formatted(Formatting.GOLD), true);
            }
        }
        return ActionResult.SUCCESS;
    }

    private static Text getTime(ServerWorldProperties properties, boolean rain, boolean snow) {
        var time = (rain ? properties.getRainTime() : properties.getThunderTime()) / 20;
        var key = rain ? "text.oxidized.rain" : "text.oxidized.thunderstorm";
        if (snow) key = "text.oxidized.snow";
        return Text.translatable(key, time).formatted(Formatting.GOLD);
    }
}
