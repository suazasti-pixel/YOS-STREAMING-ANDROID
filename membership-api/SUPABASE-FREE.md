# Publicar YOS Membership en Supabase Free

Esta alternativa no pide tarjeta para comenzar. Reemplaza el despliegue de Render: no se usan `render.yaml`, `DATABASE_URL` ni el proceso Node.js para esta modalidad.

## En el panel de Supabase

1. Pulsa **New project**, selecciona la organización, escribe como nombre `yos-membership` y crea una contraseña fuerte para la base de datos. Guarda esa contraseña únicamente para ti.
2. Cuando el proyecto termine de crearse, abre **SQL Editor** → **New query**, pega y ejecuta el contenido de `supabase/migrations/20261209000100_yos_membership.sql`.
3. Abre **Edge Functions** → **Create a new function**, usa el nombre `yos-membership` y pega el contenido de `supabase/functions/yos-membership/index.ts`. Pulsa **Deploy**.
4. En **Edge Functions** → **Secrets**, crea `YOS_ADMIN_KEY` con una clave privada aleatoria de al menos 32 caracteres. Opcionalmente crea `SESSION_HOURS=720`.
5. La URL para las apps será `https://TU_PROJECT_REF.supabase.co/functions/v1/yos-membership`. Pon esa URL, sin ninguna clave, en `membership-config.js` antes de compilar Android o webOS.

## Administración

El panel existente `membership-api/admin/` se conserva como panel local estático. En Windows, abre `membership-api/admin/ABRIR-PANEL-ADMIN.bat`; la URL de esta función ya aparece escrita. Introduce únicamente `YOS_ADMIN_KEY` en el panel. La clave no se incorpora en APK, IPK ni en el código de las apps.

La función solo usa la `service role key` dentro de Supabase. Las tablas tienen RLS activado y no exponen contraseñas ni sesiones desde la API pública de Supabase.

## Centro de actualizaciones YOS

Ejecuta también `supabase/migrations/20261210000100_yos_central_updates.sql` y
`supabase/migrations/20261210000200_yos_shared_catalog.sql` en **SQL Editor**.
Después vuelve a desplegar la función `yos-membership` con el
contenido actualizado de `supabase/functions/yos-membership/index.ts`.

Desde el panel local de administración podrás publicar versión disponible,
versión mínima obligatoria, enlace HTTPS de descarga, novedades, avisos
discretos y modo mantenimiento. Los avisos y la configuración remota se
actualizan sin reinstalar; una APK/IPK nueva requiere que el usuario confirme
la instalación y conserve el mismo identificador y firma.

## Catálogo M3U central

En **Centro de actualizaciones YOS**, activa `Catálogo M3U central` e ingresa
la URL de tu fuente autorizada. La URL se entrega únicamente después de que el
usuario inicie sesión con una membresía vigente; la app ya no mostrará el
segundo formulario de proveedor. No publiques la URL en el código ni en un
mensaje. Para impedir por completo que una URL compartida sea reutilizada
fuera de la app se requiere un proxy propio con enlaces temporales.

## Límite de la modalidad Free

Es adecuada para pruebas: si el proyecto queda inactivo durante una semana, Supabase puede pausarlo. Al volver a usarlo hay que reactivarlo desde el panel. Antes de vender suscripciones o depender de él todos los días, conviene pasar a un plan de producción o un proveedor propio.
