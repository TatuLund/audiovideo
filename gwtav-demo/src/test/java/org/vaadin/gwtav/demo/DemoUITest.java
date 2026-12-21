package org.vaadin.gwtav.demo;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import com.vaadin.server.StreamResource;

public class DemoUITest {

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void readsBinaryFileAndEmptyFile() throws Exception {
        File file = temporaryFolder.newFile();
        byte[] content = new byte[16385];
        for (int i = 0; i < content.length; i++) {
            content[i] = (byte) i;
        }
        Files.write(file.toPath(), content);

        assertArrayEquals(content, readAll(DemoUI.reteriveByteArrayInputStream(file)));

        Files.write(file.toPath(), new byte[0]);
        assertArrayEquals(new byte[0], readAll(DemoUI.reteriveByteArrayInputStream(file)));
    }

    @Test
    public void streamResourceReadsFileOnEachRequest() throws Exception {
        File file = temporaryFolder.newFile();
        byte[] original = { 0, 1, (byte) 0xff };
        byte[] replacement = { 42, 0, 10, 13 };
        Files.write(file.toPath(), original);

        StreamResource resource = DemoUI.getStreamResource(file, "sample.bin", "application/octet-stream");
        assertEquals("sample.bin", resource.getFilename());
        assertEquals("application/octet-stream", resource.getMIMEType());
        try (InputStream first = resource.getStreamSource().getStream()) {
            Files.write(file.toPath(), replacement);
            assertArrayEquals(original, readAll(first));
        }
        assertArrayEquals(replacement, readAll(resource.getStreamSource().getStream()));
    }

    @Test
    public void missingFileAndDirectoryReturnNull() throws Exception {
        File missing = new File(temporaryFolder.getRoot(), "missing");
        assertNull(DemoUI.reteriveByteArrayInputStream(missing));
        assertNull(DemoUI.reteriveByteArrayInputStream(temporaryFolder.getRoot()));
    }

    private static byte[] readAll(InputStream input) throws Exception {
        assertNotNull(input);
        try (InputStream stream = input; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int count;
            while ((count = stream.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            return output.toByteArray();
        }
    }
}
