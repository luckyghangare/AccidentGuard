# AccidentGuard Frontend Redesign Specification (User App)

This document contains the complete technical specification, screen-by-screen blueprint, file modification plan, new file inventory, and functionality preservation strategy for redesigning the **AccidentGuard User Android Application** according to the 14-screen reference design.

---

## 1. Executive Summary & Core Rules

1. **Target Scope**: **User Application Only**. 
   - Hospital dashboard/portal and backend services remain completely functional and untouched.
2. **Visual Identity**: Modern **Royal Purple / Deep Violet Brand Palette** (`#5E17EB`, `#6C2DB9`, `#F4E8FF`, `#F8F9FE`), rounded cards (16–20dp radius), pill-shaped indicator chips, clean iconography, and high visual contrast.
3. **Map Functionality Guarantee**: 
   - OpenStreetMap (OSMDroid `MapView`), GPS tracking, dynamic location overlays, route polyline, and hospital/ambulance pin logic remain **100% functionally preserved**. Only outer card wrappers, toolbars, and action buttons will be updated to match the design.
4. **Emergency Call Guarantee**: 
   - LiveKit WebRTC engine, `CallViewModel`, `CallService`, background audio management, microphone mute/unmute, and speakerphone toggles remain **100% functionally preserved**. Only visual call action buttons and call screen theme colors will be updated.

---

## 2. Design System Tokens & Color Palette

### Color Tokens (`Color.kt`)
| Token Name | Hex Code | Visual Usage |
| :--- | :--- | :--- |
| `BrandPurplePrimary` | `#5E17EB` / `#6C2DB9` | Primary action buttons, active tab indicators, headers |
| `BrandPurpleDark` | `#450EA8` | Gradient headers, dark card accents |
| `BrandPurpleLight` | `#EDE7F6` / `#F3E8FF` | Tinted icon containers, chip backgrounds, soft cards |
| `CanvasBackground` | `#F8F9FD` | Screen canvas background |
| `SurfaceCard` | `#FFFFFF` | Card surfaces with subtle borders (`#EFEBF7`) |
| `EmergencyRed` | `#DC2626` / `#E53935` | "Report Accident / SOS" button, crash warning rings, High severity badges |
| `EmergencyRedLight` | `#FEE2E2` / `#FFEBEE` | Background tint for active accident status |
| `ActiveGreen` | `#16A34A` / `#22C55E` | "Vehicle Monitoring Active" card, accepted badges, online status |
| `ActiveGreenLight` | `#DCFCE7` / `#E8F5E9` | Background tint for green active chips |
| `WarningAmber` | `#F59E0B` | Pending status chips, cautionary warnings |
| `TextDark` | `#1F1735` / `#212121` | Headings, primary labels |
| `TextMuted` | `#6B7280` / `#757575` | Subtitles, descriptive copy, timestamps |
| `BorderLight` | `#E5E7EB` / `#EDE9FE` | Card borders, text field outlines |

### Typography & Shapes
- **Corner Radii**: Buttons = `24.dp` (pill) or `14.dp`; Cards = `16.dp`–`20.dp`; Status Chips = `16.dp` (fully rounded pill).
- **Elevations**: Subtle 2.dp elevation with crisp light borders (`1.dp` solid `#EDE9FE`) for a clean, modern aesthetic.

---

## 3. Updated Navigation Architecture (5-Tab Bottom Bar)

The `BottomNavigationBar.kt` is updated from the legacy 5 items to the **exact 5 items present in all mockup screens**:

```
┌─────────────┬─────────────┬─────────────┬─────────────┬─────────────┐
│   [ 🏠 ]    │   [ 🚨 ]    │   [ 🚗 ]    │   [ 🕒 ]    │   [ 👤 ]    │
│    Home     │  Accident   │  Vehicles   │   History   │   Profile   │
└─────────────┴─────────────┴─────────────┴─────────────┴─────────────┘
```

1. **Home** (`Screen.Dashboard.route`): User dashboard, safety status banner, 2x2 quick action grid, SOS card, current vehicle card.
2. **Accident** (`Screen.EmergencyOverview.route`): "No Active Emergency" / Crash standby, "Report Accident / SOS", "Emergency Call (Live)".
3. **Vehicles** (`Screen.MyVehicles.route`): Registered vehicles list, specs chips, status badges, and `(+)` add button.
4. **History** (`Screen.AccidentHistory.route`): Filterable emergency log ("All", "Admitted", "Resolved", "Cancelled") with progress details.
5. **Profile** (`Screen.UserProfile.route`): User account info, settings options list, and red Logout button.

---

## 4. Screen-by-Screen Specification (14 Screens in Mockup)

### Screen 1: Splash / Onboarding Screen
- **Route**: `Screen.Splash`
- **File**: `app/src/main/java/com/accidentguard/ui/splash/SplashScreen.kt`
- **Visuals**:
  - Full-screen rich purple gradient background.
  - Glowing shield icon with car emblem.
  - App title: **"AccidentGuard"**.
  - Tagline: *"Smart Accident Detection & Emergency Response"*.
  - Road perspective illustration with car heading toward city skyline.
  - Segmented onboarding pill indicators at the bottom.
  - Seamless navigation to Login if unauthenticated, or Dashboard if authenticated.

### Screen 2: Login Screen ("Welcome Back")
- **Route**: `Screen.Login`
- **File**: `app/src/main/java/com/accidentguard/ui/login/LoginScreen.kt`
- **Visuals**:
  - Top brand emblem with purple shield & car.
  - Header: **"AccidentGuard"**, **"Welcome Back"**, Subtitle: *"Sign in to continue with AccidentGuard"*.
  - Input field 1: `Phone Number / Email` with phone leading icon and rounded purple border.
  - Input field 2: `Password` with lock leading icon, trailing password toggle eye.
  - Row with "Remember me" checkbox and "Forgot Password?" purple link.
  - Full-width solid purple **"Login"** button.
  - `or` divider text.
  - Outlined button with hospital icon: **"Hospital / Emergency Center Login"** (routes to Hospital Login).
  - Footer: *"Don't have an account? Create Account"* linking to `RegisterScreen`.

### Screen 3: User Dashboard (Home)
- **Route**: `Screen.Dashboard`
- **File**: `app/src/main/java/com/accidentguard/ui/dashboard/DashboardScreen.kt`
- **Visuals**:
  - Top bar: Circular user avatar, greeting *"Hello, Rahul 👋"*, subtitle *"Stay safe on every ride"*, notification bell with red badge.
  - **Status Card (Green)**: Emerald green card with white checkmark circle, *"Vehicle Monitoring Active"*, *"Your device is ready to detect accidents."*
  - **2x2 Quick Action Tiles**:
    1. *My Vehicles* (purple car icon) ➔ navigates to `Screen.MyVehicles`.
    2. *Emergency Contacts* (purple users icon) ➔ navigates to `Screen.EmergencyContacts`.
    3. *Live Location* (purple pin icon) ➔ navigates to `Screen.LiveLocation`.
    4. *History* (purple clock icon) ➔ navigates to `Screen.AccidentHistory`.
  - **Emergency / SOS Card**: High-contrast red banner with siren icon: *"Emergency / SOS"*, *"Need immediate help?"* (triggers crash alert or direct SOS).
  - **Current Vehicle Card**: Vehicle thumbnail, *"Maruti Swift"*, registration plate *"MH12AB1234"*, and green *"Monitoring Active"* chip.
  - Bottom Navigation Bar (Home active).

### Screen 4: My Vehicles Screen
- **Route**: `Screen.MyVehicles` (NEW)
- **File**: `app/src/main/java/com/accidentguard/ui/vehicle/MyVehiclesScreen.kt` (NEW)
- **Visuals**:
  - Header with back arrow, *"My Vehicles"*, and `(+)` button to add vehicle.
  - List of vehicle cards:
    - Card 1: Car image, *"Maruti Swift"*, *"MH12AB1234"*, 3-dots menu. Tags: Year *"2022"*, Fuel *"Petrol"*. Status chip: Green check *"Monitoring Active"*.
    - Card 2: Motorcycle/Bike image, *"Honda Shine"*, *"MH12CD5678"*, 3-dots menu. Tags: Year *"2021"*, Fuel *"Petrol"*. Status chip: Gray dot *"Inactive"*.
  - Uses `VehicleManagementViewModel` to fetch and display actual user vehicles.
  - Bottom Navigation Bar (Vehicles active).

### Screen 5: Add Vehicle Screen
- **Route**: `Screen.AddVehicle` (NEW)
- **File**: `app/src/main/java/com/accidentguard/ui/vehicle/AddVehicleScreen.kt` (NEW)
- **Visuals**:
  - Header with back arrow, *"Add Vehicle"*.
  - Segmented vehicle type selector: **Car** (selected purple pill), **Bike**, **Other** with icons.
  - Inputs:
    - `Registration Number *` with QR scanner icon button.
    - `Make / Model *` text field.
    - `Year *` dropdown selector.
    - `Color` selector with color dot indicator (e.g. White).
  - Switch Row: *"Enable Accident Monitoring"*, *"Detect accidents for this vehicle"*.
  - Full-width purple **"Save Vehicle"** button.
  - Submits via `VehicleManagementViewModel.addVehicle()`.
  - Bottom Navigation Bar.

### Screen 6: Emergency Contacts Screen
- **Route**: `Screen.EmergencyContacts`
- **File**: `app/src/main/java/com/accidentguard/ui/contacts/EmergencyContactsScreen.kt`
- **Visuals**:
  - Header with back arrow, *"Emergency Contacts"*, and `(+)` add button.
  - Contact cards:
    - Circular colored initials avatar (e.g. `RK` in violet, `PS` in peach, `AV` in mint).
    - Contact name, relationship tag (*"Father"*, *"Sister"*, *"Friend"*), phone number.
    - Purple phone icon button to make a direct telephone call.
  - Decorative clipboard checklist illustration at bottom.
  - Preserves existing add/edit contact and SMS invitation logic via `ContactViewModel`.
  - Bottom Navigation Bar.

### Screen 7: Emergency Overview Screen (Accident Tab)
- **Route**: `Screen.EmergencyOverview` (NEW)
- **File**: `app/src/main/java/com/accidentguard/ui/emergency/EmergencyOverviewScreen.kt` (NEW)
- **Visuals**:
  - Header: *"Emergency"*.
  - Dual-car collision graphic with impact burst.
  - Status title: **"No Active Emergency"**.
  - Subtitle: *"Your ride is safe. In case of an accident, you can send an emergency alert."*
  - Button 1 (Red solid with paper plane icon): **"Report Accident / SOS"** ➔ triggers crash alert countdown / incident generation.
  - Button 2 (Purple outline/solid with phone icon): **"Emergency Call (Live)"** ➔ initiates LiveKit emergency call seamlessly.
  - Bottom Navigation Bar (Accident active).

### Screen 8: Accident Detected (Crash Countdown Alert)
- **Route**: `Screen.CrashAlert`
- **File**: `app/src/main/java/com/accidentguard/ui/crash/CrashAlertScreen.kt`
- **Visuals**:
  - Full-screen emergency red gradient atmosphere.
  - Header with back arrow, *"Accident Detected"*.
  - Glowing red circle with white collision icon and impact waves.
  - Text: *"A possible crash has been identified. Do you need emergency help?"*.
  - Large circular animated countdown ring showing **"28s"** in bold white/red.
  - Button 1: Solid white button with red text: **"Send Emergency Alert"** (immediately posts emergency incident to backend).
  - Button 2: Outlined white/translucent button: **"I'm Safe (Cancel)"** (cancels alarm and stops sirens).

### Screen 9: Emergency In Progress (Status & Timeline)
- **Route**: `Screen.EmergencyTimeline` (NEW)
- **File**: `app/src/main/java/com/accidentguard/ui/emergency/EmergencyTimelineScreen.kt` (NEW)
- **Visuals**:
  - Header with back arrow, *"Emergency In Progress"*.
  - Incident ID badge: *"ACC-2025-0342"* with Red *"High"* severity badge.
  - **8-Step Live Vertical Stepper**:
    1. *Accident Detected* (10:24 AM - Green checkmark)
    2. *Emergency Alert Sent* (10:24 AM - Green checkmark)
    3. *Hospitals Notified* (10:25 AM - Purple active circle)
    4. *Hospital Response* (Waiting for acceptance...)
    5. *Ambulance Dispatched* (Pending...)
    6. *En Route* (Pending...)
    7. *Arrived at Hospital* (Pending...)
    8. *Admission* (Pending...)
  - Persistent bottom button: **"Emergency Call (Live)"** with phone icon.
  - Bottom Navigation Bar.

### Screen 10: Hospital Response Screen
- **Route**: `Screen.HospitalResponse` (NEW)
- **File**: `app/src/main/java/com/accidentguard/ui/emergency/HospitalResponseScreen.kt` (NEW)
- **Visuals**:
  - Header with back arrow, *"Hospital Response"*.
  - Tab Bar: *"Responding (2)"* (purple active pill) | *"Nearby (3)"*.
  - Hospital Cards:
    - Card 1: Hospital building icon, *"Rameshwari Hospital"*, *"2.8 km • Primary Responder"*, Green check badge *"Accepted • Dispatching"*.
    - Card 2: Hospital building icon, *"City Care Hospital"*, *"4.1 km • Backup"*, Green check badge *"Accepted • On Standby"*.
    - Card 3: Hospital building icon, *"LifeLine Hospital"*, *"5.6 km"*, Amber clock badge *"Pending Response"*.
  - Information Banner: *"The first hospital to dispatch an ambulance is your primary responder."*
  - Bottom Navigation Bar.

### Screen 11: Ambulance Tracking Screen
- **Route**: `Screen.AmbulanceTracking` (NEW)
- **File**: `app/src/main/java/com/accidentguard/ui/emergency/AmbulanceTrackingScreen.kt` (NEW)
- **Visuals**:
  - Header with back arrow, *"Ambulance Tracking"*.
  - Horizontal Progress Pills: `Dispatched` (check) ➔ `En Route` (active purple car) ➔ `Arrived` ➔ `Admitted`.
  - **Embedded OSMDroid Live Map**: Fully functional OpenStreetMap showing ambulance location marker, route line, and hospital "H" marker (**MAP ENGINE PRESERVED 100%**).
  - Ambulance Card: *"Ambulance MP04 AB 1234"*, *"Driver: Suresh Yadav"*, ETA chip *"ETA 8 min"*, Distance chip *"Distance 2.8 km"*.
  - Outlined button: **"View Live Location"**.
  - Bottom Navigation Bar.

### Screen 12: Admission Status Screen
- **Route**: `Screen.AdmissionStatus` (NEW)
- **File**: `app/src/main/java/com/accidentguard/ui/emergency/AdmissionStatusScreen.kt` (NEW)
- **Visuals**:
  - Header with back arrow, *"Admission Status"*.
  - Status Hero: Green hospital bed icon, *"Admitted"*, *"Victim(s) have been admitted to Rameshwari Hospital."*
  - Detail rows with icons:
    - Clock: *Admitted At* ➔ `10:52 AM, 12 Jan 2025`
    - Bed: *Ward* ➔ `Emergency Ward`
    - Users: *Victims Admitted* ➔ `2`
  - Solid purple button: **"View Hospital Details"**.
  - Medical center building illustration at bottom.
  - Bottom Navigation Bar.

### Screen 13: Emergency History Screen
- **Route**: `Screen.AccidentHistory`
- **File**: `app/src/main/java/com/accidentguard/ui/accidents/AccidentHistoryScreen.kt`
- **Visuals**:
  - Header with back arrow, *"Emergency History"*.
  - Filter chips: **All** (purple active), **Admitted**, **Resolved**, **Cancelled**.
  - Incident cards:
    - Item 1: Green check circle, *"ACC-2025-0342"*, *"Admitted"*, *"12 Jan 2025, 10:24 AM"*, chevron `>`.
    - Item 2: Green check circle, *"ACC-2024-0987"*, *"Resolved"*, *"21 Aug 2024, 04:35 PM"*, chevron `>`.
    - Item 3: Red cross circle, *"ACC-2024-0765"*, *"Cancelled"*, *"05 Nov 2024, 11:12 AM"*, chevron `>`.
  - Clicking any card navigates to `EmergencyTimelineScreen` for that incident.
  - Bottom Navigation Bar (History active).

### Screen 14: My Profile Screen
- **Route**: `Screen.UserProfile` (NEW)
- **File**: `app/src/main/java/com/accidentguard/ui/profile/UserProfileScreen.kt` (NEW)
- **Visuals**:
  - Header with back arrow, *"My Profile"*.
  - Profile header: Circular user avatar, *"Rahul Kumar"*, `+91 98765 43210`.
  - Clean card menu options with leading icons and trailing chevrons:
    1. *Personal Information*
    2. *My Vehicles* (navigates to `Screen.MyVehicles`)
    3. *Emergency Contacts* (navigates to `Screen.EmergencyContacts`)
    4. *Notification Settings*
    5. *App Settings*
    6. *Privacy & Data*
    7. *Help & Support*
  - Red Logout button with logout door icon.
  - Bottom Navigation Bar (Profile active).

---

## 5. File Inventory: Additions & Modifications

### A. Existing Files to Modify
1. **`app/src/main/java/com/accidentguard/ui/theme/Color.kt`**
   - Add new Purple Brand palette (`BrandPurplePrimary`, `BrandPurpleDark`, `BrandPurpleLight`, `EmergencyRed`, etc.) while keeping backward-compatible references.
2. **`app/src/main/java/com/accidentguard/ui/theme/Theme.kt`**
   - Bind `MaterialTheme` primary, surface, and secondary color schemes to the new purple branding.
3. **`app/src/main/java/com/accidentguard/ui/navigation/Screen.kt`**
   - Register new routes: `MyVehicles`, `AddVehicle`, `EmergencyOverview`, `EmergencyTimeline`, `HospitalResponse`, `AmbulanceTracking`, `AdmissionStatus`, `UserProfile`.
4. **`app/src/main/java/com/accidentguard/ui/navigation/NavGraph.kt`**
   - Add composable route destinations for the newly created screens and connect navigation arguments.
5. **`app/src/main/java/com/accidentguard/ui/components/BottomNavigationBar.kt`**
   - Update tab items to match mockup: Home, Accident, Vehicles, History, Profile with active purple styling and badge counters.
6. **`app/src/main/java/com/accidentguard/ui/splash/SplashScreen.kt`**
   - Restyle to violet gradient with road/car motif and tagline.
7. **`app/src/main/java/com/accidentguard/ui/login/LoginScreen.kt`**
   - Restyle inputs, purple buttons, and "Hospital / Emergency Center Login" button.
8. **`app/src/main/java/com/accidentguard/ui/dashboard/DashboardScreen.kt`**
   - Transform dashboard to match Screen 3: User avatar header, Green status card, 2x2 grid, SOS red banner, and current vehicle card.
9. **`app/src/main/java/com/accidentguard/ui/contacts/EmergencyContactsScreen.kt`**
   - Update contact cards to show colored initials avatar, relationship badge, and instant call button.
10. **`app/src/main/java/com/accidentguard/ui/crash/CrashAlertScreen.kt`**
    - Redesign to red gradient alert with circular countdown timer ring and emergency trigger buttons.
11. **`app/src/main/java/com/accidentguard/ui/accidents/AccidentHistoryScreen.kt`**
    - Restyle history cards to match Screen 13 with status badges and filter chips.
12. **`app/src/main/java/com/accidentguard/ui/location/LiveLocationScreen.kt`**
    - Update outer toolbar and floating controls to purple theme while leaving OSMDroid Map engine 100% untouched.
13. **`app/src/main/java/com/accidentguard/ui/call/ActiveCallScreen.kt`**
    - Apply purple theme styling to call control panels without modifying WebRTC or LiveKit engine.

### B. New Files to Create
1. **`app/src/main/java/com/accidentguard/ui/vehicle/MyVehiclesScreen.kt`** (Screen 4: Vehicle fleet list)
2. **`app/src/main/java/com/accidentguard/ui/vehicle/AddVehicleScreen.kt`** (Screen 5: Add vehicle form with type selector)
3. **`app/src/main/java/com/accidentguard/ui/emergency/EmergencyOverviewScreen.kt`** (Screen 7: No active emergency / SOS trigger)
4. **`app/src/main/java/com/accidentguard/ui/emergency/EmergencyTimelineScreen.kt`** (Screen 9: 8-stage vertical incident stepper)
5. **`app/src/main/java/com/accidentguard/ui/emergency/HospitalResponseScreen.kt`** (Screen 10: Hospital response list with status chips)
6. **`app/src/main/java/com/accidentguard/ui/emergency/AmbulanceTrackingScreen.kt`** (Screen 11: Real-time map & ambulance driver info)
7. **`app/src/main/java/com/accidentguard/ui/emergency/AdmissionStatusScreen.kt`** (Screen 12: Hospital admission confirmation)
8. **`app/src/main/java/com/accidentguard/ui/profile/UserProfileScreen.kt`** (Screen 14: User profile and settings menu)
9. **Vector Drawables**:
   - `app/src/main/res/drawable/ic_shield_car.xml`
   - `app/src/main/res/drawable/ic_car_crash.xml`
   - `app/src/main/res/drawable/ic_bike.xml`
   - `app/src/main/res/drawable/ic_hospital_building.xml`
   - `app/src/main/res/drawable/ic_hospital_bed.xml`
   - `app/src/main/res/drawable/ic_fuel.xml`
   - `app/src/main/res/drawable/ic_calendar_event.xml`
   - `app/src/main/res/drawable/ic_clipboard_checklist.xml`

---

## 6. Functional Preservation Plan (Zero Regression)

### 🗺️ Map System Preservation
- **Preserved Core**: `org.osmdroid.views.MapView`, `MyLocationNewOverlay`, GPS provider, polyline routes, bounding box calculations.
- **Safety**: No changes to `LocationViewModel.kt` or map lifecycle observers. The map is simply embedded inside the new ambulance tracking and location screens with modern rounded card framing.

### 📞 Emergency Calling System Preservation
- **Preserved Core**: `LiveKitManager.kt`, `CallViewModel.kt`, `CallService.kt`, room token generation, audio tracks, microphone mute, and speakerphone toggle.
- **Safety**: Calling buttons on Screens 7 & 9 directly trigger the existing tested call pipeline without touching audio session logic.

---

## 7. Verification Checklist
- [ ] `./gradlew assembleDebug` compiles with 0 errors.
- [ ] All 14 mockup screens rendered with authentic purple theme, correct typography, and rounded pill badges.
- [ ] Bottom navigation bar seamlessly links all 5 tabs.
- [ ] Map renders live GPS and ambulance markers without distortion or crash.
- [ ] Emergency calling connects to LiveKit and executes two-way voice call properly.
- [ ] User vehicle registration, contacts, and emergency history interact accurately with the backend.

