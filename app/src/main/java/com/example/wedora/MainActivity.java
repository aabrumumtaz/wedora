package com.example.wedora;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_CELEBRATION_EVENT = "selected_celebration_event";

    private static final String PREFS_CHECKLIST = "wedora_offline_checklist";
    private static final String KEY_TASKS_JSON = "tasks_list_json";

    private static final String PREFS_OFFLINE_BUDGET = "wedora_offline_budget";
    private static final String KEY_TOTAL_BUDGET = "total_budget_pkr";
    private static final String KEY_EXPENSES_JSON = "expenses_list_json";

    private static final String PREFS_OFFLINE_VENDORS = "wedora_offline_vendors";
    private static final String KEY_VENDORS_JSON = "vendors_list_json";

    private static final String COLOR_MAROON = "#5A1220";
    private static final String COLOR_DEEP_GOLD = "#8A5D12";
    private static final String COLOR_GOLD = "#C6973F";
    private static final String COLOR_MUTED = "#6E5C5F";
    private static final String COLOR_SOFT_CREAM = "#F7EFE2";

    /** Ek module row. targetActivity == null ka matlab hai ke yeh sirf section label hai. */
    private static class ModuleStepItem {
        final int iconResId;
        final String title;
        final String subtitle;
        final Class<?> targetActivity;

        ModuleStepItem(int iconResId, String title, String subtitle, Class<?> targetActivity) {
            this.iconResId = iconResId;
            this.title = title;
            this.subtitle = subtitle;
            this.targetActivity = targetActivity;
        }

        static ModuleStepItem section(String title) {
            return new ModuleStepItem(0, title, "", null);
        }
    }

    // ---------- Home header views ----------
    private TextView tvWelcomeUser, tvHeroDaysBig, tvDashboardCountdown, tvCountdownRingPct;
    private TextView tvStatTasksValue, tvStatBudgetValue, tvStatGuestsValue, tvStatVendorsValue;
    private ProgressBar cpiCountdownRing, pbStatTasks, pbStatBudget, pbStatGuests, pbStatVendors;

    // ---------- Tab header ----------
    private TextView tvStepHeader, tvStepSubtitle;
    private View tabHeaderGoldDivider;

    // ---------- Home rich sections ----------
    private TextView tvNextUpTitle, tvNextUpSub;
    private MaterialCardView cardNextUp;
    private MaterialButton btnQuickAddGuest, btnQuickAddExpense, btnQuickAddTask;
    private LinearLayout eventsCarouselRow, vendorsCarouselRow, homeRichSectionsContainer;

    // ---------- Misc ----------
    private MaterialButton btnLogout;
    private MaterialCardView boxSlot1, boxSlot2, boxSlot3, boxSlot4;
    private LinearLayout extraTabModulesContainer;
    private BottomNavigationView bottomNavWedora;

    private final List<View> homeOnlyHeaderViews = new ArrayList<>();

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private final List<ModuleStepItem> homeTabItems = new ArrayList<>();
    private final List<ModuleStepItem> planTabItems = new ArrayList<>();
    private final List<ModuleStepItem> discoverTabItems = new ArrayList<>();
    private final List<ModuleStepItem> lookbookTabItems = new ArrayList<>();

    private int activeTabId = R.id.nav_home;

    private int vendorsConfirmedCount = 0;
    private int vendorsTotalCount = 0;
    private int guestsAcceptedCount = 0;
    private int guestsTotalCount = 0;
    private int tasksDoneCount = 0;
    private int tasksTotalCount = 0;
    private String firstPendingTaskTitle = null;
    private double totalBudget = 0.0;
    private double totalExpenses = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tvWelcomeUser = findViewById(R.id.tvWelcomeUser);
        tvHeroDaysBig = findViewById(R.id.tvHeroDaysBig);
        tvDashboardCountdown = findViewById(R.id.tvDashboardCountdown);
        tvCountdownRingPct = findViewById(R.id.tvCountdownRingPct);
        cpiCountdownRing = findViewById(R.id.cpiCountdownRing);

        tvStatTasksValue = findViewById(R.id.tvStatTasksValue);
        tvStatBudgetValue = findViewById(R.id.tvStatBudgetValue);
        tvStatGuestsValue = findViewById(R.id.tvStatGuestsValue);
        tvStatVendorsValue = findViewById(R.id.tvStatVendorsValue);

        pbStatTasks = findViewById(R.id.pbStatTasks);
        pbStatBudget = findViewById(R.id.pbStatBudget);
        pbStatGuests = findViewById(R.id.pbStatGuests);
        pbStatVendors = findViewById(R.id.pbStatVendors);

        btnLogout = findViewById(R.id.btnLogout);
        if (btnLogout != null) {
            btnLogout.setVisibility(View.GONE);
        }

        tvStepHeader = findViewById(R.id.tvStepHeader);
        tvStepSubtitle = findViewById(R.id.tvStepSubtitle);
        extraTabModulesContainer = findViewById(R.id.extraTabModulesContainer);
        bottomNavWedora = findViewById(R.id.bottomNavWedora);

        homeRichSectionsContainer = findViewById(R.id.homeRichSectionsContainer);
        cardNextUp = findViewById(R.id.cardNextUp);
        tvNextUpTitle = findViewById(R.id.tvNextUpTitle);
        tvNextUpSub = findViewById(R.id.tvNextUpSub);
        btnQuickAddGuest = findViewById(R.id.btnQuickAddGuest);
        btnQuickAddExpense = findViewById(R.id.btnQuickAddExpense);
        btnQuickAddTask = findViewById(R.id.btnQuickAddTask);
        eventsCarouselRow = findViewById(R.id.eventsCarouselRow);
        vendorsCarouselRow = findViewById(R.id.vendorsCarouselRow);

        boxSlot1 = findViewById(R.id.boxSlot1);
        boxSlot2 = findViewById(R.id.boxSlot2);
        boxSlot3 = findViewById(R.id.boxSlot3);
        boxSlot4 = findViewById(R.id.boxSlot4);

        styleHeroBannerAndHeader();
        collectHomeOnlyHeaderViews();
        setupTabModules();
        setupQuickActions();
        setupStatBoxClicks();
        setupAiModuleTab();
        populateHomeCarousels();
        setupBottomNavigation();
        renderTab(R.id.nav_home);
    }

    // =====================================================================
    //  HERO BANNER ("THE BIG DAY" + REMOVE "0%") & HEADER STYLING
    // =====================================================================

    private void styleHeroBannerAndHeader() {
        hideZeroPercentBadgeAndBar();
        updateHeroLabelToBigDay();

        if (tvStepHeader != null) {
            tvStepHeader.setTypeface(Typeface.SERIF, Typeface.BOLD);
            tvStepHeader.setTextSize(26f);
            tvStepHeader.setTextColor(Color.parseColor(COLOR_MAROON));

            if (tvStepHeader.getParent() instanceof ViewGroup) {
                ViewGroup headerParent = (ViewGroup) tvStepHeader.getParent();

                for (int i = 0; i < headerParent.getChildCount(); i++) {
                    View child = headerParent.getChildAt(i);
                    if (child != tvStepHeader && child != tvStepSubtitle && child != btnLogout) {
                        if (child.getBackground() instanceof ColorDrawable) {
                            int bgColor = ((ColorDrawable) child.getBackground()).getColor();
                            if (bgColor == Color.parseColor(COLOR_MAROON)) {
                                child.setVisibility(View.GONE);
                            }
                        }
                    }
                }

                if (tabHeaderGoldDivider == null) {
                    tabHeaderGoldDivider = new View(this);
                    LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1)));
                    divLp.topMargin = dp(8);
                    divLp.bottomMargin = dp(10);
                    tabHeaderGoldDivider.setLayoutParams(divLp);
                    tabHeaderGoldDivider.setBackgroundColor(Color.parseColor(COLOR_GOLD));

                    int subIdx = headerParent.indexOfChild(tvStepSubtitle);
                    if (subIdx >= 0) {
                        headerParent.addView(tabHeaderGoldDivider, subIdx + 1);
                    } else {
                        headerParent.addView(tabHeaderGoldDivider);
                    }
                }
            }
        }
        if (tvStepSubtitle != null) {
            tvStepSubtitle.setTextSize(13f);
            tvStepSubtitle.setTextColor(Color.parseColor(COLOR_MUTED));
        }
    }

    private void hideZeroPercentBadgeAndBar() {
        if (tvCountdownRingPct != null) {
            tvCountdownRingPct.setVisibility(View.GONE);
            if (tvCountdownRingPct.getParent() instanceof ViewGroup) {
                ViewGroup parent = (ViewGroup) tvCountdownRingPct.getParent();
                if (parent.getChildCount() <= 2 && parent != tvHeroDaysBig.getParent()) {
                    parent.setVisibility(View.GONE);
                }
            }
        }
        if (cpiCountdownRing != null) {
            cpiCountdownRing.setVisibility(View.GONE);
            if (cpiCountdownRing.getParent() instanceof ViewGroup) {
                ViewGroup parent = (ViewGroup) cpiCountdownRing.getParent();
                if (parent.getChildCount() <= 2 && parent != tvHeroDaysBig.getParent()) {
                    parent.setVisibility(View.GONE);
                }
            }
        }
    }

    private void updateHeroLabelToBigDay() {
        if (tvHeroDaysBig != null && tvHeroDaysBig.getParent() instanceof ViewGroup) {
            ViewGroup heroParent = (ViewGroup) tvHeroDaysBig.getParent();
            replaceBigCelebrationTextInTree(heroParent);
        }
        View root = findViewById(android.R.id.content);
        if (root != null) {
            replaceBigCelebrationTextInTree(root);
        }
    }

    private void replaceBigCelebrationTextInTree(View view) {
        if (view instanceof TextView) {
            TextView tv = (TextView) view;
            CharSequence cs = tv.getText();
            if (cs != null && cs.toString().trim().equalsIgnoreCase("THE BIG CELEBRATION")) {
                tv.setText("THE BIG DAY");
            }
        } else if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                replaceBigCelebrationTextInTree(vg.getChildAt(i));
            }
        }
    }

    // =====================================================================
    //  STAT BOXES CLICK NAVIGATION (TASKS, BUDGET, GUESTS, VENDORS) & AI TAB
    // =====================================================================

    private void setupStatBoxClicks() {
        attachStatBoxClick(tvStatTasksValue, pbStatTasks, ChecklistActivity.class);
        attachStatBoxClick(tvStatBudgetValue, pbStatBudget, BudgetActivity.class);
        attachStatBoxClick(tvStatGuestsValue, pbStatGuests, GuestsActivity.class);
        attachStatBoxClick(tvStatVendorsValue, pbStatVendors, VendorsActivity.class);
    }

    private void attachStatBoxClick(View valueView, View progressView, Class<?> targetActivity) {
        View targetCard = findEnclosingStatCard(valueView != null ? valueView : progressView);
        if (targetCard != null) {
            targetCard.setClickable(true);
            targetCard.setFocusable(true);
            targetCard.setOnClickListener(v -> safeStartActivity(targetActivity));
        } else {
            if (valueView != null) {
                valueView.setOnClickListener(v -> safeStartActivity(targetActivity));
            }
            if (progressView != null) {
                progressView.setOnClickListener(v -> safeStartActivity(targetActivity));
            }
        }
    }

    private View findEnclosingStatCard(View child) {
        View cur = child;
        while (cur != null) {
            if (cur instanceof MaterialCardView) {
                return cur;
            }
            if (!(cur.getParent() instanceof View)) {
                break;
            }
            cur = (View) cur.getParent();
        }
        return (child != null && child.getParent() instanceof View) ? (View) child.getParent() : child;
    }

    private void setupAiModuleTab() {
        View anchorView = (tvStatVendorsValue != null) ? tvStatVendorsValue : tvStatBudgetValue;
        View anchorCard = findEnclosingStatCard(anchorView);
        if (anchorCard == null || !(anchorCard.getParent() instanceof ViewGroup)) {
            return;
        }

        ViewGroup statsParent = (ViewGroup) anchorCard.getParent();
        if (statsParent.findViewWithTag("wedora_ai_stat_card") != null) {
            return;
        }

        MaterialCardView aiCard = new MaterialCardView(this);
        aiCard.setTag("wedora_ai_stat_card");
        aiCard.setCardBackgroundColor(Color.WHITE);
        aiCard.setRadius(dp(16));
        aiCard.setCardElevation(3f);
        aiCard.setStrokeColor(Color.parseColor(COLOR_GOLD));
        aiCard.setStrokeWidth(dp(1));
        aiCard.setClickable(true);
        aiCard.setFocusable(true);

        LinearLayout.LayoutParams cardLp;
        if (statsParent instanceof LinearLayout && ((LinearLayout) statsParent).getOrientation() == LinearLayout.HORIZONTAL) {
            cardLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            cardLp.leftMargin = dp(6);
        } else {
            cardLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cardLp.topMargin = dp(10);
        }
        aiCard.setLayoutParams(cardLp);

        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setPadding(dp(12), dp(10), dp(12), dp(10));

        TextView tvLabel = new TextView(this);
        tvLabel.setText("AI TOOLS");
        tvLabel.setTextColor(Color.parseColor(COLOR_DEEP_GOLD));
        tvLabel.setTextSize(11f);
        tvLabel.setTypeface(null, Typeface.BOLD);

        TextView tvVal = new TextView(this);
        tvVal.setText("AI");
        tvVal.setTextColor(Color.parseColor(COLOR_MAROON));
        tvVal.setTextSize(18f);
        tvVal.setTypeface(null, Typeface.BOLD);
        tvVal.setPadding(0, dp(2), 0, 0);

        inner.addView(tvLabel);
        inner.addView(tvVal);
        aiCard.addView(inner);

        aiCard.setOnClickListener(v -> showAiModulesDialog());

        if (statsParent instanceof LinearLayout && ((LinearLayout) statsParent).getOrientation() == LinearLayout.HORIZONTAL) {
            statsParent.addView(aiCard);
        } else if (statsParent.getParent() instanceof ViewGroup) {
            ViewGroup outer = (ViewGroup) statsParent.getParent();
            int idx = outer.indexOfChild(statsParent);
            outer.addView(aiCard, idx >= 0 ? idx + 1 : outer.getChildCount());
        } else {
            statsParent.addView(aiCard);
        }
    }

    private void showAiModulesDialog() {
        final String[] aiTitles = {
                "AI Budget Plan",
                "AI Vendor Match",
                "AI Style Concierge",
                "AI Makeup Match",
                "Full Look AI (Bridal Atelier)",
                "AI Event Layout & Preview"
        };

        final Class<?>[] aiActivities = {
                BudgetActivity.class,
                VendorsActivity.class,
                AiConciergeActivity.class,
                MakeupArtistFinderActivity.class,
                BridalAtelierStudioActivity.class,
                EventDesignerActivity.class
        };

        new AlertDialog.Builder(this)
                .setTitle("AI Modules")
                .setItems(aiTitles, (dialog, which) -> {
                    if (which >= 0 && which < aiActivities.length) {
                        safeStartActivity(aiActivities[which]);
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void collectHomeOnlyHeaderViews() {
        homeOnlyHeaderViews.clear();
        ViewGroup container = (tvStepHeader != null && tvStepHeader.getParent() instanceof ViewGroup)
                ? (ViewGroup) tvStepHeader.getParent() : null;

        View[] candidates = {
                tvWelcomeUser, tvHeroDaysBig, tvDashboardCountdown,
                tvStatTasksValue, tvStatBudgetValue, tvStatGuestsValue,
                tvStatVendorsValue, pbStatTasks, pbStatBudget, pbStatGuests, pbStatVendors
        };

        for (View v : candidates) {
            if (v == null) continue;
            View top = (container != null) ? topLevelChildOf(v, container) : null;
            if (top == null && v.getParent() instanceof View) {
                top = (View) v.getParent();
            }
            if (top != null && top != container && !homeOnlyHeaderViews.contains(top)) {
                homeOnlyHeaderViews.add(top);
            }
        }
    }

    private View topLevelChildOf(View v, ViewGroup container) {
        View cur = v;
        while (cur != null && cur.getParent() != container) {
            if (!(cur.getParent() instanceof View)) return null;
            cur = (View) cur.getParent();
        }
        return cur;
    }

    private void setHomeHeaderVisibility(boolean isHome) {
        int vis = isHome ? View.VISIBLE : View.GONE;
        for (View v : homeOnlyHeaderViews) {
            v.setVisibility(vis);
        }
        View aiCard = findViewById(android.R.id.content).findViewWithTag("wedora_ai_stat_card");
        if (aiCard != null) {
            aiCard.setVisibility(vis);
        }
        if (isHome) {
            hideZeroPercentBadgeAndBar();
            updateHeroLabelToBigDay();
        }
        if (tabHeaderGoldDivider != null) {
            tabHeaderGoldDivider.setVisibility(isHome ? View.GONE : View.VISIBLE);
        }
    }

    // =====================================================================
    //  TAB MODULES
    // =====================================================================

    private void setupTabModules() {
        homeTabItems.clear();

        planTabItems.clear();
        planTabItems.add(ModuleStepItem.section("Basics"));
        planTabItems.add(new ModuleStepItem(android.R.drawable.ic_menu_agenda, "Events & Rasams", "Design Dholki, Mehndi, Barat & Walima", EventDesignerActivity.class));
        planTabItems.add(new ModuleStepItem(android.R.drawable.ic_menu_manage, "Budget & Spend", "Wedding budget & expenses", BudgetActivity.class));
        planTabItems.add(new ModuleStepItem(android.R.drawable.ic_menu_edit, "Bridal Checklist", "To-do tasks & progress", ChecklistActivity.class));
        planTabItems.add(new ModuleStepItem(android.R.drawable.ic_menu_myplaces, "Guest List & RSVP", "Guests & attendance", GuestsActivity.class));
        planTabItems.add(ModuleStepItem.section("Schedule"));
        planTabItems.add(new ModuleStepItem(android.R.drawable.ic_menu_month, "Timeline Calendar", "Dates & event reminders", TimelineCalendarActivity.class));
        planTabItems.add(new ModuleStepItem(android.R.drawable.ic_menu_edit, "Full Event Designer", "Offline preview & AI layout", EventDesignerActivity.class));
        planTabItems.add(new ModuleStepItem(android.R.drawable.ic_menu_sort_by_size, "Event Food Menu", "Catering & dishes by event", EventFoodMenuActivity.class));
        planTabItems.add(ModuleStepItem.section("Reports"));
        planTabItems.add(new ModuleStepItem(android.R.drawable.ic_menu_info_details, "Report Summary", "Export & wedding snapshot", SummaryExportActivity.class));

        discoverTabItems.clear();
        discoverTabItems.add(new ModuleStepItem(android.R.drawable.ic_menu_compass, "Venues & Vendors", "Bookings, details & reviews", VendorsActivity.class));
        discoverTabItems.add(new ModuleStepItem(android.R.drawable.ic_menu_help, "AI Style Concierge", "Palettes & styling notes", AiConciergeActivity.class));
        discoverTabItems.add(new ModuleStepItem(android.R.drawable.ic_media_play, "Songs & Playlist", "Event songs & custom audio", OfflineAudioPlaylistActivity.class));

        lookbookTabItems.clear();
        lookbookTabItems.add(new ModuleStepItem(android.R.drawable.ic_menu_view, "Bridal Atelier Studio", "Dresses, hair, makeup & Full Look AI", BridalAtelierStudioActivity.class));
        lookbookTabItems.add(new ModuleStepItem(android.R.drawable.ic_menu_camera, "AI Makeup Match", "Selfie & look scanner", MakeupArtistFinderActivity.class));
        lookbookTabItems.add(new ModuleStepItem(android.R.drawable.ic_menu_gallery, "Bridal Moodboard", "Couture & decor inspiration", MoodboardActivity.class));
        lookbookTabItems.add(new ModuleStepItem(android.R.drawable.ic_menu_send, "E-Card Generator", "Invitation templates & share", InvitationActivity.class));
    }

    private void setupQuickActions() {
        MaterialButton[] quickButtons = {btnQuickAddGuest, btnQuickAddExpense, btnQuickAddTask};
        for (MaterialButton b : quickButtons) {
            if (b != null) {
                b.setAllCaps(false);
                b.setMaxLines(1);
                b.setEllipsize(TextUtils.TruncateAt.END);
            }
        }
        if (btnQuickAddGuest != null) {
            btnQuickAddGuest.setText("+ Add Guest");
            btnQuickAddGuest.setOnClickListener(v -> safeStartActivity(GuestsActivity.class));
        }
        if (btnQuickAddExpense != null) {
            btnQuickAddExpense.setText("+ Add Expense");
            btnQuickAddExpense.setOnClickListener(v -> safeStartActivity(BudgetActivity.class));
        }
        if (btnQuickAddTask != null) {
            btnQuickAddTask.setText("+ Add Task");
            btnQuickAddTask.setOnClickListener(v -> safeStartActivity(ChecklistActivity.class));
        }
        if (cardNextUp != null) {
            cardNextUp.setOnClickListener(v -> safeStartActivity(ChecklistActivity.class));
        }
    }

    // =====================================================================
    //  HOME CAROUSELS
    // =====================================================================

    private void populateHomeCarousels() {
        if (eventsCarouselRow != null) {
            eventsCarouselRow.removeAllViews();
            String[][] events = {
                    {"Dholki", "Musical evening & family gathering", "img_event_dholki"},
                    {"Mehndi", "Henna, marigolds & festive night", "img_event_mehndi"},
                    {"Barat", "Royal ceremony & procession", "img_event_barat"},
                    {"Walima", "Elegant reception & dinner", "img_event_walima"}
            };
            for (String[] ev : events) {
                eventsCarouselRow.addView(createCelebrationEventCard(
                        ev[0], ev[1], ev[2], android.R.drawable.ic_menu_agenda,
                        Color.parseColor(COLOR_SOFT_CREAM)));
            }
        }

        if (vendorsCarouselRow != null) {
            vendorsCarouselRow.removeAllViews();
            String[][] featured = {
                    {"Royal Marquee & Hall", "Lawn, Marquee & Hall • Details & book", "img_venue_marquee"},
                    {"Atelier Bridal Couture", "Featured Stylist • Custom fittings", "img_bridal_couture"},
                    {"Moodboard Lookbook", "Featured Decor • Palettes & style", "img_moodboard_decor"}
            };
            for (String[] item : featured) {
                Class<?> target = VendorsActivity.class;
                if (item[0].contains("Royal Marquee & Hall")) {
                    target = VenueDetailsActivity.class;
                } else if (item[0].contains("Atelier Bridal")) {
                    target = BridalAtelierStudioActivity.class;
                } else if (item[0].contains("Moodboard")) {
                    target = MoodboardActivity.class;
                }
                vendorsCarouselRow.addView(createVisualCarouselCard(
                        item[0], item[1], item[2], android.R.drawable.ic_menu_gallery,
                        Color.parseColor("#F5E8C7"), target));
            }
        }
    }

    private MaterialCardView createCelebrationEventCard(String eventTitle, String sub, String drawableName,
                                                        int fallbackIconRes, int fallbackBgColor) {
        MaterialCardView card = new MaterialCardView(this);
        card.setCardBackgroundColor(Color.WHITE);
        card.setRadius(dp(18));
        card.setCardElevation(4f);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(205), ViewGroup.LayoutParams.WRAP_CONTENT);
        params.rightMargin = dp(10);
        card.setLayoutParams(params);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        ImageView photoBanner = new ImageView(this);
        photoBanner.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(92)));
        applyImageOrFallback(photoBanner, drawableName, fallbackIconRes, fallbackBgColor);

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setPadding(dp(12), dp(10), dp(12), dp(12));

        TextView tvT = new TextView(this);
        tvT.setText(eventTitle);
        tvT.setTextColor(Color.parseColor(COLOR_MAROON));
        tvT.setTextSize(15f);
        tvT.setTypeface(null, Typeface.BOLD);
        tvT.setSingleLine(true);
        tvT.setEllipsize(TextUtils.TruncateAt.END);

        TextView tvS = new TextView(this);
        tvS.setText(sub);
        tvS.setTextColor(Color.parseColor(COLOR_MUTED));
        tvS.setTextSize(12f);
        tvS.setPadding(0, dp(2), 0, 0);
        tvS.setMinLines(2);
        tvS.setMaxLines(2);
        tvS.setEllipsize(TextUtils.TruncateAt.END);

        textCol.addView(tvT);
        textCol.addView(tvS);

        col.addView(photoBanner);
        col.addView(textCol);
        card.addView(col);
        card.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(MainActivity.this, EventsActivity.class);
                intent.putExtra(EXTRA_CELEBRATION_EVENT, eventTitle);
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "Screen not available yet: EventsActivity", Toast.LENGTH_SHORT).show();
            }
        });
        return card;
    }

    private MaterialCardView createVisualCarouselCard(String title, String sub, String drawableName,
                                                      int fallbackIconRes, int fallbackBgColor, Class<?> target) {
        MaterialCardView card = new MaterialCardView(this);
        card.setCardBackgroundColor(Color.WHITE);
        card.setRadius(dp(18));
        card.setCardElevation(4f);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(205), ViewGroup.LayoutParams.WRAP_CONTENT);
        params.rightMargin = dp(10);
        card.setLayoutParams(params);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        ImageView photoBanner = new ImageView(this);
        photoBanner.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(92)));
        applyImageOrFallback(photoBanner, drawableName, fallbackIconRes, fallbackBgColor);

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setPadding(dp(12), dp(10), dp(12), dp(12));

        TextView tvT = new TextView(this);
        tvT.setText(title);
        tvT.setTextColor(Color.parseColor(COLOR_MAROON));
        tvT.setTextSize(15f);
        tvT.setTypeface(null, Typeface.BOLD);
        tvT.setSingleLine(true);
        tvT.setEllipsize(TextUtils.TruncateAt.END);

        TextView tvS = new TextView(this);
        tvS.setText(sub);
        tvS.setTextColor(Color.parseColor(COLOR_MUTED));
        tvS.setTextSize(12f);
        tvS.setPadding(0, dp(2), 0, 0);
        tvS.setMinLines(2);
        tvS.setMaxLines(2);
        tvS.setEllipsize(TextUtils.TruncateAt.END);

        textCol.addView(tvT);
        textCol.addView(tvS);

        col.addView(photoBanner);
        col.addView(textCol);
        card.addView(col);
        card.setOnClickListener(v -> safeStartActivity(target));
        return card;
    }

    private void applyImageOrFallback(ImageView imageView, String drawableName, int fallbackIconRes, int fallbackBgColor) {
        if (imageView == null) return;
        int resId = getResources().getIdentifier(drawableName, "drawable", getPackageName());
        if (resId != 0) {
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imageView.clearColorFilter();
            imageView.setBackgroundColor(Color.TRANSPARENT);
            imageView.setImageResource(resId);
        } else {
            imageView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            imageView.setBackgroundColor(fallbackBgColor);
            imageView.setImageResource(fallbackIconRes);
            imageView.setColorFilter(Color.parseColor(COLOR_MAROON));
        }
    }

    // =====================================================================
    //  NAVIGATION + TAB RENDER
    // =====================================================================

    private void setupBottomNavigation() {
        if (bottomNavWedora == null) return;
        bottomNavWedora.setSelectedItemId(R.id.nav_home);
        bottomNavWedora.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_profile) {
                safeStartActivity(ProfileActivity.class);
                return true;
            }
            activeTabId = id;
            renderTab(id);
            return true;
        });
    }

    private void renderTab(int tabId) {
        boolean isHome = (tabId != R.id.nav_plan && tabId != R.id.nav_discover && tabId != R.id.nav_lookbook);
        setHomeHeaderVisibility(isHome);

        MaterialCardView[] oldSlots = {boxSlot1, boxSlot2, boxSlot3, boxSlot4};
        for (MaterialCardView c : oldSlots) {
            if (c != null) c.setVisibility(View.GONE);
        }

        int headerVis = isHome ? View.GONE : View.VISIBLE;
        if (tvStepHeader != null) tvStepHeader.setVisibility(headerVis);
        if (tvStepSubtitle != null) tvStepSubtitle.setVisibility(headerVis);
        if (homeRichSectionsContainer != null) {
            homeRichSectionsContainer.setVisibility(isHome ? View.VISIBLE : View.GONE);
        }

        List<ModuleStepItem> currentList = homeTabItems;
        if (tabId == R.id.nav_plan) {
            if (tvStepHeader != null) tvStepHeader.setText("Plan");
            if (tvStepSubtitle != null) tvStepSubtitle.setText("Everything for your wedding, in one place");
            currentList = planTabItems;
        } else if (tabId == R.id.nav_discover) {
            if (tvStepHeader != null) tvStepHeader.setText("Discover");
            if (tvStepSubtitle != null) tvStepSubtitle.setText("Venues, vendors & songs");
            currentList = discoverTabItems;
        } else if (tabId == R.id.nav_lookbook) {
            if (tvStepHeader != null) tvStepHeader.setText("Lookbook");
            if (tvStepSubtitle != null) tvStepSubtitle.setText("Bridal studio, makeup match & moodboard");
            currentList = lookbookTabItems;
        }

        if (extraTabModulesContainer == null) return;
        extraTabModulesContainer.removeAllViews();

        for (ModuleStepItem item : currentList) {
            if (item.targetActivity == null) {
                extraTabModulesContainer.addView(createSectionLabel(item.title));
                continue;
            }
            extraTabModulesContainer.addView(createModuleRow(item));
        }
    }

    private TextView createSectionLabel(String text) {
        TextView label = new TextView(this);
        label.setText(text.toUpperCase(Locale.getDefault()));
        label.setTextColor(Color.parseColor(COLOR_DEEP_GOLD));
        label.setTextSize(12f);
        label.setTypeface(null, Typeface.BOLD);
        label.setLetterSpacing(0.1f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(14);
        lp.bottomMargin = dp(8);
        label.setLayoutParams(lp);
        return label;
    }

    private MaterialCardView createModuleRow(ModuleStepItem item) {
        MaterialCardView rowCard = new MaterialCardView(this);
        rowCard.setCardBackgroundColor(Color.WHITE);
        rowCard.setRadius(dp(18));
        rowCard.setCardElevation(4f);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(10);
        rowCard.setLayoutParams(params);

        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.HORIZONTAL);
        inner.setGravity(Gravity.CENTER_VERTICAL);
        inner.setPadding(dp(14), dp(12), dp(14), dp(12));

        ImageView rowIcon = new ImageView(this);
        rowIcon.setLayoutParams(new LinearLayout.LayoutParams(dp(24), dp(24)));
        rowIcon.setImageResource(item.iconResId);
        rowIcon.setColorFilter(Color.parseColor(COLOR_MAROON));

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setPadding(dp(12), 0, 0, 0);

        TextView tTitle = new TextView(this);
        tTitle.setText(item.title);
        tTitle.setTextColor(Color.parseColor(COLOR_MAROON));
        tTitle.setTextSize(15f);
        tTitle.setTypeface(null, Typeface.BOLD);

        TextView tSub = new TextView(this);
        tSub.setText(item.subtitle);
        tSub.setTextColor(Color.parseColor(COLOR_MUTED));
        tSub.setTextSize(12f);

        textCol.addView(tTitle);
        textCol.addView(tSub);
        inner.addView(rowIcon);
        inner.addView(textCol);
        rowCard.addView(inner);
        rowCard.setOnClickListener(v -> triggerPopAndOpen(rowCard, item.targetActivity));
        return rowCard;
    }

    private void triggerPopAndOpen(MaterialCardView card, Class<?> targetActivity) {
        card.setCardBackgroundColor(Color.parseColor("#FFF4DE"));
        card.setCardElevation(10f);

        ObjectAnimator scaleUpX = ObjectAnimator.ofFloat(card, "scaleX", 1f, 1.03f);
        ObjectAnimator scaleUpY = ObjectAnimator.ofFloat(card, "scaleY", 1f, 1.03f);
        scaleUpX.setDuration(100);
        scaleUpY.setDuration(100);

        AnimatorSet popUp = new AnimatorSet();
        popUp.playTogether(scaleUpX, scaleUpY);
        popUp.start();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            card.setScaleX(1f);
            card.setScaleY(1f);
            card.setCardBackgroundColor(Color.WHITE);
            card.setCardElevation(4f);
            safeStartActivity(targetActivity);
        }, 120);
    }

    private void safeStartActivity(Class<?> targetActivity) {
        if (targetActivity == null) return;
        try {
            startActivity(new Intent(MainActivity.this, targetActivity));
        } catch (Exception e) {
            Toast.makeText(this, "Screen not available yet: " + targetActivity.getSimpleName(), Toast.LENGTH_SHORT).show();
        }
    }

    @SuppressWarnings("unused")
    private void confirmAndLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Log Out", (dialog, which) -> {
                    mAuth.signOut();
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bottomNavWedora != null && bottomNavWedora.getSelectedItemId() == R.id.nav_profile) {
            bottomNavWedora.setSelectedItemId(activeTabId);
        }
        renderTab(activeTabId);
        loadExactLocalChecklistAndBudget();
        loadLocalVendorsCount();
        updateTasksStatUi();
        updateBudgetStatUi();
        loadUserProfileAndProgress();
    }

    // =====================================================================
    //  EXACT SHAREDPREFERENCES READER (CHECKLIST + BUDGET + VENDORS)
    // =====================================================================

    private void loadExactLocalChecklistAndBudget() {
        tasksTotalCount = 0;
        tasksDoneCount = 0;
        firstPendingTaskTitle = null;
        totalBudget = 0.0;
        totalExpenses = 0.0;

        try {
            SharedPreferences checklistPrefs = getSharedPreferences(PREFS_CHECKLIST, MODE_PRIVATE);
            JSONArray tasksArr = new JSONArray(checklistPrefs.getString(KEY_TASKS_JSON, "[]"));
            tasksTotalCount = tasksArr.length();
            for (int i = 0; i < tasksArr.length(); i++) {
                JSONObject obj = tasksArr.optJSONObject(i);
                if (obj == null) continue;
                boolean done = obj.optBoolean("completed", false);
                if (done) {
                    tasksDoneCount++;
                } else if (firstPendingTaskTitle == null) {
                    String t = obj.optString("taskTitle", obj.optString("title", "")).trim();
                    if (!t.isEmpty()) firstPendingTaskTitle = t;
                }
            }
        } catch (Exception ignored) {
        }

        try {
            SharedPreferences budgetPrefs = getSharedPreferences(PREFS_OFFLINE_BUDGET, MODE_PRIVATE);
            totalBudget = Math.max(0L, budgetPrefs.getLong(KEY_TOTAL_BUDGET, 0L));
            JSONArray expArr = new JSONArray(budgetPrefs.getString(KEY_EXPENSES_JSON, "[]"));
            double sum = 0.0;
            for (int i = 0; i < expArr.length(); i++) {
                JSONObject obj = expArr.optJSONObject(i);
                if (obj == null) continue;
                sum += Math.max(0.0, obj.optDouble("amount", 0.0));
            }
            totalExpenses = sum;
        } catch (Exception ignored) {
        }
    }

    private void loadLocalVendorsCount() {
        try {
            SharedPreferences vendorPrefs = getSharedPreferences(PREFS_OFFLINE_VENDORS, MODE_PRIVATE);
            JSONArray arr = new JSONArray(vendorPrefs.getString(KEY_VENDORS_JSON, "[]"));
            vendorsTotalCount = arr.length();
            vendorsConfirmedCount = 0;
            int shortlistedCount = 0;

            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj == null) continue;
                String status = obj.optString("bookingStatus", obj.optString("status", "Shortlisted"));
                if ("Booked".equalsIgnoreCase(status) || "Confirmed".equalsIgnoreCase(status)) {
                    vendorsConfirmedCount++;
                } else if ("Shortlisted".equalsIgnoreCase(status)) {
                    shortlistedCount++;
                }
            }

            int shownCount = vendorsConfirmedCount > 0 ? vendorsConfirmedCount : shortlistedCount;
            if (tvStatVendorsValue != null) {
                tvStatVendorsValue.setText(shownCount + "/" + vendorsTotalCount);
            }
            if (pbStatVendors != null) {
                int pct = vendorsTotalCount > 0 ? (shownCount * 100) / vendorsTotalCount : 0;
                pbStatVendors.setProgress(pct);
            }
        } catch (Exception ignored) {
        }
    }

    private void updateTasksStatUi() {
        if (tvStatTasksValue != null) {
            tvStatTasksValue.setText(tasksDoneCount + "/" + tasksTotalCount);
        }
        if (pbStatTasks != null) {
            int pct = tasksTotalCount > 0 ? (tasksDoneCount * 100) / tasksTotalCount : 0;
            pbStatTasks.setProgress(pct);
        }
        if (tvNextUpTitle != null) {
            tvNextUpTitle.setText(firstPendingTaskTitle != null ? firstPendingTaskTitle : "Complete Next Bridal Task");
        }
        if (tvNextUpSub != null) {
            int pending = Math.max(0, tasksTotalCount - tasksDoneCount);
            tvNextUpSub.setText(tasksDoneCount + "/" + tasksTotalCount + " done (" + pending + " pending) • Tap to manage");
        }
    }

    // =====================================================================
    //  DATE HELPERS
    // =====================================================================

    private Date parseWeddingDateSmart(String rawInput) {
        if (rawInput == null) return null;
        String cleaned = rawInput.trim();
        if (cleaned.isEmpty()) return null;

        String[] parts = cleaned.split("[/\\-.]");
        if (parts.length == 3) {
            try {
                int day = Integer.parseInt(parts[0].trim());
                int month = Integer.parseInt(parts[1].trim());
                int year = Integer.parseInt(parts[2].trim());

                if (parts[2].trim().length() <= 2) {
                    year = 2000 + year;
                }

                if (month < 1 || month > 12 || day < 1 || day > 31) {
                    return null;
                }

                Calendar cal = Calendar.getInstance();
                cal.setLenient(false);
                cal.set(Calendar.YEAR, year);
                cal.set(Calendar.MONTH, month - 1);
                cal.set(Calendar.DAY_OF_MONTH, day);
                cal.set(Calendar.HOUR_OF_DAY, 0);
                cal.set(Calendar.MINUTE, 0);
                cal.set(Calendar.SECOND, 0);
                cal.set(Calendar.MILLISECOND, 0);
                return cal.getTime();
            } catch (Exception ignored) {
                return null;
            }
        }

        String[] fallbackPatterns = {"dd/MM/yyyy", "dd-MM-yyyy", "yyyy-MM-dd"};
        for (String pattern : fallbackPatterns) {
            SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.getDefault());
            sdf.setLenient(false);
            try {
                Date parsed = sdf.parse(cleaned);
                if (parsed != null) {
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(parsed);
                    cal.set(Calendar.HOUR_OF_DAY, 0);
                    cal.set(Calendar.MINUTE, 0);
                    cal.set(Calendar.SECOND, 0);
                    cal.set(Calendar.MILLISECOND, 0);
                    return cal.getTime();
                }
            } catch (ParseException ignored) {
            }
        }
        return null;
    }

    private long calculateDaysUntilWedding(Date targetMidnightDate) {
        Calendar todayCal = Calendar.getInstance();
        todayCal.set(Calendar.HOUR_OF_DAY, 0);
        todayCal.set(Calendar.MINUTE, 0);
        todayCal.set(Calendar.SECOND, 0);
        todayCal.set(Calendar.MILLISECOND, 0);

        long diffMillis = targetMidnightDate.getTime() - todayCal.getTimeInMillis();
        return TimeUnit.MILLISECONDS.toDays(diffMillis);
    }

    // =====================================================================
    //  FIRESTORE
    // =====================================================================

    private String capitalizeWords(String input) {
        if (input == null) return "";
        String[] words = input.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (w.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(w.charAt(0)));
            if (w.length() > 1) sb.append(w.substring(1).toLowerCase(Locale.getDefault()));
        }
        return sb.toString();
    }

    private void loadUserProfileAndProgress() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        DocumentReference userRef = db.collection("users").document(currentUser.getUid());

        userRef.get().addOnSuccessListener(doc -> {
            updateHeroLabelToBigDay();
            hideZeroPercentBadgeAndBar();

            if (tvHeroDaysBig != null) tvHeroDaysBig.setText("Set Date");
            if (tvDashboardCountdown != null) tvDashboardCountdown.setText("Tap Profile to set wedding date");

            if (doc != null && doc.exists()) {
                String fullName = doc.getString("fullName");
                if (fullName != null && !fullName.isEmpty() && tvWelcomeUser != null) {
                    tvWelcomeUser.setText("Welcome, " + capitalizeWords(fullName));
                }
                String weddingDate = doc.getString("weddingDate");
                if (weddingDate != null && !weddingDate.trim().isEmpty()) {
                    Date target = parseWeddingDateSmart(weddingDate.trim());
                    if (target != null) {
                        long days = calculateDaysUntilWedding(target);
                        if (days > 0) {
                            if (tvHeroDaysBig != null) tvHeroDaysBig.setText(String.valueOf(days));
                            if (tvDashboardCountdown != null) tvDashboardCountdown.setText(days + " days to go");
                        } else if (days == 0) {
                            if (tvHeroDaysBig != null) tvHeroDaysBig.setText("Today");
                            if (tvDashboardCountdown != null) tvDashboardCountdown.setText("Wedding day is today!");
                        } else {
                            if (tvHeroDaysBig != null) tvHeroDaysBig.setText("Done");
                            if (tvDashboardCountdown != null) tvDashboardCountdown.setText("Celebration completed");
                        }
                    }
                }
            }
        });

        userRef.collection("guests").get().addOnSuccessListener(qs -> {
            if (qs == null) return;
            guestsTotalCount = qs.size();
            guestsAcceptedCount = 0;
            for (DocumentSnapshot d : qs.getDocuments()) {
                String status = d.getString("rsvpStatus");
                if ("Accepted".equalsIgnoreCase(status)) {
                    guestsAcceptedCount++;
                }
            }
            if (tvStatGuestsValue != null) {
                tvStatGuestsValue.setText(guestsAcceptedCount + "/" + guestsTotalCount);
            }
            if (pbStatGuests != null) {
                int pct = guestsTotalCount > 0 ? (guestsAcceptedCount * 100) / guestsTotalCount : 0;
                pbStatGuests.setProgress(pct);
            }
        });

        userRef.collection("vendors").get().addOnSuccessListener(qs -> {
            if (qs == null) return;

            int localTotal = 0;
            int localBooked = 0;
            int localShortlisted = 0;
            try {
                SharedPreferences vendorPrefs = getSharedPreferences(PREFS_OFFLINE_VENDORS, MODE_PRIVATE);
                JSONArray arr = new JSONArray(vendorPrefs.getString(KEY_VENDORS_JSON, "[]"));
                localTotal = arr.length();
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.optJSONObject(i);
                    if (obj == null) continue;
                    String st = obj.optString("bookingStatus", obj.optString("status", "Shortlisted"));
                    if ("Booked".equalsIgnoreCase(st) || "Confirmed".equalsIgnoreCase(st)) {
                        localBooked++;
                    } else if ("Shortlisted".equalsIgnoreCase(st)) {
                        localShortlisted++;
                    }
                }
            } catch (Exception ignored) {
            }

            if (localTotal > 0) {
                vendorsTotalCount = localTotal;
                vendorsConfirmedCount = localBooked;
                int shownCount = vendorsConfirmedCount > 0 ? vendorsConfirmedCount : localShortlisted;
                if (tvStatVendorsValue != null) {
                    tvStatVendorsValue.setText(shownCount + "/" + vendorsTotalCount);
                }
                if (pbStatVendors != null) {
                    int pct = vendorsTotalCount > 0 ? (shownCount * 100) / vendorsTotalCount : 0;
                    pbStatVendors.setProgress(pct);
                }
                return;
            }

            int firestoreTotal = qs.size();
            int bookedOrConfirmed = 0;
            int shortlisted = 0;

            for (DocumentSnapshot d : qs.getDocuments()) {
                Boolean booked = d.getBoolean("booked");
                String status = d.getString("bookingStatus");
                if (status == null) {
                    status = d.getString("status");
                }

                if (Boolean.TRUE.equals(booked)
                        || "Booked".equalsIgnoreCase(status)
                        || "Confirmed".equalsIgnoreCase(status)) {
                    bookedOrConfirmed++;
                } else if ("Shortlisted".equalsIgnoreCase(status)) {
                    shortlisted++;
                }
            }

            vendorsTotalCount = firestoreTotal;
            vendorsConfirmedCount = bookedOrConfirmed;
            int shownCount = vendorsConfirmedCount > 0 ? vendorsConfirmedCount : shortlisted;

            if (tvStatVendorsValue != null) {
                tvStatVendorsValue.setText(shownCount + "/" + vendorsTotalCount);
            }
            if (pbStatVendors != null) {
                int pct = vendorsTotalCount > 0 ? (shownCount * 100) / vendorsTotalCount : 0;
                pbStatVendors.setProgress(pct);
            }
        });

        userRef.collection("expenses").get().addOnSuccessListener(qs -> {
            if (qs == null || qs.isEmpty()) return;
            double sum = 0.0;
            for (DocumentSnapshot d : qs.getDocuments()) {
                Object rawAmt = d.get("amount");
                if (rawAmt instanceof Number) {
                    sum += ((Number) rawAmt).doubleValue();
                }
            }
            totalExpenses = sum;
            updateBudgetStatUi();
        });

        userRef.collection("budget_meta").document("summary").get().addOnSuccessListener(doc -> {
            if (doc != null && doc.exists()) {
                Object rawBudget = doc.get("totalBudget");
                if (rawBudget instanceof Number) {
                    double b = ((Number) rawBudget).doubleValue();
                    if (b > 0.0) {
                        totalBudget = b;
                    }
                }
            }
            updateBudgetStatUi();
        });
    }

    private void updateBudgetStatUi() {
        if (tvStatBudgetValue != null) {
            if (totalBudget > 0) {
                int pct = (int) Math.min(100, Math.round((totalExpenses * 100.0) / totalBudget));
                tvStatBudgetValue.setText(pct + "%");
                if (pbStatBudget != null) pbStatBudget.setProgress(pct);
            } else {
                tvStatBudgetValue.setText("0%");
                if (pbStatBudget != null) pbStatBudget.setProgress(0);
            }
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}