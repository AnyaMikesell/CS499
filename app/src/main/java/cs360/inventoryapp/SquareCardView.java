package cs360.inventoryapp;

import android.content.Context;
import android.util.AttributeSet;
import com.google.android.material.card.MaterialCardView;

// Method to determine a square view's dimensions using the calculated width
// This method will use the width to set the height
public class SquareCardView extends MaterialCardView {
    public SquareCardView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected void onMeasure(int width, int height) {
        // Force the height to match the calculated width
        // Creates square card with equal widths and heights
        super.onMeasure(width, width);
    }
}
