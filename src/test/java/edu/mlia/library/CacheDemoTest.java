package edu.mlia.library;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CacheDemoTest {
    @Test
    void eliminatesNPlusOneAndReusesSecondLevelCache() throws Exception {
        var result = CacheDemo.run();
        assertEquals(7, result.lazy());
        assertEquals(1, result.join());
        assertEquals(1, result.graph());
        assertTrue(result.cacheMissSql() > 0);
        assertEquals(0, result.cacheHitSql());
        assertTrue(result.hits() >= 2);
    }
}
