package com.jb.ageofclicking;

import android.graphics.Rect;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class StrategySelectSpaceDecoration extends RecyclerView.ItemDecoration {

    private final int numColumns;

    private final int spacing;

    public StrategySelectSpaceDecoration(int spanCount, int spacing) {
        this.numColumns = spanCount;
        this.spacing = spacing;
    }

    @Override
    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view,
                               @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        GridLayoutManager.LayoutParams params = (GridLayoutManager.LayoutParams) view.getLayoutParams();
        int itemColumn = params.getSpanIndex();
        int spanSize = params.getSpanSize();

        outRect.left = itemColumn * spacing / numColumns;
        outRect.right = spacing - (itemColumn + spanSize) * spacing / numColumns;
    }

}
