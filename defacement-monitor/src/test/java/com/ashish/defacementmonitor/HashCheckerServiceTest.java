package com.ashish.defacementmonitor;

import com.ashish.defacementmonitor.service.HashCheckerService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

@SpringBootTest
class HashCheckerServiceTest {

    private final HashCheckerService hashCheckerService = new HashCheckerService();

    @Test
    void sameContentShouldProduceSameHash() throws Exception {
        String content = "<html>Hello World</html>";
        String hash1 = hashCheckerService.generateHash(content);
        String hash2 = hashCheckerService.generateHash(content);

        assertEquals(hash1, hash2, "Same content should always produce the same hash");
    }

    @Test
    void differentContentShouldProduceDifferentHash() throws Exception {
        String content1 = "<html>Original Page</html>";
        String content2 = "<html>Hacked Page</html>";

        String hash1 = hashCheckerService.generateHash(content1);
        String hash2 = hashCheckerService.generateHash(content2);

        assertNotEquals(hash1, hash2, "Different content should produce different hashes");
    }

    @Test
    void hashShouldBe64CharactersLong() throws Exception {
        String hash = hashCheckerService.generateHash("test content");
        assertEquals(64, hash.length(), "SHA-256 hash should always be 64 hex characters");
    }
}