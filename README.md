**`# 🧊 FridgeWise — Smart Grocery & Expiry Tracker`**

**FridgeWise** is an Android mobile application built in **Java** that helps users manage their fridge inventory, track expiry dates, discover recipes from available ingredients, and reduce food waste.

Developed as a semester project for **Mobile Application Development (CS02310)** at the **University of Lahore (UOL)**.

---

## ✨ Key Features

- **User Authentication:** Secure sign-up, login, and auto-login session management using **Firebase Authentication**.
- **Fridge Inventory Management (CRUD):** Add, edit, view, and delete grocery items with categories, quantities, and expiry dates (`DatePickerDialog`).
- **Smart Expiry Tracking & Waste Log:** Automatically tracks upcoming expirations and moves expired items to Waste History.
- **Smart Recipe Matching:** Matches current fridge ingredients against a built-in recipe catalog and displays step-by-step cooking instructions with a built-in **Cooking Timer**.
- **Shopping & Waste Lists:** Manage groceries to buy and review wasted items in real time.
- **Cloud Settings & Kitchen Goals:** Save personal kitchen goals/notes and feedback using **Cloud Firestore** with live updates (`addSnapshotListener`).
- **Background Notifications:** Uses **WorkManager** (`OneTimeWorkRequest` + `PeriodicWorkRequest`) and **AlarmManager** (`BroadcastReceiver`) for expiry reminders and cooking timers.
- **Modern UI:** Clean Material Design interface with `BottomNavigationView`, Fragments, and `RecyclerView`.

---

## 🛠️ Tech Stack & Architecture

- **Language:** Java
- **UI & Navigation:** XML Layouts, Material Components, `BottomNavigationView`, Fragments, `RecyclerView`, Glide
- **Backend & Databases:**
  - **Firebase Authentication** (User accounts & UID isolation)
  - **Firebase Realtime Database** (`asia-southeast1` — `FridgeItems`, `ShoppingList`, `WasteHistory`)
  - **Cloud Firestore** (`UserProfiles` — kitchen goals, notes, and feedback)
- **Background Tasks:** `WorkManager`, `AlarmManager`, `BroadcastReceiver`
- **Local Storage:** `SharedPreferences`

### Package Structure
```text
com.example.fridgewise/
├── activities/   # SplashActivity, LoginActivity, RegisterActivity, MainActivity, AddFoodActivity, RecipeDetailActivity, SettingsActivity
├── fragments/    # DashboardFragment, FridgeFragment, RecipesFragment, ListsFragment
├── adapters/     # RecyclerView adapters for food items, recipes, and lists
├── models/       # POJO data models (FoodItem, Recipe, etc.)
└── utils/        # DateUtils, ExpiryWorker, ExpiryAlarmReceiver, CookingTimerReceiver
```
## 👩‍💻 Contributors
- **Uzma Yaseen** — [@UzmaYaseen](https://github.com/UzmaYaseen)
- **Arisha Fatima** — [@ArishaFatima-official](https://github.com/ArishaFatima-official)
- **Rimsha Shafqat** — [@rimsha7786](https://github.com/rimsha7786)
