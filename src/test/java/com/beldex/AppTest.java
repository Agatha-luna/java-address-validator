package com.beldex;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import java.util.Map;
/**
 * Unit test for simple App.
 */
public class AppTest {

    /**
     * Rigorous Test :-)
     */
    @Test
    // Mainnet address
    void testValidAddress() {
        String address = "bxdxaZ4Kgcx8TjeiErpSP8fCqb6DSaBVT7XTctpeTL6HQRc74rPtwHvW8ineqDpUsLLjj62ipD1R9f9a919gG5v51mcHUGeBJ";

        Map<String, String> result = AddressValidator.ValidateBeldexAddress(address);

        assertEquals("true", result.get("valid"), "Address should be valid");
        assertNotNull(result.get("network"), "Network should not be null");
        assertNotNull(result.get("type"), "Type should not be null");
    }

    // Testnet address
    @Test
    void testValidTestnetAddress() {
        String address = "9vscFpQXLt84APnwzx3MYDitdoq2uQ2ihAUvYa7xyJB8bAMWVtP56jfF1ht6PRKUr5YMR6VTwtzUL31Fr4x1wJ9mLyo1qmY";

        Map<String, String> result = AddressValidator.ValidateBeldexAddress(address);

        assertEquals("true", result.get("valid"), "Address should be valid");
        assertNotNull(result.get("network"), "Network should not be null");
        assertNotNull(result.get("type"), "Type should not be null");
    }

    @Test
    void testInvalidAddress() {
        String address = "invalidAddress123";

        Map<String, String> result = AddressValidator.ValidateBeldexAddress(address);

        assertEquals("false", result.get("valid"), "Address should be invalid");
        assertNotNull(result.get("reason"), "Reason should be provided for invalid address");
    }
}
