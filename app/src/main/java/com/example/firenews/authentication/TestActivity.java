package com.example.firenews.authentication;

import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.tasks.Task;
import com.google.firebase.Firebase;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.crashlytics.FirebaseCrashlytics;

public class TestActivity extends AppCompatActivity {


        private final ActivityResultLauncher<GoogleSignInOptions> googleSignInLauncher =
                registerForActivityResult(new GoogleSignInContract(), this::onGoogleSignInResult
                );

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            FirebaseAuth mAuth= FirebaseAuth.getInstance();
            Task<AuthResult> task = mAuth.createUserWithEmailAndPassword("","");
            //setContentView
            //recover the button by using findViewById or viewBinding
            /*googleSignInButton.setOnClickListener((v) ->{
                GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                        .requestEmail()
                        .requestIdToken(getString(R.string.web_client_id))
                        .build();
                googleSignInLauncher.launch(gso);
            });*/

        }

        private void onGoogleSignInResult(Task<GoogleSignInAccount> googleSignInAccountTask) {
            if (googleSignInAccountTask != null) {
                try {
                    GoogleSignInAccount account = googleSignInAccountTask.getResult();
                    String token = account.getIdToken();
                    AuthCredential credential= GoogleAuthProvider.getCredential(token,null);
                    FirebaseAuth.getInstance().signInWithCredential(credential)
                            .addOnCompleteListener(this, (task) ->{
                    if (task.isSuccessful()) {
                        // Sign in success, update UI with the signed-in user's information
                        FirebaseUser user = task.getResult().getUser();
                        //updateUI(user)
                    } else {
                        // Sign in failed, display a message and update the UI
                        Log.w("TAG", "signInWithCredential:failure", task.getException());
                        Exception exception = task.getException();
                        if (exception instanceof FirebaseAuthInvalidCredentialsException) {
                            // The verification code entered was invalid
                            //displayErrorAlert(exception.message.toString())
                        }
                        // Update UI
                    }
                    });
                } catch (Exception e ) {
                    // The ApiException status code indicates the detailed failure reason.
                    // Please refer to the GoogleSignInStatusCodes class reference for more information.
                    FirebaseCrashlytics.getInstance().recordException(e);
                    Log.w("TAG", "signInResult:failed " + e.getMessage());

                }
            }
        }
}