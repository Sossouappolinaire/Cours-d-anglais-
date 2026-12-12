package com.sossou.anglais;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

public class Flow extends ViewGroup {
    public Flow(Context c) {
        super(c);
    }

    @Override
    protected void onMeasure(int wSpec, int hSpec) {
        int maxW = MeasureSpec.getSize(wSpec);
        int x = 0, y = 0, rowH = 0;
        for (int i = 0; i < getChildCount(); i++) {
            View ch = getChildAt(i);
            ch.measure(MeasureSpec.makeMeasureSpec(maxW, MeasureSpec.AT_MOST),
                    MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            MarginLayoutParams lp = (MarginLayoutParams) ch.getLayoutParams();
            int cw = ch.getMeasuredWidth() + lp.leftMargin + lp.rightMargin;
            int chh = ch.getMeasuredHeight() + lp.topMargin + lp.bottomMargin;
            if (x + cw > maxW && x > 0) {
                x = 0;
                y += rowH;
                rowH = 0;
            }
            x += cw;
            rowH = Math.max(rowH, chh);
        }
        setMeasuredDimension(maxW, y + rowH);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int maxW = r - l;
        int x = 0, y = 0, rowH = 0;
        for (int i = 0; i < getChildCount(); i++) {
            View ch = getChildAt(i);
            MarginLayoutParams lp = (MarginLayoutParams) ch.getLayoutParams();
            int cw = ch.getMeasuredWidth() + lp.leftMargin + lp.rightMargin;
            int chh = ch.getMeasuredHeight() + lp.topMargin + lp.bottomMargin;
            if (x + cw > maxW && x > 0) {
                x = 0;
                y += rowH;
                rowH = 0;
            }
            ch.layout(x + lp.leftMargin, y + lp.topMargin,
                    x + lp.leftMargin + ch.getMeasuredWidth(), y + lp.topMargin + ch.getMeasuredHeight());
            x += cw;
            rowH = Math.max(rowH, chh);
        }
    }

    @Override
    protected boolean checkLayoutParams(ViewGroup.LayoutParams p) {
        return p instanceof MarginLayoutParams;
    }

    @Override
    protected ViewGroup.LayoutParams generateDefaultLayoutParams() {
        return new MarginLayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    @Override
    public ViewGroup.LayoutParams generateLayoutParams(AttributeSet a) {
        return new MarginLayoutParams(getContext(), a);
    }

    @Override
    protected ViewGroup.LayoutParams generateLayoutParams(ViewGroup.LayoutParams p) {
        return new MarginLayoutParams(p);
    }
}
