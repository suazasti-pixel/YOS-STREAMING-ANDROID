-- Ejecutar después de 20261210000100_yos_central_updates.sql.
-- La URL solo se devuelve a una sesión YOS válida, nunca desde la configuración pública.
alter table public.yos_app_configs
  add column if not exists shared_catalog_enabled boolean not null default false,
  add column if not exists shared_m3u_url text;

alter table public.yos_app_configs
  drop constraint if exists yos_app_configs_shared_m3u_url_check;
alter table public.yos_app_configs
  add constraint yos_app_configs_shared_m3u_url_check
  check (shared_m3u_url is null or shared_m3u_url ~ '^https?://');
