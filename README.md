SCREEN STUDIO v3 - HIGH SMOOTHNESS (60/120Hz) EDITION
=====================================================

v3 mein smoothness ke liye kya upgrade kiya gaya:
1. High Refresh Rate Support:
   - Phone ke highest refresh rate mode (90Hz/120Hz) ko automatically request karta hai.
2. Choreographer Vsync Live Wallpaper:
   - Lock screen ka liquid backdrop ab 1 second jump ki jagah continuous 60/120Hz fluid motion mein chalta hai.
   - Battery % query 30-second cache ke saath taaki koi frame drop na ho.
3. Zero-Lag App Grid & Dock:
   - Saare app icons aur labels memory mein cache hote hain (iconCache + ViewHolder pattern).
   - Scroll karte waqt bar-bar loadIcon() nahi hota, isliye butter-smooth scrolling milti hai.
4. Hardware Layer Animations:
   - Glass cards, dock, search pill, studio sheet aur App Library sab hardware-layered (withLayer()) animate hote hain.
   - Fade-out close animations aur smooth spring press/release cancel handling.

APK build karne ke liye:
- ZIP extract karke Android Studio mein open karein -> Build -> Build APK(s).
