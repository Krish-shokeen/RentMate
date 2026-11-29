package com.krish.rentmate.repositories;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.krish.rentmate.models.NotificationModel;
import com.krish.rentmate.models.ReportModel;

import java.util.ArrayList;
import java.util.List;

public class ReportRepository {

    private static ReportRepository instance;

    private ReportRepository() {}

    public static synchronized ReportRepository getInstance() {
        if (instance == null) {
            instance = new ReportRepository();
        }
        return instance;
    }

    public void submitReport(ReportModel report, RepositoryCallback<Void> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            String id = report.getReportId() != null ? report.getReportId() : "rep_" + System.currentTimeMillis();
            report.setReportId(id);

            db.collection("reports").document(id)
                    .set(report)
                    .addOnSuccessListener(aVoid -> {
                        // Notification for reporter
                        NotificationModel notif = new NotificationModel(
                                "notif_" + System.currentTimeMillis(),
                                report.getReporterId(),
                                "Report Received",
                                "Your report regarding '" + report.getCategory() + "' has been received and is under review.",
                                "reports",
                                id
                        );
                        NotificationRepository.getInstance().saveNotification(notif, null);

                        if (callback != null) callback.onSuccess(null);
                    })
                    .addOnFailureListener(e -> {
                        if (callback != null) callback.onError(e.getLocalizedMessage());
                    });
        } catch (Exception e) {
            if (callback != null) callback.onError("Firebase error.");
        }
    }

    public void getPendingReports(RepositoryCallback<List<ReportModel>> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("reports")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .get()
                    .addOnSuccessListener(snapshots -> {
                        List<ReportModel> list = new ArrayList<>();
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            ReportModel r = doc.toObject(ReportModel.class);
                            if (r != null) {
                                r.setReportId(doc.getId());
                                list.add(r);
                            }
                        }
                        callback.onSuccess(list);
                    })
                    .addOnFailureListener(e -> callback.onSuccess(new ArrayList<>()));
        } catch (Exception e) {
            callback.onSuccess(new ArrayList<>());
        }
    }

    public void updateReportStatus(String reportId, String reporterId, String status, String adminNotes, RepositoryCallback<Void> callback) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("reports").document(reportId)
                    .update("status", status, "adminNotes", adminNotes, "updatedAt", System.currentTimeMillis())
                    .addOnSuccessListener(aVoid -> {
                        // Notification for reporter
                        NotificationModel notif = new NotificationModel(
                                "notif_" + System.currentTimeMillis(),
                                reporterId,
                                "Report Resolved: " + status,
                                "Your report has been updated to: " + status + ".",
                                "reports",
                                reportId
                        );
                        NotificationRepository.getInstance().saveNotification(notif, null);

                        if (callback != null) callback.onSuccess(null);
                    })
                    .addOnFailureListener(e -> {
                        if (callback != null) callback.onError(e.getLocalizedMessage());
                    });
        } catch (Exception e) {
            if (callback != null) callback.onError("Firebase error.");
        }
    }
}