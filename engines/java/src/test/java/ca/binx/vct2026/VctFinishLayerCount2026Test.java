package ca.binx.vct2026;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VctFinishLayerCount2026Test {

    @Test
    void mediumTraffic5CoatsIsMaintain() {
        var r = VctFinishLayerCount2026.assessCoatCount("acrylic_zinc", "medium", 5);
        assertEquals("maintain", r.recommendation().action());
        assertEquals("good", r.burnishResponse().rating());
        assertEquals(9, r.repairability().score());
    }

    @Test
    void highCoatsTriggersStrip() {
        var r = VctFinishLayerCount2026.assessCoatCount("acrylic_zinc", "medium", 10);
        assertEquals("strip_now", r.recommendation().action());
    }

    @Test
    void wetZoneFailsNfpaAt6Coats() {
        var r = VctFinishLayerCount2026.assessCof("acrylic_zinc", 6, "wet_general");
        assertFalse(r.passesNfpaWet());
        assertEquals("anti_slip_treatment_required", r.actionRequired());
    }
}
