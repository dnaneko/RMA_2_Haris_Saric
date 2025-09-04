package com.rma1.harissaric.grocerylist;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.firebase.auth.FirebaseUser;
import com.rma1.harissaric.grocerylist.viewmodel.AuthViewModel;

public class AuthActivity extends AppCompatActivity {
    private AuthViewModel authViewModel;
    private EditText inputName;
    private EditText inputEmail;
    private EditText inputPassword;
    private ProgressBar progressBar;
    private TextView tvNetworkStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        inputName = findViewById(R.id.inputName);
        inputEmail = findViewById(R.id.inputEmail);
        inputPassword = findViewById(R.id.inputPassword);
        progressBar = findViewById(R.id.progress);
        tvNetworkStatus = findViewById(R.id.tvNetworkStatus);

        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnRegister = findViewById(R.id.btnRegister);

        btnLogin.setOnClickListener(v -> doLogin());
        btnRegister.setOnClickListener(v -> doRegister());

        authViewModel.getCurrentUser().observe(this, this::onAuthenticated);
        authViewModel.getError().observe(this, this::onError);

        // Update network status
        updateNetworkStatus();
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

    private void updateNetworkStatus() {
        if (isNetworkAvailable()) {
            tvNetworkStatus.setText("✓ Online");
            tvNetworkStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        } else {
            tvNetworkStatus.setText("✗ Offline - Check your connection");
            tvNetworkStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        }
    }

    private void doLogin() {
        updateNetworkStatus();
        if (!isNetworkAvailable()) {
            Toast.makeText(this, "No internet connection. Please check your network.", Toast.LENGTH_LONG).show();
            return;
        }

        String email = inputEmail.getText().toString().trim();
        String password = inputPassword.getText().toString();
        
        if (TextUtils.isEmpty(email)) {
            inputEmail.setError("Email is required");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            inputPassword.setError("Password is required");
            return;
        }
        if (password.length() < 6) {
            inputPassword.setError("Password must be at least 6 characters");
            return;
        }
        
        setLoading(true);
        authViewModel.login(email, password);
    }

    private void doRegister() {
        updateNetworkStatus();
        if (!isNetworkAvailable()) {
            Toast.makeText(this, "No internet connection. Please check your network.", Toast.LENGTH_LONG).show();
            return;
        }

        String name = inputName.getText().toString().trim();
        String email = inputEmail.getText().toString().trim();
        String password = inputPassword.getText().toString();
        
        if (TextUtils.isEmpty(name)) {
            inputName.setError("Name is required");
            return;
        }
        if (TextUtils.isEmpty(email)) {
            inputEmail.setError("Email is required");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            inputPassword.setError("Password is required");
            return;
        }
        if (password.length() < 6) {
            inputPassword.setError("Password must be at least 6 characters");
            return;
        }
        
        setLoading(true);
        authViewModel.register(name, email, password);
    }

    private void onAuthenticated(FirebaseUser user) {
        if (user != null) {
            setLoading(false);
            startActivity(new android.content.Intent(this, HomeActivity.class));
            finish();
        }
    }

    private void onError(String message) {
        if (message != null && !message.isEmpty()) {
            setLoading(false);
            String userMessage = getErrorMessage(message);
            Toast.makeText(this, userMessage, Toast.LENGTH_LONG).show();
        }
    }

    private String getErrorMessage(String firebaseError) {
        if (firebaseError.contains("network")) {
            return "Network error. Please check your internet connection.";
        } else if (firebaseError.contains("invalid-email")) {
            return "Invalid email format";
        } else if (firebaseError.contains("user-not-found")) {
            return "No account found with this email";
        } else if (firebaseError.contains("wrong-password")) {
            return "Incorrect password";
        } else if (firebaseError.contains("weak-password")) {
            return "Password is too weak. Use at least 6 characters.";
        } else if (firebaseError.contains("email-already-in-use")) {
            return "An account with this email already exists";
        } else {
            return "Authentication failed: " + firebaseError;
        }
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        inputName.setEnabled(!loading);
        inputEmail.setEnabled(!loading);
        inputPassword.setEnabled(!loading);
        findViewById(R.id.btnLogin).setEnabled(!loading);
        findViewById(R.id.btnRegister).setEnabled(!loading);
    }
}


