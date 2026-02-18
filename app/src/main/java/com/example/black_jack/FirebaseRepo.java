package com.example.black_jack;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.HashMap;
import java.util.Map;

public class FirebaseRepo {

    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public Task<?> register(String email, String password) {
        return auth.createUserWithEmailAndPassword(email, password);
    }

    public Task<?> login(String email, String password) {
        return auth.signInWithEmailAndPassword(email, password);
    }

    public void logout() {
        auth.signOut();
    }

    public String currentUid() {
        return auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
    }

    public String currentEmail() {
        return auth.getCurrentUser() != null ? auth.getCurrentUser().getEmail() : null;
    }

    public Task<?> addScore(String uid, String result, int playerTotal, int dealerTotal) {
        Map<String, Object> doc = new HashMap<>();
        doc.put("uid", uid);
        doc.put("result", result);
        doc.put("playerTotal", playerTotal);
        doc.put("dealerTotal", dealerTotal);
        doc.put("createdAt", System.currentTimeMillis());

        return db.collection("scores").add(doc);
    }

    public Query scoresQuery(String uid) {
        return db.collection("scores")
                .whereEqualTo("uid", uid)
                .orderBy("createdAt", Query.Direction.DESCENDING);
    }
}
