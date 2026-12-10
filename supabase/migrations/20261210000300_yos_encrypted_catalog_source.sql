-- Ejecutar después de 20261210000200_yos_shared_catalog.sql.
-- El contenido se cifra dentro de la Edge Function con YOS_CATALOG_KEY.
-- Nunca guardar el usuario o contraseña del proveedor directamente en esta tabla.
alter table public.yos_app_configs
  add column if not exists shared_source_type text not null default 'm3u',
  add column if not exists shared_source_payload text;

alter table public.yos_app_configs
  drop constraint if exists yos_app_configs_shared_source_type_check;
alter table public.yos_app_configs
  add constraint yos_app_configs_shared_source_type_check
  check (shared_source_type in ('m3u', 'xtream'));
