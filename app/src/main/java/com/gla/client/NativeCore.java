package com.gla.client;

/** Java bridge to the ARM64 C++ planning core packaged in the APK. */
public final class NativeCore {
    private static final boolean AVAILABLE;

    static {
        boolean loaded;
        try {
            System.loadLibrary("gla_build_core");
            loaded = true;
        } catch (UnsatisfiedLinkError | SecurityException error) {
            loaded = false;
        }
        AVAILABLE = loaded;
    }

    private NativeCore() {}

    public static boolean isAvailable() {
        return AVAILABLE && nativeVersionCodeNative() >= 2;
    }

    public static String status() {
        return isAvailable() ? "Motor nativo ARM64 carregado" : "Motor nativo não carregado";
    }

    public static int[] rotateOffset(int x, int z, int quarterTurns) {
        if (quarterTurns < 0 || quarterTurns > 3) {
            throw new IllegalArgumentException("A rotação deve ser 0, 1, 2 ou 3.");
        }
        if (isAvailable()) {
            int[] result = rotateOffsetNative(x, z, quarterTurns);
            if (result != null && result.length == 2) return result;
        }
        switch (quarterTurns) {
            case 1: return new int[]{z, -x};
            case 2: return new int[]{-x, -z};
            case 3: return new int[]{-z, x};
            default: return new int[]{x, z};
        }
    }

    private static native int[] rotateOffsetNative(int x, int z, int quarterTurns);
    private static native int nativeVersionCodeNative();
}
