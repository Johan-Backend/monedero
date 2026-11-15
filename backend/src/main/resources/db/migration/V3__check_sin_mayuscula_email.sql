DROP INDEX ux_usuarios_email_lowe;

ALTER TABLE usuarios ADD CONSTRAINT check_usuario_email_lower CHECK(email = LOWER(TRIM(email)));