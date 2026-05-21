# Distribución a testers

Dos canales separados:
- **iOS** → TestFlight (Apple)
- **Android** → Firebase App Distribution

Ambos requieren un setup inicial; después cada build sube con un comando.

---

## Android — Firebase App Distribution

### Setup inicial (una sola vez)

1. **Generar el release keystore**. Desde la raíz del repo:
   ```bash
   keytool -genkey -v -keystore composeApp/release.keystore \
     -keyalg RSA -keysize 2048 -validity 10000 -alias panini2026
   ```
   Te va a pedir:
   - Nombre, organización, ciudad, código de país (los puedes inventar — no son visibles al usuario; sólo se guardan dentro del .jks)
   - **Keystore password** → guárdalo en un password manager. Si lo pierdes, pierdes la app
   - **Key password** → puedes dejarlo vacío (Enter) para que use el mismo del keystore

2. **Crear el archivo de credenciales**:
   ```bash
   cp composeApp/release.keystore.properties.example composeApp/release.keystore.properties
   ```
   Edita `composeApp/release.keystore.properties` con tu password.

3. **Backup del keystore**: copia `composeApp/release.keystore` a un lugar seguro fuera del repo (iCloud Keychain, 1Password como archivo adjunto, drive cifrado). Repito: si lo pierdes, no podrás volver a publicar updates a la misma app.

4. **Crear grupo de testers en Firebase**:
   <https://console.firebase.google.com/project/klonimapanini2026/appdistribution> → **Testers and Groups** → **New Group**
   - Nombre: `amigos` (el código del proyecto espera este nombre exacto; si lo cambias, también cámbialo en `composeApp/build.gradle.kts` → `groups = "amigos"`)
   - Agrega los emails de tus testers (necesitan cuenta Google)

5. **Login de Firebase CLI** (si aún no lo has hecho):
   ```bash
   firebase login
   ```

### Distribuir una build

Comando único:
```bash
./gradlew :composeApp:assembleRelease appDistributionUploadRelease
```

Tarda ~3-5 min. Cuando termine, los testers reciben un email automático con instrucciones para instalar. La primera vez tienen que descargar el "App Tester" companion (lo dice el email).

Para cambiar las release notes por build, edita `composeApp/build.gradle.kts` → `releaseNotes = "..."` o usa un archivo `release_notes.txt` con `releaseNotesFile = "release_notes.txt"`.

---

## iOS — TestFlight

### Pre-requisitos

- ✓ **Apple Developer Program de pago** ($99/año) — ya pagado
- **Bundle ID registrado** como Explicit App ID en el Apple Developer Portal:
  <https://developer.apple.com/account/resources/identifiers/list> → **+** → **App IDs** → **App** → Bundle ID = `dev.klonima.panini2026` (Explicit, no wildcard)
- **App record en App Store Connect**:
  <https://appstoreconnect.apple.com> → My Apps → **+** → New App
  - Platform: iOS
  - Name: `Panini 2026`
  - Primary Language: Spanish (LATAM) o English
  - Bundle ID: `dev.klonima.panini2026` (debe aparecer en el dropdown una vez registrado el App ID)
  - SKU: cualquier string único interno, ej. `panini-2026-app`

### Recursos que App Store Connect exige

| Recurso | Cuándo | Dónde |
|---|---|---|
| **App Icon 1024×1024** | Para subir a TestFlight | `iosApp/iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/` — arrastra el PNG en Xcode |
| **Privacy Policy URL** | Antes de distribuir | Hospedar en GitHub Pages, Notion público, lo que sea con URL pública |
| **App Privacy declaration** | Antes de external testing | En App Store Connect → App Privacy. Marcar: User ID (anonymous), App Functionality |
| **Export Compliance** | Por build | Ya configurado: `ITSAppUsesNonExemptEncryption = false` en Info.plist |

### Setup en Xcode antes del primer Archive

1. Confirma el Team ID en tu proyecto. Si la cuenta de pago te dio un Team ID nuevo (distinto al `K46BJ227Y6` del personal team), edita `/tmp/wire_xcodeproj.rb` con el ID correcto y vuelve a correr:
   ```bash
   GEM_HOME=~/.gem/ruby/2.6.0 GEM_PATH=~/.gem/ruby/2.6.0 \
     ruby /tmp/wire_xcodeproj.rb
   ```

2. Abre el proyecto:
   ```bash
   open iosApp/iosApp/iosApp.xcodeproj
   ```
   Verifica en **Signing & Capabilities**:
   - Automatically manage signing: ON
   - Team: tu team Apple Developer (paid)
   - Bundle Identifier: `dev.klonima.panini2026`
   - Provisioning Profile: Xcode debe generar "iOS Team Provisioning Profile: dev.klonima.panini2026" automáticamente

### Bumping de versión

Para cada upload a TestFlight el `CURRENT_PROJECT_VERSION` debe ser único (App Store rechaza duplicados):

```bash
cd iosApp/iosApp
xcrun agvtool next-version -all
```

Eso incrementa el build number. Para release públicas, también bumpea `MARKETING_VERSION`:
```bash
xcrun agvtool new-marketing-version 0.2.0
```

### Subir una build

1. **Archive** desde Xcode:
   - Selecciona destination: `Any iOS Device (arm64)` (NO un simulador)
   - **Product → Archive** (tarda 5-10 min)
   - Cuando termina, Xcode abre el Organizer
2. **Distribute App → App Store Connect → Upload**
   - Sigue el wizard, deja todas las opciones por defecto
   - Subida ~2-5 min según conexión
3. **Espera procesamiento** en App Store Connect: 5-30 min (recibes email)
4. **TestFlight tab** en App Store Connect → tu build aparece → **Manage**:
   - **Internal Testing**: agrega un Internal Group + sus emails (App Store Connect users) → notificación instantánea
   - **External Testing**: crea un grupo público + emails. Primera build requiere review Apple (~24h)

### Comando único (CI-style) — opcional

Para automatizar via terminal sin tocar Xcode:
```bash
cd iosApp/iosApp
xcodebuild -project iosApp.xcodeproj -scheme iosApp \
  -configuration Release \
  -destination 'generic/platform=iOS' \
  -archivePath ./build/iosApp.xcarchive \
  archive
xcodebuild -exportArchive \
  -archivePath ./build/iosApp.xcarchive \
  -exportOptionsPlist ExportOptions.plist \
  -exportPath ./build/ipa
xcrun altool --upload-app -f ./build/ipa/iosApp.ipa \
  -t ios -u <tu-apple-id> -p <app-specific-password>
```

Pero la primera vez es más fácil hacerlo desde la UI de Xcode para confirmar que todo está correcto.

---

## Bumping coordinado (Android + iOS)

Para mantener versiones alineadas, sugerencia de proceso por release:

1. Decide la versión semántica nueva, ej. `0.2.0`.
2. Android: edita `composeApp/build.gradle.kts`:
   ```kotlin
   versionCode = 2       // incrementar +1 vs anterior
   versionName = "0.2.0"
   ```
3. iOS: desde `iosApp/iosApp/` corre:
   ```bash
   xcrun agvtool new-marketing-version 0.2.0
   xcrun agvtool new-version -all 2
   ```
4. Build + upload ambos.

---

## Lo que necesito de ti para seguir

- [ ] Confirmar el **Team ID** de tu cuenta paid (puede ser distinto a `K46BJ227Y6`). Lo ves en <https://developer.apple.com/account>, esquina superior derecha
- [ ] Registrar el **App ID** `dev.klonima.panini2026` como Explicit
- [ ] Crear el **app record** en App Store Connect
- [ ] Generar y guardar el **release keystore** (Android)
- [ ] Crear el **grupo `amigos`** en Firebase App Distribution
- [ ] Hospedar la **Privacy Policy** generada en `docs/` (instrucciones abajo)

---

## Hospedar la Privacy Policy en GitHub Pages

La política ya está redactada en:
- `docs/privacy-policy.md` (Markdown, fuente de verdad)
- `docs/privacy-policy.html` (HTML estilizado, lo que App Store / Firebase verán al abrir el link)
- `docs/index.html` (landing simple con link a la política)

### Pasos

1. **Subir el repo a GitHub** (si todavía no lo hiciste). Crea un repo público o privado en tu cuenta. Privado funciona también con GitHub Pages en plan gratuito moderno.

2. **Habilitar GitHub Pages**:
   - GitHub.com → tu repo → **Settings → Pages**
   - **Source**: Deploy from a branch
   - **Branch**: `main` (o la default) — **/docs**
   - Save

3. **Esperar 1-2 minutos** y abre:
   - `https://<tu-user>.github.io/<repo-name>/privacy-policy.html`

   Para este proyecto (dominio custom `klonima.net` configurado en la cuenta
   GitHub, repo `panini2026`):
   <https://klonima.net/panini2026/privacy-policy.html>

4. **Usa esa URL** en:
   - App Store Connect → App Information → Privacy Policy URL
   - Firebase Console → Project Settings → General → Support email + Privacy URL (opcional)

### Si prefieres NO usar GitHub

Alternativas instantáneas para hospedar el HTML:
- **Netlify Drop**: arrastra la carpeta `docs/` a <https://app.netlify.com/drop> → URL pública en 30s
- **Notion**: crea una página, pega el contenido del .md, "Publish to web" → URL pública
- **Cloudflare Pages** o **Vercel**: mismo concepto, gratis
