package com.example.firenews.authentication;

import android.content.Context;
import android.content.Intent;

import androidx.activity.result.contract.ActivityResultContract;
import androidx.annotation.NonNull;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.tasks.Task;

public class GoogleSignInContract extends ActivityResultContract<GoogleSignInOptions, Task<GoogleSignInAccount>> {
    @NonNull
    @Override
    public Intent createIntent(@NonNull Context context, GoogleSignInOptions input) {
        GoogleSignInClient mGoogleSignInClient = GoogleSignIn.getClient(context, input);
        return mGoogleSignInClient.getSignInIntent();
    }

    @Override
    public Task<GoogleSignInAccount> parseResult(int resultCode, Intent intent) {
        return GoogleSignIn.getSignedInAccountFromIntent(intent);
    }
}