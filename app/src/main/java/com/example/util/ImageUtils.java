package com.example.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.widget.ImageView;

import com.example.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.NumberFormat;
import java.util.Locale;

public class ImageUtils {

    public static String saveImageFromUri(Context context, Uri uri) {
        if (context == null || uri == null) {
            return "";
        }
        try {
            File photoDir = new File(context.getFilesDir(), "student_photos");
            if (!photoDir.exists()) {
                photoDir.mkdirs();
            }

            String filename = "student_" + System.currentTimeMillis() + ".jpg";
            File destFile = new File(photoDir, filename);

            InputStream in = context.getContentResolver().openInputStream(uri);
            if (in == null) return "";

            Bitmap bitmap = BitmapFactory.decodeStream(in);
            in.close();

            if (bitmap == null) return "";

            int maxDim = 1024;
            if (bitmap.getWidth() > maxDim || bitmap.getHeight() > maxDim) {
                float ratio = Math.min((float) maxDim / bitmap.getWidth(), (float) maxDim / bitmap.getHeight());
                int width = Math.round(ratio * bitmap.getWidth());
                int height = Math.round(ratio * bitmap.getHeight());
                bitmap = Bitmap.createScaledBitmap(bitmap, width, height, true);
            }

            FileOutputStream out = new FileOutputStream(destFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out);
            out.flush();
            out.close();

            return destFile.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    public static String saveBitmap(Context context, Bitmap bitmap) {
        if (context == null || bitmap == null) {
            return "";
        }
        try {
            File photoDir = new File(context.getFilesDir(), "student_photos");
            if (!photoDir.exists()) {
                photoDir.mkdirs();
            }

            String filename = "student_" + System.currentTimeMillis() + ".jpg";
            File destFile = new File(photoDir, filename);

            FileOutputStream out = new FileOutputStream(destFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out);
            out.flush();
            out.close();

            return destFile.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    public static Bitmap loadScaledBitmap(String photoPath, int reqWidth, int reqHeight) {
        if (photoPath == null || photoPath.trim().isEmpty()) {
            return null;
        }
        try {
            File file = new File(photoPath);
            if (!file.exists()) return null;

            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(photoPath, options);

            int inSampleSize = 1;
            if (options.outHeight > reqHeight || options.outWidth > reqWidth) {
                final int halfHeight = options.outHeight / 2;
                final int halfWidth = options.outWidth / 2;
                while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                    inSampleSize *= 2;
                }
            }

            options.inJustDecodeBounds = false;
            options.inSampleSize = inSampleSize;
            return BitmapFactory.decodeFile(photoPath, options);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void loadPhotoIntoImageView(ImageView iv, String photoPath) {
        if (iv == null) return;

        if (photoPath != null && !photoPath.trim().isEmpty()) {
            Bitmap bitmap = loadScaledBitmap(photoPath, 256, 256);
            if (bitmap != null) {
                iv.setImageBitmap(bitmap);
                iv.setPadding(0, 0, 0, 0);
                return;
            }
        }

        // Fallback default avatar icon
        iv.setImageResource(R.drawable.ic_person);
        int pad = (int) (10 * iv.getContext().getResources().getDisplayMetrics().density);
        iv.setPadding(pad, pad, pad, pad);
    }

    public static File createImageFile(Context context) {
        if (context == null) return null;
        File photoDir = new File(context.getFilesDir(), "student_photos");
        if (!photoDir.exists()) {
            photoDir.mkdirs();
        }
        String filename = "capture_" + System.currentTimeMillis() + ".jpg";
        return new File(photoDir, filename);
    }

    public static Uri getUriForFile(Context context, File file) {
        if (context == null || file == null) return null;
        return androidx.core.content.FileProvider.getUriForFile(
                context,
                context.getPackageName() + ".fileprovider",
                file
        );
    }

    public static String formatCurrency(double amount) {
        if (amount == (long) amount) {
            return String.format(Locale.US, "₹%,d", (long) amount);
        } else {
            return String.format(Locale.US, "₹%,.2f", amount);
        }
    }
}
