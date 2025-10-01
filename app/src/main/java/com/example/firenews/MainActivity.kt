package com.example.firenews

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import coil.load
import com.example.firenews.authentication.LoginActivity
import com.example.firenews.databinding.MainBinding
import com.example.firenews.databinding.ProfileBinding
import com.example.firenews.viewmodel.MainViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.oss.licenses.OssLicensesMenuActivity
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.crashlytics.crashlytics
import com.google.firebase.messaging.FirebaseMessaging


class MainActivity : AppCompatActivity(), Navigator {

    private lateinit var binding: MainBinding
    private lateinit var viewModel: MainViewModel

    // Declare the launcher at the top of your Activity/Fragment:
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { isGranted: Boolean ->
        if (isGranted) {
            Log.d("Notifications","Permission granted")
            fetchPushToken()
        } else {
            Log.d("Notifications","The app will not show notifications")
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!isSignedUser()) {
            jumpToLogin()
        }
        supportActionBar?.apply {
            setDisplayUseLogoEnabled(true)
            setIcon(R.drawable.ic_action_bar)
            setDisplayShowHomeEnabled(true)
            elevation = 12.0f
        }
        binding = MainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        /*viewModel.news.observe(this){articles->
            articles.forEach { article->
                addRecord(article.title?:"empty")
            }
        }*/
        val user = Firebase.auth.currentUser
        if (user != null) {
            val data=user.providerData
            for(item in data){
                Log.e("AuthProvider","Provider: ${item.providerId}")
                if(item.providerId==GoogleAuthProvider.PROVIDER_ID){
                    showWelcomeMessage(user)
                }
            }

            if(user.isEmailVerified) Toast.makeText(this, "Email verified", Toast.LENGTH_SHORT).show()
        }
        viewModel.navigator = this
        binding.recyclerNews.adapter = viewModel.recyclerAdapter
        viewModel.news.observe(this) { articles ->
            viewModel.recyclerAdapter.onDataChanged(articles)
        }
    }

    private fun showWelcomeMessage(user: FirebaseUser) {
        val photoUri=user.photoUrl
        val name=user.displayName
        val binding=ProfileBinding.inflate(layoutInflater)
        binding.profilePic.load(photoUri)
        binding.userName.text=name

        AlertDialog.Builder(this)
            .setCancelable(true)
            .setView(binding.root)
            .create()
            .show()
    }

    override fun onResume() {
        super.onResume()
        lookForDynamicLinks()
        //logUserToken()
        enableNotifications()
    }

    private fun enableNotifications() {
        // This is only necessary for API level >= 33 (TIRAMISU)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                fetchPushToken()
                Log.d("Notifications","Permission granted")
            } else if (shouldShowRequestPermissionRationale(android.Manifest.permission.POST_NOTIFICATIONS)) {
                // TODO: display an educational UI explaining to the user the features that will be enabled
                //       by them granting the POST_NOTIFICATION permission. This UI should provide the user
                //       "OK" and "No thanks" buttons. If the user selects "OK," directly request the permission.
                //       If the user selects "No thanks," allow the user to continue without notifications.
                requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            } else {
                // Directly ask for the permission
                requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun fetchPushToken(){
        FirebaseMessaging.getInstance().token.addOnCompleteListener(OnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("Notifications", "Fetching FCM registration token failed", task.exception)
                return@OnCompleteListener
            }

            // Get new FCM registration token
            val token = task.result
            Log.e("Token",token)
        })
    }

    private fun logUserToken() {
        val user=Firebase.auth.currentUser
        user?.getIdToken(true)?.addOnSuccessListener {
            val token=it.token
            token?.let {
                Log.e("CurrentToken",token)
                Firebase.crashlytics.recordException(Throwable(token))
            }
        }
    }


    private fun isSignedUser(): Boolean {
        val auth = Firebase.auth
        val user = auth.currentUser
        Log.e("user", "${user?.email} verified? ${user?.isEmailVerified}")
        return user != null
    }

    private fun jumpToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        MenuInflater(this).inflate(R.menu.menu_main, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.logout_menu -> {
                val auth = Firebase.auth
                val user=auth.currentUser
                if(user!=null){
                    val data=user.providerData
                    for(element in data){
                        if(element.providerId==GoogleAuthProvider.PROVIDER_ID){
                            googleSignOut()
                        }
                    }
                    auth.signOut()
                }

                jumpToLogin()
            }

            R.id.crash -> {
                //throw RuntimeException("Test Crash from menu")
                startActivity(Intent(this,MainActivity2::class.java))
            }

            R.id.license_item -> {
                startActivity(Intent(this, OssLicensesMenuActivity::class.java))
            }

            R.id.write ->{
                viewModel.writeOnDb()
            }

            R.id.appcheck ->{
                viewModel.getAppCheckToken()
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private fun googleSignOut() {
        val availability= GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(this)
        if(availability== ConnectionResult.SUCCESS){
            //Sign Out
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build()
            val client = GoogleSignIn.getClient(this,gso)

            client.signOut()
                .addOnCompleteListener{
                    Log.e("Google", "SignOut complete")
                }
        }
    }




    override fun loadUrl(url: String) {
        val intent = Intent(this, WebViewActivity::class.java)
        intent.putExtra(WebViewActivity.URL, url)
        startActivity(intent)
    }

    override fun displayMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun lookForDynamicLinks() {
        //TODO: Migrate to Hosting links
    }

    private fun verifyEmail(emailVerificationCode: String) {
        Firebase.auth.checkActionCode(emailVerificationCode).addOnSuccessListener {
            Firebase.auth.applyActionCode(emailVerificationCode).addOnSuccessListener {
                val user = Firebase.auth.currentUser
                user?.reload()//Force a refresh on the access token to get the latest value of isEmailVerified
            }
                .addOnFailureListener {
                    Log.e("EmailVerification", "Email verification error $it")
                }
        }
            .addOnFailureListener {
                Log.e("EmailVerification", "Action code check error $it")
                //Consider to send a new email verification message
            }

    }
}