package io.github.bjornvdlaan.testvalues;

public class TestEnum {
    public static <T extends Enum<T>> T anyEnum(Class<T> enumClass) {
        T[] constants = enumClass.getEnumConstants();
        return constants[RandomSource.INSTANCE.nextInt(constants.length)];
    }
}
