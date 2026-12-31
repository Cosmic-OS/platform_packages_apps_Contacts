package com.android.contacts.widget;

import android.content.Context;
import android.graphics.Outline;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;

import com.android.contacts.lettertiles.LetterTileDrawable;

/** The large photo of a person. It is round, as is the planet of somebody without a photo. */
public class QuickContactImageView extends ImageView {

    private boolean mIsBusiness;

    public QuickContactImageView(Context context) {
        this(context, null);
    }

    public QuickContactImageView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public QuickContactImageView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setClipToOutline(true);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setOval(0, 0, view.getWidth(), view.getHeight());
            }
        });
    }

    public void setIsBusiness(boolean isBusiness) {
        mIsBusiness = isBusiness;
    }

    @Override
    public void setImageDrawable(Drawable drawable) {
        if (drawable instanceof LetterTileDrawable) {
            final LetterTileDrawable tile = (LetterTileDrawable) drawable;
            tile.setIsCircular(true);
            if (mIsBusiness) {
                tile.setContactType(LetterTileDrawable.TYPE_BUSINESS);
            }
        }
        super.setImageDrawable(drawable);
    }
}
