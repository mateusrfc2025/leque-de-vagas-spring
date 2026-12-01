-- aula 07: catálogo de tecnologias. Nome repetido é ignorado (ON CONFLICT).
INSERT INTO tecnologia (nome) VALUES
                                  ('HTML'), ('CSS'), ('JavaScript'), ('TypeScript'), ('React'),
                                  ('Java'), ('Kotlin'), ('Spring Boot'), ('Node.js'), ('SQL'),
                                  ('Python'), ('Docker'), ('Flutter'), ('Dart'), ('Android')
    ON CONFLICT (nome) DO NOTHING;

-- aula 07: quais tecnologias cada vaga pede (tabela vaga_tecnologia).
-- Liga pelo título da vaga e pelo nome da tecnologia, e só roda com a tabela vazia.
INSERT INTO vaga_tecnologia (vaga_id, tecnologia_id)
SELECT DISTINCT v.id, t.id
FROM (VALUES
          ('Pessoa Desenvolvedora Front-end Júnior', 'HTML'),
          ('Pessoa Desenvolvedora Front-end Júnior', 'CSS'),
          ('Pessoa Desenvolvedora Front-end Júnior', 'JavaScript'),
          ('Pessoa Desenvolvedora Front-end Júnior', 'React'),
          ('Estágio em Front-end', 'HTML'),
          ('Estágio em Front-end', 'CSS'),
          ('Estágio em Front-end', 'JavaScript'),
          ('Pessoa Desenvolvedora Front-end Pleno', 'TypeScript'),
          ('Pessoa Desenvolvedora Front-end Pleno', 'React'),
          ('Pessoa Desenvolvedora React Júnior', 'JavaScript'),
          ('Pessoa Desenvolvedora React Júnior', 'React'),
          ('Pessoa Desenvolvedora Java Júnior', 'Java'),
          ('Pessoa Desenvolvedora Java Júnior', 'Spring Boot'),
          ('Pessoa Desenvolvedora Java Júnior', 'SQL'),
          ('Pessoa Desenvolvedora Back-end Pleno', 'Java'),
          ('Pessoa Desenvolvedora Back-end Pleno', 'Spring Boot'),
          ('Pessoa Desenvolvedora Back-end Pleno', 'Docker'),
          ('Pessoa Desenvolvedora Node Pleno', 'Node.js'),
          ('Pessoa Desenvolvedora Node Pleno', 'TypeScript'),
          ('Analista de Dados Júnior', 'SQL'),
          ('Analista de Dados Júnior', 'Python'),
          ('Estágio em Dados', 'SQL'),
          ('Estágio em Dados', 'Python'),
          ('Pessoa Engenheira de Dados Pleno', 'Python'),
          ('Pessoa Engenheira de Dados Pleno', 'SQL'),
          ('Pessoa Engenheira de Dados Pleno', 'Docker'),
          ('Pessoa Desenvolvedora Mobile Júnior', 'Flutter'),
          ('Pessoa Desenvolvedora Mobile Júnior', 'Dart'),
          ('Pessoa Desenvolvedora Android Júnior', 'Kotlin'),
          ('Pessoa Desenvolvedora Android Júnior', 'Android')
     ) AS par (titulo, tecnologia)
         JOIN vaga v ON v.titulo = par.titulo
         JOIN tecnologia t ON t.nome = par.tecnologia
WHERE NOT EXISTS (SELECT 1 FROM vaga_tecnologia);