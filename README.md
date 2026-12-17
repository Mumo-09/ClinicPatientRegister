# Afya Bora Health Centre - Patient Registration System 🏥

A native Android application built in **Java** with **Google Cloud Firestore** to digitize patient records for county health clinics. Designed for reception desk and ward staff to register patients, update details, search records, and view a live, real-time register of admitted and outpatient clinic records.

---

## 🌟 Key Features

* **Patient Registration (Create):**
  * Validated input fields (Patient ID, Full Name, Gender, Age, Phone, Ward, Admitted Status).
  * Enforces `P` + 4-digit ID format (e.g., `P0001`).
  * Prevents duplicate patient ID creation using Firestore transactions.
* **Patient Search & Auto-Fill (Read):**
  * Search by Patient ID to automatically populate form fields for quick viewing.
* **Update Patient Details (Update):**
  * Edit and update patient information in Cloud Firestore with real-time feedback.
* **Delete Patient Record (Delete):**
  * Remove patient records safely with a modal confirmation dialog.
* **Real-time Live Register (RecyclerView):**
  * Displays all registered patients in real-time powered by Firestore `SnapshotListener`.
* **Dynamic Filtering (Bonus Extension):**
  * Filter live patient list by **Ward** (*Outpatient, Maternity, Paediatrics, Surgical*).
  * Filter list by **Admitted Status** (*Currently Admitted only*).

---

## 🛠️ Data Model & Input Specification

Data is stored as individual documents in Cloud Firestore under the `patients` collection:

| Field Name | Data Type | UI Widget | Validation Rules |
| :--- | :--- | :--- | :--- |
| `patientId` | `String` | `EditText` | Document ID, format `P` + 4 digits (e.g., `P0001`) |
| `fullName` | `String` | `EditText` | Required, at least 3 characters |
| `gender` | `String` | `RadioGroup` | `Female` or `Male` |
| `age` | `int` | `EditText` (Number) | Integer between `0` and `120` |
| `phone` | `String` | `EditText` (Phone) | 10 digits starting with `07` or `01` |
| `ward` | `String` | `Spinner` | `Outpatient`, `Maternity`, `Paediatrics`, `Surgical` |
| `admitted` | `boolean` | `Switch` | `true` if currently admitted |

---

## 📱 Tech Stack & Libraries

* **Language:** Java (JDK 17)
* **Target SDK:** Android 16 (API 36) / Min SDK: API 24
* **UI Components:** `AppCompat`, `MaterialComponents`, `RecyclerView`, `ScrollView`, Custom `Spinner` Layouts
* **Database & Cloud Backend:** Google Cloud Firestore (`firebase-firestore`)
* **Build System:** Gradle (Kotlin DSL)

---

## 🔒 Firestore Security Rules

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /patients/{patientId} {
      // Allow read access for clinic staff
      allow read: if true;

      // Validate schema and constraints on writes
      allow write: if request.resource.data.age is int
                   && request.resource.data.age >= 0
                   && request.resource.data.age <= 120
                   && request.resource.data.fullName is string
                   && request.resource.data.fullName.size() >= 3
                   && request.resource.data.phone.matches('(07|01)[0-9]{8}');
    }
  }
}
