/*
 * Copyright (C) 2026 Cosmic-OS
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.contacts.cosmic;

import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.android.contacts.R;

/** The page of one person: who it is, what can be done at once, and all that is known below. */
public class PersonPage extends ScrollView {

    /** Starts what a button is for. */
    public interface Starter {
        void start(Intent intent);
    }

    private TextView mName;
    private TextView mPhoneticName;

    public PersonPage(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
        mName = findViewById(R.id.large_title);
        mPhoneticName = findViewById(R.id.phonetic_name);
    }

    public void setTitle(@Nullable String name, boolean isPhoneNumber) {
        mName.setText(name);
        // A number is read from left to right in any language.
        mName.setTextDirection(isPhoneNumber ? TEXT_DIRECTION_LTR : TEXT_DIRECTION_INHERIT);
    }

    public void setPhoneticName(@Nullable String name) {
        mPhoneticName.setText(name);
        mPhoneticName.setVisibility(TextUtils.isEmpty(name) ? GONE : VISIBLE);
    }

    /** What the button with [id] does. Without an [intent] it is not there. */
    public void setAction(int id, @Nullable Intent intent, Starter starter) {
        View button = findViewById(id);
        button.setVisibility(intent == null ? GONE : VISIBLE);
        button.setOnClickListener(intent == null ? null : view -> starter.start(intent));
        ViewGroup row = (ViewGroup) button.getParent();
        boolean isAny = false;
        for (int i = 0; i < row.getChildCount(); i++) {
            isAny |= row.getChildAt(i).getVisibility() == VISIBLE;
        }
        row.setVisibility(isAny ? VISIBLE : GONE);
    }
}
