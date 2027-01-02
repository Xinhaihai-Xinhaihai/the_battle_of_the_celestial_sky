package com.celestial_sky.battle.blocks;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * 药草丛（2027-01-02 新增）：自然生成于对应群系，也可种在灵田上。
 * 按原著定位：木系生于林间、火系生于燥热之地、水系生于湿寒之地、土系生于沃土、风系生于山野。
 * 特性：无视环境条件（不检土壤/光照，任何地方都能存活）；随机刻生长，骨粉可催熟；
 * 成熟（age=3）后挖掘掉落更多药材，并有概率额外掉落对应品阶魔核。
 */
public class HerbBlock extends BushBlock implements BonemealableBlock {

    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    public static final Codec<HerbBlock> CODEC = Codec.unit(() -> new HerbBlock("qingling_cao", "wood", 1,
            net.minecraft.world.level.block.state.BlockBehaviour.Properties.copy(net.minecraft.world.level.block.Blocks.GRASS)));

    /** 对应药材物品 id（AlchemyMaterials 里的 id） */
    public final String herbId;
    /** 五行属性：wood/fire/water/earth/wind（决定生成群系与魔核掉落属性） */
    public final String element;
    /** 药材品阶 1~10（决定魔核掉落阶位与稀有度） */
    public final int tier;

    public HerbBlock(String herbId, String element, int tier, Properties props) {
        super(props.randomTicks().noCollission().instabreak().sound(net.minecraft.world.level.block.SoundType.GRASS));
        this.herbId = herbId;
        this.element = element;
        this.tier = tier;
        this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, net.minecraft.world.level.block.state.BlockState> b) {
        b.add(AGE);
    }

    /** 无视环境条件：任何位置都能存活（原著灵植不挑地方，灵田更是无视环境） */
    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return true;
    }

    /** 随机刻生长：0~3 成熟 */
    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int age = state.getValue(AGE);
        if (age < 3 && random.nextInt(3) == 0) {
            level.setBlock(pos, state.setValue(AGE, age + 1), 2);
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, boolean isClient) {
        return state.getValue(AGE) < 3;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        int age = Math.min(3, state.getValue(AGE) + 1 + random.nextInt(2));
        level.setBlock(pos, state.setValue(AGE, age), 2);
    }

    /** 收获用的 ItemStack 提示（模型/贴图由 data json 提供） */
    public ItemStack sampleItem() {
        return new ItemStack(this);
    }
}
