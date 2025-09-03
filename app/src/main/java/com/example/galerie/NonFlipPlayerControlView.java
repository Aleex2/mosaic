package com.example.galerie;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import com.google.android.exoplayer2.ui.PlayerControlView;

public class NonFlipPlayerControlView extends PlayerControlView {

    public NonFlipPlayerControlView(Context context) {
        super(context);
    }

    public NonFlipPlayerControlView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public NonFlipPlayerControlView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        // Consume the touch event to prevent it from propagating to the parent view
        return true;
    }
}

