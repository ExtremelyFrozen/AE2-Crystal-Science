package io.github.lounode.ae2cs.common.machine;

/**
 * 统一计算本模组机器的升级卡耗时、总耗能与每 tick 耗能。
 * <p>
 * 普通机器使用加速卡阶梯与双档超频卡；谐振工厂使用四档超频卡，
 * 并额外按有效并行数收取 {@code 1 + 0.01 * (并行数 - 1)} 的线性并行系数。
 */
public final class MachineEnergyModel {

    public static final double BASE_ENERGY_PER_TICK = 200;

    private static final double[] ACCELERATION_SPEED = { 1, 2, 3, 5, 10 };
    private static final double[] ACCELERATION_TOTAL_MULTIPLIER = { 1, 1.25, 1.5, 2, 3 };
    private static final int[] ORDINARY_OVERCLOCK_TICKS = { 0, 4, 1 };
    private static final double[] ORDINARY_OVERCLOCK_TOTAL_MULTIPLIER = { 1, 2, 4 };
    private static final int[] FACTORY_OVERCLOCK_TICKS = { 20, 10, 4, 1 };
    private static final double[] FACTORY_OVERCLOCK_TOTAL_MULTIPLIER = { 1, 1.25, 1.5, 2, 3 };

    private MachineEnergyModel() {}

    /**
     * 普通机器单次配方的有效总耗能（已计入加速卡或超频卡倍率）。
     */
    public static double ordinaryTotalEnergy(double baseEnergy, int speedCards, int overloadCards) {
        double base = Math.max(1, baseEnergy);
        int overload = clamp(overloadCards, 0, 2);
        double multiplier = overload > 0 ? ORDINARY_OVERCLOCK_TOTAL_MULTIPLIER[overload] : ACCELERATION_TOTAL_MULTIPLIER[clamp(speedCards, 0, 4)];
        return Math.ceil(base * multiplier);
    }

    /**
     * 普通机器单次配方的目标耗时（tick）。
     */
    public static int ordinaryDurationTicks(double baseEnergy, int speedCards, int overloadCards) {
        int overload = clamp(overloadCards, 0, 2);
        if (overload > 0) return ORDINARY_OVERCLOCK_TICKS[overload];
        double speed = ACCELERATION_SPEED[clamp(speedCards, 0, 4)];
        return Math.max(1, (int) Math.ceil(Math.max(1, baseEnergy) / (BASE_ENERGY_PER_TICK * speed)));
    }

    /**
     * 普通机器每 tick 耗能。
     */
    public static double ordinaryEnergyPerTick(double baseEnergy, int speedCards, int overloadCards) {
        int overload = clamp(overloadCards, 0, 2);
        if (overload > 0) {
            return ordinaryTotalEnergy(baseEnergy, speedCards, overload) / ORDINARY_OVERCLOCK_TICKS[overload];
        }
        int speedIndex = clamp(speedCards, 0, 4);
        double speed = ACCELERATION_SPEED[speedIndex];
        return BASE_ENERGY_PER_TICK * ACCELERATION_TOTAL_MULTIPLIER[speedIndex] * speed;
    }

    /**
     * 谐振工厂一个批次的整批耗能。
     * <p>
     * {@code baseEnergy} 为单份配方的基础耗能，{@code parallel} 为本次实际批处理的份数。
     */
    public static double factoryBatchEnergy(double baseEnergy, int parallel, int overloadCards) {
        int batch = Math.max(1, parallel);
        int overload = clamp(overloadCards, 0, 4);
        double linearParallelMultiplier = 1.0 + 0.01 * (batch - 1);
        return Math.ceil(Math.max(1, baseEnergy) * batch * linearParallelMultiplier * FACTORY_OVERCLOCK_TOTAL_MULTIPLIER[overload]);
    }

    /**
     * 谐振工厂整批处理的目标耗时（tick）。
     * 0 张超频卡沿用配方基础耗时（基础每 tick 200 AE），1~4 张为 20/10/4/1 tick。
     */
    public static int factoryDurationTicks(double baseEnergy, int overloadCards) {
        int overload = clamp(overloadCards, 0, 4);
        if (overload > 0) return FACTORY_OVERCLOCK_TICKS[overload - 1];
        return Math.max(1, (int) Math.ceil(Math.max(1, baseEnergy) / BASE_ENERGY_PER_TICK));
    }

    /**
     * 谐振工厂整批每 tick 耗能。
     */
    public static double factoryEnergyPerTick(double baseEnergy, int parallel, int overloadCards) {
        double total = factoryBatchEnergy(baseEnergy, parallel, overloadCards);
        return total / factoryDurationTicks(baseEnergy, overloadCards);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
