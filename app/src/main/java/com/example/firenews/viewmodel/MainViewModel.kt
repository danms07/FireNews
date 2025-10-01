package com.example.firenews.viewmodel

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.firenews.Navigator
import com.example.firenews.adapter.NewsAdapter
import com.example.firenews.model.Article
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.auth.auth
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.crashlytics.crashlytics
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.Logger
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import java.util.Date

class MainViewModel:ViewModel(), ValueEventListener {
    var navigator:Navigator?=null
    //private val firebaseAnalytics = Firebase.analytics
    private val _news=MutableLiveData<MutableList<Article>>().apply {
        value= mutableListOf()
    }
    val news:LiveData<MutableList<Article>>
    get() {return _news}
    //
    var recyclerAdapter: NewsAdapter
    init{
        val database= Firebase.database
        //database.setLogLevel(Logger.Level.DEBUG)
        val sourceRef=database.getReference("/sources/")
        sourceRef.addValueEventListener(this)
        recyclerAdapter=NewsAdapter(this)
    }

    override fun onDataChange(snapshot: DataSnapshot) {
        val sources=snapshot.children
        val newsArticles:MutableList<Article> = mutableListOf()
        sources.forEach {source ->
            val articles=source.children
            articles.forEach { articleSnapshot->
                val article =articleSnapshot.getValue(Article::class.java)
                if(article is Article)
                    newsArticles.add(article)
            }

        }
        newsArticles.shuffle()
        _news.value?.addAll(newsArticles)
        _news.postValue(_news.value)
    }

    override fun onCancelled(error: DatabaseError) {
        navigator?.displayMessage("Failed to retrieve the news: ${error.message}")
        Log.e("DB Error",error.toString())
        val dbInstance=FirebaseApp.getInstance().options.databaseUrl
        val user=Firebase.auth.currentUser

        val crashlytics=FirebaseCrashlytics.getInstance()
        crashlytics.setCustomKey("user",user!!.uid)
        crashlytics.setCustomKey("db",dbInstance!!)
        crashlytics.recordException(error.toException())
    }

    fun writeOnDb(){
        val database= Firebase.database
        val user=Firebase.auth.currentUser
        val uid= user?.uid ?: "test"
        database.getReference().child(uid).setValue(Date().time.toString()).addOnFailureListener { e->
            Log.e("Database",e.toString())
        }

    }

    fun onItemClick(article:Article){
        val bundle=Bundle().apply {
            putString("title",article.title)
            putString("id",article.id)
            putString("source", article.source)
        }
        //firebaseAnalytics.logEvent("article_click",bundle)
        val url=article.url
        if(url!=null) navigator?.loadUrl(url)
    }

    fun getAppCheckToken() {
        FirebaseAppCheck.getInstance().getAppCheckToken(true).addOnSuccessListener {
            val token=it.token
            Log.i("AppCheck", "Successfully fetched App Check Token: $token")
        }
            .addOnFailureListener{
                Firebase.crashlytics.recordException(it)
            }
    }
}