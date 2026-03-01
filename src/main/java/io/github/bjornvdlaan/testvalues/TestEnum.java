package io.github.bjornvdlaan.testvalues;

/**
 * Generates random enum constants.
 *
 * <pre>{@code
 * OrderStatus status = TestEnum.anyEnum(OrderStatus.class);
 * }</pre>
 */
public class TestEnum {

    private TestEnum() {}

    /**
     * Picks a random constant from the given enum type with uniform probability.
     *
     * @param <T>       the enum type
     * @param enumClass the enum class; must have at least one constant
     * @return a randomly chosen enum constant
     */
    public static <T extends Enum<T>> T anyEnum(Class<T> enumClass) {
        T[] constants = enumClass.getEnumConstants();
        return constants[RandomSource.INSTANCE.nextInt(constants.length)];
    }
}
