# 🩸 Blood Donation App

An Android application that connects blood donors with people who urgently need blood. Users can register as donors, search for donors by blood group and city, and post blood requests.

## 🚀 Features

- User registration and login (Firebase Authentication)
- Donor profile with blood group, and contact number
- Search donors by blood group 
- Post and view blood requests
- Call a donor directly from the app
- Donor availability status

## 🛠️ Tech Stack

- **Language:** Kotlin
- **IDE:** Android Studio
- **Backend:** Firebase Authentication and Firestore
- **UI:** XML layouts, Material Design

## ⚙️ How to Run

1. Clone the repository
   ```bash
   git clone https://github.com/himanshitrivedi21/blood-donation-app.git
   ```
2. Open the project in **Android Studio** and wait for Gradle sync to finish.
3. Create a project in [Firebase Console](https://console.firebase.google.com) and add an Android app with your package name.
4. Download `google-services.json` and place it in the `app` folder.
5. In Firebase, enable **Email/Password** under Authentication and create a **Firestore Database**.
6. Click **Run ▶** on an emulator or a real phone.

## 📁 Project Structure

```
BloodDonationApp/
├── app/
│   └── src/main/
│       ├── java/        # Activities and logic
│       └── res/         # Layouts, images, strings
├── build.gradle.kts
└── README.md
```

## 🔮 Future Improvements

- Push notifications for urgent requests
- Google Maps to find nearby donors
- Nearby blood banks list

