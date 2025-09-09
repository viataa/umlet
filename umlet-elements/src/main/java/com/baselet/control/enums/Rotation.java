package com.baselet.control.enums;

public enum Rotation {
    NONE(0),
    DEG_90(90),
    DEG_180(180),
    DEG_270(270);

    private final int degrees;

    Rotation(int degrees) {
        this.degrees = degrees;
    }

    public int getDegrees() {
        return degrees;
    }

    // 重命名方法，避免与内置的valueOf冲突
    public static Rotation fromValue(String value) {
        if (value == null) return NONE;

        String trimmed = value.trim().toLowerCase();
        switch (trimmed) {
            case "none": return NONE;
            case "90": return DEG_90;
            case "180": return DEG_180;
            case "270": return DEG_270;
            default: return NONE;
        }
    }

    @Override
    public String toString() {
        if (this == NONE) return "none";
        return String.valueOf(degrees);
    }
}

