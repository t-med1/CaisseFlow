package com.caisseflow.app.ui.common;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.View;
import android.widget.TextView;

public final class AnimationUtils {

    private AnimationUtils() {
    }

    public static void shake(View view) {
        if (view == null) {
            return;
        }
        ObjectAnimator animator = ObjectAnimator.ofFloat(view, "translationX",
                0f, -18f, 18f, -14f, 14f, -8f, 8f, -3f, 3f, 0f);
        animator.setDuration(400);
        animator.start();
    }

    public static void animateCount(TextView textView, int toValue, long durationMs) {
        if (textView == null) {
            return;
        }
        int fromValue = parseCurrentValue(textView);
        if (fromValue == toValue) {
            textView.setText(String.valueOf(toValue));
            return;
        }
        ValueAnimator animator = ValueAnimator.ofInt(fromValue, toValue);
        animator.setDuration(durationMs);
        animator.addUpdateListener(animation -> textView.setText(String.valueOf((int) animation.getAnimatedValue())));
        animator.start();
    }

    private static int parseCurrentValue(TextView textView) {
        try {
            CharSequence current = textView.getText();
            return current == null || current.length() == 0 ? 0 : Integer.parseInt(current.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
