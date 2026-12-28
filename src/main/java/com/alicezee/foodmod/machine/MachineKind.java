package com.alicezee.foodmod.machine;

public enum MachineKind {
    MILLSTONE(1, 1, 200, false),
    COFFEE_GRINDER(1, 1, 80, false),
    ROASTER(1, 1, 300, true),
    CARBONATOR(2, 1, 100, false),
    CHEESE_PRESS(2, 1, 2400, false),
    DRYING_RACK(3, 3, 2400, false),
    ICE_BOX(2, 1, 600, false),
    SALT_EVAPORATOR(1, 1, 1200, false),
    BUTTER_CHURN(1, 2, 240, false),
    SAND_GRAVEL_COLUMN(3, 3, 60, false),
    PURIFIER_TANK(1, 1, 400, false);

    public final int inputs;
    public final int outputs;
    public final int defaultTime;
    public final boolean fueled;

    MachineKind(int inputs, int outputs, int defaultTime, boolean fueled) {
        this.inputs = inputs;
        this.outputs = outputs;
        this.defaultTime = defaultTime;
        this.fueled = fueled;
    }

    public int slotCount() {
        return inputs + outputs + (fueled ? 1 : 0);
    }

    public int fuelSlot() {
        return fueled ? inputs : -1;
    }

    public int firstOutput() {
        return inputs + (fueled ? 1 : 0);
    }
}
