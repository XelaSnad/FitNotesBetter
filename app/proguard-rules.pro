# core pulls in sqlite-jdbc for JVM tests only; it is never loaded on Android.
-dontwarn org.sqlite.**
-dontwarn java.sql.**
-dontwarn javax.naming.**
-dontwarn org.slf4j.**
