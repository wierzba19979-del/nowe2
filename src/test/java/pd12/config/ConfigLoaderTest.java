package pd12.config;

import lombok.SneakyThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ConfigLoaderTest {

    @TempDir
    Path tempDir;

    @SneakyThrows
    @Test
    void shouldLoadConfigFromJson(){
        Path configFile = tempDir.resolve("config.json");
        Files.writeString(configFile,
                "{\n" +
                        "  \"inputPath\": \"sales.csv\",\n" +
                        "  \"outputPath\": \"output\",\n" +
                        "  \"dateFormat\": \"yyyy-MM-dd\"\n" +
                        "}"
        );
        Config config = ConfigLoader.loadConfig(configFile.toString());

        assertEquals("sales.csv", config.getInputPath());
        assertEquals("output", config.getOutputPath());
        assertEquals("yyyy-MM-dd", config.getDateFormat());
    }

    @Test
    void shouldThrowExceptionWhenConfigFileDoesNotExist() {
        Path missingFile = tempDir.resolve("missing.json");
        assertThrows(IOException.class, () -> ConfigLoader.loadConfig(missingFile.toString()));
    }
}
