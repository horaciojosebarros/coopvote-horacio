-- Script auxiliar para criação manual de usuário e banco PostgreSQL.
-- Desenvolvido por Horacio Barros.

DO
$$
BEGIN
   IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'coopvote') THEN
      CREATE ROLE coopvote LOGIN PASSWORD 'coopvote';
   END IF;
END
$$;

SELECT 'CREATE DATABASE coopvote OWNER coopvote'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'coopvote')\gexec
