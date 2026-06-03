package com.sams.attendance.activities;

import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.sams.attendance.R;
import com.sams.attendance.utils.FirebaseManager;
import com.sams.attendance.utils.SessionManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class NotificationsActivity extends AppCompatActivity {
    private RecyclerView rvNotifications;
    private View loadingView, emptyState;
    private FirebaseManager firebaseManager;
    private SessionManager sessionManager;
    private List<Map<String, Object>> notifList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);
        firebaseManager = FirebaseManager.getInstance();
        sessionManager = SessionManager.getInstance(this);

        rvNotifications = findViewById(R.id.rvNotifications);
        loadingView = findViewById(R.id.loadingView);
        emptyState = findViewById(R.id.emptyState);

        rvNotifications.setLayoutManager(new LinearLayoutManager(this));
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        loadNotifications();
    }

    private void loadNotifications() {
        loadingView.setVisibility(View.VISIBLE);
        firebaseManager.getDb()
                .collection(FirebaseManager.COLLECTION_NOTIFICATIONS)
                .whereEqualTo("userId", sessionManager.getUserId())
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(50)
                .get()
                .addOnSuccessListener(snapshots -> {
                    notifList.clear();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        notifList.add(doc.getData());
                    }
                    loadingView.setVisibility(View.GONE);
                    emptyState.setVisibility(notifList.isEmpty() ? View.VISIBLE : View.GONE);
                    rvNotifications.setVisibility(notifList.isEmpty() ? View.GONE : View.VISIBLE);
                    // Simple adapter inline
                    rvNotifications.setAdapter(new androidx.recyclerview.widget.RecyclerView.Adapter<androidx.recyclerview.widget.RecyclerView.ViewHolder>() {
                        @Override
                        public androidx.recyclerview.widget.RecyclerView.ViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
                            android.widget.TextView tv = new android.widget.TextView(parent.getContext());
                            tv.setPadding(48, 32, 48, 32);
                            tv.setTextSize(14f);
                            return new androidx.recyclerview.widget.RecyclerView.ViewHolder(tv) {};
                        }
                        @Override
                        public void onBindViewHolder(androidx.recyclerview.widget.RecyclerView.ViewHolder holder, int position) {
                            Map<String, Object> notif = notifList.get(position);
                            String title = (String) notif.get("title");
                            String msg = (String) notif.get("message");
                            ((android.widget.TextView) holder.itemView).setText((title != null ? title + "\n" : "") + (msg != null ? msg : ""));
                        }
                        @Override
                        public int getItemCount() { return notifList.size(); }
                    });
                });
    }
}
