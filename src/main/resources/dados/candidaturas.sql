-- desafio 07 · frente 3: quatro candidaturas, ligadas pelo e-mail da pessoa e pelo título da vaga.
-- Só roda com a tabela vazia. Ordenado por criada_em, para os ids saírem 1, 2, 3, 4:
--   1 e 2 são da Ana, 3 é do Bruno, 4 é da Carla.
INSERT INTO candidatura (pessoa_id, vaga_id, criada_em)
SELECT p.id, v.id, c.criada_em
FROM (VALUES
          ('ana@exemplo.com',   'Pessoa Desenvolvedora React Júnior', TIMESTAMP '2026-11-03 09:00:00'),
          ('ana@exemplo.com',   'Estágio em Front-end',               TIMESTAMP '2026-11-04 10:30:00'),
          ('bruno@exemplo.com', 'Pessoa Desenvolvedora Java Júnior',  TIMESTAMP '2026-11-05 14:00:00'),
          ('carla@exemplo.com', 'Estágio em Dados',                   TIMESTAMP '2026-11-06 16:15:00')
     ) AS c (email, titulo, criada_em)
         JOIN pessoa p ON p.email = c.email
         JOIN vaga v ON v.titulo = c.titulo
WHERE NOT EXISTS (SELECT 1 FROM candidatura)
ORDER BY c.criada_em;