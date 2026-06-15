package com.jetbrains.cidr.execution.simulatorSupport;

public class SimulatorDeviceType {
    public static int intFromNumberOrString(Object o) {
        // Mimic the upstream bug: blow up on null.
        return ((Number) o).intValue();
    }
}
