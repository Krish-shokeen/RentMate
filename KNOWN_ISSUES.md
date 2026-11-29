# RentMate — Known Issues & System Limitations

---

## 1. Firebase Cloud Messaging (FCM) Cross-Device Push Notifications
* **Behavior**: In-app real-time chat updates and local bill notifications work instantly. Background cross-device FCM push notifications require an external trusted backend server (e.g. Firebase Cloud Functions Node.js environment listening to Firestore `onCreate` events) to call FCM v1 HTTP API with service credentials.
* **Status**: Client application registers FCM device tokens in Firestore (`users/{uid}/devices/{token}`). Backend trigger setup is documented for future server deployment.

## 2. Online Payment Gateway (Razorpay)
* **Behavior**: Offline payment recording (Cash, UPI, Bank Transfer) is fully functional and saved to Firestore.
* **Status**: Razorpay SDK architecture and webhook signature verification placeholder exists in `PaymentGatewayHelper.java`. Client credentials are not hardcoded per security guidelines.
