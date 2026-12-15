USE nikkei_reservas_db;
ALTER TABLE reservas ADD COLUMN bloque_activo BIT(1) DEFAULT b'1';
UPDATE reservas r JOIN detalle_reservas d ON d.reserva_id = r.id
SET r.bloque_activo = NULL WHERE d.estado = 'CANCELADA';
ALTER TABLE reservas ADD UNIQUE KEY uk_reserva_bloque_activo (mesa_id, fecha_reserva, horario_id, bloque_activo);
ALTER TABLE reservas DROP INDEX uk_reserva_mesa_fecha_horario;
