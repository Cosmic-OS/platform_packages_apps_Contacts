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

import android.app.Activity;
import android.app.Application;
import android.content.res.ColorStateList;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.android.contacts.R;
import com.android.contacts.activities.PeopleActivity;
import com.android.contacts.drawer.DrawerFragment;
import com.android.contacts.list.ContactListItemView;
import com.android.contacts.list.PinnedHeaderListView;
import com.android.contacts.preference.ContactsPreferenceActivity;
import com.android.contacts.quickcontact.ExpandingEntryCardView;
import com.android.contacts.quickcontact.QuickContactActivity;

import app.cosmic.glass.GlassKind;
import app.cosmic.pages.AppLook;
import app.cosmic.pages.CosmicPages;
import app.cosmic.pages.Dresser;
import app.cosmic.pages.PageBook;
import app.cosmic.pages.RowPanes;
import app.cosmic.pages.Rows;

/** The contacts in the theme of the phone: people stand on glass, one card for each letter. */
@SuppressWarnings("deprecation")
public final class ContactsLook implements PageBook {

    /** How far cards keep from the sides of the screen, in dp. */
    private static final int EDGE = 12;

    private static final int[] ACTIONS = {R.id.person_call, R.id.person_message,
            R.id.person_video, R.id.person_mail};
    private static final int[] CARDS = {R.id.no_contact_data_card, R.id.communication_card,
            R.id.about_card};

    private static final int[] EMPTY = {R.id.empty_home_image, R.id.empty_account_image,
            R.id.empty_group_image, R.id.empty_image};

    private ContactsLook() {}

    public static void install(Application app) {
        CosmicPages.install(app, new ContactsLook());
    }

    @Override
    public boolean dress(@NonNull Activity activity, @Nullable Fragment fragment,
            @NonNull View view, @NonNull Dresser dresser) {
        if (fragment != null) {
            return false;
        }
        if (activity instanceof PeopleActivity) {
            people(activity, dresser);
        } else {
            // The bar of some pages is beside their content, not in it.
            dresser.head(activity.getWindow().getDecorView());
            if (activity instanceof QuickContactActivity) {
                person(activity, dresser);
            }
        }
        return true;
    }

    @Override
    public void dressOld(@NonNull Activity activity, @NonNull android.app.Fragment fragment,
            @NonNull View view, @NonNull Dresser dresser) {
        if (fragment instanceof DrawerFragment) {
            AppLook.glass(dresser, view, 30, GlassKind.SHEET);
            return;
        }
        final View card = view.findViewById(R.id.editor_card);
        if (card != null) {
            view.setBackground(null);
            AppLook.glass(dresser, card, 26);
            final ImageView camera = view.findViewById(R.id.photo_icon);
            AppLook.glass(dresser, camera, 22, GlassKind.CHOSEN);
            AppLook.wear(dresser, camera, () -> camera.setImageTintList(
                    ColorStateList.valueOf(AppLook.onAccent(dresser))));
            return;
        }
        for (int id : EMPTY) {
            final ImageView picture = view.findViewById(id);
            if (picture != null) {
                AppLook.planet(dresser, picture);
            }
        }
        final AbsListView list = view.findViewById(android.R.id.list);
        if (list instanceof PinnedHeaderListView) {
            rows((PinnedHeaderListView) list, dresser);
        } else if (list != null) {
            AppLook.sheet(dresser, list, activity instanceof ContactsPreferenceActivity);
        }
    }

    /** The bar with the search, the drawer beside the list, and the button for somebody new. */
    private static void people(Activity activity, Dresser dresser) {
        final View bar = activity.findViewById(R.id.toolbar_frame);
        AppLook.glass(dresser, bar, 28);
        final Toolbar toolbar = activity.findViewById(R.id.toolbar);
        final int ink = AppLook.cardInk(bar);
        toolbar.setTitleTextColor(ink);
        final Drawable more = toolbar.getOverflowIcon();
        if (more != null) {
            more.mutate().setTint(ink);
        }
        ((DrawerLayout) activity.findViewById(R.id.drawer_layout)).setStatusBarBackground(null);

        final View button = activity.findViewById(R.id.floating_action_button_container);
        final ImageButton sign = activity.findViewById(R.id.floating_action_button);
        AppLook.wear(dresser, button, () -> {
            button.setBackgroundTintList(ColorStateList.valueOf(AppLook.accent(dresser)));
            sign.setImageTintList(ColorStateList.valueOf(AppLook.onAccent(dresser)));
        });
    }

    /** One person: the name on the sky, and the rest on glass. */
    private static void person(Activity activity, Dresser dresser) {
        AppLook.title(dresser, activity.findViewById(R.id.large_title), 28);
        final TextView said = activity.findViewById(R.id.phonetic_name);
        AppLook.wear(dresser, said, () -> said.setTextColor(AppLook.muted(dresser)));
        for (int id : ACTIONS) {
            final TextView action = activity.findViewById(id);
            AppLook.glass(dresser, action, 24);
            AppLook.wear(dresser, action, () -> {
                action.setTextColor(AppLook.cardInk(action));
                action.setCompoundDrawableTintList(
                        ColorStateList.valueOf(AppLook.cardAccent(dresser, action)));
            });
        }
        for (int id : CARDS) {
            final ExpandingEntryCardView card = activity.findViewById(id);
            AppLook.glass(dresser, card, 26);
            AppLook.wear(dresser, card, () -> {
                final int accent = AppLook.cardAccent(dresser, card);
                card.setColorAndFilter(accent,
                        new PorterDuffColorFilter(accent, PorterDuff.Mode.SRC_ATOP));
            });
        }
    }

    private static void rows(PinnedHeaderListView list, Dresser dresser) {
        final float density = list.getResources().getDisplayMetrics().density;
        list.setBackground(null);
        list.setDivider(null);
        list.setPanes(new RowPanes(list, dresser, new People(), (int) (EDGE * density)));
        list.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
            @Override
            public void onChildViewAdded(View parent, View row) {
                ink(row, dresser);
            }

            @Override
            public void onChildViewRemoved(View parent, View row) {}
        });
        AppLook.wear(dresser, list, () -> {
            for (int i = 0; i < list.getChildCount(); i++) {
                ink(list.getChildAt(i), dresser);
            }
        });
    }

    /** Headings between the people stand on the sky, and have its ink. */
    private static void ink(View row, Dresser dresser) {
        if (row instanceof ContactListItemView) {
            return;
        }
        if (row instanceof TextView) {
            ((TextView) row).setTextColor(AppLook.muted(dresser));
        } else if (row instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) row).getChildCount(); i++) {
                ink(((ViewGroup) row).getChildAt(i), dresser);
            }
        }
    }

    /** Everybody whose name begins with the same letter stands on one card. */
    private static final class People implements Rows {
        @Override
        public View cardOf(@NonNull View row) {
            return row instanceof ContactListItemView ? row : null;
        }

        @Override
        public boolean begins(@NonNull View row) {
            return ((ContactListItemView) row).isFirstOfSection();
        }

        @Override
        public View textOf(@NonNull View row) {
            return ((ContactListItemView) row).getNameTextView();
        }
    }
}
