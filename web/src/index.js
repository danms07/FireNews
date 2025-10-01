import { initializeApp } from 'firebase/app'
import { getAuth, signInWithPopup, signInWithRedirect, getRedirectResult,OAuthProvider } from 'firebase/auth'
import {getToken, initializeAppCheck, ReCaptchaV3Provider} from "firebase/app-check";



const firebaseConfig = {
    apiKey: "AIzaSyDX2ox8hSp64vGc7CxsWR7pAcVUmSdbQMo",
    authDomain: "firenews-92f91.firebaseapp.com",
    databaseURL: "https://firenews-92f91-default-rtdb.firebaseio.com",
    projectId: "firenews-92f91",
    storageBucket: "firenews-92f91.appspot.com",
    messagingSenderId: "1074764944081",
    appId: "1:1074764944081:web:6e5818ceff1b6c568e2bf0",
    measurementId: "G-CP9Q1SSMLN"
};



document.addEventListener('DOMContentLoaded', function() {
  // Initialize Firebase
const app = initializeApp(firebaseConfig);
const auth = getAuth()

const appCheck = initializeAppCheck(app, {
  provider: new ReCaptchaV3Provider('6LdDhKAqAAAAAJCoPhjOvg7haJtWqUcT7zgK3OUm'),
  isTokenAutoRefreshEnabled: true
  });

  getAppCheckToken(appCheck);
});



    /*const provider = new OAuthProvider('oidc.linkedin');
    provider.addScope('profile');
    provider.addScope('email');
    provider.addScope('openid');
signInWithRedirect(auth, provider);*/

async function getAppCheckToken(appCheck){
  let appCheckTokenResponse;
  try {
      appCheckTokenResponse = await getToken(appCheck, /* forceRefresh= */ true);
      console.log("ObtainedToken: ",appCheckTokenResponse.token);
  } catch (err) {
    console.log("Error getting App Check token", err);
      return;
  }
}

/*getRedirectResult(auth)
  .then((result) => {
    // User is signed in.
    // IdP data available in result.additionalUserInfo.profile.

    // Get the OAuth access token and ID Token
    console.log(result)
  })
  .catch((error) => {
    console.log(error);
  });*/
    /*try{
        const result = await signInWithPopup(auth, provider)
        console.log('result', result)
    }catch(e){
        console.log(e);
    }*/
    
    //const credential = OAuthProvider.credentialFromResult(result)
    //const idToken = credential?.idToken
    


