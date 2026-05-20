# 🚀 QUICK START GUIDE - Pocket Interviewer

**Temps estimé:** 10 minutes  
**Difficulté:** Facile  

---

## ⚡ Installation Rapide (5 minutes)

### Step 1: Clonez/Ouvrez le projet

```bash
# Navigate to project
cd C:\Users\omarb\Desktop\pocket_interviewer

# Open in Android Studio
start .
```

### Step 2: Attendez la synchronisation Gradle

- Android Studio devrait afficher "Gradle Build"
- Attendez la fin (~2-3 minutes)
- ✅ Vous devriez voir "Sync Now" complété

### Step 3: Connectez un appareil

**Option A: Appareil physique**
```bash
# Active le débogage USB
Settings → Developer Options → USB Debugging → Enable

# Vérifiez la connexion
adb devices
# Affichera: device_id    device
```

**Option B: Émulateur Android**
```bash
# Android Studio → Device Manager → Create Emulator
# Sélectionnez: Pixel 7 Pro, Android 15 (API 35)
```

### Step 4: Lancez l'app

**Via Android Studio:**
- Appuyez `Shift + F10`

**Via Terminal:**
```powershell
.\gradlew installDebug
adb shell am start -n com.bakhou.pocket_interviewer/.MainActivity
```

✅ L'app devrait s'ouvrir après 5-10 secondes.

---

## ⚙️ Configuration Requise (3 minutes)

### Google Maps API Key (IMPORTANT)

L'app fonctionne sans cela, mais la carte sera grise.

#### Obtenir la clé:

1. Allez sur [Google Cloud Console](https://console.cloud.google.com)
2. Créez un nouveau **Project**
3. Activez **Maps SDK for Android** (Search bar → Enable)
4. Allez à **Credentials** → **+ Create Credentials** → **API Key**
5. Copiez la clé

#### Ajouter à l'app:

Ouvrez `app/src/main/AndroidManifest.xml` et remplacez ligne 21:

```xml
<!-- AVANT -->
android:value="AIzaSyYourActualGoogleMapsApiKeyHere"

<!-- APRÈS -->
android:value="sk-12345abc..."  <!-- Votre vraie clé -->
```

Enregistrez et relancez l'app.

### Backend URL (Optional - pour AI Evaluation)

L'app a des questions hardcodées, donc fonctionne sans backend.  
Si vous avez un backend, éditez `MainActivity.kt` ligne 52:

```kotlin
private const val BASE_URL = "http://localhost:3000/"
```

Remplacez l'IP/port si nécessaire.

---

## 🎮 Utilisation (2 minutes)

### Flux Rapide

```
1. ÉCRAN LOGIN
   📧 Entrez n'importe quel email
   🔐 Entrez n'importe quel mot de passe
   ✅ Appuyez "Login"

2. ÉCRAN QUESTIONS
   📝 Voyez les 5 questions d'entretien
   🎯 Sélectionnez une question

3. MODE RÉPONSE
   🎤 Appuyez le bouton MIC
   🗣️ Parlez votre réponse
   ✅ Appuyez "Submit to AI Evaluator"

4. FEEDBACK
   ⭐ Recevez un score 0-10
   💬 Lisez le feedback
   👤 Voyez l'avatar réagir

5. EXTRAS (en scrollant bas)
   📸 Cliquez "Take Profile Photo"
   🗺️ Voyez la carte Interview Location
```

### Touches Rapides

| Action | Touche |
|--------|--------|
| Lancer app | `Shift + F10` |
| Recharger | `Ctrl + R` |
| Hot Reload | `Ctrl + Shift + R` |
| Arrêter build | `Ctrl + C` |

---

## 🐛 Dépannage Rapide

### **"Gradle sync failed"**
```
Solution:
1. File → Invalidate Caches
2. Restart Android Studio
3. File → Sync Now
```

### **"Device not found"**
```
Solution:
1. adb kill-server
2. adb start-server
3. Reconnectez appareil USB
```

### **"Carte vide/grise"**
```
Solution:
1. Vérifiez Google Maps API Key
2. Activez Maps SDK dans Google Cloud
3. Redémarrez l'app
4. Testez sur appareil physique (émulateur limité)
```

### **"No questions appear"**
```
Solution:
1. L'app simule une charge de 1s
2. Attendez quelques secondes
3. Scrollez vers le bas si liste cachée
```

### **"Mic button not working"**
```
Solution:
1. Vérifiez permission RECORD_AUDIO
2. Testez sur appareil physique
3. Vérifiez que l'audio fonctionne
```

---

## 📱 Test Rapide Checklist

Après le lancement, vérifiez:

- [ ] ✅ **Login Screen** s'affiche
- [ ] ✅ Vous pouvez vous "connecter"
- [ ] ✅ **Questions List** s'affiche
- [ ] ✅ Vous pouvez sélectionner une question
- [ ] ✅ **Mic button** apparaît (coin bas-droit)
- [ ] ✅ Vous pouvez parler
- [ ] ✅ **Texte transcrit** s'affiche
- [ ] ✅ Vous pouvez cliquer "Submit to AI"
- [ ] ✅ **Avatar** réagit
- [ ] ✅ **Score et feedback** s'affichent
- [ ] ✅ **Caméra** fonctionne (bas de liste)
- [ ] ✅ **Carte** visible (bas de liste)

Si tous cochés ✅ → **APP FONCTIONNE PARFAITEMENT!**

---

## 📚 Documentation Complète

Pour plus de détails:

- **`README.md`** - Guide complet avec toutes les infos
- **`RAPPORT_PROJET.md`** - Rapport projet détaillé
- **`TECHNICAL_SPECIFICATION.md`** - Specs techniques complètes
- **`PROJECT_INTERVIEW.md`** - Overview du projet

---

## 🎯 Prochaines Étapes

### Si vous voulez modifier l'app:

1. **Ajouter plus de questions:**
   ```kotlin
   // MainActivtiy.kt ligne 92-98
   val hardcodedQuestions = listOf(
       InterviewQuestion(1, "Question 1", "Category"),
       InterviewQuestion(2, "Question 2", "Category"),
       // Ajoutez ici...
   )
   ```

2. **Changer les couleurs:**
   ```kotlin
   // Utilisez MaterialTheme.colorScheme
   color = MaterialTheme.colorScheme.primary
   ```

3. **Ajouter des permissions:**
   ```xml
   <!-- AndroidManifest.xml -->
   <uses-permission android:name="android.permission.PERMISSION_NAME" />
   ```

---

## 📞 Support Rapide

**Si quelque chose ne fonctionne pas:**

1. ✅ Vérifiez les **logs** (Logcat dans Android Studio)
2. ✅ Redémarrez **Android Studio**
3. ✅ Réinstallez l'app (`.\gradlew clean installDebug`)
4. ✅ Testez sur **appareil physique** (pas émulateur)
5. ✅ Lisez **README.md** pour solutions détaillées

---

## 🎉 Félicitations!

Vous avez maintenant une **app Android complètement fonctionnelle** prête pour:

- ✅ Tests
- ✅ Présentations
- ✅ Soumission de projet
- ✅ Extensions futures

**Bon développement! 🚀**

---

**Time to get started:** 10 minutes  
**Time to working app:** 5 minutes  
**Overall:** 🟢 TRÈS RAPIDE!

```
╔══════════════════════════════════╗
║  Pocket Interviewer - Ready! 🎉   ║
║  Launch in < 10 minutes            ║
╚══════════════════════════════════╝
```

