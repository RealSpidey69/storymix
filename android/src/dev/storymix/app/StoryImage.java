package dev.storymix.app;

import android.graphics.*;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;

final class StoryImage {
    static final int EXPOSURE = 1, COLOR = 2, CAPTION = 4;
    final Bitmap bitmap;
    final float light, warmth;

    StoryImage(Bitmap bitmap) {
        this.bitmap = bitmap;
        Bitmap small = Bitmap.createScaledBitmap(bitmap, 24, 24, true);
        float l = 0, w = 0;
        for (int y = 0; y < 24; y++) for (int x = 0; x < 24; x++) {
            int pixel = small.getPixel(x, y);
            l += .2126f * Color.red(pixel) + .7152f * Color.green(pixel) + .0722f * Color.blue(pixel);
            w += Color.red(pixel) - Color.blue(pixel);
        }
        if (small != bitmap) small.recycle();
        light = l / (24 * 24 * 255);
        warmth = w / (24 * 24 * 255);
    }

    float exposure(String mood) {
        return Math.max(-40, Math.min(48, ((mood.equals("Hype") ? .60f : .54f) - light) * 140));
    }

    float tint(String mood) {
        if (mood.equals("Romantic") || mood.equals("Nostalgic")) return warmth > .18f ? 9 : 20;
        return mood.equals("Chill") ? -14 : 0;
    }

    String colorLabel(String mood) {
        return tint(mood) == 0 ? "Richer color" : tint(mood) > 0 ? "Warmer color" : "Cooler color";
    }

    void draw(Canvas target, int width, int height, String mood, int edits, String caption, float intensity, int zoom, int pan, int placement) {
        target.save();
        target.scale(width / 1080f, height / 1920f);
        float scale = Math.max(1080f / bitmap.getWidth(), 1920f / bitmap.getHeight()) * zoom / 100f;
        float w = bitmap.getWidth() * scale, h = bitmap.getHeight() * scale;
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        float tint = (edits & COLOR) != 0 ? tint(mood) * intensity : 0;
        float e = (edits & EXPOSURE) != 0 ? exposure(mood) * intensity : 0;
        ColorMatrix matrix = new ColorMatrix();
        if ((edits & COLOR) != 0 && tint == 0) matrix.setSaturation(1 + .26f * intensity);
        matrix.postConcat(new ColorMatrix(new float[]{
            1,0,0,0,e+tint, 0,1,0,0,e, 0,0,1,0,e-tint, 0,0,0,1,0
        }));
        paint.setColorFilter(new ColorMatrixColorFilter(matrix));
        target.drawColor(Color.BLACK);
        float left = (1080 - w) / 2f;
        float top = (1920 - h) * pan / 100f;
        target.drawBitmap(bitmap, null, new RectF(left,top,left+w,top+h), paint);
        if ((edits & CAPTION) != 0 && !caption.isEmpty()) {
            TextPaint text = new TextPaint(Paint.ANTI_ALIAS_FLAG);
            text.setTextSize(60);
            text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            text.setColor(Color.WHITE);
            StaticLayout layout = StaticLayout.Builder.obtain(caption, 0, caption.length(), text, 860)
                .setAlignment(Layout.Alignment.ALIGN_CENTER).build();
            paint.setColorFilter(null);
            paint.setColor(0xb5192033);
            float y = placement == 0 ? 250 : placement == 1 ? (1920 - layout.getHeight()) / 2f : 1450;
            target.drawRoundRect(70, y, 1010, y + 60 + layout.getHeight(), 26, 26, paint);
            target.translate(110,y + 30);
            layout.draw(target);
        }
        target.restore();
    }

    Bitmap render(String mood, int edits, String caption, float intensity, int zoom, int pan, int placement) {
        Bitmap result = Bitmap.createBitmap(1080,1920,Bitmap.Config.ARGB_8888);
        draw(new Canvas(result),1080,1920,mood,edits,caption,intensity,zoom,pan,placement);
        return result;
    }
}
