package util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SettingsTest {

    @Test
    void readsValuesFromPropertiesFile() throws Exception {
        Settings s = new Settings("settings-test.properties");

        assertEquals("text", s.getRepositoryType());
        assertEquals("produse_test.txt", s.getProductsFile());
        assertEquals("comenzi_test.txt", s.getOrdersFile());
        assertEquals("comenzi_bin_test.bin", s.getOrdersBinaryFile());
    }
}