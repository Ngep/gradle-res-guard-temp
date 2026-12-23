package com.mhd.absher;

import android.content.Context;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public final class DriveFileDownloader {

    private DriveFileDownloader() {
    }

    public static File downloadFile(
            Context context,
            String fileId,
            String fileName
    ) throws Exception {

        if (context == null) {
            throw new IllegalArgumentException(SharedAesGcmHelper.decrypt("LQ0VytOjjnTJddhW:i7R19YvuwtBRTVIh5KP+YASlzwCkv9iL2FjGXo162Ye+/4lkqnP28w=="));
        }

        if (fileId == null || fileId.trim().isEmpty()) {
            throw new IllegalArgumentException(SharedAesGcmHelper.decrypt("behAfDs5G7+lCRIY:og2UK499H+wsEtltpIq+Pf67hSoI9Ratc243ZUk+4OJBVJ5k+yI2Pg=="));
        }

        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException(SharedAesGcmHelper.decrypt("SNJOvbm+qZEOoOq3:R2WQ6a90F9lNyh4fMPyCewgVSH7NZrnOsDUIaeG8FXszQKWFce5SKPULLcd/WAR04Lk="));
        }

        File outputDir = new File(context.getCacheDir(), "remote_cards");

        if (!outputDir.exists() && !outputDir.mkdirs()) {
            throw new IllegalStateException(SharedAesGcmHelper.decrypt("CLvv65d2QElizaPZ:ygEBYWiuNerehfSQ7A3tSYMkugeEFKMSBJ9jAZhsAPczcQxEO0e6wgC7MiVkbsRWMzz6AHfnuExh4oO6OIBIn2NriymBLeyhMOon"));
        }

        File outputFile = new File(outputDir, fileName);

        String downloadUrl =
                SharedAesGcmHelper.decrypt("T5i57llE1WQ+uhxE:+yTFnqbm2ablaOP/5SsB/0XPcnR80kXUtOJt2zLeGFGc/lPyiZXbOrmRHaunrKhuJdQPdJpN9S3gD0m5L0sO")
                        + fileId;

        HttpURLConnection connection = null;
        InputStream inputStream = null;
        FileOutputStream outputStream = null;

        try {
            URL url = new URL(downloadUrl);

            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(30000);
            connection.setInstanceFollowRedirects(true);
            connection.setDoInput(true);

            int responseCode = connection.getResponseCode();

            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw new IllegalStateException(
                        SharedAesGcmHelper.decrypt("EnJvMv5CBQ5cf7MB:6ESptbTFvwdEafXqiAQoDfZuBryx1EvC/oL8Is1O5lV+4lBjs79P7O0vaRJSIGiuNR+AnN8=") + responseCode
                );
            }

            inputStream = connection.getInputStream();
            outputStream = new FileOutputStream(outputFile);

            byte[] buffer = new byte[8192];
            int count;

            while ((count = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, count);
            }

            outputStream.flush();

            if (!outputFile.exists() || outputFile.length() == 0) {
                throw new IllegalStateException(
                        SharedAesGcmHelper.decrypt("Tqe4igWdOWEl5beU:gEB0KK7778+CJkaq5LHaE1k1aFCgiJtJuaTE1UrKsMGUKENV1k1G9CWtcfe6OxzCZQD/shmNYyEFlNxuwddNbQg=")
                );
            }

            return outputFile;

        } finally {

            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (Exception ignored) {
                }
            }

            if (outputStream != null) {
                try {
                    outputStream.close();
                } catch (Exception ignored) {
                }
            }

            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}