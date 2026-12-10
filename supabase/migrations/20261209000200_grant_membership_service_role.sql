-- Ejecutar una sola vez en SQL Editor para proyectos donde la primera
-- migración ya fue aplicada antes de añadir los permisos de service_role.
grant usage on schema public to service_role;
grant all privileges on all tables in schema public to service_role;
grant usage, select on all sequences in schema public to service_role;
alter default privileges in schema public grant all privileges on tables to service_role;
alter default privileges in schema public grant usage, select on sequences to service_role;
