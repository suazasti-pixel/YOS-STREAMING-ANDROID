-- Configuración central para actualizaciones, avisos y mantenimiento de apps YOS.
create table if not exists public.yos_app_configs (
  app_id text primary key check (app_id ~ '^[a-z0-9._-]{3,80}$'),
  platform text not null check (platform in ('android', 'webos', 'web')),
  current_version_code integer not null default 0 check (current_version_code >= 0),
  current_version_name text not null default '' check (char_length(current_version_name) <= 40),
  minimum_version_code integer not null default 0 check (minimum_version_code >= 0),
  update_mode text not null default 'none' check (update_mode in ('none', 'optional', 'required')),
  download_url text,
  release_notes text not null default '' check (char_length(release_notes) <= 1000),
  announcement text not null default '' check (char_length(announcement) <= 500),
  maintenance_enabled boolean not null default false,
  maintenance_message text not null default '' check (char_length(maintenance_message) <= 500),
  updated_at timestamptz not null default now(),
  check (minimum_version_code <= current_version_code or current_version_code = 0)
);

insert into public.yos_app_configs (
  app_id, platform, current_version_code, current_version_name, minimum_version_code, update_mode, release_notes
) values (
  'yos-xtream-android', 'android', 45, '2.40', 0, 'none', 'Catálogo M3U central y corte de reproducción al vencer la membresía.'
) on conflict (app_id) do nothing;

alter table public.yos_app_configs enable row level security;
grant all privileges on public.yos_app_configs to service_role;
