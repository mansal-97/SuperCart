# SuperCart

## App notes: preferences and shared ViewModels

### `UserPreferences` and SharedPreferences

- The app wraps Android **`SharedPreferences`** in **`UserPreferences`** (`view/UserPreferences.kt`), using the file name **`"user_prefs"`** (`MODE_PRIVATE`).
- On a successful **login**, **`LoginActivity`** calls **`saveUser(...)`** to store **`userId`**, **`email`**, **`password`**, **`fullName`**, **`mobileNo`**, and sets **`isLoggedIn`** to true. It also uses **`isLoggedIn()`** on startup to skip login and open **`DashboardActivity`** when already signed in.
- **Logout** in **`DashboardActivity`** clears the session flag and profile fields via **`logoutUser()`**, and clears local cart state through **`CartViewModel`** using the stored email/password.
- Fragments and activities create **`UserPreferences(context)`** (same prefs file wherever the context is the app) to:
  - Resolve the **local Room user / cart** (e.g. **`getUserEmail()`**, **`getUserPassword()`**) for **`CartViewModel`**.
  - Call **APIs** that need **`userId`** (e.g. addresses, orders, checkout) via **`getUserId()`**.
- The **navigation drawer header** uses **`NavigationView.bindUserHeader(userPreferences)`** to show **welcome name** (or email), **email**, and **phone** from those stored strings.

SharedPreferences here are for **session and profile text**, not for the shopping cart line items (those are in **Room** via **`CartViewModel`** / **`LocalRepository`**).

### Shared `ViewModel` usage

The same **`ViewModel` instance** is shared when the **owner** matches:

- **`CartViewModel`** is created on **`DashboardActivity`** with **`ViewModelProvider(activity, ...)`**. **`SearchFragment`** and **`CheckoutFragment`** use **`ViewModelProvider(requireActivity(), ...)`**, so they use **that same activity-scoped `CartViewModel`**. **`MyCartFragment`** uses **`ViewModelProvider(this, ...)`**, so it holds a **`CartViewModel` scoped to that fragment** (cart rows still come from the same database, but the LiveData instance is not the same as the activity’s).
- **`PhonesViewModel`** on **`HomeFragment`** uses **`ViewModelProvider(requireActivity(), ...)`**, so it is **shared at activity scope** with any other code that used the same owner (home uses it for categories and related API state).
- **`SubCategoryFragment`** owns its own **`PhonesViewModel`** via **`ViewModelProvider(this, ...)`**. **`AndroidFragment`** (a child inside the category **ViewPager2**) uses **`ViewModelProvider(requireParentFragment(), ...)`**, so it **reuses the parent `SubCategoryFragment`’s `PhonesViewModel`** for product lists tied to that category flow.

**Navigation Safe Args** are not used; destinations pass data with **bundles** and **`arguments?.getString(...)`** (see **`nav_graph_main.xml`** and `bundleOf` at call sites).
