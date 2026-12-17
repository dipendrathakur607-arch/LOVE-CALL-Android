# LOVE CALL Android project

यह Android Studio source project है — APK नहीं। इसमें LOVE CALL नाम, Compose UI और Firebase Phone OTP login का शुरुआती ढाँचा है।

## जरूरी बात
इस ZIP में `google-services.json` शामिल नहीं है क्योंकि वह आपके Firebase project की निजी configuration file है। इसे Firebase Console से Android app package `com.lovecall.app` के लिए डाउनलोड करके `app/google-services.json` में रखें।

## Firebase सेटअप
1. Firebase Console में Android app जोड़ें: package name `com.lovecall.app`
2. `google-services.json` डाउनलोड करके `app/` folder में रखें।
3. Authentication → Sign-in method → Phone को Enable करें।
4. Firebase Console में SMS region policy और test phone numbers सेट करें।
5. Firestore Database बनाएं; production के लिए सुरक्षित Security Rules लगाएं।

## Build
Android Studio में इस folder को खोलें, Gradle sync करें और Build → Build APK(s) चुनें।

## अभी क्या शामिल है
- Android project structure
- LOVE CALL नाम और basic UI
- Firebase Phone OTP flow का शुरुआती implementation

## अभी क्या बाकी है
- इस starter source को Android Studio में compile/test करके Firebase Activity callback को पूरा करना
- Chat के लिए Firestore data model और secure rules
- Real audio/video calling के लिए WebRTC, call signaling backend और TURN server
- Notifications, contacts, call history, low-network tuning और release signing

**यह तैयार production calling app या installable APK नहीं है।** OTP और calling को असली फोन पर चलाने से पहले ऊपर के setup और testing की जरूरत है।
