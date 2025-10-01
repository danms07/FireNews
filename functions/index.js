const functions = require("firebase-functions");
const fetch = require("node-fetch");

const { onCall } = require("firebase-functions/v2/https");
const { getAuth } = require("firebase-admin/auth")
const { onRequest } = require("firebase-functions/v2/https");
const admin = require('firebase-admin');
admin.initializeApp();




exports.fetchBySource = functions.https.onRequest(async (req, res) => {
  //const sources=["cnn-es","el-mundo","infobae","la-nacion","marca"];

  const sources = ["cnn-es", "el-mundo"];
  sources.forEach(source => {
    const query = 'sources=' + source
    getNews(query)
      .then(result => {
        writeNewsInDB(source, result.articles);

      })
      .catch(err => { throw err });
  });
  res.send('ok');
});

const getNews = (query) => {
  let url = `https://newsapi.org/v2/top-headlines?apiKey=${process.env.NEWS_API_KEY}&${query}`;
  return fetch(url)
    .then(res => res.json())
}

const writeNewsInDB = (source, articles) => {
  const ref = admin.database().ref('/sources/' + source + '/');
  articles.forEach(article => {
    //delete article.source;
    article.source = article.source.name
    const reference = ref.push()
    article.id = reference.key
    reference.set(article);
  });
}

const axios = require('axios').default;

exports.getIdToken = onCall(async (request) => {
  const authCode = request.data.authCode;
  const qs = require('qs');
  const params = qs.stringify({
    grant_type: "authorization_code",
    code: authCode,
    client_id: process.env.CLIENT_ID,
    client_secret: process.env.MY_CLIENT_SECRET,
    redirect_uri: process.env.MY_REDIRECT_URI
  })
  try {
    const response = await axios.post(process.env.EXCHANGE_URL, params);
    const idToken = response.data.id_token;
    console.log({ response });
    if (idToken) {
      const decoded = decodeUserInfo(idToken);
      const uid = decoded.sub;
      delete decoded.sub;
      try {
        const customToken = await getAuth().createCustomToken(uid, decoded);
        console.log({ customToken });
        return { idToken: customToken };

      } catch (error) {
        console.log('Error creating custom token:', error);
        throw new functions.https.HttpsError('Error creating custom token', error);
      };
    }
  } catch (error_1) {
    console.log(error_1);
  }
});

exports.getLinkedInToken = onCall(async (request) => {
  const authCode = request.data.authCode;
  const qs = require('qs');
  const params = qs.stringify({
    grant_type: "authorization_code",
    code: authCode,
    client_id: process.env.CLIENT_ID,
    client_secret: process.env.MY_CLIENT_SECRET,
    redirect_uri: process.env.MY_REDIRECT_URI
  })
  try {
    const response = await axios.post(process.env.EXCHANGE_URL, params);
    const idToken = response.data.id_token;
    console.log({ response });
    const info = await decodeUserInfo(idToken);
    
    if (idToken) {
      return { idToken: idToken };
    }
  } catch (error_1) {
    console.log(error_1);
    throw new functions.https.HttpsError('Error retrieving token', error_1);
  }
});

const decodeUserInfo = (idToken) => {
  const jwt_decode = require('jwt-decode');
  const decoded = jwt_decode(idToken);
  console.log(decoded)
  return {
    name: decoded.name,
    given_name: decoded.given_name,
    family_name: decoded.family_name,
    picture: decoded.picture,
    sub: decoded.sub
  }
};















