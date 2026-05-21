# Política de Privacidad — Panini 2026

**Última actualización:** 21 de mayo de 2026

Esta política describe qué datos recopila la aplicación **Panini 2026** (la "App"), cómo se usan y los derechos que tienes sobre ellos. Al usar la App aceptas estas condiciones.

---

## 1. Quién está detrás de la App

Panini 2026 es un proyecto personal sin fines comerciales desarrollado por **Oscar Andrés Dussán García**. Para contacto sobre privacidad: **klonima@pm.me**.

La App **no está afiliada, patrocinada ni respaldada** por Panini Group, FIFA, ni ninguna otra entidad oficial del Mundial 2026. Es una herramienta de seguimiento personal del álbum.

## 2. Qué datos recopilamos

La App utiliza **Firebase Authentication** y **Firebase Realtime Database** (Google LLC) para almacenar tu progreso. Los únicos datos asociados a tu uso son:

- **Identificador anónimo de usuario** generado automáticamente por Firebase. No incluye nombre, email, teléfono ni datos personales identificables.
- **Código de amigo** de 6 caracteres alfanuméricos generado al azar por la App.
- **Stickers marcados como tuyos** en el álbum (lista de identificadores de stickers).
- **Stickers marcados como repetidos** (identificador + cantidad).
- **Identificadores anónimos de tus amigos** que has aceptado en la App.
- **Apodos** que tú asignas a tus amigos (sólo visibles para ti).
- **Marca de tiempo** de creación de tu cuenta.

**No recopilamos:** ubicación, contactos, fotos, cámara, micrófono, datos de pago, ni ningún identificador del dispositivo más allá del id anónimo de Firebase.

## 3. Cómo usamos los datos

Los datos se usan exclusivamente para:
- Permitirte llevar el control de tu progreso en el álbum.
- Mostrar a tus amigos qué stickers tienes repetidos cuando ellos te agregan.
- Sincronizar tu progreso entre dispositivos donde uses el mismo identificador anónimo.

**No vendemos, alquilamos ni compartimos** tus datos con terceros para fines de marketing.

## 4. Con quién se comparten

Los datos se almacenan en servidores de **Google Firebase** (Google LLC), que actúa como nuestro proveedor de infraestructura. Google procesa los datos bajo su propia [Política de Privacidad de Firebase](https://firebase.google.com/support/privacy). No se comparten con ninguna otra empresa.

Los amigos que tú aceptes explícitamente en la App pueden ver tu lista de stickers (los pegados y los repetidos) y tu apodo si lo configuras. **Tú controlas** qué amigos tienen acceso.

## 5. Retención y eliminación

Tus datos permanecen en Firebase mientras uses la App. Si deseas eliminar tu información:

1. Solicita la eliminación enviando un correo a **klonima@pm.me** con tu **código de amigo** (visible en la pestaña Amigos de la App).
2. Procederemos a borrar tu nodo `/users/{uid}`, `/album/{uid}`, `/duplicates/{uid}`, `/friends/{uid}` y `/friendsNicknames/{uid}` en un plazo máximo de 30 días.

También puedes desinstalar la App en cualquier momento; los datos permanecerán en Firebase hasta que solicites borrado, dado que la cuenta anónima no se elimina automáticamente al desinstalar.

## 6. Seguridad

- Todas las comunicaciones con Firebase usan **HTTPS/TLS**.
- Las reglas de seguridad de Firebase Realtime Database (`firebase/rules.json` en el repositorio) garantizan que sólo puedas leer y escribir tu propia información, más la de amigos que te hayan aceptado.
- No usamos cifrado propietario más allá del estándar de iOS / Android y HTTPS.

## 7. Privacidad infantil

La App no está dirigida a menores de 13 años. No solicitamos ni recopilamos conscientemente datos personales de niños. Si descubres que un menor ha enviado información, contáctanos para borrarla.

## 8. Cambios a esta política

Podemos actualizar esta política cuando agreguemos nuevas funciones que afecten el manejo de datos. La fecha en la parte superior reflejará la última revisión. Cambios materiales se comunicarán dentro de la App.

## 9. Contacto

Para cualquier pregunta sobre esta política o sobre tus datos:

**Oscar Andrés Dussán García**
klonima@pm.me

---

*Esta política está disponible públicamente en: <https://klonima.github.io/panini2026/privacy-policy> (URL pendiente de hospedar — ver instrucciones abajo).*
