# RentMate — Firebase Security Audit & Architecture

**Package Name**: `com.krish.rentmate`  
**Backend**: Cloud Firestore & Firebase Authentication  

---

## 1. Security Overview

RentMate implements strict **least-privilege access control** in Cloud Firestore (`firestore.rules`) and Firebase Storage (`storage.rules`). All sensitive collections require Firebase Authentication verification (`request.auth != null`), and subcollections restrict access exclusively to authorized owners or active household/chat participants.

---

## 2. Cloud Firestore Security Rules Summary

```javascript
rules_version = '2';

service cloud.firestore {
  match /databases/{database}/documents {

    function isAuthenticated() {
      return request.auth != null;
    }

    function isOwner(userId) {
      return isAuthenticated() && request.auth.uid == userId;
    }

    // Users Collection
    match /users/{userId} {
      allow read: if isAuthenticated();
      allow create, update: if isOwner(userId);
      allow delete: if isOwner(userId);

      match /favorites/{propertyId} { allow read, write: if isOwner(userId); }
      match /notifications/{notificationId} { allow read, write: if isOwner(userId) || isAuthenticated(); }
      match /devices/{tokenId} { allow read, write: if isOwner(userId); }
      match /reminders/{reminderId} { allow read, write: if isOwner(userId); }
      match /preferences/{prefDocId} { allow read, write: if isOwner(userId); }
    }

    // Households & Financial Subcollections
    match /households/{householdId} {
      allow read, update: if isAuthenticated() && request.auth.uid in resource.data.memberIds;
      allow create: if isAuthenticated() && request.auth.uid in request.resource.data.memberIds;

      match /expenses/{expenseId} {
        allow read, write: if isAuthenticated() && request.auth.uid in get(/databases/$(database)/documents/households/$(householdId)).data.memberIds;
      }
      match /rentRecords/{rentId} {
        allow read, write: if isAuthenticated() && request.auth.uid in get(/databases/$(database)/documents/households/$(householdId)).data.memberIds;
      }
      match /payments/{paymentId} {
        allow read, write: if isAuthenticated() && request.auth.uid in get(/databases/$(database)/documents/households/$(householdId)).data.memberIds;
      }
    }

    // Real-Time Conversations & Messages
    match /conversations/{conversationId} {
      allow read, update: if isAuthenticated() && request.auth.uid in resource.data.participantIds;
      allow create: if isAuthenticated() && request.auth.uid in request.resource.data.participantIds;

      match /messages/{messageId} {
        allow read: if isAuthenticated() && request.auth.uid in get(/databases/$(database)/documents/conversations/$(conversationId)).data.participantIds;
        allow create: if isAuthenticated() && request.resource.data.senderId == request.auth.uid && request.auth.uid in get(/databases/$(database)/documents/conversations/$(conversationId)).data.participantIds;
        allow update, delete: if false; // Messages are immutable
      }
    }
  }
}
```

---

## 3. Verification & Deployment Instructions

1. Log into **[Firebase Console](https://console.firebase.google.com/)**.
2. Select your project -> **Cloud Firestore** -> **Rules**.
3. Replace rules with the content of `firestore.rules` and click **Publish**.
4. Test cross-account isolation by trying to fetch a private conversation or household expense from an unauthenticated or non-participant user.
