package com.rma1.harissaric.grocerylist.viewmodel;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.rma1.harissaric.grocerylist.data.Repository;
import com.rma1.harissaric.grocerylist.data.local.User;

public class AuthViewModel extends AndroidViewModel {
    private static final String TAG = "AuthViewModel";
    private final Repository repository;
    private final FirebaseAuth firebaseAuth;

    private final MutableLiveData<FirebaseUser> currentUserLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application application) {
        super(application);
        this.repository = new Repository(application.getApplicationContext());
        this.firebaseAuth = FirebaseAuth.getInstance();
        currentUserLiveData.setValue(firebaseAuth.getCurrentUser());
        
        // Add auth state listener
        firebaseAuth.addAuthStateListener(new FirebaseAuth.AuthStateListener() {
            @Override
            public void onAuthStateChanged(@NonNull FirebaseAuth firebaseAuth) {
                FirebaseUser user = firebaseAuth.getCurrentUser();
                Log.d(TAG, "Auth state changed: " + (user != null ? user.getUid() : "null"));
                currentUserLiveData.postValue(user);
            }
        });
    }

    public LiveData<FirebaseUser> getCurrentUser() {
        return currentUserLiveData;
    }

    public LiveData<String> getError() {
        return errorLiveData;
    }

    public void login(String email, String password) {
        Log.d(TAG, "Attempting login for: " + email);
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(new OnSuccessListener<AuthResult>() {
                    @Override
                    public void onSuccess(AuthResult authResult) {
                        Log.d(TAG, "Login successful for: " + authResult.getUser().getUid());
                        currentUserLiveData.postValue(authResult.getUser());
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Login failed: " + e.getMessage(), e);
                        errorLiveData.postValue(e.getMessage());
                    }
                });
    }

    public void register(String name, String email, String password) {
        Log.d(TAG, "Attempting registration for: " + email);
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    Log.d(TAG, "Registration successful for: " + user.getUid());
                    currentUserLiveData.postValue(user);

                    if (user != null) {
                        // Save to local DB
                        User profile = new User();
                        profile.userId = user.getUid();
                        profile.name = name;
                        profile.email = user.getEmail();
                        profile.preferencesJson = "{}";
                        try {
                            repository.upsertUser(profile);
                            Log.d(TAG, "User profile saved to local database");
                        } catch (Exception e) {
                            Log.e(TAG, "Failed to save user profile: " + e.getMessage(), e);
                        }

                        // Update FirebaseAuth profile (so getDisplayName() works)
                        user.updateProfile(new com.google.firebase.auth.UserProfileChangeRequest.Builder()
                                        .setDisplayName(name)
                                        .build())
                                .addOnSuccessListener(aVoid -> Log.d(TAG, "FirebaseAuth profile updated with displayName"))
                                .addOnFailureListener(e -> Log.e(TAG, "Failed to update FirebaseAuth profile: " + e.getMessage()));
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Registration failed: " + e.getMessage(), e);
                    errorLiveData.postValue(e.getMessage());
                });
    }

    public void logout() {
        Log.d(TAG, "Logging out...");
        firebaseAuth.signOut();
        currentUserLiveData.postValue(null);
    }

}


