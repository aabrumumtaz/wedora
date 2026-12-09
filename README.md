# Wedora - AI Powered All-in-One Pakistani Wedding Planning Android Application

**Wedora** is an all-in-one Android mobile application engineered in **Java** and **XML** using **Android Studio** to simplify multi-day Pakistani wedding planning across **Dholki**, **Mehndi**, **Barat**, and **Walima**. It brings together event and timeline management, bridal checklists, guest RSVPs, budget and expense tracking, venue and vendor discovery, food menus, moodboards, lookbooks, offline playlists, digital invitations, offline AI planning helpers, and **TensorFlow Lite** on-device makeup/style classification into a single culturally tailored app with a **Royal Maroon (`#5A1220`)**, **Gold (`#C6973F`)**, and **Cream (`#FAF6F0`)** visual identity.

---

## ✨ Features

* **Splash, Onboarding, Auth & Profile:** Branded startup and onboarding flow (`SplashActivity`, `OnboardingActivity`), user authentication and password recovery (`LoginActivity`, `SignupActivity`), and personal/wedding profile management (`ProfileActivity`).
* **Home Dashboard & Countdown (`MainActivity`):** Displays user greeting, `THE BIG DAY` countdown, live progress tracking for Tasks, Budget, Guests, and Vendors, quick-add actions, AI Tools access, carousels, and bottom navigation (`Home`, `Plan`, `Discover`, `Lookbook`, `Profile`).
* **Events, Food Menu, Budget, Checklist & Guests:** Ceremony planning and design for Dholki, Mehndi, Barat, and Walima (`EventsActivity`, `EventDesignerActivity`), event-wise catering dishes (`EventFoodMenuActivity`), expense and budget tracking (`BudgetActivity`), bridal task lists (`ChecklistActivity`), guest RSVP tracking (`GuestsActivity`), plus calendar and reminders (`TimelineCalendarActivity`, `NotificationsActivity`).
* **Vendors, Venues, Bridal Fashion, Beauty & Lookbook:** Explore venues, vendors, reviews, and photographers (`VendorsActivity`, `VenueDetailsActivity`, `VendorReviewsActivity`, `PhotographerFinderActivity`), along with bridal atelier, dresses, hairstyles, nearby stores, and lookbook curation (`BridalAtelierStudioActivity`, `WeddingDressesActivity`, `HairstyleSelectionActivity`, `NearbyBridalStoresActivity`, `WeddingLookbookActivity`).
* **On-Device TFLite Style Classifier & Offline AI Concierge:** Uses a `.tflite` model via `MakeupStyleClassifier` inside `MakeupArtistFinderActivity` for on-device bridal/makeup style classification, paired with `OfflineWedoraAiEngine` and `AiConciergeActivity` for wedding advice, city-based vendor suggestions, and budget-linked checklist generation.
* **Moodboards, Offline Audio Playlist, Invitations & Summary:** Curate inspiration boards (`MoodboardActivity`), play local `res/raw` wedding tracks offline (`OfflineAudioPlaylistActivity`), create/share invitations (`InvitationActivity`), and review/export plans (`SummaryExportActivity`).
* **Firebase + `SharedPreferences` Sync & Final UI Polish:** Syncs user records under `users/{uid}` in Cloud Firestore with local `SharedPreferences` JSON offline fallback, fixes vendor count (`1/15`) sync consistency, and includes copy/share actions, `All / Dholki / Mehndi / Barat / Walima` filter chips, and empty-state guidance.

---

## 🛠️ Technologies Used

* **Language:** Java
* **UI Design:** XML Layouts, Material Components, custom drawables, and adaptive Floral Crest launcher icon
* **IDE:** Android Studio
* **Backend & Cloud Database:** Firebase Authentication & Cloud Firestore (`google-services.json`, scoped under `users/{uid}`)
* **Local Storage:** `SharedPreferences` (JSON offline persistence and fallback caching)
* **AI & On-Device ML:** TensorFlow Lite (`.tflite` via `MakeupStyleClassifier`) & `OfflineWedoraAiEngine`
* **Media & Intents:** Android `MediaPlayer` (`res/raw` audio tracks), clipboard copy, and share intents
* **Version Control:** Git & GitHub

---

## ⚙️ How It Works

1. Launch **Wedora** to view the splash screen and onboarding flow (`SplashActivity`, `OnboardingActivity`).
2. Sign in or register (`LoginActivity`, `SignupActivity`) and configure your profile and wedding date (`ProfileActivity`).
3. Track your `THE BIG DAY` countdown and progress across Tasks, Budget, Guests, and Vendors on `MainActivity`.
4. Plan Dholki, Mehndi, Barat, and Walima events, food menus, checklists, guest RSVPs, and expenses while syncing with Firestore and offline `SharedPreferences` storage.
5. Browse venues, vendors, dresses, stores, photographers, moodboards, lookbooks, audio playlists, and invitations, or use `MakeupStyleClassifier` and `AiConciergeActivity` for style and planning help.

---

## 🚀 Application Modules

* **Authentication & Profile:** `SplashActivity`, `OnboardingActivity`, `LoginActivity`, `SignupActivity`, `ProfileActivity`
* **Dashboard & Planning:** `MainActivity`, `EventsActivity`, `EventDesignerActivity`, `EventFoodMenuActivity`, `BudgetActivity`, `ChecklistActivity`, `GuestsActivity`, `TimelineCalendarActivity`, `NotificationsActivity`
* **Discovery, Fashion, Beauty & Media:** `VendorsActivity`, `VenueDetailsActivity`, `VendorReviewsActivity`, `PhotographerFinderActivity`, `BridalAtelierStudioActivity`, `WeddingDressesActivity`, `HairstyleSelectionActivity`, `NearbyBridalStoresActivity`, `MakeupArtistFinderActivity`, `WeddingLookbookActivity`, `MoodboardActivity`, `OfflineAudioPlaylistActivity`, `InvitationActivity`, `SummaryExportActivity`, `ConfirmDialogHelper`
* **AI, ML & Data Layer:** `MakeupStyleClassifier`, `OfflineWedoraAiEngine`, `AiConciergeActivity`, Firebase Auth/Firestore, and `SharedPreferences` offline caches

---

## 🔮 Future Improvements

* Integration of online payment gateways for booking deposits and vendor settlements.
* Dedicated vendor and bridal store management portal with live inventory updates.
* Firebase Cloud Messaging (FCM) push notifications for real-time reminders and booking updates.
* Expanded digital invitation templates, full Urdu language support, and an iOS build.

---

## 👩‍💻 Developer

* **Aabru Mumtaz** 
* **Academic Project:** Mobile Application Development — Department of Computer Science, KICSIT
