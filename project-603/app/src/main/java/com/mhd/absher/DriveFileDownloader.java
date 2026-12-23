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
            throw new IllegalArgumentException(SharedAesGcmHelper.decrypt("Context غير صالح."));
        }

        if (fileId == null || fileId.trim().isEmpty()) {
            throw new IllegalArgumentException(SharedAesGcmHelper.decrypt("File ID غير صالح."));
        }

        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException(SharedAesGcmHelper.decrypt("اسم الملف غير صالح."));
        }

        File outputDir = new File(context.getCacheDir(), "remote_cards");

        if (!outputDir.exists() && !outputDir.mkdirs()) {
            throw new IllegalStateException(SharedAesGcmHelper.decrypt("تعذر إنشاء مجلد الملفات المؤقتة."));
        }

        File outputFile = new File(outputDir, fileName);

        String downloadUrl =
                SharedAesGcmHelper.decrypt("https://drive.google.com/uc?export=download&id=")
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
                        SharedAesGcmHelper.decrypt("فشل تحميل الملف. HTTP = ") + responseCode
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
                        SharedAesGcmHelper.decrypt("تم التحميل ولكن الملف فارغ.")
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