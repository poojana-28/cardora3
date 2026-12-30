package com.cardora.flashcards.util;

import android.content.Context;

import androidx.annotation.DrawableRes;

import com.cardora.flashcards.R;

/**
 * Resolves offline cultural illustrations and topic icons consistently across Cardora.
 */
public final class CulturalAssetUtils {

    private CulturalAssetUtils() {
    }

    @DrawableRes
    public static int resolveCulturalDrawable(Context context, String imageResName) {
        if (context == null || imageResName == null || imageResName.trim().isEmpty()) {
            return R.drawable.img_culture_indian;
        }
        int resId = context.getResources().getIdentifier(
                imageResName, "drawable", context.getPackageName());
        return resId != 0 ? resId : R.drawable.img_culture_indian;
    }

    @DrawableRes
    public static int resolveTopicIcon(String topic) {
        if (topic == null) {
            return R.drawable.ic_topic_heritage;
        }
        String lower = topic.toLowerCase();
        if (lower.contains("festival")) {
            return R.drawable.ic_topic_festivals;
        } else if (lower.contains("food") || lower.contains("season")) {
            return R.drawable.ic_topic_food;
        } else if (lower.contains("cloth") || lower.contains("textile")) {
            return R.drawable.ic_topic_clothing;
        } else if (lower.contains("art") || lower.contains("music") || lower.contains("philosophy")) {
            return R.drawable.ic_topic_art;
        }
        return R.drawable.ic_topic_heritage;
    }
}
