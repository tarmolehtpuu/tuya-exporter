/*
    tuya-exporter - Prometheus exporter for Tuya devices
    Copyright 2026 Tarmo Lehtpuu

    Licensed under the Apache License, Version 2.0 (the "License");
    you may not use this file except in compliance with the License.
    You may obtain a copy of the License at

        http://www.apache.org/licenses/LICENSE-2.0

    Unless required by applicable law or agreed to in writing, software
    distributed under the License is distributed on an "AS IS" BASIS,
    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
    See the License for the specific language governing permissions and
    limitations under the License.
 */
package ee.moo.tuya.exporter.device;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DeviceStatsTest {

    @Test
    public void testEnergy() {
        var t1 = System.currentTimeMillis();
        var t2 = t1 + (15 * 1000);
        var t3 = t2 + (15 * 1000);
        var t4 = t3 + (15 * 1000);
        var t5 = t4 + (15 * 1000); // offline
        var t6 = t5 + (15 * 1000); // back online
        var t7 = -1L;
        var t8 = t5 + (1500 * 1000);
        var t9 = t5 + (15 * 1000);

        var s1 = new DeviceStats(
            1,
            t1,
            true,
            null,
            4800.0,
            20.0,
            240.0,
            null,
            true,
            false
        );

        var s2 = new DeviceStats(
            1,
            t2,
            true,
            null,
            4800.0,
            20.0,
            240.0,
            null,
            true,
            false
        );

        var s3 = new DeviceStats(
            1,
            t3,
            true,
            null,
            4800.0,
            20.0,
            240.0,
            null,
            true,
            false
        );

        var s4 = new DeviceStats(
            1,
            t4,
            true,
            null,
            4800.0,
            20.0,
            240.0,
            null,
            true,
            false
        );

        var s5 = new DeviceStats(1, t5, 0.0);

        var s6 = new DeviceStats(
            1,
            t6,
            true,
            null,
            4800.0,
            20.0,
            240.0,
            null,
            true,
            false
        );

        var s7 = new DeviceStats(
            1,
            t7,
            true,
            null,
            4800.0,
            20.0,
            240.0,
            null,
            true,
            false
        );

        var s8 = new DeviceStats(
            1,
            t8,
            true,
            null,
            4800.0,
            20.0,
            240.0,
            null,
            true,
            false
        );

        DeviceStats stats;

        stats = DeviceStats.next(1, t1, null, s1);
        assertEquals(0.0, stats.energy());

        stats = DeviceStats.next(1, t2, stats, s2);
        assertEquals(0.02, stats.energy());

        stats = DeviceStats.next(1, t3, stats, s3);
        assertEquals(0.04, stats.energy());

        stats = DeviceStats.next(1, t4, stats, s4);
        assertEquals(0.06, stats.energy());

        stats = DeviceStats.next(1, t5, stats, s5);
        assertEquals(0.06, stats.energy());

        stats = DeviceStats.next(1, t6, stats, s6);
        assertEquals(0.08, stats.energy());

        stats = DeviceStats.next(1, t7, stats, s7);
        assertEquals(0.08, stats.energy());

        stats = DeviceStats.next(1, t8, stats, s8);
        assertEquals(0.08, stats.energy());

        stats = DeviceStats.next(1, t9, stats, null);
        assertEquals(0.08, stats.energy());
        assertFalse(stats.isOnline());
    }

    @Test
    public void testEnergyDefault() {
        var s1 = new DeviceStats(1, 1L, true, null, 0.0, 0.0, 0.0, 0.0, true, false);
        var s2 = new DeviceStats(1, 1L, true, 1.0, 0.0, 0.0, 0.0, 0.0, true, false);

        assertEquals(0.0, s1.energy());
        assertEquals(1.0, s2.energy());
    }

    @Test
    public void testIsOnline() {
        var t = System.currentTimeMillis();
        var s1 = new DeviceStats(1, null, true, 0.0, 0.0, 0.0, 0.0, 0.0, true, false);
        var s2 = new DeviceStats(1, 0L, true, 0.0, 0.0, 0.0, 0.0, 0.0, true, false);
        var s3 = new DeviceStats(1, t, true, 0.0, 0.0, 0.0, 0.0, 0.0, true, false);
        var s4 = new DeviceStats(1, t, false, 0.0, 0.0, 0.0, 0.0, 0.0, true, false);

        assertFalse(s1.isOnline());
        assertFalse(s2.isOnline());
        assertTrue(s3.isOnline());
        assertFalse(s4.isOnline());
    }
}
