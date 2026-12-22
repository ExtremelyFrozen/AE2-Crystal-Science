package io.github.lounode.ae2cs.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.OptionalLong;

/**
 * 大数文本的显示与解析，支持 K/M/G/T/P/E 单位后缀（解析同时兼容 B）。
 */
public final class LargeNumberFormat {

    private static final String[] SUFFIXES = { "", "k", "M", "G", "T", "P", "E" };
    private static final BigDecimal THOUSAND = BigDecimal.valueOf(1000);
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final BigInteger TEN = BigInteger.TEN;
    private static final BigInteger MAX_LONG = BigInteger.valueOf(Long.MAX_VALUE);

    private LargeNumberFormat() {}

    /**
     * 乘以 10 的指定次幂，超出长整型范围时截断到 {@link Long#MAX_VALUE}。
     */
    public static long multiplyByPowerOfTen(long amount, int exponent) {
        if (amount <= 0) {
            return 0;
        }
        if (exponent <= 0) {
            return amount;
        }
        return clampLong(BigInteger.valueOf(amount).multiply(TEN.pow(exponent)));
    }

    /**
     * 除以 10 的指定次幂，结果向下取整。
     */
    public static long divideByPowerOfTen(long amount, int exponent) {
        if (amount <= 0) {
            return 0;
        }
        if (exponent <= 0) {
            return amount;
        }
        return BigInteger.valueOf(amount).divide(TEN.pow(exponent)).longValue();
    }

    /**
     * 计算指定次幂，超出长整型范围时截断到 {@link Long#MAX_VALUE}。
     */
    public static long pow(long value, int exponent) {
        if (value <= 0) {
            return 0;
        }
        if (exponent <= 1 || value == 1) {
            return value;
        }
        return clampLong(BigInteger.valueOf(value).pow(exponent));
    }

    /**
     * 计算整数开根，返回不超过真实结果的最大整数。
     */
    public static long root(long value, int degree) {
        if (value <= 1 || degree <= 1) {
            return Math.max(value, 0);
        }
        BigInteger target = BigInteger.valueOf(value);
        long low = 0;
        long high = value;
        while (low < high) {
            long mid = low + (high - low) / 2 + 1;
            if (BigInteger.valueOf(mid).pow(degree).compareTo(target) <= 0) {
                low = mid;
            } else {
                high = mid - 1;
            }
        }
        return low;
    }

    private static long clampLong(BigInteger value) {
        return value.compareTo(MAX_LONG) > 0 ? Long.MAX_VALUE : value.longValue();
    }

    /**
     * 通用大数格式，例如 100000 显示为 100k。
     */
    public static String format(long amount) {
        return format(amount, false);
    }

    /**
     * 物品堆叠数量专用格式，适配 Reliable Recount 的窄字宽：数值达到 100 后提前进一位，
     * 并避免 11.9E 这类超宽文本触发缩放。
     */
    public static String formatStackAmount(long amount) {
        return format(amount, true);
    }

    private static String format(long amount, boolean stackAmount) {
        if (amount == 0) {
            return "0";
        }
        boolean negative = amount < 0;
        String absText = Long.toString(amount);
        if (negative) {
            // Long.MIN_VALUE 无法直接取反，转成 BigDecimal 处理
            absText = BigDecimal.valueOf(amount).abs().toPlainString();
        }
        BigDecimal value = new BigDecimal(absText);
        int tier = 0;
        while (value.compareTo(THOUSAND) >= 0 && tier < SUFFIXES.length - 1) {
            value = value.divide(THOUSAND);
            tier++;
        }
        String text;
        if (tier == 0) {
            text = value.toBigInteger().toString();
        } else {
            if (stackAmount && tier < SUFFIXES.length - 1 && value.compareTo(HUNDRED) >= 0) {
                value = value.divide(THOUSAND);
                tier++;
            }
            if (value.compareTo(BigDecimal.TEN) >= 0) {
                // 整数部分为两位数时舍弃小数位，避免 11.9E 这类超宽文本触发缩放
                text = value.setScale(0, RoundingMode.DOWN).toBigInteger().toString();
            } else {
                text = value.setScale(1, RoundingMode.DOWN).stripTrailingZeros().toPlainString();
            }
        }
        return (negative ? "-" : "") + text + SUFFIXES[tier];
    }

    public static OptionalLong parse(String input) {
        if (input == null) {
            return OptionalLong.empty();
        }
        String text = input.trim().replace("_", "").replace(",", "").replace(" ", "").toUpperCase(Locale.ROOT);
        if (text.startsWith("=")) {
            text = text.substring(1);
        }
        if (text.startsWith("+")) {
            text = text.substring(1);
        }
        if (text.isEmpty()) {
            return OptionalLong.empty();
        }
        int power = suffixPower(text.charAt(text.length() - 1));
        String numberPart = power > 0 ? text.substring(0, text.length() - 1) : text;
        if (numberPart.isEmpty()) {
            return OptionalLong.empty();
        }
        try {
            BigDecimal value = new BigDecimal(numberPart);
            if (value.signum() < 0) {
                return OptionalLong.empty();
            }
            if (power > 0) {
                value = value.multiply(BigDecimal.TEN.pow(power));
            }
            BigInteger integer = value.toBigInteger();
            if (integer.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0) {
                return OptionalLong.of(Long.MAX_VALUE);
            }
            return OptionalLong.of(integer.longValueExact());
        } catch (NumberFormatException | ArithmeticException e) {
            return OptionalLong.empty();
        }
    }

    private static int suffixPower(char suffix) {
        return switch (suffix) {
            case 'K' -> 3;
            case 'M' -> 6;
            case 'G', 'B' -> 9;
            case 'T' -> 12;
            case 'P', 'Q' -> 15;
            case 'E' -> 18;
            default -> 0;
        };
    }
}
