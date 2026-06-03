/**
 * SAMS Firebase Cloud Functions
 * Deploy with: firebase deploy --only functions
 *
 * Prerequisites:
 *   npm install -g firebase-tools
 *   firebase login
 *   firebase init functions   (choose JavaScript, install deps)
 *   paste this file into functions/index.js
 */

const functions = require("firebase-functions");
const admin = require("firebase-admin");
admin.initializeApp();

const db = admin.firestore();
const messaging = admin.messaging();

// ─── Trigger: When attendance record is created/updated ───────────────────────
exports.onAttendanceWritten = functions.firestore
    .document("attendance/{recordId}")
    .onWrite(async (change, context) => {
        const after = change.after.exists ? change.after.data() : null;
        if (!after) return null;

        const { studentId, classId, className } = after;
        if (!studentId || !classId) return null;

        // Compute attendance % for this student in this class
        const snapshot = await db.collection("attendance")
            .where("studentId", "==", studentId)
            .where("classId", "==", classId)
            .get();

        let total = 0, present = 0;
        snapshot.forEach(doc => {
            total++;
            if (doc.data().status === "present") present++;
        });

        if (total < 3) return null; // Not enough data yet

        const percentage = (present / total) * 100;
        const LOW_THRESHOLD = 75.0;
        const CRITICAL_THRESHOLD = 60.0;

        if (percentage >= LOW_THRESHOLD) return null; // All good

        // Fetch student FCM token
        const userDoc = await db.collection("users").doc(studentId).get();
        if (!userDoc.exists) return null;

        const userData = userDoc.data();
        const fcmToken = userData.fcmToken;
        const studentName = userData.name || "Student";

        const isCritical = percentage < CRITICAL_THRESHOLD;
        const title = isCritical
            ? "🚨 Critical Attendance Alert!"
            : "⚠️ Low Attendance Warning";
        const body = `Your attendance in ${className || classId} is ${percentage.toFixed(1)}%. ` +
            (isCritical
                ? "You may be debarred from exams!"
                : "Minimum required is 75%. Please attend classes.");

        // Store in Firestore notifications
        await db.collection("notifications").add({
            userId: studentId,
            title,
            message: body,
            type: isCritical ? "critical_attendance" : "low_attendance",
            classId,
            percentage: Math.round(percentage * 10) / 10,
            timestamp: Date.now(),
            read: false,
        });

        // Send FCM push notification if token exists
        if (fcmToken) {
            const message = {
                token: fcmToken,
                notification: { title, body },
                data: {
                    type: "attendance_alert",
                    classId,
                    percentage: String(percentage.toFixed(1)),
                },
                android: {
                    priority: "high",
                    notification: {
                        channelId: "attendance_alerts",
                        color: isCritical ? "#EF4444" : "#F59E0B",
                        sound: "default",
                    },
                },
            };
            try {
                await messaging.send(message);
                console.log(`FCM sent to ${studentName}: ${percentage.toFixed(1)}%`);
            } catch (err) {
                console.error("FCM error:", err.message);
            }
        }

        return null;
    });

// ─── Scheduled: Daily attendance summary at 8 PM ──────────────────────────────
exports.dailyAttendanceSummary = functions.pubsub
    .schedule("0 20 * * *")
    .timeZone("Asia/Kolkata")
    .onRun(async (context) => {
        const today = new Date().toISOString().split("T")[0]; // yyyy-MM-dd

        const todayAttendance = await db.collection("attendance")
            .where("date", "==", today)
            .get();

        const studentMap = {};
        todayAttendance.forEach(doc => {
            const { studentId, classId, status } = doc.data();
            if (!studentMap[studentId]) studentMap[studentId] = { present: 0, total: 0 };
            studentMap[studentId].total++;
            if (status === "present") studentMap[studentId].present++;
        });

        console.log(`Daily summary: ${Object.keys(studentMap).length} students processed for ${today}`);
        return null;
    });

// ─── HTTP: Get student attendance summary (callable from app) ─────────────────
exports.getAttendanceSummary = functions.https.onCall(async (data, context) => {
    if (!context.auth) {
        throw new functions.https.HttpsError("unauthenticated", "Must be signed in.");
    }

    const studentId = data.studentId || context.auth.uid;
    const snapshot = await db.collection("attendance")
        .where("studentId", "==", studentId)
        .get();

    const classMap = {};
    snapshot.forEach(doc => {
        const { classId, className, status } = doc.data();
        if (!classMap[classId]) {
            classMap[classId] = { className, present: 0, total: 0 };
        }
        classMap[classId].total++;
        if (status === "present") classMap[classId].present++;
    });

    const summary = Object.entries(classMap).map(([classId, v]) => ({
        classId,
        className: v.className,
        present: v.present,
        total: v.total,
        percentage: v.total > 0 ? ((v.present / v.total) * 100).toFixed(1) : "0.0",
        isLow: v.total > 0 && (v.present / v.total) * 100 < 75,
    }));

    return { summary };
});
