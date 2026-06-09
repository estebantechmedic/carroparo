-- ============================================================
-- Limpieza de la base de datos (conserva admin y app_settings)
-- ============================================================
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE cart_opening_lines;
TRUNCATE TABLE cart_openings;
TRUNCATE TABLE protocol_items;
TRUNCATE TABLE cart_protocols;
TRUNCATE TABLE carts;
TRUNCATE TABLE item_lots;
TRUNCATE TABLE item_catalog;

DELETE FROM app_users WHERE id != 1;
ALTER TABLE item_catalog AUTO_INCREMENT = 1;
ALTER TABLE item_lots    AUTO_INCREMENT = 1;

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- MEDICAMENTOS
-- ============================================================
INSERT INTO item_catalog (name, category, invima_registry, inventory_code, requires_lot, active) VALUES
('Amiodarona 150 mg/3 mL Solución Inyectable x 3 mL',          'MEDICATION', NULL, NULL, 1, 1),
('Atropina 1 mg/mL Solución Inyectable x 1 mL',                'MEDICATION', NULL, NULL, 1, 1),
('Bicarbonato de Sodio 1 mEq/mL Solución Inyectable x 10 mL',  'MEDICATION', NULL, NULL, 1, 1),
('Epinefrina 1 mg/mL Solución Inyectable x 1 mL',              'MEDICATION', NULL, NULL, 1, 1),
('Fentanilo Citrato 0.5 mg/10 mL Solución Inyectable',         'MEDICATION', NULL, NULL, 1, 1),
('Gluconato de Calcio 10% Solución Inyectable x 10 mL',        'MEDICATION', NULL, NULL, 1, 1),
('Ketamina 500 mg/10 mL Solución Inyectable',                  'MEDICATION', NULL, NULL, 1, 1),
('Lidocaína 2% Sin Epinefrina Solución Inyectable x 10 mL',    'MEDICATION', NULL, NULL, 1, 1),
('Midazolam 50 mg/10 mL Solución Inyectable',                  'MEDICATION', NULL, NULL, 1, 1),
('Midazolam 5 mg/5 mL Solución Inyectable x 5 mL',            'MEDICATION', NULL, NULL, 1, 1),
('Naloxona 0.4 mg/mL Solución Inyectable x 1 mL',             'MEDICATION', NULL, NULL, 1, 1),
('Norepinefrina 1 mg/mL Solución Inyectable x 4 mL',          'MEDICATION', NULL, NULL, 1, 1),
('Propofol 10 mg/mL Emulsión Inyectable x 10 mL',             'MEDICATION', NULL, NULL, 1, 1),
('Sulfato de Magnesio 20% Solución Inyectable x 10 mL',        'MEDICATION', NULL, NULL, 1, 1),
('Oxígeno Medicinal Cilindro',                                 'MEDICATION', NULL, NULL, 1, 1);

-- ============================================================
-- SOLUCIONES INTRAVENOSAS
-- ============================================================
INSERT INTO item_catalog (name, category, invima_registry, inventory_code, requires_lot, active) VALUES
('Cloruro de Sodio 0.9% Solución Inyectable x 100 mL',                          'IV_SOLUTION', NULL, NULL, 1, 1),
('Cloruro de Sodio 0.9% Solución Inyectable x 500 mL',                          'IV_SOLUTION', NULL, NULL, 1, 1),
('Cloruro de Sodio 0.9% Solución Inyectable x 1000 mL',                         'IV_SOLUTION', NULL, NULL, 1, 1),
('Dextrosa en Agua Destilada 50% Solución Inyectable x 500 mL',                 'IV_SOLUTION', NULL, NULL, 1, 1),
('Dextrosa en Solución Salina 5% Solución Inyectable x 500 mL',                 'IV_SOLUTION', NULL, NULL, 1, 1),
('Dextrosa en Agua Destilada 5% Solución Inyectable x 500 mL',                  'IV_SOLUTION', NULL, NULL, 1, 1),
('Dextrosa en Agua Destilada 10% Solución Inyectable x 500 mL',                 'IV_SOLUTION', NULL, NULL, 1, 1),
('Lactato de Ringer (Solución Hartmann) Solución Inyectable x 500 mL',          'IV_SOLUTION', NULL, NULL, 1, 1),
('Lactato de Ringer (Solución Hartmann) Solución Inyectable x 1000 mL',         'IV_SOLUTION', NULL, NULL, 1, 1);

-- ============================================================
-- DISPOSITIVOS MÉDICOS
-- ============================================================
INSERT INTO item_catalog (name, category, invima_registry, inventory_code, requires_lot, active) VALUES
('Aguja Desechable No. 18',                                'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Ambú Desechable Adulto',                                 'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Ambú Desechable Pediátrico',                             'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Buretrol',                                               'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Caucho de Succión Siliconado 1.8 mts',                   'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Canister 2000 mL Soporte para Liner',                    'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Cánula de Guedel No. 4',                                 'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Cánula de Guedel No. 5',                                 'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Cánula Nasal para Oxígeno',                              'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Catéter Intravenoso No. 14',                             'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Catéter Intravenoso No. 16',                             'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Catéter Intravenoso No. 18',                             'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Catéter Intravenoso No. 20',                             'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Catéter Intravenoso No. 22',                             'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Catéter Intravenoso No. 24',                             'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Catéter Subclavio Trilumen',                             'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Circuito para Ventilador Mecánico Desechable',           'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Electrodo Monitoreo Cardíaco Adulto (Paquete)',          'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Equipo Bomba Baxter',                                    'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Equipo Bomba Fotosensible Baxter',                       'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Equipo de Extensión de Anestesia',                       'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Equipo de Venoclisis Macrogoteo',                        'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Esparadrapo Tela Rollo',                                 'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Filtro Bacteriano Ventilador Newport',                   'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Filtro Antibacterial HMEF Adulto',                       'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Gel Conductor',                                          'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Guantes Estériles No. 7',                                'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Guantes Estériles No. 7.5',                              'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Guantes Estériles No. 8',                                'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Guía para Intubación Adulto No. 10 Fr',                  'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Humidificador de Oxígeno Adulto',                        'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Jeringas Desechables x 10 mL',                           'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Jeringas Desechables x 20 mL',                           'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Kit Venturi con Máscara',                                'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Liner de Paredes Delgadas x 2000 mL con Solidificante',  'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Llave de Tres Vías',                                     'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Máscara Laríngea No. 1.5',                               'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Máscara Laríngea No. 3.0',                               'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Máscara Laríngea No. 4.0',                               'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Mascarilla para Anestesia Adulto',                       'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Mascarilla para Oxígeno Adulto',                         'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Mascarillas N95 Estándar',                               'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Niple',                                                  'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Parche MR60',                                            'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Seda No. 3/0 Aguja Recta 623H',                          'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Sonda de Succión Abierta No. 14',                        'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Sonda Nelaton No. 10',                                   'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Sonda Nelaton No. 14',                                   'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Tubo Endotraqueal 2.0 sin Balón',                        'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Tubo Endotraqueal 2.5 sin Balón',                        'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Tubo Endotraqueal 3.0 sin Balón',                        'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Tubo Endotraqueal 3.5 sin Balón',                        'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Tubo Endotraqueal 6.5 con Balón',                        'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Tubo Endotraqueal 7.0 con Balón',                        'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Tubo Endotraqueal 7.5 con Balón',                        'MEDICAL_DEVICE', NULL, NULL, 1, 1),
('Tubo Endotraqueal 8.0 con Balón',                        'MEDICAL_DEVICE', NULL, NULL, 1, 1);

-- ============================================================
-- EQUIPOS BIOMÉDICOS (no manejan lote)
-- ============================================================
INSERT INTO item_catalog (name, category, invima_registry, inventory_code, requires_lot, active) VALUES
('Aspirador de Secreciones (Succionador)', 'BIOMEDICAL_EQUIPMENT', NULL, 'TM-UG-026', 0, 1),
('Desfibrilador',                          'BIOMEDICAL_EQUIPMENT', NULL, 'TM-UG-418', 0, 1),
('Vacum / Regulador al Vacío',             'BIOMEDICAL_EQUIPMENT', NULL, 'TM-UG-060', 0, 1);

-- ============================================================
-- OTROS
-- ============================================================
INSERT INTO item_catalog (name, category, invima_registry, inventory_code, requires_lot, active) VALUES
('Hoja de Laringoscopio Adulto No. 3', 'OTHER', NULL, NULL, 0, 1),
('Laringoscopio Adulto',               'OTHER', NULL, 'TM-UG-347', 0, 1),
('Pinza Maguil',                       'OTHER', NULL, NULL, 0, 1),
('Flujómetro de Oxígeno',              'OTHER', NULL, NULL, 0, 1),
('Cable de Marcapasos',                'OTHER', NULL, NULL, 0, 1);

SELECT CONCAT('Total ítems insertados: ', COUNT(*)) AS resultado FROM item_catalog;
