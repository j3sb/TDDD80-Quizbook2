# TDDD80 Quizbook2

Git för app projektet i TDDD80

## Byga projektet
Vi har testat appen på api nivå 30 (med en Pixel 2 API 30 virtual machine). Helt enkelt clicka på "make projekt" eller "run 'app'" för att bygga det.

Vi andvänder com.android.volley:volley:1.1.1 och com.google.code.gson:gson:2.8.6 som extärna libraries.

För att starta server kör man `python ./server/server.py` men appen andvänder sig av servern som är på heroku (https://quizbook2.herokuapp.com/). Det kan vara att den "sover" så det kan ta ett litet tag första gången.