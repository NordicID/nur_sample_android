package example.nordicid.com.nursampleandroid;

import android.widget.TextView;

import androidx.core.content.ContextCompat;

/**
 * Colors of a status badge: a small rounded text which tells the current state.
 */
public enum Badge {
    NEUTRAL(R.drawable.badge_neutral, R.color.fg_secondary),
    INFO(R.drawable.badge_info, R.color.info_soft_fg),
    SUCCESS(R.drawable.badge_success, R.color.success_soft_fg),
    WARNING(R.drawable.badge_warning, R.color.warning_soft_fg),
    DANGER(R.drawable.badge_danger, R.color.danger_soft_fg);

    private final int mBackground;
    private final int mTextColor;

    Badge(int background, int textColor) {
        mBackground = background;
        mTextColor = textColor;
    }

    /**
     * Show text on the view using colors of this badge. Call from the UI thread.
     */
    public void show(TextView view, String text) {
        view.setBackgroundResource(mBackground);
        view.setTextColor(ContextCompat.getColor(view.getContext(), mTextColor));
        view.setText(text);
    }
}
