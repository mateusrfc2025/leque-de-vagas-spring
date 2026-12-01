-- aula 07: a vaga guarda empresa_id (chave estrangeira). O id é achado pelo slug, numa subconsulta.
-- Só insere com a tabela vazia, então reiniciar a aplicação não duplica nada.
INSERT INTO vaga (titulo, descricao, area, senioridade, local, aceita_iniciante, empresa_id)
SELECT * FROM (VALUES
                   ('Pessoa Desenvolvedora Front-end Júnior', 'Desenvolvimento de interfaces web', 'Front-end', 'Júnior', 'Remoto', true, (SELECT id FROM empresa WHERE slug = 'aurora-tech')),
                   ('Estágio em Front-end', 'Estágio para aprender desenvolvimento front-end', 'Front-end', 'Estágio', 'Presencial · Olinda', true, (SELECT id FROM empresa WHERE slug = 'mareh-digital')),
                   ('Pessoa Desenvolvedora Front-end Pleno', 'Desenvolvimento de interfaces web com experiência', 'Front-end', 'Pleno', 'Remoto', false, (SELECT id FROM empresa WHERE slug = 'nuvem-rosa')),
                   ('Pessoa Desenvolvedora React Júnior', 'Desenvolvimento de aplicações com React', 'Front-end', 'Júnior', 'Híbrido · Recife', true, (SELECT id FROM empresa WHERE slug = 'coral-labs')),
                   ('Pessoa Desenvolvedora Java Júnior', 'Desenvolvimento de sistemas utilizando Java', 'Back-end', 'Júnior', 'Remoto', true, (SELECT id FROM empresa WHERE slug = 'tucano-systems')),
                   ('Pessoa Desenvolvedora Back-end Pleno', 'Desenvolvimento e manutenção de aplicações back-end', 'Back-end', 'Pleno', 'Remoto', false, (SELECT id FROM empresa WHERE slug = 'aurora-tech')),
                   ('Pessoa Desenvolvedora Node Pleno', 'Desenvolvimento de aplicações utilizando Node.js', 'Back-end', 'Pleno', 'Híbrido · Recife', false, (SELECT id FROM empresa WHERE slug = 'coral-labs')),
                   ('Analista de Dados Júnior', 'Análise e interpretação de dados', 'Dados', 'Júnior', 'Híbrido · Recife', true, (SELECT id FROM empresa WHERE slug = 'nuvem-rosa')),
                   ('Estágio em Dados', 'Estágio para aprender análise de dados', 'Dados', 'Estágio', 'Remoto', true, (SELECT id FROM empresa WHERE slug = 'nuvem-rosa')),
                   ('Pessoa Engenheira de Dados Pleno', 'Construção e manutenção de pipelines de dados', 'Dados', 'Pleno', 'Remoto', false, (SELECT id FROM empresa WHERE slug = 'tucano-systems')),
                   ('Pessoa Desenvolvedora Mobile Júnior', 'Desenvolvimento de aplicativos para dispositivos móveis', 'Mobile', 'Júnior', 'Remoto', true, (SELECT id FROM empresa WHERE slug = 'mareh-digital')),
                   ('Pessoa Desenvolvedora Android Júnior', 'Desenvolvimento de aplicativos para Android', 'Mobile', 'Júnior', 'Presencial · Recife', false, (SELECT id FROM empresa WHERE slug = 'aurora-tech'))
              ) AS carga (titulo, descricao, area, senioridade, local, aceita_iniciante, empresa_id)
WHERE NOT EXISTS (SELECT 1 FROM vaga);