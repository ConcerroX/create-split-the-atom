package net.multyfora.sta.casing;

import com.simibubi.create.CreateClient;
import com.simibubi.create.content.decoration.encasing.EncasedCTBehaviour;
import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import com.simibubi.create.foundation.block.connected.CTModel;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;

import org.jetbrains.annotations.Nullable;

import net.multyfora.sta.SplittheAtom;
import net.multyfora.sta.reactor.ControlRodGuideBlock;
import net.multyfora.sta.vat.ReactorGlassCasingBlock;
import net.multyfora.sta.vat.SteelVatBlock;
import net.multyfora.sta.vat.SteelVatStructure;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@OnlyIn(Dist.CLIENT)
public class SteelCasingClient {

    public static final CTSpriteShiftEntry CASING = CTSpriteShifter.getCT(
            AllCTTypes.OMNIDIRECTIONAL,
            ResourceLocation.fromNamespaceAndPath(SplittheAtom.MODID, "block/steel_casing"),
            ResourceLocation.fromNamespaceAndPath(SplittheAtom.MODID, "block/steel_casing_connected"));

    public static final ConnectedTextureBehaviour BEHAVIOUR = new EncasedCTBehaviour(CASING);

    public static final CTSpriteShiftEntry REACTOR_CASING = connected("reactor_casing", "reactor_casing");
    public static final CTSpriteShiftEntry REACTOR_GLASS = connected("reactor_glass_casing", "reactor_glass_casing");
    private static final CTSpriteShiftEntry GLASS_HORIZONTAL = connected("reactor_glass_casing_horizontal",
            "reactor_glass_casing_horizontal");
    public static final CTSpriteShiftEntry REACTOR_TOP = connected("reactor_casing_top", "reactor_casing_top");
    public static final CTSpriteShiftEntry REACTOR_BOTTOM = connected("reactor_casing_bottom", "reactor_casing_bottom");
    private static final CTSpriteShiftEntry GUIDE_PORT_TOP = connected("reactor_casing", "reactor_casing_top");
    private static final CTSpriteShiftEntry GUIDE_PORT_BOTTOM = connected("reactor_casing", "reactor_casing_bottom");

    private static CTSpriteShiftEntry connected(String source, String target) {
        return CTSpriteShifter.getCT(AllCTTypes.OMNIDIRECTIONAL,
                ResourceLocation.fromNamespaceAndPath(SplittheAtom.MODID, "block/" + source),
                ResourceLocation.fromNamespaceAndPath(SplittheAtom.MODID, "block/" + target + "_connected"));
    }

    private static class ReactorGlassCTBehaviour extends ConnectedTextureBehaviour.Base {

        @Override
        public CTSpriteShiftEntry getShift(BlockState state, Direction direction, @Nullable TextureAtlasSprite sprite) {
            return direction.getAxis() == Direction.Axis.Y ? GLASS_HORIZONTAL : REACTOR_GLASS;
        }
    }

    private static class ReactorCasingCTBehaviour extends ConnectedTextureBehaviour.Base {

        private static boolean hasRotatedCasing(BlockState state) {
            return state.getValue(SteelVatBlock.PORT) != SteelVatStructure.Port.NONE;
        }

        @Override
        public CTSpriteShiftEntry getShift(BlockState state, Direction direction, @Nullable TextureAtlasSprite sprite) {
            boolean guideOrPort = state.getBlock() instanceof ControlRodGuideBlock || hasRotatedCasing(state);
            return switch (direction) {
                case UP -> guideOrPort ? GUIDE_PORT_TOP : REACTOR_TOP;
                case DOWN -> guideOrPort ? GUIDE_PORT_BOTTOM : REACTOR_BOTTOM;
                default -> REACTOR_CASING;
            };
        }

        @Override
        protected Direction getUpDirection(BlockAndTintGetter reader, BlockPos pos, BlockState state, Direction face) {
            return face.getAxis() == Direction.Axis.Y && hasRotatedCasing(state)
                    ? state.getValue(SteelVatBlock.FACING) : super.getUpDirection(reader, pos, state, face);
        }

        @Override
        protected Direction getRightDirection(BlockAndTintGetter reader, BlockPos pos, BlockState state, Direction face) {
            return face.getAxis() == Direction.Axis.Y && hasRotatedCasing(state)
                    ? state.getValue(SteelVatBlock.FACING).getCounterClockWise() : super.getRightDirection(reader, pos, state, face);
        }

        @Override
        public boolean connectsTo(BlockState state, BlockState other, BlockAndTintGetter reader, BlockPos pos,
                BlockPos otherPos, Direction face) {
            return other.getBlock() instanceof SteelVatBlock && !(other.getBlock() instanceof ReactorGlassCasingBlock)
                    && !isBeingBlocked(state, reader, pos, otherPos, face);
        }
    }

    public static void onClientSetup(FMLClientSetupEvent event) {
        CreateClient.CASING_CONNECTIVITY.makeCasing(SplittheAtom.STEEL_CASING.get(), CASING);
        CreateClient.MODEL_SWAPPER.getCustomBlockModels()
                .register(ResourceLocation.fromNamespaceAndPath(SplittheAtom.MODID, "steel_casing"),
                        model -> new CTModel(model, BEHAVIOUR));
        CreateClient.MODEL_SWAPPER.getCustomBlockModels()
                .register(ResourceLocation.fromNamespaceAndPath(SplittheAtom.MODID, "steel_vat"),
                        model -> new CTModel(model, new ReactorCasingCTBehaviour()));
        CreateClient.MODEL_SWAPPER.getCustomBlockModels()
                .register(ResourceLocation.fromNamespaceAndPath(SplittheAtom.MODID, "control_rod_guide"),
                        model -> new CTModel(model, new ReactorCasingCTBehaviour()));
        CreateClient.MODEL_SWAPPER.getCustomBlockModels()
                .register(ResourceLocation.fromNamespaceAndPath(SplittheAtom.MODID, "reactor_glass_casing"),
                        model -> new CTModel(model, new ReactorGlassCTBehaviour()));
    }
}
