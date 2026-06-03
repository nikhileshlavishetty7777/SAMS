# 📱 SAMS — Smart Attendance Management System
### Complete Production-Level Android Application

---

## 🚀 PROJECT OVERVIEW

SAMS is a fully-featured, production-grade Android attendance management system built with Java + Firebase, featuring:
- **Role-based access** (Student / Teacher / Admin)
- **Multiple attendance modes**: Manual, QR Code, Face Recognition
- **Real-time Firebase sync** with live listener updates
- **Analytics dashboards** with MPAndroidChart
- **Geo-fencing** for campus-based attendance
- **Anti-proxy detection** via device fingerprinting
- **PDF export**, push notifications, dark mode

---

## 🗂️ PROJECT STRUCTURE

```
SAMS/
├── app/src/main/
│   ├── java/com/sams/attendance/
│   │   ├── activities/
│   │   │   ├── SplashActivity.java
│   │   │   ├── LoginActivity.java
│   │   │   ├── RegisterActivity.java
│   │   │   ├── ForgotPasswordActivity.java
│   │   │   ├── StudentDashboardActivity.java
│   │   │   ├── StudentAttendanceActivity.java
│   │   │   ├── AttendanceCalendarActivity.java
│   │   │   ├── TeacherDashboardActivity.java
│   │   │   ├── CreateClassActivity.java
│   │   │   ├── MarkAttendanceActivity.java
│   │   │   ├── AttendanceHistoryActivity.java
│   │   │   ├── QRAttendanceActivity.java
│   │   │   ├── FaceAttendanceActivity.java
│   │   │   ├── AdminDashboardActivity.java
│   │   │   ├── ManageStudentsActivity.java
│   │   │   ├── ManageTeachersActivity.java
│   │   │   ├── AttendanceReportsActivity.java
│   │   │   ├── AnalyticsActivity.java
│   │   │   ├── ProfileActivity.java
│   │   │   └── NotificationsActivity.java
│   │   ├── adapters/
│   │   │   ├── AttendanceMarkAdapter.java
│   │   │   ├── SubjectAttendanceAdapter.java
│   │   │   ├── ClassCardAdapter.java
│   │   │   ├── AttendanceHistoryAdapter.java
│   │   │   ├── LowAttendanceAdapter.java
│   │   │   └── ManageUsersAdapter.java
│   │   ├── models/
│   │   │   ├── User.java
│   │   │   ├── ClassModel.java
│   │   │   ├── AttendanceRecord.java
│   │   │   └── AttendanceSummary.java
│   │   ├── utils/
│   │   │   ├── FirebaseManager.java
│   │   │   ├── SessionManager.java
│   │   │   ├── AnimationUtils.java
│   │   │   ├── Constants.java
│   │   │   ├── LocationHelper.java
│   │   │   ├── ExportHelper.java
│   │   │   └── SAMSFirebaseMessagingService.java
│   │   └── SAMSApplication.java
│   └── res/
│       ├── layout/          (20 XML layouts)
│       ├── drawable/        (gradients, icons, shapes)
│       ├── values/          (colors, strings, themes, dimens)
│       ├── anim/            (fade, slide animations)
│       ├── menu/            (nav drawer menus)
│       ├── font/            (Poppins font family)
│       └── xml/             (file_paths.xml)
├── build.gradle
├── settings.gradle
└── gradle.properties
```

---

## 🔥 FIREBASE SETUP (REQUIRED — Step by Step)

### Step 1: Create Firebase Project
1. Go to **https://console.firebase.google.com**
2. Click **"Add Project"** → Name it `SAMS`
3. Enable Google Analytics (optional)

### Step 2: Add Android App
1. Click **"Add app"** → Choose Android
2. Package name: `com.sams.attendance`
3. App nickname: `SAMS`
4. Click **"Register app"**
5. **Download `google-services.json`**
6. Place it in: `app/google-services.json`

### Step 3: Enable Firebase Authentication
1. Firebase Console → **Authentication** → Get Started
2. Enable **Email/Password** sign-in method
3. Click Save

### Step 4: Set Up Firestore Database
1. Firebase Console → **Firestore Database** → Create Database
2. Choose **Production mode** (or Start in test mode for development)
3. Select your region → Enable

### Step 5: Firestore Security Rules
Go to Firestore → Rules tab and paste:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {

    // Users collection
    match /users/{userId} {
      allow read: if request.auth != null;
      allow write: if request.auth.uid == userId
                   || get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'admin';
    }

    // Classes collection
    match /classes/{classId} {
      allow read: if request.auth != null;
      allow create, update: if request.auth != null &&
        (get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'teacher' ||
         get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'admin');
      allow delete: if get(/databases/$(database)/documents/users/$(request.auth.uid)).data.role == 'admin';
    }

    // Attendance collection
    match /attendance/{recordId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null;
    }

    // Notifications collection
    match /notifications/{notifId} {
      allow read: if request.auth != null &&
        request.auth.uid == resource.data.userId;
      allow write: if request.auth != null;
    }

    // QR Sessions collection
    match /qr_sessions/{sessionId} {
      allow read, write: if request.auth != null;
    }
  }
}
```

### Step 6: Enable Firebase Storage (for profile photos)
1. Firebase Console → **Storage** → Get Started
2. Set rules to:
```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /profiles/{userId}.jpg {
      allow read: if request.auth != null;
      allow write: if request.auth.uid == userId;
    }
  }
}
```

### Step 7: Enable Firebase Cloud Messaging (FCM)
1. Firebase Console → **Project Settings** → Cloud Messaging
2. Already enabled by default — note your **Server Key** for backend use

### Step 8: Create Firestore Indexes
Go to Firestore → Indexes → Add these composite indexes:

| Collection | Fields | Order |
|-----------|--------|-------|
| attendance | studentId ASC, date DESC | — |
| attendance | classId ASC, date DESC | — |
| attendance | classId ASC, studentId ASC, date DESC | — |
| notifications | userId ASC, timestamp DESC | — |

---

## 📱 RUNNING THE APP

### Prerequisites
- Android Studio Hedgehog (2023.1+) or newer
- JDK 17
- Android SDK 34
- An Android device or emulator (API 24+)

### Steps
1. Clone/download this project
2. Place `google-services.json` in the `app/` folder
3. **Download Poppins font** from https://fonts.google.com/specimen/Poppins
   - Download: `Poppins-Regular.ttf`, `Poppins-Medium.ttf`, `Poppins-Bold.ttf`
   - Rename to: `poppins_regular.ttf`, `poppins_medium.ttf`, `poppins_bold.ttf`
   - Place in: `app/src/main/res/font/`
4. Open in Android Studio → **Sync Gradle**
5. Run on device/emulator

### First Time Setup
After running the app:
1. Register an **Admin** account via the Register screen
2. Go to Firebase Console → Firestore → `users` collection
3. Find your admin user document and verify `role: "admin"`
4. Log in as Admin and start adding teachers and students

---

## 🔧 CONFIGURATION

### Campus Geofence (Constants.java)
```java
// Set your college's GPS coordinates
public static final double CAMPUS_LATITUDE = 21.1702;   // Your college latitude
public static final double CAMPUS_LONGITUDE = 72.8311;  // Your college longitude
public static final float CAMPUS_RADIUS_METERS = 500f;  // Attendance radius
```
Find your coordinates at: https://www.google.com/maps → Right-click your college → "What's here?"

### QR Code Expiry
```java
// Default: 5 minutes. Change in Constants.java
public static final long QR_EXPIRY_MS = 5 * 60 * 1000;
```

---

## 📊 DATABASE STRUCTURE

```
Firestore/
├── users/{userId}
│   ├── userId: String
│   ├── name: String
│   ├── email: String
│   ├── role: "student" | "teacher" | "admin"
│   ├── rollNo: String (students only)
│   ├── phone: String
│   ├── department: String
│   ├── profileImageUrl: String
│   ├── fcmToken: String
│   └── createdAt: Long (timestamp)
│
├── classes/{classId}
│   ├── classId: String
│   ├── className: String
│   ├── subject: String
│   ├── teacherId: String
│   ├── teacherName: String
│   ├── semester: String
│   ├── department: String
│   ├── room: String
│   ├── schedule: String
│   ├── studentIds: Array<String>
│   └── createdAt: Long
│
├── attendance/{classId_studentId_date}
│   ├── recordId: String
│   ├── classId: String
│   ├── className: String
│   ├── studentId: String
│   ├── studentName: String
│   ├── date: "yyyy-MM-dd"
│   ├── status: "present" | "absent" | "late"
│   ├── markedBy: String (teacherId or "QR_SYSTEM" or "FACE_SYSTEM")
│   ├── deviceId: String (anti-proxy)
│   ├── latitude: Double
│   ├── longitude: Double
│   ├── qrSessionId: String (optional)
│   └── timestamp: Long
│
├── notifications/{auto-id}
│   ├── userId: String
│   ├── title: String
│   ├── message: String
│   ├── type: String
│   └── timestamp: Long
│
└── qr_sessions/{sessionId}
    ├── sessionId: String
    ├── classId: String
    ├── date: String
    ├── teacherId: String
    ├── expiry: Long (timestamp)
    └── active: Boolean
```

---

## ✨ FEATURES SUMMARY

| Feature | Status | Notes |
|---------|--------|-------|
| Firebase Auth Login | ✅ | Email/Password with role validation |
| Student Dashboard | ✅ | Real-time attendance with circular progress |
| Teacher Dashboard | ✅ | Class cards with all action buttons |
| Admin Dashboard | ✅ | Animated stats, full management |
| Mark Attendance | ✅ | Toggle Present/Absent per student |
| QR Code Attendance | ✅ | Generate + Scan with 5-min expiry |
| Face Recognition | ✅ | ML Kit front camera detection |
| Geolocation Check | ✅ | Campus radius verification |
| Anti-Proxy Detection | ✅ | Device ID fingerprinting |
| Analytics Charts | ✅ | Pie + Line via MPAndroidChart |
| Low Attendance Alert | ✅ | Firestore notification + FCM |
| Attendance Calendar | ✅ | Color-coded present/absent days |
| PDF Export | ✅ | Generates and opens PDF report |
| Dark Mode | ✅ | Via Material DayNight theme |
| Profile + Photo Upload | ✅ | Firebase Storage integration |
| Manage Students/Teachers | ✅ | Search, edit, delete |
| Animations | ✅ | Fade, slide, scale, stagger, bounce |
| Lottie Splash | ✅ | Animated splash screen |

---

## 🎨 UI COLOR SCHEME

| Element | Color | Hex |
|---------|-------|-----|
| Primary (Student) | Indigo | `#4F46E5` |
| Teacher | Emerald | `#059669` |
| Admin | Red | `#DC2626` |
| Accent | Amber | `#F59E0B` |
| Present | Green | `#10B981` |
| Absent | Red | `#EF4444` |
| Background | Off-white | `#F8FAFC` |

---

## ⚠️ KNOWN SETUP NOTES

1. **Fonts**: Must download Poppins TTF files separately (free from Google Fonts)
2. **Lottie Animation**: Download a free attendance/education animation from https://lottiefiles.com and save as `app/src/main/res/raw/splash_animation.json`
3. **FCM Push Notifications**: Automated low-attendance push requires a Firebase Cloud Function (Node.js). The app writes to Firestore; deploy a trigger function to send FCM messages.
4. **iText PDF**: For production, ensure iText7 AGPL license compliance or use Apache PDFBox instead.
5. **Apache POI (Excel)**: Large library — consider using a lighter alternative like FastExcel if APK size is a concern.

---

## 📦 DEPENDENCIES OVERVIEW

| Library | Purpose |
|---------|---------|
| Firebase Auth | User authentication |
| Firebase Firestore | Real-time database |
| Firebase Storage | Profile photo storage |
| Firebase Messaging | Push notifications |
| ML Kit Face Detection | Face attendance |
| CameraX | Camera preview + analysis |
| ZXing (ZXing Android Embedded) | QR code generate + scan |
| MPAndroidChart | Pie + Line charts |
| Lottie | Splash/loading animations |
| CircularProgressBar | Attendance progress ring |
| MaterialCalendarView | Attendance calendar |
| Glide | Image loading/caching |
| CircleImageView | Round profile photos |
| Shimmer | Loading skeleton effect |
| iText7 | PDF generation |
| Apache POI | Excel export |

---

## 🏆 MADE FOR
College Project | Placement Portfolio | Android Developer Showcase

*SAMS demonstrates: Firebase integration, MVVM-ready architecture, Material Design 3, CameraX, ML Kit, QR code generation, geofencing, real-time listeners, animations, and PDF export — all in a single production-quality codebase.*
