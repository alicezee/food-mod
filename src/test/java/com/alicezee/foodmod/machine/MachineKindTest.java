package com.alicezee.foodmod.machine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MachineKindTest {
    @Test
    void bucketReturningMachinesHaveRoomForBucketOutputs() {
        assertEquals(3, MachineKind.BUTTER_CHURN.outputs);
        assertEquals(2, MachineKind.CHEESE_PRESS.outputs);
        assertEquals(2, MachineKind.SALT_EVAPORATOR.outputs);
        assertEquals(2, MachineKind.ICE_BOX.outputs);
        assertTrue(MachineKind.BUTTER_CHURN.slotCount() >= 4);
    }
}
