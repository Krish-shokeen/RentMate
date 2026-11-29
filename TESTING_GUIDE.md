# RentMate — Testing Guide

This guide provides instructions for running unit tests and performing end-to-end manual QA on **RentMate**.

---

## 1. Running Automated Unit Tests

Execute the unit test suite using Gradle:

```bash
./gradlew app:testDebugUnitTest
```
Or inside Android Studio:
Right-click `app/src/test/java/com/krish/rentmate` -> **Run 'Tests in 'com.krish.rentmate''**.

---

## 2. Manual End-to-End Test Plan

### Test Scenario A: Authentication & Preferences
1. Launch app -> tap **Sign Up**.
2. Register a new user (`testuser1@rentmate.com`).
3. Verify redirection to `MainDashboardActivity`.
4. Go to **Profile -> Recommendation Preferences** -> update locality to *"Sector 56"* and max budget to *₹15,000*.
5. Tap **Save Preferences**.

### Test Scenario B: Real-Time Messaging
1. Open Device A (`User A`) and Device B (`User B`).
2. On Device A, open **Roommates** -> tap `User B` -> tap **Message**.
3. Type *"Hey, is the apartment still available?"* and tap Send.
4. On Device B, open **Messages** icon in top header -> observe instant real-time message notification and unread badge.
5. Open chat on Device B -> reply *"Yes, it is available!"*. Observe real-time update on Device A.

### Test Scenario C: Rent & Expense Splitting
1. Go to **Expenses** tab on Dashboard.
2. Tap **Manage Rent** -> enter Monthly Rent *₹12,000* and Due Day *5* -> tap **Save Rent Record**.
3. Tap **Record Payment** -> enter Payer *"Krish"*, Receiver *"Landlord"*, Amount *₹6,000*, Method *"UPI"* -> tap **Record Offline Payment**.
4. Verify overall Financial Dashboard totals and transaction history update accurately.
